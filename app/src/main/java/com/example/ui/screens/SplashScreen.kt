package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AppLanguage
import com.example.ui.components.CosmicBackdrop
import com.example.ui.components.NexusAvatarOrb
import com.example.ui.localization.bi
import com.example.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    language: AppLanguage,
    onFinished: () -> Unit
) {
    var progress by remember { mutableFloatStateOf(0f) }
    var visible by remember { mutableStateOf(false) }

    val scaleAnim by animateFloatAsState(
        targetValue = if (visible) 1f else 0.72f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "splash_scale"
    )
    val alphaAnim by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(durationMillis = 650),
        label = "splash_alpha"
    )
    val infinite = rememberInfiniteTransition(label = "splash_rings")
    val ringRotation by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing)),
        label = "ring_rot"
    )

    LaunchedEffect(Unit) {
        visible = true
        val steps = 20
        for (i in 1..steps) {
            progress = i / steps.toFloat()
            delay(70L)
        }
        delay(180L)
        onFinished()
    }

    CosmicBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 32.dp)
                .testTag("splash_screen"),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(210.dp)
                    .scale(scaleAnim)
                    .alpha(alphaAnim),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val outerRadius = size.minDimension * 0.47f
                    val innerRadius = size.minDimension * 0.40f
                    drawCircle(
                        brush = Brush.sweepGradient(
                            colors = listOf(NeonCyan, NeonPurple, Color.Transparent, NeonBlue, NeonCyan)
                        ),
                        radius = outerRadius,
                        style = Stroke(width = 3.dp.toPx())
                    )
                    drawCircle(
                        brush = Brush.sweepGradient(
                            colors = listOf(NeonVioletGlow.copy(alpha = 0.7f), Color.Transparent, NeonCyan.copy(alpha = 0.7f))
                        ),
                        radius = innerRadius,
                        style = Stroke(width = 1.5.dp.toPx())
                    )
                    // Subtle orbit dot
                    val rad = Math.toRadians(ringRotation.toDouble())
                    val cx = center.x + (outerRadius * kotlin.math.cos(rad)).toFloat()
                    val cy = center.y + (outerRadius * kotlin.math.sin(rad)).toFloat()
                    drawCircle(
                        color = NeonCyan,
                        radius = 5.dp.toPx(),
                        center = androidx.compose.ui.geometry.Offset(cx, cy)
                    )
                }
                NexusAvatarOrb(size = 138.dp, isActive = true)
            }

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = "NEXUS AI",
                style = MaterialTheme.typography.displaySmall.copy(letterSpacing = 4.sp),
                color = NeonCyan,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.alpha(alphaAnim)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = bi(language, "Your AI Super App", "आपका AI सुपर ऐप"),
                style = MaterialTheme.typography.titleMedium,
                color = NexusTextPrimary,
                textAlign = TextAlign.Center,
                modifier = Modifier.alpha(alphaAnim)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = bi(
                    language,
                    "Think • Learn • Create • Grow",
                    "सोचें • सीखें • बनाएँ • आगे बढ़ें"
                ),
                style = MaterialTheme.typography.labelLarge,
                color = NeonCyan.copy(alpha = 0.9f),
                textAlign = TextAlign.Center,
                modifier = Modifier.alpha(alphaAnim)
            )

            Spacer(modifier = Modifier.height(44.dp))

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .width(220.dp)
                    .height(5.dp)
                    .clip(RoundedCornerShape(99.dp)),
                color = NeonCyan,
                trackColor = NexusGlassElevated
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = when {
                    progress < 0.4f -> bi(language, "Initializing Neural Core...", "न्यूरल कोर प्रारंभ हो रहा है...")
                    progress < 0.8f -> bi(language, "Loading 10 Smart Modules...", "10 स्मार्ट मॉड्यूल लोड हो रहे हैं...")
                    else -> bi(language, "Workspace Ready", "वर्कस्पेस तैयार है")
                },
                style = MaterialTheme.typography.labelSmall,
                color = NeonVioletGlow
            )
        }
    }
}
