package com.example.ui.screens

import android.content.Intent
import android.graphics.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.example.R
import com.example.data.ai.AiResponse
import com.example.data.local.AppLanguage
import com.example.ui.components.*
import com.example.ui.localization.bi
import com.example.ui.theme.*
import kotlinx.coroutines.launch
import java.io.File

@Composable
fun CreatorStudioScreen(
    language: AppLanguage,
    aiOutput: AiResponse?,
    isAiBusy: Boolean,
    onToggleLanguage: () -> Unit,
    onBack: () -> Unit,
    onGenerateBrief: (String, String, String, String) -> Unit,
    onSaveStudioBitmap: suspend (Bitmap, String) -> File
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var assetType by remember { mutableStateOf("YouTube Thumbnail") }
    var style by remember { mutableStateOf("Cyberpunk Neon") }
    var headline by remember { mutableStateOf("NEXUS AI SUPER APP") }
    var subtitle by remember { mutableStateOf("Next-Gen Digital Control Centre") }
    var aiPrompt by remember { mutableStateOf("") }
    var renderedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var exportedFile by remember { mutableStateOf<File?>(null) }
    var exportStatus by remember { mutableStateOf<String?>(null) }

    val assetTypes = listOf("YouTube Thumbnail", "3D Logo Concept", "Poster", "Social Design")
    val styles = listOf("Cyberpunk Neon", "Royal Violet", "Emerald Matrix", "Crimson Fire")

    val aspectRatio = when (assetType) {
        "YouTube Thumbnail" -> "16:9"
        "Poster" -> "3:4"
        else -> "1:1"
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .navigationBarsPadding(),
        contentPadding = PaddingValues(bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            NexusModuleTopBar(
                title = bi(language, "Creator AI Studio", "क्रिएटर AI स्टूडियो"),
                subtitle = bi(language, "Thumbnails • 3D Logos • Posters • PNG Export", "थंबनेल • 3D लोगो • पोस्टर • PNG एक्सपोर्ट"),
                language = language,
                onToggleLanguage = onToggleLanguage,
                onBack = onBack
            )
        }

        // Showcase Artwork Header
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(145.dp)
                    .clip(RoundedCornerShape(20.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_creator_clapper_1797140262926),
                    contentDescription = "Creator AI Studio Clapperboard Banner",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        item {
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                accentColor = NeonCrimson
            ) {
                Text(
                    text = bi(language, "Studio Format & Visual Style", "डिज़ाइन फॉर्मेट और स्टाइल"),
                    style = MaterialTheme.typography.titleMedium,
                    color = NeonCyan
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    assetTypes.forEach { t ->
                        FilterChip(selected = assetType == t, onClick = { assetType = t }, label = { Text(t) })
                    }
                }
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    styles.forEach { s ->
                        FilterChip(selected = style == s, onClick = { style = s }, label = { Text(s) })
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = headline,
                    onValueChange = { headline = it },
                    label = { Text(bi(language, "Title / Logo Monogram", "शीर्षक / लोगो टेक्स्ट")) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("creator_headline_input")
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = subtitle,
                    onValueChange = { subtitle = it },
                    label = { Text(bi(language, "Subtitle / Tagline", "उपशीर्षक / टैगलाइन")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))

                NeonButton(
                    text = bi(language, "Render & Export Studio PNG ($aspectRatio)", "स्टूडियो PNG बनाएँ ($aspectRatio)"),
                    icon = Icons.Default.AutoFixHigh,
                    accentStart = NeonCrimson,
                    accentEnd = NeonPurple,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("creator_render_png_button"),
                    onClick = {
                        val bmp = renderStudioGraphic(assetType, style, headline, subtitle)
                        renderedBitmap = bmp
                        scope.launch {
                            val fileName = "nexus_${assetType.lowercase().replace(" ", "_")}_${System.currentTimeMillis() % 10000}.png"
                            val file = onSaveStudioBitmap(bmp, fileName)
                            exportedFile = file
                            exportStatus = bi(
                                language,
                                "Saved HD PNG: ${file.name} (${bmp.width}×${bmp.height}px)",
                                "HD PNG सहेजा गया: ${file.name} (${bmp.width}×${bmp.height}px)"
                            )
                        }
                    }
                )

                if (renderedBitmap != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Image(
                        bitmap = renderedBitmap!!.asImageBitmap(),
                        contentDescription = "Rendered Creator Graphic",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .clip(RoundedCornerShape(14.dp))
                    )
                }
                if (exportStatus != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(exportStatus!!, style = MaterialTheme.typography.bodySmall, color = NeonEmerald)
                }
                if (exportedFile != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = {
                            val uri = FileProvider.getUriForFile(
                                context,
                                "${context.packageName}.fileprovider",
                                exportedFile!!
                            )
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "image/png"
                                putExtra(Intent.EXTRA_STREAM, uri)
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }
                            context.startActivity(Intent.createChooser(intent, "Share Creator PNG"))
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, tint = NeonCyan)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(bi(language, "Share Exported PNG", "PNG शेयर करें"), color = NeonCyan)
                    }
                }
            }
        }

        // AI Image Concept Prompting (routed to AiRepository)
        item {
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                accentColor = NeonPurple
            ) {
                Text(
                    text = bi(language, "AI Creative Concept Generator", "AI क्रिएटिव कॉन्सेप्ट जनरेटर"),
                    style = MaterialTheme.typography.titleMedium,
                    color = NeonVioletGlow
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = aiPrompt,
                    onValueChange = { aiPrompt = it },
                    label = { Text(bi(language, "Describe AI image, logo, or thumbnail idea...", "AI इमेज, लोगो या थंबनेल आइडिया लिखें...")) },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                NeonButton(
                    text = if (isAiBusy) bi(language, "Designing Concept...", "कॉन्सेप्ट बन रहा है...")
                    else bi(language, "Generate AI Design Brief", "AI डिज़ाइन ब्लूप्रिंट बनाएँ"),
                    icon = Icons.Default.Palette,
                    enabled = !isAiBusy && aiPrompt.isNotBlank(),
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { onGenerateBrief(assetType, aiPrompt, style, aspectRatio) }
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

private fun renderStudioGraphic(
    assetType: String,
    style: String,
    headline: String,
    subtitle: String
): Bitmap {
    val (w, h) = when (assetType) {
        "YouTube Thumbnail" -> 1280 to 720
        "Poster" -> 900 to 1200
        else -> 1024 to 1024
    }
    val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bmp)

    val (c1, c2) = when (style) {
        "Royal Violet" -> Color.parseColor("#9D4EDD") to Color.parseColor("#3B82F6")
        "Emerald Matrix" -> Color.parseColor("#00F5A0") to Color.parseColor("#00E5FF")
        "Crimson Fire" -> Color.parseColor("#FF4D6D") to Color.parseColor("#FFB703")
        else -> Color.parseColor("#00E5FF") to Color.parseColor("#9D4EDD")
    }

    // Obsidian base
    val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    bgPaint.shader = LinearGradient(
        0f, 0f, w.toFloat(), h.toFloat(),
        intArrayOf(Color.parseColor("#05070D"), Color.parseColor("#0E1730"), Color.parseColor("#05070D")),
        null,
        Shader.TileMode.CLAMP
    )
    canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), bgPaint)

    // Ambient neon radial flares
    val glow1 = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader = RadialGradient(w * 0.2f, h * 0.25f, w * 0.55f, Color.argb(120, Color.red(c1), Color.green(c1), Color.blue(c1)), Color.TRANSPARENT, Shader.TileMode.CLAMP)
    }
    val glow2 = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader = RadialGradient(w * 0.82f, h * 0.78f, w * 0.6f, Color.argb(130, Color.red(c2), Color.green(c2), Color.blue(c2)), Color.TRANSPARENT, Shader.TileMode.CLAMP)
    }
    canvas.drawCircle(w * 0.2f, h * 0.25f, w * 0.55f, glow1)
    canvas.drawCircle(w * 0.82f, h * 0.78f, w * 0.6f, glow2)

    // Glass frame border
    val margin = w * 0.06f
    val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.style = Paint.Style.STROKE
        strokeWidth = 6f
        shader = LinearGradient(margin, margin, w - margin, h - margin, c1, c2, Shader.TileMode.CLAMP)
    }
    canvas.drawRoundRect(RectF(margin, margin, w - margin, h - margin), 44f, 44f, borderPaint)

    // Center geometric emblem for 3D Logo Concept
    if (assetType == "3D Logo Concept") {
        val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.style = Paint.Style.STROKE
            strokeWidth = 14f
            shader = LinearGradient(w * 0.3f, h * 0.2f, w * 0.7f, h * 0.6f, c1, c2, Shader.TileMode.CLAMP)
        }
        canvas.drawCircle(w / 2f, h * 0.38f, w * 0.19f, ringPaint)
    }

    // Badge
    val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = c1
        textSize = w * 0.032f
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
        letterSpacing = 0.14f
    }
    canvas.drawText(assetType.uppercase(), w / 2f, h * 0.18f, badgePaint)

    // Headline
    val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = if (assetType == "YouTube Thumbnail") w * 0.068f else w * 0.075f
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
        setShadowLayer(22f, 0f, 0f, c1)
    }
    canvas.drawText(headline.ifBlank { "NEXUS AI" }.take(26), w / 2f, h * 0.58f, titlePaint)

    // Subtitle
    val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#C8DCFF")
        textSize = w * 0.036f
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        textAlign = Paint.Align.CENTER
    }
    canvas.drawText(subtitle.take(44), w / 2f, h * 0.69f, subPaint)

    // Footer watermark tag
    val footPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = c2
        textSize = w * 0.025f
        typeface = Typeface.MONOSPACE
        textAlign = Paint.Align.CENTER
    }
    canvas.drawText("DESIGNED IN NEXUS CREATOR STUDIO • $style", w / 2f, h * 0.88f, footPaint)

    return bmp
}
