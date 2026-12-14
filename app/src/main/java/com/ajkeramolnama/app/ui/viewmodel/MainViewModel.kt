package com.ajkeramolnama.app.ui.viewmodel

import android.app.Activity
import android.app.Application
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ajkeramolnama.app.AjkerAmolNamaApp
import com.ajkeramolnama.app.data.local.AppUserPrefs
import com.ajkeramolnama.app.data.local.BookmarkEntity
import com.ajkeramolnama.app.data.local.DailyAmalEntity
import com.ajkeramolnama.app.data.local.RamadanFastEntity
import com.ajkeramolnama.app.data.local.ReminderEntity
import com.ajkeramolnama.app.data.local.TasbihHistoryEntity
import com.ajkeramolnama.app.data.local.VerifiedIslamicData
import com.ajkeramolnama.app.data.model.AppLanguage
import com.ajkeramolnama.app.data.model.AyahItem
import com.ajkeramolnama.app.data.model.AzanMode
import com.ajkeramolnama.app.data.model.AzanSoundOption
import com.ajkeramolnama.app.data.model.CityPreset
import com.ajkeramolnama.app.data.model.DuaCategory
import com.ajkeramolnama.app.data.model.DuaItem
import com.ajkeramolnama.app.data.model.HadithItem
import com.ajkeramolnama.app.data.model.IslamicArticle
import com.ajkeramolnama.app.data.model.PrayerAlarmConfig
import com.ajkeramolnama.app.data.model.PrayerKey
import com.ajkeramolnama.app.data.model.PrayerTimesData
import com.ajkeramolnama.app.data.model.QazaCounts
import com.ajkeramolnama.app.data.model.RamadanCalendarResult
import com.ajkeramolnama.app.data.model.RemoteAnnouncement
import com.ajkeramolnama.app.data.model.RemoteAppConfig
import com.ajkeramolnama.app.data.model.RemoteMahfil
import com.ajkeramolnama.app.data.model.RemoteUserProfile
import com.ajkeramolnama.app.data.model.SurahSummary
import com.ajkeramolnama.app.update.AppUpdateInfo
import com.ajkeramolnama.app.update.AppUpdateManager
import com.ajkeramolnama.app.update.InstalledAppVersion
import com.ajkeramolnama.app.update.ManifestFetchResult
import com.ajkeramolnama.app.update.UpdateConfig
import com.ajkeramolnama.app.update.UpdateUiState
import com.ajkeramolnama.app.util.AzanAlarmScheduler
import com.ajkeramolnama.app.util.AzanPlaybackLiveState
import com.ajkeramolnama.app.util.AzanPlaybackStateHolder
import com.ajkeramolnama.app.util.LocationResult
import com.ajkeramolnama.app.util.PdfReportExporter
import com.ajkeramolnama.app.util.QuranAudioPlayer
import com.ajkeramolnama.app.util.QuranAudioState
import com.ajkeramolnama.app.util.ReminderWorker
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

sealed class PrayerUiState {
    data object Idle : PrayerUiState()
    data object Loading : PrayerUiState()
    data class Ready(val data: PrayerTimesData) : PrayerUiState()
    data object PermissionDenied : PrayerUiState()
    data class Error(val message: String, val cached: PrayerTimesData? = null) : PrayerUiState()
}

sealed class RamadanUiState {
    data object Idle : RamadanUiState()
    data object Loading : RamadanUiState()
    data class Ready(val result: RamadanCalendarResult) : RamadanUiState()
    data class Error(val message: String) : RamadanUiState()
}

data class NextPrayerCountdown(
    val prayerKey: PrayerKey,
    val targetTime: String,
    val remainingText: String
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as AjkerAmolNamaApp
    private val repo = app.repository
    private val locationHelper = app.locationHelper
    private val quranAudioPlayer = QuranAudioPlayer()
    private val updateManager = AppUpdateManager(app)
    private var updateCheckJob: Job? = null
    private var updateDownloadJob: Job? = null

    val todayKey: String
        get() = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    val prefs: StateFlow<AppUserPrefs> = repo.userPrefsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppUserPrefs())

    val todayAmal: StateFlow<DailyAmalEntity> = repo.observeAmalDay(todayKey)
        .stateIn(
            viewModelScope,
            SharingStarted.Eagerly,
            DailyAmalEntity(dateKey = todayKey)
        ).let { flow ->
            val mapped = MutableStateFlow(DailyAmalEntity(dateKey = todayKey))
            viewModelScope.launch {
                flow.collect { entity ->
                    if (entity != null) mapped.value = entity
                }
            }
            mapped.asStateFlow()
        }

    val recentAmalDays: StateFlow<List<DailyAmalEntity>> = repo.recentAmalDaysFlow
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val bookmarks: StateFlow<List<BookmarkEntity>> = repo.bookmarksFlow
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val tasbihHistory: StateFlow<List<TasbihHistoryEntity>> = repo.tasbihHistoryFlow
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val tasbihDailyTotal: StateFlow<Int> = repo.observeTasbihDailyTotal(todayKey)
        .stateIn(viewModelScope, SharingStarted.Eagerly, 0)

    val reminders: StateFlow<List<ReminderEntity>> = repo.remindersFlow
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val cachedSurahNumbers: StateFlow<Set<Int>> = repo.cachedSurahNumbersFlow
        .stateIn(viewModelScope, SharingStarted.Lazily, emptySet())

    // Firebase Realtime Database live content + VerifiedIslamicData fallbacks
    val appConfig: StateFlow<RemoteAppConfig?> = repo.remoteAppConfigFlow
        .stateIn(viewModelScope, SharingStarted.Lazily, null)

    val announcements: StateFlow<List<RemoteAnnouncement>> = repo.announcementsFlow
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val duaCategories: StateFlow<List<DuaCategory>> = repo.publishedDuaCategoriesFlow
        .stateIn(viewModelScope, SharingStarted.Lazily, VerifiedIslamicData.DUA_CATEGORIES)

    val duas: StateFlow<List<DuaItem>> = repo.publishedDuasFlow
        .stateIn(viewModelScope, SharingStarted.Lazily, VerifiedIslamicData.DUAS)

    val hadiths: StateFlow<List<HadithItem>> = repo.publishedHadithsFlow
        .stateIn(viewModelScope, SharingStarted.Lazily, VerifiedIslamicData.HADITHS)

    val articles: StateFlow<List<IslamicArticle>> = repo.publishedArticlesFlow
        .stateIn(viewModelScope, SharingStarted.Lazily, VerifiedIslamicData.ARTICLES)

    val mahfils: StateFlow<List<RemoteMahfil>> = repo.publishedMahfilsFlow
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val currentUserEmail: StateFlow<String?> = repo.authUserFlow
        .map { it?.email }
        .stateIn(viewModelScope, SharingStarted.Eagerly, repo.currentUser()?.email)

    @OptIn(ExperimentalCoroutinesApi::class)
    val userProfile: StateFlow<RemoteUserProfile?> = repo.authUserFlow
        .flatMapLatest { user ->
            if (user == null) flowOf(null) else repo.observeOwnUserProfile(user.uid)
        }
        .stateIn(viewModelScope, SharingStarted.Lazily, null)

    private val _authBusy = MutableStateFlow(false)
    val authBusy: StateFlow<Boolean> = _authBusy.asStateFlow()

    private val _prayerState = MutableStateFlow<PrayerUiState>(PrayerUiState.Idle)
    val prayerState: StateFlow<PrayerUiState> = _prayerState.asStateFlow()

    private val _nextCountdown = MutableStateFlow<NextPrayerCountdown?>(null)
    val nextCountdown: StateFlow<NextPrayerCountdown?> = _nextCountdown.asStateFlow()

    // Ramadan state
    private val _ramadanYear = MutableStateFlow(1447)
    val ramadanYear: StateFlow<Int> = _ramadanYear.asStateFlow()

    private val _ramadanState = MutableStateFlow<RamadanUiState>(RamadanUiState.Idle)
    val ramadanState: StateFlow<RamadanUiState> = _ramadanState.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val ramadanFasts: StateFlow<List<RamadanFastEntity>> = _ramadanYear
        .flatMapLatest { year -> repo.observeRamadanFasts(year) }
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    // Quran state
    private val _surahs = MutableStateFlow<List<SurahSummary>>(emptyList())
    val surahs: StateFlow<List<SurahSummary>> = _surahs.asStateFlow()

    private val _surahListLoading = MutableStateFlow(false)
    val surahListLoading: StateFlow<Boolean> = _surahListLoading.asStateFlow()

    private val _surahListError = MutableStateFlow<String?>(null)
    val surahListError: StateFlow<String?> = _surahListError.asStateFlow()

    private val _readerAyahs = MutableStateFlow<List<AyahItem>>(emptyList())
    val readerAyahs: StateFlow<List<AyahItem>> = _readerAyahs.asStateFlow()

    private val _readerTitle = MutableStateFlow("")
    val readerTitle: StateFlow<String> = _readerTitle.asStateFlow()

    private val _readerSurahNumber = MutableStateFlow(0)
    val readerSurahNumber: StateFlow<Int> = _readerSurahNumber.asStateFlow()

    private val _readerLoading = MutableStateFlow(false)
    val readerLoading: StateFlow<Boolean> = _readerLoading.asStateFlow()

    private val _readerError = MutableStateFlow<String?>(null)
    val readerError: StateFlow<String?> = _readerError.asStateFlow()

    val quranAudioState: StateFlow<QuranAudioState> = quranAudioPlayer.state

    // Alarm & Azan state
    private val _exactAlarmGranted = MutableStateFlow(AzanAlarmScheduler.canScheduleExactAlarms(app))
    val exactAlarmGranted: StateFlow<Boolean> = _exactAlarmGranted.asStateFlow()

    private val _batteryOptimizationIgnored = MutableStateFlow(AzanAlarmScheduler.isIgnoringBatteryOptimizations(app))
    val batteryOptimizationIgnored: StateFlow<Boolean> = _batteryOptimizationIgnored.asStateFlow()

    private val _deviceAlarmVolumeInfo = MutableStateFlow(AzanAlarmScheduler.getDeviceAlarmVolumeInfo(app))
    val deviceAlarmVolumeInfo: StateFlow<Pair<Boolean, Int>> = _deviceAlarmVolumeInfo.asStateFlow()

    val azanLiveState: StateFlow<AzanPlaybackLiveState> = AzanPlaybackStateHolder.state

    private val _scheduledAlarmCount = MutableStateFlow(0)
    val scheduledAlarmCount: StateFlow<Int> = _scheduledAlarmCount.asStateFlow()

    private val _downloadedAzanAvailable = MutableStateFlow(repo.hasDownloadedAzanFile())
    val downloadedAzanAvailable: StateFlow<Boolean> = _downloadedAzanAvailable.asStateFlow()

    private val _downloadingAzan = MutableStateFlow(false)
    val downloadingAzan: StateFlow<Boolean> = _downloadingAzan.asStateFlow()

    // Tasbih live counter
    private val _tasbihCount = MutableStateFlow(0)
    val tasbihCount: StateFlow<Int> = _tasbihCount.asStateFlow()

    private val _tasbihTarget = MutableStateFlow(33)
    val tasbihTarget: StateFlow<Int> = _tasbihTarget.asStateFlow()

    private val _selectedDhikrIndex = MutableStateFlow(0)
    val selectedDhikrIndex: StateFlow<Int> = _selectedDhikrIndex.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    val installedAppVersion: InstalledAppVersion = updateManager.getInstalledVersion()

    private val _updateUiState = MutableStateFlow<UpdateUiState>(UpdateUiState.Idle)
    val updateUiState: StateFlow<UpdateUiState> = _updateUiState.asStateFlow()

    init {
        quranAudioPlayer.setOnAyahCompleted {
            val activeGlobal = quranAudioPlayer.state.value.activeGlobalNumber ?: return@setOnAyahCompleted
            val list = _readerAyahs.value
            val idx = list.indexOfFirst { it.globalNumber == activeGlobal }
            val next = if (idx >= 0) list.getOrNull(idx + 1) else null
            if (next != null) {
                quranAudioPlayer.playOrPauseAyah(next.globalNumber, next.surahNumber, next.numberInSurah)
            }
        }

        viewModelScope.launch {
            val initialPrefs = repo.userPrefsFlow.first()
            initialPrefs.cachedPrayerTimes?.let { cached ->
                _prayerState.value = PrayerUiState.Ready(cached)
                _ramadanYear.value = cached.hijriYear
            }
            if (initialPrefs.isManualLocation && initialPrefs.latitude != null && initialPrefs.longitude != null) {
                refreshPrayerTimesForCoordinates(
                    initialPrefs.latitude,
                    initialPrefs.longitude,
                    initialPrefs.locationName,
                    isManual = true
                )
            } else if (locationHelper.hasLocationPermission()) {
                refreshPrayerTimesWithGps()
            } else if (initialPrefs.latitude != null && initialPrefs.longitude != null) {
                refreshPrayerTimesForCoordinates(
                    initialPrefs.latitude,
                    initialPrefs.longitude,
                    initialPrefs.locationName,
                    isManual = initialPrefs.isManualLocation
                )
            } else {
                _prayerState.value = PrayerUiState.PermissionDenied
            }
        }

        viewModelScope.launch {
            val existing = repo.remindersFlow.first()
            repo.seedDefaultRemindersIfEmpty(existing)
        }

        viewModelScope.launch {
            val initialPrefs = repo.userPrefsFlow.first()
            if (repo.currentUser() != null) {
                repo.syncUserProfile(languageCode = initialPrefs.language.code)
            }
            val pendingVersion = initialPrefs.pendingUpdateVersionCode
            val installedNow = updateManager.getInstalledVersion()
            if (pendingVersion > 0L && installedNow.versionCode >= pendingVersion) {
                repo.setPendingUpdateVersionCode(0L)
                updateManager.clearCachedUpdates()
                _updateUiState.value = UpdateUiState.Completed(
                    installed = installedNow,
                    previousVersionCode = pendingVersion
                )
            } else {
                if (pendingVersion > 0L) {
                    repo.setPendingUpdateVersionCode(0L)
                }
                checkForUpdates(isManual = false)
            }
        }

        loadSurahs()
        startCountdownLoop()
    }

    fun clearStatusBanner() {
        _statusBanner.value = null
    }

    fun refreshExactAlarmPermissionState() {
        refreshDeviceAlarmAndBatteryState()
    }

    fun refreshDeviceAlarmAndBatteryState() {
        _exactAlarmGranted.value = AzanAlarmScheduler.canScheduleExactAlarms(app)
        _batteryOptimizationIgnored.value = AzanAlarmScheduler.isIgnoringBatteryOptimizations(app)
        _deviceAlarmVolumeInfo.value = AzanAlarmScheduler.getDeviceAlarmVolumeInfo(app)
    }

    fun openDeviceAlarmVolumeSlider() {
        AzanAlarmScheduler.openSystemAlarmVolumeSlider(app)
        _deviceAlarmVolumeInfo.value = AzanAlarmScheduler.getDeviceAlarmVolumeInfo(app)
    }

    private fun rescheduleAlarmsNow(latestPrefs: AppUserPrefs = prefs.value, data: PrayerTimesData? = null) {
        val currentData = data ?: when (val st = _prayerState.value) {
            is PrayerUiState.Ready -> st.data
            is PrayerUiState.Error -> st.cached
            else -> latestPrefs.cachedPrayerTimes
        }
        val res = AzanAlarmScheduler.rescheduleAll(app, latestPrefs, currentData)
        _exactAlarmGranted.value = res.exactAlarmPermitted
        _scheduledAlarmCount.value = res.scheduledCount
    }

    fun refreshPrayerTimesWithGps() {
        viewModelScope.launch {
            _prayerState.value = PrayerUiState.Loading
            when (val loc = locationHelper.fetchCurrentLocation()) {
                is LocationResult.PermissionDenied -> {
                    _prayerState.value = PrayerUiState.PermissionDenied
                }
                is LocationResult.Error -> {
                    _prayerState.value = PrayerUiState.Error(
                        message = loc.message,
                        cached = prefs.value.cachedPrayerTimes
                    )
                }
                is LocationResult.Success -> {
                    refreshPrayerTimesForCoordinates(loc.latitude, loc.longitude, loc.placeName, isManual = false)
                }
            }
        }
    }

    fun selectManualCity(city: CityPreset) {
        viewModelScope.launch {
            if (city.recommendedMethod != prefs.value.calculationMethod) {
                repo.setCalculationMethod(city.recommendedMethod)
            }
            refreshPrayerTimesForCoordinates(
                lat = city.latitude,
                lng = city.longitude,
                label = "${city.nameBn}, ${city.countryBn}",
                isManual = true
            )
            _statusBanner.value = "লোকেশন সেট করা হয়েছে: ${city.nameBn}"
        }
    }

    fun refreshPrayerTimesForCoordinates(
        lat: Double,
        lng: Double,
        label: String,
        isManual: Boolean = prefs.value.isManualLocation
    ) {
        viewModelScope.launch {
            _prayerState.value = PrayerUiState.Loading
            val p = repo.userPrefsFlow.first()
            val res = repo.fetchAndCachePrayerTimes(
                lat = lat,
                lng = lng,
                locationName = label,
                method = p.calculationMethod,
                school = p.asrSchool,
                offsetMinutes = p.prayerOffsetMinutes,
                isManual = isManual
            )
            res.onSuccess { data ->
                _prayerState.value = PrayerUiState.Ready(data)
                _ramadanYear.value = data.hijriYear
                val updatedPrefs = repo.userPrefsFlow.first()
                rescheduleAlarmsNow(updatedPrefs, data)
                loadRamadanCalendar(data.hijriYear)
            }.onFailure { err ->
                _prayerState.value = PrayerUiState.Error(
                    message = err.localizedMessage ?: "Network unavailable",
                    cached = prefs.value.cachedPrayerTimes
                )
            }
        }
    }

    // ---------- Ramadan Calendar ----------
    fun loadRamadanCalendar(hijriYear: Int = _ramadanYear.value) {
        viewModelScope.launch {
            _ramadanYear.value = hijriYear
            val p = prefs.value
            val lat = p.latitude ?: 23.8103
            val lng = p.longitude ?: 90.4125
            val label = p.locationName.ifBlank { "ঢাকা (ডিফল্ট)" }
            _ramadanState.value = RamadanUiState.Loading
            val res = repo.getRamadanCalendar(
                hijriYear = hijriYear,
                lat = lat,
                lng = lng,
                locationName = label,
                method = p.calculationMethod,
                school = p.asrSchool,
                offsetMinutes = p.prayerOffsetMinutes,
                hijriDayOffset = p.ramadanHijriOffsetDays
            )
            res.onSuccess { cal ->
                _ramadanState.value = RamadanUiState.Ready(cal)
            }.onFailure { err ->
                _ramadanState.value = RamadanUiState.Error(err.localizedMessage ?: "Failed to load Ramadan calendar")
            }
        }
    }

    fun setRamadanFastStatus(ramadanDay: Int, gregorianIso: String, status: String) {
        viewModelScope.launch {
            repo.setRamadanFastStatus(_ramadanYear.value, ramadanDay, gregorianIso, status)
        }
    }

    fun setRamadanHijriOffsetDays(days: Int) {
        viewModelScope.launch {
            repo.setRamadanHijriOffsetDays(days)
            loadRamadanCalendar(_ramadanYear.value)
        }
    }

    fun setRamadanReminders(sehri: Boolean, iftar: Boolean, minutesBefore: Int) {
        viewModelScope.launch {
            repo.setRamadanReminders(sehri, iftar, minutesBefore)
            val latest = repo.userPrefsFlow.first()
            rescheduleAlarmsNow(latest)
            _statusBanner.value = if (_exactAlarmGranted.value) {
                "রমজান রিমাইন্ডার আপডেট হয়েছে"
            } else {
                "সতর্কতা: সঠিক সময়ের অ্যালার্ম অনুমতি দেওয়া নেই"
            }
        }
    }

    // ---------- Azan Alarms ----------
    fun updatePrayerAlarm(config: PrayerAlarmConfig) {
        viewModelScope.launch {
            val updated = prefs.value.prayerAlarms.map {
                if (it.prayerKey == config.prayerKey) config else it
            }
            repo.savePrayerAlarms(updated)
            val latest = repo.userPrefsFlow.first()
            rescheduleAlarmsNow(latest)
        }
    }

    fun setAzanSoundOption(option: AzanSoundOption) {
        viewModelScope.launch {
            repo.setAzanSoundOption(option)
            val latest = repo.userPrefsFlow.first()
            rescheduleAlarmsNow(latest)
        }
    }

    fun setAzanSoundEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repo.setAzanSoundEnabled(enabled)
            val latest = repo.userPrefsFlow.first()
            rescheduleAlarmsNow(latest)
        }
    }

    fun setAzanVolumePercent(percent: Int) {
        viewModelScope.launch {
            repo.setAzanVolumePercent(percent)
            val latest = repo.userPrefsFlow.first()
            rescheduleAlarmsNow(latest)
        }
    }

    fun setAzanDurationSeconds(seconds: Int) {
        viewModelScope.launch {
            repo.setAzanDurationSeconds(seconds)
            val latest = repo.userPrefsFlow.first()
            rescheduleAlarmsNow(latest)
        }
    }

    fun setAzanRepeatEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repo.setAzanRepeatEnabled(enabled)
            val latest = repo.userPrefsFlow.first()
            rescheduleAlarmsNow(latest)
        }
    }

    fun setAzanSnoozeMinutes(minutes: Int) {
        viewModelScope.launch {
            repo.setAzanSnoozeMinutes(minutes)
            val latest = repo.userPrefsFlow.first()
            rescheduleAlarmsNow(latest)
        }
    }

    fun downloadMakkahAzanAudio() {
        viewModelScope.launch {
            _downloadingAzan.value = true
            val res = repo.downloadMakkahAzanAudio(appConfig.value?.azanAudioUrls?.makkahUrl)
            _downloadingAzan.value = false
            res.onSuccess {
                _downloadedAzanAvailable.value = true
                repo.setAzanSoundOption(AzanSoundOption.DOWNLOADED_MAKKAH)
                _statusBanner.value = "আজান অডিও ডাউনলোড সম্পন্ন হয়েছে"
            }.onFailure {
                _statusBanner.value = "অডিও ডাউনলোড ব্যর্থ হয়েছে — অফলাইন আজান ব্যবহার করুন"
            }
        }
    }

    fun testAzanAlarm(mode: AzanMode = AzanMode.FULL_AZAN) {
        val p = prefs.value
        AzanAlarmScheduler.triggerTestAlarm(
            context = app,
            mode = mode,
            soundOption = p.azanSoundOption,
            vibrate = p.vibrationEnabled,
            soundEnabled = p.azanSoundEnabled,
            volumePercent = p.azanVolumePercent,
            durationSeconds = p.azanDurationSeconds,
            repeatEnabled = p.azanRepeatEnabled,
            snoozeMinutes = p.azanSnoozeMinutes
        )
        _statusBanner.value = "পরীক্ষামূলক আজান অ্যালার্ম (${mode.labelBn}) চালু হয়েছে"
    }

    fun stopActiveAzanAlarm() {
        AzanAlarmScheduler.stopActiveAzan(app)
        _statusBanner.value = "আজান বন্ধ করা হয়েছে"
    }

    fun snoozeActiveAzanAlarm() {
        val mins = prefs.value.azanSnoozeMinutes
        AzanAlarmScheduler.snoozeActiveAzan(app, prefs.value)
        _statusBanner.value = "আজান $mins মিনিটের জন্য স্নুজ করা হয়েছে"
    }

    // ---------- Countdown ----------
    private fun startCountdownLoop() {
        viewModelScope.launch {
            while (true) {
                val state = _prayerState.value
                val data = when (state) {
                    is PrayerUiState.Ready -> state.data
                    is PrayerUiState.Error -> state.cached
                    else -> null
                }
                if (data != null) {
                    _nextCountdown.value = computeNextPrayer(data)
                }
                delay(1000L)
            }
        }
    }

    private fun computeNextPrayer(data: PrayerTimesData): NextPrayerCountdown {
        val list = listOf(
            PrayerKey.FAJR to data.fajr,
            PrayerKey.DHUHR to data.dhuhr,
            PrayerKey.ASR to data.asr,
            PrayerKey.MAGHRIB to data.maghrib,
            PrayerKey.ISHA to data.isha
        )
        val now = Calendar.getInstance()
        for ((key, hhmm) in list) {
            val parts = hhmm.split(":").mapNotNull { it.toIntOrNull() }
            if (parts.size >= 2) {
                val cal = Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, parts[0])
                    set(Calendar.MINUTE, parts[1])
                    set(Calendar.SECOND, 0)
                }
                if (cal.after(now)) {
                    return NextPrayerCountdown(key, hhmm, formatDiff(cal.timeInMillis - now.timeInMillis))
                }
            }
        }
        val parts = data.fajr.split(":").mapNotNull { it.toIntOrNull() }
        val cal = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, 1)
            if (parts.size >= 2) {
                set(Calendar.HOUR_OF_DAY, parts[0])
                set(Calendar.MINUTE, parts[1])
            }
            set(Calendar.SECOND, 0)
        }
        return NextPrayerCountdown(PrayerKey.FAJR, data.fajr, formatDiff(cal.timeInMillis - now.timeInMillis))
    }

    private fun formatDiff(millis: Long): String {
        val totalSec = (millis / 1000L).coerceAtLeast(0L)
        val h = totalSec / 3600
        val m = (totalSec % 3600) / 60
        val s = totalSec % 60
        return String.format(Locale.US, "%02d:%02d:%02d", h, m, s)
    }

    // ---------- Amal Tracker ----------
    fun togglePrayer(key: PrayerKey) {
        viewModelScope.launch {
            val day = repo.getOrCreateDay(todayKey)
            val updated = when (key) {
                PrayerKey.FAJR -> day.copy(fajr = !day.fajr)
                PrayerKey.DHUHR -> day.copy(dhuhr = !day.dhuhr)
                PrayerKey.ASR -> day.copy(asr = !day.asr)
                PrayerKey.MAGHRIB -> day.copy(maghrib = !day.maghrib)
                PrayerKey.ISHA -> day.copy(isha = !day.isha)
            }
            repo.saveAmalDay(updated)
        }
    }

    fun updateTodayAmal(transform: (DailyAmalEntity) -> DailyAmalEntity) {
        viewModelScope.launch {
            val day = repo.getOrCreateDay(todayKey)
            repo.saveAmalDay(transform(day))
        }
    }

    // ---------- Quran & Audio ----------
    fun loadSurahs(forceRefresh: Boolean = false) {
        viewModelScope.launch {
            _surahListLoading.value = true
            _surahListError.value = null
            repo.getAllSurahs(forceRefresh).onSuccess {
                _surahs.value = it
            }.onFailure {
                _surahListError.value = it.localizedMessage ?: "Failed to load Surah index"
            }
            _surahListLoading.value = false
        }
    }

    fun openSurah(surahNumber: Int, title: String) {
        viewModelScope.launch {
            quranAudioPlayer.stop()
            _readerSurahNumber.value = surahNumber
            _readerTitle.value = title
            _readerLoading.value = true
            _readerError.value = null
            _readerAyahs.value = emptyList()
            repo.getSurahAyahs(surahNumber).onSuccess { ayahs ->
                _readerAyahs.value = ayahs
                repo.saveLastRead(surahNumber, 1)
            }.onFailure {
                _readerError.value = it.localizedMessage ?: "Unable to fetch Surah. Check internet connection."
            }
            _readerLoading.value = false
        }
    }

    fun downloadSurahOffline(surahNumber: Int, label: String) {
        viewModelScope.launch {
            repo.getSurahAyahs(surahNumber).onSuccess {
                _statusBanner.value = "$label অফলাইন ব্যবহারের জন্য সংরক্ষিত হয়েছে"
            }.onFailure {
                _statusBanner.value = "অফলাইন সংরক্ষণ ব্যর্থ হয়েছে (ইন্টারনেট প্রয়োজন)"
            }
        }
    }

    fun openJuz(juzNumber: Int) {
        viewModelScope.launch {
            quranAudioPlayer.stop()
            _readerSurahNumber.value = 0
            _readerTitle.value = "পারা / Juz $juzNumber"
            _readerLoading.value = true
            _readerError.value = null
            _readerAyahs.value = emptyList()
            repo.getJuzAyahs(juzNumber).onSuccess { ayahs ->
                _readerAyahs.value = ayahs
            }.onFailure {
                _readerError.value = it.localizedMessage ?: "Unable to fetch Juz. Check internet connection."
            }
            _readerLoading.value = false
        }
    }

    fun toggleAyahAudio(ayah: AyahItem) {
        quranAudioPlayer.playOrPauseAyah(ayah.globalNumber, ayah.surahNumber, ayah.numberInSurah)
    }

    fun stopQuranAudio() = quranAudioPlayer.stop()
    fun toggleQuranRepeat() = quranAudioPlayer.toggleRepeat()

    fun markLastReadAyah(surahNumber: Int, ayahNumber: Int) {
        viewModelScope.launch {
            repo.saveLastRead(surahNumber, ayahNumber)
            _statusBanner.value = "সর্বশেষ পাঠ সংরক্ষিত: সূরা $surahNumber, আয়াত $ayahNumber"
        }
    }

    fun toggleBookmark(item: BookmarkEntity) {
        viewModelScope.launch {
            val exists = bookmarks.value.any { it.id == item.id }
            repo.toggleBookmark(item, exists)
        }
    }

    // ---------- Tasbih ----------
    fun incrementTasbih() {
        val next = _tasbihCount.value + 1
        _tasbihCount.value = next
        if (prefs.value.vibrationEnabled) {
            vibrateDevice(if (next % _tasbihTarget.value == 0) 70L else 22L)
        }
    }

    fun saveAndResetTasbih() {
        val count = _tasbihCount.value
        if (count > 0) {
            val dhikr = VerifiedIslamicData.DHIKR_OPTIONS[_selectedDhikrIndex.value].first
            viewModelScope.launch {
                repo.saveTasbihSession(todayKey, dhikr, count, _tasbihTarget.value)
            }
        }
        _tasbihCount.value = 0
    }

    fun setTasbihTarget(target: Int) {
        _tasbihTarget.value = target
    }

    fun selectDhikr(index: Int) {
        _selectedDhikrIndex.value = index.coerceIn(0, VerifiedIslamicData.DHIKR_OPTIONS.lastIndex)
    }

    private fun vibrateDevice(ms: Long) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = app.getSystemService(VibratorManager::class.java)
                vm?.defaultVibrator?.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                val v = app.getSystemService(Vibrator::class.java)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    v?.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE))
                } else {
                    @Suppress("DEPRECATION")
                    v?.vibrate(ms)
                }
            }
        } catch (_: Exception) {
        }
    }

    // ---------- Reminders ----------
    fun toggleReminder(reminder: ReminderEntity) {
        viewModelScope.launch {
            val updated = reminder.copy(enabled = !reminder.enabled)
            repo.upsertReminder(updated)
            if (updated.enabled) {
                ReminderWorker.scheduleDailyReminder(
                    context = app,
                    uniqueWorkId = updated.id,
                    hour = updated.hour,
                    minute = updated.minute,
                    title = updated.titleBn,
                    message = updated.messageBn,
                    notifId = updated.id.hashCode()
                )
            } else {
                ReminderWorker.cancelReminder(app, updated.id)
            }
        }
    }

    fun addCustomReminder(title: String, message: String, hour: Int, minute: Int) {
        viewModelScope.launch {
            val id = "custom_${System.currentTimeMillis()}"
            val entity = ReminderEntity(
                id = id,
                titleBn = title,
                titleEn = title,
                messageBn = message,
                hour = hour,
                minute = minute,
                enabled = true,
                category = "CUSTOM"
            )
            repo.upsertReminder(entity)
            ReminderWorker.scheduleDailyReminder(app, id, hour, minute, title, message, id.hashCode())
        }
    }

    fun deleteReminder(id: String) {
        viewModelScope.launch {
            ReminderWorker.cancelReminder(app, id)
            repo.deleteReminder(id)
        }
    }

    // ---------- PDF Export ----------
    fun exportDailyPdf() {
        viewModelScope.launch {
            val day = repo.getOrCreateDay(todayKey)
            val res = PdfReportExporter.exportAndShareReport(
                context = app,
                title = "Ajker Amol Nama - Daily Report",
                subtitle = "Date: $todayKey | Location: ${prefs.value.locationName.ifBlank { "Device GPS" }}",
                records = listOf(day),
                fileName = "amal_daily_$todayKey.pdf"
            )
            _statusBanner.value = if (res.isSuccess) "PDF Report ready to share" else "PDF Error: ${res.exceptionOrNull()?.localizedMessage}"
        }
    }

    fun exportMonthlyPdf() {
        viewModelScope.launch {
            val records = repo.getAllAmalDays().take(30)
            val res = PdfReportExporter.exportAndShareReport(
                context = app,
                title = "Ajker Amol Nama - Monthly Report",
                subtitle = "Last ${records.size} days Amal & Prayer Summary",
                records = records,
                fileName = "amal_monthly_$todayKey.pdf"
            )
            _statusBanner.value = if (res.isSuccess) "Monthly PDF ready to share" else "PDF Error: ${res.exceptionOrNull()?.localizedMessage}"
        }
    }

    // ---------- Settings & Tools ----------
    fun setLanguage(lang: AppLanguage) = viewModelScope.launch {
        repo.setLanguage(lang)
        if (repo.currentUser() != null) {
            repo.syncUserProfile(languageCode = lang.code)
        }
    }
    fun setDarkTheme(enabled: Boolean) = viewModelScope.launch { repo.setDarkTheme(enabled) }

    fun setCalculationMethod(method: Int) = viewModelScope.launch {
        repo.setCalculationMethod(method)
        prefs.value.let { p ->
            if (p.latitude != null && p.longitude != null) {
                refreshPrayerTimesForCoordinates(p.latitude, p.longitude, p.locationName, p.isManualLocation)
            }
        }
    }

    fun setAsrSchool(school: Int) = viewModelScope.launch {
        repo.setAsrSchool(school)
        prefs.value.let { p ->
            if (p.latitude != null && p.longitude != null) {
                refreshPrayerTimesForCoordinates(p.latitude, p.longitude, p.locationName, p.isManualLocation)
            }
        }
    }

    fun setPrayerOffsetMinutes(minutes: Int) = viewModelScope.launch {
        repo.setPrayerOffsetMinutes(minutes)
        prefs.value.let { p ->
            if (p.latitude != null && p.longitude != null) {
                refreshPrayerTimesForCoordinates(p.latitude, p.longitude, p.locationName, p.isManualLocation)
            }
        }
    }

    fun setNotificationsEnabled(enabled: Boolean) = viewModelScope.launch {
        repo.setNotificationsEnabled(enabled)
        val latest = repo.userPrefsFlow.first()
        rescheduleAlarmsNow(latest)
    }

    fun setVibrationEnabled(enabled: Boolean) = viewModelScope.launch {
        repo.setVibrationEnabled(enabled)
        val latest = repo.userPrefsFlow.first()
        rescheduleAlarmsNow(latest)
    }

    fun setFontSizePercent(pct: Int) = viewModelScope.launch { repo.setFontSizePercent(pct) }
    fun setTranslationFontSizePercent(pct: Int) = viewModelScope.launch { repo.setTranslationFontSizePercent(pct) }
    fun saveQazaCounts(counts: QazaCounts) = viewModelScope.launch { repo.saveQazaCounts(counts) }
    fun toggleUmrahStep(stepId: String) = viewModelScope.launch { repo.toggleUmrahStep(stepId) }

    fun exportBackup(onReady: (String) -> Unit) {
        viewModelScope.launch {
            onReady(repo.exportBackupJson())
        }
    }

    fun restoreBackup(json: String) {
        viewModelScope.launch {
            val res = repo.restoreBackupJson(json)
            _statusBanner.value = if (res.isSuccess) {
                "Restored ${res.getOrNull()} days of Amal history"
            } else {
                "Invalid backup JSON"
            }
        }
    }

    // ---------- Firebase Email/Password Auth & Safe User Profile Sync ----------
    fun signInUser(email: String, password: String) {
        if (email.isBlank() || password.length < 6) {
            _statusBanner.value = "সঠিক ইমেইল ও কমপক্ষে ৬ অক্ষরের পাসওয়ার্ড দিন"
            return
        }
        viewModelScope.launch {
            _authBusy.value = true
            val res = repo.signInWithEmail(email, password)
            res.onSuccess {
                val syncRes = repo.syncUserProfile(languageCode = prefs.value.language.code)
                _statusBanner.value = if (syncRes.isSuccess) {
                    "সফলভাবে লগইন ও প্রোফাইল সিঙ্ক হয়েছে"
                } else {
                    "লগইন হয়েছে, তবে প্রোফাইল সিঙ্ক করা যায়নি (${syncRes.exceptionOrNull()?.localizedMessage ?: "অনুমতি সীমিত"})"
                }
            }.onFailure { err ->
                _statusBanner.value = err.localizedMessage ?: "লগইন ব্যর্থ হয়েছে"
            }
            _authBusy.value = false
        }
    }

    fun registerUser(email: String, password: String, displayName: String) {
        if (email.isBlank() || password.length < 6) {
            _statusBanner.value = "সঠিক ইমেইল ও কমপক্ষে ৬ অক্ষরের পাসওয়ার্ড দিন"
            return
        }
        viewModelScope.launch {
            _authBusy.value = true
            val res = repo.registerWithEmail(
                email = email,
                password = password,
                displayName = displayName,
                languageCode = prefs.value.language.code
            )
            res.onSuccess {
                _statusBanner.value = "অ্যাকাউন্ট তৈরি ও প্রোফাইল সংরক্ষিত হয়েছে"
            }.onFailure { err ->
                _statusBanner.value = err.localizedMessage ?: "রেজিস্ট্রেশন ব্যর্থ হয়েছে"
            }
            _authBusy.value = false
        }
    }

    fun sendPasswordReset(email: String) {
        if (email.isBlank()) {
            _statusBanner.value = "পাসওয়ার্ড রিসেটের জন্য ইমেইল লিখুন"
            return
        }
        viewModelScope.launch {
            _authBusy.value = true
            val res = repo.sendPasswordReset(email)
            _statusBanner.value = if (res.isSuccess) {
                "পাসওয়ার্ড রিসেট ইমেইল পাঠানো হয়েছে"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "পাসওয়ার্ড রিসেট ব্যর্থ হয়েছে"
            }
            _authBusy.value = false
        }
    }

    fun updateUserDisplayName(displayName: String) {
        val clean = displayName.trim()
        if (clean.isEmpty()) {
            _statusBanner.value = "প্রদর্শনের জন্য নাম লিখুন"
            return
        }
        viewModelScope.launch {
            _authBusy.value = true
            val res = repo.syncUserProfile(
                displayName = clean,
                languageCode = prefs.value.language.code
            )
            _statusBanner.value = if (res.isSuccess) {
                "প্রোফাইল সফলভাবে আপডেট হয়েছে"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "প্রোফাইল আপডেট ব্যর্থ হয়েছে"
            }
            _authBusy.value = false
        }
    }

    fun syncOwnProfile() {
        viewModelScope.launch {
            _authBusy.value = true
            val res = repo.syncUserProfile(languageCode = prefs.value.language.code)
            _statusBanner.value = if (res.isSuccess) {
                "প্রোফাইল ও ডিভাইস তথ্য সিঙ্ক হয়েছে"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "সিঙ্ক করা যায়নি"
            }
            _authBusy.value = false
        }
    }

    fun signOutUser() {
        repo.signOut()
        _statusBanner.value = "অ্যাকাউন্ট থেকে লগআউট হয়েছে"
    }

    // ---------- Website-Hosted In-App Auto Update ----------
    fun checkForUpdates(isManual: Boolean = true) {
        val current = _updateUiState.value
        if (current is UpdateUiState.Downloading ||
            current is UpdateUiState.Verifying ||
            current is UpdateUiState.ReadyToInstall ||
            current is UpdateUiState.Installing
        ) {
            return
        }
        val installedNow = updateManager.getInstalledVersion()
        if (!UpdateConfig.isConfigured()) {
            _updateUiState.value = UpdateUiState.NotConfigured(installedNow)
            if (isManual) {
                _statusBanner.value = "আপডেট সার্ভার URL সেট করা হয়নি (app/build.gradle.kts-এ UPDATE_JSON_URL)"
            }
            return
        }

        updateCheckJob?.cancel()
        updateCheckJob = viewModelScope.launch {
            _updateUiState.value = UpdateUiState.Checking(installed = installedNow, isManual = isManual)
            val result = updateManager.fetchUpdateManifest()
            result.onSuccess { fetched ->
                val checkedAt = System.currentTimeMillis()
                repo.setLastUpdateCheckMillis(checkedAt)
                when (fetched) {
                    is ManifestFetchResult.UpdateAvailable -> {
                        _updateUiState.value = UpdateUiState.Available(
                            info = fetched.info,
                            installed = installedNow,
                            dismissedForSession = false
                        )
                    }
                    is ManifestFetchResult.UpToDate -> {
                        _updateUiState.value = UpdateUiState.UpToDate(
                            installed = installedNow,
                            checkedAtMillis = checkedAt
                        )
                        if (isManual) {
                            _statusBanner.value = "আপনার অ্যাপটি সর্বশেষ সংস্করণে (${installedNow.displayLabel()}) আপডেট আছে"
                        }
                    }
                }
            }.onFailure { err ->
                if (isManual) {
                    val msg = err.localizedMessage ?: "আপডেট সার্ভারের সাথে সংযোগ ব্যর্থ হয়েছে"
                    _updateUiState.value = UpdateUiState.Failed(
                        message = msg,
                        installed = installedNow
                    )
                    _statusBanner.value = "আপডেট চেক ব্যর্থ হয়েছে: $msg"
                } else {
                    _updateUiState.value = UpdateUiState.Idle
                }
            }
        }
    }

    fun onAppResumedForUpdates() {
        viewModelScope.launch {
            val installedNow = updateManager.getInstalledVersion()
            val pendingVersion = repo.userPrefsFlow.first().pendingUpdateVersionCode
            if (pendingVersion > 0L && installedNow.versionCode >= pendingVersion) {
                repo.setPendingUpdateVersionCode(0L)
                updateManager.clearCachedUpdates()
                _updateUiState.value = UpdateUiState.Completed(
                    installed = installedNow,
                    previousVersionCode = pendingVersion
                )
                return@launch
            }

            when (val current = _updateUiState.value) {
                is UpdateUiState.PermissionRequired -> {
                    if (current.apkFile.exists() && AppUpdateManager.canRequestPackageInstalls(app)) {
                        _updateUiState.value = UpdateUiState.ReadyToInstall(
                            info = current.info,
                            installed = installedNow,
                            apkFile = current.apkFile
                        )
                    }
                }
                is UpdateUiState.Idle, is UpdateUiState.UpToDate -> {
                    val lastCheck = prefs.value.lastUpdateCheckMillis
                    val elapsed = System.currentTimeMillis() - lastCheck
                    if (UpdateConfig.isConfigured() && (lastCheck == 0L || elapsed >= UpdateConfig.AUTO_CHECK_INTERVAL_MILLIS)) {
                        checkForUpdates(isManual = false)
                    }
                }
                else -> Unit
            }
        }
    }

    fun openUpdateDialogFromSettings() {
        when (val current = _updateUiState.value) {
            is UpdateUiState.Available -> {
                _updateUiState.value = current.copy(dismissedForSession = false)
            }
            else -> checkForUpdates(isManual = true)
        }
    }

    fun startUpdateDownload() {
        val current = _updateUiState.value
        val existingApk: File? = when (current) {
            is UpdateUiState.InstallCancelled -> current.apkFile
            is UpdateUiState.PermissionRequired -> current.apkFile
            is UpdateUiState.Failed -> current.apkFile
            else -> null
        }
        val info: AppUpdateInfo = when (current) {
            is UpdateUiState.Available -> current.info
            is UpdateUiState.InstallCancelled -> current.info
            is UpdateUiState.PermissionRequired -> current.info
            is UpdateUiState.Failed -> current.info ?: return
            else -> return
        }

        val installedNow = updateManager.getInstalledVersion()
        if (existingApk != null && existingApk.exists()) {
            proceedToInstallOrPermission(info, installedNow, existingApk)
            return
        }

        updateDownloadJob?.cancel()
        updateDownloadJob = viewModelScope.launch {
            _updateUiState.value = UpdateUiState.Downloading(
                info = info,
                installed = installedNow,
                downloadedBytes = 0L,
                totalBytes = -1L,
                progressPercent = 0
            )
            val downloadResult = updateManager.downloadVerifyAndPrepareApk(
                info = info,
                onProgress = { downloaded, total, percent ->
                    _updateUiState.value = UpdateUiState.Downloading(
                        info = info,
                        installed = installedNow,
                        downloadedBytes = downloaded,
                        totalBytes = total,
                        progressPercent = percent
                    )
                },
                onVerifying = {
                    _updateUiState.value = UpdateUiState.Verifying(
                        info = info,
                        installed = installedNow
                    )
                }
            )
            downloadResult.onSuccess { apkFile ->
                proceedToInstallOrPermission(info, installedNow, apkFile)
            }.onFailure { err ->
                _updateUiState.value = UpdateUiState.Failed(
                    message = err.localizedMessage ?: "আপডেট ডাউনলোড বা নিরাপত্তা যাচাই ব্যর্থ হয়েছে",
                    installed = installedNow,
                    info = info,
                    canRetryDownload = true
                )
            }
        }
    }

    private fun proceedToInstallOrPermission(
        info: AppUpdateInfo,
        installedNow: InstalledAppVersion,
        apkFile: File
    ) {
        if (AppUpdateManager.canRequestPackageInstalls(app)) {
            _updateUiState.value = UpdateUiState.ReadyToInstall(
                info = info,
                installed = installedNow,
                apkFile = apkFile
            )
        } else {
            _updateUiState.value = UpdateUiState.PermissionRequired(
                info = info,
                installed = installedNow,
                apkFile = apkFile
            )
        }
    }

    fun onUnknownSourcesPermissionReturned() {
        val current = _updateUiState.value as? UpdateUiState.PermissionRequired ?: return
        val installedNow = updateManager.getInstalledVersion()
        if (!current.apkFile.exists()) {
            _updateUiState.value = UpdateUiState.Failed(
                message = "ডাউনলোড করা APK ফাইল পাওয়া যায়নি। পুনরায় ডাউনলোড করুন।",
                installed = installedNow,
                info = current.info,
                canRetryDownload = true
            )
            return
        }
        if (AppUpdateManager.canRequestPackageInstalls(app)) {
            _updateUiState.value = UpdateUiState.ReadyToInstall(
                info = current.info,
                installed = installedNow,
                apkFile = current.apkFile
            )
        } else {
            _statusBanner.value = "ইনস্টল সম্পূর্ণ করতে 'অজানা অ্যাপ ইনস্টল' অনুমতি সক্রিয় করুন"
        }
    }

    fun markInstallerLaunched() {
        val current = _updateUiState.value
        val (info, apkFile) = when (current) {
            is UpdateUiState.ReadyToInstall -> current.info to current.apkFile
            is UpdateUiState.InstallCancelled -> current.info to current.apkFile
            is UpdateUiState.Failed -> {
                val i = current.info ?: return
                val f = current.apkFile ?: return
                i to f
            }
            else -> return
        }
        viewModelScope.launch {
            repo.setPendingUpdateVersionCode(info.versionCode)
        }
        _updateUiState.value = UpdateUiState.Installing(
            info = info,
            installed = updateManager.getInstalledVersion(),
            apkFile = apkFile
        )
    }

    fun retryPackageInstaller() {
        val current = _updateUiState.value
        val (info, apkFile) = when (current) {
            is UpdateUiState.InstallCancelled -> current.info to current.apkFile
            is UpdateUiState.Installing -> current.info to current.apkFile
            is UpdateUiState.ReadyToInstall -> current.info to current.apkFile
            is UpdateUiState.Failed -> {
                val i = current.info ?: return
                val f = current.apkFile
                if (f == null || !f.exists()) {
                    startUpdateDownload()
                    return
                }
                i to f
            }
            else -> return
        }
        val installedNow = updateManager.getInstalledVersion()
        if (!apkFile.exists()) {
            _updateUiState.value = UpdateUiState.Available(info = info, installed = installedNow)
            startUpdateDownload()
            return
        }
        proceedToInstallOrPermission(info, installedNow, apkFile)
    }

    fun onInstallerActivityResult(resultCode: Int) {
        val installedNow = updateManager.getInstalledVersion()
        val current = _updateUiState.value
        val (info, apkFile) = when (current) {
            is UpdateUiState.Installing -> current.info to current.apkFile
            is UpdateUiState.ReadyToInstall -> current.info to current.apkFile
            else -> null to null
        }

        if (info != null && installedNow.versionCode >= info.versionCode) {
            viewModelScope.launch { repo.setPendingUpdateVersionCode(0L) }
            updateManager.clearCachedUpdates()
            _updateUiState.value = UpdateUiState.Completed(
                installed = installedNow,
                previousVersionCode = info.versionCode
            )
            return
        }

        viewModelScope.launch { repo.setPendingUpdateVersionCode(0L) }

        if (resultCode == Activity.RESULT_CANCELED) {
            if (info != null && apkFile != null && apkFile.exists()) {
                _updateUiState.value = UpdateUiState.InstallCancelled(
                    info = info,
                    installed = installedNow,
                    apkFile = apkFile
                )
            } else if (info != null) {
                _updateUiState.value = UpdateUiState.Available(
                    info = info,
                    installed = installedNow
                )
            }
        } else {
            val message = if (resultCode == Activity.RESULT_OK) {
                "সিস্টেম ইনস্টলার ফিরে এসেছে কিন্তু নতুন সংস্করণ (${info?.versionName ?: ""}) সক্রিয় হয়নি। পুনরায় ইনস্টল করুন।"
            } else {
                "প্যাকেজ ইনস্টলার আপডেট সম্পন্ন করতে পারেনি (কোড: $resultCode)।"
            }
            _updateUiState.value = UpdateUiState.Failed(
                message = message,
                installed = installedNow,
                info = info,
                canRetryInstall = apkFile?.exists() == true,
                canRetryDownload = true,
                apkFile = apkFile
            )
        }
    }

    fun onInstallerLaunchFailed(reason: String) {
        viewModelScope.launch { repo.setPendingUpdateVersionCode(0L) }
        val current = _updateUiState.value
        val info = when (current) {
            is UpdateUiState.ReadyToInstall -> current.info
            is UpdateUiState.Installing -> current.info
            else -> null
        }
        val apkFile = when (current) {
            is UpdateUiState.ReadyToInstall -> current.apkFile
            is UpdateUiState.Installing -> current.apkFile
            else -> null
        }
        _updateUiState.value = UpdateUiState.Failed(
            message = reason,
            installed = updateManager.getInstalledVersion(),
            info = info,
            canRetryInstall = apkFile?.exists() == true,
            canRetryDownload = true,
            apkFile = apkFile
        )
    }

    fun dismissOptionalUpdate() {
        val current = _updateUiState.value
        val installedNow = updateManager.getInstalledVersion()
        when (current) {
            is UpdateUiState.Completed -> {
                _updateUiState.value = UpdateUiState.UpToDate(
                    installed = installedNow,
                    checkedAtMillis = System.currentTimeMillis()
                )
            }
            is UpdateUiState.Available -> {
                if (!current.info.mandatory) {
                    _updateUiState.value = current.copy(dismissedForSession = true)
                }
            }
            is UpdateUiState.InstallCancelled -> {
                if (!current.info.mandatory) {
                    _updateUiState.value = UpdateUiState.Available(
                        info = current.info,
                        installed = installedNow,
                        dismissedForSession = true
                    )
                }
            }
            is UpdateUiState.PermissionRequired -> {
                if (!current.info.mandatory) {
                    _updateUiState.value = UpdateUiState.Available(
                        info = current.info,
                        installed = installedNow,
                        dismissedForSession = true
                    )
                }
            }
            is UpdateUiState.Failed -> {
                if (current.info?.mandatory != true) {
                    _updateUiState.value = UpdateUiState.Idle
                }
            }
            else -> Unit
        }
    }

    override fun onCleared() {
        updateCheckJob?.cancel()
        updateDownloadJob?.cancel()
        quranAudioPlayer.stop()
        super.onCleared()
    }
}
