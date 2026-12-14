package com.ajkeramolnama.app.data.remote

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

// ---------- Aladhan API ----------
data class AladhanResponse(
    val code: Int,
    val status: String,
    val data: AladhanData?
)

data class AladhanCalendarResponse(
    val code: Int,
    val status: String,
    val data: List<AladhanData>?
)

data class AladhanData(
    val timings: AladhanTimings,
    val date: AladhanDate
)

data class AladhanTimings(
    val Fajr: String,
    val Sunrise: String,
    val Dhuhr: String,
    val Asr: String,
    val Maghrib: String,
    val Isha: String,
    val Imsak: String? = null
)

data class AladhanDate(
    val readable: String,
    val gregorian: AladhanGregorian? = null,
    val hijri: AladhanHijri
)

data class AladhanGregorian(
    val date: String, // DD-MM-YYYY
    val day: String,
    val year: String,
    val month: AladhanGregorianMonth? = null
)

data class AladhanGregorianMonth(
    val number: Int,
    val en: String
)

data class AladhanHijri(
    val date: String,
    val day: String,
    val month: AladhanHijriMonth,
    val year: String
)

data class AladhanHijriMonth(
    val number: Int = 1,
    val en: String,
    val ar: String
)

interface AladhanApiService {
    @GET("v1/timings/{timestamp}")
    suspend fun getTimingsByCoordinates(
        @Path("timestamp") timestampSeconds: Long,
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("method") method: Int = 1,
        @Query("school") school: Int = 1
    ): AladhanResponse

    @GET("v1/hijriCalendar/{year}/{month}")
    suspend fun getHijriCalendarMonth(
        @Path("year") hijriYear: Int,
        @Path("month") hijriMonth: Int,
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("method") method: Int = 1,
        @Query("school") school: Int = 1
    ): AladhanCalendarResponse
}

// ---------- AlQuran Cloud API ----------
data class SurahListResponse(
    val code: Int,
    val status: String,
    val data: List<SurahDto>
)

data class SurahDto(
    val number: Int,
    val name: String,
    val englishName: String,
    val englishNameTranslation: String,
    val numberOfAyahs: Int,
    val revelationType: String
)

data class SurahEditionsResponse(
    val code: Int,
    val status: String,
    val data: List<QuranEditionData>
)

data class JuzEditionsResponse(
    val code: Int,
    val status: String,
    val data: QuranEditionData
)

data class QuranEditionData(
    val number: Int,
    val name: String? = null,
    val englishName: String? = null,
    val ayahs: List<AyahDto>
)

data class AyahDto(
    val number: Int,
    val text: String,
    val numberInSurah: Int,
    val juz: Int,
    val surah: SurahRefDto? = null
)

data class SurahRefDto(
    val number: Int,
    val name: String,
    val englishName: String
)

interface AlQuranApiService {
    @GET("v1/surah")
    suspend fun getAllSurahs(): SurahListResponse

    @GET("v1/surah/{number}/editions/quran-uthmani,bn.bengali,en.sahih,en.transliteration")
    suspend fun getSurahMultiEdition(
        @Path("number") surahNumber: Int
    ): SurahEditionsResponse

    @GET("v1/juz/{number}/quran-uthmani")
    suspend fun getJuzArabic(
        @Path("number") juzNumber: Int
    ): JuzEditionsResponse

    @GET("v1/juz/{number}/bn.bengali")
    suspend fun getJuzBengali(
        @Path("number") juzNumber: Int
    ): JuzEditionsResponse

    @GET("v1/juz/{number}/en.sahih")
    suspend fun getJuzEnglish(
        @Path("number") juzNumber: Int
    ): JuzEditionsResponse
}
