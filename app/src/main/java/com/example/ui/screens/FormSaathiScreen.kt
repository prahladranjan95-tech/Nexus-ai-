package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.example.R
import com.example.data.ai.AiResponse
import com.example.data.local.AppLanguage
import com.example.data.local.FormReminderEntity
import com.example.ui.components.*
import com.example.ui.localization.bi
import com.example.ui.theme.*
import kotlinx.coroutines.launch
import java.io.File

private data class GovtOpportunity(
    val title: String,
    val type: String,
    val minAge: Int,
    val maxAgeGeneral: Int,
    val reqQualification: Int, // 10, 12, 15 (Graduate)
    val biharOnly: Boolean,
    val keyBenefit: String
)

private val OPPORTUNITIES = listOf(
    GovtOpportunity("Bihar Police Constable (CSBC)", "Govt Job", 18, 25, 12, false, "Level-3 Pay Scale • Physical + Written"),
    GovtOpportunity("BSSC Inter-Level Recruitment", "Govt Job", 18, 37, 12, false, "Panchayat Sachiv, Revenue Staff & Clerk"),
    GovtOpportunity("SSC CHSL (10+2) Exam", "Govt Job", 18, 27, 12, false, "Central Govt LDC / DEO Posts"),
    GovtOpportunity("BPSC Combined Competitive Exam", "Govt Job", 20, 37, 15, false, "SDM, DSP & Bihar Administrative Services"),
    GovtOpportunity("Bihar Post-Matric Scholarship (PMS)", "Scholarship", 14, 35, 10, true, "Tuition & maintenance grant for BC/EBC/SC/ST"),
    GovtOpportunity("Railway RRB NTPC / Group-D", "Govt Job", 18, 33, 10, false, "Indian Railways technical & non-technical posts")
)

@Composable
fun FormSaathiScreen(
    language: AppLanguage,
    reminders: List<FormReminderEntity>,
    aiOutput: AiResponse?,
    isAiBusy: Boolean,
    onToggleLanguage: () -> Unit,
    onBack: () -> Unit,
    onAddReminder: (String, String, String, String) -> Unit,
    onToggleReminder: (Long, Boolean) -> Unit,
    onDeleteReminder: (Long) -> Unit,
    onAskFormAi: (String, String) -> Unit,
    onResizeImage: suspend (Uri, Int, Int, Int, String) -> Result<Pair<File, Int>>
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var selectedTab by remember { mutableIntStateOf(0) }

    // Eligibility checker
    var ageText by remember { mutableStateOf("21") }
    var category by remember { mutableStateOf("BC/EBC") }
    var qualification by remember { mutableIntStateOf(12) }
    var isBiharDomicile by remember { mutableStateOf(true) }
    var aiQuestion by remember { mutableStateOf("") }

    // Resizer state
    var resizePreset by remember { mutableStateOf("PHOTO") } // PHOTO, SIGN, DOC
    var resizedFile by remember { mutableStateOf<File?>(null) }
    var resizedKb by remember { mutableIntStateOf(0) }
    var resizerMessage by remember { mutableStateOf<String?>(null) }

    // Reminder inputs
    var remTitle by remember { mutableStateOf("") }
    var remDeadline by remember { mutableStateOf("") }
    var remNotes by remember { mutableStateOf("") }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val (w, h, maxKb, prefix) = when (resizePreset) {
                    "SIGN" -> listOf(280, 120, 20, "signature")
                    "DOC" -> listOf(1000, 1400, 200, "document")
                    else -> listOf(350, 450, 50, "passport_photo")
                }
                val res = onResizeImage(uri, w as Int, h as Int, maxKb as Int, prefix as String)
                res.fold(
                    onSuccess = { (file, kb) ->
                        resizedFile = file
                        resizedKb = kb
                        resizerMessage = bi(
                            language,
                            "Ready: ${file.name} (${w}×${h}px, ${kb} KB <= ${maxKb} KB)",
                            "तैयार: ${file.name} (${w}×${h}px, ${kb} KB <= ${maxKb} KB)"
                        )
                    },
                    onFailure = { err ->
                        resizerMessage = err.localizedMessage ?: "Resize failed"
                    }
                )
            }
        }
    }

    val age = ageText.toIntOrNull() ?: 21
    val ageBonus = when (category) {
        "BC/EBC" -> 3
        "SC/ST" -> 5
        else -> 0
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .navigationBarsPadding()
    ) {
        NexusModuleTopBar(
            title = bi(language, "FormSaathi AI", "फॉर्मसाथी AI"),
            subtitle = bi(language, "Govt Jobs • Eligibility • Photo Resizer", "सरकारी फॉर्म • पात्रता • फोटो रीसाइज़र"),
            language = language,
            onToggleLanguage = onToggleLanguage,
            onBack = onBack
        )

        TabRow(selectedTabIndex = selectedTab, containerColor = NexusDeepSpace, contentColor = NeonCyan) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text(bi(language, "Eligibility", "पात्रता")) })
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text(bi(language, "Photo/Sign", "फोटो साइज")) })
            Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text(bi(language, "Reminders", "रिमाइंडर")) })
        }

        when (selectedTab) {
            0 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Image(
                            painter = painterResource(id = R.drawable.img_formsaathi_banner_1797140263153),
                            contentDescription = "FormSaathi Government Form Assistant",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(138.dp)
                                .clip(RoundedCornerShape(20.dp))
                        )
                    }
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth(), accentColor = NeonCyan) {
                            Text(
                                text = bi(language, "Check Govt Job & Scholarship Eligibility", "सरकारी नौकरी व छात्रवृत्ति पात्रता जाँचें"),
                                style = MaterialTheme.typography.titleMedium,
                                color = NeonCyan
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            OutlinedTextField(
                                value = ageText,
                                onValueChange = { ageText = it },
                                label = { Text(bi(language, "Your Age (Years)", "आपकी आयु (वर्ष)")) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("form_age_input")
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("General", "BC/EBC", "SC/ST").forEach { cat ->
                                    FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat) })
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(10 to "10th", 12 to "12th", 15 to "Graduate").forEach { (qVal, lbl) ->
                                    FilterChip(selected = qualification == qVal, onClick = { qualification = qVal }, label = { Text(lbl) })
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(bi(language, "Bihar Domicile", "बिहार निवासी"), color = NexusTextPrimary)
                                Switch(checked = isBiharDomicile, onCheckedChange = { isBiharDomicile = it })
                            }
                        }
                    }

                    items(OPPORTUNITIES) { opp ->
                        val eligible = age >= opp.minAge &&
                            age <= (opp.maxAgeGeneral + ageBonus) &&
                            qualification >= opp.reqQualification &&
                            (!opp.biharOnly || isBiharDomicile)

                        GlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            accentColor = if (eligible) NeonEmerald else NexusGlassBorder
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(opp.title, style = MaterialTheme.typography.titleSmall, color = NexusTextPrimary, modifier = Modifier.weight(1f))
                                Text(
                                    text = if (eligible) bi(language, "ELIGIBLE", "पात्र") else bi(language, "NOT ELIGIBLE", "अपात्र"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (eligible) NeonEmerald else NeonCrimson,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(opp.keyBenefit, style = MaterialTheme.typography.bodySmall, color = NexusTextSecondary)
                            Text(
                                text = "${opp.type} • Age ${opp.minAge}–${opp.maxAgeGeneral + ageBonus} ($category)",
                                style = MaterialTheme.typography.labelSmall,
                                color = NeonCyan
                            )
                        }
                    }

                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth(), accentColor = NeonPurple) {
                            OutlinedTextField(
                                value = aiQuestion,
                                onValueChange = { aiQuestion = it },
                                label = { Text(bi(language, "Ask FormSaathi AI about certificates or steps", "प्रमाण-पत्र या फॉर्म प्रक्रिया पूछें")) },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            NeonButton(
                                text = bi(language, "Get Form Guidance", "फॉर्म सहायता लें"),
                                icon = Icons.Default.AutoAwesome,
                                enabled = !isAiBusy && aiQuestion.isNotBlank(),
                                modifier = Modifier.fillMaxWidth(),
                                onClick = {
                                    onAskFormAi("Age $age, $category, Qual $qualification, Bihar=$isBiharDomicile", aiQuestion)
                                }
                            )
                            if (aiOutput != null) {
                                Spacer(modifier = Modifier.height(10.dp))
                                AiFirebaseNoticeBanner(language = language)
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(aiOutput.text, style = MaterialTheme.typography.bodySmall, color = NexusTextPrimary)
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
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth(), accentColor = NeonCyan) {
                            Text(
                                text = bi(language, "Govt Portal Photo & Signature Resizer", "सरकारी पोर्टल फोटो व हस्ताक्षर रीसाइज़र"),
                                style = MaterialTheme.typography.titleMedium,
                                color = NeonCyan
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = bi(
                                    language,
                                    "Automatically resizes pixels and compresses JPEG strictly under portal KB limits (zero storage permission via Android Photo Picker).",
                                    "फोटो को पोर्टल के सही पिक्सेल और KB सीमा के अंदर अपने आप रीसाइज़ व कंप्रेस करता है।"
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = NexusTextSecondary
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilterChip(selected = resizePreset == "PHOTO", onClick = { resizePreset = "PHOTO" }, label = { Text("Photo ≤50KB") })
                                FilterChip(selected = resizePreset == "SIGN", onClick = { resizePreset = "SIGN" }, label = { Text("Sign ≤20KB") })
                                FilterChip(selected = resizePreset == "DOC", onClick = { resizePreset = "DOC" }, label = { Text("Doc ≤200KB") })
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            NeonButton(
                                text = bi(language, "Select Photo & Resize Now", "फोटो चुनें और रीसाइज़ करें"),
                                icon = Icons.Default.PhotoSizeSelectLarge,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("form_pick_resize_button"),
                                onClick = {
                                    photoPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                }
                            )
                            if (resizerMessage != null) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(resizerMessage!!, style = MaterialTheme.typography.bodySmall, color = NeonEmerald)
                            }
                            if (resizedFile != null) {
                                Spacer(modifier = Modifier.height(10.dp))
                                AsyncImage(
                                    model = resizedFile,
                                    contentDescription = "Resized Form Image",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(180.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                OutlinedButton(
                                    onClick = {
                                        val uri = FileProvider.getUriForFile(
                                            context,
                                            "${context.packageName}.fileprovider",
                                            resizedFile!!
                                        )
                                        val share = Intent(Intent.ACTION_SEND).apply {
                                            type = "image/jpeg"
                                            putExtra(Intent.EXTRA_STREAM, uri)
                                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                        }
                                        context.startActivity(Intent.createChooser(share, "Share Resized Image"))
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Default.Share, contentDescription = null, tint = NeonCyan)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(bi(language, "Share Resized File ($resizedKb KB)", "रीसाइज़ फ़ाइल शेयर करें ($resizedKb KB)"), color = NeonCyan)
                                }
                            }
                        }
                    }
                }
            }

            2 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth(), accentColor = NeonAmber) {
                            Text(
                                text = bi(language, "Add Form Deadline / Doc Checklist", "फॉर्म रिमाइंडर / दस्तावेज़ जोड़ें"),
                                style = MaterialTheme.typography.titleSmall,
                                color = NeonAmber
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = remTitle,
                                onValueChange = { remTitle = it },
                                label = { Text(bi(language, "Form or Document Name", "फॉर्म या दस्तावेज़ नाम")) },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("form_reminder_title")
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = remDeadline,
                                onValueChange = { remDeadline = it },
                                label = { Text(bi(language, "Last Date (e.g., 25 Jan 2027)", "अंतिम तिथि")) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = remNotes,
                                onValueChange = { remNotes = it },
                                label = { Text(bi(language, "Required Documents", "आवश्यक दस्तावेज़")) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            NeonButton(
                                text = bi(language, "Save Reminder", "रिमाइंडर सहेजें"),
                                icon = Icons.Default.AlarmAdd,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("form_reminder_save_button"),
                                onClick = {
                                    if (remTitle.isNotBlank()) {
                                        onAddReminder(remTitle.trim(), "Job", remDeadline.ifBlank { "Upcoming" }, remNotes.trim())
                                        remTitle = ""
                                        remDeadline = ""
                                        remNotes = ""
                                    }
                                }
                            )
                        }
                    }

                    items(reminders, key = { it.id }) { item ->
                        GlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            accentColor = if (item.completed) NeonEmerald else NeonCyan,
                            contentPadding = PaddingValues(12.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(
                                    checked = item.completed,
                                    onCheckedChange = { onToggleReminder(item.id, it) }
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.title, style = MaterialTheme.typography.titleSmall, color = NexusTextPrimary)
                                    Text("${item.category} • Due: ${item.deadline}", style = MaterialTheme.typography.labelSmall, color = NeonAmber)
                                    if (item.notes.isNotBlank()) {
                                        Text(item.notes, style = MaterialTheme.typography.bodySmall, color = NexusTextSecondary)
                                    }
                                }
                                IconButton(onClick = { onDeleteReminder(item.id) }) {
                                    Icon(Icons.Default.DeleteOutline, contentDescription = "Delete", tint = NeonCrimson)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
