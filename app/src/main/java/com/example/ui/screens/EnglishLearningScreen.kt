package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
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
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.ai.AiResponse
import com.example.data.local.AppLanguage
import com.example.ui.components.*
import com.example.ui.localization.bi
import com.example.ui.theme.*
import com.example.utils.VoiceEngine

private data class EnglishLesson(
    val level: String,
    val titleEn: String,
    val titleHi: String,
    val explanationHi: String,
    val ruleFormula: String,
    val sampleEnglish: String,
    val sampleHindi: String
)

private data class VocabWord(
    val word: String,
    val pronunciation: String,
    val hindiMeaning: String,
    val example: String
)

private val LESSONS = listOf(
    EnglishLesson(
        "Level 0 • Basics",
        "Self Introduction & Greetings",
        "अपना परिचय और अभिवादन",
        "अंग्रेज़ी बोलने की शुरुआत सरल परिचय से करें। 'My name is...' और 'I am from...' का प्रयोग करें।",
        "My name is [Name]. I live in [City]. I am a [Student/Developer].",
        "Hello! My name is Rahul. I am from Bihar and I am learning English every day.",
        "नमस्ते! मेरा नाम राहुल है। मैं बिहार से हूँ और रोज़ अंग्रेज़ी सीख रहा हूँ।"
    ),
    EnglishLesson(
        "Level 1 • Present Tense",
        "Daily Routine (Simple Present)",
        "दैनिक दिनचर्या (वर्तमान काल)",
        "रोज़ होने वाले कामों के लिए Verb का पहला रूप (V1) लगाते हैं। He/She/It के साथ s/es जोड़ते हैं।",
        "Subject + V1 (s/es) + Object",
        "I wake up at six in the morning and study for two hours.",
        "मैं सुबह छह बजे उठता हूँ और दो घंटे पढ़ाई करता हूँ।"
    ),
    EnglishLesson(
        "Level 2 • Past Tense",
        "Talking About Yesterday (Simple Past)",
        "बीते कल की बात (भूतकाल)",
        "जो काम पूरा हो चुका है, उसके लिए Verb का दूसरा रूप (V2) उपयोग होता है।",
        "Subject + V2 + Object",
        "Yesterday I completed my coding project and submitted my form.",
        "कल मैंने अपना कोडिंग प्रोजेक्ट पूरा किया और अपना फॉर्म जमा किया।"
    ),
    EnglishLesson(
        "Level 3 • Conversation",
        "Polite Requests & Interviews",
        "विनम्र निवेदन और इंटरव्यू",
        "विनम्रता दिखाने के लिए 'Could you please...' या 'May I...' से वाक्य शुरू करें।",
        "Could you please + V1 + ... ?",
        "Could you please explain this concept again? I want to understand it clearly.",
        "क्या आप कृपया इस विषय को फिर से समझा सकते हैं? मैं इसे स्पष्ट समझना चाहता हूँ।"
    )
)

private val VOCABULARY = listOf(
    VocabWord("Confident", "कॉन-फि-डेंट", "आत्मविश्वासी", "She feels confident speaking English in public."),
    VocabWord("Opportunity", "ऑ-पॉर-च्यू-नि-टी", "अवसर / मौका", "Learning technology creates new opportunities."),
    VocabWord("Consistent", "कॉन-सिस-टेंट", "निरंतर / नियमित", "Be consistent for 15 minutes daily to master grammar."),
    VocabWord("Achieve", "अ-चीव", "प्राप्त करना / हासिल करना", "Hard work helps you achieve your goals."),
    VocabWord("Appreciate", "अ-प्री-शिए-ट", "सराहना करना", "I appreciate your help with my studies.")
)

private val SPEAKING_DRILLS = listOf(
    "I am learning English step by step every single day.",
    "Technology and education can transform our village.",
    "Could you please tell me the way to the railway station?",
    "My goal is to speak English fluently and confidently."
)

@Composable
fun EnglishLearningScreen(
    language: AppLanguage,
    voiceEngine: VoiceEngine,
    aiOutput: AiResponse?,
    isAiBusy: Boolean,
    onToggleLanguage: () -> Unit,
    onBack: () -> Unit,
    onCoachEnglish: (String, String?) -> Unit
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var drillIndex by remember { mutableIntStateOf(0) }
    var spokenText by remember { mutableStateOf("") }
    var isListening by remember { mutableStateOf(false) }
    var micNotice by remember { mutableStateOf<String?>(null) }

    val targetDrill = SPEAKING_DRILLS[drillIndex]

    val micPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            isListening = true
            voiceEngine.startListening(
                language = AppLanguage.EN,
                onRmsChanged = {},
                onPartial = { spokenText = it },
                onFinal = { res ->
                    isListening = false
                    spokenText = res
                    onCoachEnglish(res, targetDrill)
                },
                onError = { err ->
                    isListening = false
                    micNotice = err
                }
            )
        } else {
            micNotice = bi(language, "Microphone permission denied.", "माइक्रोफ़ोन अनुमति आवश्यक है।")
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .navigationBarsPadding()
    ) {
        NexusModuleTopBar(
            title = bi(language, "English Learning AI", "इंग्लिश लर्निंग AI"),
            subtitle = bi(language, "Zero to Fluent • Hindi Explanations • Speaking", "शून्य से धाराप्रवाह • हिन्दी व्याख्या • उच्चारण"),
            language = language,
            onToggleLanguage = onToggleLanguage,
            onBack = onBack
        )

        TabRow(selectedTabIndex = selectedTab, containerColor = NexusDeepSpace, contentColor = NeonPurple) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text(bi(language, "Lessons", "पाठ")) })
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text(bi(language, "Vocab", "शब्दावली")) })
            Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text(bi(language, "Speaking", "बोलना सीखें")) })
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
                            painter = painterResource(id = R.drawable.img_english_banner_1797140263408),
                            contentDescription = "English Sikho AI Tutor",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(144.dp)
                                .clip(RoundedCornerShape(20.dp))
                        )
                    }
                    items(LESSONS) { lesson ->
                        GlassCard(modifier = Modifier.fillMaxWidth(), accentColor = NeonPurple) {
                            Text(lesson.level, style = MaterialTheme.typography.labelSmall, color = NeonCyan)
                            Text(
                                text = "${lesson.titleEn} • ${lesson.titleHi}",
                                style = MaterialTheme.typography.titleMedium,
                                color = NexusTextPrimary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(lesson.explanationHi, style = MaterialTheme.typography.bodySmall, color = NexusTextSecondary)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Pattern: ${lesson.ruleFormula}",
                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFamily),
                                color = NeonAmber
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(lesson.sampleEnglish, style = MaterialTheme.typography.bodyMedium, color = NeonEmerald, fontWeight = FontWeight.SemiBold)
                            Text(lesson.sampleHindi, style = MaterialTheme.typography.bodySmall, color = NexusTextSecondary)
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = { voiceEngine.speak(lesson.sampleEnglish, AppLanguage.EN, rate = 1.0f) }) {
                                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Listen Normal", tint = NeonCyan, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(bi(language, "Listen", "सुनें"), color = NeonCyan)
                                }
                                OutlinedButton(onClick = { voiceEngine.speak(lesson.sampleEnglish, AppLanguage.EN, rate = 0.7f) }) {
                                    Text(bi(language, "Slow 0.7x", "धीमे सुनें"), color = NeonVioletGlow)
                                }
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
                    items(VOCABULARY) { v ->
                        GlassCard(modifier = Modifier.fillMaxWidth(), accentColor = NeonCyan) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(v.word, style = MaterialTheme.typography.titleLarge, color = NeonCyan)
                                    Text("${v.pronunciation}  •  ${v.hindiMeaning}", style = MaterialTheme.typography.titleSmall, color = NeonAmber)
                                }
                                IconButton(
                                    onClick = { voiceEngine.speak("${v.word}. ${v.example}", AppLanguage.EN, rate = 0.9f) },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Pronounce ${v.word}", tint = NeonEmerald)
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("\"${v.example}\"", style = MaterialTheme.typography.bodySmall, color = NexusTextSecondary)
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
                        GlassCard(modifier = Modifier.fillMaxWidth(), accentColor = NeonEmerald) {
                            Text(
                                text = bi(language, "Read Aloud Speaking Practice", "बोलकर उच्चारण अभ्यास"),
                                style = MaterialTheme.typography.labelLarge,
                                color = NeonEmerald
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "\"$targetDrill\"",
                                style = MaterialTheme.typography.titleLarge,
                                color = NexusTextPrimary
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = { voiceEngine.speak(targetDrill, AppLanguage.EN, rate = 0.85f) },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, tint = NeonCyan)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(bi(language, "Listen Model", "सुनें"), color = NeonCyan)
                                }
                                OutlinedButton(
                                    onClick = {
                                        drillIndex = (drillIndex + 1) % SPEAKING_DRILLS.size
                                        spokenText = ""
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(bi(language, "Next Sentence", "अगला वाक्य"), color = NeonVioletGlow)
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            NeonButton(
                                text = if (isListening) bi(language, "Listening... Speak Now", "सुन रहा हूँ... बोलें")
                                else bi(language, "Tap & Speak English", "बोलकर जाँचें"),
                                icon = Icons.Default.Mic,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("english_speak_button"),
                                onClick = {
                                    micNotice = null
                                    val ok = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.RECORD_AUDIO
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (ok) {
                                        isListening = true
                                        voiceEngine.startListening(
                                            language = AppLanguage.EN,
                                            onRmsChanged = {},
                                            onPartial = { spokenText = it },
                                            onFinal = { res ->
                                                isListening = false
                                                spokenText = res
                                                onCoachEnglish(res, targetDrill)
                                            },
                                            onError = { err ->
                                                isListening = false
                                                micNotice = err
                                            }
                                        )
                                    } else {
                                        micPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    }
                                }
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            OutlinedTextField(
                                value = spokenText,
                                onValueChange = { spokenText = it },
                                label = { Text(bi(language, "Or type your English sentence for feedback", "या अपना वाक्य लिखकर जाँचें")) },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(
                                onClick = { onCoachEnglish(spokenText, targetDrill) },
                                enabled = !isAiBusy && spokenText.isNotBlank(),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(bi(language, "Evaluate Grammar & Accuracy", "व्याकरण व शुद्धता जाँचें"))
                            }

                            if (micNotice != null) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(micNotice!!, style = MaterialTheme.typography.bodySmall, color = NeonAmber)
                            }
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
        }
    }
}
