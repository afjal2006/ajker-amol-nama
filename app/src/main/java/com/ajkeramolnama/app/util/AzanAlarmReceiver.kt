package com.ajkeramolnama.app.util

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.PowerManager
import androidx.core.content.ContextCompat
import com.ajkeramolnama.app.data.local.UserPreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class AzanAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
        val wakeLock = runCatching {
            pm?.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "AjkerAmolNama:AzanReceiverLock")?.apply {
                setReferenceCounted(false)
                acquire(20_000L)
            }
        }.getOrNull()

        val serviceIntent = Intent(context, AzanPlaybackService::class.java).apply {
            action = AzanPlaybackService.ACTION_START_AZAN
            putExtra(AzanPlaybackService.EXTRA_TITLE, intent.getStringExtra(AzanPlaybackService.EXTRA_TITLE))
            putExtra(AzanPlaybackService.EXTRA_MESSAGE, intent.getStringExtra(AzanPlaybackService.EXTRA_MESSAGE))
            putExtra(AzanPlaybackService.EXTRA_MODE, intent.getStringExtra(AzanPlaybackService.EXTRA_MODE))
            putExtra(AzanPlaybackService.EXTRA_SOUND, intent.getStringExtra(AzanPlaybackService.EXTRA_SOUND))
            putExtra(AzanPlaybackService.EXTRA_VIBRATE, intent.getBooleanExtra(AzanPlaybackService.EXTRA_VIBRATE, true))
            putExtra(AzanPlaybackService.EXTRA_SOUND_ENABLED, intent.getBooleanExtra(AzanPlaybackService.EXTRA_SOUND_ENABLED, true))
            putExtra(AzanPlaybackService.EXTRA_VOLUME_PCT, intent.getIntExtra(AzanPlaybackService.EXTRA_VOLUME_PCT, 100))
            putExtra(AzanPlaybackService.EXTRA_DURATION_SEC, intent.getIntExtra(AzanPlaybackService.EXTRA_DURATION_SEC, 60))
            putExtra(AzanPlaybackService.EXTRA_REPEAT, intent.getBooleanExtra(AzanPlaybackService.EXTRA_REPEAT, true))
            putExtra(AzanPlaybackService.EXTRA_SNOOZE_MIN, intent.getIntExtra(AzanPlaybackService.EXTRA_SNOOZE_MIN, 5))
            putExtra(AzanPlaybackService.EXTRA_NOTIF_ID, intent.getIntExtra(AzanPlaybackService.EXTRA_NOTIF_ID, 4901))
        }

        ContextCompat.startForegroundService(context, serviceIntent)

        // Reschedule next day's cycle in background
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val prefs = UserPreferences(context).prefsFlow.first()
                AzanAlarmScheduler.rescheduleAll(context, prefs, prefs.cachedPrayerTimes)
            } finally {
                runCatching {
                    if (wakeLock?.isHeld == true) wakeLock.release()
                }
                pendingResult.finish()
            }
        }
    }
}
