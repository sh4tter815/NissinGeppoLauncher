package com.example.nissingeppolauncher.ui.components

import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.example.nissingeppolauncher.R
import java.io.File

val LocalLauncherFontFamily = compositionLocalOf<FontFamily> { FontFamily.Default }

val LocalLauncherFontWeight = compositionLocalOf { FontWeight.Light }

fun loadCustomFontFamily(path: String?): FontFamily? {
    if (path.isNullOrBlank()) return null
    return try {
        val file = File(path)
        if (file.exists()) {
            val typeface = android.graphics.Typeface.createFromFile(file)
            FontFamily(typeface)
        } else {
            null
        }
    } catch (_: Exception) {
        null
    }
}

val DenkiChipFontFamily = FontFamily(Font(R.font.denkichip_font))

// 電気チップ以外の同梱フォントはダウンロード式化（L468）で res/font から外した。
// 選択時は FontDownloader が filesDir/downloaded_fonts へ取得し、ここではそのファイルを引く

fun parseFontFamily(fontChoice: String, customPath: String?): FontFamily {
    return when (fontChoice) {
        "denkichip" -> DenkiChipFontFamily
        "receipt", "tsukuhou", "freelicense", "montserratbi", "zenkaku" ->
            DownloadedFontStore.pathFor(fontChoice)?.let { loadCustomFontFamily(it) } ?: FontFamily.Default
        "custom" -> loadCustomFontFamily(customPath) ?: FontFamily.Default
        else -> {
            if (!customPath.isNullOrBlank()) {
                loadCustomFontFamily(customPath) ?: FontFamily.Default
            } else {
                FontFamily.Default
            }
        }
    }
}

fun parseFontWeight(index: Int): FontWeight {
    return when (index) {
        0 -> FontWeight.Light
        1 -> FontWeight.Normal
        2 -> FontWeight.Medium
        3 -> FontWeight.Bold
        else -> FontWeight.Light
    }
}
