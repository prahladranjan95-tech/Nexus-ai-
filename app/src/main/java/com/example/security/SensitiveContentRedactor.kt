package com.example.security

/**
 * Privacy & security safeguard filter for Smart Context Awareness and Live Screen Understanding.
 * Blocks sensitive financial, authentication, and private messaging apps and redacts
 * passwords, OTPs, PINs, card numbers, and tokens before any text enters app state or AI prompts.
 */
object SensitiveContentRedactor {

    data class RedactionResult(
        val sanitizedText: String,
        val redactedCount: Int
    )

    private val blockedPackageKeywords = listOf(
        "bank", "sbi", "hdfc", "icici", "axis", "kotak", "pnb", "canara",
        "paisa", "phonepe", "paytm", "bhim", "upi", "wallet", "cred", "razorpay",
        "paypal", "stripe", "gpay", "tez",
        "authenticator", "1password", "bitwarden", "keepass", "lastpass", "dashlane",
        "whatsapp", "telegram", "signal", "messaging", "mms", "sms", "messenger"
    )

    private val sensitiveNodeKeywords = listOf(
        "password", "passcode", "pin", "otp", "cvv", "cvc", "secret", "token", "mpin", "upi_pin"
    )

    private val otpRegex = Regex(
        pattern = "(?i)\\b(otp|one[ -]?time|verification|passcode|mpin|upi\\s*pin|pin)\\b[^0-9]{0,16}\\d{4,8}\\b"
    )
    private val cardOrAadhaarRegex = Regex(
        pattern = "\\b(?:\\d[ -]?){12,19}\\b"
    )
    private val secretAssignmentRegex = Regex(
        pattern = "(?i)\\b(password|passwd|pwd|cvv|cvc|secret|api[_-]?key|bearer)\\s*[:=]\\s*\\S+"
    )
    private val standaloneSixDigitOtpHintRegex = Regex(
        pattern = "(?i)(?:code|otp|pin|verify|verification).*?\\b\\d{4,8}\\b"
    )

    fun isProtectedSensitiveApp(packageName: String): Boolean {
        val lower = packageName.lowercase()
        if (lower.isBlank()) return false
        return blockedPackageKeywords.any { lower.contains(it) }
    }

    fun isSensitiveViewId(viewIdResourceName: String?): Boolean {
        if (viewIdResourceName.isNullOrBlank()) return false
        val lower = viewIdResourceName.lowercase()
        return sensitiveNodeKeywords.any { lower.contains(it) }
    }

    fun classifyAppActivity(packageName: String): String {
        val lower = packageName.lowercase()
        return when {
            lower.isBlank() -> "Idle"
            isProtectedSensitiveApp(lower) -> "Protected Sensitive App (Blocked)"
            lower.contains("nexus") || lower.contains("example") -> "Nexus AI Workspace"
            lower.contains("code") || lower.contains("termux") || lower.contains("github") || lower.contains("studio") -> "Coding & Terminal"
            lower.contains("chrome") || lower.contains("firefox") || lower.contains("browser") || lower.contains("edge") -> "Web Browsing"
            lower.contains("docs") || lower.contains("notes") || lower.contains("keep") || lower.contains("office") || lower.contains("word") -> "Typing & Documents"
            lower.contains("pdf") || lower.contains("kindle") || lower.contains("reader") || lower.contains("edu") || lower.contains("academy") -> "Reading & Studying"
            lower.contains("youtube") || lower.contains("video") || lower.contains("music") -> "Media & Learning"
            else -> "General Activity"
        }
    }

    fun redactSensitiveText(raw: String): RedactionResult {
        if (raw.isBlank()) return RedactionResult("", 0)
        var text = raw.trim()
        var count = 0

        listOf(secretAssignmentRegex, otpRegex, cardOrAadhaarRegex, standaloneSixDigitOtpHintRegex).forEach { regex ->
            val matches = regex.findAll(text).count()
            if (matches > 0) {
                count += matches
                text = regex.replace(text, "[REDACTED_PRIVATE]")
            }
        }
        return RedactionResult(text, count)
    }
}
