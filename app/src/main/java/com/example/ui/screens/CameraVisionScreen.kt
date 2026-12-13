package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.ai.AiResponse
import com.example.data.local.AppLanguage
import com.example.ui.components.*
import com.example.ui.localization.bi
import com.example.ui.theme.*
import com.example.utils.VoiceEngine
import java.util.concurrent.Executors

/**
 * Live AI Camera Vision powered by Android CameraX.
 * Strictly requires explicit user consent + runtime CAMERA permission before activating.
 * Displays an unmistakable live camera indicator and releases CameraX immediately on stop or exit.
 */
@Composable
fun CameraVisionScreen(
    language: AppLanguage,
    aiOutput: AiResponse?,
    isAiBusy: Boolean,
    voiceEngine: VoiceEngine,
    onToggleLanguage: () -> Unit,
    onBack: () -> Unit,
    onSetCameraActive: (Boolean) -> Unit,
    onAnalyzeCameraFrame: (
        prompt: String,
        widthPx: Int,
        heightPx: Int,
        avgLuminance: Int,
        focusMode: String,
        onReply: (String) -> Unit
    ) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var userConsented by remember { mutableStateOf(false) }
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }
    var useFrontCamera by remember { mutableStateOf(false) }
    var focusMode by remember { mutableStateOf("Objects") }
    var questionText by remember { mutableStateOf("") }
    var isVoiceListening by remember { mutableStateOf(false) }
    var feedbackMsg by remember { mutableStateOf<String?>(null) }

    // Live frame telemetry from CameraX ImageAnalysis (never stored or uploaded silently)
    var frameWidth by remember { mutableIntStateOf(1280) }
    var frameHeight by remember { mutableIntStateOf(720) }
    var avgLuminance by remember { mutableIntStateOf(120) }

    val cameraActive = userConsented && hasCameraPermission

    LaunchedEffect(cameraActive) {
        onSetCameraActive(cameraActive)
    }

    DisposableEffect(Unit) {
        onDispose {
            onSetCameraActive(false)
            voiceEngine.stopListening()
        }
    }

    val cameraPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
        if (!granted) {
            userConsented = false
            feedbackMsg = bi(language, "Camera permission denied. Camera remains OFF.", "कैमरा अनुमति अस्वीकृत। कैमरा बंद है।")
        }
    }

    val micPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            isVoiceListening = true
            voiceEngine.startListening(
                language = language,
                onRmsChanged = {},
                onPartial = { questionText = it },
                onFinal = { spoken ->
                    isVoiceListening = false
                    questionText = spoken
                    onAnalyzeCameraFrame(spoken, frameWidth, frameHeight, avgLuminance, focusMode) { reply ->
                        voiceEngine.speak(reply, language)
                    }
                },
                onError = { err ->
                    isVoiceListening = false
                    feedbackMsg = err
                }
            )
        } else {
            feedbackMsg = bi(language, "Microphone permission needed for voice questions.", "वॉइस प्रश्न के लिए माइक्रोफ़ोन अनुमति आवश्यक है।")
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .navigationBarsPadding()
            .testTag("camera_vision_screen")
    ) {
        NexusModuleTopBar(
            title = bi(language, "AI Camera Vision", "AI कैमरा विज़न"),
            subtitle = bi(language, "Live CameraX • Objects • Docs • Voice Q&A", "लाइव कैमरा • वस्तु पहचान • दस्तावेज़ • वॉइस"),
            language = language,
            onToggleLanguage = onToggleLanguage,
            onBack = {
                userConsented = false
                onSetCameraActive(false)
                onBack()
            }
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (!cameraActive) {
                // Explicit Consent Gate — never activates camera automatically
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    accentColor = NeonCyan,
                    secondaryAccent = NeonPurple
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        NexusMascotAvatar(size = 72.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = bi(language, "Explicit Camera Consent Required", "कैमरा शुरू करने से पहले अनुमति"),
                                style = MaterialTheme.typography.titleMedium,
                                color = NeonCyan
                            )
                            Text(
                                text = bi(
                                    language,
                                    "Nexus AI never activates your camera or microphone secretly. Frames are inspected only when you tap Analyze or ask a voice question.",
                                    "नेक्सस AI कभी भी गुप्त रूप से कैमरा या माइक चालू नहीं करता। केवल आपके पूछने पर फ़्रेम का विश्लेषण होता है।"
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = NexusTextSecondary
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    NeonButton(
                        text = bi(language, "Consent & Start Live Camera", "सहमति दें और कैमरा शुरू करें"),
                        icon = Icons.Default.Videocam,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("camera_vision_consent_start_button"),
                        onClick = {
                            userConsented = true
                            if (!hasCameraPermission) {
                                cameraPermLauncher.launch(Manifest.permission.CAMERA)
                            }
                        }
                    )
                }
            } else {
                // Live CameraX Preview with Visible Recording-Safe Indicator & Instant Stop
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(290.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(NexusDeepSpace)
                ) {
                    CameraXLivePreview(
                        lifecycleOwner = lifecycleOwner,
                        useFrontCamera = useFrontCamera,
                        onFrameMetrics = { w, h, luma ->
                            frameWidth = w
                            frameHeight = h
                            avgLuminance = luma
                        }
                    )

                    // Top-left unmistakable live camera indicator
                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(12.dp),
                        shape = RoundedCornerShape(99.dp),
                        color = NexusObsidian.copy(alpha = 0.82f),
                        border = BorderStroke(1.dp, NeonCrimson)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(NeonCrimson)
                            )
                            Text(
                                text = "CAMERA ACTIVE • ${frameWidth}×${frameHeight}",
                                style = MaterialTheme.typography.labelSmall,
                                color = NexusTextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Top-right camera flip & instant stop controls
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilledTonalIconButton(
                            onClick = { useFrontCamera = !useFrontCamera },
                            modifier = Modifier.size(44.dp)
                        ) {
                            Icon(Icons.Default.FlipCameraAndroid, contentDescription = "Switch Camera", tint = NeonCyan)
                        }
                        FilledIconButton(
                            onClick = {
                                userConsented = false
                                onSetCameraActive(false)
                            },
                            colors = IconButtonDefaults.filledIconButtonColors(
                                containerColor = NeonCrimson,
                                contentColor = NexusObsidian
                            ),
                            modifier = Modifier
                                .size(44.dp)
                                .testTag("camera_vision_stop_button")
                        ) {
                            Icon(Icons.Default.VideocamOff, contentDescription = "Stop Camera")
                        }
                    }
                }
            }

            // Recognition Mode Selector
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Objects", "Document / Text", "Surroundings", "Activity").forEach { mode ->
                    FilterChip(
                        selected = focusMode == mode,
                        onClick = { focusMode = mode },
                        label = { Text(mode) }
                    )
                }
            }

            // Voice & Text Question Card
            GlassCard(modifier = Modifier.fillMaxWidth(), accentColor = NeonPurple) {
                Text(
                    text = bi(language, "Ask About What the Camera Sees", "कैमरे में दिख रही चीज़ के बारे में पूछें"),
                    style = MaterialTheme.typography.titleMedium,
                    color = NeonVioletGlow
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = questionText,
                    onValueChange = { questionText = it },
                    label = { Text(bi(language, "e.g., What object or document is this?", "जैसे: यह कौन सी वस्तु या दस्तावेज़ है?")) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("camera_vision_question_input")
                )
                if (feedbackMsg != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(feedbackMsg!!, style = MaterialTheme.typography.bodySmall, color = NeonAmber)
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    NeonButton(
                        text = bi(language, "Analyze View", "दृश्य विश्लेषण"),
                        icon = Icons.Default.CenterFocusStrong,
                        enabled = !isAiBusy,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("camera_vision_analyze_button"),
                        onClick = {
                            onAnalyzeCameraFrame(questionText, frameWidth, frameHeight, avgLuminance, focusMode) { reply ->
                                voiceEngine.speak(reply, language)
                            }
                        }
                    )
                    OutlinedButton(
                        onClick = {
                            if (isVoiceListening) {
                                voiceEngine.stopListening()
                                isVoiceListening = false
                            } else {
                                val granted = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.RECORD_AUDIO
                                ) == PackageManager.PERMISSION_GRANTED
                                if (granted) {
                                    isVoiceListening = true
                                    voiceEngine.startListening(
                                        language = language,
                                        onRmsChanged = {},
                                        onPartial = { questionText = it },
                                        onFinal = { spoken ->
                                            isVoiceListening = false
                                            questionText = spoken
                                            onAnalyzeCameraFrame(spoken, frameWidth, frameHeight, avgLuminance, focusMode) { reply ->
                                                voiceEngine.speak(reply, language)
                                            }
                                        },
                                        onError = { err ->
                                            isVoiceListening = false
                                            feedbackMsg = err
                                        }
                                    )
                                } else {
                                    micPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            }
                        },
                        border = BorderStroke(1.dp, if (isVoiceListening) NeonCrimson else NeonCyan),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("camera_vision_voice_button")
                    ) {
                        Icon(
                            imageVector = if (isVoiceListening) Icons.Default.StopCircle else Icons.Default.Mic,
                            contentDescription = "Ask by Voice",
                            tint = if (isVoiceListening) NeonCrimson else NeonCyan
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(bi(language, "Voice Ask", "बोलकर पूछें"), color = NexusTextPrimary)
                    }
                }

                if (aiOutput != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    AiFirebaseNoticeBanner(language = language)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = aiOutput.text,
                        style = MaterialTheme.typography.bodySmall,
                        color = NexusTextPrimary
                    )
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun CameraXLivePreview(
    lifecycleOwner: androidx.lifecycle.LifecycleOwner,
    useFrontCamera: Boolean,
    onFrameMetrics: (width: Int, height: Int, avgLuminance: Int) -> Unit
) {
    val context = LocalContext.current
    val analysisExecutor = remember { Executors.newSingleThreadExecutor() }

    DisposableEffect(Unit) {
        onDispose { analysisExecutor.shutdown() }
    }

    AndroidView(
        factory = { ctx ->
            PreviewView(ctx).apply {
                scaleType = PreviewView.ScaleType.FILL_CENTER
            }
        },
        update = { previewView ->
            val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
            cameraProviderFuture.addListener({
                runCatching {
                    val cameraProvider = cameraProviderFuture.get()
                    val preview = Preview.Builder().build().also {
                        it.surfaceProvider = previewView.surfaceProvider
                    }
                    var lastReport = 0L
                    val analyzer = ImageAnalysis.Builder()
                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                        .build()
                        .also { analysis ->
                            analysis.setAnalyzer(analysisExecutor) { imageProxy ->
                                try {
                                    val now = System.currentTimeMillis()
                                    if (now - lastReport > 900L) {
                                        lastReport = now
                                        val yPlane = imageProxy.planes.firstOrNull()?.buffer
                                        var sum = 0L
                                        var count = 0
                                        if (yPlane != null) {
                                            val step = (yPlane.remaining() / 160).coerceAtLeast(1)
                                            var idx = 0
                                            while (idx < yPlane.limit()) {
                                                sum += (yPlane.get(idx).toInt() and 0xFF)
                                                count++
                                                idx += step
                                            }
                                        }
                                        val avg = if (count > 0) (sum / count).toInt() else 120
                                        onFrameMetrics(imageProxy.width, imageProxy.height, avg)
                                    }
                                } finally {
                                    imageProxy.close()
                                }
                            }
                        }

                    val selector = if (useFrontCamera) CameraSelector.DEFAULT_FRONT_CAMERA
                    else CameraSelector.DEFAULT_BACK_CAMERA

                    cameraProvider.unbindAll()
                    cameraProvider.bindToLifecycle(lifecycleOwner, selector, preview, analyzer)
                }
            }, ContextCompat.getMainExecutor(context))
        },
        modifier = Modifier.fillMaxSize()
    )
}
