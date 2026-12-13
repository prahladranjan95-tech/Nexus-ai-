package com.example.ui.screens

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.webkit.WebView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.ai.AiResponse
import com.example.data.local.AppLanguage
import com.example.data.local.CodeProjectEntity
import com.example.data.network.GitHubRepo
import com.example.ui.components.*
import com.example.ui.localization.bi
import com.example.ui.theme.*
import java.io.File

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun CodingStudioScreen(
    language: AppLanguage,
    projects: List<CodeProjectEntity>,
    githubUsername: String,
    githubToken: String,
    githubRepos: List<GitHubRepo>,
    githubStatus: String?,
    aiOutput: AiResponse?,
    isAiBusy: Boolean,
    onToggleLanguage: () -> Unit,
    onBack: () -> Unit,
    onSaveProject: (CodeProjectEntity) -> Unit,
    onDeleteProject: (Long) -> Unit,
    onExportProject: (CodeProjectEntity, (File) -> Unit) -> Unit,
    onAssistCode: (String, String, String) -> Unit,
    onFetchGitHubRepos: (String, String) -> Unit
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var activeProjectId by remember { mutableStateOf<Long?>(null) }
    var title by remember { mutableStateOf("untitled.py") }
    var codeLang by remember { mutableStateOf("Python") }
    var codeBody by remember { mutableStateOf("# Write your code here\nprint('Hello Nexus AI')\n") }
    var showWebPreview by remember { mutableStateOf(false) }
    var exportFeedback by remember { mutableStateOf<String?>(null) }

    var ghUser by remember(githubUsername) { mutableStateOf(githubUsername) }
    var ghToken by remember(githubToken) { mutableStateOf(githubToken) }

    LaunchedEffect(projects) {
        if (activeProjectId == null && projects.isNotEmpty()) {
            val first = projects.first()
            activeProjectId = first.id
            title = first.title
            codeLang = first.language
            codeBody = first.code
        }
    }

    val languages = listOf("Python", "HTML", "CSS", "JavaScript")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .navigationBarsPadding()
    ) {
        NexusModuleTopBar(
            title = bi(language, "Coding Studio", "कोडिंग स्टूडियो"),
            subtitle = "Python • HTML • CSS • JS • GitHub",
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
                text = { Text(bi(language, "Editor", "एडिटर")) },
                modifier = Modifier.testTag("coding_tab_editor")
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text(bi(language, "Projects (${projects.size})", "प्रोजेक्ट्स (${projects.size})")) },
                modifier = Modifier.testTag("coding_tab_projects")
            )
            Tab(
                selected = selectedTab == 2,
                onClick = { selectedTab = 2 },
                text = { Text("GitHub") },
                modifier = Modifier.testTag("coding_tab_github")
            )
        }

        when (selectedTab) {
            0 -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // File Name & Language Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = title,
                            onValueChange = { title = it },
                            label = { Text(bi(language, "File Name", "फ़ाइल नाम")) },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("coding_filename_input")
                        )
                        FilledIconButton(
                            onClick = {
                                val entity = CodeProjectEntity(
                                    id = activeProjectId ?: 0L,
                                    title = title.ifBlank { "script.py" },
                                    language = codeLang,
                                    code = codeBody
                                )
                                onSaveProject(entity)
                                exportFeedback = bi(language, "Saved to Coding Studio.", "प्रोजेक्ट सहेजा गया।")
                            },
                            colors = IconButtonDefaults.filledIconButtonColors(containerColor = NeonCyan, contentColor = NexusObsidian),
                            modifier = Modifier
                                .size(50.dp)
                                .testTag("coding_save_button")
                        ) {
                            Icon(Icons.Default.Save, contentDescription = "Save Project")
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        languages.forEach { langItem ->
                            FilterChip(
                                selected = codeLang == langItem,
                                onClick = { codeLang = langItem },
                                label = { Text(langItem) }
                            )
                        }
                        AssistChip(
                            onClick = {
                                onExportProject(
                                    CodeProjectEntity(id = activeProjectId ?: 0L, title = title, language = codeLang, code = codeBody)
                                ) { file ->
                                    exportFeedback = "Exported: ${file.name} (${file.length()} bytes)"
                                }
                            },
                            label = { Text(bi(language, "Export", "एक्सपोर्ट")) },
                            leadingIcon = { Icon(Icons.Default.FileDownload, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        )
                    }

                    // Live WebView toggle for HTML / CSS / JavaScript
                    if (codeLang in listOf("HTML", "CSS", "JavaScript")) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = bi(language, "Live Web Execution Preview", "लाइव वेब प्रीव्यू"),
                                style = MaterialTheme.typography.titleSmall,
                                color = NeonEmerald
                            )
                            Switch(
                                checked = showWebPreview,
                                onCheckedChange = { showWebPreview = it },
                                modifier = Modifier.testTag("coding_web_preview_switch")
                            )
                        }
                    }

                    if (showWebPreview && codeLang in listOf("HTML", "CSS", "JavaScript")) {
                        val renderedHtml = when (codeLang) {
                            "HTML" -> codeBody
                            "CSS" -> "<html><head><style>$codeBody</style></head><body><div class='demo'><h2>CSS Preview</h2><p>Styled by Coding Studio</p></div></body></html>"
                            else -> "<html><body style='background:#05070D;color:#00E5FF;font-family:monospace;padding:16px'><pre id='out'></pre><script>const log=(...a)=>{document.getElementById('out').innerText+=a.join(' ')+'\\n';};console.log=log;try{$codeBody}catch(e){log('Error: '+e.message);}</script></body></html>"
                        }
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(250.dp),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, NeonEmerald)
                        ) {
                            AndroidView(
                                factory = { ctx ->
                                    WebView(ctx).apply {
                                        settings.javaScriptEnabled = true
                                        settings.domStorageEnabled = true
                                    }
                                },
                                update = { webView ->
                                    webView.loadDataWithBaseURL(null, renderedHtml, "text/html", "UTF-8", null)
                                }
                            )
                        }
                    }

                    // Code Editor Surface
                    OutlinedTextField(
                        value = codeBody,
                        onValueChange = { codeBody = it },
                        label = { Text("$codeLang Code") },
                        textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFamily),
                        minLines = 10,
                        maxLines = 18,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("coding_editor_input")
                    )

                    if (!exportFeedback.isNullOrBlank()) {
                        Text(
                            text = exportFeedback!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = NeonEmerald
                        )
                    }

                    // AI Coding Assistant Action Bar
                    GlassCard(modifier = Modifier.fillMaxWidth(), accentColor = NeonPurple) {
                        Text(
                            text = bi(language, "AI Coding Assistant", "AI कोडिंग असिस्टेंट"),
                            style = MaterialTheme.typography.titleSmall,
                            color = NeonVioletGlow
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { onAssistCode(codeLang, codeBody, "Debug and fix issues") },
                                enabled = !isAiBusy,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("coding_ai_debug_button")
                            ) {
                                Text(bi(language, "Debug", "डीबग"))
                            }
                            Button(
                                onClick = { onAssistCode(codeLang, codeBody, "Explain code step by step") },
                                enabled = !isAiBusy,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(bi(language, "Explain", "समझाएँ"))
                            }
                            Button(
                                onClick = { onAssistCode(codeLang, codeBody, "Optimize and generate improvements") },
                                enabled = !isAiBusy,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(bi(language, "Optimize", "सुधारें"))
                            }
                        }

                        if (isAiBusy) {
                            Spacer(modifier = Modifier.height(10.dp))
                            LinearProgressIndicator(modifier = Modifier.fillMaxWidth(), color = NeonCyan)
                        }
                        if (aiOutput != null) {
                            Spacer(modifier = Modifier.height(10.dp))
                            AiFirebaseNoticeBanner(language = language)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = aiOutput.text,
                                style = MaterialTheme.typography.bodySmall,
                                color = NexusTextPrimary
                            )
                        }
                    }
                }
            }

            1 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        NeonButton(
                            text = bi(language, "New File / Project", "नई फ़ाइल बनाएँ"),
                            icon = Icons.Default.Add,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("coding_new_project_button"),
                            onClick = {
                                activeProjectId = null
                                title = "app_${System.currentTimeMillis() % 1000}.py"
                                codeLang = "Python"
                                codeBody = "# New Nexus Coding Studio Project\ndef solve():\n    print('Ready!')\n\nsolve()\n"
                                selectedTab = 0
                            }
                        )
                    }
                    items(projects, key = { it.id }) { proj ->
                        GlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            accentColor = NeonBlue,
                            onClick = {
                                activeProjectId = proj.id
                                title = proj.title
                                codeLang = proj.language
                                codeBody = proj.code
                                selectedTab = 0
                            }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(proj.title, style = MaterialTheme.typography.titleMedium, color = NexusTextPrimary)
                                    Text(
                                        "${proj.language} • ${proj.code.lines().size} lines",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = NeonCyan
                                    )
                                }
                                IconButton(onClick = { onDeleteProject(proj.id) }) {
                                    Icon(Icons.Default.DeleteOutline, contentDescription = "Delete Project", tint = NeonCrimson)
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
                        GlassCard(modifier = Modifier.fillMaxWidth(), accentColor = NeonCyan) {
                            Text(
                                text = bi(language, "Live GitHub Integration", "लाइव GitHub एकीकरण"),
                                style = MaterialTheme.typography.titleMedium,
                                color = NeonCyan
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = ghUser,
                                onValueChange = { ghUser = it },
                                label = { Text("GitHub Username") },
                                placeholder = { Text("e.g., octocat") },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("github_username_input")
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = ghToken,
                                onValueChange = { ghToken = it },
                                label = { Text("Personal Access Token (Optional)") },
                                visualTransformation = PasswordVisualTransformation(),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            NeonButton(
                                text = bi(language, "Sync Repositories", "रिपॉज़िटरी लोड करें"),
                                icon = Icons.Default.CloudSync,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("github_sync_button"),
                                onClick = { onFetchGitHubRepos(ghUser, ghToken) }
                            )
                            if (!githubStatus.isNullOrBlank()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(githubStatus, style = MaterialTheme.typography.bodySmall, color = NeonAmber)
                            }
                        }
                    }

                    items(githubRepos, key = { it.fullName }) { repo ->
                        GlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            accentColor = NeonBlue,
                            onClick = {
                                if (repo.htmlUrl.isNotBlank()) {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(repo.htmlUrl)))
                                }
                            }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(repo.name, style = MaterialTheme.typography.titleMedium, color = NeonCyan)
                                Text("★ ${repo.stars}", style = MaterialTheme.typography.labelMedium, color = NeonAmber)
                            }
                            if (repo.description.isNotBlank()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(repo.description, style = MaterialTheme.typography.bodySmall, color = NexusTextSecondary)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                "${repo.language} • branch: ${repo.defaultBranch}",
                                style = MaterialTheme.typography.labelSmall,
                                color = NeonVioletGlow
                            )
                        }
                    }
                }
            }
        }
    }
}
