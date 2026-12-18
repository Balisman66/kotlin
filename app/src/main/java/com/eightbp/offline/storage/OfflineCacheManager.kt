package com.eightbp.offline.storage

import android.content.Context
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import java.io.File
import java.io.FileInputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.ConcurrentHashMap

class OfflineCacheManager(private val context: Context) {

    private val cacheDir = File(context.filesDir, "pool_offline_cache").apply { mkdirs() }
    private val downloading = ConcurrentHashMap<String, Boolean>()

    fun getCachedResponse(request: WebResourceRequest): WebResourceResponse? {
        val url = request.url.toString()
        val file = urlToFile(url)

        return if (file.exists() && file.length() > 0) {
            val mime = guessMime(url)
            WebResourceResponse(mime, "utf-8", FileInputStream(file))
        } else {
            null
        }
    }

    fun downloadAndCache(url: String) {
        if (downloading[url] == true) return
        downloading[url] = true

        Thread {
            try {
                val connection = URL(url).openConnection() as HttpURLConnection
                connection.connectTimeout = 15000
                connection.readTimeout = 20000
                connection.requestMethod = "GET"
                connection.setRequestProperty("User-Agent", WebViewUtils.USER_AGENT)

                if (connection.responseCode in 200..299) {
                    val file = urlToFile(url)
                    file.parentFile?.mkdirs()
                    connection.inputStream.use { input ->
                        file.outputStream().use { output ->
                            input.copyTo(output)
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                downloading.remove(url)
            }
        }.start()
    }

    private fun urlToFile(url: String): File {
        val safeName = url
            .replace("https://", "")
            .replace("http://", "")
            .replace(Regex("[^a-zA-Z0-9._-]"), "_")
        return File(cacheDir, safeName)
    }

    private fun guessMime(url: String): String {
        return when {
            url.endsWith(".js") -> "application/javascript"
            url.endsWith(".css") -> "text/css"
            url.endsWith(".png") -> "image/png"
            url.endsWith(".jpg") || url.endsWith(".jpeg") -> "image/jpeg"
            url.endsWith(".webp") -> "image/webp"
            url.endsWith(".webm") -> "video/webm"
            url.endsWith(".mp3") -> "audio/mpeg"
            url.endsWith(".json") -> "application/json"
            url.endsWith(".html") || url.endsWith(".htm") -> "text/html"
            else -> "application/octet-stream"
        }
    }

    fun getCacheRoot(): File = cacheDir

    fun clearCache() {
        cacheDir.deleteRecursively()
        cacheDir.mkdirs()
    }
}
