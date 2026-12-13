package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.components.ActiveMonitoringBar
import com.example.ui.components.CosmicBackdrop
import com.example.ui.localization.bi
import com.example.ui.navigation.NexusRoutes
import com.example.ui.screens.*
import com.example.ui.theme.*
import com.example.utils.VoiceEngine
import com.example.viewmodel.NexusMainViewModel

class MainActivity : ComponentActivity() {
    private lateinit var voiceEngine: VoiceEngine

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.Transparent.toArgb()),
            navigationBarStyle = SystemBarStyle.dark(NexusObsidian.toArgb())
        )
        voiceEngine = VoiceEngine(this)

        setContent {
            NexusAiTheme {
                NexusSuperAppRoot(voiceEngine = voiceEngine)
            }
        }
    }

    override fun onDestroy() {
        voiceEngine.release()
        super.onDestroy()
    }
}

private data class BottomNavDest(
    val route: String,
    val labelEn: String,
    val labelHi: String,
    val icon: ImageVector,
    val tag: String
)

@Composable
fun NexusSuperAppRoot(voiceEngine: VoiceEngine) {
    val context = LocalContext.current
    val vm: NexusMainViewModel = viewModel(factory = NexusMainViewModel.provideFactory(context))

    val prefs by vm.userPrefs.collectAsStateWithLifecycle()
    val messages by vm.messages.collectAsStateWithLifecycle()
    val memories by vm.memories.collectAsStateWithLifecycle()
    val codeProjects by vm.codeProjects.collectAsStateWithLifecycle()
    val farmRecords by vm.farmRecords.collectAsStateWithLifecycle()
    val formReminders by vm.formReminders.collectAsStateWithLifecycle()
    val businesses by vm.businesses.collectAsStateWithLifecycle()
    val quizScores by vm.quizScores.collectAsStateWithLifecycle()
    val kaliLogs by vm.kaliLogs.collectAsStateWithLifecycle()
    val kaliStatus by vm.kaliStatus.collectAsStateWithLifecycle()
    val isKaliBusy by vm.isKaliBusy.collectAsStateWithLifecycle()
    val githubRepos by vm.githubRepos.collectAsStateWithLifecycle()
    val githubStatus by vm.githubStatus.collectAsStateWithLifecycle()
    val workspaceFiles by vm.workspaceFiles.collectAsStateWithLifecycle()
    val moduleAiOutput by vm.moduleAiOutput.collectAsStateWithLifecycle()
    val isAiBusy by vm.isAiBusy.collectAsStateWithLifecycle()
    val companionState by vm.companionState.collectAsStateWithLifecycle()

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: NexusRoutes.SPLASH

    val topLevelDests = listOf(
        BottomNavDest(NexusRoutes.DASHBOARD, "Hub", "होम", Icons.Default.Dashboard, "nav_hub"),
        BottomNavDest(NexusRoutes.ASSISTANT, "AI Chat", "AI चैट", Icons.Default.AutoAwesome, "nav_assistant"),
        BottomNavDest(NexusRoutes.VOICE, "Voice", "आवाज़", Icons.Default.GraphicEq, "nav_voice"),
        BottomNavDest(NexusRoutes.PROFILE, "Profile", "प्रोफ़ाइल", Icons.Default.Person, "nav_profile"),
        BottomNavDest(NexusRoutes.SETTINGS, "Settings", "सेटिंग्स", Icons.Default.Settings, "nav_settings")
    )

    val topLevelRoutes = remember { topLevelDests.map { it.route }.toSet() }
    val showBottomBar = currentRoute in topLevelRoutes

    val navigateTo: (String) -> Unit = { route ->
        if (route != currentRoute) {
            navController.navigate(route) {
                launchSingleTop = true
                if (route in topLevelRoutes) {
                    popUpTo(NexusRoutes.DASHBOARD) {
                        saveState = true
                    }
                    restoreState = true
                }
            }
        }
    }

    val netFarmProfit = remember(farmRecords) {
        val inc = farmRecords.filter { it.recordType == "INCOME" }.sumOf { it.amountInr }
        val exp = farmRecords.filter { it.recordType == "EXPENSE" }.sumOf { it.amountInr }
        inc - exp
    }

    CosmicBackdrop {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                if (companionState.anyMonitoringActive) {
                    ActiveMonitoringBar(
                        activeSensors = companionState.activeSensorLabels,
                        language = prefs.language,
                        onOpenPrivacyHub = { navigateTo(NexusRoutes.COMPANION) },
                        onStopAll = vm::stopAllCompanionMonitoring
                    )
                }
            },
            bottomBar = {
                if (showBottomBar) {
                    NavigationBar(
                        containerColor = NexusDeepSpace.copy(alpha = 0.96f),
                        tonalElevation = 0.dp
                    ) {
                        topLevelDests.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTo(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = dest.icon,
                                        contentDescription = bi(prefs.language, dest.labelEn, dest.labelHi)
                                    )
                                },
                                label = {
                                    Text(
                                        text = bi(prefs.language, dest.labelEn, dest.labelHi),
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = NeonCyan,
                                    selectedTextColor = NeonCyan,
                                    indicatorColor = NeonCyan.copy(alpha = 0.16f),
                                    unselectedIconColor = NexusTextMuted,
                                    unselectedTextColor = NexusTextMuted
                                ),
                                modifier = Modifier.testTag(dest.tag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(
                        top = if (companionState.anyMonitoringActive) innerPadding.calculateTopPadding() else 0.dp,
                        bottom = if (showBottomBar) innerPadding.calculateBottomPadding() else 0.dp
                    )
            ) {
                NavHost(
                    navController = navController,
                    startDestination = NexusRoutes.SPLASH,
                    enterTransition = {
                        fadeIn(tween(220)) + slideInHorizontally(tween(240)) { it / 14 }
                    },
                    exitTransition = {
                        fadeOut(tween(180))
                    },
                    popEnterTransition = {
                        fadeIn(tween(220)) + slideInHorizontally(tween(240)) { -it / 14 }
                    },
                    popExitTransition = {
                        fadeOut(tween(180)) + slideOutHorizontally(tween(220)) { it / 14 }
                    }
                ) {
                    // 1. Animated Futuristic Splash Screen
                    composable(NexusRoutes.SPLASH) {
                        SplashScreen(
                            language = prefs.language,
                            onFinished = {
                                val next = when {
                                    prefs.signedIn -> NexusRoutes.DASHBOARD
                                    prefs.onboardingCompleted -> NexusRoutes.LOGIN
                                    else -> NexusRoutes.ONBOARDING
                                }
                                navController.navigate(next) {
                                    popUpTo(NexusRoutes.SPLASH) { inclusive = true }
                                    launchSingleTop = true
                                }
                            }
                        )
                    }

                    // 2. Futuristic 3-Slide Onboarding
                    composable(NexusRoutes.ONBOARDING) {
                        OnboardingScreen(
                            language = prefs.language,
                            onToggleLanguage = vm::toggleLanguage,
                            onFinishOnboarding = {
                                vm.completeOnboarding()
                                val target = if (prefs.signedIn) NexusRoutes.DASHBOARD else NexusRoutes.LOGIN
                                navController.navigate(target) {
                                    popUpTo(NexusRoutes.ONBOARDING) { inclusive = true }
                                    launchSingleTop = true
                                }
                            }
                        )
                    }

                    // 3. Login / Profile Setup
                    composable(NexusRoutes.LOGIN) {
                        LoginScreen(
                            initialLanguage = prefs.language,
                            onShowOnboarding = {
                                navController.navigate(NexusRoutes.ONBOARDING) {
                                    launchSingleTop = true
                                }
                            },
                            onContinue = { name, email, district, lang ->
                                vm.saveAccount(name, email, district, lang)
                                navController.navigate(NexusRoutes.DASHBOARD) {
                                    popUpTo(NexusRoutes.LOGIN) { inclusive = true }
                                    launchSingleTop = true
                                }
                            }
                        )
                    }

                    // 4. Home Dashboard
                    composable(NexusRoutes.DASHBOARD) {
                        DashboardScreen(
                            prefs = prefs,
                            chatCount = messages.size,
                            memoryCount = memories.count { it.active },
                            codeCount = codeProjects.size,
                            pendingFormsCount = formReminders.count { !it.completed },
                            netFarmProfit = netFarmProfit,
                            kaliConnected = kaliStatus.connected,
                            onNavigate = navigateTo,
                            onToggleLanguage = vm::toggleLanguage
                        )
                    }

                    // 5. Personal AI Chat Assistant
                    composable(NexusRoutes.ASSISTANT) {
                        PersonalAssistantScreen(
                            language = prefs.language,
                            autoSpeak = prefs.autoSpeak,
                            messages = messages,
                            memories = memories,
                            isBusy = isAiBusy,
                            voiceEngine = voiceEngine,
                            onToggleLanguage = vm::toggleLanguage,
                            onBack = { navigateTo(NexusRoutes.DASHBOARD) },
                            onSendChat = { prompt, target, cb -> vm.sendChat(prompt, target, cb) },
                            onAnalyzeImage = { uri, prompt, cb -> vm.analyzeImageUri(uri, prompt, cb) },
                            onAnalyzeDocument = { uri, prompt, cb -> vm.analyzeDocumentUri(uri, prompt, cb) },
                            onAddMemory = vm::addMemory,
                            onToggleMemory = vm::toggleMemory,
                            onDeleteMemory = vm::deleteMemory,
                            onClearChat = vm::clearChatHistory
                        )
                    }

                    // 6. Voice Assistant
                    composable(NexusRoutes.VOICE) {
                        VoiceControlScreen(
                            language = prefs.language,
                            voiceEngine = voiceEngine,
                            backgroundVoiceActive = companionState.voiceServiceActive,
                            backgroundVoiceTranscript = companionState.lastVoiceTranscript,
                            onStartBackgroundVoice = vm::startBackgroundVoiceListening,
                            onStopBackgroundVoice = vm::stopBackgroundVoiceListening,
                            onToggleLanguage = vm::toggleLanguage,
                            onBack = { navigateTo(NexusRoutes.DASHBOARD) },
                            onVoiceNavigate = navigateTo,
                            onSendVoicePrompt = { prompt, cb -> vm.sendChat(prompt, null, cb) }
                        )
                    }

                    // 7. Kali Linux Control
                    composable(NexusRoutes.KALI) {
                        KaliControlScreen(
                            language = prefs.language,
                            savedBaseUrl = prefs.kaliBaseUrl,
                            savedToken = prefs.kaliToken,
                            status = kaliStatus,
                            isBusy = isKaliBusy,
                            logs = kaliLogs,
                            onToggleLanguage = vm::toggleLanguage,
                            onBack = { navController.popBackStack() },
                            onConnectAndTest = vm::saveAndTestKali,
                            onExecuteApprovedCommand = vm::executeApprovedKaliCommand,
                            onUploadFile = vm::uploadFileToKali,
                            onClearLogs = vm::clearKaliLogs
                        )
                    }

                    // 8. Coding Studio
                    composable(NexusRoutes.CODING) {
                        CodingStudioScreen(
                            language = prefs.language,
                            projects = codeProjects,
                            githubUsername = prefs.githubUsername,
                            githubToken = prefs.githubToken,
                            githubRepos = githubRepos,
                            githubStatus = githubStatus,
                            aiOutput = moduleAiOutput["coding"],
                            isAiBusy = isAiBusy,
                            onToggleLanguage = vm::toggleLanguage,
                            onBack = { navController.popBackStack() },
                            onSaveProject = vm::saveCodeProject,
                            onDeleteProject = vm::deleteCodeProject,
                            onExportProject = vm::exportCodeProjectToFile,
                            onAssistCode = vm::assistCode,
                            onFetchGitHubRepos = vm::fetchGitHubRepos
                        )
                    }

                    // 9. Education AI
                    composable(NexusRoutes.EDUCATION) {
                        EducationAiScreen(
                            language = prefs.language,
                            quizScores = quizScores,
                            aiOutput = moduleAiOutput["education"],
                            isAiBusy = isAiBusy,
                            onToggleLanguage = vm::toggleLanguage,
                            onBack = { navController.popBackStack() },
                            onAskTutor = vm::askEducationTutor,
                            onSaveQuizScore = vm::saveQuizScore
                        )
                    }

                    // 10. Kisan AI
                    composable(NexusRoutes.KISAN) {
                        KisanAiScreen(
                            language = prefs.language,
                            farmRecords = farmRecords,
                            aiOutput = moduleAiOutput["kisan"],
                            isAiBusy = isAiBusy,
                            onToggleLanguage = vm::toggleLanguage,
                            onBack = { navController.popBackStack() },
                            onAddFarmRecord = vm::addFarmRecord,
                            onDeleteFarmRecord = vm::deleteFarmRecord,
                            onAskCropAdvice = vm::adviseCrop
                        )
                    }

                    // 11. FormSaathi AI
                    composable(NexusRoutes.FORMSAATHI) {
                        FormSaathiScreen(
                            language = prefs.language,
                            reminders = formReminders,
                            aiOutput = moduleAiOutput["formsaathi"],
                            isAiBusy = isAiBusy,
                            onToggleLanguage = vm::toggleLanguage,
                            onBack = { navController.popBackStack() },
                            onAddReminder = vm::addFormReminder,
                            onToggleReminder = vm::toggleFormReminder,
                            onDeleteReminder = vm::deleteFormReminder,
                            onAskFormAi = vm::askFormSaathi,
                            onResizeImage = vm::resizeImageForForm
                        )
                    }

                    // 12. English Learning AI
                    composable(NexusRoutes.ENGLISH) {
                        EnglishLearningScreen(
                            language = prefs.language,
                            voiceEngine = voiceEngine,
                            aiOutput = moduleAiOutput["english"],
                            isAiBusy = isAiBusy,
                            onToggleLanguage = vm::toggleLanguage,
                            onBack = { navController.popBackStack() },
                            onCoachEnglish = vm::coachEnglish
                        )
                    }

                    // 13. GaonConnect
                    composable(NexusRoutes.GAONCONNECT) {
                        GaonConnectScreen(
                            language = prefs.language,
                            businesses = businesses,
                            onToggleLanguage = vm::toggleLanguage,
                            onBack = { navController.popBackStack() },
                            onAddBusiness = vm::addBusiness,
                            onDeleteBusiness = vm::deleteBusiness
                        )
                    }

                    // 14. Creator Studio
                    composable(NexusRoutes.CREATOR) {
                        CreatorStudioScreen(
                            language = prefs.language,
                            aiOutput = moduleAiOutput["creator"],
                            isAiBusy = isAiBusy,
                            onToggleLanguage = vm::toggleLanguage,
                            onBack = { navController.popBackStack() },
                            onGenerateBrief = vm::generateCreativeBrief,
                            onSaveStudioBitmap = vm::saveBitmapToWorkspace
                        )
                    }

                    // 15. Dedicated Profile Screen
                    composable(NexusRoutes.PROFILE) {
                        ProfileScreen(
                            prefs = prefs,
                            chatCount = messages.size,
                            memoryCount = memories.count { it.active },
                            codeCount = codeProjects.size,
                            quizCount = quizScores.size,
                            workspaceFiles = workspaceFiles,
                            onToggleLanguage = vm::toggleLanguage,
                            onUpdateProfile = vm::updateProfile,
                            onOpenSettings = { navigateTo(NexusRoutes.SETTINGS) },
                            onDeleteWorkspaceFile = vm::deleteWorkspaceFile,
                            onRefreshFiles = vm::refreshWorkspaceFiles,
                            onSignOut = {
                                vm.signOut()
                                navController.navigate(NexusRoutes.LOGIN) {
                                    popUpTo(0) { inclusive = true }
                                    launchSingleTop = true
                                }
                            },
                            onBack = { navigateTo(NexusRoutes.DASHBOARD) }
                        )
                    }

                    // 16. Dedicated Settings Screen
                    composable(NexusRoutes.SETTINGS) {
                        SettingsScreen(
                            prefs = prefs,
                            onSetLanguage = vm::setLanguage,
                            onToggleLanguage = vm::toggleLanguage,
                            onSetAutoSpeak = vm::setAutoSpeak,
                            onSetMemoryEnabled = vm::setMemoryEnabled,
                            onClearChat = vm::clearChatHistory,
                            onClearMemories = vm::clearMemories,
                            onClearKaliLogs = vm::clearKaliLogs,
                            onReplayOnboarding = {
                                navController.navigate(NexusRoutes.ONBOARDING) {
                                    launchSingleTop = true
                                }
                            },
                            onNavigate = navigateTo,
                            onBack = { navigateTo(NexusRoutes.DASHBOARD) }
                        )
                    }

                    // 17. Personal AI Companion Hub (Screen Understanding, Context, Privacy & Encrypted Memory)
                    composable(NexusRoutes.COMPANION) {
                        CompanionHubScreen(
                            language = prefs.language,
                            companionState = companionState,
                            memories = memories,
                            backendUrl = prefs.companionBackendUrl,
                            backendToken = prefs.companionBackendToken,
                            screenAiOutput = moduleAiOutput["companion_screen"],
                            isAiBusy = isAiBusy,
                            voiceEngine = voiceEngine,
                            onToggleLanguage = vm::toggleLanguage,
                            onBack = { navController.popBackStack() },
                            onOpenCameraVision = { navigateTo(NexusRoutes.CAMERA_VISION) },
                            onStartScreenSharing = vm::startScreenSharing,
                            onCaptureScreenSnapshot = vm::captureScreenSnapshot,
                            onStopScreenSharing = vm::stopScreenSharing,
                            onSetAccessibilityCapture = vm::setAccessibilityCaptureEnabled,
                            onStartBackgroundVoice = vm::startBackgroundVoiceListening,
                            onStopBackgroundVoice = vm::stopBackgroundVoiceListening,
                            onStopAllMonitoring = vm::stopAllCompanionMonitoring,
                            onAnalyzeScreenContext = { q, cb -> vm.analyzeLiveScreenContext(q, cb) },
                            onAddMemory = vm::addMemory,
                            onEditMemory = vm::editMemory,
                            onToggleMemory = vm::toggleMemory,
                            onDeleteMemory = vm::deleteMemory,
                            onSaveBackendConfig = vm::saveCompanionBackend
                        )
                    }

                    // 18. Live AI Camera Vision (CameraX + Voice Q&A)
                    composable(NexusRoutes.CAMERA_VISION) {
                        CameraVisionScreen(
                            language = prefs.language,
                            aiOutput = moduleAiOutput["camera_vision"],
                            isAiBusy = isAiBusy,
                            voiceEngine = voiceEngine,
                            onToggleLanguage = vm::toggleLanguage,
                            onBack = { navController.popBackStack() },
                            onSetCameraActive = vm::setCameraVisionActive,
                            onAnalyzeCameraFrame = { prompt, w, h, luma, mode, cb ->
                                vm.analyzeCameraVisionFrame(prompt, w, h, luma, mode, cb)
                            }
                        )
                    }
                }
            }
        }
    }
}
