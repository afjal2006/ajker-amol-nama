package com.ajkeramolnama.app.util

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.audiofx.LoudnessEnhancer
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.PowerManager
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.app.NotificationCompat
import com.ajkeramolnama.app.MainActivity
import com.ajkeramolnama.app.R
import com.ajkeramolnama.app.data.model.AzanMode
import com.ajkeramolnama.app.data.model.AzanSoundOption
import com.ajkeramolnama.app.ui.AzanRingingActivity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File

data class AzanPlaybackLiveState(
    val isPlaying: Boolean = false,
    val title: String = "",
    val message: String = "",
    val mode: AzanMode = AzanMode.FULL_AZAN,
    val snoozeMinutes: Int = 5
)

object AzanPlaybackStateHolder {
    private val _state = MutableStateFlow(AzanPlaybackLiveState())
    val state: StateFlow<AzanPlaybackLiveState> = _state.asStateFlow()

    fun update(liveState: AzanPlaybackLiveState) {
        _state.value = liveState
    }

    fun clear() {
        _state.value = AzanPlaybackLiveState()
    }
}

class AzanPlaybackService : Service() {

    private var mediaPlayer: MediaPlayer? = null
    private var loudnessEnhancer: LoudnessEnhancer? = null
    private var wakeLock: PowerManager.WakeLock? = null
    private var audioFocusRequest: AudioFocusRequest? = null
    private var activeVibration = false
    private val mainHandler = Handler(Looper.getMainLooper())
    private var autoStopRunnable: Runnable? = null

    private var currentTitle: String = "নামাজের সময় হয়েছে"
    private var currentMessage: String = "আজকের আমল নামা"
    private var currentMode: AzanMode = AzanMode.FULL_AZAN
    private var currentSoundOption: AzanSoundOption = AzanSoundOption.MAKKAH_TONE
    private var currentVibrate: Boolean = true
    private var currentSoundEnabled: Boolean = true
    private var currentVolumePct: Int = 100
    private var currentDurationSec: Int = 60
    private var currentRepeat: Boolean = true
    private var currentSnoozeMin: Int = 5

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP_AZAN -> {
                stopPlayerAndSelf()
                return START_NOT_STICKY
            }
            ACTION_SNOOZE_AZAN -> {
                val title = intent.getStringExtra(EXTRA_TITLE) ?: currentTitle
                val message = intent.getStringExtra(EXTRA_MESSAGE) ?: currentMessage
                val mode = intent.getStringExtra(EXTRA_MODE)?.let {
                    runCatching { AzanMode.valueOf(it) }.getOrNull()
                } ?: currentMode
                val soundOption = intent.getStringExtra(EXTRA_SOUND)?.let {
                    runCatching { AzanSoundOption.valueOf(it) }.getOrNull()
                } ?: currentSoundOption
                val vibrate = intent.getBooleanExtra(EXTRA_VIBRATE, currentVibrate)
                val soundEnabled = intent.getBooleanExtra(EXTRA_SOUND_ENABLED, currentSoundEnabled)
                val volumePct = intent.getIntExtra(EXTRA_VOLUME_PCT, currentVolumePct)
                val durationSec = intent.getIntExtra(EXTRA_DURATION_SEC, currentDurationSec)
                val repeatEnabled = intent.getBooleanExtra(EXTRA_REPEAT, currentRepeat)
                val snoozeMin = intent.getIntExtra(EXTRA_SNOOZE_MIN, currentSnoozeMin).coerceIn(1, 30)

                AzanAlarmScheduler.scheduleSnoozeAlarm(
                    context = this,
                    title = title,
                    message = message,
                    mode = mode,
                    soundOption = soundOption,
                    vibrate = vibrate,
                    soundEnabled = soundEnabled,
                    volumePercent = volumePct,
                    durationSeconds = durationSec,
                    repeatEnabled = repeatEnabled,
                    snoozeMinutes = snoozeMin
                )
                stopPlayerAndSelf()
                return START_NOT_STICKY
            }
        }

        ensureChannel(this)
        acquireWakeLock()

        currentTitle = intent?.getStringExtra(EXTRA_TITLE) ?: "নামাজের সময় হয়েছে"
        currentMessage = intent?.getStringExtra(EXTRA_MESSAGE) ?: "আজকের আমল নামা"
        currentMode = intent?.getStringExtra(EXTRA_MODE)?.let {
            runCatching { AzanMode.valueOf(it) }.getOrNull()
        } ?: AzanMode.FULL_AZAN
        currentSoundOption = intent?.getStringExtra(EXTRA_SOUND)?.let {
            runCatching { AzanSoundOption.valueOf(it) }.getOrNull()
        } ?: AzanSoundOption.MAKKAH_TONE
        currentVibrate = intent?.getBooleanExtra(EXTRA_VIBRATE, true) ?: true
        currentSoundEnabled = intent?.getBooleanExtra(EXTRA_SOUND_ENABLED, true) ?: true
        currentVolumePct = (intent?.getIntExtra(EXTRA_VOLUME_PCT, 100) ?: 100).coerceIn(20, 100)
        currentDurationSec = (intent?.getIntExtra(EXTRA_DURATION_SEC, 60) ?: 60).coerceIn(10, 300)
        currentRepeat = intent?.getBooleanExtra(EXTRA_REPEAT, true) ?: true
        currentSnoozeMin = (intent?.getIntExtra(EXTRA_SNOOZE_MIN, 5) ?: 5).coerceIn(1, 30)
        val notifId = intent?.getIntExtra(EXTRA_NOTIF_ID, 4901) ?: 4901

        val isSilentMode = currentMode == AzanMode.SILENT || !currentSoundEnabled

        startForeground(notifId, buildNotification(!isSilentMode))

        AzanPlaybackStateHolder.update(
            AzanPlaybackLiveState(
                isPlaying = true,
                title = currentTitle,
                message = currentMessage,
                mode = currentMode,
                snoozeMinutes = currentSnoozeMin
            )
        )

        if (currentVibrate) {
            triggerRepeatingVibration()
        }

        if (isSilentMode) {
            scheduleAutoStop(8_000L)
            return START_NOT_STICKY
        }

        startAzanAudio()
        return START_NOT_STICKY
    }

    private fun startAzanAudio() {
        releaseMediaAndEffects()

        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ALARM)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .setFlags(AudioAttributes.FLAG_AUDIBILITY_ENFORCED)
            .build()

        requestAlarmAudioFocus(attrs)

        val downloadedFile = File(filesDir, "makkah_azan.mp3")
        val useDownloaded = currentMode == AzanMode.FULL_AZAN &&
            currentSoundOption == AzanSoundOption.DOWNLOADED_MAKKAH &&
            downloadedFile.exists() &&
            downloadedFile.length() > 4096

        val player = MediaPlayer()
        try {
            player.setAudioAttributes(attrs)
            if (useDownloaded) {
                player.setDataSource(this, Uri.fromFile(downloadedFile))
                player.prepare()
            } else {
                val resId = when {
                    currentMode == AzanMode.ALARM_TONE -> R.raw.azan_alarm_tone
                    currentMode == AzanMode.SHORT_NOTIFICATION -> R.raw.azan_short
                    currentSoundOption == AzanSoundOption.MADINAH_TONE -> R.raw.azan_short
                    else -> R.raw.azan_full
                }
                val afd = resources.openRawResourceFd(resId)
                player.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                afd.close()
                player.prepare()
            }

            // Apply ONLY app-level playback scaling (NEVER touch device system volume)
            val volFloat = (currentVolumePct / 100f).coerceIn(0.2f, 1.0f)
            player.setVolume(volFloat, volFloat)

            // Boost vocal presence clarity safely using Android LoudnessEnhancer
            runCatching {
                val enhancer = LoudnessEnhancer(player.audioSessionId)
                val targetGainMb = if (currentVolumePct >= 50) {
                    ((currentVolumePct - 50) * 17).coerceIn(0, 850)
                } else {
                    0
                }
                enhancer.setTargetGain(targetGainMb)
                enhancer.enabled = targetGainMb > 0
                loudnessEnhancer = enhancer
            }

            player.isLooping = currentRepeat
            player.setOnCompletionListener {
                if (!currentRepeat) {
                    stopPlayerAndSelf()
                }
            }
            player.setOnErrorListener { _, _, _ ->
                stopPlayerAndSelf()
                true
            }
            player.start()
            mediaPlayer = player

            scheduleAutoStop(currentDurationSec * 1000L)
        } catch (_: Exception) {
            player.release()
            stopPlayerAndSelf()
        }
    }

    private fun scheduleAutoStop(delayMs: Long) {
        autoStopRunnable?.let { mainHandler.removeCallbacks(it) }
        val r = Runnable { stopPlayerAndSelf() }
        autoStopRunnable = r
        mainHandler.postDelayed(r, delayMs)
    }

    private fun requestAlarmAudioFocus(attrs: AudioAttributes) {
        val am = getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val req = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
                    .setAudioAttributes(attrs)
                    .setWillPauseWhenDucked(false)
                    .build()
                audioFocusRequest = req
                am.requestAudioFocus(req)
            } else {
                @Suppress("DEPRECATION")
                am.requestAudioFocus(null, AudioManager.STREAM_ALARM, AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
            }
        }
    }

    private fun abandonAlarmAudioFocus() {
        val am = getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                audioFocusRequest?.let { am.abandonAudioFocusRequest(it) }
                audioFocusRequest = null
            } else {
                @Suppress("DEPRECATION")
                am.abandonAudioFocus(null)
            }
        }
    }

    private fun buildNotification(withSoundControls: Boolean): Notification {
        val openIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openPi = PendingIntent.getActivity(
            this,
            0,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val ringingIntent = Intent(this, AzanRingingActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_TITLE, currentTitle)
            putExtra(EXTRA_MESSAGE, currentMessage)
            putExtra(EXTRA_SNOOZE_MIN, currentSnoozeMin)
        }
        val ringingPi = PendingIntent.getActivity(
            this,
            10,
            ringingIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = Intent(this, AzanPlaybackService::class.java).apply {
            action = ACTION_STOP_AZAN
        }
        val stopPi = PendingIntent.getService(
            this,
            1,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val snoozeIntent = Intent(this, AzanPlaybackService::class.java).apply {
            action = ACTION_SNOOZE_AZAN
            putExtra(EXTRA_TITLE, currentTitle)
            putExtra(EXTRA_MESSAGE, currentMessage)
            putExtra(EXTRA_MODE, currentMode.name)
            putExtra(EXTRA_SOUND, currentSoundOption.name)
            putExtra(EXTRA_VIBRATE, currentVibrate)
            putExtra(EXTRA_SOUND_ENABLED, currentSoundEnabled)
            putExtra(EXTRA_VOLUME_PCT, currentVolumePct)
            putExtra(EXTRA_DURATION_SEC, currentDurationSec)
            putExtra(EXTRA_REPEAT, currentRepeat)
            putExtra(EXTRA_SNOOZE_MIN, currentSnoozeMin)
        }
        val snoozePi = PendingIntent.getService(
            this,
            2,
            snoozeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(currentTitle)
            .setContentText(currentMessage)
            .setStyle(NotificationCompat.BigTextStyle().bigText(currentMessage))
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setContentIntent(openPi)
            .setOngoing(true)
            .setAutoCancel(false)
            .addAction(0, "বন্ধ করুন (Stop)", stopPi)
            .addAction(0, "স্নুজ (+${currentSnoozeMin} মি.)", snoozePi)

        if (withSoundControls) {
            builder.setFullScreenIntent(ringingPi, true)
        }
        return builder.build()
    }

    private fun triggerRepeatingVibration() {
        try {
            val pattern = longArrayOf(0L, 650L, 450L)
            activeVibration = true
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = getSystemService(VibratorManager::class.java)
                vm?.defaultVibrator?.vibrate(VibrationEffect.createWaveform(pattern, 0))
            } else {
                @Suppress("DEPRECATION")
                val v = getSystemService(Vibrator::class.java)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    v?.vibrate(VibrationEffect.createWaveform(pattern, 0))
                } else {
                    @Suppress("DEPRECATION")
                    v?.vibrate(pattern, 0)
                }
            }
        } catch (_: Exception) {
        }
    }

    private fun cancelVibration() {
        if (!activeVibration) return
        activeVibration = false
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                getSystemService(VibratorManager::class.java)?.defaultVibrator?.cancel()
            } else {
                @Suppress("DEPRECATION")
                getSystemService(Vibrator::class.java)?.cancel()
            }
        } catch (_: Exception) {
        }
    }

    private fun acquireWakeLock() {
        runCatching {
            if (wakeLock?.isHeld == true) return
            val pm = getSystemService(Context.POWER_SERVICE) as? PowerManager ?: return
            wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "AjkerAmolNama:AzanPlaybackLock").apply {
                setReferenceCounted(false)
                acquire(6 * 60 * 1000L)
            }
        }
    }

    private fun releaseWakeLock() {
        runCatching {
            if (wakeLock?.isHeld == true) wakeLock?.release()
        }
        wakeLock = null
    }

    private fun releaseMediaAndEffects() {
        runCatching {
            loudnessEnhancer?.release()
        }
        loudnessEnhancer = null
        mediaPlayer?.let { mp ->
            runCatching {
                if (mp.isPlaying) mp.stop()
                mp.release()
            }
        }
        mediaPlayer = null
    }

    private fun stopPlayerAndSelf() {
        autoStopRunnable?.let { mainHandler.removeCallbacks(it) }
        autoStopRunnable = null
        releaseMediaAndEffects()
        cancelVibration()
        abandonAlarmAudioFocus()
        releaseWakeLock()
        AzanPlaybackStateHolder.clear()
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        autoStopRunnable?.let { mainHandler.removeCallbacks(it) }
        autoStopRunnable = null
        releaseMediaAndEffects()
        cancelVibration()
        abandonAlarmAudioFocus()
        releaseWakeLock()
        AzanPlaybackStateHolder.clear()
        super.onDestroy()
    }

    companion object {
        const val CHANNEL_ID = "azan_alarm_channel_v2"
        const val ACTION_START_AZAN = "com.ajkeramolnama.app.START_AZAN"
        const val ACTION_STOP_AZAN = "com.ajkeramolnama.app.STOP_AZAN"
        const val ACTION_SNOOZE_AZAN = "com.ajkeramolnama.app.SNOOZE_AZAN"
        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_MESSAGE = "extra_message"
        const val EXTRA_MODE = "extra_mode"
        const val EXTRA_SOUND = "extra_sound"
        const val EXTRA_VIBRATE = "extra_vibrate"
        const val EXTRA_SOUND_ENABLED = "extra_sound_enabled"
        const val EXTRA_VOLUME_PCT = "extra_volume_pct"
        const val EXTRA_DURATION_SEC = "extra_duration_sec"
        const val EXTRA_REPEAT = "extra_repeat"
        const val EXTRA_SNOOZE_MIN = "extra_snooze_min"
        const val EXTRA_NOTIF_ID = "extra_notif_id"

        fun ensureChannel(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "আজান ও নামাজের অ্যালার্ম (Alarm Stream)",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Dedicated prayer-time Azan alarm playback using Android ALARM stream"
                    setSound(null, null)
                    enableVibration(false)
                    setBypassDnd(true)
                    lockscreenVisibility = Notification.VISIBILITY_PUBLIC
                }
                nm.createNotificationChannel(channel)
            }
        }
    }
}
