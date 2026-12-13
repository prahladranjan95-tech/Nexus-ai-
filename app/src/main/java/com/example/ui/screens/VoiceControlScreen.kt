package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.local.AppLanguage
import com.example.ui.components.*
import com.example.ui.localization.bi
import com.example.ui.theme.*
import com.example.utils.VoiceEngine

@Composable
fun VoiceControlScreen(
    language: AppLanguage,
    voiceEngine: VoiceEngine,
    backgroundVoiceActive: Boolean = false,
    backgroundVoiceTranscript: String = "",
    onStartBackgroundVoice: () -> Unit = {},
    onStopBackgroundVoice: () -> Unit = {},
    onToggleLanguage: () -> Unit,
    onBack: () -> Unit,
    onVoiceNavigate: (String) -> Unit,
    onSendVoicePrompt: (String, (String) -> Unit) -> Unit
) {
    val context = LocalContext.current
    var isListening by remember { mutableStateOf(false) }
    var continuousMode by remember { mutableStateOf(true) }
    var audioLevel by remember { mutableFloatStateOf(0f) }
    var transcript by remember { mutableStateOf("") }
    var lastReply by remember { mutableStateOf("") }
    var statusMessage by remember {
        mutableStateOf(
            bi(language, "Tap the neural orb to speak or say 'Open Coding'", "बोलने के लिए ऑर्ब टैप करें या कहें 'कोडिंग खोलो'")
        )
    }

    val animatedLevel by animateFloatAsState(targetValue = audioLevel, label = "voice_rms")

    lateinit var startListenCycle: () -> Unit
    startListenCycle = {
        isListening = true
        statusMessage = bi(language, "Listening...", "सुन रहा हूँ...")
        voiceEngine.startListening(
            language = language,
            onRmsChanged = { audioLevel = it },
            onPartial = { transcript = it },
            onFinal = { finalText ->
                isListening = false
                transcript = finalText
                val navRoute = VoiceEngine.detectNavigationRoute(finalText)
                if (navRoute != null) {
                    val announce = bi(language, "Opening requested module.", "अनुरोधित मॉड्यूल खोल रहा हूँ।")
                    statusMessage = announce
                    voiceEngine.speak(announce, language)
                    onVoiceNavigate(navRoute)
                } else {
                    statusMessage = bi(language, "Processing voice prompt...", "उत्तर तैयार किया जा रहा है...")
                    onSendVoicePrompt(finalText) { reply ->
                        lastReply = reply
                        statusMessage = bi(language, "Speaking response...", "उत्तर सुना रहा हूँ...")
                        voiceEngine.speak(reply, language) {
                            if (continuousMode) {
                                startListenCycle()
                            } else {
                                statusMessage = bi(language, "Tap orb to speak again", "फिर बोलने के लिए ऑर्ब टैप करें")
                            }
                        }
                    }
                }
            },
            onError = { err ->
                isListening = false
                statusMessage = err
            }
        )
    }

    val micPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) startListenCycle()
        else statusMessage = bi(language, "Microphone permission is needed for Voice Control.", "वॉइस कंट्रोल के लिए माइक्रोफ़ोन अनुमति आवश्यक है।")
    }

    val bgVoicePermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        if (grants[Manifest.permission.RECORD_AUDIO] == true) {
            onStartBackgroundVoice()
            statusMessage = bi(language, "Hands-free background voice service active.", "हैंड्स-फ़्री बैकग्राउंड वॉइस सेवा सक्रिय है।")
        } else {
            statusMessage = bi(language, "Microphone permission is required.", "माइक्रोफ़ोन अनुमति आवश्यक है।")
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            voiceEngine.stopListening()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
    ) {
        NexusModuleTopBar(
            title = bi(language, "Voice Control Hub", "वॉइस कंट्रोल हब"),
            subtitle = bi(language, "Continuous Talk • Voice Navigation", "निरंतर बातचीत • वॉइस नेविगेशन"),
            language = language,
            onToggleLanguage = onToggleLanguage,
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(8.dp))
            AiFirebaseNoticeBanner(language = language)
            Spacer(modifier = Modifier.height(22.dp))

            // Animated Voice Waveform + 3D Avatar Orb
            Box(
                modifier = Modifier
                    .size(210.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val baseR = size.minDimension * 0.34f
                    val boost = baseR * (0.28f * animatedLevel + if (isListening) 0.14f else 0.04f)
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(
                                (if (isListening) NeonCrimson else NeonCyan).copy(alpha = 0.42f),
                                NeonPurple.copy(alpha = 0.15f),
                                androidx.compose.ui.graphics.Color.Transparent
                            )
                        ),
                        radius = baseR + boost * 2.2f,
                        center = Offset(size.width / 2f, size.height / 2f)
                    )
                }
                NexusAvatarOrb(size = 134.dp, isActive = isListening)
            }

            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = statusMessage,
                style = MaterialTheme.typography.titleMedium,
                color = if (isListening) NeonCyan else NexusTextPrimary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                NeonButton(
                    text = if (isListening) bi(language, "Stop Listening", "सुनना रोकें")
                    else bi(language, "Start Voice", "बोलना शुरू करें"),
                    icon = if (isListening) Icons.Default.Stop else Icons.Default.Mic,
                    accentStart = if (isListening) NeonCrimson else NeonCyan,
                    accentEnd = if (isListening) NeonAmber else NeonPurple,
                    modifier = Modifier.testTag("voice_toggle_button"),
                    onClick = {
                        if (isListening) {
                            voiceEngine.stopListening()
                            voiceEngine.stopSpeaking()
                            isListening = false
                            statusMessage = bi(language, "Voice paused.", "वॉइस रुका हुआ है।")
                        } else {
                            val hasPerm = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.RECORD_AUDIO
                            ) == PackageManager.PERMISSION_GRANTED
                            if (hasPerm) startListenCycle()
                            else micPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        }
                    }
                )
                OutlinedButton(
                    onClick = { voiceEngine.stopSpeaking() },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Icon(Icons.Default.VolumeOff, contentDescription = "Mute TTS", tint = NeonAmber)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = bi(language, "Continuous Conversation", "निरंतर बातचीत मोड"),
                            style = MaterialTheme.typography.titleSmall,
                            color = NexusTextPrimary
                        )
                        Text(
                            text = bi(
                                language,
                                "Automatically re-listen after Nexus finishes speaking",
                                "नेक्सस का उत्तर पूरा होने के बाद अपने आप फिर सुनें"
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = NexusTextSecondary
                        )
                    }
                    Switch(
                        checked = continuousMode,
                        onCheckedChange = { continuousMode = it },
                        modifier = Modifier.testTag("voice_continuous_switch")
                    )
                }
                HorizontalDivider(color = NexusGlassBorder, modifier = Modifier.padding(vertical = 10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        Text(
                            text = bi(language, "Hands-Free Background Service", "बैकग्राउंड वॉइस सेवा (नोटिफ़िकेशन सहित)"),
                            style = MaterialTheme.typography.titleSmall,
                            color = if (backgroundVoiceActive) NeonEmerald else NexusTextPrimary
                        )
                        Text(
                            text = bi(
                                language,
                                "Visible foreground service & persistent notification for Hindi/English listening",
                                "हिन्दी/अंग्रेज़ी सुनने के लिए स्थायी नोटिफ़िकेशन के साथ फोरग्राउंड सेवा"
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = NexusTextSecondary
                        )
                        if (backgroundVoiceActive && backgroundVoiceTranscript.isNotBlank()) {
                            Text(
                                text = "🎙 $backgroundVoiceTranscript",
                                style = MaterialTheme.typography.labelSmall,
                                color = NeonCyan
                            )
                        }
                    }
                    Switch(
                        checked = backgroundVoiceActive,
                        onCheckedChange = { enable ->
                            if (enable) {
                                val perms = buildList {
                                    if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
                                        add(Manifest.permission.RECORD_AUDIO)
                                    }
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                                    ) {
                                        add(Manifest.permission.POST_NOTIFICATIONS)
                                    }
                                }
                                if (perms.isEmpty()) onStartBackgroundVoice()
                                else bgVoicePermLauncher.launch(perms.toTypedArray())
                            } else {
                                onStopBackgroundVoice()
                            }
                        },
                        modifier = Modifier.testTag("voice_background_service_switch")
                    )
                }
            }

            if (transcript.isNotBlank() || lastReply.isNotBlank()) {
                Spacer(modifier = Modifier.height(14.dp))
                GlassCard(modifier = Modifier.fillMaxWidth(), accentColor = NeonVioletGlow) {
                    if (transcript.isNotBlank()) {
                        Text(
                            text = bi(language, "You said:", "आपने कहा:"),
                            style = MaterialTheme.typography.labelSmall,
                            color = NeonCyan
                        )
                        Text(
                            text = transcript,
                            style = MaterialTheme.typography.bodyMedium,
                            color = NexusTextPrimary
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                    if (lastReply.isNotBlank()) {
                        Text(
                            text = bi(language, "Nexus Response:", "नेक्सस का उत्तर:"),
                            style = MaterialTheme.typography.labelSmall,
                            color = NeonVioletGlow
                        )
                        Text(
                            text = lastReply,
                            style = MaterialTheme.typography.bodyMedium,
                            color = NexusTextPrimary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            GlassCard(modifier = Modifier.fillMaxWidth(), accentColor = NeonEmerald) {
                Text(
                    text = bi(language, "Voice Navigation Commands", "वॉइस नेविगेशन कमांड्स"),
                    style = MaterialTheme.typography.titleSmall,
                    color = NeonEmerald
                )
                Spacer(modifier = Modifier.height(8.dp))
                val examples = listOf(
                    "\"Open Coding Studio\"" to "कोडिंग स्टूडियो खोलो",
                    "\"Open Kali Linux\"" to "काली खोलो",
                    "\"Open Kisan AI\"" to "किसान खोलो",
                    "\"Open Education AI\"" to "शिक्षा खोलो",
                    "\"Open FormSaathi\"" to "फॉर्म खोलो",
                    "\"Open Creator Studio\"" to "क्रिएटर खोलो"
                )
                examples.forEach { (enCmd, hiCmd) ->
                    Text(
                        text = "• $enCmd  /  $hiCmd",
                        style = MaterialTheme.typography.bodySmall,
                        color = NexusTextSecondary,
                        modifier = Modifier.padding(vertical = 2.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
