package com.ajkeramolnama.app

import android.app.Application
import com.ajkeramolnama.app.data.remote.FirebaseService
import com.ajkeramolnama.app.data.repository.AmolRepository
import com.ajkeramolnama.app.util.AmolFirebaseMessagingService
import com.ajkeramolnama.app.util.AzanAlarmScheduler
import com.ajkeramolnama.app.util.AzanPlaybackService
import com.ajkeramolnama.app.util.LocationHelper
import com.ajkeramolnama.app.util.ReminderWorker

class AjkerAmolNamaApp : Application() {
    lateinit var repository: AmolRepository
        private set

    lateinit var locationHelper: LocationHelper
        private set

    override fun onCreate() {
        super.onCreate()
        FirebaseService.initialize(this)
        repository = AmolRepository(this)
        locationHelper = LocationHelper(this)
        ReminderWorker.ensureChannel(this)
        AzanPlaybackService.ensureChannel(this)
        AmolFirebaseMessagingService.ensureChannel(this)
        AzanAlarmScheduler.schedulePeriodicWatchdog(this)
    }
}
