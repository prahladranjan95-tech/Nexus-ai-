package com.example.companion

import android.content.Context
import android.content.Intent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class CompanionLiveState(
    val screenSharingActive: Boolean = false,
    val accessibilityServiceConnected: Boolean = false,
    val accessibilityCaptureEnabled: Boolean = false,
    val cameraVisionActive: Boolean = false,
    val voiceServiceActive: Boolean = false,
    val activePackageName: String = "",
    val activeAppCategory: String = "Idle",
    val sensitiveAppBlocked: Boolean = false,
    val detectedScreenTexts: List<String> = emptyList(),
    val detectedButtons: List<String> = emptyList(),
    val redactedItemsCount: Int = 0,
    val lastScreenFrameInfo: String = "",
    val lastScreenWidth: Int = 0,
    val lastScreenHeight: Int = 0,
    val lastVoiceTranscript: String = "",
    val lastVoiceStatus: String = "",
    val lastUpdatedMillis: Long = 0L
) {
    val activeSensorLabels: List<String>
        get() = buildList {
            if (screenSharingActive) add("Screen")
            if (accessibilityServiceConnected && accessibilityCaptureEnabled) add("Context")
            if (cameraVisionActive) add("Camera")
            if (voiceServiceActive) add("Mic")
        }

    val anyMonitoringActive: Boolean
        get() = activeSensorLabels.isNotEmpty()
}

/**
 * Single source of truth coordinating live Companion monitoring states across
 * Compose UI, ViewModel, AccessibilityService, CameraX, and ForegroundService.
 */
object CompanionStateRegistry {
    private val _state = MutableStateFlow(CompanionLiveState())
    val state: StateFlow<CompanionLiveState> = _state.asStateFlow()

    fun setScreenSharingActive(active: Boolean) {
        _state.update {
            if (active) it.copy(screenSharingActive = true, lastUpdatedMillis = System.currentTimeMillis())
            else it.copy(
                screenSharingActive = false,
                lastScreenFrameInfo = "",
                lastScreenWidth = 0,
                lastScreenHeight = 0,
                lastUpdatedMillis = System.currentTimeMillis()
            )
        }
    }

    fun setAccessibilityConnected(connected: Boolean) {
        _state.update {
            if (connected) it.copy(accessibilityServiceConnected = true)
            else it.copy(
                accessibilityServiceConnected = false,
                detectedScreenTexts = emptyList(),
                detectedButtons = emptyList(),
                sensitiveAppBlocked = false
            )
        }
    }

    fun setAccessibilityCaptureEnabled(enabled: Boolean) {
        _state.update {
            if (enabled) it.copy(accessibilityCaptureEnabled = true, lastUpdatedMillis = System.currentTimeMillis())
            else it.copy(
                accessibilityCaptureEnabled = false,
                detectedScreenTexts = emptyList(),
                detectedButtons = emptyList(),
                activePackageName = "",
                activeAppCategory = "Idle",
                sensitiveAppBlocked = false,
                lastUpdatedMillis = System.currentTimeMillis()
            )
        }
    }

    fun setCameraVisionActive(active: Boolean) {
        _state.update { it.copy(cameraVisionActive = active, lastUpdatedMillis = System.currentTimeMillis()) }
    }

    fun setVoiceServiceActive(active: Boolean, status: String = "") {
        _state.update {
            it.copy(
                voiceServiceActive = active,
                lastVoiceStatus = if (active) status else "",
                lastUpdatedMillis = System.currentTimeMillis()
            )
        }
    }

    fun updateVoiceTranscript(transcript: String, status: String = "") {
        _state.update {
            it.copy(
                lastVoiceTranscript = transcript,
                lastVoiceStatus = status.ifBlank { it.lastVoiceStatus },
                lastUpdatedMillis = System.currentTimeMillis()
            )
        }
    }

    fun updateScreenFrameSnapshot(width: Int, height: Int, summary: String) {
        _state.update {
            it.copy(
                lastScreenWidth = width,
                lastScreenHeight = height,
                lastScreenFrameInfo = summary,
                lastUpdatedMillis = System.currentTimeMillis()
            )
        }
    }

    fun updateAccessibilitySnapshot(
        packageName: String,
        appCategory: String,
        sensitiveBlocked: Boolean,
        visibleTexts: List<String>,
        buttons: List<String>,
        redactedCount: Int
    ) {
        _state.update {
            it.copy(
                activePackageName = packageName,
                activeAppCategory = appCategory,
                sensitiveAppBlocked = sensitiveBlocked,
                detectedScreenTexts = if (sensitiveBlocked) emptyList() else visibleTexts,
                detectedButtons = if (sensitiveBlocked) emptyList() else buttons,
                redactedItemsCount = it.redactedItemsCount + redactedCount,
                lastUpdatedMillis = System.currentTimeMillis()
            )
        }
    }

    fun stopAllMonitoring(context: Context) {
        _state.update {
            it.copy(
                screenSharingActive = false,
                accessibilityCaptureEnabled = false,
                cameraVisionActive = false,
                voiceServiceActive = false,
                activePackageName = "",
                activeAppCategory = "Idle",
                sensitiveAppBlocked = false,
                detectedScreenTexts = emptyList(),
                detectedButtons = emptyList(),
                lastScreenFrameInfo = "",
                lastScreenWidth = 0,
                lastScreenHeight = 0,
                lastVoiceStatus = "",
                lastUpdatedMillis = System.currentTimeMillis()
            )
        }
        try {
            val stopIntent = Intent(context, NexusCompanionForegroundService::class.java).apply {
                action = NexusCompanionForegroundService.ACTION_STOP_ALL
            }
            context.startService(stopIntent)
        } catch (_: Throwable) {
            // Safe no-op if service was not running
        }
    }
}
