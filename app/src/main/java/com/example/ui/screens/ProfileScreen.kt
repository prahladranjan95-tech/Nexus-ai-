package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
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
import androidx.core.content.FileProvider
import com.example.data.WorkspaceFile
import com.example.data.local.UserProfilePrefs
import com.example.ui.components.*
import com.example.ui.localization.bi
import com.example.ui.theme.*
import java.io.File

@Composable
fun ProfileScreen(
    prefs: UserProfilePrefs,
    chatCount: Int,
    memoryCount: Int,
    codeCount: Int,
    quizCount: Int,
    workspaceFiles: List<WorkspaceFile>,
    onToggleLanguage: () -> Unit,
    onUpdateProfile: (String, String, String) -> Unit,
    onOpenSettings: () -> Unit,
    onDeleteWorkspaceFile: (String) -> Unit,
    onRefreshFiles: () -> Unit,
    onSignOut: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val lang = prefs.language
    var showEditDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { onRefreshFiles() }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
        contentPadding = PaddingValues(bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            NexusModuleTopBar(
                title = bi(lang, "Commander Profile", "यूज़र प्रोफ़ाइल"),
                subtitle = bi(lang, "Identity • Activity • Workspace Files", "पहचान • गतिविधि • फ़ाइल मैनेजर"),
                language = lang,
                onToggleLanguage = onToggleLanguage,
                onBack = onBack,
                trailingAction = {
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("profile_open_settings_button")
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

        // Holographic Profile Identity Card
        item {
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                accentColor = NeonCyan,
                secondaryAccent = NeonPurple
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    NexusAvatarOrb(size = 78.dp, isActive = true)
                    Column(modifier = Modifier.weight(1f)) {
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = NeonCyan.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = bi(lang, "LOCAL COMMANDER", "सक्रिय प्रोफ़ाइल"),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = NeonCyan
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = prefs.displayName.ifBlank { "Nexus Commander" },
                            style = MaterialTheme.typography.titleLarge,
                            color = NexusTextPrimary
                        )
                        if (prefs.email.isNotBlank()) {
                            Text(prefs.email, style = MaterialTheme.typography.bodySmall, color = NeonVioletGlow)
                        }
                        Text(prefs.district, style = MaterialTheme.typography.bodySmall, color = NexusTextSecondary)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    NeonButton(
                        text = bi(lang, "Edit Profile", "प्रोफ़ाइल संपादित करें"),
                        icon = Icons.Default.Edit,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("profile_edit_button"),
                        onClick = { showEditDialog = true }
                    )
                    OutlinedButton(
                        onClick = onOpenSettings,
                        border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.6f)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("profile_settings_cta")
                    ) {
                        Icon(Icons.Default.Tune, contentDescription = null, tint = NeonCyan)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(bi(lang, "Settings", "सेटिंग्स"), color = NexusTextPrimary)
                    }
                }
            }
        }

        // Activity Metrics Grid
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ProfileStatBox(bi(lang, "AI Chats", "AI चैट"), "$chatCount", NeonCyan, Modifier.weight(1f))
                ProfileStatBox(bi(lang, "Memories", "मेमोरी"), "$memoryCount", NeonVioletGlow, Modifier.weight(1f))
                ProfileStatBox(bi(lang, "Projects", "कोड"), "$codeCount", NeonBlue, Modifier.weight(1f))
                ProfileStatBox(bi(lang, "Tests", "टेस्ट"), "$quizCount", NeonAmber, Modifier.weight(1f))
            }
        }

        // Local Workspace File Manager
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = bi(lang, "WORKSPACE FILE MANAGER (${workspaceFiles.size})", "फ़ाइल मैनेजर (${workspaceFiles.size})"),
                    style = MaterialTheme.typography.labelLarge,
                    color = NeonCyan
                )
                TextButton(onClick = onRefreshFiles) {
                    Text(bi(lang, "Refresh", "रिफ्रेश"), color = NeonCyan)
                }
            }
        }

        if (workspaceFiles.isEmpty()) {
            item {
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Text(
                        text = bi(
                            lang,
                            "Exported code files, FormSaathi resized photos/signatures, and Creator Studio PNG graphics will appear here.",
                            "एक्सपोर्ट की गई कोड फ़ाइलें, फॉर्मसाथी रीसाइज़ फोटो और क्रिएटर स्टूडियो PNG यहाँ दिखाई देंगे।"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = NexusTextSecondary
                    )
                }
            }
        } else {
            items(workspaceFiles, key = { it.path }) { file ->
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    accentColor = NeonBlue,
                    contentPadding = PaddingValues(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (file.name.endsWith(".png") || file.name.endsWith(".jpg")) Icons.Default.Image else Icons.Default.InsertDriveFile,
                            contentDescription = null,
                            tint = NeonCyan
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(file.name, style = MaterialTheme.typography.titleSmall, color = NexusTextPrimary, fontWeight = FontWeight.Medium)
                            Text("${(file.sizeBytes / 1024).coerceAtLeast(1)} KB", style = MaterialTheme.typography.labelSmall, color = NexusTextSecondary)
                        }
                        IconButton(onClick = {
                            val uri = FileProvider.getUriForFile(
                                context,
                                "${context.packageName}.fileprovider",
                                File(file.path)
                            )
                            val mime = when {
                                file.name.endsWith(".png") -> "image/png"
                                file.name.endsWith(".jpg") -> "image/jpeg"
                                else -> "text/plain"
                            }
                            val share = Intent(Intent.ACTION_SEND).apply {
                                type = mime
                                putExtra(Intent.EXTRA_STREAM, uri)
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }
                            context.startActivity(Intent.createChooser(share, "Share ${file.name}"))
                        }) {
                            Icon(Icons.Default.Share, contentDescription = "Share File", tint = NeonCyan)
                        }
                        IconButton(onClick = { onDeleteWorkspaceFile(file.path) }) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = "Delete File", tint = NeonCrimson)
                        }
                    }
                }
            }
        }

        // Switch / Sign Out Action
        item {
            Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                OutlinedButton(
                    onClick = onSignOut,
                    border = BorderStroke(1.dp, NeonCrimson.copy(alpha = 0.65f)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("profile_signout_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = NeonCrimson)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(bi(lang, "Sign Out / Switch Account", "साइन आउट / खाता बदलें"), color = NeonCrimson)
                }
            }
        }
    }

    if (showEditDialog) {
        var name by remember { mutableStateOf(prefs.displayName) }
        var email by remember { mutableStateOf(prefs.email) }
        var district by remember { mutableStateOf(prefs.district) }

        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            containerColor = NexusDeepSpace,
            title = { Text(bi(lang, "Update Profile", "प्रोफ़ाइल अपडेट करें"), color = NeonCyan) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text(bi(lang, "Full Name", "पूरा नाम")) }, singleLine = true)
                    OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text(bi(lang, "Email", "ईमेल")) }, singleLine = true)
                    OutlinedTextField(value = district, onValueChange = { district = it }, label = { Text(bi(lang, "Village / District", "गाँव / जिला")) }, singleLine = true)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (name.trim().length >= 2) {
                            onUpdateProfile(name, email, district)
                            showEditDialog = false
                        }
                    }
                ) {
                    Text(bi(lang, "Save", "सहेजें"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) {
                    Text(bi(lang, "Cancel", "रद्द करें"))
                }
            }
        )
    }
}

@Composable
private fun ProfileStatBox(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier,
        accentColor = accent,
        cornerRadius = 16.dp,
        contentPadding = PaddingValues(vertical = 12.dp, horizontal = 6.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.titleLarge, color = accent, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelSmall, color = NexusTextSecondary, maxLines = 1)
        }
    }
}
