package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.unit.dp
import com.example.data.ai.AiResponse
import com.example.data.local.AppLanguage
import com.example.data.local.QuizScoreEntity
import com.example.ui.components.*
import com.example.ui.localization.bi
import com.example.ui.theme.*

private data class StudyNote(
    val chapter: String,
    val summaryEn: String,
    val summaryHi: String,
    val keyFormulaOrRule: String,
    val vviQuestion: String
)

private data class MockMcq(
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

@Composable
fun EducationAiScreen(
    language: AppLanguage,
    quizScores: List<QuizScoreEntity>,
    aiOutput: AiResponse?,
    isAiBusy: Boolean,
    onToggleLanguage: () -> Unit,
    onBack: () -> Unit,
    onAskTutor: (String, String, String) -> Unit,
    onSaveQuizScore: (String, String, Int, Int) -> Unit
) {
    var boardClass by remember { mutableStateOf("Class 12") }
    var subject by remember { mutableStateOf("Physics") }
    var selectedTab by remember { mutableIntStateOf(0) }
    var tutorQuestion by remember { mutableStateOf("") }

    // Mock test state
    var currentQIndex by remember { mutableIntStateOf(0) }
    var selectedOpt by remember { mutableStateOf<Int?>(null) }
    var score by remember { mutableIntStateOf(0) }
    var quizFinished by remember { mutableStateOf(false) }

    val subjects = listOf("Physics", "Chemistry", "Mathematics", "Hindi", "English")
    val notes = remember(boardClass, subject) { getNotesFor(boardClass, subject) }
    val questions = remember(boardClass, subject) { getMockQuestionsFor(boardClass, subject) }

    LaunchedEffect(boardClass, subject) {
        currentQIndex = 0
        selectedOpt = null
        score = 0
        quizFinished = false
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .navigationBarsPadding()
    ) {
        NexusModuleTopBar(
            title = bi(language, "Education AI • BSEB", "एजुकेशन AI • बिहार बोर्ड"),
            subtitle = bi(language, "Class 10 & 12 Notes • Mock Tests • AI Tutor", "कक्षा 10 व 12 नोट्स • मॉक टेस्ट • AI ट्यूटर"),
            language = language,
            onToggleLanguage = onToggleLanguage,
            onBack = onBack
        )

        // Class + Subject Selectors
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("Class 10", "Class 12").forEach { cls ->
                FilterChip(
                    selected = boardClass == cls,
                    onClick = { boardClass = cls },
                    label = {
                        Text(
                            if (cls == "Class 10") bi(language, "Class 10 (Matric)", "कक्षा 10 (मैट्रिक)")
                            else bi(language, "Class 12 (Inter)", "कक्षा 12 (इंटर)")
                        )
                    },
                    modifier = Modifier.testTag("edu_class_${cls.replace(" ", "_")}")
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            subjects.forEach { subj ->
                FilterChip(
                    selected = subject == subj,
                    onClick = { subject = subj },
                    label = { Text(subj) }
                )
            }
        }

        TabRow(selectedTabIndex = selectedTab, containerColor = NexusDeepSpace, contentColor = NeonAmber) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text(bi(language, "Notes & VVI", "नोट्स व VVI")) })
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text(bi(language, "Mock Test", "मॉक टेस्ट")) })
            Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text(bi(language, "AI Tutor", "AI ट्यूटर")) })
        }

        when (selectedTab) {
            0 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(notes) { note ->
                        GlassCard(modifier = Modifier.fillMaxWidth(), accentColor = NeonAmber) {
                            Text(
                                text = "$boardClass • $subject — ${note.chapter}",
                                style = MaterialTheme.typography.titleMedium,
                                color = NeonAmber
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = bi(language, note.summaryEn, note.summaryHi),
                                style = MaterialTheme.typography.bodyMedium,
                                color = NexusTextPrimary
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = NexusObsidian,
                                border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.4f))
                            ) {
                                Text(
                                    text = "Key Formula / Rule: ${note.keyFormulaOrRule}",
                                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFamily),
                                    color = NeonCyan,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "VVI Board Q: ${note.vviQuestion}",
                                style = MaterialTheme.typography.bodySmall,
                                color = NeonEmerald,
                                fontWeight = FontWeight.SemiBold
                            )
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
                        if (quizFinished) {
                            GlassCard(modifier = Modifier.fillMaxWidth(), accentColor = NeonEmerald) {
                                Text(
                                    text = bi(language, "Mock Test Completed!", "मॉक टेस्ट पूर्ण!"),
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = NeonEmerald
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "$boardClass $subject Score: $score / ${questions.size}",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = NexusTextPrimary
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                NeonButton(
                                    text = bi(language, "Retake Test", "पुनः टेस्ट दें"),
                                    icon = Icons.Default.Replay,
                                    onClick = {
                                        currentQIndex = 0
                                        selectedOpt = null
                                        score = 0
                                        quizFinished = false
                                    }
                                )
                            }
                        } else {
                            val q = questions[currentQIndex]
                            GlassCard(modifier = Modifier.fillMaxWidth(), accentColor = NeonCyan) {
                                Text(
                                    text = "Question ${currentQIndex + 1} / ${questions.size}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = NeonAmber
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = q.question,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = NexusTextPrimary
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                q.options.forEachIndexed { idx, opt ->
                                    val isChosen = selectedOpt == idx
                                    val isCorrect = idx == q.correctIndex
                                    val borderCol = when {
                                        selectedOpt == null -> NexusGlassBorder
                                        isCorrect -> NeonEmerald
                                        isChosen -> NeonCrimson
                                        else -> NexusGlassBorder
                                    }
                                    Surface(
                                        onClick = {
                                            if (selectedOpt == null) {
                                                selectedOpt = idx
                                                if (idx == q.correctIndex) score++
                                            }
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (isChosen) borderCol.copy(alpha = 0.2f) else NexusGlassSurface,
                                        border = BorderStroke(1.dp, borderCol),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp)
                                            .testTag("edu_quiz_opt_$idx")
                                    ) {
                                        Text(
                                            text = "${('A' + idx)}. $opt",
                                            modifier = Modifier.padding(14.dp),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = NexusTextPrimary
                                        )
                                    }
                                }

                                if (selectedOpt != null) {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = q.explanation,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = NeonCyan
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    NeonButton(
                                        text = if (currentQIndex < questions.lastIndex) bi(language, "Next Question", "अगला प्रश्न")
                                        else bi(language, "Finish & Save Score", "समाप्त करें व स्कोर सहेजें"),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("edu_quiz_next_button"),
                                        onClick = {
                                            if (currentQIndex < questions.lastIndex) {
                                                currentQIndex++
                                                selectedOpt = null
                                            } else {
                                                quizFinished = true
                                                onSaveQuizScore(boardClass, subject, score, questions.size)
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }

                    if (quizScores.isNotEmpty()) {
                        item {
                            Text(
                                text = bi(language, "RECENT TEST SCORES", "हालिया टेस्ट स्कोर"),
                                style = MaterialTheme.typography.labelLarge,
                                color = NeonVioletGlow
                            )
                        }
                        items(quizScores.take(5), key = { it.id }) { s ->
                            GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("${s.boardClass} • ${s.subject}", color = NexusTextPrimary, style = MaterialTheme.typography.bodyMedium)
                                    Text("${s.score}/${s.total}", color = NeonEmerald, fontWeight = FontWeight.Bold)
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
                        AiFirebaseNoticeBanner(language = language)
                    }
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth(), accentColor = NeonPurple) {
                            Text(
                                text = bi(language, "Personal AI Tutor ($boardClass $subject)", "पर्सनल AI ट्यूटर ($boardClass $subject)"),
                                style = MaterialTheme.typography.titleMedium,
                                color = NeonCyan
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = tutorQuestion,
                                onValueChange = { tutorQuestion = it },
                                label = { Text(bi(language, "Ask any Bihar Board doubt...", "कोई भी बोर्ड प्रश्न पूछें...")) },
                                minLines = 3,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("edu_tutor_input")
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            NeonButton(
                                text = if (isAiBusy) bi(language, "Preparing Answer...", "उत्तर तैयार हो रहा है...")
                                else bi(language, "Ask AI Tutor", "AI ट्यूटर से पूछें"),
                                icon = Icons.Default.Psychology,
                                enabled = !isAiBusy && tutorQuestion.isNotBlank(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("edu_tutor_submit"),
                                onClick = { onAskTutor(boardClass, subject, tutorQuestion) }
                            )
                            if (aiOutput != null) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(aiOutput.text, style = MaterialTheme.typography.bodyMedium, color = NexusTextPrimary)
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun getNotesFor(boardClass: String, subject: String): List<StudyNote> = when (subject) {
    "Physics" -> listOf(
        StudyNote(
            chapter = if (boardClass == "Class 10") "Light — Reflection & Refraction" else "Electrostatics & Gauss's Law",
            summaryEn = if (boardClass == "Class 10") "Mirror formula connects object distance (u), image distance (v), and focal length (f). Always apply New Cartesian sign convention."
            else "Total electric flux through a closed surface equals 1/ε₀ times the net charge enclosed inside the Gaussian surface.",
            summaryHi = if (boardClass == "Class 10") "दर्पण सूत्र वस्तु दूरी (u), प्रतिबिंब दूरी (v) और फोकस दूरी (f) को जोड़ता है। चिह्न परिपाटी का ध्यान रखें।"
            else "किसी बंद पृष्ठ से गुजरने वाला कुल विद्युत फ्लक्स उसमें उपस्थित कुल आवेश का 1/ε₀ गुना होता है।",
            keyFormulaOrRule = if (boardClass == "Class 10") "1/f = 1/v + 1/u  |  m = -v/u" else "Φ = ∮ E·dA = q / ε₀",
            vviQuestion = if (boardClass == "Class 10") "Derive mirror formula for a concave mirror forming a real image (5 Marks)."
            else "State and prove Gauss's theorem and find E due to a uniformly charged spherical shell (5 Marks)."
        ),
        StudyNote(
            chapter = if (boardClass == "Class 10") "Electricity & Ohm's Law" else "Current Electricity & Kirchhoff's Laws",
            summaryEn = "Electric current is directly proportional to potential difference at constant temperature. Series adds resistance directly; parallel adds reciprocals.",
            summaryHi = "नियत ताप पर किसी चालक से प्रवाहित धारा विभवांतर के समानुपाती होती है (V = IR)।",
            keyFormulaOrRule = "V = I·R  |  P = V·I = I²R",
            vviQuestion = "State Ohm's law and explain equivalent resistance in series and parallel circuits."
        )
    )
    "Chemistry" -> listOf(
        StudyNote(
            chapter = if (boardClass == "Class 10") "Acids, Bases & Salts" else "Solutions & Raoult's Law",
            summaryEn = if (boardClass == "Class 10") "pH < 7 is acidic, pH = 7 is neutral, pH > 7 is basic. Baking soda is NaHCO₃ and Plaster of Paris is CaSO₄·½H₂O."
            else "Partial vapour pressure of each volatile component is directly proportional to its mole fraction in solution.",
            summaryHi = if (boardClass == "Class 10") "pH < 7 अम्लीय, pH = 7 उदासीन तथा pH > 7 क्षारीय होता है। बेकिंग सोडा NaHCO₃ है।"
            else "राउल्ट के नियम के अनुसार वाष्पशील अवयव का आंशिक वाष्प दाब उसके मोल अंश के समानुपाती होता है।",
            keyFormulaOrRule = if (boardClass == "Class 10") "pH = -log₁₀[H⁺]" else "pA = p°A · xA",
            vviQuestion = if (boardClass == "Class 10") "Write preparation and uses of Bleaching Powder and Plaster of Paris."
            else "Explain elevation in boiling point and derive molar mass relation."
        )
    )
    "Mathematics" -> listOf(
        StudyNote(
            chapter = if (boardClass == "Class 10") "Quadratic Equations & Trigonometry" else "Calculus — Differentiation & Integration",
            summaryEn = if (boardClass == "Class 10") "Discriminant D = b² - 4ac determines the nature of roots. sin²θ + cos²θ = 1 is the fundamental trigonometric identity."
            else "Integration is the inverse process of differentiation. Use substitution and integration by parts for board 5-mark problems.",
            summaryHi = if (boardClass == "Class 10") "विविक्तकर D = b² - 4ac मूलों की प्रकृति बताता है। sin²θ + cos²θ = 1 मुख्य सर्वसमिका है।"
            else "समाकलन अवकलन की व्युत्क्रम प्रक्रिया है। प्रतिस्थापन और खंडशः समाकलन बोर्ड परीक्षा के लिए अत्यंत महत्वपूर्ण हैं।",
            keyFormulaOrRule = if (boardClass == "Class 10") "x = (-b ± √(b² - 4ac)) / 2a" else "∫ xⁿ dx = xⁿ⁺¹/(n+1) + C",
            vviQuestion = if (boardClass == "Class 10") "Prove that (sinA + cosecA)² + (cosA + secA)² = 7 + tan²A + cot²A."
            else "Evaluate ∫₀^(π/2) [sin x / (sin x + cos x)] dx (5 Marks)."
        )
    )
    "Hindi" -> listOf(
        StudyNote(
            chapter = "गद्य एवं काव्य खंड — बिहार बोर्ड मुख्य बिंदु",
            summaryEn = "Learn author names, literary genres, Sandhi-Vichhed, Samas, and formal letter writing format for guaranteed board marks.",
            summaryHi = "लेखक परिचय, संधि-विच्छेद, समास, मुहावरे तथा आवेदन पत्र का सही प्रारूप याद रखने से बोर्ड में उच्च अंक निश्चित होते हैं।",
            keyFormulaOrRule = "समास के 6 भेद: अव्ययीभाव, तत्पुरुष, कर्मधारय, द्विगु, द्वंद्व, बहुव्रीहि",
            vviQuestion = "प्रधानाचार्य को छात्रवृत्ति हेतु एक औपचारिक आवेदन पत्र लिखें (5 अंक)।"
        )
    )
    else -> listOf(
        StudyNote(
            chapter = "Grammar, Comprehension & Essay Writing",
            summaryEn = "Master Active-Passive Voice, Direct-Indirect Narration, Tense transformation, and precise summary writing for Rainbow / Panorama textbooks.",
            summaryHi = "Active-Passive Voice, Narration, Tense रूपांतरण और Essay Writing का नियमित अभ्यास करें।",
            keyFormulaOrRule = "Passive: Object + be (tense) + V3 + by + Subject",
            vviQuestion = "Write an essay in 150-200 words on 'Digital India & Rural Education'."
        )
    )
}

private fun getMockQuestionsFor(boardClass: String, subject: String): List<MockMcq> = when (subject) {
    "Physics" -> listOf(
        MockMcq(
            question = "What is the SI unit of Electric Potential Difference?",
            options = listOf("Ampere", "Volt", "Ohm", "Watt"),
            correctIndex = 1,
            explanation = "Potential difference V = W/Q is measured in Joules/Coulomb, called Volt (V)."
        ),
        MockMcq(
            question = "Focal length of a plane mirror is:",
            options = listOf("Zero", "25 cm", "Infinity", "-10 cm"),
            correctIndex = 2,
            explanation = "A plane mirror has infinite radius of curvature, so focal length f = R/2 = ∞."
        ),
        MockMcq(
            question = "Which law relates induced EMF to rate of change of magnetic flux?",
            options = listOf("Ohm's Law", "Faraday's Law", "Coulomb's Law", "Boyle's Law"),
            correctIndex = 1,
            explanation = "Faraday's law states ε = -dΦB/dt."
        )
    )
    "Chemistry" -> listOf(
        MockMcq(
            question = "What is the pH of pure neutral water at 25°C?",
            options = listOf("5", "7", "9", "14"),
            correctIndex = 1,
            explanation = "Pure water has equal [H⁺] and [OH⁻] concentration of 10⁻⁷ M, giving pH = 7."
        ),
        MockMcq(
            question = "Chemical formula of Baking Soda is:",
            options = listOf("Na₂CO₃", "NaHCO₃", "CaCO₃", "NaOH"),
            correctIndex = 1,
            explanation = "Sodium hydrogen carbonate (NaHCO₃) is baking soda."
        )
    )
    "Mathematics" -> listOf(
        MockMcq(
            question = "The value of sin²30° + cos²30° is:",
            options = listOf("0", "1/2", "1", "2"),
            correctIndex = 2,
            explanation = "By trigonometric identity, sin²θ + cos²θ = 1 for every angle θ."
        ),
        MockMcq(
            question = "Derivative of sin(x) with respect to x is:",
            options = listOf("-cos(x)", "cos(x)", "tan(x)", "-sin(x)"),
            correctIndex = 1,
            explanation = "d/dx (sin x) = cos x."
        )
    )
    else -> listOf(
        MockMcq(
            question = if (subject == "Hindi") "'यथाशक्ति' में कौन-सा समास है?" else "Choose the correct passive voice: 'She writes a letter.'",
            options = if (subject == "Hindi") listOf("द्वंद्व", "अव्ययीभाव", "द्विगु", "तत्पुरुष")
            else listOf("A letter was written by her.", "A letter is written by her.", "A letter is writing by her.", "A letter has written by her."),
            correctIndex = 1,
            explanation = if (subject == "Hindi") "'यथा' अव्यय पद होने के कारण यह अव्ययीभाव समास है।"
            else "Simple present tense passive uses 'is/am/are + V3': A letter is written by her."
        ),
        MockMcq(
            question = if (subject == "Hindi") "'विद्यालय' का सही संधि-विच्छेद है:" else "Antonym of 'Ancient' is:",
            options = if (subject == "Hindi") listOf("विद्या + आलय", "विद्य + आलय", "विद्या + लय", "विद् + आलय")
            else listOf("Old", "Modern", "Historic", "Classic"),
            correctIndex = if (subject == "Hindi") 0 else 1,
            explanation = if (subject == "Hindi") "आ + आ = आ (दीर्घ स्वर संधि): विद्या + आलय।"
            else "Modern is the direct opposite of Ancient."
        )
    )
}
