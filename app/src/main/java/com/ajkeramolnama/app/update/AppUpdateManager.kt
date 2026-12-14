package com.ajkeramolnama.app.update

import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import androidx.core.content.pm.PackageInfoCompat
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import okhttp3.CacheControl
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.security.MessageDigest
import java.util.Locale
import java.util.concurrent.TimeUnit

class AppUpdateManager(context: Context) {

    private val appContext = context.applicationContext

    private val httpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()

    fun getInstalledVersion(): InstalledAppVersion = getInstalledVersion(appContext)

    suspend fun fetchUpdateManifest(): Result<ManifestFetchResult> = withContext(Dispatchers.IO) {
        try {
            if (!UpdateConfig.isConfigured()) {
                return@withContext Result.failure(
                    IllegalStateException("Update server URL is not configured yet (UPDATE_JSON_URL).")
                )
            }

            val targetUrl = UpdateConfig.updateJsonUrl()
            val request = Request.Builder()
                .url(targetUrl)
                .cacheControl(CacheControl.FORCE_NETWORK)
                .header("Accept", "application/json")
                .build()

            val bodyString = httpClient.newCall(request).execute().use { response ->
                if (!response.request.url.isHttps) {
                    throw SecurityException("Insecure redirect detected while fetching update manifest.")
                }
                if (!response.isSuccessful) {
                    throw IllegalStateException("Update server returned HTTP ${response.code}.")
                }
                val body = response.body ?: throw IllegalStateException("Empty update manifest response.")
                body.string()
            }

            val installed = getInstalledVersion()
            when (val parsed = parseAndValidateManifest(bodyString, installed.versionCode)) {
                is ManifestParseResult.UpdateAvailable -> Result.success(ManifestFetchResult.UpdateAvailable(parsed.info))
                is ManifestParseResult.UpToDate -> Result.success(ManifestFetchResult.UpToDate)
                is ManifestParseResult.Invalid -> Result.failure(IllegalArgumentException(parsed.reason))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun downloadVerifyAndPrepareApk(
        info: AppUpdateInfo,
        onProgress: (downloadedBytes: Long, totalBytes: Long, progressPercent: Int) -> Unit,
        onVerifying: () -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        val updatesDir = File(appContext.filesDir, UPDATES_DIR_NAME)
        val partFile = File(updatesDir, "update_v${info.versionCode}.apk.part")
        val finalApkFile = File(updatesDir, "update_v${info.versionCode}.apk")

        try {
            val parsedUrl = info.apkUrl.toHttpUrlOrNull()
                ?: return@withContext Result.failure(IllegalArgumentException("Invalid APK URL."))
            if (!parsedUrl.isHttps || parsedUrl.host.equals("YOUR-WEBSITE.com", ignoreCase = true)) {
                return@withContext Result.failure(SecurityException("APK URL must use valid HTTPS hosting."))
            }

            if (!updatesDir.exists()) {
                updatesDir.mkdirs()
            }
            updatesDir.listFiles()?.forEach { existing ->
                runCatching { existing.delete() }
            }

            val request = Request.Builder()
                .url(parsedUrl)
                .cacheControl(CacheControl.FORCE_NETWORK)
                .build()

            httpClient.newCall(request).execute().use { response ->
                if (!response.request.url.isHttps) {
                    throw SecurityException("Insecure redirect blocked during APK download.")
                }
                if (!response.isSuccessful) {
                    throw IllegalStateException("APK download failed with HTTP ${response.code}.")
                }
                val body = response.body ?: throw IllegalStateException("Empty APK download stream.")
                val totalBytes = body.contentLength()
                var downloadedBytes = 0L
                var lastReportedPercent = -1
                var lastReportedTime = 0L

                body.byteStream().use { input ->
                    FileOutputStream(partFile).use { output ->
                        val buffer = ByteArray(8 * 1024)
                        while (true) {
                            currentCoroutineContext().ensureActive()
                            val read = input.read(buffer)
                            if (read == -1) break
                            output.write(buffer, 0, read)
                            downloadedBytes += read

                            val percent = if (totalBytes > 0L) {
                                ((downloadedBytes * 100L) / totalBytes).toInt().coerceIn(0, 100)
                            } else {
                                -1
                            }
                            val now = System.currentTimeMillis()
                            val shouldEmit = percent != lastReportedPercent ||
                                (now - lastReportedTime >= 150L) ||
                                (totalBytes > 0L && downloadedBytes >= totalBytes)
                            if (shouldEmit) {
                                lastReportedPercent = percent
                                lastReportedTime = now
                                onProgress(downloadedBytes, totalBytes, percent)
                            }
                        }
                        output.flush()
                    }
                }
            }

            currentCoroutineContext().ensureActive()
            if (!partFile.exists() || partFile.length() <= 0L) {
                throw IllegalStateException("Downloaded APK file is empty.")
            }

            onVerifying()

            val actualSha256 = computeSha256(partFile)
            val expectedSha256 = info.sha256.lowercase(Locale.US)
            if (!actualSha256.equals(expectedSha256, ignoreCase = true)) {
                runCatching { partFile.delete() }
                return@withContext Result.failure(
                    SecurityException("Security verification failed: SHA-256 checksum mismatch.")
                )
            }

            if (finalApkFile.exists()) {
                runCatching { finalApkFile.delete() }
            }
            if (!partFile.renameTo(finalApkFile)) {
                partFile.copyTo(finalApkFile, overwrite = true)
                runCatching { partFile.delete() }
            }

            val installed = getInstalledVersion()
            val archiveInfo = getPackageArchiveInfoCompat(appContext, finalApkFile.absolutePath)
            if (archiveInfo == null) {
                runCatching { finalApkFile.delete() }
                return@withContext Result.failure(
                    IllegalStateException("Downloaded file is not a valid Android APK package.")
                )
            }

            if (archiveInfo.packageName != appContext.packageName) {
                runCatching { finalApkFile.delete() }
                return@withContext Result.failure(
                    SecurityException("Package ID mismatch (${archiveInfo.packageName}). Installation blocked.")
                )
            }

            val apkVersionCode = PackageInfoCompat.getLongVersionCode(archiveInfo)
            if (apkVersionCode <= installed.versionCode) {
                runCatching { finalApkFile.delete() }
                return@withContext Result.failure(
                    IllegalStateException("APK version ($apkVersionCode) is not newer than installed version (${installed.versionCode}).")
                )
            }
            if (apkVersionCode != info.versionCode) {
                runCatching { finalApkFile.delete() }
                return@withContext Result.failure(
                    SecurityException("APK versionCode ($apkVersionCode) does not match manifest (${info.versionCode}).")
                )
            }

            Result.success(finalApkFile)
        } catch (e: CancellationException) {
            runCatching { partFile.delete() }
            throw e
        } catch (e: Exception) {
            runCatching { partFile.delete() }
            runCatching { finalApkFile.delete() }
            Result.failure(e)
        }
    }

    fun clearCachedUpdates() {
        val updatesDir = File(appContext.filesDir, UPDATES_DIR_NAME)
        if (updatesDir.exists()) {
            updatesDir.listFiles()?.forEach { file ->
                runCatching { file.delete() }
            }
        }
    }

    companion object {
        private const val UPDATES_DIR_NAME = "updates"
        private val SHA256_REGEX = Regex("^[0-9a-f]{64}$")

        fun getInstalledVersion(context: Context): InstalledAppVersion {
            val info = getInstalledPackageInfoCompat(context)
            val code = if (info != null) PackageInfoCompat.getLongVersionCode(info) else 1L
            val name = info?.versionName?.takeIf { it.isNotBlank() } ?: "1.0.0"
            return InstalledAppVersion(versionCode = code, versionName = name)
        }

        private fun getInstalledPackageInfoCompat(context: Context): PackageInfo? = runCatching {
            val pm = context.packageManager
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageInfo(context.packageName, PackageManager.PackageInfoFlags.of(0L))
            } else {
                @Suppress("DEPRECATION")
                pm.getPackageInfo(context.packageName, 0)
            }
        }.getOrNull()

        private fun getPackageArchiveInfoCompat(context: Context, apkPath: String): PackageInfo? = runCatching {
            val pm = context.packageManager
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageArchiveInfo(apkPath, PackageManager.PackageInfoFlags.of(0L))
            } else {
                @Suppress("DEPRECATION")
                pm.getPackageArchiveInfo(apkPath, 0)
            }
        }.getOrNull()

        fun canRequestPackageInstalls(context: Context): Boolean {
            return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.packageManager.canRequestPackageInstalls()
            } else {
                true
            }
        }

        fun buildUnknownSourcesSettingsIntent(context: Context): Intent {
            return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                Intent(
                    Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    Uri.parse("package:${context.packageName}")
                )
            } else {
                Intent(Settings.ACTION_SECURITY_SETTINGS)
            }
        }

        fun buildPackageInstallerIntent(context: Context, apkFile: File): Intent {
            val authority = "${context.packageName}.fileprovider"
            val contentUri = FileProvider.getUriForFile(context, authority, apkFile)
            return Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(contentUri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                putExtra(Intent.EXTRA_NOT_UNKNOWN_SOURCE, true)
                putExtra(Intent.EXTRA_RETURN_RESULT, true)
            }
        }

        fun parseAndValidateManifest(rawJson: String, installedVersionCode: Long): ManifestParseResult {
            val obj = runCatching { JSONObject(rawJson) }.getOrElse {
                return ManifestParseResult.Invalid("Invalid update.json format.")
            }

            if (!obj.has("versionCode")) {
                return ManifestParseResult.Invalid("Missing versionCode in update.json.")
            }
            val versionCode = obj.optLong("versionCode", -1L)
            if (versionCode <= 0L) {
                return ManifestParseResult.Invalid("Invalid versionCode in update.json.")
            }

            val versionName = obj.optString("versionName", "").trim()
            if (versionName.isEmpty()) {
                return ManifestParseResult.Invalid("Missing versionName in update.json.")
            }

            val apkUrl = obj.optString("apkUrl", "").trim()
            val parsedApkUrl = apkUrl.toHttpUrlOrNull()
            if (parsedApkUrl == null || !parsedApkUrl.isHttps || parsedApkUrl.host.equals("YOUR-WEBSITE.com", ignoreCase = true)) {
                return ManifestParseResult.Invalid("Invalid or non-HTTPS apkUrl in update.json.")
            }

            val sha256Raw = obj.optString("sha256", "").trim().lowercase(Locale.US)
            if (!SHA256_REGEX.matches(sha256Raw)) {
                return ManifestParseResult.Invalid("Missing or invalid SHA-256 hash in update.json.")
            }

            val updateTitle = obj.optString("updateTitle", "").trim()
            if (updateTitle.isEmpty()) {
                return ManifestParseResult.Invalid("Missing updateTitle in update.json.")
            }

            if (!obj.has("whatsNew")) {
                return ManifestParseResult.Invalid("Missing whatsNew list in update.json.")
            }
            val whatsNewJson = obj.optJSONArray("whatsNew")
                ?: return ManifestParseResult.Invalid("whatsNew must be a JSON array.")
            val whatsNew = buildList {
                for (i in 0 until whatsNewJson.length()) {
                    val line = whatsNewJson.optString(i, "").trim()
                    if (line.isNotEmpty()) add(line)
                }
            }

            if (!obj.has("mandatory")) {
                return ManifestParseResult.Invalid("Missing mandatory flag in update.json.")
            }
            val mandatory = obj.optBoolean("mandatory", false)

            val fileSize = obj.optString("fileSize", "").trim()
            if (fileSize.isEmpty()) {
                return ManifestParseResult.Invalid("Missing fileSize in update.json.")
            }

            val releaseDate = obj.optString("releaseDate", "").trim()
            if (releaseDate.isEmpty()) {
                return ManifestParseResult.Invalid("Missing releaseDate in update.json.")
            }

            if (versionCode <= installedVersionCode) {
                return ManifestParseResult.UpToDate
            }

            return ManifestParseResult.UpdateAvailable(
                AppUpdateInfo(
                    versionCode = versionCode,
                    versionName = versionName,
                    apkUrl = parsedApkUrl.toString(),
                    sha256 = sha256Raw,
                    updateTitle = updateTitle,
                    whatsNew = whatsNew,
                    mandatory = mandatory,
                    fileSize = fileSize,
                    releaseDate = releaseDate
                )
            )
        }

        fun computeSha256(file: File): String {
            val digest = MessageDigest.getInstance("SHA-256")
            FileInputStream(file).use { input ->
                val buffer = ByteArray(8 * 1024)
                while (true) {
                    val read = input.read(buffer)
                    if (read == -1) break
                    digest.update(buffer, 0, read)
                }
            }
            return digest.digest().joinToString("") { byte ->
                String.format(Locale.US, "%02x", byte.toInt() and 0xFF)
            }
        }

        fun formatByteSize(bytes: Long): String {
            if (bytes <= 0L) return "0 KB"
            val kb = bytes / 1024.0
            val mb = kb / 1024.0
            return if (mb >= 1.0) {
                String.format(Locale.US, "%.2f MB", mb)
            } else {
                String.format(Locale.US, "%.0f KB", kb.coerceAtLeast(1.0))
            }
        }
    }
}
