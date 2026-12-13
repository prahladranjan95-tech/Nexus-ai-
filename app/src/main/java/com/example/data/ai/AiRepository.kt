package com.example.data.ai

import com.example.data.local.AppLanguage

data class AiResponse(
    val text: String,
    val isPlaceholder: Boolean = true,
    val notice: String
)

interface AiRepository {
    suspend fun chat(
        prompt: String,
        recentHistory: List<Pair<String, String>>,
        memories: List<String>,
        language: AppLanguage
    ): AiResponse

    suspend fun translate(
        text: String,
        targetLanguage: AppLanguage
    ): AiResponse

    suspend fun analyzeImage(
        prompt: String,
        widthPx: Int,
        heightPx: Int,
        sizeKb: Long,
        language: AppLanguage
    ): AiResponse

    suspend fun analyzeDocument(
        fileName: String,
        excerpt: String,
        prompt: String,
        language: AppLanguage
    ): AiResponse

    suspend fun assistCode(
        codeLanguage: String,
        code: String,
        task: String,
        appLanguage: AppLanguage
    ): AiResponse

    suspend fun tutorExplain(
        boardClass: String,
        subject: String,
        question: String,
        appLanguage: AppLanguage
    ): AiResponse

    suspend fun adviseCrop(
        crop: String,
        query: String,
        appLanguage: AppLanguage
    ): AiResponse

    suspend fun checkFormGuidance(
        profileSummary: String,
        question: String,
        appLanguage: AppLanguage
    ): AiResponse

    suspend fun coachEnglish(
        userText: String,
        targetSentence: String?,
        appLanguage: AppLanguage
    ): AiResponse

    suspend fun generateCreativeBrief(
        assetType: String,
        prompt: String,
        style: String,
        aspectRatio: String,
        appLanguage: AppLanguage
    ): AiResponse

    suspend fun analyzeScreenContext(
        appName: String,
        appCategory: String,
        visibleTexts: List<String>,
        buttons: List<String>,
        screenFrameInfo: String,
        userQuestion: String,
        memories: List<String>,
        language: AppLanguage
    ): AiResponse

    suspend fun analyzeCameraFrame(
        prompt: String,
        widthPx: Int,
        heightPx: Int,
        avgLuminance: Int,
        focusMode: String,
        memories: List<String>,
        language: AppLanguage
    ): AiResponse
}
