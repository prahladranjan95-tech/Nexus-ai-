package com.example.ui.screens

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.companion.CompanionLiveState
import com.example.data.ai.AiResponse
import com.example.data.local.AiMemoryEntity
import com.example.data.local.AppLanguage
import com.example.ui.components.*
import com.example.ui.localization.bi
import com.example.ui.theme.*
import com.example.utils.VoiceEngine

@Composable
fun CompanionHubScreen(
    language: AppLanguage,
    companionState: CompanionLiveState,
    memories: List<AiMemoryEntity>,
    backendUrl: String,
    backendToken: String,
    screenAiOutput: AiResponse?,
    isAiBusy: Boolean,
    voiceEngine: VoiceEngine,
    onToggleLanguage: () -> Unit,
    onBack: () -> Unit,
    onOpenCameraVision: () -> Unit,
    onStartScreenSharing: (Int, Intent) -> Unit,
    onCaptureScreenSnapshot: () -> Unit,
    onStopScreenSharing: () -> Unit,
    onSetAccessibilityCapture: (Boolean) -> Unit,
    onStartBackgroundVoice: () -> Unit,
    onStopBackgroundVoice: () -> Unit,
    onStopAllMonitoring: () -> Unit,
    onAnalyzeScreenContext: (String, (String) -> Unit) -> Unit,
    onAddMemory: (String, String) -> Unit,
    onEditMemory: (Long, String, String) -> Unit,
    onToggleMemory: (Long, Boolean) -> Unit,
    onDeleteMemory: (Long) -> Unit,
    onSaveBackendConfig: (String, String) -> Unit
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var screenQuestion by remember { mutableStateOf("") }
    var statusNotice by remember { mutableStateOf<String?>(null) }

    // Consent dialogs
    var showScreenConsentDialog by remember { mutableStateOf(false) }
    var showAccessibilityConsentDialog by remember { mutableStateOf(false) }

    // Memory UI state
    var memoryQuery by remember { mutableStateOf("") }
    var newMemoryText by remember { mutableStateOf("") }
    var newMemoryCategory by remember { mutableStateOf("Preference") }
    var editingMemory by remember { mutableStateOf<AiMemoryEntity?>(null) }

    // Optional HTTPS backend config state
    var customUrl by remember(backendUrl) { mutableStateOf(backendUrl) }
    var customToken by remember(backendToken) { mutableStateOf(backendToken) }

    val screenCaptureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val data = result.data
        if (result.resultCode == Activity.RESULT_OK && data != null) {
            onStartScreenSharing(result.resultCode, data)
            statusNotice = bi(language, "Screen sharing enabled with persistent notification.", "स्क्रीन शेयरिंग सक्रिय हो गई है।")
        } else {
            statusNotice = bi(language, "Screen sharing consent cancelled.", "स्क्रीन शेयरिंग अनुमति रद्द की गई।")
        }
    }

    val voicePermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val audioGranted = grants[Manifest.permission.RECORD_AUDIO] == true
        if (audioGranted) {
            onStartBackgroundVoice()
            statusNotice = bi(language, "Hands-free voice foreground service active.", "हैंड्स-फ़्री वॉइस सेवा सक्रिय है।")
        } else {
            statusNotice = bi(language, "Microphone permission is required for Voice Listening.", "वॉइस लिसनिंग के लिए माइक्रोफ़ोन अनुमति आवश्यक है।")
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .navigationBarsPadding()
            .testTag("companion_hub_screen")
    ) {
        NexusModuleTopBar(
            title = bi(language, "AI Companion Hub", "पर्सनल AI कंपैनियन"),
            subtitle = bi(language, "Screen • Vision • Voice • Encrypted Memory", "स्क्रीन • कैमरा • वॉइस • एन्क्रिप्टेड मेमोरी"),
            language = language,
            onToggleLanguage = onToggleLanguage,
            onBack = onBack
        )

        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = NexusDeepSpace,
            contentColor = NeonCyan
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text(bi(language, "Screen & Context", "स्क्रीन व संदर्भ")) },
                modifier = Modifier.testTag("companion_tab_screen")
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text(bi(language, "Privacy & Sensors", "गोपनीयता नियंत्रण")) },
                modifier = Modifier.testTag("companion_tab_privacy")
            )
            Tab(
                selected = selectedTab == 2,
                onClick = { selectedTab = 2 },
                text = { Text(bi(language, "Memory Vault", "मेमोरी वॉल्ट")) },
                modifier = Modifier.testTag("companion_tab_memory")
            )
        }

        if (statusNotice != null) {
            Text(
                text = statusNotice!!,
                style = MaterialTheme.typography.bodySmall,
                color = NeonCyan,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
            )
        }

        when (selectedTab) {
            0 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Hero Companion Card
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth(), accentColor = NeonCyan, secondaryAccent = NeonPurple) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                NexusMascotAvatar(size = 76.dp)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = bi(language, "Personal AI Companion", "पर्सनल AI कंपैनियन"),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = NeonCyan
                                    )
                                    Text(
                                        text = if (companionState.anyMonitoringActive) {
                                            bi(
                                                language,
                                                "Active sensors: ${companionState.activeSensorLabels.joinToString(", ")}",
                                                "सक्रिय सेंसर: ${companionState.activeSensorLabels.joinToString(", ")}"
                                            )
                                        } else {
                                            bi(
                                                language,
                                                "All sensors OFF. Enable only what you need with explicit consent.",
                                                "सभी सेंसर बंद हैं। केवल अपनी अनुमति से आवश्यक सेंसर चालू करें।"
                                            )
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (companionState.anyMonitoringActive) NeonEmerald else NexusTextSecondary
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                NeonButton(
                                    text = bi(language, "AI Camera Vision", "AI कैमरा विज़न"),
                                    icon = Icons.Default.Visibility,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("companion_open_camera_button"),
                                    onClick = onOpenCameraVision
                                )
                                OutlinedButton(
                                    onClick = {
                                        if (companionState.screenSharingActive) onStopScreenSharing()
                                        else showScreenConsentDialog = true
                                    },
                                    border = BorderStroke(
                                        1.dp,
                                        if (companionState.screenSharingActive) NeonCrimson else NeonCyan
                                    ),
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("companion_quick_screen_button")
                                ) {
                                    Icon(
                                        imageVector = if (companionState.screenSharingActive) Icons.Default.StopScreenShare else Icons.Default.ScreenShare,
                                        contentDescription = null,
                                        tint = if (companionState.screenSharingActive) NeonCrimson else NeonCyan
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (companionState.screenSharingActive) bi(language, "Stop Share", "बंद करें")
                                        else bi(language, "Share Screen", "स्क्रीन शेयर"),
                                        color = NexusTextPrimary
                                    )
                                }
                            }
                        }
                    }

                    // Smart Context Awareness Live Card
                    item {
                        GlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            accentColor = if (companionState.sensitiveAppBlocked) NeonAmber else NeonEmerald
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = bi(language, "Smart Context Awareness", "स्मार्ट संदर्भ पहचान"),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = NeonEmerald
                                )
                                Surface(
                                    shape = RoundedCornerShape(99.dp),
                                    color = (if (companionState.accessibilityCaptureEnabled) NeonEmerald else NexusGlassBorder).copy(alpha = 0.22f)
                                ) {
                                    Text(
                                        text = if (companionState.accessibilityCaptureEnabled) "OPT-IN ON" else "OFF",
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (companionState.accessibilityCaptureEnabled) NeonEmerald else NexusTextMuted
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = bi(
                                    language,
                                    "Active App: ${companionState.activePackageName.ifBlank { "None (Permission off or Idle)" }} • Mode: ${companionState.activeAppCategory}",
                                    "सक्रिय ऐप: ${companionState.activePackageName.ifBlank { "कोई नहीं" }} • गतिविधि: ${companionState.activeAppCategory}"
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = NexusTextSecondary
                            )
                            if (companionState.lastScreenFrameInfo.isNotBlank()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "📺 ${companionState.lastScreenFrameInfo}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = NeonCyan
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = (if (companionState.sensitiveAppBlocked) NeonCrimson else NeonEmerald).copy(alpha = 0.14f),
                                border = BorderStroke(
                                    1.dp,
                                    (if (companionState.sensitiveAppBlocked) NeonCrimson else NeonEmerald).copy(alpha = 0.45f)
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Shield,
                                        contentDescription = null,
                                        tint = if (companionState.sensitiveAppBlocked) NeonCrimson else NeonEmerald,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = if (companionState.sensitiveAppBlocked) {
                                            bi(
                                                language,
                                                "Sensitive app detected (banking/OTP/private chat) — screen reading automatically paused.",
                                                "संवेदनशील ऐप (बैंकिंग/OTP/निजी चैट) मिला — स्क्रीन रीडिंग स्वतः रोकी गई।"
                                            )
                                        } else {
                                            bi(
                                                language,
                                                "Privacy Guard active • Passwords, OTPs, banking & private chats blocked (${companionState.redactedItemsCount} items redacted).",
                                                "गोपनीयता सुरक्षा सक्रिय • पासवर्ड, OTP व बैंकिंग ब्लॉक (${companionState.redactedItemsCount} आइटम सुरक्षित)।"
                                            )
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = NexusTextPrimary
                                    )
                                }
                            }

                            if (companionState.detectedButtons.isNotEmpty() || companionState.detectedScreenTexts.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = bi(
                                        language,
                                        "Detected visible buttons: ${companionState.detectedButtons.take(6).joinToString(", ").ifBlank { "—" }}",
                                        "पहचाने गए बटन: ${companionState.detectedButtons.take(6).joinToString(", ").ifBlank { "—" }}"
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NeonVioletGlow
                                )
                            }
                        }
                    }

                    // Real-Time Screen Explanation & Assistance
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth(), accentColor = NeonPurple) {
                            Text(
                                text = bi(language, "Live Screen Explanation", "लाइव स्क्रीन व्याख्या"),
                                style = MaterialTheme.typography.titleMedium,
                                color = NeonVioletGlow
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = screenQuestion,
                                onValueChange = { screenQuestion = it },
                                label = { Text(bi(language, "Ask about your screen (typing, coding, study, form...)", "स्क्रीन के बारे में पूछें (कोडिंग, पढ़ाई, फॉर्म...)")) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("companion_screen_question_input")
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                NeonButton(
                                    text = bi(language, "Explain Screen", "स्क्रीन समझाएँ"),
                                    icon = Icons.Default.AutoAwesome,
                                    enabled = !isAiBusy,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("companion_analyze_screen_button"),
                                    onClick = {
                                        if (companionState.screenSharingActive) onCaptureScreenSnapshot()
                                        onAnalyzeScreenContext(screenQuestion) { reply ->
                                            voiceEngine.speak(reply, language)
                                        }
                                    }
                                )
                                if (companionState.screenSharingActive) {
                                    OutlinedButton(
                                        onClick = onCaptureScreenSnapshot,
                                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                                    ) {
                                        Icon(Icons.Default.ScreenshotMonitor, contentDescription = "Capture Frame", tint = NeonCyan)
                                    }
                                }
                            }
                            if (screenAiOutput != null) {
                                Spacer(modifier = Modifier.height(10.dp))
                                AiFirebaseNoticeBanner(language = language)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = screenAiOutput.text,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = NexusTextPrimary
                                )
                            }
                        }
                    }
                }
            }

            1 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Master Emergency Stop Card
                    item {
                        GlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            accentColor = if (companionState.anyMonitoringActive) NeonCrimson else NeonEmerald
                        ) {
                            Text(
                                text = bi(language, "Privacy & Sensor Command Center", "गोपनीयता और सेंसर नियंत्रण केंद्र"),
                                style = MaterialTheme.typography.titleMedium,
                                color = if (companionState.anyMonitoringActive) NeonCrimson else NeonEmerald
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = bi(
                                    language,
                                    "Every sensor has an independent switch, explicit user consent, and an instant kill switch. Nothing is ever recorded or uploaded secretly.",
                                    "हर सेंसर का अलग स्विच और स्पष्ट अनुमति है। कुछ भी गुप्त रूप से रिकॉर्ड या अपलोड नहीं होता।"
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = NexusTextSecondary
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            NeonButton(
                                text = bi(language, "STOP ALL MONITORING IMMEDIATELY", "सभी मॉनिटरिंग तुरंत बंद करें"),
                                icon = Icons.Default.Security,
                                accentStart = NeonCrimson,
                                accentEnd = NeonAmber,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("companion_stop_all_button"),
                                onClick = {
                                    onStopAllMonitoring()
                                    statusNotice = bi(language, "All monitoring stopped immediately.", "सभी मॉनिटरिंग तुरंत बंद कर दी गई हैं।")
                                }
                            )
                        }
                    }

                    // 4 Separate Sensor Switches
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth(), accentColor = NeonCyan) {
                            SensorToggleRow(
                                title = bi(language, "1. Live Screen Sharing", "1. लाइव स्क्रीन शेयरिंग"),
                                subtitle = bi(
                                    language,
                                    "Uses Android MediaProjection with consent & visible notification. Captures frames on demand only.",
                                    "Android MediaProjection और स्थायी नोटिफ़िकेशन के साथ। केवल आपके अनुरोध पर स्क्रीन फ़्रेम लेता है।"
                                ),
                                checked = companionState.screenSharingActive,
                                tag = "privacy_toggle_screen",
                                onToggle = { turnOn ->
                                    if (turnOn) showScreenConsentDialog = true
                                    else onStopScreenSharing()
                                }
                            )
                            HorizontalDivider(color = NexusGlassBorder, modifier = Modifier.padding(vertical = 8.dp))

                            SensorToggleRow(
                                title = bi(language, "2. Accessibility Context", "2. एक्सेसिबिलिटी संदर्भ"),
                                subtitle = bi(
                                    language,
                                    if (companionState.accessibilityServiceConnected)
                                        "Android Accessibility Service CONNECTED • Sensitive apps & passwords auto-blocked."
                                    else
                                        "Android Accessibility Service not enabled in system settings yet.",
                                    if (companionState.accessibilityServiceConnected)
                                        "Android एक्सेसिबिलिटी सेवा जुड़ी हुई है • संवेदनशील ऐप और पासवर्ड ब्लॉक।"
                                    else
                                        "सिस्टम सेटिंग्स में एक्सेसिबिलिटी सेवा अभी बंद है।"
                                ),
                                checked = companionState.accessibilityCaptureEnabled,
                                tag = "privacy_toggle_accessibility",
                                onToggle = { turnOn ->
                                    if (turnOn) showAccessibilityConsentDialog = true
                                    else onSetAccessibilityCapture(false)
                                }
                            )
                            OutlinedButton(
                                onClick = {
                                    runCatching {
                                        context.startActivity(
                                            Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                        )
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 6.dp)
                                    .testTag("privacy_open_accessibility_settings")
                            ) {
                                Icon(Icons.Default.AccessibilityNew, contentDescription = null, tint = NeonCyan)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(bi(language, "Open Android Accessibility Settings", "Android एक्सेसिबिलिटी सेटिंग्स खोलें"), color = NeonCyan)
                            }

                            HorizontalDivider(color = NexusGlassBorder, modifier = Modifier.padding(vertical = 10.dp))

                            SensorToggleRow(
                                title = bi(language, "3. AI Camera Vision", "3. AI कैमरा विज़न"),
                                subtitle = bi(
                                    language,
                                    "CameraX live preview runs only when explicitly launched inside Camera Vision screen.",
                                    "CameraX केवल आपके द्वारा कैमरा विज़न खोलने और अनुमति देने पर सक्रिय होता है।"
                                ),
                                checked = companionState.cameraVisionActive,
                                tag = "privacy_toggle_camera",
                                onToggle = { turnOn ->
                                    if (turnOn) onOpenCameraVision()
                                    else onStopAllMonitoring()
                                }
                            )

                            HorizontalDivider(color = NexusGlassBorder, modifier = Modifier.padding(vertical = 8.dp))

                            SensorToggleRow(
                                title = bi(language, "4. Hands-Free Voice Service", "4. हैंड्स-फ़्री वॉइस सेवा"),
                                subtitle = bi(
                                    language,
                                    "Runs with a persistent notification for Hindi/English voice listening. Tap Stop anytime.",
                                    "हिन्दी/अंग्रेज़ी वॉइस सुनने के लिए स्थायी नोटिफ़िकेशन के साथ। कभी भी बंद करें।"
                                ),
                                checked = companionState.voiceServiceActive,
                                tag = "privacy_toggle_voice",
                                onToggle = { turnOn ->
                                    if (turnOn) {
                                        val needed = buildList {
                                            if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
                                                add(Manifest.permission.RECORD_AUDIO)
                                            }
                                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                                            ) {
                                                add(Manifest.permission.POST_NOTIFICATIONS)
                                            }
                                        }
                                        if (needed.isEmpty()) onStartBackgroundVoice()
                                        else voicePermLauncher.launch(needed.toTypedArray())
                                    } else {
                                        onStopBackgroundVoice()
                                    }
                                }
                            )
                        }
                    }

                    // Encryption & Secure Backend Card
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth(), accentColor = NeonPurple) {
                            Text(
                                text = bi(language, "Encrypted Storage & Secure Backend", "एन्क्रिप्टेड स्टोरेज और सुरक्षित बैकएंड"),
                                style = MaterialTheme.typography.titleMedium,
                                color = NeonVioletGlow
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = bi(
                                    language,
                                    "• Stored memories & API tokens are encrypted at rest with Android Keystore (AES-256-GCM).\n• Optional HTTPS FastAPI Companion Server URL (never hardcoded in APK):",
                                    "• आपकी मेमोरी और टोकन Android Keystore (AES-256-GCM) से एन्क्रिप्टेड हैं।\n• वैकल्पिक HTTPS बैकएंड सर्वर URL:"
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = NexusTextSecondary
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = customUrl,
                                onValueChange = { customUrl = it },
                                label = { Text("HTTPS Backend URL (Optional)") },
                                placeholder = { Text("https://api.your-nexus-server.com") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = customToken,
                                onValueChange = { customToken = it },
                                label = { Text("Bearer Token (Encrypted at Rest)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            OutlinedButton(
                                onClick = {
                                    if (customUrl.isBlank() || customUrl.startsWith("https://")) {
                                        onSaveBackendConfig(customUrl, customToken)
                                        statusNotice = bi(language, "Encrypted backend configuration saved.", "एन्क्रिप्टेड बैकएंड सेटिंग सहेजी गई।")
                                    } else {
                                        statusNotice = bi(language, "Use HTTPS (https://) for secure backend endpoints.", "सुरक्षित कनेक्शन के लिए HTTPS (https://) का उपयोग करें।")
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(bi(language, "Save Encrypted Backend Config", "एन्क्रिप्टेड सेटिंग सहेजें"), color = NeonCyan)
                            }
                        }
                    }
                }
            }

            2 -> {
                val filteredMemories = remember(memories, memoryQuery) {
                    if (memoryQuery.isBlank()) memories
                    else memories.filter {
                        it.fact.contains(memoryQuery, ignoreCase = true) ||
                            it.category.contains(memoryQuery, ignoreCase = true)
                    }
                }
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth(), accentColor = NeonEmerald) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.Lock, contentDescription = null, tint = NeonEmerald, modifier = Modifier.size(18.dp))
                                Text(
                                    text = bi(language, "AES-256-GCM Encrypted AI Memory Vault", "AES-256-GCM एन्क्रिप्टेड AI मेमोरी वॉल्ट"),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = NeonEmerald
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = newMemoryText,
                                onValueChange = { newMemoryText = it },
                                label = { Text(bi(language, "Add preference, task, or personal fact", "पसंद, कार्य या महत्वपूर्ण जानकारी जोड़ें")) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("memory_vault_add_input")
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf("Preference", "Task", "Study", "Work", "Personal").forEach { cat ->
                                    FilterChip(
                                        selected = newMemoryCategory == cat,
                                        onClick = { newMemoryCategory = cat },
                                        label = { Text(cat) }
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            NeonButton(
                                text = bi(language, "Save Encrypted Memory", "एन्क्रिप्टेड मेमोरी सहेजें"),
                                icon = Icons.Default.Add,
                                enabled = newMemoryText.isNotBlank(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("memory_vault_save_button"),
                                onClick = {
                                    onAddMemory(newMemoryText, newMemoryCategory)
                                    newMemoryText = ""
                                }
                            )
                        }
                    }

                    item {
                        OutlinedTextField(
                            value = memoryQuery,
                            onValueChange = { memoryQuery = it },
                            label = { Text(bi(language, "Search saved memories...", "सहेजी गई मेमोरी खोजें...")) },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = NeonCyan) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    if (filteredMemories.isEmpty()) {
                        item {
                            GlassCard(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = bi(
                                        language,
                                        "No saved memories yet. Add user-approved preferences or tasks above to personalize Nexus AI.",
                                        "अभी कोई मेमोरी नहीं सहेजी गई है। ऊपर अपनी पसंद या कार्य जोड़ें।"
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = NexusTextSecondary
                                )
                            }
                        }
                    } else {
                        items(filteredMemories, key = { it.id }) { mem ->
                            GlassCard(
                                modifier = Modifier.fillMaxWidth(),
                                accentColor = if (mem.active) NeonCyan else NexusGlassBorder,
                                contentPadding = PaddingValues(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = mem.active,
                                        onCheckedChange = { onToggleMemory(mem.id, it) }
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = mem.fact,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = NexusTextPrimary
                                        )
                                        Text(
                                            text = "${mem.category} • Encrypted",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = NeonVioletGlow
                                        )
                                    }
                                    IconButton(
                                        onClick = { editingMemory = mem },
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("memory_edit_${mem.id}")
                                    ) {
                                        Icon(Icons.Default.Edit, contentDescription = "Edit memory", tint = NeonCyan)
                                    }
                                    IconButton(
                                        onClick = { onDeleteMemory(mem.id) },
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("memory_delete_${mem.id}")
                                    ) {
                                        Icon(Icons.Default.DeleteOutline, contentDescription = "Delete memory", tint = NeonCrimson)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Explicit Screen Sharing Consent Dialog
    if (showScreenConsentDialog) {
        AlertDialog(
            onDismissRequest = { showScreenConsentDialog = false },
            containerColor = NexusDeepSpace,
            title = {
                Text(bi(language, "Screen Sharing Consent", "स्क्रीन शेयरिंग अनुमति"), color = NeonCyan)
            },
            text = {
                Text(
                    text = bi(
                        language,
                        "Nexus AI will request Android Screen Capture permission. Snapshots are analyzed only when you tap 'Explain Screen', a persistent notification remains visible, and you can tap STOP ALL anytime. Never secretly records or uploads video.",
                        "नेक्सस AI स्क्रीन कैप्चर की अनुमति माँगेगा। केवल 'स्क्रीन समझाएँ' दबाने पर विश्लेषण होगा और स्थायी नोटिफ़िकेशन दिखेगा। आप कभी भी बंद कर सकते हैं।"
                    ),
                    color = NexusTextPrimary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showScreenConsentDialog = false
                        val mgr = context.getSystemService(Context.MEDIA_PROJECTION_SERVICE) as? MediaProjectionManager
                        if (mgr != null) {
                            screenCaptureLauncher.launch(mgr.createScreenCaptureIntent())
                        }
                    },
                    modifier = Modifier.testTag("consent_confirm_screen_share")
                ) {
                    Text(bi(language, "I Consent & Continue", "मैं सहमत हूँ"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showScreenConsentDialog = false }) {
                    Text(bi(language, "Cancel", "रद्द करें"))
                }
            }
        )
    }

    // Explicit Accessibility Safeguard Consent Dialog
    if (showAccessibilityConsentDialog) {
        AlertDialog(
            onDismissRequest = { showAccessibilityConsentDialog = false },
            containerColor = NexusDeepSpace,
            title = {
                Text(bi(language, "Accessibility Safeguard Consent", "एक्सेसिबिलिटी सुरक्षा अनुमति"), color = NeonEmerald)
            },
            text = {
                Text(
                    text = bi(
                        language,
                        "When enabled, Nexus AI reads only visible non-sensitive text and buttons to assist with typing, coding, studying, and browsing. Passwords, OTPs, banking/UPI apps, and private messages are strictly blocked.",
                        "सक्रिय करने पर नेक्सस AI केवल सामान्य दृश्य टेक्स्ट व बटन पढ़कर मदद करेगा। पासवर्ड, OTP, बैंकिंग व निजी चैट स्वतः ब्लॉक रहते हैं।"
                    ),
                    color = NexusTextPrimary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showAccessibilityConsentDialog = false
                        onSetAccessibilityCapture(true)
                        if (!companionState.accessibilityServiceConnected) {
                            statusNotice = bi(
                                language,
                                "In-app switch enabled. Also enable 'Nexus AI Screen Context Companion' in Android Accessibility Settings.",
                                "ऐप स्विच चालू है। अब Android एक्सेसिबिलिटी सेटिंग्स में नेक्सस सेवा सक्षम करें।"
                            )
                        }
                    },
                    modifier = Modifier.testTag("consent_confirm_accessibility")
                ) {
                    Text(bi(language, "Enable Context Guard", "सक्रिय करें"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showAccessibilityConsentDialog = false }) {
                    Text(bi(language, "Cancel", "रद्द करें"))
                }
            }
        )
    }

    // Edit Memory Dialog
    editingMemory?.let { mem ->
        var editFact by remember(mem.id) { mutableStateOf(mem.fact) }
        var editCat by remember(mem.id) { mutableStateOf(mem.category) }
        AlertDialog(
            onDismissRequest = { editingMemory = null },
            containerColor = NexusDeepSpace,
            title = { Text(bi(language, "Edit Encrypted Memory", "मेमोरी संपादित करें"), color = NeonCyan) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = editFact,
                        onValueChange = { editFact = it },
                        label = { Text(bi(language, "Memory Fact", "मेमोरी विवरण")) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("memory_edit_input")
                    )
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("Preference", "Task", "Study", "Work", "Personal").forEach { cat ->
                            FilterChip(selected = editCat == cat, onClick = { editCat = cat }, label = { Text(cat) })
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (editFact.isNotBlank()) {
                            onEditMemory(mem.id, editFact, editCat)
                        }
                        editingMemory = null
                    },
                    modifier = Modifier.testTag("memory_edit_confirm_button")
                ) {
                    Text(bi(language, "Save", "सहेजें"))
                }
            },
            dismissButton = {
                TextButton(onClick = { editingMemory = null }) {
                    Text(bi(language, "Cancel", "रद्द करें"))
                }
            }
        )
    }
}

@Composable
private fun SensorToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    tag: String,
    onToggle: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = NexusTextPrimary, fontWeight = FontWeight.SemiBold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = NexusTextSecondary)
        }
        Switch(
            checked = checked,
            onCheckedChange = onToggle,
            modifier = Modifier.testTag(tag)
        )
    }
}
