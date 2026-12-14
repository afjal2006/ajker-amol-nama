package com.ajkeramolnama.app.util

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.os.Build
import android.os.PowerManager
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.ajkeramolnama.app.MainActivity
import com.ajkeramolnama.app.data.local.AppUserPrefs
import com.ajkeramolnama.app.data.local.UserPreferences
import com.ajkeramolnama.app.data.model.AzanMode
import com.ajkeramolnama.app.data.model.AzanSoundOption
import com.ajkeramolnama.app.data.model.PrayerKey
import com.ajkeramolnama.app.data.model.PrayerTimesData
import kotlinx.coroutines.flow.first
import java.util.Calendar
import java.util.concurrent.TimeUnit

data class AlarmScheduleResult(
    val scheduledCount: Int,
    val exactAlarmPermitted: Boolean
)

class AzanRescheduleWorker(
    private val appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        return runCatching {
            val prefs = UserPreferences(appContext).prefsFlow.first()
            AzanAlarmScheduler.rescheduleAll(appContext, prefs, prefs.cachedPrayerTimes)
            Result.success()
        }.getOrElse {
            Result.retry()
        }
    }
}

object AzanAlarmScheduler {

    private const val BASE_PRAYER_REQUEST = 4100
    private const val SEHRI_REQUEST = 4201
    private const val IFTAR_REQUEST = 4202
    private const val SNOOZE_REQUEST = 4301
    private const val WATCHDOG_WORK_NAME = "azan_alarm_reschedule_watchdog"

    fun canScheduleExactAlarms(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            am.canScheduleExactAlarms()
        } else {
            true
        }
    }

    fun isIgnoringBatteryOptimizations(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
            pm?.isIgnoringBatteryOptimizations(context.packageName) ?: true
        } else {
            true
        }
    }

    /**
     * Reads current system STREAM_ALARM volume percentage without modifying it.
     * Returns Pair(isLowOrMuted, currentPercentage0To100).
     */
    fun getDeviceAlarmVolumeInfo(context: Context): Pair<Boolean, Int> {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return false to 100
        val current = am.getStreamVolume(AudioManager.STREAM_ALARM)
        val max = am.getStreamMaxVolume(AudioManager.STREAM_ALARM).coerceAtLeast(1)
        val pct = ((current * 100f) / max).toInt().coerceIn(0, 100)
        return (pct < 45) to pct
    }

    fun openSystemAlarmVolumeSlider(context: Context) {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
        runCatching {
            // Shows Android's native volume panel so the user adjusts system alarm volume voluntarily
            am.adjustStreamVolume(AudioManager.STREAM_ALARM, AudioManager.ADJUST_SAME, AudioManager.FLAG_SHOW_UI)
        }
    }

    fun schedulePeriodicWatchdog(context: Context) {
        val request = PeriodicWorkRequestBuilder<AzanRescheduleWorker>(6, TimeUnit.HOURS).build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            WATCHDOG_WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }

    fun rescheduleAll(
        context: Context,
        prefs: AppUserPrefs,
        prayerTimes: PrayerTimesData?
    ): AlarmScheduleResult {
        AzanPlaybackService.ensureChannel(context)
        val exactAllowed = canScheduleExactAlarms(context)
        val times = prayerTimes ?: prefs.cachedPrayerTimes
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        // Cancel existing prayer alarms first
        PrayerKey.entries.forEachIndexed { idx, _ ->
            cancelAlarm(context, am, BASE_PRAYER_REQUEST + idx)
        }
        cancelAlarm(context, am, SEHRI_REQUEST)
        cancelAlarm(context, am, IFTAR_REQUEST)

        if (times == null || !prefs.notificationsEnabled) {
            return AlarmScheduleResult(scheduledCount = 0, exactAlarmPermitted = exactAllowed)
        }

        var scheduled = 0
        val timeMap = mapOf(
            PrayerKey.FAJR to times.fajr,
            PrayerKey.DHUHR to times.dhuhr,
            PrayerKey.ASR to times.asr,
            PrayerKey.MAGHRIB to times.maghrib,
            PrayerKey.ISHA to times.isha
        )

        prefs.prayerAlarms.forEach { cfg ->
            val rawTime = timeMap[cfg.prayerKey] ?: return@forEach
            if (!cfg.enabled) return@forEach
            val triggerMillis = computeNextTriggerMillis(rawTime, cfg.minutesBefore) ?: return@forEach
            val reqCode = BASE_PRAYER_REQUEST + cfg.prayerKey.ordinal
            val label = if (cfg.minutesBefore > 0) {
                "${cfg.prayerKey.titleBn} (${cfg.minutesBefore} মিনিট আগে)"
            } else {
                "${cfg.prayerKey.titleBn} ওয়াক্ত হয়েছে"
            }
            scheduleSingleAlarm(
                context = context,
                alarmManager = am,
                requestCode = reqCode,
                triggerMillis = triggerMillis,
                title = "আজান ও নামাজের সময় • ${cfg.prayerKey.titleBn}",
                message = "$label — সময়: $rawTime",
                mode = cfg.mode,
                soundOption = prefs.azanSoundOption,
                vibrate = cfg.vibration && prefs.vibrationEnabled,
                soundEnabled = prefs.azanSoundEnabled,
                volumePercent = prefs.azanVolumePercent,
                durationSeconds = prefs.azanDurationSeconds,
                repeatEnabled = prefs.azanRepeatEnabled,
                snoozeMinutes = prefs.azanSnoozeMinutes,
                exactAllowed = exactAllowed
            )
            scheduled++
        }

        // Ramadan Sehri & Iftar reminders
        val sehriBase = times.imsak.ifBlank { times.fajr }
        if (prefs.sehriReminderEnabled) {
            computeNextTriggerMillis(sehriBase, prefs.ramadanMinutesBefore)?.let { trig ->
                scheduleSingleAlarm(
                    context = context,
                    alarmManager = am,
                    requestCode = SEHRI_REQUEST,
                    triggerMillis = trig,
                    title = "সেহরির রিমাইন্ডার",
                    message = "সেহরির শেষ সময়: $sehriBase (${prefs.ramadanMinutesBefore} মিনিট আগে সতর্কতা)",
                    mode = AzanMode.SHORT_NOTIFICATION,
                    soundOption = prefs.azanSoundOption,
                    vibrate = prefs.vibrationEnabled,
                    soundEnabled = prefs.azanSoundEnabled,
                    volumePercent = prefs.azanVolumePercent,
                    durationSeconds = prefs.azanDurationSeconds.coerceAtMost(30),
                    repeatEnabled = prefs.azanRepeatEnabled,
                    snoozeMinutes = prefs.azanSnoozeMinutes,
                    exactAllowed = exactAllowed
                )
                scheduled++
            }
        }
        if (prefs.iftarReminderEnabled) {
            computeNextTriggerMillis(times.maghrib, prefs.ramadanMinutesBefore)?.let { trig ->
                scheduleSingleAlarm(
                    context = context,
                    alarmManager = am,
                    requestCode = IFTAR_REQUEST,
                    triggerMillis = trig,
                    title = "ইফতারের রিমাইন্ডার",
                    message = "ইফতারের সময়: ${times.maghrib}",
                    mode = AzanMode.SHORT_NOTIFICATION,
                    soundOption = prefs.azanSoundOption,
                    vibrate = prefs.vibrationEnabled,
                    soundEnabled = prefs.azanSoundEnabled,
                    volumePercent = prefs.azanVolumePercent,
                    durationSeconds = prefs.azanDurationSeconds.coerceAtMost(30),
                    repeatEnabled = prefs.azanRepeatEnabled,
                    snoozeMinutes = prefs.azanSnoozeMinutes,
                    exactAllowed = exactAllowed
                )
                scheduled++
            }
        }

        return AlarmScheduleResult(scheduledCount = scheduled, exactAlarmPermitted = exactAllowed)
    }

    fun scheduleSnoozeAlarm(
        context: Context,
        title: String,
        message: String,
        mode: AzanMode,
        soundOption: AzanSoundOption,
        vibrate: Boolean,
        soundEnabled: Boolean,
        volumePercent: Int,
        durationSeconds: Int,
        repeatEnabled: Boolean,
        snoozeMinutes: Int
    ) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val triggerMillis = System.currentTimeMillis() + snoozeMinutes.coerceIn(1, 30) * 60_000L
        scheduleSingleAlarm(
            context = context,
            alarmManager = am,
            requestCode = SNOOZE_REQUEST,
            triggerMillis = triggerMillis,
            title = "$title (স্নুজ)",
            message = message,
            mode = mode,
            soundOption = soundOption,
            vibrate = vibrate,
            soundEnabled = soundEnabled,
            volumePercent = volumePercent,
            durationSeconds = durationSeconds,
            repeatEnabled = repeatEnabled,
            snoozeMinutes = snoozeMinutes,
            exactAllowed = canScheduleExactAlarms(context)
        )
    }

    fun triggerTestAlarm(
        context: Context,
        mode: AzanMode = AzanMode.FULL_AZAN,
        soundOption: AzanSoundOption = AzanSoundOption.MAKKAH_TONE,
        vibrate: Boolean = true,
        soundEnabled: Boolean = true,
        volumePercent: Int = 100,
        durationSeconds: Int = 60,
        repeatEnabled: Boolean = true,
        snoozeMinutes: Int = 5
    ) {
        val intent = Intent(context, AzanPlaybackService::class.java).apply {
            action = AzanPlaybackService.ACTION_START_AZAN
            putExtra(AzanPlaybackService.EXTRA_TITLE, "পরীক্ষামূলক আজান অ্যালার্ম (${mode.labelBn})")
            putExtra(AzanPlaybackService.EXTRA_MESSAGE, "আজকের আমল নামা • ALARM অডিও স্ট্রিমে ${volumePercent}% ভলিউমে চলছে।")
            putExtra(AzanPlaybackService.EXTRA_MODE, mode.name)
            putExtra(AzanPlaybackService.EXTRA_SOUND, soundOption.name)
            putExtra(AzanPlaybackService.EXTRA_VIBRATE, vibrate)
            putExtra(AzanPlaybackService.EXTRA_SOUND_ENABLED, soundEnabled)
            putExtra(AzanPlaybackService.EXTRA_VOLUME_PCT, volumePercent)
            putExtra(AzanPlaybackService.EXTRA_DURATION_SEC, durationSeconds)
            putExtra(AzanPlaybackService.EXTRA_REPEAT, repeatEnabled)
            putExtra(AzanPlaybackService.EXTRA_SNOOZE_MIN, snoozeMinutes)
        }
        ContextCompat.startForegroundService(context, intent)
    }

    fun stopActiveAzan(context: Context) {
        val intent = Intent(context, AzanPlaybackService::class.java).apply {
            action = AzanPlaybackService.ACTION_STOP_AZAN
        }
        runCatching { context.startService(intent) }
    }

    fun snoozeActiveAzan(context: Context, prefs: AppUserPrefs) {
        val intent = Intent(context, AzanPlaybackService::class.java).apply {
            action = AzanPlaybackService.ACTION_SNOOZE_AZAN
            putExtra(AzanPlaybackService.EXTRA_SNOOZE_MIN, prefs.azanSnoozeMinutes)
            putExtra(AzanPlaybackService.EXTRA_VOLUME_PCT, prefs.azanVolumePercent)
            putExtra(AzanPlaybackService.EXTRA_DURATION_SEC, prefs.azanDurationSeconds)
            putExtra(AzanPlaybackService.EXTRA_REPEAT, prefs.azanRepeatEnabled)
            putExtra(AzanPlaybackService.EXTRA_SOUND_ENABLED, prefs.azanSoundEnabled)
            putExtra(AzanPlaybackService.EXTRA_VIBRATE, prefs.vibrationEnabled)
        }
        runCatching { context.startService(intent) }
    }

    private fun scheduleSingleAlarm(
        context: Context,
        alarmManager: AlarmManager,
        requestCode: Int,
        triggerMillis: Long,
        title: String,
        message: String,
        mode: AzanMode,
        soundOption: AzanSoundOption,
        vibrate: Boolean,
        soundEnabled: Boolean,
        volumePercent: Int,
        durationSeconds: Int,
        repeatEnabled: Boolean,
        snoozeMinutes: Int,
        exactAllowed: Boolean
    ) {
        val intent = Intent(context, AzanAlarmReceiver::class.java).apply {
            putExtra(AzanPlaybackService.EXTRA_TITLE, title)
            putExtra(AzanPlaybackService.EXTRA_MESSAGE, message)
            putExtra(AzanPlaybackService.EXTRA_MODE, mode.name)
            putExtra(AzanPlaybackService.EXTRA_SOUND, soundOption.name)
            putExtra(AzanPlaybackService.EXTRA_VIBRATE, vibrate)
            putExtra(AzanPlaybackService.EXTRA_SOUND_ENABLED, soundEnabled)
            putExtra(AzanPlaybackService.EXTRA_VOLUME_PCT, volumePercent)
            putExtra(AzanPlaybackService.EXTRA_DURATION_SEC, durationSeconds)
            putExtra(AzanPlaybackService.EXTRA_REPEAT, repeatEnabled)
            putExtra(AzanPlaybackService.EXTRA_SNOOZE_MIN, snoozeMinutes)
            putExtra(AzanPlaybackService.EXTRA_NOTIF_ID, requestCode)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val showIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val showPi = PendingIntent.getActivity(
            context,
            requestCode + 500,
            showIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        try {
            if (exactAllowed) {
                // setAlarmClock bypasses Doze mode & OEM power limits reliably
                alarmManager.setAlarmClock(AlarmManager.AlarmClockInfo(triggerMillis, showPi), pi)
            } else {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMillis, pi)
            }
        } catch (_: SecurityException) {
            runCatching {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMillis, pi)
            }.onFailure {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMillis, pi)
            }
        }
    }

    private fun cancelAlarm(context: Context, am: AlarmManager, requestCode: Int) {
        val intent = Intent(context, AzanAlarmReceiver::class.java)
        val pi = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pi != null) {
            am.cancel(pi)
            pi.cancel()
        }
    }

    private fun computeNextTriggerMillis(hhmm: String, minutesBefore: Int): Long? {
        val parts = hhmm.substringBefore(" ").split(":").mapNotNull { it.toIntOrNull() }
        if (parts.size < 2) return null
        val now = Calendar.getInstance()
        val target = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, parts[0])
            set(Calendar.MINUTE, parts[1])
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            add(Calendar.MINUTE, -minutesBefore)
            if (timeInMillis <= now.timeInMillis + 5000L) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }
        return target.timeInMillis
    }
}
