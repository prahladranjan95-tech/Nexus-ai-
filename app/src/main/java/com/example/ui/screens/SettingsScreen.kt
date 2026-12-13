package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.AppLanguage
import com.example.data.local.UserProfilePrefs
import com.example.ui.components.*
import com.example.ui.localization.bi
import com.example.ui.navigation.NexusRoutes
import com.example.ui.theme.*

@Composable
fun SettingsScreen(
    prefs: UserProfilePrefs,
    onSetLanguage: (AppLanguage) -> Unit,
    onToggleLanguage: () -> Unit,
    onSetAutoSpeak: (Boolean) -> Unit,
    onSetMemoryEnabled: (Boolean) -> Unit,
    onClearChat: () -> Unit,
    onClearMemories: () -> Unit,
    onClearKaliLogs: () -> Unit,
    onReplayOnboarding: () -> Unit,
    onNavigate: (String) -> Unit,
    onBack: () -> Unit
) {
    val lang = prefs.language
    var feedbackBanner by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .testTag("settings_screen"),
        contentPadding = PaddingValues(bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            NexusModuleTopBar(
                title = bi(lang, "System Settings", "सिस्टम सेटिंग्स"),
                subtitle = bi(lang, "Language • Voice • Privacy • Integrations", "भाषा • वॉइस • गोपनीयता • कनेक्शन"),
                language = lang,
                onToggleLanguage = onToggleLanguage,
                onBack = onBack
            )
        }

        // Language Selection Card
        item {
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                accentColor = NeonCyan
            ) {
                Text(
                    text = bi(lang, "Interface & Voice Language", "इंटरफ़ेस और वॉइस भाषा"),
                    style = MaterialTheme.typography.titleMedium,
                    color = NeonCyan
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AppLanguage.entries.forEach { option ->
                        val selected = lang == option
                        Surface(
                            onClick = { onSetLanguage(option) },
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) NeonCyan.copy(alpha = 0.22f) else NexusGlassSurface,
                            border = BorderStroke(1.dp, if (selected) NeonCyan else NexusGlassBorder),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("settings_lang_${option.code}")
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = option.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) NeonCyan else NexusTextSecondary,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
        }

        // AI & Voice Preferences
        item {
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                accentColor = NeonPurple
            ) {
                Text(
                    text = bi(lang, "AI & Voice Controls", "AI और वॉइस नियंत्रण"),
                    style = MaterialTheme.typography.titleMedium,
                    color = NeonVioletGlow
                )
                Spacer(modifier = Modifier.height(8.dp))
                SettingsToggleRow(
                    title = bi(lang, "Auto-Speak AI Replies (TTS)", "AI उत्तर अपने आप सुनें (TTS)"),
                    subtitle = bi(lang, "Automatically read assistant responses aloud", "असिस्टेंट के उत्तर अपने आप बोलकर सुनाएँ"),
                    checked = prefs.autoSpeak,
                    onCheckedChange = onSetAutoSpeak
                )
                SettingsToggleRow(
                    title = bi(lang, "Persistent AI Memory", "स्थायी AI मेमोरी"),
                    subtitle = bi(lang, "Inject active facts into assistant context", "सक्रिय तथ्यों को AI संदर्भ में शामिल करें"),
                    checked = prefs.memoryEnabled,
                    onCheckedChange = onSetMemoryEnabled
                )
            }
        }

        // Connected Services & Quick Jump Links
        item {
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                accentColor = NeonBlue
            ) {
                Text(
                    text = bi(lang, "Connected Modules & Tools", "कनेक्टेड मॉड्यूल और टूल"),
                    style = MaterialTheme.typography.titleMedium,
                    color = NeonBlue
                )
                Spacer(modifier = Modifier.height(6.dp))
                SettingsNavRow(
                    icon = Icons.Default.Shield,
                    accent = NeonCrimson,
                    title = bi(lang, "AI Companion Privacy & Sensors", "AI कंपैनियन गोपनीयता व सेंसर"),
                    subtitle = bi(lang, "Screen Share • Accessibility • Camera • Mic • AES-256", "स्क्रीन • एक्सेसिबिलिटी • कैमरा • माइक • एन्क्रिप्शन"),
                    onClick = { onNavigate(NexusRoutes.COMPANION) }
                )
                SettingsNavRow(
                    icon = Icons.Default.Visibility,
                    accent = NeonVioletGlow,
                    title = bi(lang, "Live AI Camera Vision", "लाइव AI कैमरा विज़न"),
                    subtitle = bi(lang, "CameraX object & document Q&A", "कैमरा वस्तु व दस्तावेज़ पहचान"),
                    onClick = { onNavigate(NexusRoutes.CAMERA_VISION) }
                )
                SettingsNavRow(
                    icon = Icons.Default.Terminal,
                    accent = NeonEmerald,
                    title = bi(lang, "Kali Linux Bridge Settings", "काली लिनक्स ब्रिज सेटिंग्स"),
                    subtitle = prefs.kaliBaseUrl,
                    onClick = { onNavigate(NexusRoutes.KALI) }
                )
                SettingsNavRow(
                    icon = Icons.Default.Code,
                    accent = NeonCyan,
                    title = bi(lang, "Coding Studio & GitHub Sync", "कोडिंग स्टूडियो व GitHub सिंक"),
                    subtitle = if (prefs.githubUsername.isBlank()) bi(lang, "Not connected", "कनेक्ट नहीं है") else "@${prefs.githubUsername}",
                    onClick = { onNavigate(NexusRoutes.CODING) }
                )
                SettingsNavRow(
                    icon = Icons.Default.Person,
                    accent = NeonVioletGlow,
                    title = bi(lang, "Commander Profile & Files", "प्रोफ़ाइल और फ़ाइल मैनेजर"),
                    subtitle = prefs.displayName.ifBlank { "Manage identity" },
                    onClick = { onNavigate(NexusRoutes.PROFILE) }
                )
                SettingsNavRow(
                    icon = Icons.Default.Slideshow,
                    accent = NeonAmber,
                    title = bi(lang, "Replay Onboarding Tour", "ऑनबोर्डिंग टूर फिर देखें"),
                    subtitle = bi(lang, "Preview futuristic welcome walkthrough", "ऐप परिचय फिर से देखें"),
                    onClick = onReplayOnboarding
                )
            }
        }

        // Privacy & Local Data Controls
        item {
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                accentColor = NeonCrimson
            ) {
                Text(
                    text = bi(lang, "Privacy & Data Hygiene", "गोपनीयता और डेटा नियंत्रण"),
                    style = MaterialTheme.typography.titleMedium,
                    color = NeonCrimson
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            onClearChat()
                            feedbackBanner = bi(lang, "All chat history cleared.", "चैट इतिहास साफ़ किया गया।")
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(bi(lang, "Clear Chats", "चैट साफ़"), color = NeonAmber)
                    }
                    OutlinedButton(
                        onClick = {
                            onClearMemories()
                            feedbackBanner = bi(lang, "AI Memory vault wiped.", "AI मेमोरी साफ़ की गई।")
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(bi(lang, "Wipe Memory", "मेमोरी साफ़"), color = NeonCrimson)
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = {
                        onClearKaliLogs()
                        feedbackBanner = bi(lang, "Kali remote terminal logs cleared.", "काली टर्मिनल लॉग्स साफ़ किए गए।")
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(bi(lang, "Clear Kali Command Logs", "काली कमांड लॉग्स हटाएँ"), color = NexusTextSecondary)
                }
                if (feedbackBanner != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(feedbackBanner!!, style = MaterialTheme.typography.bodySmall, color = NeonEmerald)
                }
            }
        }

        // Cloud Sync & AI Mode Card
        item {
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                accentColor = NeonEmerald
            ) {
                Text(
                    text = bi(lang, "Workspace & Cloud Mode", "वर्कस्पेस और क्लाउड स्थिति"),
                    style = MaterialTheme.typography.titleMedium,
                    color = NeonEmerald
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = bi(
                        lang,
                        "Nexus AI v1.0 • Running in Local Offline-First Mode (Room + DataStore). Enable Firebase in AI Studio to connect live Gemini AI Logic and Cloud Firestore Sync.",
                        "नेक्सस AI v1.0 • लोकल ऑफ़लाइन-फर्स्ट मोड में सक्रिय। लाइव Gemini AI और क्लाउड सिंक के लिए AI Studio में Firebase सक्षम करें।"
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = NexusTextSecondary
                )
            }
        }
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = NexusTextPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = NexusTextSecondary)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun SettingsNavRow(
    icon: ImageVector,
    accent: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = Color.Transparent,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = NexusTextPrimary)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = NexusTextSecondary, maxLines = 1)
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = NexusTextMuted)
        }
    }
}
