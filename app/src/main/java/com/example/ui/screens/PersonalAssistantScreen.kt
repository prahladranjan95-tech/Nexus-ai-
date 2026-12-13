package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.local.AiMemoryEntity
import com.example.data.local.AppLanguage
import com.example.data.local.ChatMessageEntity
import com.example.ui.components.*
import com.example.ui.localization.bi
import com.example.ui.theme.*
import com.example.utils.VoiceEngine

@Composable
fun PersonalAssistantScreen(
    language: AppLanguage,
    autoSpeak: Boolean,
    messages: List<ChatMessageEntity>,
    memories: List<AiMemoryEntity>,
    isBusy: Boolean,
    voiceEngine: VoiceEngine,
    onToggleLanguage: () -> Unit,
    onBack: () -> Unit,
    onSendChat: (String, AppLanguage?, (String) -> Unit) -> Unit,
    onAnalyzeImage: (android.net.Uri, String, (String) -> Unit) -> Unit,
    onAnalyzeDocument: (android.net.Uri, String, (String) -> Unit) -> Unit,
    onAddMemory: (String, String) -> Unit,
    onToggleMemory: (Long, Boolean) -> Unit,
    onDeleteMemory: (Long) -> Unit,
    onClearChat: () -> Unit
) {
    val context = LocalContext.current
    var inputText by remember { mutableStateOf("") }
    var translateMode by remember { mutableStateOf(false) }
    var translateTarget by remember { mutableStateOf(AppLanguage.HI) }
    var showMemorySheet by remember { mutableStateOf(false) }
    var isListening by remember { mutableStateOf(false) }
    var voiceFeedback by remember { mutableStateOf<String?>(null) }

    val listState = rememberLazyListState()
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.lastIndex)
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onAnalyzeImage(uri, inputText) { reply ->
                if (autoSpeak) voiceEngine.speak(reply, language)
            }
            inputText = ""
        }
    }

    val docPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            onAnalyzeDocument(uri, inputText) { reply ->
                if (autoSpeak) voiceEngine.speak(reply, language)
            }
            inputText = ""
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            isListening = true
            voiceEngine.startListening(
                language = language,
                onRmsChanged = {},
                onPartial = { inputText = it },
                onFinal = { final ->
                    isListening = false
                    inputText = final
                },
                onError = { err ->
                    isListening = false
                    voiceFeedback = err
                }
            )
        } else {
            voiceFeedback = bi(language, "Microphone permission denied.", "माइक्रोफ़ोन अनुमति अस्वीकृत।")
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
    ) {
        NexusModuleTopBar(
            title = bi(language, "Personal AI Assistant", "पर्सनल AI असिस्टेंट"),
            subtitle = bi(language, "Chat • Translation • Vision • Docs", "चैट • अनुवाद • विज़न • दस्तावेज़"),
            language = language,
            onToggleLanguage = onToggleLanguage,
            onBack = onBack,
            trailingAction = {
                IconButton(
                    onClick = { showMemorySheet = true },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("assistant_memory_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Psychology,
                        contentDescription = bi(language, "AI Memory", "AI मेमोरी"),
                        tint = NeonVioletGlow
                    )
                }
                IconButton(
                    onClick = onClearChat,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteSweep,
                        contentDescription = bi(language, "Clear Chat", "चैट साफ़ करें"),
                        tint = NexusTextSecondary
                    )
                }
            }
        )

        // Quick Action Strip: Translate, Image Vision, Document Reader, Memory Count
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = translateMode,
                onClick = { translateMode = !translateMode },
                label = {
                    Text(
                        if (translateMode) {
                            if (translateTarget == AppLanguage.HI) "EN → हिन्दी" else "हिन्दी → EN"
                        } else bi(language, "Translate", "अनुवाद")
                    )
                },
                leadingIcon = { Icon(Icons.Default.Translate, contentDescription = null, modifier = Modifier.size(16.dp)) },
                modifier = Modifier.testTag("assistant_translate_chip")
            )
            if (translateMode) {
                AssistChip(
                    onClick = {
                        translateTarget = if (translateTarget == AppLanguage.HI) AppLanguage.EN else AppLanguage.HI
                    },
                    label = { Text("Swap") },
                    leadingIcon = { Icon(Icons.Default.SwapHoriz, contentDescription = null, modifier = Modifier.size(16.dp)) }
                )
            }
            AssistChip(
                onClick = {
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                label = { Text(bi(language, "Vision", "इमेज")) },
                leadingIcon = { Icon(Icons.Default.ImageSearch, contentDescription = null, modifier = Modifier.size(16.dp)) },
                modifier = Modifier.testTag("assistant_vision_chip")
            )
            AssistChip(
                onClick = { docPickerLauncher.launch(arrayOf("text/*", "application/json", "application/xml")) },
                label = { Text(bi(language, "Doc", "फ़ाइल")) },
                leadingIcon = { Icon(Icons.Default.Description, contentDescription = null, modifier = Modifier.size(16.dp)) },
                modifier = Modifier.testTag("assistant_doc_chip")
            )
        }

        Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
            AiFirebaseNoticeBanner(language = language)
        }

        if (voiceFeedback != null) {
            Text(
                text = voiceFeedback!!,
                style = MaterialTheme.typography.bodySmall,
                color = NeonAmber,
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 4.dp)
            )
        }

        // Chat Stream
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (messages.isEmpty()) {
                item {
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        accentColor = NeonCyan
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            NexusMascotAvatar(size = 64.dp)
                            Column {
                                Text(
                                    text = bi(language, "Nexus Assistant Ready", "नेक्सस असिस्टेंट तैयार है"),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = NeonCyan
                                )
                                Text(
                                    text = bi(
                                        language,
                                        "Ask anything in Hindi or English, analyze a photo via Photo Picker, read a text document, or store facts in AI Memory (${memories.count { it.active }} active).",
                                        "हिन्दी या अंग्रेज़ी में कुछ भी पूछें, फोटो विश्लेषण करें, दस्तावेज़ पढ़ें या AI मेमोरी में तथ्य सहेजें (${memories.count { it.active }} सक्रिय)।"
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = NexusTextSecondary
                                )
                            }
                        }
                    }
                }
            }

            items(messages, key = { it.id }) { msg ->
                val isUser = msg.role == "user"
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
                    verticalAlignment = Alignment.Bottom
                ) {
                    if (!isUser) {
                        NexusMascotAvatar(
                            size = 34.dp,
                            modifier = Modifier.padding(end = 8.dp, bottom = 2.dp)
                        )
                    }
                    Surface(
                        modifier = Modifier.widthIn(max = 286.dp),
                        shape = RoundedCornerShape(
                            topStart = 18.dp,
                            topEnd = 18.dp,
                            bottomStart = if (isUser) 18.dp else 4.dp,
                            bottomEnd = if (isUser) 4.dp else 18.dp
                        ),
                        color = if (isUser) NeonCyan.copy(alpha = 0.20f) else NexusGlassElevated.copy(alpha = 0.88f),
                        border = BorderStroke(
                            1.dp,
                            if (isUser) NeonCyan.copy(alpha = 0.65f) else NeonPurple.copy(alpha = 0.45f)
                        )
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            if (msg.attachmentLabel.isNotBlank()) {
                                Text(
                                    text = "📎 ${msg.attachmentLabel}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NeonAmber
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                            }
                            Text(
                                text = msg.content,
                                style = MaterialTheme.typography.bodyMedium,
                                color = NexusTextPrimary
                            )
                            if (!isUser) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (msg.isPlaceholder) "PREVIEW" else "NEXUS",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = NeonVioletGlow
                                    )
                                    IconButton(
                                        onClick = { voiceEngine.speak(msg.content, language) },
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                            contentDescription = bi(language, "Speak reply", "उत्तर सुनें"),
                                            tint = NeonCyan,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (isBusy) {
                item {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), color = NeonCyan, strokeWidth = 2.dp)
                        Text(
                            text = bi(language, "Nexus is thinking...", "नेक्सस सोच रहा है..."),
                            style = MaterialTheme.typography.bodySmall,
                            color = NeonCyan
                        )
                    }
                }
            }
        }

        // Bottom Composer
        Surface(
            color = NexusDeepSpace.copy(alpha = 0.96f),
            border = BorderStroke(1.dp, NexusGlassBorder),
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = {
                        voiceFeedback = null
                        val hasPerm = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.RECORD_AUDIO
                        ) == PackageManager.PERMISSION_GRANTED
                        if (hasPerm) {
                            if (isListening) {
                                voiceEngine.stopListening()
                                isListening = false
                            } else {
                                isListening = true
                                voiceEngine.startListening(
                                    language = language,
                                    onRmsChanged = {},
                                    onPartial = { inputText = it },
                                    onFinal = { final ->
                                        isListening = false
                                        inputText = final
                                    },
                                    onError = { err ->
                                        isListening = false
                                        voiceFeedback = err
                                    }
                                )
                            }
                        } else {
                            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        }
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("assistant_mic_button")
                ) {
                    Icon(
                        imageVector = if (isListening) Icons.Default.StopCircle else Icons.Default.Mic,
                        contentDescription = bi(language, "Voice Input", "वॉइस इनपुट"),
                        tint = if (isListening) NeonCrimson else NeonVioletGlow
                    )
                }

                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = {
                        Text(
                            if (translateMode) bi(language, "Enter text to translate...", "अनुवाद के लिए लिखें...")
                            else bi(language, "Ask Nexus AI...", "नेक्सस AI से पूछें...")
                        )
                    },
                    maxLines = 3,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("assistant_chat_input")
                )

                FilledIconButton(
                    onClick = {
                        val toSend = inputText
                        inputText = ""
                        onSendChat(toSend, if (translateMode) translateTarget else null) { reply ->
                            if (autoSpeak) voiceEngine.speak(reply, if (translateMode) translateTarget else language)
                        }
                    },
                    enabled = inputText.isNotBlank() && !isBusy,
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = NeonCyan,
                        contentColor = NexusObsidian
                    ),
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("assistant_send_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = bi(language, "Send", "भेजें")
                    )
                }
            }
        }
    }

    if (showMemorySheet) {
        MemoryManagerDialog(
            language = language,
            memories = memories,
            onAdd = onAddMemory,
            onToggle = onToggleMemory,
            onDelete = onDeleteMemory,
            onDismiss = { showMemorySheet = false }
        )
    }
}

@Composable
private fun MemoryManagerDialog(
    language: AppLanguage,
    memories: List<AiMemoryEntity>,
    onAdd: (String, String) -> Unit,
    onToggle: (Long, Boolean) -> Unit,
    onDelete: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    var fact by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Personal") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NexusDeepSpace,
        title = {
            Text(
                text = bi(language, "AI Memory Vault", "AI मेमोरी वॉल्ट"),
                color = NeonCyan
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = fact,
                    onValueChange = { fact = it },
                    label = { Text(bi(language, "Add a memory fact", "मेमोरी तथ्य जोड़ें")) },
                    placeholder = { Text(bi(language, "e.g., Preparing for Bihar Board 12th", "जैसे: बिहार बोर्ड 12वीं की तैयारी")) },
                    modifier = Modifier.fillMaxWidth()
                )
                NeonButton(
                    text = bi(language, "Save Memory", "मेमोरी सहेजें"),
                    onClick = {
                        if (fact.isNotBlank()) {
                            onAdd(fact, category)
                            fact = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                HorizontalDivider(color = NexusGlassBorder)
                if (memories.isEmpty()) {
                    Text(
                        text = bi(language, "No memories stored yet.", "अभी कोई मेमोरी नहीं सहेजी गई है।"),
                        style = MaterialTheme.typography.bodySmall,
                        color = NexusTextSecondary
                    )
                } else {
                    Column(
                        modifier = Modifier.heightIn(max = 220.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        memories.take(8).forEach { mem ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Checkbox(
                                    checked = mem.active,
                                    onCheckedChange = { onToggle(mem.id, it) }
                                )
                                Text(
                                    text = mem.fact,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = NexusTextPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(onClick = { onDelete(mem.id) }) {
                                    Icon(Icons.Default.Close, contentDescription = "Delete", tint = NeonCrimson)
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(bi(language, "Done", "पूर्ण"), color = NeonCyan)
            }
        }
    )
}
