package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.AppLanguage
import com.example.data.local.UserProfilePrefs
import com.example.ui.components.*
import com.example.ui.localization.bi
import com.example.ui.navigation.NexusRoutes
import com.example.ui.theme.*

data class NexusModuleTile(
    val route: String,
    val titleEn: String,
    val titleHi: String,
    val subtitleEn: String,
    val subtitleHi: String,
    val icon: ImageVector,
    val accent: Color,
    val tag: String
)

@Composable
fun DashboardScreen(
    prefs: UserProfilePrefs,
    chatCount: Int,
    memoryCount: Int,
    codeCount: Int,
    pendingFormsCount: Int,
    netFarmProfit: Double,
    kaliConnected: Boolean,
    onNavigate: (String) -> Unit,
    onToggleLanguage: () -> Unit
) {
    val lang = prefs.language
    val modules = listOf(
        NexusModuleTile(
            route = NexusRoutes.COMPANION,
            titleEn = "AI Companion",
            titleHi = "AI कंपैनियन",
            subtitleEn = "Screen • Context • Privacy Hub",
            subtitleHi = "स्क्रीन • संदर्भ • गोपनीयता हब",
            icon = Icons.Default.Psychology,
            accent = NeonCyan,
            tag = "tile_companion"
        ),
        NexusModuleTile(
            route = NexusRoutes.CAMERA_VISION,
            titleEn = "Camera Vision",
            titleHi = "कैमरा विज़न",
            subtitleEn = "Live CameraX • Objects • Voice",
            subtitleHi = "लाइव कैमरा • वस्तु पहचान • वॉइस",
            icon = Icons.Default.Visibility,
            accent = NeonVioletGlow,
            tag = "tile_camera_vision"
        ),
        NexusModuleTile(
            route = NexusRoutes.ASSISTANT,
            titleEn = "AI Chat",
            titleHi = "AI चैट",
            subtitleEn = "Chat • Memory • Vision • Docs",
            subtitleHi = "चैट • मेमोरी • इमेज • दस्तावेज़",
            icon = Icons.Default.AutoAwesome,
            accent = NeonBlue,
            tag = "tile_assistant"
        ),
        NexusModuleTile(
            route = NexusRoutes.VOICE,
            titleEn = "Voice Control",
            titleHi = "वॉइस कंट्रोल",
            subtitleEn = "Hands-free Service & Nav",
            subtitleHi = "हैंड्स-फ़्री वॉइस व नेविगेशन",
            icon = Icons.Default.GraphicEq,
            accent = NeonPurple,
            tag = "tile_voice"
        ),
        NexusModuleTile(
            route = NexusRoutes.KALI,
            titleEn = "Kali Control",
            titleHi = "काली लिनक्स",
            subtitleEn = if (kaliConnected) "Connected • Remote Shell" else "Remote Bridge • Approved Ops",
            subtitleHi = if (kaliConnected) "कनेक्टेड • रिमोट शेल" else "रिमोट टर्मिनल • सुरक्षित ब्रिज",
            icon = Icons.Default.Terminal,
            accent = NeonEmerald,
            tag = "tile_kali"
        ),
        NexusModuleTile(
            route = NexusRoutes.CODING,
            titleEn = "Coding Studio",
            titleHi = "कोडिंग स्टूडियो",
            subtitleEn = "Python • Web Preview • GitHub",
            subtitleHi = "पायथन • वेब प्रीव्यू • गिटहब",
            icon = Icons.Default.Code,
            accent = NeonBlue,
            tag = "tile_coding"
        ),
        NexusModuleTile(
            route = NexusRoutes.EDUCATION,
            titleEn = "Education AI",
            titleHi = "एजुकेशन AI",
            subtitleEn = "Bihar Board 10 & 12 • Tests",
            subtitleHi = "बिहार बोर्ड 10 व 12 • टेस्ट",
            icon = Icons.Default.School,
            accent = NeonAmber,
            tag = "tile_education"
        ),
        NexusModuleTile(
            route = NexusRoutes.KISAN,
            titleEn = "Kisan AI",
            titleHi = "किसान AI",
            subtitleEn = "NPK • Bigha/Katha • P&L",
            subtitleHi = "खाद • बीघा/कट्ठा • लाभ-हानि",
            icon = Icons.Default.Agriculture,
            accent = NeonEmerald,
            tag = "tile_kisan"
        ),
        NexusModuleTile(
            route = NexusRoutes.FORMSAATHI,
            titleEn = "FormSaathi AI",
            titleHi = "फॉर्मसाथी AI",
            subtitleEn = "Jobs • Eligibility • Resizer",
            subtitleHi = "सरकारी फॉर्म • पात्रता • फोटो साइज",
            icon = Icons.Default.AssignmentTurnedIn,
            accent = NeonCyan,
            tag = "tile_formsaathi"
        ),
        NexusModuleTile(
            route = NexusRoutes.ENGLISH,
            titleEn = "English AI",
            titleHi = "इंग्लिश AI",
            subtitleEn = "Zero to Fluent • Speaking",
            subtitleHi = "शून्य से अंग्रेज़ी • उच्चारण",
            icon = Icons.Default.RecordVoiceOver,
            accent = NeonPurple,
            tag = "tile_english"
        ),
        NexusModuleTile(
            route = NexusRoutes.GAONCONNECT,
            titleEn = "GaonConnect",
            titleHi = "गाँव कनेक्ट",
            subtitleEn = "Local Shops • Tractors • Help",
            subtitleHi = "स्थानीय दुकानें • ट्रैक्टर • मिस्त्री",
            icon = Icons.Default.Storefront,
            accent = NeonAmber,
            tag = "tile_gaonconnect"
        ),
        NexusModuleTile(
            route = NexusRoutes.CREATOR,
            titleEn = "Creator Studio",
            titleHi = "क्रिएटर स्टूडियो",
            subtitleEn = "Logos • Thumbnails • Posters",
            subtitleHi = "लोगो • थंबनेल • पोस्टर",
            icon = Icons.Default.Brush,
            accent = NeonCrimson,
            tag = "tile_creator"
        )
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 110.dp)
    ) {
        item {
            NexusModuleTopBar(
                title = bi(
                    lang,
                    "Hello, ${prefs.displayName.ifBlank { "Commander" }}",
                    "नमस्ते, ${prefs.displayName.ifBlank { "कमांडर" }}"
                ),
                subtitle = bi(lang, "Welcome Back! • NEXUS AI", "वापसी पर स्वागत है • NEXUS AI"),
                language = lang,
                onToggleLanguage = onToggleLanguage,
                trailingAction = {
                    IconButton(
                        onClick = { onNavigate(NexusRoutes.PROFILE) },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("dashboard_profile_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = bi(lang, "Profile", "प्रोफ़ाइल"),
                            tint = NeonVioletGlow
                        )
                    }
                    IconButton(
                        onClick = { onNavigate(NexusRoutes.SETTINGS) },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("dashboard_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = bi(lang, "Settings", "सेटिंग्स"),
                            tint = NeonCyan
                        )
                    }
                }
            )
        }

        // Hero Command Center Card with 3D AI Avatar & Generated Cyber Horizon Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(24.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_nexus_hero_1797139085137),
                    contentDescription = "Nexus AI Futuristic Command Horizon",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .matchParentSize()
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    NexusObsidian.copy(alpha = 0.55f),
                                    NexusObsidian.copy(alpha = 0.88f)
                                )
                            )
                        )
                )
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    accentColor = NeonCyan,
                    secondaryAccent = NeonPurple,
                    cornerRadius = 24.dp
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Surface(
                                shape = RoundedCornerShape(99.dp),
                                color = NeonCyan.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.5f))
                            ) {
                                Text(
                                    text = bi(lang, "YOUR AI SUPER APP", "आपका AI सुपर ऐप"),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NeonCyan
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = bi(
                                    lang,
                                    "All-in-One AI Companion",
                                    "ऑल-इन-वन AI कंपैनियन"
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                color = NexusTextPrimary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = prefs.district,
                                style = MaterialTheme.typography.bodySmall,
                                color = NexusTextSecondary
                            )
                        }
                        NexusMascotAvatar(size = 88.dp)
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        NeonButton(
                            text = bi(lang, "Ask Assistant", "AI से पूछें"),
                            icon = Icons.Default.AutoAwesome,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("hero_ask_assistant_button"),
                            onClick = { onNavigate(NexusRoutes.ASSISTANT) }
                        )
                        OutlinedButton(
                            onClick = { onNavigate(NexusRoutes.COMPANION) },
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.7f)),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("hero_companion_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Psychology,
                                contentDescription = bi(lang, "AI Companion", "AI कंपैनियन"),
                                tint = NeonCyan
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = bi(lang, "Companion", "कंपैनियन"),
                                color = NexusTextPrimary,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }

        // Live Telemetry Strip
        item {
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatChipCard(
                    modifier = Modifier.weight(1f),
                    label = bi(lang, "Chats", "चैट"),
                    value = "$chatCount",
                    accent = NeonCyan
                )
                StatChipCard(
                    modifier = Modifier.weight(1f),
                    label = bi(lang, "Memories", "मेमोरी"),
                    value = "$memoryCount",
                    accent = NeonVioletGlow
                )
                StatChipCard(
                    modifier = Modifier.weight(1f),
                    label = bi(lang, "Code", "कोड"),
                    value = "$codeCount",
                    accent = NeonBlue
                )
                StatChipCard(
                    modifier = Modifier.weight(1f),
                    label = bi(lang, "Forms", "फॉर्म"),
                    value = "$pendingFormsCount",
                    accent = NeonAmber
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(20.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = bi(lang, "QUICK ACCESS MODULES (12)", "क्विक एक्सेस मॉड्यूल (12)"),
                    style = MaterialTheme.typography.labelLarge,
                    color = NeonCyan
                )
                Text(
                    text = bi(
                        lang,
                        "Kisan Net: ₹${netFarmProfit.toInt()}",
                        "किसान शुद्ध: ₹${netFarmProfit.toInt()}"
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (netFarmProfit >= 0) NeonEmerald else NeonCrimson
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        // 2-Column Adaptive Module Grid
        val rows = modules.chunked(2)
        items(rows.size) { rowIndex ->
            val pair = rows[rowIndex]
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                pair.forEach { module ->
                    ModuleCardItem(
                        tile = module,
                        language = lang,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(module.route) }
                    )
                }
                if (pair.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(14.dp))
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                AiFirebaseNoticeBanner(language = lang)
            }
        }
    }
}

@Composable
private fun StatChipCard(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier,
        accentColor = accent,
        cornerRadius = 16.dp,
        contentPadding = PaddingValues(vertical = 10.dp, horizontal = 8.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = accent,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = NexusTextSecondary,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun ModuleCardItem(
    tile: NexusModuleTile,
    language: AppLanguage,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    GlassCard(
        modifier = modifier
            .height(132.dp)
            .testTag(tile.tag),
        accentColor = tile.accent,
        secondaryAccent = NeonPurple,
        cornerRadius = 20.dp,
        onClick = onClick,
        contentPadding = PaddingValues(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(tile.accent.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = tile.icon,
                contentDescription = bi(language, tile.titleEn, tile.titleHi),
                tint = tile.accent,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.weight(1f))
        Text(
            text = bi(language, tile.titleEn, tile.titleHi),
            style = MaterialTheme.typography.titleMedium,
            color = NexusTextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = bi(language, tile.subtitleEn, tile.subtitleHi),
            style = MaterialTheme.typography.bodySmall,
            color = NexusTextSecondary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}
