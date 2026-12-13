package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.AppLanguage
import com.example.data.local.LocalBusinessEntity
import com.example.ui.components.*
import com.example.ui.localization.bi
import com.example.ui.theme.*

@Composable
fun GaonConnectScreen(
    language: AppLanguage,
    businesses: List<LocalBusinessEntity>,
    onToggleLanguage: () -> Unit,
    onBack: () -> Unit,
    onAddBusiness: (String, String, String, String, String, String) -> Unit,
    onDeleteBusiness: (Long) -> Unit
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var showAddDialog by remember { mutableStateOf(false) }

    val categories = listOf("All", "Electrician", "Mechanic", "Tractor", "Agro Shop", "Farmer", "CSC / Cyber")

    val filtered = remember(businesses, searchQuery, selectedCategory) {
        businesses.filter { b ->
            val catOk = selectedCategory == "All" || b.category.equals(selectedCategory, ignoreCase = true)
            val queryOk = searchQuery.isBlank() ||
                b.name.contains(searchQuery, ignoreCase = true) ||
                b.village.contains(searchQuery, ignoreCase = true) ||
                b.rateInfo.contains(searchQuery, ignoreCase = true)
            catOk && queryOk
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
    ) {
        NexusModuleTopBar(
            title = bi(language, "GaonConnect", "गाँव कनेक्ट"),
            subtitle = bi(language, "Nearby Shops • Tractors • Mechanics • Services", "दुकानें • ट्रैक्टर • मिस्त्री • ग्रामीण सेवाएँ"),
            language = language,
            onToggleLanguage = onToggleLanguage,
            onBack = onBack,
            trailingAction = {
                FilledIconButton(
                    onClick = { showAddDialog = true },
                    colors = IconButtonDefaults.filledIconButtonColors(containerColor = NeonAmber, contentColor = NexusObsidian),
                    modifier = Modifier
                        .size(44.dp)
                        .testTag("gaon_add_listing_button")
                ) {
                    Icon(Icons.Default.AddBusiness, contentDescription = "Add Village Business")
                }
            }
        )

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = NeonCyan) },
            placeholder = { Text(bi(language, "Search shop, tractor, electrician, village...", "दुकान, ट्रैक्टर, मिस्त्री या गाँव खोजें...")) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .testTag("gaon_search_input")
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            categories.forEach { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { selectedCategory = cat },
                    label = { Text(cat) }
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (filtered.isEmpty()) {
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = bi(
                                language,
                                "No matching local services found. Tap '+' above to add a village shop or service provider.",
                                "कोई सेवा नहीं मिली। नई दुकान या सेवा जोड़ने के लिए ऊपर '+' दबाएँ।"
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = NexusTextSecondary
                        )
                    }
                }
            } else {
                items(filtered, key = { it.id }) { biz ->
                    GlassCard(modifier = Modifier.fillMaxWidth(), accentColor = NeonAmber) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(biz.category.uppercase(), style = MaterialTheme.typography.labelSmall, color = NeonAmber)
                                Text(biz.name, style = MaterialTheme.typography.titleMedium, color = NexusTextPrimary, fontWeight = FontWeight.Bold)
                                Text("${biz.ownerName} • ${biz.village}", style = MaterialTheme.typography.bodySmall, color = NeonCyan)
                            }
                            IconButton(onClick = { onDeleteBusiness(biz.id) }) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = "Delete listing", tint = NexusTextMuted)
                            }
                        }
                        if (biz.rateInfo.isNotBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(biz.rateInfo, style = MaterialTheme.typography.bodySmall, color = NexusTextSecondary)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            NeonButton(
                                text = bi(language, "Call Now", "कॉल करें"),
                                icon = Icons.Default.Call,
                                accentStart = NeonEmerald,
                                accentEnd = NeonCyan,
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${biz.phone}"))
                                    context.startActivity(dialIntent)
                                }
                            )
                            OutlinedButton(
                                onClick = {
                                    val share = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(
                                            Intent.EXTRA_TEXT,
                                            "${biz.name} (${biz.category})\nOwner: ${biz.ownerName}\nLocation: ${biz.village}\nPhone: ${biz.phone}\n${biz.rateInfo}"
                                        )
                                    }
                                    context.startActivity(Intent.createChooser(share, "Share Contact"))
                                },
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                            ) {
                                Icon(Icons.Default.Share, contentDescription = "Share Contact", tint = NeonCyan)
                            }
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }

    if (showAddDialog) {
        var name by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("Electrician") }
        var owner by remember { mutableStateOf("") }
        var phone by remember { mutableStateOf("") }
        var village by remember { mutableStateOf("") }
        var rate by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            containerColor = NexusDeepSpace,
            title = { Text(bi(language, "Add Village Shop / Service", "नई ग्रामीण दुकान / सेवा जोड़ें"), color = NeonAmber) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Business / Service Name") }, singleLine = true)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        categories.drop(1).forEach { c ->
                            FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c) })
                        }
                    }
                    OutlinedTextField(value = owner, onValueChange = { owner = it }, label = { Text("Owner / Worker Name") }, singleLine = true)
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone Number") }, singleLine = true)
                    OutlinedTextField(value = village, onValueChange = { village = it }, label = { Text("Village / Block") }, singleLine = true)
                    OutlinedTextField(value = rate, onValueChange = { rate = it }, label = { Text("Services & Rates") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (name.isNotBlank() && phone.isNotBlank()) {
                            onAddBusiness(name, category, owner.ifBlank { "Local Provider" }, phone, village.ifBlank { "Local Area" }, rate)
                            showAddDialog = false
                        }
                    }
                ) {
                    Text(bi(language, "Publish", "जोड़ें"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text(bi(language, "Cancel", "रद्द करें"))
                }
            }
        )
    }
}
