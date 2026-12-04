package com.example.nissingeppolauncher.ui.components

import android.content.Context
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * フォントのダウンロード式化（L468）で使う、ダウンロード済みフォントの置き場と取得処理。
 * 同梱はデフォルト（電気チップ）だけにし、それ以外は選択時に初回だけ
 * リポジトリの downloadable-fonts/ から取得して filesDir/downloaded_fonts に保持する。
 */
object DownloadedFontStore {
    @Volatile
    var fontsDir: File? = null
        private set

    fun init(context: Context) {
        if (fontsDir == null) {
            fontsDir = File(context.filesDir, "downloaded_fonts")
        }
    }

    fun pathFor(key: String): String? {
        val dir = fontsDir ?: return null
        val name = FontDownloadSpec.fileNameFor(key) ?: return null
        val f = File(dir, name)
        return if (f.exists()) f.absolutePath else null
    }
}

object FontDownloadSpec {
    private val FILES = mapOf(
        "receipt" to "receipt_font.ttf",
        "tsukuhou" to "tsukuhou_font.ttf",
        "freelicense" to "free_license.ttf",
        "montserratbi" to "montserrat_bold_italic.ttf",
        "zenkaku" to "zenkaku_medium.ttf"
    )

    fun fileNameFor(key: String): String? = FILES[key]
    fun isDownloadable(key: String): Boolean = FILES.containsKey(key)
}

object FontDownloader {
    private const val BASE_URL = "https://raw.githubusercontent.com/sh4tter815/NissinGeppoLauncher/master/downloadable-fonts/"

    fun isDownloaded(context: Context, key: String): Boolean {
        val name = FontDownloadSpec.fileNameFor(key) ?: return false
        return File(context.filesDir, "downloaded_fonts/$name").exists()
    }

    suspend fun download(context: Context, key: String): Boolean = withContext(Dispatchers.IO) {
        val name = FontDownloadSpec.fileNameFor(key) ?: return@withContext false
        try {
            val dir = File(context.filesDir, "downloaded_fonts")
            dir.mkdirs()
            val dest = File(dir, name)
            if (dest.exists()) return@withContext true
            val tmp = File(dir, "$name.tmp")
            val conn = URL(BASE_URL + name).openConnection() as HttpURLConnection
            conn.connectTimeout = 15000
            conn.readTimeout = 30000
            conn.instanceFollowRedirects = true
            conn.inputStream.use { input ->
                tmp.outputStream().use { output -> input.copyTo(output) }
            }
            conn.disconnect()
            if (tmp.length() <= 0L) {
                tmp.delete()
                return@withContext false
            }
            if (!tmp.renameTo(dest)) {
                tmp.copyTo(dest, overwrite = true)
                tmp.delete()
            }
            true
        } catch (e: Exception) {
            false
        }
    }
}
