package com.ajkeramolnama.app.update

import androidx.annotation.Keep
import com.ajkeramolnama.app.BuildConfig
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import java.io.File

object UpdateConfig {
    const val AUTO_CHECK_INTERVAL_MILLIS = 24L * 60L * 60L * 1000L

    fun updateJsonUrl(): String = BuildConfig.UPDATE_JSON_URL.trim()

    fun isConfigured(): Boolean {
        val raw = updateJsonUrl()
        if (!raw.startsWith("https://", ignoreCase = true)) return false
        val parsed = raw.toHttpUrlOrNull() ?: return false
        val host = parsed.host
        if (host.isBlank()) return false
        if (host.equals("YOUR-WEBSITE.com", ignoreCase = true)) return false
        if (host.contains("your-website", ignoreCase = true)) return false
        return true
    }
}

@Keep
data class AppUpdateInfo(
    val versionCode: Long,
    val versionName: String,
    val apkUrl: String,
    val sha256: String,
    val updateTitle: String,
    val whatsNew: List<String>,
    val mandatory: Boolean,
    val fileSize: String,
    val releaseDate: String
)

data class InstalledAppVersion(
    val versionCode: Long,
    val versionName: String
) {
    fun displayLabel(): String = "v$versionName ($versionCode)"
}

sealed class ManifestParseResult {
    data class UpdateAvailable(val info: AppUpdateInfo) : ManifestParseResult()
    data object UpToDate : ManifestParseResult()
    data class Invalid(val reason: String) : ManifestParseResult()
}

sealed class ManifestFetchResult {
    data class UpdateAvailable(val info: AppUpdateInfo) : ManifestFetchResult()
    data object UpToDate : ManifestFetchResult()
}

sealed class UpdateUiState {
    data object Idle : UpdateUiState()

    data class NotConfigured(
        val installed: InstalledAppVersion
    ) : UpdateUiState()

    data class Checking(
        val installed: InstalledAppVersion,
        val isManual: Boolean
    ) : UpdateUiState()

    data class UpToDate(
        val installed: InstalledAppVersion,
        val checkedAtMillis: Long
    ) : UpdateUiState()

    data class Available(
        val info: AppUpdateInfo,
        val installed: InstalledAppVersion,
        val dismissedForSession: Boolean = false
    ) : UpdateUiState()

    data class Downloading(
        val info: AppUpdateInfo,
        val installed: InstalledAppVersion,
        val downloadedBytes: Long,
        val totalBytes: Long,
        val progressPercent: Int
    ) : UpdateUiState()

    data class Verifying(
        val info: AppUpdateInfo,
        val installed: InstalledAppVersion
    ) : UpdateUiState()

    data class PermissionRequired(
        val info: AppUpdateInfo,
        val installed: InstalledAppVersion,
        val apkFile: File
    ) : UpdateUiState()

    data class ReadyToInstall(
        val info: AppUpdateInfo,
        val installed: InstalledAppVersion,
        val apkFile: File
    ) : UpdateUiState()

    data class Installing(
        val info: AppUpdateInfo,
        val installed: InstalledAppVersion,
        val apkFile: File
    ) : UpdateUiState()

    data class InstallCancelled(
        val info: AppUpdateInfo,
        val installed: InstalledAppVersion,
        val apkFile: File
    ) : UpdateUiState()

    data class Failed(
        val message: String,
        val installed: InstalledAppVersion,
        val info: AppUpdateInfo? = null,
        val canRetryDownload: Boolean = false,
        val canRetryInstall: Boolean = false,
        val apkFile: File? = null
    ) : UpdateUiState()

    data class Completed(
        val installed: InstalledAppVersion,
        val previousVersionCode: Long
    ) : UpdateUiState()
}
