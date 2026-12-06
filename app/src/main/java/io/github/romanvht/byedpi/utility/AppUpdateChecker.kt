package io.github.romanvht.byedpi.utility

import android.content.Context
import android.os.Build
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

/** Checks the project's public GitHub Releases feed and downloads its universal APK. */
object AppUpdateChecker {
    private const val RELEASE_API = "https://api.github.com/repos/WWanderAI/My-startap/releases/latest"
    private const val APK_ASSET = "zapret-mobile-universal.apk"
    private const val MAX_APK_SIZE = 100L * 1024L * 1024L

    data class Update(val version: String, val downloadUrl: String, val releaseUrl: String)

    suspend fun findUpdate(currentVersion: String): Update? = withContext(Dispatchers.IO) {
        val connection = (URL(RELEASE_API).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 12_000
            readTimeout = 12_000
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("User-Agent", "Zapret-Mobile-Android")
        }
        try {
            if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                error("Release feed returned HTTP ${connection.responseCode}")
            }
            val release = connection.inputStream.bufferedReader().use { JSONObject(it.readText()) }
            if (release.optBoolean("draft", true) || release.optBoolean("prerelease", true)) return@withContext null
            val version = release.optString("tag_name").removePrefix("v")
            if (!isNewerVersion(version, currentVersion)) return@withContext null

            val assets = release.optJSONArray("assets") ?: return@withContext null
            val apk = (0 until assets.length())
                .map { assets.getJSONObject(it) }
                .firstOrNull { it.optString("name") == APK_ASSET }
                ?: error("Latest release does not contain the universal APK")
            val size = apk.optLong("size", 0L)
            val url = apk.optString("browser_download_url")
            if (size <= 0L || size > MAX_APK_SIZE || !url.startsWith("https://github.com/")) {
                error("Latest release APK metadata is invalid")
            }

            Update(version, url, release.optString("html_url"))
        } finally {
            connection.disconnect()
        }
    }

    suspend fun download(context: Context, update: Update): File = withContext(Dispatchers.IO) {
        val target = File(context.cacheDir, "zapret-mobile-update.apk")
        val connection = (URL(update.downloadUrl).openConnection() as HttpURLConnection).apply {
            instanceFollowRedirects = true
            connectTimeout = 15_000
            readTimeout = 30_000
            setRequestProperty("User-Agent", "Zapret-Mobile-Android")
        }
        try {
            if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                error("APK download failed: HTTP ${connection.responseCode}")
            }
            val length = connection.contentLength.toLong()
            if (length > MAX_APK_SIZE) error("APK is too large")
            connection.inputStream.use { input ->
                target.outputStream().use { output ->
                    val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                    var total = 0L
                    while (true) {
                        val count = input.read(buffer)
                        if (count < 0) break
                        total += count
                        if (total > MAX_APK_SIZE) error("APK is too large")
                        output.write(buffer, 0, count)
                    }
                }
            }
        } finally {
            connection.disconnect()
        }

        val info = context.packageManager.getPackageArchiveInfo(target.absolutePath, 0)
            ?: run { target.delete(); error("Downloaded file is not a valid APK") }
        val versionCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            info.longVersionCode
        } else {
            @Suppress("DEPRECATION")
            info.versionCode.toLong()
        }
        if (info.packageName != context.packageName || versionCode <= currentVersionCode(context)) {
            target.delete()
            error("APK package or version does not match this app")
        }
        target
    }

    private fun currentVersionCode(context: Context): Long {
        val info = context.packageManager.getPackageInfo(context.packageName, 0)
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) info.longVersionCode else {
            @Suppress("DEPRECATION")
            info.versionCode.toLong()
        }
    }

    private fun isNewerVersion(candidate: String, current: String): Boolean {
        fun parts(value: String): List<Int>? {
            val clean = value.substringBefore('-').substringBefore('+')
            if (!clean.matches(Regex("\\d+(\\.\\d+){1,3}"))) return null
            return clean.split('.').map { it.toIntOrNull() ?: return null }
        }
        val next = parts(candidate) ?: return false
        val installed = parts(current) ?: return false
        val maxSize = maxOf(next.size, installed.size)
        for (index in 0 until maxSize) {
            val left = next.getOrElse(index) { 0 }
            val right = installed.getOrElse(index) { 0 }
            if (left != right) return left > right
        }
        return false
    }
}
