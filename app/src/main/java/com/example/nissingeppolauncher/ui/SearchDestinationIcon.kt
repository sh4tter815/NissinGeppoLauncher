package com.example.nissingeppolauncher.ui

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.nissingeppolauncher.ui.components.LucideIcon
import com.example.nissingeppolauncher.ui.components.LucideSearch

/** 検索の行き先パネルの各行の左に出すアイコン。外部サービスは assets/favicons に同梱したファビコン、このデバイス内は虫眼鏡グリフ（L475: 音楽アプリから移植） */
@Composable
fun SearchDestinationIcon(kind: String) {
    val context = LocalContext.current
    val bitmap = remember(kind) {
        if (kind == "local") null else try {
            context.assets.open("favicons/$kind.png").use { BitmapFactory.decodeStream(it) }
        } catch (e: Exception) { null }
    }
    if (bitmap != null) {
        Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = null,
            // ニコニコのファビコンは濃いグレーの単色で暗い背景だと見えないため、白く染めて表示する
            colorFilter = if (kind == "niconico") ColorFilter.tint(Color.White) else null,
            modifier = Modifier.size(20.dp).clip(RoundedCornerShape(4.dp))
        )
    } else {
        LucideIcon(LucideSearch, 20.dp, Color.White.copy(alpha = 0.9f))
    }
}
