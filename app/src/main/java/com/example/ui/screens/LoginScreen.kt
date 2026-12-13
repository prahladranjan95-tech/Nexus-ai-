package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.local.AppLanguage
import com.example.ui.components.*
import com.example.ui.localization.bi
import com.example.ui.theme.*

@Composable
fun LoginScreen(
    initialLanguage: AppLanguage,
    onContinue: (name: String, email: String, district: String, language: AppLanguage) -> Unit,
    onShowOnboarding: (() -> Unit)? = null
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var district by remember { mutableStateOf("Patna, Bihar") }
    var language by remember { mutableStateOf(initialLanguage) }
    var errorText by remember { mutableStateOf<String?>(null) }

    CosmicBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (onShowOnboarding != null) {
                    TextButton(onClick = onShowOnboarding) {
                        Text(bi(language, "← Tour", "← टूर"), color = NeonCyan)
                    }
                } else {
                    Spacer(modifier = Modifier.width(8.dp))
                }
                SegmentedLanguagePill(language = language, onSelect = { language = it })
            }

            Spacer(modifier = Modifier.height(16.dp))
            NexusNeonMonogramLogo(size = 96.dp)
            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "NEXUS AI",
                style = MaterialTheme.typography.displaySmall,
                color = NeonCyan
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = bi(
                    language,
                    "Login to Continue • Personal AI Companion",
                    "जारी रखने के लिए लॉगिन करें • पर्सनल AI कंपैनियन"
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = NexusTextSecondary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))

            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp),
                accentColor = NeonCyan,
                secondaryAccent = NeonPurple
            ) {
                Text(
                    text = bi(language, "Initialize Your Workspace", "अपना वर्कस्पेस शुरू करें"),
                    style = MaterialTheme.typography.titleLarge,
                    color = NexusTextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = bi(
                        language,
                        "Create your local Nexus profile. Your chats, memories, code & records stay private on this device.",
                        "अपनी स्थानीय नेक्सस प्रोफ़ाइल बनाएँ। आपकी चैट, मेमोरी, कोड और रिकॉर्ड आपके डिवाइस पर सुरक्षित रहते हैं।"
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = NexusTextSecondary
                )

                Spacer(modifier = Modifier.height(18.dp))

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; errorText = null },
                    label = { Text(bi(language, "Full Name", "पूरा नाम")) },
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = NeonCyan) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("login_name_input")
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text(bi(language, "Email (Optional)", "ईमेल (वैकल्पिक)")) },
                    leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = NeonPurple) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("login_email_input")
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = district,
                    onValueChange = { district = it },
                    label = { Text(bi(language, "Village / District", "गाँव / जिला")) },
                    leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = null, tint = NeonEmerald) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("login_district_input")
                )

                if (errorText != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = errorText!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = NeonCrimson
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                NeonButton(
                    text = bi(language, "Launch Nexus AI", "नेक्सस AI शुरू करें"),
                    icon = Icons.Default.RocketLaunch,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("login_launch_button"),
                    onClick = {
                        if (name.trim().length < 2) {
                            errorText = bi(
                                language,
                                "Please enter your name (at least 2 characters).",
                                "कृपया अपना नाम दर्ज करें (कम से कम 2 अक्षर)।"
                            )
                        } else {
                            onContinue(name.trim(), email.trim(), district.trim(), language)
                        }
                    }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
            AiFirebaseNoticeBanner(language = language)
        }
    }
}

@Composable
private fun SegmentedLanguagePill(
    language: AppLanguage,
    onSelect: (AppLanguage) -> Unit
) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        AppLanguage.entries.forEach { option ->
            val selected = language == option
            Surface(
                onClick = { onSelect(option) },
                shape = RoundedCornerShape(99.dp),
                color = if (selected) NeonCyan.copy(alpha = 0.22f) else NexusGlassSurface,
                border = BorderStroke(
                    1.dp,
                    if (selected) NeonCyan else NexusGlassBorder
                ),
                modifier = Modifier.defaultMinSize(minHeight = 40.dp)
            ) {
                Text(
                    text = option.label,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                    style = MaterialTheme.typography.labelLarge,
                    color = if (selected) NeonCyan else NexusTextSecondary,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                )
            }
        }
    }
}
