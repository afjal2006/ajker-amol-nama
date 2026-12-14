package com.ajkeramolnama.app.data.model

import androidx.annotation.Keep

enum class AppLanguage(val code: String, val nativeName: String) {
    BENGALI("bn", "বাংলা"),
    ENGLISH("en", "English"),
    ARABIC("ar", "العربية")
}

enum class PrayerKey(val apiKey: String, val titleBn: String, val titleEn: String) {
    FAJR("Fajr", "ফজর", "Fajr"),
    DHUHR("Dhuhr", "যোহর", "Dhuhr"),
    ASR("Asr", "আসর", "Asr"),
    MAGHRIB("Maghrib", "মাগরিব", "Maghrib"),
    ISHA("Isha", "এশা", "Isha")
}

enum class AzanMode(val labelBn: String, val labelEn: String) {
    FULL_AZAN("পূর্ণ আজান", "Full Azan"),
    SHORT_NOTIFICATION("সংক্ষিপ্ত আজান", "Short Azan"),
    ALARM_TONE("অ্যালার্ম টোন", "Alarm Tone"),
    SILENT("নীরব", "Silent")
}

enum class AzanSoundOption(val labelBn: String, val labelEn: String) {
    MAKKAH_TONE("মক্কা আজান সুর (অফলাইন)", "Makkah Tone (Offline)"),
    MADINAH_TONE("মদিনা আজান সুর (অফলাইন)", "Madinah Tone (Offline)"),
    DOWNLOADED_MAKKAH("ডাউনলোডকৃত আজান অডিও", "Downloaded Azan Audio")
}

data class PrayerAlarmConfig(
    val prayerKey: PrayerKey,
    val enabled: Boolean = true,
    val mode: AzanMode = AzanMode.FULL_AZAN,
    val minutesBefore: Int = 0,
    val vibration: Boolean = true
)

data class CityPreset(
    val nameBn: String,
    val nameEn: String,
    val countryBn: String,
    val latitude: Double,
    val longitude: Double,
    val recommendedMethod: Int = 1
)

data class PrayerTimesData(
    val fajr: String,
    val sunrise: String,
    val dhuhr: String,
    val asr: String,
    val maghrib: String,
    val isha: String,
    val imsak: String = "",
    val hijriDate: String,
    val hijriDay: Int = 1,
    val hijriMonth: Int = 1,
    val hijriYear: Int = 1447,
    val hijriMonthAr: String = "",
    val gregorianDate: String,
    val locationLabel: String,
    val lastUpdatedMillis: Long
)

data class RamadanDayEntry(
    val dayNumber: Int,
    val hijriDate: String,
    val gregorianDate: String,
    val gregorianIso: String, // YYYY-MM-DD
    val imsak: String,
    val fajr: String,
    val maghrib: String,
    val sunrise: String
)

data class RamadanCalendarResult(
    val hijriYear: Int,
    val locationLabel: String,
    val days: List<RamadanDayEntry>,
    val expectedEidDate: String
)

data class SurahSummary(
    val number: Int,
    val arabicName: String,
    val englishName: String,
    val bengaliName: String,
    val numberOfAyahs: Int,
    val revelationType: String
)

data class AyahItem(
    val surahNumber: Int,
    val numberInSurah: Int,
    val globalNumber: Int,
    val juz: Int,
    val arabicText: String,
    val bengaliText: String,
    val englishText: String = "",
    val transliteration: String = ""
)

data class DuaCategory(
    val id: String,
    val titleBn: String,
    val titleEn: String,
    val titleAr: String
)

data class DuaItem(
    val id: String,
    val categoryId: String,
    val titleBn: String,
    val titleEn: String,
    val arabic: String,
    val bengaliPronunciation: String,
    val bengaliMeaning: String,
    val englishMeaning: String,
    val reference: String
)

data class AdhkarItem(
    val id: String,
    val period: String, // "MORNING", "EVENING", "BOTH"
    val titleBn: String,
    val arabic: String,
    val pronunciationBn: String,
    val meaningBn: String,
    val meaningEn: String,
    val repeatTarget: Int,
    val reference: String
)

data class AsmaulHusnaItem(
    val number: Int,
    val arabic: String,
    val transliterationBn: String,
    val meaningBn: String,
    val meaningEn: String
)

data class HadithItem(
    val id: String,
    val titleBn: String,
    val arabic: String,
    val bengaliText: String,
    val englishText: String,
    val source: String
)

data class RuqyahItem(
    val id: String,
    val titleBn: String,
    val arabic: String,
    val instructionBn: String,
    val source: String
)

data class IslamicArticle(
    val id: String,
    val categoryBn: String,
    val titleBn: String,
    val summaryBn: String,
    val bodyBn: String,
    val readMinutes: Int
)

data class QazaCounts(
    val fajr: Int = 0,
    val dhuhr: Int = 0,
    val asr: Int = 0,
    val maghrib: Int = 0,
    val isha: Int = 0,
    val witr: Int = 0
)

data class UmrahStep(
    val id: String,
    val titleBn: String,
    val titleEn: String,
    val descriptionBn: String,
    val completed: Boolean = false
)

@Keep
data class RemoteAzanAudioUrls(
    val makkahUrl: String = "",
    val madinahUrl: String = "",
    val shortUrl: String = ""
)

@Keep
data class RemoteAppConfig(
    val appNameBn: String = "আজকের আমল নামা",
    val logoUrl: String = "",
    val bannerTitle: String = "",
    val bannerMessage: String = "",
    val showBanner: Boolean = false,
    val maintenanceMode: Boolean = false,
    val maintenanceMessage: String = "",
    val minVersionCode: Int = 1,
    val azanAudioUrls: RemoteAzanAudioUrls = RemoteAzanAudioUrls(),
    val updatedAt: Long = 0L
)

@Keep
data class RemoteAnnouncement(
    val id: String = "",
    val title: String = "",
    val body: String = "",
    val priority: String = "NORMAL",
    val isActive: Boolean = true,
    val createdAt: Long = 0L
)

@Keep
data class RemoteMahfil(
    val id: String = "",
    val titleBn: String = "",
    val speakerBn: String = "",
    val locationBn: String = "",
    val scheduleText: String = "",
    val streamUrl: String = "",
    val isActive: Boolean = true,
    val updatedAt: Long = 0L
)

@Keep
data class RemoteAzanAudio(
    val id: String = "",
    val titleBn: String = "",
    val audioUrl: String = "",
    val reciterBn: String = "",
    val isActive: Boolean = true,
    val updatedAt: Long = 0L
)

@Keep
data class RemoteUserProfile(
    val uid: String = "",
    val email: String = "",
    val displayName: String = "",
    val deviceModel: String = "",
    val sdkInt: Int = 0,
    val language: String = "bn",
    val appVersion: String = "1.1.0",
    val fcmToken: String = "",
    val isActive: Boolean = true,
    val isBlocked: Boolean = false,
    val role: String = "USER",
    val updatedAtMillis: Long = 0L
)
