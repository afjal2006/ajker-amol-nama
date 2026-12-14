package com.ajkeramolnama.app.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.ajkeramolnama.app.data.model.AppLanguage
import com.ajkeramolnama.app.data.model.AzanSoundOption
import com.ajkeramolnama.app.data.model.PrayerAlarmConfig
import com.ajkeramolnama.app.data.model.PrayerKey
import com.ajkeramolnama.app.data.model.PrayerTimesData
import com.ajkeramolnama.app.data.model.QazaCounts
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "amol_settings")

fun defaultPrayerAlarms(): List<PrayerAlarmConfig> =
    PrayerKey.entries.map { PrayerAlarmConfig(prayerKey = it, enabled = true) }

data class AppUserPrefs(
    val language: AppLanguage = AppLanguage.BENGALI,
    val darkTheme: Boolean = false,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val locationName: String = "",
    val isManualLocation: Boolean = false,
    val calculationMethod: Int = 1, // 1 = Karachi
    val asrSchool: Int = 1, // 1 = Hanafi, 0 = Shafi'i
    val prayerOffsetMinutes: Int = 0, // -15..+15
    val notificationsEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val azanSoundOption: AzanSoundOption = AzanSoundOption.MAKKAH_TONE,
    val fontSizeScale: Float = 1.0f, // Arabic font scale
    val translationFontScale: Float = 1.0f,
    val lastReadSurah: Int = 1,
    val lastReadAyah: Int = 1,
    val totalQuranAyahsRead: Int = 0,
    val qazaCounts: QazaCounts = QazaCounts(),
    val completedUmrahSteps: Set<String> = emptySet(),
    val cachedPrayerTimes: PrayerTimesData? = null,
    val prayerAlarms: List<PrayerAlarmConfig> = defaultPrayerAlarms(),
    val azanSoundEnabled: Boolean = true,
    val azanVolumePercent: Int = 100,
    val azanDurationSeconds: Int = 60,
    val azanRepeatEnabled: Boolean = true,
    val azanSnoozeMinutes: Int = 5,
    val sehriReminderEnabled: Boolean = false,
    val iftarReminderEnabled: Boolean = false,
    val ramadanMinutesBefore: Int = 15,
    val ramadanHijriOffsetDays: Int = 0,
    val lastUpdateCheckMillis: Long = 0L,
    val pendingUpdateVersionCode: Long = 0L
)

class UserPreferences(private val context: Context) {
    private val gson = Gson()

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val LAT = doublePreferencesKey("latitude")
        val LNG = doublePreferencesKey("longitude")
        val LOCATION_NAME = stringPreferencesKey("location_name")
        val IS_MANUAL_LOC = booleanPreferencesKey("is_manual_loc")
        val CALC_METHOD = intPreferencesKey("calc_method")
        val ASR_SCHOOL = intPreferencesKey("asr_school")
        val PRAYER_OFFSET_MIN = intPreferencesKey("prayer_offset_min")
        val NOTIFICATIONS = booleanPreferencesKey("notifications_enabled")
        val VIBRATION = booleanPreferencesKey("vibration_enabled")
        val AZAN_SOUND = stringPreferencesKey("azan_sound_option")
        val FONT_SCALE_INT = intPreferencesKey("font_scale_pct")
        val TRANS_FONT_SCALE_INT = intPreferencesKey("trans_font_scale_pct")
        val LAST_SURAH = intPreferencesKey("last_surah")
        val LAST_AYAH = intPreferencesKey("last_ayah")
        val TOTAL_AYAHS_READ = intPreferencesKey("total_ayahs_read")
        val QAZA_JSON = stringPreferencesKey("qaza_json")
        val UMRAH_STEPS = stringPreferencesKey("umrah_steps")
        val CACHED_PRAYER_JSON = stringPreferencesKey("cached_prayer_json")
        val PRAYER_ALARMS_JSON = stringPreferencesKey("prayer_alarms_json")
        val AZAN_SOUND_ENABLED = booleanPreferencesKey("azan_sound_enabled")
        val AZAN_VOLUME_PCT = intPreferencesKey("azan_volume_pct")
        val AZAN_DURATION_SEC = intPreferencesKey("azan_duration_sec")
        val AZAN_REPEAT_ENABLED = booleanPreferencesKey("azan_repeat_enabled")
        val AZAN_SNOOZE_MIN = intPreferencesKey("azan_snooze_min")
        val SEHRI_REMINDER = booleanPreferencesKey("sehri_reminder")
        val IFTAR_REMINDER = booleanPreferencesKey("iftar_reminder")
        val RAMADAN_MIN_BEFORE = intPreferencesKey("ramadan_min_before")
        val RAMADAN_HIJRI_OFFSET = intPreferencesKey("ramadan_hijri_offset")
        val LAST_UPDATE_CHECK_MILLIS = longPreferencesKey("last_update_check_millis")
        val PENDING_UPDATE_VERSION_CODE = longPreferencesKey("pending_update_version_code")
    }

    val prefsFlow: Flow<AppUserPrefs> = context.dataStore.data.map { p ->
        val langCode = p[Keys.LANGUAGE] ?: AppLanguage.BENGALI.code
        val lang = AppLanguage.entries.firstOrNull { it.code == langCode } ?: AppLanguage.BENGALI
        val qaza = p[Keys.QAZA_JSON]?.let {
            runCatching { gson.fromJson(it, QazaCounts::class.java) }.getOrNull()
        } ?: QazaCounts()
        val umrah = p[Keys.UMRAH_STEPS]?.split(",")?.filter { it.isNotBlank() }?.toSet() ?: emptySet()
        val cachedPrayer = p[Keys.CACHED_PRAYER_JSON]?.let {
            runCatching { gson.fromJson(it, PrayerTimesData::class.java) }.getOrNull()
        }
        val alarmsType = object : TypeToken<List<PrayerAlarmConfig>>() {}.type
        val alarms = p[Keys.PRAYER_ALARMS_JSON]?.let {
            runCatching { gson.fromJson<List<PrayerAlarmConfig>>(it, alarmsType) }.getOrNull()
        }?.takeIf { it.size == 5 } ?: defaultPrayerAlarms()

        val soundName = p[Keys.AZAN_SOUND] ?: AzanSoundOption.MAKKAH_TONE.name
        val soundOption = AzanSoundOption.entries.firstOrNull { it.name == soundName }
            ?: AzanSoundOption.MAKKAH_TONE

        AppUserPrefs(
            language = lang,
            darkTheme = p[Keys.DARK_THEME] ?: false,
            latitude = p[Keys.LAT],
            longitude = p[Keys.LNG],
            locationName = p[Keys.LOCATION_NAME] ?: "",
            isManualLocation = p[Keys.IS_MANUAL_LOC] ?: false,
            calculationMethod = p[Keys.CALC_METHOD] ?: 1,
            asrSchool = p[Keys.ASR_SCHOOL] ?: 1,
            prayerOffsetMinutes = p[Keys.PRAYER_OFFSET_MIN] ?: 0,
            notificationsEnabled = p[Keys.NOTIFICATIONS] ?: true,
            vibrationEnabled = p[Keys.VIBRATION] ?: true,
            azanSoundOption = soundOption,
            fontSizeScale = (p[Keys.FONT_SCALE_INT] ?: 100) / 100f,
            translationFontScale = (p[Keys.TRANS_FONT_SCALE_INT] ?: 100) / 100f,
            lastReadSurah = p[Keys.LAST_SURAH] ?: 1,
            lastReadAyah = p[Keys.LAST_AYAH] ?: 1,
            totalQuranAyahsRead = p[Keys.TOTAL_AYAHS_READ] ?: 0,
            qazaCounts = qaza,
            completedUmrahSteps = umrah,
            cachedPrayerTimes = cachedPrayer,
            prayerAlarms = alarms,
            azanSoundEnabled = p[Keys.AZAN_SOUND_ENABLED] ?: true,
            azanVolumePercent = (p[Keys.AZAN_VOLUME_PCT] ?: 100).coerceIn(20, 100),
            azanDurationSeconds = (p[Keys.AZAN_DURATION_SEC] ?: 60).coerceIn(10, 300),
            azanRepeatEnabled = p[Keys.AZAN_REPEAT_ENABLED] ?: true,
            azanSnoozeMinutes = (p[Keys.AZAN_SNOOZE_MIN] ?: 5).coerceIn(1, 30),
            sehriReminderEnabled = p[Keys.SEHRI_REMINDER] ?: false,
            iftarReminderEnabled = p[Keys.IFTAR_REMINDER] ?: false,
            ramadanMinutesBefore = p[Keys.RAMADAN_MIN_BEFORE] ?: 15,
            ramadanHijriOffsetDays = p[Keys.RAMADAN_HIJRI_OFFSET] ?: 0,
            lastUpdateCheckMillis = p[Keys.LAST_UPDATE_CHECK_MILLIS] ?: 0L,
            pendingUpdateVersionCode = p[Keys.PENDING_UPDATE_VERSION_CODE] ?: 0L
        )
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DARK_THEME] = enabled }
    }

    suspend fun setLocation(lat: Double, lng: Double, name: String, isManual: Boolean = false) {
        context.dataStore.edit {
            it[Keys.LAT] = lat
            it[Keys.LNG] = lng
            it[Keys.LOCATION_NAME] = name
            it[Keys.IS_MANUAL_LOC] = isManual
        }
    }

    suspend fun setCalculationMethod(method: Int) {
        context.dataStore.edit { it[Keys.CALC_METHOD] = method }
    }

    suspend fun setAsrSchool(school: Int) {
        context.dataStore.edit { it[Keys.ASR_SCHOOL] = school.coerceIn(0, 1) }
    }

    suspend fun setPrayerOffsetMinutes(minutes: Int) {
        context.dataStore.edit { it[Keys.PRAYER_OFFSET_MIN] = minutes.coerceIn(-15, 15) }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.NOTIFICATIONS] = enabled }
    }

    suspend fun setVibrationEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.VIBRATION] = enabled }
    }

    suspend fun setAzanSoundOption(option: AzanSoundOption) {
        context.dataStore.edit { it[Keys.AZAN_SOUND] = option.name }
    }

    suspend fun setFontSizePercent(percent: Int) {
        context.dataStore.edit { it[Keys.FONT_SCALE_INT] = percent.coerceIn(85, 160) }
    }

    suspend fun setTranslationFontSizePercent(percent: Int) {
        context.dataStore.edit { it[Keys.TRANS_FONT_SCALE_INT] = percent.coerceIn(85, 150) }
    }

    suspend fun saveLastRead(surah: Int, ayah: Int, incrementRead: Int = 1) {
        context.dataStore.edit {
            it[Keys.LAST_SURAH] = surah
            it[Keys.LAST_AYAH] = ayah
            val prev = it[Keys.TOTAL_AYAHS_READ] ?: 0
            it[Keys.TOTAL_AYAHS_READ] = (prev + incrementRead).coerceAtMost(6236)
        }
    }

    suspend fun saveQazaCounts(counts: QazaCounts) {
        context.dataStore.edit { it[Keys.QAZA_JSON] = gson.toJson(counts) }
    }

    suspend fun toggleUmrahStep(stepId: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.UMRAH_STEPS]?.split(",")?.filter { it.isNotBlank() }?.toMutableSet()
                ?: mutableSetOf()
            if (current.contains(stepId)) current.remove(stepId) else current.add(stepId)
            prefs[Keys.UMRAH_STEPS] = current.joinToString(",")
        }
    }

    suspend fun saveCachedPrayerTimes(data: PrayerTimesData) {
        context.dataStore.edit { it[Keys.CACHED_PRAYER_JSON] = gson.toJson(data) }
    }

    suspend fun savePrayerAlarms(alarms: List<PrayerAlarmConfig>) {
        context.dataStore.edit { it[Keys.PRAYER_ALARMS_JSON] = gson.toJson(alarms) }
    }

    suspend fun setAzanSoundEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AZAN_SOUND_ENABLED] = enabled }
    }

    suspend fun setAzanVolumePercent(percent: Int) {
        context.dataStore.edit { it[Keys.AZAN_VOLUME_PCT] = percent.coerceIn(20, 100) }
    }

    suspend fun setAzanDurationSeconds(seconds: Int) {
        context.dataStore.edit { it[Keys.AZAN_DURATION_SEC] = seconds.coerceIn(10, 300) }
    }

    suspend fun setAzanRepeatEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AZAN_REPEAT_ENABLED] = enabled }
    }

    suspend fun setAzanSnoozeMinutes(minutes: Int) {
        context.dataStore.edit { it[Keys.AZAN_SNOOZE_MIN] = minutes.coerceIn(1, 30) }
    }

    suspend fun setRamadanReminders(sehri: Boolean, iftar: Boolean, minutesBefore: Int) {
        context.dataStore.edit {
            it[Keys.SEHRI_REMINDER] = sehri
            it[Keys.IFTAR_REMINDER] = iftar
            it[Keys.RAMADAN_MIN_BEFORE] = minutesBefore.coerceIn(0, 45)
        }
    }

    suspend fun setRamadanHijriOffsetDays(days: Int) {
        context.dataStore.edit { it[Keys.RAMADAN_HIJRI_OFFSET] = days.coerceIn(-2, 2) }
    }

    suspend fun setLastUpdateCheckMillis(millis: Long) {
        context.dataStore.edit { it[Keys.LAST_UPDATE_CHECK_MILLIS] = millis }
    }

    suspend fun setPendingUpdateVersionCode(versionCode: Long) {
        context.dataStore.edit { it[Keys.PENDING_UPDATE_VERSION_CODE] = versionCode }
    }
}
