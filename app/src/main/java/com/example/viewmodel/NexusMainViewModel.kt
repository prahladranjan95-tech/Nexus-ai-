package com.example.viewmodel

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.OpenableColumns
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.companion.CompanionLiveState
import com.example.companion.CompanionStateRegistry
import com.example.companion.NexusCompanionForegroundService
import com.example.data.NexusRepository
import com.example.data.WorkspaceFile
import com.example.data.ai.AiRepository
import com.example.data.ai.AiResponse
import com.example.data.ai.PlaceholderAiRepository
import com.example.data.local.*
import com.example.data.network.ExternalClients
import com.example.data.network.GitHubRepo
import com.example.data.network.KaliSystemStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File

class NexusMainViewModel(
    private val appContext: Context,
    private val repository: NexusRepository,
    private val prefsRepo: UserPreferencesRepository,
    private val aiRepository: AiRepository,
    private val externalClients: ExternalClients
) : ViewModel() {

    val userPrefs: StateFlow<UserProfilePrefs> = prefsRepo.userPrefs.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        UserProfilePrefs()
    )

    val messages: StateFlow<List<ChatMessageEntity>> = repository.messages.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val memories: StateFlow<List<AiMemoryEntity>> = repository.memories.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val codeProjects: StateFlow<List<CodeProjectEntity>> = repository.codeProjects.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val farmRecords: StateFlow<List<FarmRecordEntity>> = repository.farmRecords.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val formReminders: StateFlow<List<FormReminderEntity>> = repository.formReminders.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val businesses: StateFlow<List<LocalBusinessEntity>> = repository.businesses.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val quizScores: StateFlow<List<QuizScoreEntity>> = repository.quizScores.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val kaliLogs: StateFlow<List<KaliCommandLogEntity>> = repository.kaliLogs.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    private val _isAiBusy = MutableStateFlow(false)
    val isAiBusy: StateFlow<Boolean> = _isAiBusy.asStateFlow()

    private val _kaliStatus = MutableStateFlow(KaliSystemStatus(connected = false))
    val kaliStatus: StateFlow<KaliSystemStatus> = _kaliStatus.asStateFlow()

    private val _isKaliBusy = MutableStateFlow(false)
    val isKaliBusy: StateFlow<Boolean> = _isKaliBusy.asStateFlow()

    private val _githubRepos = MutableStateFlow<List<GitHubRepo>>(emptyList())
    val githubRepos: StateFlow<List<GitHubRepo>> = _githubRepos.asStateFlow()

    private val _githubStatus = MutableStateFlow<String?>(null)
    val githubStatus: StateFlow<String?> = _githubStatus.asStateFlow()

    private val _workspaceFiles = MutableStateFlow<List<WorkspaceFile>>(emptyList())
    val workspaceFiles: StateFlow<List<WorkspaceFile>> = _workspaceFiles.asStateFlow()

    private val _moduleAiOutput = MutableStateFlow<Map<String, AiResponse>>(emptyMap())
    val moduleAiOutput: StateFlow<Map<String, AiResponse>> = _moduleAiOutput.asStateFlow()

    val companionState: StateFlow<CompanionLiveState> = CompanionStateRegistry.state

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            refreshWorkspaceFiles()
        }
    }

    // Account & Preferences
    fun completeOnboarding() {
        viewModelScope.launch { prefsRepo.setOnboardingCompleted(true) }
    }

    fun resetOnboarding() {
        viewModelScope.launch { prefsRepo.setOnboardingCompleted(false) }
    }

    fun saveAccount(name: String, email: String, district: String, language: AppLanguage) {
        viewModelScope.launch {
            prefsRepo.saveAccount(name, email, district, language)
        }
    }

    fun updateProfile(name: String, email: String, district: String) {
        viewModelScope.launch {
            prefsRepo.updateProfile(name, email, district)
        }
    }

    fun signOut() {
        viewModelScope.launch { prefsRepo.signOut() }
    }

    fun toggleLanguage() {
        val next = if (userPrefs.value.language == AppLanguage.EN) AppLanguage.HI else AppLanguage.EN
        viewModelScope.launch { prefsRepo.setLanguage(next) }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch { prefsRepo.setLanguage(language) }
    }

    fun setAutoSpeak(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setAutoSpeak(enabled) }
    }

    fun setMemoryEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setMemoryEnabled(enabled) }
    }

    // Personal AI Assistant + Translation + Vision + Document Reading
    fun sendChat(
        prompt: String,
        translateTarget: AppLanguage? = null,
        onAssistantReply: ((String) -> Unit)? = null
    ) {
        val clean = prompt.trim()
        if (clean.isBlank()) return
        viewModelScope.launch {
            _isAiBusy.value = true
            try {
                val lang = userPrefs.value.language
                val mode = if (translateTarget != null) "translate" else "chat"
                repository.addMessage(
                    ChatMessageEntity(role = "user", content = clean, mode = mode)
                )
                val activeMemories = if (userPrefs.value.memoryEnabled) {
                    memories.value.filter { it.active }.map { it.fact }
                } else emptyList()
                val recentHistory = messages.value.takeLast(8).map { it.role to it.content }

                val response = if (translateTarget != null) {
                    aiRepository.translate(clean, translateTarget)
                } else {
                    aiRepository.chat(clean, recentHistory, activeMemories, lang)
                }
                repository.addMessage(
                    ChatMessageEntity(
                        role = "assistant",
                        content = response.text,
                        mode = mode,
                        isPlaceholder = response.isPlaceholder
                    )
                )
                onAssistantReply?.invoke(response.text)
            } finally {
                _isAiBusy.value = false
            }
        }
    }

    fun analyzeImageUri(uri: Uri, prompt: String, onAssistantReply: ((String) -> Unit)? = null) {
        viewModelScope.launch {
            _isAiBusy.value = true
            try {
                val lang = userPrefs.value.language
                val meta = withContext(Dispatchers.IO) {
                    val bytes = appContext.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: ByteArray(0)
                    val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opts)
                    Triple(opts.outWidth.coerceAtLeast(1), opts.outHeight.coerceAtLeast(1), (bytes.size / 1024L).coerceAtLeast(1L))
                }
                val userPrompt = prompt.ifBlank {
                    if (lang == AppLanguage.HI) "इस इमेज का विश्लेषण करें" else "Analyze this image"
                }
                repository.addMessage(
                    ChatMessageEntity(
                        role = "user",
                        content = userPrompt,
                        mode = "vision",
                        attachmentLabel = "Image ${meta.first}×${meta.second} (${meta.third} KB)"
                    )
                )
                val response = aiRepository.analyzeImage(userPrompt, meta.first, meta.second, meta.third, lang)
                repository.addMessage(
                    ChatMessageEntity(
                        role = "assistant",
                        content = response.text,
                        mode = "vision",
                        isPlaceholder = response.isPlaceholder
                    )
                )
                onAssistantReply?.invoke(response.text)
            } finally {
                _isAiBusy.value = false
            }
        }
    }

    fun analyzeDocumentUri(uri: Uri, prompt: String, onAssistantReply: ((String) -> Unit)? = null) {
        viewModelScope.launch {
            _isAiBusy.value = true
            try {
                val lang = userPrefs.value.language
                val (fileName, textExcerpt) = withContext(Dispatchers.IO) {
                    var name = "document.txt"
                    appContext.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                        val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (cursor.moveToFirst() && idx >= 0) name = cursor.getString(idx) ?: name
                    }
                    val content = appContext.contentResolver.openInputStream(uri)?.use { stream ->
                        stream.bufferedReader().readText().take(4000)
                    }.orEmpty()
                    name to content
                }
                val userPrompt = prompt.ifBlank {
                    if (lang == AppLanguage.HI) "इस दस्तावेज़ का सारांश दें" else "Summarize this document"
                }
                repository.addMessage(
                    ChatMessageEntity(
                        role = "user",
                        content = userPrompt,
                        mode = "document",
                        attachmentLabel = fileName
                    )
                )
                val response = aiRepository.analyzeDocument(fileName, textExcerpt, userPrompt, lang)
                repository.addMessage(
                    ChatMessageEntity(
                        role = "assistant",
                        content = response.text,
                        mode = "document",
                        isPlaceholder = response.isPlaceholder
                    )
                )
                onAssistantReply?.invoke(response.text)
            } finally {
                _isAiBusy.value = false
            }
        }
    }

    fun clearChatHistory() {
        viewModelScope.launch { repository.clearMessages() }
    }

    fun addMemory(fact: String, category: String) {
        if (fact.isBlank()) return
        viewModelScope.launch { repository.addMemory(fact, category) }
    }

    fun editMemory(id: Long, fact: String, category: String) {
        if (fact.isBlank()) return
        viewModelScope.launch { repository.updateMemory(id, fact, category) }
    }

    fun toggleMemory(id: Long, active: Boolean) {
        viewModelScope.launch { repository.toggleMemory(id, active) }
    }

    fun deleteMemory(id: Long) {
        viewModelScope.launch { repository.deleteMemory(id) }
    }

    fun clearMemories() {
        viewModelScope.launch { repository.clearMemories() }
    }

    // Personal AI Companion Controls (Live Screen, Camera Vision, Background Voice, Accessibility, Privacy)
    fun setAccessibilityCaptureEnabled(enabled: Boolean) {
        CompanionStateRegistry.setAccessibilityCaptureEnabled(enabled)
    }

    fun setCameraVisionActive(active: Boolean) {
        CompanionStateRegistry.setCameraVisionActive(active)
    }

    fun startBackgroundVoiceListening() {
        val intent = Intent(appContext, NexusCompanionForegroundService::class.java).apply {
            action = NexusCompanionForegroundService.ACTION_START_VOICE
            putExtra(NexusCompanionForegroundService.EXTRA_LANGUAGE, userPrefs.value.language.code)
        }
        ContextCompat.startForegroundService(appContext, intent)
    }

    fun stopBackgroundVoiceListening() {
        CompanionStateRegistry.setVoiceServiceActive(false)
        try {
            val intent = Intent(appContext, NexusCompanionForegroundService::class.java).apply {
                action = NexusCompanionForegroundService.ACTION_STOP_VOICE
            }
            appContext.startService(intent)
        } catch (_: Throwable) {
        }
    }

    fun startScreenSharing(resultCode: Int, data: Intent) {
        val intent = Intent(appContext, NexusCompanionForegroundService::class.java).apply {
            action = NexusCompanionForegroundService.ACTION_START_SCREEN_SHARE
            putExtra(NexusCompanionForegroundService.EXTRA_RESULT_CODE, resultCode)
            putExtra(NexusCompanionForegroundService.EXTRA_RESULT_DATA, data)
        }
        ContextCompat.startForegroundService(appContext, intent)
    }

    fun captureScreenSnapshot() {
        try {
            val intent = Intent(appContext, NexusCompanionForegroundService::class.java).apply {
                action = NexusCompanionForegroundService.ACTION_CAPTURE_SCREEN_SNAPSHOT
            }
            appContext.startService(intent)
        } catch (_: Throwable) {
        }
    }

    fun stopScreenSharing() {
        CompanionStateRegistry.setScreenSharingActive(false)
        try {
            val intent = Intent(appContext, NexusCompanionForegroundService::class.java).apply {
                action = NexusCompanionForegroundService.ACTION_STOP_SCREEN_SHARE
            }
            appContext.startService(intent)
        } catch (_: Throwable) {
        }
    }

    fun stopAllCompanionMonitoring() {
        CompanionStateRegistry.stopAllMonitoring(appContext)
    }

    fun saveCompanionBackend(baseUrl: String, token: String) {
        viewModelScope.launch {
            prefsRepo.saveCompanionBackendConfig(baseUrl, token)
        }
    }

    fun analyzeLiveScreenContext(question: String, onReply: ((String) -> Unit)? = null) {
        val cleanQuestion = question.trim().ifBlank {
            if (userPrefs.value.language == AppLanguage.HI) "स्क्रीन पर क्या दिख रहा है, समझाइए" else "Explain what is on my screen and suggest next steps"
        }
        viewModelScope.launch {
            _isAiBusy.value = true
            try {
                val live = companionState.value
                val activeMemories = if (userPrefs.value.memoryEnabled) {
                    memories.value.filter { it.active }.map { it.fact }
                } else emptyList()
                val resp = aiRepository.analyzeScreenContext(
                    appName = live.activePackageName,
                    appCategory = live.activeAppCategory,
                    visibleTexts = live.detectedScreenTexts,
                    buttons = live.detectedButtons,
                    screenFrameInfo = live.lastScreenFrameInfo,
                    userQuestion = cleanQuestion,
                    memories = activeMemories,
                    language = userPrefs.value.language
                )
                _moduleAiOutput.update { it + ("companion_screen" to resp) }
                onReply?.invoke(resp.text)
            } finally {
                _isAiBusy.value = false
            }
        }
    }

    fun analyzeCameraVisionFrame(
        prompt: String,
        widthPx: Int,
        heightPx: Int,
        avgLuminance: Int,
        focusMode: String,
        onReply: ((String) -> Unit)? = null
    ) {
        val cleanPrompt = prompt.trim().ifBlank {
            if (userPrefs.value.language == AppLanguage.HI) "कैमरे में क्या दिख रहा है?" else "Identify objects, surroundings, or text in this view"
        }
        viewModelScope.launch {
            _isAiBusy.value = true
            try {
                val activeMemories = if (userPrefs.value.memoryEnabled) {
                    memories.value.filter { it.active }.map { it.fact }
                } else emptyList()
                val resp = aiRepository.analyzeCameraFrame(
                    prompt = cleanPrompt,
                    widthPx = widthPx,
                    heightPx = heightPx,
                    avgLuminance = avgLuminance,
                    focusMode = focusMode,
                    memories = activeMemories,
                    language = userPrefs.value.language
                )
                _moduleAiOutput.update { it + ("camera_vision" to resp) }
                onReply?.invoke(resp.text)
            } finally {
                _isAiBusy.value = false
            }
        }
    }

    // Kali Linux Control
    fun saveAndTestKali(baseUrl: String, token: String) {
        viewModelScope.launch {
            _isKaliBusy.value = true
            prefsRepo.saveKaliConfig(baseUrl, token)
            _kaliStatus.value = externalClients.fetchKaliStatus(baseUrl, token)
            _isKaliBusy.value = false
        }
    }

    fun executeApprovedKaliCommand(command: String) {
        val clean = command.trim()
        if (clean.isBlank()) return
        viewModelScope.launch {
            _isKaliBusy.value = true
            val prefs = userPrefs.value
            val result = externalClients.executeKaliCommand(prefs.kaliBaseUrl, prefs.kaliToken, clean)
            val combinedOutput = buildString {
                if (result.stdout.isNotBlank()) append(result.stdout.trim())
                if (result.stderr.isNotBlank()) {
                    if (isNotEmpty()) append("\n")
                    append("[stderr] ").append(result.stderr.trim())
                }
                if (isEmpty()) append("(no output)")
            }
            repository.addKaliLog(
                KaliCommandLogEntity(
                    command = clean,
                    output = combinedOutput,
                    exitCode = result.exitCode,
                    host = prefs.kaliBaseUrl
                )
            )
            _isKaliBusy.value = false
        }
    }

    fun uploadFileToKali(uri: Uri, onResult: (String) -> Unit) {
        viewModelScope.launch {
            _isKaliBusy.value = true
            try {
                val (name, bytes) = withContext(Dispatchers.IO) {
                    var displayName = "transfer.bin"
                    appContext.contentResolver.query(uri, null, null, null, null)?.use { c ->
                        val idx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (c.moveToFirst() && idx >= 0) displayName = c.getString(idx) ?: displayName
                    }
                    val data = appContext.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: ByteArray(0)
                    displayName to data
                }
                val prefs = userPrefs.value
                val res = externalClients.uploadFileToKali(prefs.kaliBaseUrl, prefs.kaliToken, name, bytes)
                val msg = res.fold(
                    onSuccess = { "Uploaded $name: $it" },
                    onFailure = { "Transfer failed: ${it.localizedMessage}" }
                )
                repository.addKaliLog(
                    KaliCommandLogEntity(
                        command = "UPLOAD $name (${bytes.size / 1024} KB)",
                        output = msg,
                        exitCode = if (res.isSuccess) 0 else -1,
                        host = prefs.kaliBaseUrl
                    )
                )
                onResult(msg)
            } finally {
                _isKaliBusy.value = false
            }
        }
    }

    fun clearKaliLogs() {
        viewModelScope.launch { repository.clearKaliLogs() }
    }

    // Coding Studio + GitHub
    fun saveCodeProject(project: CodeProjectEntity) {
        viewModelScope.launch {
            repository.saveCodeProject(project.copy(updatedAt = System.currentTimeMillis()))
        }
    }

    fun deleteCodeProject(id: Long) {
        viewModelScope.launch { repository.deleteCodeProject(id) }
    }

    fun exportCodeProjectToFile(project: CodeProjectEntity, onSaved: (File) -> Unit) {
        viewModelScope.launch {
            val file = repository.saveTextToWorkspace(project.title, project.code)
            refreshWorkspaceFiles()
            onSaved(file)
        }
    }

    fun assistCode(codeLanguage: String, code: String, task: String) {
        viewModelScope.launch {
            _isAiBusy.value = true
            val resp = aiRepository.assistCode(codeLanguage, code, task, userPrefs.value.language)
            _moduleAiOutput.update { it + ("coding" to resp) }
            _isAiBusy.value = false
        }
    }

    fun fetchGitHubRepos(username: String, token: String) {
        viewModelScope.launch {
            prefsRepo.saveGitHubConfig(username, token)
            _githubStatus.value = "Fetching repositories from GitHub..."
            val res = externalClients.fetchGitHubRepos(username, token)
            res.fold(
                onSuccess = { repos ->
                    _githubRepos.value = repos
                    _githubStatus.value = "Loaded ${repos.size} repositories for @$username"
                },
                onFailure = { err ->
                    _githubRepos.value = emptyList()
                    _githubStatus.value = err.localizedMessage ?: "Failed to load GitHub repositories"
                }
            )
        }
    }

    // Education AI
    fun askEducationTutor(boardClass: String, subject: String, question: String) {
        if (question.isBlank()) return
        viewModelScope.launch {
            _isAiBusy.value = true
            val resp = aiRepository.tutorExplain(boardClass, subject, question, userPrefs.value.language)
            _moduleAiOutput.update { it + ("education" to resp) }
            _isAiBusy.value = false
        }
    }

    fun saveQuizScore(boardClass: String, subject: String, score: Int, total: Int) {
        viewModelScope.launch {
            repository.saveQuizScore(QuizScoreEntity(boardClass = boardClass, subject = subject, score = score, total = total))
        }
    }

    // Kisan AI
    fun addFarmRecord(title: String, type: String, crop: String, amount: Double, notes: String) {
        viewModelScope.launch {
            repository.addFarmRecord(
                FarmRecordEntity(title = title, recordType = type, crop = crop, amountInr = amount, notes = notes)
            )
        }
    }

    fun deleteFarmRecord(id: Long) {
        viewModelScope.launch { repository.deleteFarmRecord(id) }
    }

    fun adviseCrop(crop: String, query: String) {
        if (query.isBlank()) return
        viewModelScope.launch {
            _isAiBusy.value = true
            val resp = aiRepository.adviseCrop(crop, query, userPrefs.value.language)
            _moduleAiOutput.update { it + ("kisan" to resp) }
            _isAiBusy.value = false
        }
    }

    // FormSaathi AI
    fun addFormReminder(title: String, category: String, deadline: String, notes: String) {
        viewModelScope.launch {
            repository.addFormReminder(
                FormReminderEntity(title = title, category = category, deadline = deadline, notes = notes)
            )
        }
    }

    fun toggleFormReminder(id: Long, completed: Boolean) {
        viewModelScope.launch { repository.toggleFormReminder(id, completed) }
    }

    fun deleteFormReminder(id: Long) {
        viewModelScope.launch { repository.deleteFormReminder(id) }
    }

    fun askFormSaathi(profileSummary: String, question: String) {
        viewModelScope.launch {
            _isAiBusy.value = true
            val resp = aiRepository.checkFormGuidance(profileSummary, question, userPrefs.value.language)
            _moduleAiOutput.update { it + ("formsaathi" to resp) }
            _isAiBusy.value = false
        }
    }

    suspend fun resizeImageForForm(
        uri: Uri,
        targetWidth: Int,
        targetHeight: Int,
        maxKb: Int,
        filePrefix: String
    ): Result<Pair<File, Int>> = withContext(Dispatchers.IO) {
        try {
            val source = appContext.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
                ?: return@withContext Result.failure(IllegalStateException("Unable to read selected image"))
            val scaled = Bitmap.createScaledBitmap(source, targetWidth, targetHeight, true)
            var quality = 92
            var outBytes: ByteArray
            do {
                val baos = ByteArrayOutputStream()
                scaled.compress(Bitmap.CompressFormat.JPEG, quality, baos)
                outBytes = baos.toByteArray()
                quality -= 8
            } while (outBytes.size > maxKb * 1024 && quality >= 20)

            val file = File(repository.getWorkspaceDir(), "${filePrefix}_${System.currentTimeMillis()}.jpg")
            file.writeBytes(outBytes)
            refreshWorkspaceFiles()
            Result.success(file to (outBytes.size / 1024).coerceAtLeast(1))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // English Learning AI
    fun coachEnglish(userText: String, targetSentence: String? = null) {
        if (userText.isBlank()) return
        viewModelScope.launch {
            _isAiBusy.value = true
            val resp = aiRepository.coachEnglish(userText, targetSentence, userPrefs.value.language)
            _moduleAiOutput.update { it + ("english" to resp) }
            _isAiBusy.value = false
        }
    }

    // GaonConnect
    fun addBusiness(
        name: String,
        category: String,
        ownerName: String,
        phone: String,
        village: String,
        rateInfo: String
    ) {
        viewModelScope.launch {
            repository.addBusiness(
                LocalBusinessEntity(
                    name = name.trim(),
                    category = category,
                    ownerName = ownerName.trim(),
                    phone = phone.trim(),
                    village = village.trim(),
                    rateInfo = rateInfo.trim()
                )
            )
        }
    }

    fun deleteBusiness(id: Long) {
        viewModelScope.launch { repository.deleteBusiness(id) }
    }

    // Creator AI Studio
    fun generateCreativeBrief(assetType: String, prompt: String, style: String, aspectRatio: String) {
        if (prompt.isBlank()) return
        viewModelScope.launch {
            _isAiBusy.value = true
            val resp = aiRepository.generateCreativeBrief(
                assetType, prompt, style, aspectRatio, userPrefs.value.language
            )
            _moduleAiOutput.update { it + ("creator" to resp) }
            _isAiBusy.value = false
        }
    }

    suspend fun saveBitmapToWorkspace(bitmap: Bitmap, fileName: String): File = withContext(Dispatchers.IO) {
        val file = File(repository.getWorkspaceDir(), fileName)
        file.outputStream().use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 95, out)
        }
        refreshWorkspaceFiles()
        file
    }

    // Local Workspace File Manager
    fun refreshWorkspaceFiles() {
        viewModelScope.launch {
            _workspaceFiles.value = repository.listWorkspaceFiles()
        }
    }

    fun deleteWorkspaceFile(path: String) {
        viewModelScope.launch {
            repository.deleteWorkspaceFile(path)
            refreshWorkspaceFiles()
        }
    }

    companion object {
        fun provideFactory(context: Context): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val appCtx = context.applicationContext
                val db = NexusDatabase.getInstance(appCtx)
                NexusMainViewModel(
                    appContext = appCtx,
                    repository = NexusRepository(appCtx, db.nexusDao()),
                    prefsRepo = UserPreferencesRepository(appCtx),
                    aiRepository = PlaceholderAiRepository(),
                    externalClients = ExternalClients()
                )
            }
        }
    }
}
