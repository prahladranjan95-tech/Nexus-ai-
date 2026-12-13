package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.local.AppLanguage
import com.example.data.local.KaliCommandLogEntity
import com.example.data.network.KaliSystemStatus
import com.example.ui.components.*
import com.example.ui.localization.bi
import com.example.ui.theme.*

private val SENSITIVE_KEYWORDS = listOf(
    "rm ", "sudo", "dd ", "mkfs", "shutdown", "reboot", "poweroff",
    "chmod", "chown", "iptables", "ufw", "nmap", "msfconsole", "sqlmap", "hydra"
)

@Composable
fun KaliControlScreen(
    language: AppLanguage,
    savedBaseUrl: String,
    savedToken: String,
    status: KaliSystemStatus,
    isBusy: Boolean,
    logs: List<KaliCommandLogEntity>,
    onToggleLanguage: () -> Unit,
    onBack: () -> Unit,
    onConnectAndTest: (String, String) -> Unit,
    onExecuteApprovedCommand: (String) -> Unit,
    onUploadFile: (Uri, (String) -> Unit) -> Unit,
    onClearLogs: () -> Unit
) {
    var baseUrl by remember(savedBaseUrl) { mutableStateOf(savedBaseUrl) }
    var apiToken by remember(savedToken) { mutableStateOf(savedToken) }
    var commandInput by remember { mutableStateOf("") }
    var pendingCommand by remember { mutableStateOf<String?>(null) }
    var uploadNotice by remember { mutableStateOf<String?>(null) }
    var showBridgeGuide by remember { mutableStateOf(false) }

    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            onUploadFile(uri) { msg -> uploadNotice = msg }
        }
    }

    val quickApprovedCommands = listOf("uname -a", "uptime", "df -h", "free -m", "ip -br a", "ls -la")

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .imePadding(),
        contentPadding = PaddingValues(bottom = 96.dp)
    ) {
        item {
            NexusModuleTopBar(
                title = bi(language, "Kali Linux Control", "काली लिनक्स कंट्रोल"),
                subtitle = bi(language, "Secure Bridge • User-Approved Ops", "सुरक्षित ब्रिज • यूज़र अनुमोदित कमांड"),
                language = language,
                onToggleLanguage = onToggleLanguage,
                onBack = onBack,
                trailingAction = {
                    IconButton(onClick = onClearLogs, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Default.DeleteSweep, contentDescription = "Clear terminal logs", tint = NexusTextSecondary)
                    }
                }
            )
        }

        // Connection Config Card
        item {
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                accentColor = if (status.connected) NeonEmerald else NeonCyan
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(
                            imageVector = if (status.connected) Icons.Default.VerifiedUser else Icons.Default.LinkOff,
                            contentDescription = null,
                            tint = if (status.connected) NeonEmerald else NeonAmber
                        )
                        Text(
                            text = if (status.connected) bi(language, "Bridge Online: ${status.hostname}", "ब्रिज ऑनलाइन: ${status.hostname}")
                            else bi(language, "Remote Kali Bridge", "रिमोट काली ब्रिज"),
                            style = MaterialTheme.typography.titleMedium,
                            color = NexusTextPrimary
                        )
                    }
                    TextButton(onClick = { showBridgeGuide = !showBridgeGuide }) {
                        Text(
                            text = if (showBridgeGuide) bi(language, "Hide Guide", "गाइड छुपाएँ")
                            else bi(language, "Bridge Setup", "सेटअप गाइड"),
                            color = NeonCyan
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = baseUrl,
                    onValueChange = { baseUrl = it },
                    label = { Text(bi(language, "Kali FastAPI Bridge URL", "काली ब्रिज URL")) },
                    placeholder = { Text("http://192.168.1.10:8000") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("kali_url_input")
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = apiToken,
                    onValueChange = { apiToken = it },
                    label = { Text(bi(language, "Bridge Bearer Token", "ब्रिज API टोकन")) },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("kali_token_input")
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    NeonButton(
                        text = if (isBusy) bi(language, "Connecting...", "कनेक्ट हो रहा है...")
                        else bi(language, "Connect & Check Status", "कनेक्ट व स्टेटस जाँचें"),
                        icon = Icons.Default.Sensors,
                        enabled = !isBusy && baseUrl.isNotBlank(),
                        accentStart = NeonEmerald,
                        accentEnd = NeonCyan,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("kali_connect_button"),
                        onClick = { onConnectAndTest(baseUrl, apiToken) }
                    )
                    OutlinedButton(
                        onClick = { filePicker.launch(arrayOf("*/*")) },
                        enabled = !isBusy,
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("kali_upload_button")
                    ) {
                        Icon(Icons.Default.UploadFile, contentDescription = "Transfer File", tint = NeonCyan)
                    }
                }

                if (status.connected) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TelemetryBadge("CPU", status.cpuUsage, NeonCyan, Modifier.weight(1f))
                        TelemetryBadge("RAM", status.memoryUsage, NeonVioletGlow, Modifier.weight(1f))
                        TelemetryBadge("DISK", status.diskUsage, NeonEmerald, Modifier.weight(1f))
                    }
                    if (status.uptime.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "${status.osInfo} • Uptime: ${status.uptime}",
                            style = MaterialTheme.typography.labelSmall,
                            color = NexusTextSecondary
                        )
                    }
                } else if (!status.error.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = status.error,
                        style = MaterialTheme.typography.bodySmall,
                        color = NeonAmber
                    )
                }

                if (!uploadNotice.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = uploadNotice!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = NeonCyan
                    )
                }

                if (showBridgeGuide) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = NexusObsidian,
                        border = BorderStroke(1.dp, NexusGlassBorder)
                    ) {
                        Text(
                            text = """# Run on Kali Linux (Python FastAPI Bridge):
# Endpoints expected by Nexus AI:
# GET  /status  -> {hostname, os, cpu, memory, disk, uptime}
# POST /exec    -> body {"command": "..."} -> {stdout, stderr, exit_code}
# POST /upload  -> multipart file upload
# Always protect with Authorization: Bearer <TOKEN> & allowlist!""",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                            color = NeonEmerald,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
        }

        // Command Approval & Execution Panel
        item {
            Spacer(modifier = Modifier.height(14.dp))
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                accentColor = NeonPurple
            ) {
                Text(
                    text = bi(language, "Remote Terminal (Approval Required)", "रिमोट टर्मिनल (अनुमति अनिवार्य)"),
                    style = MaterialTheme.typography.titleMedium,
                    color = NeonCyan
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    quickApprovedCommands.forEach { preset ->
                        AssistChip(
                            onClick = { pendingCommand = preset },
                            label = {
                                Text(
                                    preset,
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily)
                                )
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = commandInput,
                        onValueChange = { commandInput = it },
                        label = { Text(bi(language, "Command to review & run", "कमांड लिखें")) },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("kali_command_input")
                    )
                    FilledIconButton(
                        onClick = {
                            if (commandInput.isNotBlank()) {
                                pendingCommand = commandInput.trim()
                            }
                        },
                        enabled = commandInput.isNotBlank() && !isBusy,
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = NeonEmerald,
                            contentColor = NexusObsidian
                        ),
                        modifier = Modifier
                            .size(52.dp)
                            .testTag("kali_review_exec_button")
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = "Review and Execute")
                    }
                }
            }
        }

        // Output Console History
        item {
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = bi(language, "TERMINAL OUTPUT LOGS", "टर्मिनल आउटपुट लॉग्स"),
                style = MaterialTheme.typography.labelLarge,
                color = NeonEmerald,
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp)
            )
        }

        if (logs.isEmpty()) {
            item {
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Text(
                        text = bi(
                            language,
                            "No commands executed yet. Connect your Kali FastAPI bridge and approve a command to view live output here.",
                            "अभी तक कोई कमांड नहीं चलाया गया है। अपना काली ब्रिज कनेक्ट करें और कमांड को मंज़ूरी दें।"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = NexusTextSecondary
                    )
                }
            }
        } else {
            items(logs, key = { it.id }) { entry ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 5.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = NexusObsidian,
                    border = BorderStroke(
                        1.dp,
                        if (entry.exitCode == 0) NeonEmerald.copy(alpha = 0.5f) else NeonCrimson.copy(alpha = 0.5f)
                    )
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "$ ${entry.command}",
                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFamily),
                                color = NeonCyan,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "exit ${entry.exitCode}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (entry.exitCode == 0) NeonEmerald else NeonCrimson
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = entry.output,
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFamily),
                            color = NexusTextPrimary
                        )
                    }
                }
            }
        }
    }

    // Mandatory User Approval Dialog before executing ANY remote command
    if (pendingCommand != null) {
        val cmd = pendingCommand!!
        val isSensitive = SENSITIVE_KEYWORDS.any { cmd.lowercase().contains(it) }
        AlertDialog(
            onDismissRequest = { pendingCommand = null },
            containerColor = NexusDeepSpace,
            icon = {
                Icon(
                    imageVector = if (isSensitive) Icons.Default.Warning else Icons.Default.Security,
                    contentDescription = null,
                    tint = if (isSensitive) NeonCrimson else NeonAmber
                )
            },
            title = {
                Text(
                    text = if (isSensitive) bi(language, "Sensitive Command Approval", "संवेदनशील कमांड अनुमति")
                    else bi(language, "Approve Remote Execution", "रिमोट कमांड को मंज़ूरी दें"),
                    color = if (isSensitive) NeonCrimson else NeonCyan
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = bi(
                            language,
                            "Target host: $baseUrl",
                            "लक्ष्य होस्ट: $baseUrl"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = NexusTextSecondary
                    )
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = NexusObsidian,
                        border = BorderStroke(1.dp, if (isSensitive) NeonCrimson else NeonCyan)
                    ) {
                        Text(
                            text = "$ $cmd",
                            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFamily),
                            color = NexusTextPrimary,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp)
                        )
                    }
                    if (isSensitive) {
                        Text(
                            text = bi(
                                language,
                                "Warning: This command contains privileged or potentially destructive tokens. Only proceed if you explicitly authorize running it on your own Kali system.",
                                "चेतावनी: इस कमांड में संवेदनशील या सिस्टम-परिवर्तन निर्देश हैं। केवल तभी आगे बढ़ें जब आप इसे अपने सिस्टम पर चलाना चाहते हों।"
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = NeonCrimson
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        pendingCommand = null
                        commandInput = ""
                        onExecuteApprovedCommand(cmd)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isSensitive) NeonCrimson else NeonEmerald,
                        contentColor = NexusObsidian
                    ),
                    modifier = Modifier.testTag("kali_confirm_exec_button")
                ) {
                    Text(bi(language, "Approve & Run", "मंज़ूर करें और चलाएँ"))
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingCommand = null }) {
                    Text(bi(language, "Cancel", "रद्द करें"), color = NexusTextSecondary)
                }
            }
        )
    }
}

@Composable
private fun TelemetryBadge(
    label: String,
    value: String,
    color: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(color.copy(alpha = 0.12f), RoundedCornerShape(10.dp))
            .padding(vertical = 8.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = NexusTextSecondary)
        Text(text = value.ifBlank { "--" }, style = MaterialTheme.typography.titleSmall, color = color, fontWeight = FontWeight.Bold)
    }
}
