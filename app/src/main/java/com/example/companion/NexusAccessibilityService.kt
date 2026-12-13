package com.example.companion

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import com.example.security.SensitiveContentRedactor

/**
 * Opt-in Android Accessibility Service for Live Screen Understanding & Smart Context Awareness.
 * Safeguards:
 * 1. Remains completely dormant unless the user explicitly enables BOTH Android Accessibility
 *    Settings AND the in-app Accessibility Context toggle.
 * 2. Automatically blocks banking, UPI, password manager, and private messaging apps.
 * 3. Strictly skips password fields and redacts OTPs/PINs/cards before updating UI state.
 */
class NexusAccessibilityService : AccessibilityService() {

    override fun onServiceConnected() {
        super.onServiceConnected()
        CompanionStateRegistry.setAccessibilityConnected(true)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        val currentState = CompanionStateRegistry.state.value
        if (!currentState.accessibilityCaptureEnabled) {
            return
        }
        val pkg = event?.packageName?.toString().orEmpty()
        if (pkg.isBlank()) return

        val category = SensitiveContentRedactor.classifyAppActivity(pkg)
        if (SensitiveContentRedactor.isProtectedSensitiveApp(pkg)) {
            CompanionStateRegistry.updateAccessibilitySnapshot(
                packageName = pkg,
                appCategory = category,
                sensitiveBlocked = true,
                visibleTexts = emptyList(),
                buttons = emptyList(),
                redactedCount = 0
            )
            return
        }

        val root = rootInActiveWindow ?: return
        val texts = LinkedHashSet<String>()
        val buttons = LinkedHashSet<String>()
        var redactedTotal = 0

        fun walk(node: AccessibilityNodeInfo?, depth: Int) {
            if (node == null || depth > 12 || texts.size >= 28) return
            if (node.isPassword || SensitiveContentRedactor.isSensitiveViewId(node.viewIdResourceName)) {
                redactedTotal++
                return
            }

            val rawLabel = (node.text?.toString() ?: node.contentDescription?.toString()).orEmpty().trim()
            if (rawLabel.length in 2..140) {
                val res = SensitiveContentRedactor.redactSensitiveText(rawLabel)
                redactedTotal += res.redactedCount
                if (res.sanitizedText.isNotBlank() && res.sanitizedText != "[REDACTED_PRIVATE]") {
                    val className = node.className?.toString().orEmpty()
                    if (node.isClickable && (className.contains("Button") || res.sanitizedText.length <= 36)) {
                        if (buttons.size < 14) buttons.add(res.sanitizedText)
                    } else {
                        texts.add(res.sanitizedText)
                    }
                }
            }

            for (i in 0 until node.childCount) {
                val child = node.getChild(i)
                if (child != null) {
                    walk(child, depth + 1)
                }
            }
        }

        try {
            walk(root, 0)
            CompanionStateRegistry.updateAccessibilitySnapshot(
                packageName = pkg,
                appCategory = category,
                sensitiveBlocked = false,
                visibleTexts = texts.toList(),
                buttons = buttons.toList(),
                redactedCount = redactedTotal
            )
        } catch (_: Throwable) {
            // Gracefully ignore stale window hierarchy transitions
        }
    }

    override fun onInterrupt() {
        CompanionStateRegistry.setAccessibilityCaptureEnabled(false)
    }

    override fun onDestroy() {
        CompanionStateRegistry.setAccessibilityConnected(false)
        super.onDestroy()
    }
}
