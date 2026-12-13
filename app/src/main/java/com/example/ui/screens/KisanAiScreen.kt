package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ai.AiResponse
import com.example.data.local.AppLanguage
import com.example.data.local.FarmRecordEntity
import com.example.ui.components.*
import com.example.ui.localization.bi
import com.example.ui.theme.*
import java.util.Locale

private data class CropSpec(
    val nameEn: String,
    val nameHi: String,
    val season: String,
    val ureaKgPerAcre: Double,
    val dapKgPerAcre: Double,
    val mopKgPerAcre: Double,
    val seedKgPerAcre: Double,
    val seedCostPerKg: Double,
    val guideEn: String,
    val guideHi: String
)

private val CROP_SPECS = listOf(
    CropSpec("Wheat", "गेहूँ", "Rabi (Nov–Mar)", 110.0, 55.0, 25.0, 45.0, 42.0,
        "Crown root irrigation at 21 days is critical. Apply half Urea at sowing and rest after first irrigation.",
        "बुवाई के 21 दिन बाद पहली सिंचाई अत्यंत आवश्यक है। आधी यूरिया बुवाई और आधी पहली सिंचाई पर दें।"),
    CropSpec("Paddy", "धान", "Kharif (Jun–Oct)", 100.0, 50.0, 30.0, 12.0, 65.0,
        "Maintain 2-5 cm standing water during transplanting and tillering. Use Zinc Sulphate 10 kg/acre if leaves yellow.",
        "रोपाई के समय खेत में 2-5 सेमी पानी रखें। पत्तियाँ पीली पड़ने पर 10 किग्रा/एकड़ जिंक सल्फेट डालें।"),
    CropSpec("Maize", "मक्का", "Rabi / Kharif", 120.0, 60.0, 30.0, 8.0, 240.0,
        "Ensure good field drainage; maize is sensitive to waterlogging. Earthing up at 30 days prevents lodging.",
        "खेत में जल-निकासी अच्छी रखें। 30 दिन पर मिट्टी चढ़ाने से पौधे गिरते नहीं हैं।"),
    CropSpec("Mustard", "सरसों", "Rabi (Oct–Feb)", 65.0, 40.0, 15.0, 2.5, 130.0,
        "Sulfur application improves oil percentage. Watch for aphids during flowering.",
        "सल्फर के प्रयोग से तेल की मात्रा बढ़ती है। फूल आते समय माहू कीट की निगरानी रखें।"),
    CropSpec("Potato", "आलू", "Rabi (Oct–Feb)", 130.0, 85.0, 75.0, 1000.0, 22.0,
        "Treat seed tubers with Carbendazim before planting. Light frequent irrigation gives uniform tuber size.",
        "बुवाई से पहले आलू बीज का उपचार करें। हल्की और नियमित सिंचाई से कंद बड़े होते हैं।")
)

@Composable
fun KisanAiScreen(
    language: AppLanguage,
    farmRecords: List<FarmRecordEntity>,
    aiOutput: AiResponse?,
    isAiBusy: Boolean,
    onToggleLanguage: () -> Unit,
    onBack: () -> Unit,
    onAddFarmRecord: (String, String, String, Double, String) -> Unit,
    onDeleteFarmRecord: (Long) -> Unit,
    onAskCropAdvice: (String, String) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedCropIndex by remember { mutableIntStateOf(0) }
    var areaInput by remember { mutableStateOf("1.0") }
    var areaUnit by remember { mutableStateOf("Acre") }
    var cropQuery by remember { mutableStateOf("") }

    // Land converter state
    var convertValue by remember { mutableStateOf("1") }
    var convertUnit by remember { mutableStateOf("Bigha") }

    // Ledger state
    var recordTitle by remember { mutableStateOf("") }
    var recordAmount by remember { mutableStateOf("") }
    var recordType by remember { mutableStateOf("EXPENSE") }

    val crop = CROP_SPECS[selectedCropIndex]
    val areaVal = areaInput.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
    val areaInAcres = when (areaUnit) {
        "Bigha" -> areaVal * 0.625 // Bihar standard Bigha (20 Katha = 0.625 Acre)
        "Katha" -> areaVal * 0.03125
        "Hectare" -> areaVal * 2.47105
        else -> areaVal
    }

    val totalIncome = farmRecords.filter { it.recordType == "INCOME" }.sumOf { it.amountInr }
    val totalExpense = farmRecords.filter { it.recordType == "EXPENSE" }.sumOf { it.amountInr }
    val netProfit = totalIncome - totalExpense

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .navigationBarsPadding()
    ) {
        NexusModuleTopBar(
            title = bi(language, "Kisan AI • Smart Farming", "किसान AI • स्मार्ट खेती"),
            subtitle = bi(language, "Fertilizer • Bigha/Katha • Seeds • P&L", "खाद • बीघा/कट्ठा • बीज • लाभ-हानि"),
            language = language,
            onToggleLanguage = onToggleLanguage,
            onBack = onBack
        )

        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            containerColor = NexusDeepSpace,
            contentColor = NeonEmerald,
            edgePadding = 12.dp
        ) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text(bi(language, "Crop & NPK", "फसल व खाद")) })
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text(bi(language, "Land Converter", "जमीन माप")) })
            Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text(bi(language, "Seed Planner", "बीज योजना")) })
            Tab(selected = selectedTab == 3, onClick = { selectedTab = 3 }, text = { Text(bi(language, "Profit & Loss", "लाभ-हानि")) })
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
                            painter = painterResource(id = R.drawable.img_kisan_banner_1797140264045),
                            contentDescription = "Kisan AI Smart Farming Guide",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(144.dp)
                                .clip(RoundedCornerShape(20.dp))
                        )
                    }
                    item {
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CROP_SPECS.forEachIndexed { idx, c ->
                                FilterChip(
                                    selected = selectedCropIndex == idx,
                                    onClick = { selectedCropIndex = idx },
                                    label = { Text(bi(language, c.nameEn, c.nameHi)) }
                                )
                            }
                        }
                    }

                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth(), accentColor = NeonEmerald) {
                            Text(
                                text = "${bi(language, crop.nameEn, crop.nameHi)} • ${crop.season}",
                                style = MaterialTheme.typography.titleMedium,
                                color = NeonEmerald
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = bi(language, crop.guideEn, crop.guideHi),
                                style = MaterialTheme.typography.bodySmall,
                                color = NexusTextSecondary
                            )
                        }
                    }

                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth(), accentColor = NeonCyan) {
                            Text(
                                text = bi(language, "Fertilizer Calculator (NPK)", "उर्वरक कैलकुलेटर (खाद मात्रा)"),
                                style = MaterialTheme.typography.titleMedium,
                                color = NeonCyan
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            OutlinedTextField(
                                value = areaInput,
                                onValueChange = { areaInput = it },
                                label = { Text(bi(language, "Field Area", "खेत का क्षेत्रफल")) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("kisan_area_input")
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("Acre", "Bigha", "Katha", "Hectare").forEach { unit ->
                                    FilterChip(
                                        selected = areaUnit == unit,
                                        onClick = { areaUnit = unit },
                                        label = { Text(unit) }
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            val ureaKg = crop.ureaKgPerAcre * areaInAcres
                            val dapKg = crop.dapKgPerAcre * areaInAcres
                            val mopKg = crop.mopKgPerAcre * areaInAcres
                            val estCost = (ureaKg / 45.0) * 266.5 + (dapKg / 50.0) * 1350.0 + (mopKg / 50.0) * 1700.0

                            FertilizerRow("Urea (यूरिया)", ureaKg, ureaKg / 45.0, "45kg bag")
                            FertilizerRow("DAP (डीएपी)", dapKg, dapKg / 50.0, "50kg bag")
                            FertilizerRow("MOP / Potash (पोटाश)", mopKg, mopKg / 50.0, "50kg bag")
                            HorizontalDivider(color = NexusGlassBorder, modifier = Modifier.padding(vertical = 8.dp))
                            Text(
                                text = bi(
                                    language,
                                    "Estimated Fertilizer Cost: ₹${estCost.toInt()} (${String.format(Locale.US, "%.2f", areaInAcres)} Acres)",
                                    "अनुमानित खाद खर्च: ₹${estCost.toInt()} (${String.format(Locale.US, "%.2f", areaInAcres)} एकड़)"
                                ),
                                style = MaterialTheme.typography.titleSmall,
                                color = NeonAmber
                            )
                        }
                    }

                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth(), accentColor = NeonPurple) {
                            Text(
                                text = bi(language, "Ask Kisan AI Advisor", "किसान AI सलाहकार से पूछें"),
                                style = MaterialTheme.typography.titleSmall,
                                color = NeonVioletGlow
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = cropQuery,
                                onValueChange = { cropQuery = it },
                                label = { Text(bi(language, "Leaf yellowing, pest, irrigation...", "पत्ती पीली पड़ना, कीट, सिंचाई...")) },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            NeonButton(
                                text = bi(language, "Get Crop Guidance", "फसल सलाह प्राप्त करें"),
                                icon = Icons.Default.Eco,
                                enabled = !isAiBusy && cropQuery.isNotBlank(),
                                modifier = Modifier.fillMaxWidth(),
                                onClick = { onAskCropAdvice(crop.nameEn, cropQuery) }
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
                val raw = convertValue.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
                val sqFt = when (convertUnit) {
                    "Bigha" -> raw * 27220.0
                    "Katha" -> raw * 1361.0
                    "Dhur" -> raw * 68.05
                    "Decimal" -> raw * 435.6
                    "Acre" -> raw * 43560.0
                    "Hectare" -> raw * 107639.1
                    else -> raw
                }
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth(), accentColor = NeonCyan) {
                            Text(
                                text = bi(language, "Bihar Land Measurement Converter", "बिहार जमीन माप कनवर्टर"),
                                style = MaterialTheme.typography.titleMedium,
                                color = NeonCyan
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = convertValue,
                                onValueChange = { convertValue = it },
                                label = { Text(bi(language, "Enter Value", "मान दर्ज करें")) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("kisan_land_input")
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf("Bigha", "Katha", "Dhur", "Decimal", "Acre", "Hectare", "Sq.Ft").forEach { u ->
                                    FilterChip(selected = convertUnit == u, onClick = { convertUnit = u }, label = { Text(u) })
                                }
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            val conversions = listOf(
                                "Bigha (बीघा)" to sqFt / 27220.0,
                                "Katha (कट्ठा)" to sqFt / 1361.0,
                                "Dhur (धुर)" to sqFt / 68.05,
                                "Decimal (डिसमिल)" to sqFt / 435.6,
                                "Acre (एकड़)" to sqFt / 43560.0,
                                "Hectare (हेक्टेयर)" to sqFt / 107639.1,
                                "Sq. Feet (वर्ग फुट)" to sqFt
                            )
                            conversions.forEach { (label, v) ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 5.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(label, style = MaterialTheme.typography.bodyMedium, color = NexusTextSecondary)
                                    Text(
                                        String.format(Locale.US, "%.3f", v),
                                        style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFamily),
                                        color = NeonEmerald
                                    )
                                }
                            }
                        }
                    }
                }
            }

            2 -> {
                val seedKg = crop.seedKgPerAcre * areaInAcres
                val seedCost = seedKg * crop.seedCostPerKg
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth(), accentColor = NeonAmber) {
                            Text(
                                text = bi(language, "Seed Planning Calculator", "बीज योजना कैलकुलेटर"),
                                style = MaterialTheme.typography.titleMedium,
                                color = NeonAmber
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "${bi(language, crop.nameEn, crop.nameHi)} • ${String.format(Locale.US, "%.2f", areaInAcres)} Acres",
                                style = MaterialTheme.typography.labelLarge,
                                color = NeonCyan
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(bi(language, "Recommended Seed Rate", "अनुशंसित बीज मात्रा"), color = NexusTextSecondary)
                                Text("${String.format(Locale.US, "%.1f", seedKg)} kg", color = NeonEmerald, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(bi(language, "Estimated Seed Budget", "अनुमानित बीज बजट"), color = NexusTextSecondary)
                                Text("₹${seedCost.toInt()}", color = NeonAmber, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = bi(
                                    language,
                                    "Tip: Change crop or field area on the Crop & NPK tab to recalculate instantly.",
                                    "टिप: फसल या खेत क्षेत्रफल बदलने पर बीज मात्रा अपने आप अपडेट हो जाएगी।"
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = NexusTextMuted
                            )
                        }
                    }
                }
            }

            3 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth(), accentColor = if (netProfit >= 0) NeonEmerald else NeonCrimson) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(bi(language, "Income", "आय"), style = MaterialTheme.typography.labelSmall, color = NexusTextSecondary)
                                    Text("₹${totalIncome.toInt()}", style = MaterialTheme.typography.titleMedium, color = NeonEmerald)
                                }
                                Column {
                                    Text(bi(language, "Expenses", "खर्च"), style = MaterialTheme.typography.labelSmall, color = NexusTextSecondary)
                                    Text("₹${totalExpense.toInt()}", style = MaterialTheme.typography.titleMedium, color = NeonCrimson)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(bi(language, "Net Profit/Loss", "शुद्ध लाभ/हानि"), style = MaterialTheme.typography.labelSmall, color = NexusTextSecondary)
                                    Text(
                                        "${if (netProfit >= 0) "+" else ""}₹${netProfit.toInt()}",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = if (netProfit >= 0) NeonCyan else NeonCrimson,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth(), accentColor = NeonCyan) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilterChip(
                                    selected = recordType == "EXPENSE",
                                    onClick = { recordType = "EXPENSE" },
                                    label = { Text(bi(language, "Expense (खर्च)", "खर्च")) }
                                )
                                FilterChip(
                                    selected = recordType == "INCOME",
                                    onClick = { recordType = "INCOME" },
                                    label = { Text(bi(language, "Income (आय)", "आय / बिक्री")) }
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = recordTitle,
                                onValueChange = { recordTitle = it },
                                label = { Text(bi(language, "Description (e.g., DAP bags, Wheat sale)", "विवरण (जैसे: DAP खाद, गेहूँ बिक्री)")) },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("kisan_ledger_title")
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = recordAmount,
                                onValueChange = { recordAmount = it },
                                label = { Text(bi(language, "Amount (₹)", "राशि (₹)")) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("kisan_ledger_amount")
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            NeonButton(
                                text = bi(language, "Add Entry", "हिसाब जोड़ें"),
                                icon = Icons.Default.Add,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("kisan_ledger_add_button"),
                                onClick = {
                                    val amt = recordAmount.toDoubleOrNull() ?: 0.0
                                    if (recordTitle.isNotBlank() && amt > 0) {
                                        onAddFarmRecord(recordTitle.trim(), recordType, crop.nameEn, amt, "")
                                        recordTitle = ""
                                        recordAmount = ""
                                    }
                                }
                            )
                        }
                    }

                    items(farmRecords, key = { it.id }) { rec ->
                        val isInc = rec.recordType == "INCOME"
                        GlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            accentColor = if (isInc) NeonEmerald else NeonCrimson,
                            contentPadding = PaddingValues(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(rec.title, style = MaterialTheme.typography.titleSmall, color = NexusTextPrimary)
                                    Text("${rec.crop} • ${rec.recordType}", style = MaterialTheme.typography.labelSmall, color = NexusTextSecondary)
                                }
                                Text(
                                    text = "${if (isInc) "+" else "-"}₹${rec.amountInr.toInt()}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (isInc) NeonEmerald else NeonCrimson,
                                    fontWeight = FontWeight.Bold
                                )
                                IconButton(onClick = { onDeleteFarmRecord(rec.id) }) {
                                    Icon(Icons.Default.DeleteOutline, contentDescription = "Delete record", tint = NexusTextMuted)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FertilizerRow(name: String, kg: Double, bags: Double, bagLabel: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(name, style = MaterialTheme.typography.bodyMedium, color = NexusTextPrimary)
        Text(
            text = "${String.format(Locale.US, "%.1f", kg)} kg (${String.format(Locale.US, "%.1f", bags)} × $bagLabel)",
            style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFamily),
            color = NeonEmerald
        )
    }
}
