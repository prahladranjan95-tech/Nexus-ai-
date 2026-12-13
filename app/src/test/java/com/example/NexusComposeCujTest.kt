package com.example

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.example.data.local.AppLanguage
import com.example.data.local.UserProfilePrefs
import com.example.data.network.KaliSystemStatus
import com.example.ui.navigation.NexusRoutes
import com.example.ui.screens.*
import com.example.ui.theme.NexusAiTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class NexusComposeCujTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun onboarding_skip_triggersCompletion() {
        var finished = false
        composeRule.setContent {
            NexusAiTheme {
                OnboardingScreen(
                    language = AppLanguage.EN,
                    onToggleLanguage = {},
                    onFinishOnboarding = { finished = true }
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("onboarding_skip_button").performClick()
        composeRule.waitForIdle()
        assertTrue(finished)
    }

    @Test
    fun login_validatesInputAndLaunchesWorkspace() {
        var capturedName = ""
        composeRule.setContent {
            NexusAiTheme {
                LoginScreen(
                    initialLanguage = AppLanguage.EN,
                    onContinue = { name, _, _, _ -> capturedName = name }
                )
            }
        }
        composeRule.waitForIdle()
        // Empty submit should show validation error and not proceed
        composeRule.onNodeWithTag("login_launch_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals("", capturedName)
        composeRule.onNodeWithText("Please enter your name (at least 2 characters).").assertIsDisplayed()

        // Enter valid name and launch
        composeRule.onNodeWithTag("login_name_input").performScrollTo().performTextInput("Prahlad")
        composeRule.onNodeWithTag("login_launch_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals("Prahlad", capturedName)
    }

    @Test
    fun dashboard_routesToModulesProfileAndSettings() {
        val navigated = mutableListOf<String>()
        composeRule.setContent {
            NexusAiTheme {
                DashboardScreen(
                    prefs = UserProfilePrefs(signedIn = true, displayName = "Prahlad", language = AppLanguage.EN),
                    chatCount = 5,
                    memoryCount = 2,
                    codeCount = 3,
                    pendingFormsCount = 1,
                    netFarmProfit = 12000.0,
                    kaliConnected = false,
                    onNavigate = { navigated.add(it) },
                    onToggleLanguage = {}
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("dashboard_profile_button").performClick()
        composeRule.onNodeWithTag("dashboard_settings_button").performClick()
        composeRule.onNodeWithTag("hero_ask_assistant_button").performClick()
        composeRule.waitForIdle()

        assertEquals(
            listOf(NexusRoutes.PROFILE, NexusRoutes.SETTINGS, NexusRoutes.ASSISTANT),
            navigated
        )
    }

    @Test
    fun kaliControl_requiresExplicitUserApprovalBeforeExecution() {
        var executedCommand: String? = null
        composeRule.setContent {
            NexusAiTheme {
                KaliControlScreen(
                    language = AppLanguage.EN,
                    savedBaseUrl = "http://192.168.1.10:8000",
                    savedToken = "",
                    status = KaliSystemStatus(connected = false),
                    isBusy = false,
                    logs = emptyList(),
                    onToggleLanguage = {},
                    onBack = {},
                    onConnectAndTest = { _, _ -> },
                    onExecuteApprovedCommand = { executedCommand = it },
                    onUploadFile = { _, _ -> },
                    onClearLogs = {}
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("kali_command_input").performScrollTo().performTextInput("uname -a")
        composeRule.onNodeWithTag("kali_review_exec_button").performScrollTo().performClick()
        composeRule.waitForIdle()

        // Must NOT have executed yet before user clicks Approve & Run
        assertEquals(null, executedCommand)

        // Confirm explicit approval dialog
        composeRule.onNodeWithTag("kali_confirm_exec_button").performClick()
        composeRule.waitForIdle()
        assertEquals("uname -a", executedCommand)
    }

    @Test
    fun kisanAi_calculatesNpkAndAddsLedgerEntry() {
        var addedTitle = ""
        var addedAmount = 0.0
        composeRule.setContent {
            NexusAiTheme {
                KisanAiScreen(
                    language = AppLanguage.EN,
                    farmRecords = emptyList(),
                    aiOutput = null,
                    isAiBusy = false,
                    onToggleLanguage = {},
                    onBack = {},
                    onAddFarmRecord = { title, _, _, amt, _ ->
                        addedTitle = title
                        addedAmount = amt
                    },
                    onDeleteFarmRecord = {},
                    onAskCropAdvice = { _, _ -> }
                )
            }
        }
        composeRule.waitForIdle()
        // Scroll past farmer hero banner to NPK calculator and update field area to 2 acres
        composeRule.onNode(hasScrollToNodeAction()).performScrollToNode(hasTestTag("kisan_area_input"))
        composeRule.onNodeWithTag("kisan_area_input").performScrollTo().performTextClearance()
        composeRule.onNodeWithTag("kisan_area_input").performTextInput("2")
        composeRule.waitForIdle()
        composeRule.onNodeWithText("220.0 kg", substring = true).performScrollTo().assertIsDisplayed()

        // Switch to Profit & Loss tab and add an expense entry
        composeRule.onNodeWithText("Profit & Loss").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("kisan_ledger_title").performScrollTo().performTextInput("Urea Bags")
        composeRule.onNodeWithTag("kisan_ledger_amount").performScrollTo().performTextInput("1200")
        composeRule.onNodeWithTag("kisan_ledger_add_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals("Urea Bags", addedTitle)
        assertEquals(1200.0, addedAmount, 0.01)
    }

    @Test
    fun settings_switchesLanguageToHindi() {
        var selectedLang = AppLanguage.EN
        composeRule.setContent {
            NexusAiTheme {
                SettingsScreen(
                    prefs = UserProfilePrefs(language = AppLanguage.EN),
                    onSetLanguage = { selectedLang = it },
                    onToggleLanguage = {},
                    onSetAutoSpeak = {},
                    onSetMemoryEnabled = {},
                    onClearChat = {},
                    onClearMemories = {},
                    onClearKaliLogs = {},
                    onReplayOnboarding = {},
                    onNavigate = {},
                    onBack = {}
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_lang_hi").performClick()
        composeRule.waitForIdle()
        assertEquals(AppLanguage.HI, selectedLang)
    }

    @Test
    fun companionHub_requiresConsentAndSupportsStopAllAndMemoryVault() {
        var accessibilityEnabled = false
        var stoppedAll = false
        var savedFact = ""
        val appContext = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
        val voice = com.example.utils.VoiceEngine(appContext)
        try {
            composeRule.setContent {
                NexusAiTheme {
                    CompanionHubScreen(
                        language = AppLanguage.EN,
                        companionState = com.example.companion.CompanionLiveState(screenSharingActive = true),
                        memories = emptyList(),
                        backendUrl = "",
                        backendToken = "",
                        screenAiOutput = null,
                        isAiBusy = false,
                        voiceEngine = voice,
                        onToggleLanguage = {},
                        onBack = {},
                        onOpenCameraVision = {},
                        onStartScreenSharing = { _, _ -> },
                        onCaptureScreenSnapshot = {},
                        onStopScreenSharing = {},
                        onSetAccessibilityCapture = { accessibilityEnabled = it },
                        onStartBackgroundVoice = {},
                        onStopBackgroundVoice = {},
                        onStopAllMonitoring = { stoppedAll = true },
                        onAnalyzeScreenContext = { _, _ -> },
                        onAddMemory = { fact, _ -> savedFact = fact },
                        onEditMemory = { _, _, _ -> },
                        onToggleMemory = { _, _ -> },
                        onDeleteMemory = {},
                        onSaveBackendConfig = { _, _ -> }
                    )
                }
            }
            composeRule.waitForIdle()

            // Switch to Privacy & Sensors tab -> test Stop All & explicit Accessibility consent
            composeRule.onNodeWithTag("companion_tab_privacy").performClick()
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("companion_stop_all_button").performScrollTo().performClick()
            composeRule.waitForIdle()
            assertTrue(stoppedAll)

            composeRule.onNodeWithTag("privacy_toggle_accessibility").performScrollTo().performClick()
            composeRule.waitForIdle()
            // Must wait for explicit consent dialog
            assertEquals(false, accessibilityEnabled)
            composeRule.onNodeWithTag("consent_confirm_accessibility").performClick()
            composeRule.waitForIdle()
            assertEquals(true, accessibilityEnabled)

            // Switch to Memory Vault tab and save an encrypted memory
            composeRule.onNodeWithTag("companion_tab_memory").performClick()
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("memory_vault_add_input").performScrollTo().performTextInput("Prefers Hindi explanations")
            composeRule.onNodeWithTag("memory_vault_save_button").performScrollTo().performClick()
            composeRule.waitForIdle()
            assertEquals("Prefers Hindi explanations", savedFact)
        } finally {
            voice.release()
        }
    }

    @Test
    fun cameraVision_neverActivatesCameraWithoutExplicitConsent() {
        var cameraActivated = false
        val appContext = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
        val voice = com.example.utils.VoiceEngine(appContext)
        try {
            composeRule.setContent {
                NexusAiTheme {
                    CameraVisionScreen(
                        language = AppLanguage.EN,
                        aiOutput = null,
                        isAiBusy = false,
                        voiceEngine = voice,
                        onToggleLanguage = {},
                        onBack = {},
                        onSetCameraActive = { cameraActivated = it },
                        onAnalyzeCameraFrame = { _, _, _, _, _, _ -> }
                    )
                }
            }
            composeRule.waitForIdle()
            assertEquals(false, cameraActivated)
            composeRule.onNodeWithTag("camera_vision_consent_start_button").assertIsDisplayed()
        } finally {
            voice.release()
        }
    }
}
