package com.ajkeramolnama.app.data.repository

import android.content.Context
import com.ajkeramolnama.app.data.local.AppDatabase
import com.ajkeramolnama.app.data.local.AppUserPrefs
import com.ajkeramolnama.app.data.local.BookmarkEntity
import com.ajkeramolnama.app.data.local.DailyAmalEntity
import com.ajkeramolnama.app.data.local.QuranCacheEntity
import com.ajkeramolnama.app.data.local.RamadanFastEntity
import com.ajkeramolnama.app.data.local.ReminderEntity
import com.ajkeramolnama.app.data.local.TasbihHistoryEntity
import com.ajkeramolnama.app.data.local.UserPreferences
import com.ajkeramolnama.app.data.local.VerifiedIslamicData
import com.ajkeramolnama.app.data.model.AppLanguage
import com.ajkeramolnama.app.data.model.AyahItem
import com.ajkeramolnama.app.data.model.AzanSoundOption
import com.ajkeramolnama.app.data.model.DuaCategory
import com.ajkeramolnama.app.data.model.DuaItem
import com.ajkeramolnama.app.data.model.HadithItem
import com.ajkeramolnama.app.data.model.IslamicArticle
import com.ajkeramolnama.app.data.model.PrayerAlarmConfig
import com.ajkeramolnama.app.data.model.PrayerTimesData
import com.ajkeramolnama.app.data.model.QazaCounts
import com.ajkeramolnama.app.data.model.RamadanCalendarResult
import com.ajkeramolnama.app.data.model.RamadanDayEntry
import com.ajkeramolnama.app.data.model.RemoteAnnouncement
import com.ajkeramolnama.app.data.model.RemoteAppConfig
import com.ajkeramolnama.app.data.model.RemoteMahfil
import com.ajkeramolnama.app.data.model.RemoteUserProfile
import com.ajkeramolnama.app.data.model.SurahSummary
import com.ajkeramolnama.app.data.remote.AlQuranApiService
import com.ajkeramolnama.app.data.remote.AladhanApiService
import com.ajkeramolnama.app.data.remote.FirebaseService
import com.google.firebase.auth.FirebaseUser
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.TimeUnit

class AmolRepository(context: Context) {

    private val appContext = context.applicationContext
    private val db = AppDatabase.getInstance(appContext)
    private val prefs = UserPreferences(appContext)
    private val gson = Gson()

    private val okHttp = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .build()

    private val aladhanApi: AladhanApiService = Retrofit.Builder()
        .baseUrl("https://api.aladhan.com/")
        .client(okHttp)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(AladhanApiService::class.java)

    private val quranApi: AlQuranApiService = Retrofit.Builder()
        .baseUrl("https://api.alquran.cloud/")
        .client(okHttp)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(AlQuranApiService::class.java)

    val userPrefsFlow: Flow<AppUserPrefs> = prefs.prefsFlow
    val bookmarksFlow: Flow<List<BookmarkEntity>> = db.bookmarkDao().observeAll()
    val tasbihHistoryFlow: Flow<List<TasbihHistoryEntity>> = db.tasbihHistoryDao().observeHistory()
    val remindersFlow: Flow<List<ReminderEntity>> = db.reminderDao().observeAll()
    val recentAmalDaysFlow: Flow<List<DailyAmalEntity>> = db.dailyAmalDao().observeRecentDays()
    val cachedSurahNumbersFlow: Flow<Set<Int>> = db.quranCacheDao().observeCachedSurahKeys().map { keys ->
        keys.mapNotNull { it.removePrefix("surah_v2_").toIntOrNull() }.toSet()
    }

    // Live Firebase Realtime Database flows (Spark Free Plan) with VerifiedIslamicData fallback
    val remoteAppConfigFlow: Flow<RemoteAppConfig?> = FirebaseService.observeAppConfig()
    val announcementsFlow: Flow<List<RemoteAnnouncement>> = FirebaseService.observeAnnouncements()
    val publishedDuaCategoriesFlow: Flow<List<DuaCategory>> =
        FirebaseService.observePublishedDuaCategories().map { remote ->
            if (remote.isNotEmpty()) remote else VerifiedIslamicData.DUA_CATEGORIES
        }
    val publishedDuasFlow: Flow<List<DuaItem>> =
        FirebaseService.observePublishedDuas().map { remote ->
            if (remote.isNotEmpty()) remote else VerifiedIslamicData.DUAS
        }
    val publishedHadithsFlow: Flow<List<HadithItem>> =
        FirebaseService.observePublishedHadiths().map { remote ->
            if (remote.isNotEmpty()) remote else VerifiedIslamicData.HADITHS
        }
    val publishedArticlesFlow: Flow<List<IslamicArticle>> =
        FirebaseService.observePublishedArticles().map { remote ->
            if (remote.isNotEmpty()) remote else VerifiedIslamicData.ARTICLES
        }
    val publishedMahfilsFlow: Flow<List<RemoteMahfil>> = FirebaseService.observePublishedMahfils()
    val authUserFlow: Flow<FirebaseUser?> = FirebaseService.observeAuthUser()

    fun observeOwnUserProfile(uid: String): Flow<RemoteUserProfile?> =
        FirebaseService.observeOwnUserProfile(uid)

    fun currentUser(): FirebaseUser? = FirebaseService.currentUser()

    suspend fun signInWithEmail(email: String, password: String): Result<FirebaseUser?> =
        FirebaseService.signInWithEmail(email, password)

    suspend fun registerWithEmail(
        email: String,
        password: String,
        displayName: String,
        languageCode: String
    ): Result<FirebaseUser?> = FirebaseService.registerWithEmail(
        context = appContext,
        email = email,
        password = password,
        displayName = displayName,
        languageCode = languageCode,
        appVersion = resolveAppVersion()
    )

    suspend fun sendPasswordReset(email: String): Result<Unit> =
        FirebaseService.sendPasswordReset(email)

    fun signOut() = FirebaseService.signOut()

    suspend fun syncUserProfile(
        displayName: String? = null,
        languageCode: String
    ): Result<Unit> = FirebaseService.updateUserProfile(
        context = appContext,
        displayName = displayName,
        languageCode = languageCode,
        appVersion = resolveAppVersion()
    )

    private fun resolveAppVersion(): String = runCatching {
        appContext.packageManager.getPackageInfo(appContext.packageName, 0).versionName ?: "1.1.0"
    }.getOrDefault("1.1.0")

    fun observeAmalDay(dateKey: String): Flow<DailyAmalEntity?> = db.dailyAmalDao().observeDay(dateKey)
    fun observeTasbihDailyTotal(dateKey: String): Flow<Int> = db.tasbihHistoryDao().observeDailyTotal(dateKey)
    fun observeRamadanFasts(hijriYear: Int): Flow<List<RamadanFastEntity>> = db.ramadanFastDao().observeYear(hijriYear)

    suspend fun getOrCreateDay(dateKey: String): DailyAmalEntity = withContext(Dispatchers.IO) {
        db.dailyAmalDao().getDay(dateKey) ?: DailyAmalEntity(dateKey = dateKey)
    }

    suspend fun saveAmalDay(entity: DailyAmalEntity) = withContext(Dispatchers.IO) {
        db.dailyAmalDao().upsert(entity)
    }

    suspend fun getAllAmalDays(): List<DailyAmalEntity> = withContext(Dispatchers.IO) {
        db.dailyAmalDao().getAllDays()
    }

    suspend fun setRamadanFastStatus(
        hijriYear: Int,
        ramadanDay: Int,
        gregorianIso: String,
        status: String
    ) = withContext(Dispatchers.IO) {
        db.ramadanFastDao().upsert(
            RamadanFastEntity(
                id = "${hijriYear}_${ramadanDay}",
                hijriYear = hijriYear,
                ramadanDay = ramadanDay,
                gregorianIso = gregorianIso,
                status = status
            )
        )
        if (gregorianIso.isNotBlank()) {
            val existingDay = getOrCreateDay(gregorianIso)
            db.dailyAmalDao().upsert(existingDay.copy(fasting = status == "COMPLETED"))
        }
    }

    private fun shiftHHmm(rawTime: String, offsetMinutes: Int): String {
        val clean = rawTime.substringBefore(" ").trim()
        val parts = clean.split(":").mapNotNull { it.toIntOrNull() }
        if (parts.size < 2) return clean
        val total = ((parts[0] * 60 + parts[1] + offsetMinutes) % 1440 + 1440) % 1440
        return String.format(Locale.US, "%02d:%02d", total / 60, total % 60)
    }

    private fun shiftGregorianDate(rawDdMmYyyy: String?, fallbackReadable: String, dayOffset: Int): Pair<String, String> {
        if (rawDdMmYyyy.isNullOrBlank()) return "" to fallbackReadable
        return try {
            val inFmt = SimpleDateFormat("dd-MM-yyyy", Locale.US)
            val date = inFmt.parse(rawDdMmYyyy) ?: return "" to fallbackReadable
            val cal = Calendar.getInstance().apply {
                time = date
                if (dayOffset != 0) add(Calendar.DAY_OF_YEAR, dayOffset)
            }
            val iso = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
            val display = SimpleDateFormat("dd MMM yyyy", Locale.US).format(cal.time)
            iso to display
        } catch (_: Exception) {
            "" to fallbackReadable
        }
    }

    suspend fun fetchAndCachePrayerTimes(
        lat: Double,
        lng: Double,
        locationName: String,
        method: Int,
        school: Int = 1,
        offsetMinutes: Int = 0,
        isManual: Boolean = false
    ): Result<PrayerTimesData> = withContext(Dispatchers.IO) {
        runCatching {
            val timestamp = System.currentTimeMillis() / 1000L
            val resp = aladhanApi.getTimingsByCoordinates(
                timestampSeconds = timestamp,
                latitude = lat,
                longitude = lng,
                method = method,
                school = school
            )
            val data = resp.data ?: throw IllegalStateException("Empty prayer response")
            val t = data.timings
            val imsakRaw = t.Imsak ?: shiftHHmm(t.Fajr, -10)
            val result = PrayerTimesData(
                fajr = shiftHHmm(t.Fajr, offsetMinutes),
                sunrise = shiftHHmm(t.Sunrise, offsetMinutes),
                dhuhr = shiftHHmm(t.Dhuhr, offsetMinutes),
                asr = shiftHHmm(t.Asr, offsetMinutes),
                maghrib = shiftHHmm(t.Maghrib, offsetMinutes),
                isha = shiftHHmm(t.Isha, offsetMinutes),
                imsak = shiftHHmm(imsakRaw, offsetMinutes),
                hijriDate = "${data.date.hijri.day} ${data.date.hijri.month.en} ${data.date.hijri.year} AH",
                hijriDay = data.date.hijri.day.toIntOrNull() ?: 1,
                hijriMonth = data.date.hijri.month.number,
                hijriYear = data.date.hijri.year.toIntOrNull() ?: 1447,
                hijriMonthAr = data.date.hijri.month.ar,
                gregorianDate = data.date.readable,
                locationLabel = locationName,
                lastUpdatedMillis = System.currentTimeMillis()
            )
            prefs.setLocation(lat, lng, locationName, isManual)
            prefs.saveCachedPrayerTimes(result)
            result
        }
    }

    suspend fun getRamadanCalendar(
        hijriYear: Int,
        lat: Double,
        lng: Double,
        locationName: String,
        method: Int,
        school: Int,
        offsetMinutes: Int,
        hijriDayOffset: Int
    ): Result<RamadanCalendarResult> = withContext(Dispatchers.IO) {
        runCatching {
            val latK = String.format(Locale.US, "%.2f", lat)
            val lngK = String.format(Locale.US, "%.2f", lng)
            val ramadanKey = "ramadan_${hijriYear}_${latK}_${lngK}_${method}_${school}"
            val shawwalKey = "shawwal_${hijriYear}_${latK}_${lngK}_${method}_${school}"

            val ramadanData = loadOrFetchHijriMonth(ramadanKey, hijriYear, 9, lat, lng, method, school)
            val shawwalData = runCatching {
                loadOrFetchHijriMonth(shawwalKey, hijriYear, 10, lat, lng, method, school)
            }.getOrNull()

            val days = ramadanData.mapIndexed { idx, d ->
                val dayNum = d.date.hijri.day.toIntOrNull() ?: (idx + 1)
                val (iso, disp) = shiftGregorianDate(d.date.gregorian?.date, d.date.readable, hijriDayOffset)
                val rawImsak = d.timings.Imsak ?: shiftHHmm(d.timings.Fajr, -10)
                RamadanDayEntry(
                    dayNumber = dayNum,
                    hijriDate = "$dayNum রমজান $hijriYear হিজরি",
                    gregorianDate = disp,
                    gregorianIso = iso,
                    imsak = shiftHHmm(rawImsak, offsetMinutes),
                    fajr = shiftHHmm(d.timings.Fajr, offsetMinutes),
                    maghrib = shiftHHmm(d.timings.Maghrib, offsetMinutes),
                    sunrise = shiftHHmm(d.timings.Sunrise, offsetMinutes)
                )
            }

            val eidEntry = shawwalData?.firstOrNull()
            val expectedEid = if (eidEntry != null) {
                val (_, disp) = shiftGregorianDate(
                    eidEntry.date.gregorian?.date,
                    eidEntry.date.readable,
                    hijriDayOffset
                )
                disp
            } else {
                days.lastOrNull()?.let { last ->
                    val (_, disp) = shiftGregorianDate(
                        last.gregorianIso.split("-").reversed().joinToString("-"),
                        last.gregorianDate,
                        1
                    )
                    disp
                } ?: ""
            }

            RamadanCalendarResult(
                hijriYear = hijriYear,
                locationLabel = locationName,
                days = days,
                expectedEidDate = expectedEid
            )
        }
    }

    private suspend fun loadOrFetchHijriMonth(
        cacheKey: String,
        hijriYear: Int,
        hijriMonth: Int,
        lat: Double,
        lng: Double,
        method: Int,
        school: Int
    ): List<com.ajkeramolnama.app.data.remote.AladhanData> {
        val cached = db.quranCacheDao().getCache(cacheKey)
        if (cached != null) {
            val type = object : TypeToken<List<com.ajkeramolnama.app.data.remote.AladhanData>>() {}.type
            val parsed = runCatching {
                gson.fromJson<List<com.ajkeramolnama.app.data.remote.AladhanData>>(cached.jsonPayload, type)
            }.getOrNull()
            if (!parsed.isNullOrEmpty()) return parsed
        }
        val resp = aladhanApi.getHijriCalendarMonth(
            hijriYear = hijriYear,
            hijriMonth = hijriMonth,
            latitude = lat,
            longitude = lng,
            method = method,
            school = school
        )
        val data = resp.data ?: throw IllegalStateException("Empty Hijri calendar data")
        db.quranCacheDao().saveCache(QuranCacheEntity(cacheKey, gson.toJson(data), System.currentTimeMillis()))
        return data
    }

    suspend fun getAllSurahs(forceRefresh: Boolean = false): Result<List<SurahSummary>> = withContext(Dispatchers.IO) {
        runCatching {
            if (!forceRefresh) {
                val cached = db.quranCacheDao().getCache("surah_list")
                if (cached != null) {
                    val type = object : TypeToken<List<SurahSummary>>() {}.type
                    return@runCatching gson.fromJson<List<SurahSummary>>(cached.jsonPayload, type)
                }
            }
            val response = quranApi.getAllSurahs()
            val mapped = response.data.map { dto ->
                SurahSummary(
                    number = dto.number,
                    arabicName = dto.name,
                    englishName = dto.englishName,
                    bengaliName = VerifiedIslamicData.BENGALI_SURAH_NAMES[dto.number] ?: dto.englishName,
                    numberOfAyahs = dto.numberOfAyahs,
                    revelationType = dto.revelationType
                )
            }
            db.quranCacheDao().saveCache(
                QuranCacheEntity("surah_list", gson.toJson(mapped), System.currentTimeMillis())
            )
            mapped
        }
    }

    suspend fun getSurahAyahs(surahNumber: Int): Result<List<AyahItem>> = withContext(Dispatchers.IO) {
        runCatching {
            val cacheKey = "surah_v2_$surahNumber"
            val cached = db.quranCacheDao().getCache(cacheKey)
            if (cached != null) {
                val type = object : TypeToken<List<AyahItem>>() {}.type
                return@runCatching gson.fromJson<List<AyahItem>>(cached.jsonPayload, type)
            }
            val resp = quranApi.getSurahMultiEdition(surahNumber)
            val arabicEdition = resp.data.getOrNull(0) ?: throw IllegalStateException("Missing Arabic text")
            val bengaliEdition = resp.data.getOrNull(1) ?: throw IllegalStateException("Missing Bengali translation")
            val englishEdition = resp.data.getOrNull(2)
            val translitEdition = resp.data.getOrNull(3)
            val items = arabicEdition.ayahs.mapIndexed { idx, ar ->
                val bn = bengaliEdition.ayahs.getOrNull(idx)
                val en = englishEdition?.ayahs?.getOrNull(idx)
                val tr = translitEdition?.ayahs?.getOrNull(idx)
                AyahItem(
                    surahNumber = surahNumber,
                    numberInSurah = ar.numberInSurah,
                    globalNumber = ar.number,
                    juz = ar.juz,
                    arabicText = ar.text,
                    bengaliText = bn?.text ?: "",
                    englishText = en?.text ?: "",
                    transliteration = tr?.text ?: ""
                )
            }
            db.quranCacheDao().saveCache(
                QuranCacheEntity(cacheKey, gson.toJson(items), System.currentTimeMillis())
            )
            items
        }
    }

    suspend fun getJuzAyahs(juzNumber: Int): Result<List<AyahItem>> = withContext(Dispatchers.IO) {
        runCatching {
            val cacheKey = "juz_v2_$juzNumber"
            val cached = db.quranCacheDao().getCache(cacheKey)
            if (cached != null) {
                val type = object : TypeToken<List<AyahItem>>() {}.type
                return@runCatching gson.fromJson<List<AyahItem>>(cached.jsonPayload, type)
            }
            val arResp = quranApi.getJuzArabic(juzNumber)
            val bnResp = quranApi.getJuzBengali(juzNumber)
            val enResp = runCatching { quranApi.getJuzEnglish(juzNumber) }.getOrNull()
            val arList = arResp.data.ayahs
            val bnList = bnResp.data.ayahs
            val enList = enResp?.data?.ayahs
            val items = arList.mapIndexed { idx, ar ->
                val bn = bnList.getOrNull(idx)
                val en = enList?.getOrNull(idx)
                AyahItem(
                    surahNumber = ar.surah?.number ?: 0,
                    numberInSurah = ar.numberInSurah,
                    globalNumber = ar.number,
                    juz = ar.juz,
                    arabicText = ar.text,
                    bengaliText = bn?.text ?: "",
                    englishText = en?.text ?: ""
                )
            }
            db.quranCacheDao().saveCache(
                QuranCacheEntity(cacheKey, gson.toJson(items), System.currentTimeMillis())
            )
            items
        }
    }

    suspend fun downloadMakkahAzanAudio(customUrl: String? = null): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val resolvedUrl = customUrl?.trim()?.takeIf { it.startsWith("https://") }
                ?: "https://www.islamcan.com/audio/adhan/azan1.mp3"
            val targetFile = File(appContext.filesDir, "makkah_azan.mp3")
            val req = Request.Builder()
                .url(resolvedUrl)
                .build()
            okHttp.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) error("HTTP ${resp.code}")
                val body = resp.body ?: error("Empty audio stream")
                val bytes = body.bytes()
                if (bytes.size < 4096) error("Invalid audio file")
                targetFile.writeBytes(bytes)
            }
            targetFile
        }
    }

    fun hasDownloadedAzanFile(): Boolean {
        val f = File(appContext.filesDir, "makkah_azan.mp3")
        return f.exists() && f.length() > 4096
    }

    suspend fun toggleBookmark(item: BookmarkEntity, currentlyBookmarked: Boolean) = withContext(Dispatchers.IO) {
        if (currentlyBookmarked) {
            db.bookmarkDao().deleteById(item.id)
        } else {
            db.bookmarkDao().upsert(item)
        }
    }

    suspend fun saveTasbihSession(dateKey: String, dhikrArabic: String, count: Int, target: Int) =
        withContext(Dispatchers.IO) {
            db.tasbihHistoryDao().insert(
                TasbihHistoryEntity(
                    dateKey = dateKey,
                    dhikrArabic = dhikrArabic,
                    count = count,
                    target = target
                )
            )
            val day = getOrCreateDay(dateKey)
            db.dailyAmalDao().upsert(day.copy(tasbihCount = day.tasbihCount + count))
        }

    suspend fun upsertReminder(reminder: ReminderEntity) = withContext(Dispatchers.IO) {
        db.reminderDao().upsert(reminder)
    }

    suspend fun deleteReminder(id: String) = withContext(Dispatchers.IO) {
        db.reminderDao().deleteById(id)
    }

    suspend fun seedDefaultRemindersIfEmpty(existing: List<ReminderEntity>) = withContext(Dispatchers.IO) {
        if (existing.isEmpty()) {
            val defaults = listOf(
                ReminderEntity("durood_daily", "দরুদ রিমাইন্ডার", "Durood Reminder", "রাসূলুল্লাহ (সা.)-এর ওপর ১০০ বার দরুদ পাঠ করুন।", 9, 0, false, "DUROOD"),
                ReminderEntity("istighfar_daily", "ইস্তিগফার রিমাইন্ডার", "Istighfar Reminder", "আস্তাগফিরুল্লাহ — ক্ষমা প্রার্থনা ও তওবা করুন।", 16, 30, false, "ISTIGHFAR"),
                ReminderEntity("daily_amal_check", "দৈনিক নোটিফিকেশন", "Daily Amal Check", "আজকের ৫ ওয়াক্ত নামাজ ও কুরআন তিলাওয়াত আপডেট করুন।", 21, 0, false, "DAILY")
            )
            defaults.forEach { db.reminderDao().upsert(it) }
        }
    }

    suspend fun exportBackupJson(): String = withContext(Dispatchers.IO) {
        val days = db.dailyAmalDao().getAllDays()
        gson.toJson(mapOf("amalDays" to days, "exportedAt" to System.currentTimeMillis()))
    }

    suspend fun restoreBackupJson(json: String): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val mapType = object : TypeToken<Map<String, Any>>() {}.type
            val raw: Map<String, Any> = gson.fromJson(json, mapType)
            val daysJson = gson.toJson(raw["amalDays"])
            val listType = object : TypeToken<List<DailyAmalEntity>>() {}.type
            val days: List<DailyAmalEntity> = gson.fromJson(daysJson, listType) ?: emptyList()
            days.forEach { db.dailyAmalDao().upsert(it) }
            days.size
        }
    }

    suspend fun setLanguage(language: AppLanguage) = prefs.setLanguage(language)
    suspend fun setDarkTheme(enabled: Boolean) = prefs.setDarkTheme(enabled)
    suspend fun setCalculationMethod(method: Int) = prefs.setCalculationMethod(method)
    suspend fun setAsrSchool(school: Int) = prefs.setAsrSchool(school)
    suspend fun setPrayerOffsetMinutes(minutes: Int) = prefs.setPrayerOffsetMinutes(minutes)
    suspend fun setNotificationsEnabled(enabled: Boolean) = prefs.setNotificationsEnabled(enabled)
    suspend fun setVibrationEnabled(enabled: Boolean) = prefs.setVibrationEnabled(enabled)
    suspend fun setAzanSoundOption(option: AzanSoundOption) = prefs.setAzanSoundOption(option)
    suspend fun setFontSizePercent(percent: Int) = prefs.setFontSizePercent(percent)
    suspend fun setTranslationFontSizePercent(percent: Int) = prefs.setTranslationFontSizePercent(percent)
    suspend fun saveLastRead(surah: Int, ayah: Int) = prefs.saveLastRead(surah, ayah)
    suspend fun saveQazaCounts(counts: QazaCounts) = prefs.saveQazaCounts(counts)
    suspend fun toggleUmrahStep(stepId: String) = prefs.toggleUmrahStep(stepId)
    suspend fun savePrayerAlarms(alarms: List<PrayerAlarmConfig>) = prefs.savePrayerAlarms(alarms)
    suspend fun setAzanSoundEnabled(enabled: Boolean) = prefs.setAzanSoundEnabled(enabled)
    suspend fun setAzanVolumePercent(percent: Int) = prefs.setAzanVolumePercent(percent)
    suspend fun setAzanDurationSeconds(seconds: Int) = prefs.setAzanDurationSeconds(seconds)
    suspend fun setAzanRepeatEnabled(enabled: Boolean) = prefs.setAzanRepeatEnabled(enabled)
    suspend fun setAzanSnoozeMinutes(minutes: Int) = prefs.setAzanSnoozeMinutes(minutes)
    suspend fun setRamadanReminders(sehri: Boolean, iftar: Boolean, minutesBefore: Int) =
        prefs.setRamadanReminders(sehri, iftar, minutesBefore)
    suspend fun setRamadanHijriOffsetDays(days: Int) = prefs.setRamadanHijriOffsetDays(days)
    suspend fun setLastUpdateCheckMillis(millis: Long) = prefs.setLastUpdateCheckMillis(millis)
    suspend fun setPendingUpdateVersionCode(versionCode: Long) = prefs.setPendingUpdateVersionCode(versionCode)
}
