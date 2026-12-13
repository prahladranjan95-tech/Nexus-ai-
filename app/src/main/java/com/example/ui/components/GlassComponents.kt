package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.AppLanguage
import com.example.ui.localization.bi
import com.example.ui.theme.*

/**
 * Full-bleed dark cosmic backdrop with subtle neon cyan and purple ambient radial lighting.
 */
@Composable
fun CosmicBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(NexusObsidian)
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(NeonCyan.copy(alpha = 0.14f), Color.Transparent),
                        center = Offset(size.width * 0.12f, size.height * 0.08f),
                        radius = size.width * 0.72f
                    ),
                    radius = size.width * 0.72f,
                    center = Offset(size.width * 0.12f, size.height * 0.08f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(NeonPurple.copy(alpha = 0.18f), Color.Transparent),
                        center = Offset(size.width * 0.92f, size.height * 0.24f),
                        radius = size.width * 0.78f
                    ),
                    radius = size.width * 0.78f,
                    center = Offset(size.width * 0.92f, size.height * 0.24f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(NeonBlue.copy(alpha = 0.10f), Color.Transparent),
                        center = Offset(size.width * 0.45f, size.height * 0.88f),
                        radius = size.width * 0.65f
                    ),
                    radius = size.width * 0.65f,
                    center = Offset(size.width * 0.45f, size.height * 0.88f)
                )
            },
        content = content
    )
}

/**
 * Glassmorphism card with translucent midnight body and neon gradient edge stroke.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    accentColor: Color = NeonCyan,
    secondaryAccent: Color = NeonPurple,
    cornerRadius: Dp = 20.dp,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val borderBrush = Brush.linearGradient(
        colors = listOf(
            accentColor.copy(alpha = 0.55f),
            NexusGlassBorder.copy(alpha = 0.35f),
            secondaryAccent.copy(alpha = 0.45f)
        )
    )
    val bgBrush = Brush.linearGradient(
        colors = listOf(
            NexusGlassElevated.copy(alpha = 0.74f),
            NexusGlassSurface.copy(alpha = 0.82f)
        )
    )
    Surface(
        modifier = modifier
            .clip(shape)
            .background(bgBrush, shape)
            .border(width = 1.dp, brush = borderBrush, shape = shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        color = Color.Transparent,
        shape = shape
    ) {
        Column(modifier = Modifier.padding(contentPadding), content = content)
    }
}

/**
 * Animated pulsing 3D holographic AI assistant avatar orb.
 */
@Composable
fun NexusAvatarOrb(
    size: Dp = 84.dp,
    isActive: Boolean = true,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "avatar_pulse")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isActive) 1500 else 2800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        NeonCyan.copy(alpha = if (isActive) 0.42f else 0.2f),
                        NeonPurple.copy(alpha = if (isActive) 0.25f else 0.1f),
                        Color.Transparent
                    )
                ),
                radius = (this.size.minDimension / 2f) * pulse
            )
        }
        Image(
            painter = painterResource(id = R.drawable.img_nexus_avatar_1797139085558),
            contentDescription = "Nexus AI 3D Assistant Avatar",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(size * 0.82f)
                .clip(CircleShape)
                .border(
                    width = 1.5.dp,
                    brush = Brush.sweepGradient(listOf(NeonCyan, NeonPurple, NeonBlue, NeonCyan)),
                    shape = CircleShape
                )
        )
    }
}

/**
 * Cute 3D glowing AI Companion Robot Mascot used across Onboarding, Dashboard, AI Chat, and Companion Hub.
 */
@Composable
fun NexusMascotAvatar(
    size: Dp = 76.dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .border(
                width = 1.5.dp,
                brush = Brush.sweepGradient(listOf(NeonCyan, NeonBlue, NeonPurple, NeonCyan)),
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_companion_mascot_1797140261630),
            contentDescription = "Nexus AI Companion Robot Mascot",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}

/**
 * Geometric glowing cyan-to-purple 'N' monogram logo inspired by the Nexus AI brand identity.
 */
@Composable
fun NexusNeonMonogramLogo(
    size: Dp = 84.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = w * 0.13f
        val gradient = Brush.linearGradient(
            colors = listOf(NeonCyan, NeonBlue, NeonPurple),
            start = Offset(0f, 0f),
            end = Offset(w, h)
        )
        drawCircle(
            brush = Brush.radialGradient(
                listOf(NeonCyan.copy(alpha = 0.25f), NeonPurple.copy(alpha = 0.10f), Color.Transparent)
            ),
            radius = w * 0.62f
        )
        // Left vertical bar
        drawLine(
            brush = gradient,
            start = Offset(w * 0.22f, h * 0.82f),
            end = Offset(w * 0.22f, h * 0.18f),
            strokeWidth = stroke,
            cap = androidx.compose.ui.graphics.StrokeCap.Round
        )
        // Center diagonal
        drawLine(
            brush = gradient,
            start = Offset(w * 0.22f, h * 0.20f),
            end = Offset(w * 0.78f, h * 0.80f),
            strokeWidth = stroke,
            cap = androidx.compose.ui.graphics.StrokeCap.Round
        )
        // Right vertical bar
        drawLine(
            brush = gradient,
            start = Offset(w * 0.78f, h * 0.82f),
            end = Offset(w * 0.78f, h * 0.18f),
            strokeWidth = stroke,
            cap = androidx.compose.ui.graphics.StrokeCap.Round
        )
    }
}

/**
 * Global unmistakable live monitoring banner displayed whenever Screen, Camera, Mic, or Accessibility Context is active.
 */
@Composable
fun ActiveMonitoringBar(
    activeSensors: List<String>,
    language: AppLanguage,
    onOpenPrivacyHub: () -> Unit,
    onStopAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (activeSensors.isEmpty()) return
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .testTag("global_monitoring_indicator"),
        shape = RoundedCornerShape(14.dp),
        color = NeonCrimson.copy(alpha = 0.22f),
        border = BorderStroke(1.dp, NeonCrimson.copy(alpha = 0.85f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onOpenPrivacyHub)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(NeonCrimson)
                )
                Text(
                    text = bi(
                        language,
                        "ACTIVE: ${activeSensors.joinToString(" • ")}",
                        "सक्रिय: ${activeSensors.joinToString(" • ")}"
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = NexusTextPrimary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Surface(
                onClick = onStopAll,
                shape = RoundedCornerShape(99.dp),
                color = NeonCrimson,
                modifier = Modifier
                    .defaultMinSize(minHeight = 32.dp)
                    .testTag("global_stop_all_button")
            ) {
                Text(
                    text = bi(language, "STOP ALL", "सब रोकें"),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = NexusObsidian,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

/**
 * Clear in-app notice shown wherever AI placeholder responses appear while Firebase is declined.
 */
@Composable
fun AiFirebaseNoticeBanner(
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = NeonPurple.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, NeonPurple.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = null,
                tint = NeonVioletGlow,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = bi(
                    language,
                    "AI Preview Mode: Live Gemini intelligence requires Firebase AI Logic. Responses below are clearly labeled sample previews.",
                    "AI प्रीव्यू मोड: लाइव Gemini उत्तरों के लिए Firebase AI Logic आवश्यक है। नीचे दिखाए गए उत्तर सैंपल प्रीव्यू हैं।"
                ),
                style = MaterialTheme.typography.bodySmall,
                color = NexusTextPrimary.copy(alpha = 0.92f)
            )
        }
    }
}

/**
 * Reusable futuristic module top bar with back navigation and quick Hindi/English language switcher.
 */
@Composable
fun NexusModuleTopBar(
    title: String,
    subtitle: String? = null,
    language: AppLanguage,
    onToggleLanguage: () -> Unit,
    onBack: (() -> Unit)? = null,
    trailingAction: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            if (onBack != null) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("module_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = bi(language, "Back", "वापस"),
                        tint = NeonCyan
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = NexusTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = NeonCyan.copy(alpha = 0.85f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            trailingAction?.invoke()
            Surface(
                onClick = onToggleLanguage,
                shape = RoundedCornerShape(99.dp),
                color = NexusGlassElevated,
                border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.5f)),
                modifier = Modifier
                    .defaultMinSize(minHeight = 40.dp)
                    .testTag("language_toggle_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Translate,
                        contentDescription = "Switch Language",
                        tint = NeonCyan,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (language == AppLanguage.HI) "हिन्दी" else "EN",
                        style = MaterialTheme.typography.labelMedium,
                        color = NexusTextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun NeonButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    accentStart: Color = NeonCyan,
    accentEnd: Color = NeonPurple
) {
    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .clip(shape)
            .background(
                brush = Brush.horizontalGradient(
                    colors = if (enabled) listOf(accentStart, accentEnd)
                    else listOf(NexusGlassBorder, NexusGlassSurface)
                )
            )
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (enabled) NexusObsidian else NexusTextMuted,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = if (enabled) NexusObsidian else NexusTextMuted,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
