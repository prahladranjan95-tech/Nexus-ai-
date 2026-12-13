package com.example.data.ai

import com.example.data.local.AppLanguage
import kotlinx.coroutines.delay

/**
 * Placeholder implementation active while Firebase AI Logic is not enabled.
 * All responses are clearly labeled as sample previews and include an in-app notice.
 * Once Firebase is enabled, swap this binding for a Firebase.ai-backed AiRepository.
 */
class PlaceholderAiRepository : AiRepository {

    private fun noticeFor(language: AppLanguage): String = if (language == AppLanguage.HI) {
        "AI प्रीव्यू मोड — लाइव Gemini उत्तरों के लिए Firebase AI Logic सक्रिय करें।"
    } else {
        "AI Preview Mode — Enable Firebase to connect live Gemini AI responses."
    }

    override suspend fun chat(
        prompt: String,
        recentHistory: List<Pair<String, String>>,
        memories: List<String>,
        language: AppLanguage
    ): AiResponse {
        delay(450)
        val memoryHint = if (memories.isNotEmpty()) {
            if (language == AppLanguage.HI) "\n• सक्रिय मेमोरी संदर्भ: ${memories.take(2).joinToString("; ")}"
            else "\n• Active memory context: ${memories.take(2).joinToString("; ")}"
        } else ""

        val reply = if (language == AppLanguage.HI) {
            "[सैंपल AI उत्तर]\nआपका संदेश मिला: \"$prompt\"$memoryHint\n\nमैं आपके कार्य को व्यवस्थित करने, अनुवाद करने, कोड लिखने या बिहार बोर्ड व किसान सहायता के लिए तैयार हूँ। लाइव स्मार्ट उत्तर के लिए Firebase AI Logic जोड़ें।"
        } else {
            "[Sample AI Response]\nReceived: \"$prompt\"$memoryHint\n\nI can help organize your workflow, translate Hindi/English, review code, or assist with Bihar Board studies and Kisan planning. Enable Firebase AI Logic to switch from preview replies to live Gemini intelligence."
        }
        return AiResponse(text = reply, isPlaceholder = true, notice = noticeFor(language))
    }

    override suspend fun translate(text: String, targetLanguage: AppLanguage): AiResponse {
        delay(350)
        val trimmed = text.trim()
        val quickDict = mapOf(
            "hello" to "नमस्ते",
            "how are you" to "आप कैसे हैं?",
            "thank you" to "धन्यवाद",
            "good morning" to "सुप्रभात",
            "नमस्ते" to "Hello",
            "धन्यवाद" to "Thank you",
            "आप कैसे हैं" to "How are you?"
        )
        val matched = quickDict[trimmed.lowercase().removeSuffix("?").removeSuffix("!")]
        val body = if (targetLanguage == AppLanguage.HI) {
            if (matched != null) "[सैंपल अनुवाद — हिन्दी]\n$matched"
            else "[सैंपल अनुवाद — हिन्दी]\nस्रोत पाठ: \"$trimmed\"\n(पूर्ण संदर्भ-आधारित लाइव अनुवाद के लिए Firebase AI Logic सक्षम करें।)"
        } else {
            if (matched != null) "[Sample Translation — English]\n$matched"
            else "[Sample Translation — English]\nSource text: \"$trimmed\"\n(Enable Firebase AI Logic for full neural Hindi-English translation.)"
        }
        return AiResponse(text = body, isPlaceholder = true, notice = noticeFor(targetLanguage))
    }

    override suspend fun analyzeImage(
        prompt: String,
        widthPx: Int,
        heightPx: Int,
        sizeKb: Long,
        language: AppLanguage
    ): AiResponse {
        delay(450)
        val aspect = if (heightPx > 0) String.format("%.2f", widthPx.toFloat() / heightPx) else "1.00"
        val reply = if (language == AppLanguage.HI) {
            "[सैंपल विज़न विश्लेषण]\n• इमेज रिज़ॉल्यूशन: ${widthPx}×${heightPx} px (अनुपात $aspect)\n• फ़ाइल आकार: ${sizeKb} KB\n• आपका प्रश्न: \"$prompt\"\n• सुझाव: यह इमेज साफ़ दिखाई दे रही है। लाइव ऑब्जेक्ट पहचान और OCR के लिए Firebase AI Logic सक्षम करें।"
        } else {
            "[Sample Vision Analysis]\n• Resolution: ${widthPx}×${heightPx} px (aspect ratio $aspect)\n• File size: ${sizeKb} KB\n• Prompt: \"$prompt\"\n• Note: Image metadata extracted on-device. Enable Firebase AI Logic for live multimodal Gemini Vision recognition."
        }
        return AiResponse(text = reply, isPlaceholder = true, notice = noticeFor(language))
    }

    override suspend fun analyzeDocument(
        fileName: String,
        excerpt: String,
        prompt: String,
        language: AppLanguage
    ): AiResponse {
        delay(450)
        val wordCount = excerpt.split(Regex("\\s+")).count { it.isNotBlank() }
        val lineCount = excerpt.lines().size
        val preview = excerpt.take(180).replace("\n", " ")
        val reply = if (language == AppLanguage.HI) {
            "[सैंपल दस्तावेज़ सारांश]\n• फ़ाइल: $fileName\n• शब्द संख्या: ~$wordCount शब्द ($lineCount पंक्तियाँ)\n• झलक: \"$preview...\"\n• प्रश्न: $prompt\nलाइव गहन दस्तावेज़ विश्लेषण के लिए Firebase AI Logic जोड़ें।"
        } else {
            "[Sample Document Summary]\n• File: $fileName\n• Stats: ~$wordCount words across $lineCount lines\n• Preview: \"$preview...\"\n• Prompt: $prompt\nEnable Firebase AI Logic for full Gemini document comprehension and Q&A."
        }
        return AiResponse(text = reply, isPlaceholder = true, notice = noticeFor(language))
    }

    override suspend fun assistCode(
        codeLanguage: String,
        code: String,
        task: String,
        appLanguage: AppLanguage
    ): AiResponse {
        delay(450)
        val lines = code.lines().size
        val hasSyntaxHint = when (codeLanguage) {
            "Python" -> if (!code.contains("def ") && !code.contains("print(")) "Tip: Add a `def main():` entry point and print statements for clarity." else "Structure looks modular ($lines lines)."
            "HTML" -> if (!code.contains("<html", ignoreCase = true)) "Tip: Wrap markup in <!DOCTYPE html><html>...</html> for full browser compatibility." else "Valid HTML container detected ($lines lines)."
            "JavaScript" -> if (code.contains("var ")) "Tip: Prefer `const` or `let` over `var` to prevent hoisting bugs." else "Modern ES syntax detected ($lines lines)."
            else -> "Analyzed $lines lines of $codeLanguage."
        }
        val reply = if (appLanguage == AppLanguage.HI) {
            "[सैंपल कोडिंग सहायक — $codeLanguage]\nकार्य: $task\n• स्थानीय जाँच: $hasSyntaxHint\n• सुझाव: कोड को छोटे फ़ंक्शन में बाँटें और try/catch का उपयोग करें।\nलाइव AI कोड जनरेशन और डीबगिंग के लिए Firebase AI Logic सक्षम करें।"
        } else {
            "[Sample Code Assistant — $codeLanguage]\nTask: $task\n• Static Check: $hasSyntaxHint\n• Recommendation: Validate edge inputs and isolate side effects into helper functions.\nEnable Firebase AI Logic for live Gemini code synthesis and line-by-line debugging."
        }
        return AiResponse(text = reply, isPlaceholder = true, notice = noticeFor(appLanguage))
    }

    override suspend fun tutorExplain(
        boardClass: String,
        subject: String,
        question: String,
        appLanguage: AppLanguage
    ): AiResponse {
        delay(450)
        val reply = if (appLanguage == AppLanguage.HI) {
            "[सैंपल बिहार बोर्ड ट्यूटर — $boardClass $subject]\nप्रश्न: \"$question\"\n\nपरीक्षा उत्तर रणनीति:\n1. पहले मुख्य परिभाषा और सूत्र (Formula) स्पष्ट लिखें।\n2. SI मात्रक और नामांकित चित्र (Diagram) ज़रूर बनाएँ।\n3. अंत में एक छोटा उदाहरण जोड़कर उत्तर पूरा करें।\nलाइव स्टेप-बाय-स्टेप ट्यूटर उत्तर के लिए Firebase AI Logic सक्रिय करें।"
        } else {
            "[Sample Bihar Board Tutor — $boardClass $subject]\nQuestion: \"$question\"\n\nBoard Exam Answer Strategy:\n1. Start with a crisp definition and governing formula.\n2. Mention SI units and include a clean labeled diagram.\n3. Conclude with a real-world example or solved numerical step.\nEnable Firebase AI Logic for live personalized Gemini tutoring."
        }
        return AiResponse(text = reply, isPlaceholder = true, notice = noticeFor(appLanguage))
    }

    override suspend fun adviseCrop(
        crop: String,
        query: String,
        appLanguage: AppLanguage
    ): AiResponse {
        delay(400)
        val reply = if (appLanguage == AppLanguage.HI) {
            "[सैंपल किसान सलाह — $crop]\nप्रश्न: \"$query\"\n• बुवाई से पहले मिट्टी परीक्षण और बीजोपचार (ट्राइकोडर्मा/कार्बेन्डाजिम) करें।\n• सिंचाई खेत की नमी देखकर सुबह या शाम के समय करें।\n• संतुलित NPK (यूरिया + DAP + पोटाश) का उपयोग नीचे दिए कैलकुलेटर से निकालें।"
        } else {
            "[Sample Kisan Advisory — $crop]\nQuery: \"$query\"\n• Perform soil moisture checks and seed treatment before sowing.\n• Irrigate during early morning or evening to minimize evaporation loss.\n• Use the built-in NPK fertilizer calculator for exact Urea, DAP, and MOP dosing."
        }
        return AiResponse(text = reply, isPlaceholder = true, notice = noticeFor(appLanguage))
    }

    override suspend fun checkFormGuidance(
        profileSummary: String,
        question: String,
        appLanguage: AppLanguage
    ): AiResponse {
        delay(400)
        val reply = if (appLanguage == AppLanguage.HI) {
            "[सैंपल फॉर्मसाथी मार्गदर्शन]\nप्रोफ़ाइल: $profileSummary\nप्रश्न: \"$question\"\n• आवश्यक दस्तावेज़ तैयार रखें: आधार, जाति/निवास/आय प्रमाण-पत्र, मैट्रिक/इंटर अंकपत्र, 20-50KB फोटो और 10-20KB हस्ताक्षर।\n• ऊपर दिए गए पात्रता परीक्षक और फोटो रीसाइज़र का उपयोग करके फॉर्म तुरंत तैयार करें।"
        } else {
            "[Sample FormSaathi Guidance]\nProfile: $profileSummary\nQuery: \"$question\"\n• Keep verified documents ready: Aadhaar, Category/Domicile/Income certificate, 10th/12th marksheets, resized passport photo (<=50KB), and signature (<=20KB).\n• Use the Eligibility Checker and Photo/Signature Resizer tools in this module."
        }
        return AiResponse(text = reply, isPlaceholder = true, notice = noticeFor(appLanguage))
    }

    override suspend fun coachEnglish(
        userText: String,
        targetSentence: String?,
        appLanguage: AppLanguage
    ): AiResponse {
        delay(380)
        val reply = if (targetSentence != null) {
            val targetWords = targetSentence.lowercase().replace(Regex("[^a-z0-9 ]"), "").split(" ").filter { it.isNotBlank() }
            val spokenWords = userText.lowercase().replace(Regex("[^a-z0-9 ]"), "").split(" ").filter { it.isNotBlank() }.toSet()
            val matched = targetWords.count { it in spokenWords }
            val pct = if (targetWords.isEmpty()) 0 else (matched * 100) / targetWords.size
            if (appLanguage == AppLanguage.HI) {
                "[सैंपल स्पीकिंग फीडबैक]\nलक्ष्य वाक्य: \"$targetSentence\"\nआपने बोला: \"$userText\"\n• शब्द मिलान स्कोर: $pct%\n• सुझाव: हर शब्द को धीरे और साफ़ स्वर में दोहराएँ। TTS बटन दबाकर सही उच्चारण सुनें।"
            } else {
                "[Sample Speaking Feedback]\nTarget: \"$targetSentence\"\nYou said: \"$userText\"\n• Word accuracy score: $pct%\n• Tip: Focus on clear syllable stress and tap Listen to compare pronunciation."
            }
        } else {
            if (appLanguage == AppLanguage.HI) {
                "[सैंपल इंग्लिश कोच]\nआपका वाक्य: \"$userText\"\n• संरचना टिप: Subject + Verb + Object क्रम का पालन करें और काल (Tense) के अनुसार सहायक क्रिया (is/am/are/was/have) चुनें।"
            } else {
                "[Sample English Coach]\nYour sentence: \"$userText\"\n• Grammar tip: Check subject-verb agreement and tense consistency (Subject + Auxiliary + Verb + Object)."
            }
        }
        return AiResponse(text = reply, isPlaceholder = true, notice = noticeFor(appLanguage))
    }

    override suspend fun generateCreativeBrief(
        assetType: String,
        prompt: String,
        style: String,
        aspectRatio: String,
        appLanguage: AppLanguage
    ): AiResponse {
        delay(450)
        val reply = if (appLanguage == AppLanguage.HI) {
            "[सैंपल क्रिएटर डिज़ाइन ब्लूप्रिंट]\n• प्रकार: $assetType ($aspectRatio)\n• शैली: $style\n• प्रॉम्प्ट: \"$prompt\"\n• रंग पैलेट: ऑब्सीडियन ब्लैक (#05070D), नियॉन सियान (#00E5FF), इलेक्ट्रिक पर्पल (#9D4EDD)\n• नोट: लाइव AI इमेज जनरेशन के लिए Firebase AI Logic जोड़ें। आप अभी नीचे पोस्टर/थंबनेल एक्सपोर्टर से असली PNG बना सकते हैं!"
        } else {
            "[Sample Creator Design Blueprint]\n• Asset: $assetType ($aspectRatio)\n• Style: $style\n• Prompt: \"$prompt\"\n• Palette: Obsidian Black (#05070D), Neon Cyan (#00E5FF), Electric Purple (#9D4EDD)\n• Note: Enable Firebase AI Logic for live Gemini image synthesis. You can render and export a high-res PNG studio graphic right now below!"
        }
        return AiResponse(text = reply, isPlaceholder = true, notice = noticeFor(appLanguage))
    }

    override suspend fun analyzeScreenContext(
        appName: String,
        appCategory: String,
        visibleTexts: List<String>,
        buttons: List<String>,
        screenFrameInfo: String,
        userQuestion: String,
        memories: List<String>,
        language: AppLanguage
    ): AiResponse {
        delay(350)
        val textPreview = visibleTexts.take(5).joinToString(" | ").ifBlank {
            if (language == AppLanguage.HI) "कोई संवेदनशील-रहित टेक्स्ट नहीं मिला" else "No non-sensitive screen text captured yet"
        }
        val buttonPreview = buttons.take(4).joinToString(", ").ifBlank { "None" }
        val memHint = if (memories.isNotEmpty()) "\n• Memory applied: ${memories.take(2).joinToString("; ")}" else ""
        val frameHint = if (screenFrameInfo.isNotBlank()) "\n• Screen Capture: $screenFrameInfo" else ""
        val reply = if (language == AppLanguage.HI) {
            "[सैंपल स्क्रीन विश्लेषण]\n• सक्रिय ऐप: ${appName.ifBlank { "Nexus AI" }} ($appCategory)$frameHint\n• दृश्य टेक्स्ट: $textPreview\n• बटन: $buttonPreview$memHint\n• आपका प्रश्न: \"$userQuestion\"\n• सहायता: गोपनीयता फ़िल्टर सक्रिय है (पासवर्ड/OTP/बैंकिंग ब्लॉक)। लाइव रियल-टाइम Gemini स्क्रीन व्याख्या के लिए Firebase AI Logic सक्रिय करें।"
        } else {
            "[Sample Live Screen Analysis]\n• Active App: ${appName.ifBlank { "Nexus AI" }} ($appCategory)$frameHint\n• Visible Text: $textPreview\n• Detected Actions: $buttonPreview$memHint\n• Question: \"$userQuestion\"\n• Guidance: Sensitive content redactor active (passwords, OTPs & banking blocked). Enable Firebase AI Logic for live multimodal Gemini screen explanations."
        }
        return AiResponse(text = reply, isPlaceholder = true, notice = noticeFor(language))
    }

    override suspend fun analyzeCameraFrame(
        prompt: String,
        widthPx: Int,
        heightPx: Int,
        avgLuminance: Int,
        focusMode: String,
        memories: List<String>,
        language: AppLanguage
    ): AiResponse {
        delay(350)
        val lighting = when {
            avgLuminance < 65 -> if (language == AppLanguage.HI) "कम रोशनी (Low Light)" else "Low light"
            avgLuminance > 185 -> if (language == AppLanguage.HI) "तेज़ रोशनी (Bright)" else "Bright lighting"
            else -> if (language == AppLanguage.HI) "संतुलित रोशनी (Balanced)" else "Balanced lighting"
        }
        val memHint = if (memories.isNotEmpty()) "\n• Context memory: ${memories.first()}" else ""
        val reply = if (language == AppLanguage.HI) {
            "[सैंपल कैमरा विज़न विश्लेषण — $focusMode]\n• लाइव फ़्रेम: ${widthPx}×${heightPx} px • रोशनी: $lighting (Luma $avgLuminance)$memHint\n• प्रश्न: \"$prompt\"\n• सुरक्षा: कोई वीडियो या फ़ोटो गुप्त रूप से अपलोड नहीं किया गया। लाइव ऑब्जेक्ट, दस्तावेज़ व परिवेश पहचान के लिए Firebase AI Logic जोड़ें।"
        } else {
            "[Sample Camera Vision Analysis — $focusMode]\n• Captured Frame: ${widthPx}×${heightPx} px • Lighting: $lighting (Luma $avgLuminance)$memHint\n• Question: \"$prompt\"\n• Safeguard: On-demand frame analyzed locally; nothing secretly recorded or uploaded. Enable Firebase AI Logic for live Gemini Vision object & document recognition."
        }
        return AiResponse(text = reply, isPlaceholder = true, notice = noticeFor(language))
    }
}
