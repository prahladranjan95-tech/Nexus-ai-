package com.example.companion

import android.app.Activity
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.PixelFormat
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.ImageReader
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import com.example.MainActivity
import com.example.R
import com.example.data.local.AppLanguage
import com.example.utils.VoiceEngine

/**
 * Visible Foreground Service powering opt-in:
 * 1. Hands-free background Voice Listening (Hindi & English SpeechRecognizer)
 * 2. User-consented Live Screen Understanding via MediaProjection (on-demand single-frame snapshots)
 *
 * Always displays a persistent notification with active sensor status and an immediate "Stop All" action.
 * Never secretly records or uploads screen video or microphone audio.
 */
class NexusCompanionForegroundService : Service() {

    private var voiceEngine: VoiceEngine? = null
    private var voiceActive: Boolean = false
    private var voiceLanguage: AppLanguage = AppLanguage.EN

    private var mediaProjection: MediaProjection? = null
    private var screenShareActive: Boolean = false
    private val mainHandler = Handler(Looper.getMainLooper())

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START_VOICE -> {
                val langCode = intent.getStringExtra(EXTRA_LANGUAGE) ?: "en"
                voiceLanguage = AppLanguage.fromCode(langCode)
                voiceActive = true
                promoteForeground()
                CompanionStateRegistry.setVoiceServiceActive(
                    active = true,
                    status = if (voiceLanguage == AppLanguage.HI) "बैकग्राउंड वॉइस सक्रिय..." else "Background Voice Listening..."
                )
                startVoiceLoop()
            }

            ACTION_STOP_VOICE -> {
                stopVoiceInternal()
                reconcileForegroundOrStop()
            }

            ACTION_START_SCREEN_SHARE -> {
                val resultCode = intent.getIntExtra(EXTRA_RESULT_CODE, Activity.RESULT_CANCELED)
                val resultData: Intent? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    intent.getParcelableExtra(EXTRA_RESULT_DATA, Intent::class.java)
                } else {
                    @Suppress("DEPRECATION")
                    intent.getParcelableExtra(EXTRA_RESULT_DATA)
                }
                if (resultCode == Activity.RESULT_OK && resultData != null) {
                    screenShareActive = true
                    promoteForeground()
                    initMediaProjection(resultCode, resultData)
                } else {
                    reconcileForegroundOrStop()
                }
            }

            ACTION_CAPTURE_SCREEN_SNAPSHOT -> {
                if (screenShareActive && mediaProjection != null) {
                    captureSingleScreenSnapshot()
                }
            }

            ACTION_STOP_SCREEN_SHARE -> {
                stopScreenShareInternal()
                reconcileForegroundOrStop()
            }

            ACTION_STOP_ALL -> {
                stopVoiceInternal()
                stopScreenShareInternal()
                CompanionStateRegistry.setAccessibilityCaptureEnabled(false)
                CompanionStateRegistry.setCameraVisionActive(false)
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
            }
        }
        return START_NOT_STICKY
    }

    private fun initMediaProjection(resultCode: Int, data: Intent) {
        try {
            val mgr = getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
            mediaProjection?.stop()
            val projection = mgr.getMediaProjection(resultCode, data)
            projection?.registerCallback(object : MediaProjection.Callback() {
                override fun onStop() {
                    mainHandler.post {
                        stopScreenShareInternal()
                        reconcileForegroundOrStop()
                    }
                }
            }, mainHandler)
            mediaProjection = projection
            CompanionStateRegistry.setScreenSharingActive(projection != null)
            if (projection != null) {
                captureSingleScreenSnapshot()
            }
        } catch (_: Throwable) {
            stopScreenShareInternal()
            reconcileForegroundOrStop()
        }
    }

    private fun captureSingleScreenSnapshot() {
        val projection = mediaProjection ?: return
        try {
            val metrics = resources.displayMetrics
            val width = (metrics.widthPixels / 2).coerceIn(360, 720)
            val height = (metrics.heightPixels / 2).coerceIn(640, 1280)
            val density = metrics.densityDpi

            val reader = ImageReader.newInstance(width, height, PixelFormat.RGBA_8888, 2)
            var virtualDisplay: VirtualDisplay? = null

            reader.setOnImageAvailableListener({ imgReader ->
                val image = imgReader.acquireLatestImage()
                if (image != null) {
                    try {
                        val plane = image.planes.firstOrNull()
                        val buffer = plane?.buffer
                        var sampledBrightness = 0L
                        var samples = 0
                        if (buffer != null) {
                            val step = (buffer.remaining() / 200).coerceAtLeast(4)
                            var idx = 0
                            while (idx + 2 < buffer.limit()) {
                                val r = buffer.get(idx).toInt() and 0xFF
                                val g = buffer.get(idx + 1).toInt() and 0xFF
                                val b = buffer.get(idx + 2).toInt() and 0xFF
                                sampledBrightness += (r + g + b) / 3
                                samples++
                                idx += step
                            }
                        }
                        val avgLuma = if (samples > 0) (sampledBrightness / samples).toInt() else 0
                        val themeHint = if (avgLuma < 90) "Dark UI" else "Light UI"
                        CompanionStateRegistry.updateScreenFrameSnapshot(
                            width = width,
                            height = height,
                            summary = "Live Screen Snapshot (${width}×${height}, $themeHint, on-device preview)"
                        )
                    } finally {
                        image.close()
                        virtualDisplay?.release()
                        reader.close()
                    }
                }
            }, mainHandler)

            virtualDisplay = projection.createVirtualDisplay(
                "NexusScreenSnapshot",
                width,
                height,
                density,
                DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
                reader.surface,
                null,
                mainHandler
            )
        } catch (_: Throwable) {
            CompanionStateRegistry.updateScreenFrameSnapshot(
                width = 0,
                height = 0,
                summary = "Screen sharing active (awaiting visible frame)"
            )
        }
    }

    private fun startVoiceLoop() {
        mainHandler.post {
            if (!voiceActive) return@post
            if (voiceEngine == null) {
                voiceEngine = VoiceEngine(applicationContext)
            }
            voiceEngine?.startListening(
                language = voiceLanguage,
                onRmsChanged = {},
                onPartial = { partial ->
                    CompanionStateRegistry.updateVoiceTranscript(partial, "Hearing: $partial")
                },
                onFinal = { finalText ->
                    CompanionStateRegistry.updateVoiceTranscript(finalText, "Captured command")
                    if (voiceActive) {
                        mainHandler.postDelayed({ startVoiceLoop() }, 1200L)
                    }
                },
                onError = { err ->
                    CompanionStateRegistry.updateVoiceTranscript(
                        CompanionStateRegistry.state.value.lastVoiceTranscript,
                        err
                    )
                    if (voiceActive) {
                        mainHandler.postDelayed({ startVoiceLoop() }, 2200L)
                    }
                }
            )
        }
    }

    private fun stopVoiceInternal() {
        voiceActive = false
        mainHandler.removeCallbacksAndMessages(null)
        voiceEngine?.release()
        voiceEngine = null
        CompanionStateRegistry.setVoiceServiceActive(false)
    }

    private fun stopScreenShareInternal() {
        screenShareActive = false
        try {
            mediaProjection?.stop()
        } catch (_: Throwable) {
        }
        mediaProjection = null
        CompanionStateRegistry.setScreenSharingActive(false)
    }

    private fun reconcileForegroundOrStop() {
        if (!voiceActive && !screenShareActive) {
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
        } else {
            promoteForeground()
        }
    }

    private fun promoteForeground() {
        val notification = buildNotification()
        var serviceType = 0
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            if (voiceActive) {
                serviceType = serviceType or ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE
            }
            if (screenShareActive) {
                serviceType = serviceType or ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION
            }
        }
        try {
            ServiceCompat.startForeground(this, NOTIFICATION_ID, notification, serviceType)
        } catch (_: Throwable) {
            // Fallback in constrained test environments
        }
    }

    private fun buildNotification(): Notification {
        val openAppIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPending = PendingIntent.getActivity(
            this,
            101,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val stopIntent = Intent(this, NexusCompanionForegroundService::class.java).apply {
            action = ACTION_STOP_ALL
        }
        val stopPending = PendingIntent.getService(
            this,
            102,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val activeList = buildList {
            if (screenShareActive) add("Screen Sharing")
            if (voiceActive) add("Hands-Free Voice (${voiceLanguage.label})")
        }.joinToString(" • ").ifBlank { "Companion Active" }

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("NEXUS AI Companion Active")
            .setContentText("Monitoring: $activeList — Tap Stop All anytime")
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setContentIntent(contentPending)
            .addAction(0, "Stop All", stopPending)
            .build()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Nexus AI Companion Monitoring",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Visible indicator whenever Nexus AI Voice Listening or Screen Sharing is active."
            }
            val nm = getSystemService(NotificationManager::class.java)
            nm?.createNotificationChannel(channel)
        }
    }

    override fun onDestroy() {
        stopVoiceInternal()
        stopScreenShareInternal()
        super.onDestroy()
    }

    companion object {
        const val CHANNEL_ID = "nexus_companion_active"
        const val NOTIFICATION_ID = 4401
        const val ACTION_START_VOICE = "com.example.companion.START_VOICE"
        const val ACTION_STOP_VOICE = "com.example.companion.STOP_VOICE"
        const val ACTION_START_SCREEN_SHARE = "com.example.companion.START_SCREEN_SHARE"
        const val ACTION_CAPTURE_SCREEN_SNAPSHOT = "com.example.companion.CAPTURE_SCREEN_SNAPSHOT"
        const val ACTION_STOP_SCREEN_SHARE = "com.example.companion.STOP_SCREEN_SHARE"
        const val ACTION_STOP_ALL = "com.example.companion.STOP_ALL"
        const val EXTRA_LANGUAGE = "extra_language"
        const val EXTRA_RESULT_CODE = "extra_result_code"
        const val EXTRA_RESULT_DATA = "extra_result_data"
    }
}
