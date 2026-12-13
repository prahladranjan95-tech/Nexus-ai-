package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.AppLanguage
import com.example.ui.components.CosmicBackdrop
import com.example.ui.components.GlassCard
import com.example.ui.components.NeonButton
import com.example.ui.components.NexusMascotAvatar
import com.example.ui.localization.bi
import com.example.ui.theme.*
import kotlinx.coroutines.launch

private data class OnboardingPage(
    val badgeEn: String,
    val badgeHi: String,
    val titleEn: String,
    val titleHi: String,
    val descEn: String,
    val descHi: String,
    val highlightsEn: List<String>,
    val highlightsHi: List<String>,
    val accent: Color,
    val icon: ImageVector,
    val useAvatar: Boolean = false,
    val artworkRes: Int? = null
)

@Composable
fun OnboardingScreen(
    language: AppLanguage,
    onToggleLanguage: () -> Unit,
    onFinishOnboarding: () -> Unit
) {
    val pages = listOf(
        OnboardingPage(
            badgeEn = "WELCOME TO NEXUS AI",
            badgeHi = "NEXUS AI में आपका स्वागत है",
            titleEn = "Your Smart AI Companion",
            titleHi = "आपका स्मार्ट AI कंपैनियन",
            descEn = "Live Screen Understanding, CameraX Vision, Hands-Free Hindi/English Voice, and Encrypted Personal AI Memory — all with strict privacy controls.",
            descHi = "लाइव स्क्रीन समझ, कैमरा विज़न, हैंड्स-फ़्री हिन्दी/अंग्रेज़ी वॉइस और एन्क्रिप्टेड पर्सनल मेमोरी — पूर्ण गोपनीयता नियंत्रण के साथ।",
            highlightsEn = listOf("AI Assistant & Encrypted Memory", "Live Camera Vision & Screen Context", "Education, Farming & Much More..."),
            highlightsHi = listOf("AI असिस्टेंट व एन्क्रिप्टेड मेमोरी", "लाइव कैमरा विज़न व स्क्रीन संदर्भ", "शिक्षा, खेती और बहुत कुछ..."),
            accent = NeonEmerald,
            icon = Icons.Default.AutoAwesome,
            useAvatar = true
        ),
        OnboardingPage(
            badgeEn = "DEVELOPER & CYBER COMMAND",
            badgeHi = "डेवलपर व साइबर कमांड",
            titleEn = "Code Studio & Kali Control",
            titleHi = "कोडिंग स्टूडियो व काली कंट्रोल",
            descEn = "Write Python, HTML, CSS & JavaScript with live mobile preview, sync GitHub repos, and execute user-approved remote Kali Linux commands safely.",
            descHi = "पायथन, HTML, CSS और JS लिखें, लाइव वेब प्रीव्यू देखें, GitHub रिपॉज़िटरी सिंक करें और सुरक्षित काली लिनक्स ब्रिज नियंत्रित करें।",
            highlightsEn = listOf("Live HTML/CSS/JS WebView", "GitHub Repository Sync", "Approval-Gated Kali Terminal"),
            highlightsHi = listOf("लाइव HTML/CSS/JS प्रीव्यू", "GitHub रिपॉज़िटरी सिंक", "अनुमोदित काली टर्मिनल"),
            accent = NeonCyan,
            icon = Icons.Default.Terminal,
            artworkRes = R.drawable.img_nexus_hero_1797139085137
        ),
        OnboardingPage(
            badgeEn = "INDIA SUPER-SUITE • 12 MODULES",
            badgeHi = "इंडिया सुपर-सूट • 12 मॉड्यूल",
            titleEn = "Study, Farm, Forms & Create",
            titleHi = "पढ़ाई, खेती, फॉर्म और क्रिएशन",
            descEn = "Bihar Board Class 10 & 12 notes and mock tests, Kisan NPK & Bigha calculators, FormSaathi photo resizer, English speaking coach, GaonConnect & Creator Studio.",
            descHi = "बिहार बोर्ड 10वीं-12वीं नोट्स व मॉक टेस्ट, किसान खाद-बीघा कैलकुलेटर, फॉर्मसाथी फोटो रीसाइज़र, इंग्लिश कोच, गाँव कनेक्ट व क्रिएटर स्टूडियो।",
            highlightsEn = listOf("Education AI & English Coach", "Kisan AI & GaonConnect", "FormSaathi & HD Creator PNG"),
            highlightsHi = listOf("एजुकेशन AI व इंग्लिश कोच", "किसान AI व गाँव कनेक्ट", "फॉर्मसाथी व HD क्रिएटर PNG"),
            accent = NeonPurple,
            icon = Icons.Default.RocketLaunch,
            artworkRes = R.drawable.img_creator_clapper_1797140262926
        )
    )

    val pagerState = rememberPagerState(pageCount = { pages.size })
    val scope = rememberCoroutineScope()

    CosmicBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .testTag("onboarding_screen"),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top controls: Language + Skip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = onToggleLanguage,
                    shape = RoundedCornerShape(99.dp),
                    color = NexusGlassElevated,
                    border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.5f)),
                    modifier = Modifier.defaultMinSize(minHeight = 40.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Default.Translate, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(16.dp))
                        Text(
                            text = if (language == AppLanguage.HI) "हिन्दी" else "English",
                            style = MaterialTheme.typography.labelMedium,
                            color = NexusTextPrimary
                        )
                    }
                }

                TextButton(
                    onClick = onFinishOnboarding,
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("onboarding_skip_button")
                ) {
                    Text(
                        text = bi(language, "Skip", "छोड़ें"),
                        style = MaterialTheme.typography.labelLarge,
                        color = NexusTextSecondary
                    )
                }
            }

            // Swipeable Pager
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { index ->
                val page = pages[index]
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    // Hero Visual
                    if (page.useAvatar) {
                        NexusMascotAvatar(size = 182.dp)
                    } else if (page.artworkRes != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                                .clip(RoundedCornerShape(24.dp))
                        ) {
                            Image(
                                painter = painterResource(id = page.artworkRes),
                                contentDescription = bi(language, page.titleEn, page.titleHi),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(Color.Transparent, NexusObsidian.copy(alpha = 0.72f))
                                        )
                                    )
                            )
                            Surface(
                                shape = CircleShape,
                                color = page.accent.copy(alpha = 0.22f),
                                border = BorderStroke(1.dp, page.accent),
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(14.dp)
                                    .size(52.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(page.icon, contentDescription = null, tint = page.accent, modifier = Modifier.size(26.dp))
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(22.dp))

                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        accentColor = page.accent,
                        secondaryAccent = NeonPurple,
                        cornerRadius = 24.dp
                    ) {
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = page.accent.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, page.accent.copy(alpha = 0.55f))
                        ) {
                            Text(
                                text = bi(language, page.badgeEn, page.badgeHi),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = page.accent
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = bi(language, page.titleEn, page.titleHi),
                            style = MaterialTheme.typography.headlineSmall,
                            color = NexusTextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = bi(language, page.descEn, page.descHi),
                            style = MaterialTheme.typography.bodyMedium,
                            color = NexusTextSecondary
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        val bullets = if (language == AppLanguage.HI) page.highlightsHi else page.highlightsEn
                        bullets.forEach { bullet ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(vertical = 3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = page.accent,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = bullet,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = NexusTextPrimary
                                )
                            }
                        }
                    }
                }
            }

            // Animated Page Indicators
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(vertical = 12.dp)
            ) {
                repeat(pages.size) { i ->
                    val selected = pagerState.currentPage == i
                    val dotWidth by animateDpAsState(if (selected) 28.dp else 8.dp, label = "dot_w")
                    val dotColor by animateColorAsState(
                        if (selected) NeonCyan else NexusGlassBorder,
                        label = "dot_c"
                    )
                    Box(
                        modifier = Modifier
                            .height(8.dp)
                            .width(dotWidth)
                            .clip(CircleShape)
                            .background(dotColor)
                    )
                }
            }

            // Next / Get Started CTA
            val isLast = pagerState.currentPage == pages.lastIndex
            NeonButton(
                text = if (isLast) bi(language, "Get Started", "शुरू करें")
                else bi(language, "Continue", "आगे बढ़ें"),
                icon = if (isLast) Icons.Default.RocketLaunch else Icons.AutoMirrored.Filled.ArrowForward,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("onboarding_next_button"),
                onClick = {
                    if (isLast) {
                        onFinishOnboarding()
                    } else {
                        scope.launch {
                            pagerState.animateScrollToPage(pagerState.currentPage + 1)
                        }
                    }
                }
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = bi(language, "Swipe left or tap Continue", "बाएँ स्वाइप करें या आगे बढ़ें दबाएँ"),
                style = MaterialTheme.typography.labelSmall,
                color = NexusTextMuted,
                textAlign = TextAlign.Center
            )
        }
    }
}
