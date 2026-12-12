package com.arrowpuzzle.offline.data

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import com.arrowpuzzle.offline.BuildConfig
import com.arrowpuzzle.offline.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

data class StableUpdateInfo(
    val versionName: String,
    val tagName: String,
    val releaseNotes: String,
    val apkDownloadUrl: String,
    val apkSizeBytes: Long,
    val htmlUrl: String
)

sealed class UpdateCheckResult {
    data class UpdateAvailable(val info: StableUpdateInfo) : UpdateCheckResult()
    data class UpToDate(val currentVersion: String) : UpdateCheckResult()
    data class Error(val message: String) : UpdateCheckResult()
}

data class DeveloperAppItem(
    val name: String,
    val description: String,
    val downloadUrl: String,
    val fallbackIconRes: Int? = null,
    val remoteIconBitmap: Bitmap? = null
)

object GitHubService {

    const val DEVELOPER_NAME = "Muhammad Marowan"
    const val DEVELOPER_HANDLE = "@muhammadmarowan"
    const val DEVELOPER_PROFILE_URL = "https://github.com/muhammadmarowan"
    const val CURRENT_REPO_NAME = "arrow-puzzle-offline"
    const val CURRENT_REPO_URL = "https://github.com/muhammadmarowan/arrow-puzzle-offline"
    private const val RELEASES_API = "https://api.github.com/repos/muhammadmarowan/arrow-puzzle-offline/releases"
    private const val USER_REPOS_API = "https://api.github.com/users/muhammadmarowan/repos?sort=updated&per_page=30"
    private const val AVATAR_URL = "https://avatars.githubusercontent.com/u/214385167?v=4"

    /**
     * Checks GitHub Releases strictly for published STABLE releases only.
     * Any draft or prerelease (`prerelease == true`) is completely ignored.
     */
    suspend fun checkForStableUpdate(
        currentVersion: String = BuildConfig.VERSION_NAME
    ): UpdateCheckResult = withContext(Dispatchers.IO) {
        runCatching {
            val body = httpGetString(RELEASES_API)
            val arr = JSONArray(body)

            var newestStable: StableUpdateInfo? = null
            var newestSemver: List<Int> = parseVersion(currentVersion)

            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val isDraft = obj.optBoolean("draft", false)
                val isPrerelease = obj.optBoolean("prerelease", false)
                // Strictly ignore drafts and prereleases!
                if (isDraft || isPrerelease) continue

                val tagName = obj.optString("tag_name", "").trim()
                if (tagName.isEmpty()) continue
                val cleanVer = tagName.removePrefix("v").removePrefix("V")
                val candidateSemver = parseVersion(cleanVer)

                if (compareVersions(candidateSemver, newestSemver) > 0) {
                    val assets = obj.optJSONArray("assets") ?: JSONArray()
                    var apkUrl: String? = null
                    var apkSize = 0L
                    for (a in 0 until assets.length()) {
                        val asset = assets.getJSONObject(a)
                        val name = asset.optString("name", "")
                        if (name.endsWith(".apk", ignoreCase = true)) {
                            apkUrl = asset.optString("browser_download_url", "")
                            apkSize = asset.optLong("size", 0L)
                            break
                        }
                    }
                    if (!apkUrl.isNullOrBlank()) {
                        newestSemver = candidateSemver
                        newestStable = StableUpdateInfo(
                            versionName = cleanVer,
                            tagName = tagName,
                            releaseNotes = obj.optString("body", "").trim(),
                            apkDownloadUrl = apkUrl,
                            apkSizeBytes = apkSize,
                            htmlUrl = obj.optString("html_url", CURRENT_REPO_URL)
                        )
                    }
                }
            }

            if (newestStable != null) {
                UpdateCheckResult.UpdateAvailable(newestStable)
            } else {
                UpdateCheckResult.UpToDate(currentVersion)
            }
        }.getOrElse {
            UpdateCheckResult.Error("Could not reach GitHub. Check your internet connection and try again.")
        }
    }

    /**
     * Downloads the release APK into cacheDir/updates and triggers the Android Package Installer.
     */
    suspend fun downloadUpdateApk(
        context: Context,
        info: StableUpdateInfo,
        onProgress: (Float) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val updatesDir = File(context.cacheDir, "updates").apply { mkdirs() }
            val outFile = File(updatesDir, "ArrowPuzzle-${info.versionName}.apk")
            if (outFile.exists()) outFile.delete()

            val conn = (URL(info.apkDownloadUrl).openConnection() as HttpURLConnection).apply {
                connectTimeout = 15_000
                readTimeout = 30_000
                instanceFollowRedirects = true
                setRequestProperty("User-Agent", "ArrowPuzzle-Android-Updater")
            }
            conn.connect()
            if (conn.responseCode !in 200..299) {
                error("Download failed with HTTP ${conn.responseCode}")
            }

            val total = conn.contentLengthLong.takeIf { it > 0 } ?: info.apkSizeBytes
            conn.inputStream.use { input ->
                FileOutputStream(outFile).use { output ->
                    val buffer = ByteArray(16 * 1024)
                    var downloaded = 0L
                    while (true) {
                        val read = input.read(buffer)
                        if (read <= 0) break
                        output.write(buffer, 0, read)
                        downloaded += read
                        if (total > 0) {
                            onProgress((downloaded.toFloat() / total.toFloat()).coerceIn(0f, 1f))
                        }
                    }
                    output.flush()
                }
            }
            onProgress(1f)
            outFile
        }
    }

    fun installDownloadedApk(context: Context, apkFile: File) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !context.packageManager.canRequestPackageInstalls()) {
            val permIntent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(permIntent)
            return
        }

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            apkFile
        )
        val installIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(installIntent)
    }

    fun defaultOfflineDeveloperApps(): List<DeveloperAppItem> = listOf(
        DeveloperAppItem(
            name = "FedoraTube",
            description = "A fast, elegant, and distraction-free YouTube client for Android",
            downloadUrl = "https://github.com/muhammadmarowan/FedoraTube/releases",
            fallbackIconRes = R.drawable.ic_fedoratube
        )
    )

    suspend fun fetchDeveloperAvatar(): Bitmap? = withContext(Dispatchers.IO) {
        fetchBitmap(AVATAR_URL)
    }

    /**
     * Dynamically fetches all public non-fork apps from the developer's GitHub account
     * (excluding this game), resolving each app's icon and Releases download page.
     */
    suspend fun fetchDeveloperApps(): List<DeveloperAppItem> = withContext(Dispatchers.IO) {
        runCatching {
            val raw = httpGetString(USER_REPOS_API)
            val arr = JSONArray(raw)
            val list = ArrayList<DeveloperAppItem>()
            for (i in 0 until arr.length()) {
                val repo = arr.getJSONObject(i)
                if (repo.optBoolean("fork", false)) continue
                val name = repo.optString("name", "")
                if (name.isBlank() || name.equals(CURRENT_REPO_NAME, ignoreCase = true)) continue

                val desc = repo.optString("description", "").takeIf { it.isNotBlank() && it != "null" }
                    ?: "Open-source application by $DEVELOPER_NAME"
                val htmlUrl = repo.optString("html_url", "$DEVELOPER_PROFILE_URL/$name")
                val branch = repo.optString("default_branch", "main")
                val downloadUrl = "$htmlUrl/releases"

                val fallbackRes = if (name.equals("FedoraTube", ignoreCase = true)) {
                    R.drawable.ic_fedoratube
                } else null

                val remoteIcon = if (fallbackRes == null) {
                    probeRepoIcon(name, branch)
                } else null

                list.add(
                    DeveloperAppItem(
                        name = name,
                        description = desc,
                        downloadUrl = downloadUrl,
                        fallbackIconRes = fallbackRes,
                        remoteIconBitmap = remoteIcon
                    )
                )
            }
            if (list.isNotEmpty()) list else defaultOfflineDeveloperApps()
        }.getOrElse {
            defaultOfflineDeveloperApps()
        }
    }

    private fun probeRepoIcon(repoName: String, branch: String): Bitmap? {
        val candidates = listOf(
            "https://raw.githubusercontent.com/muhammadmarowan/$repoName/$branch/Assets/logo.png",
            "https://raw.githubusercontent.com/muhammadmarowan/$repoName/$branch/app/src/main/res/drawable-nodpi/ic_app_logo.png",
            "https://raw.githubusercontent.com/muhammadmarowan/$repoName/$branch/app/src/main/res/mipmap-xxhdpi/ic_launcher.png",
            "https://raw.githubusercontent.com/muhammadmarowan/$repoName/$branch/icon.png"
        )
        for (url in candidates) {
            val bmp = fetchBitmap(url)
            if (bmp != null) return bmp
        }
        return null
    }

    private fun fetchBitmap(urlString: String): Bitmap? = runCatching {
        val conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
            connectTimeout = 8_000
            readTimeout = 8_000
            instanceFollowRedirects = true
            setRequestProperty("User-Agent", "ArrowPuzzle-Android")
        }
        conn.connect()
        if (conn.responseCode in 200..299) {
            conn.inputStream.use { BitmapFactory.decodeStream(it) }
        } else null
    }.getOrNull()

    private fun httpGetString(urlString: String): String {
        val conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 10_000
            readTimeout = 12_000
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("User-Agent", "ArrowPuzzle-Android")
        }
        conn.connect()
        if (conn.responseCode !in 200..299) {
            error("HTTP ${conn.responseCode}")
        }
        return conn.inputStream.bufferedReader().use { it.readText() }
    }

    internal fun parseVersion(version: String): List<Int> {
        return version
            .trim()
            .removePrefix("v")
            .removePrefix("V")
            .substringBefore("-")
            .split(".")
            .map { it.toIntOrNull() ?: 0 }
    }

    internal fun compareVersions(a: List<Int>, b: List<Int>): Int {
        val maxLen = maxOf(a.size, b.size)
        for (i in 0 until maxLen) {
            val va = a.getOrElse(i) { 0 }
            val vb = b.getOrElse(i) { 0 }
            if (va != vb) return va.compareTo(vb)
        }
        return 0
    }
}
