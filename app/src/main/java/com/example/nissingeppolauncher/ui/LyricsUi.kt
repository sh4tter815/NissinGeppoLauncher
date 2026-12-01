package com.example.nissingeppolauncher.ui

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.material3.LocalTextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nissingeppolauncher.data.LyricLine
import com.example.nissingeppolauncher.ui.components.dopaRainbowColor

// 歌詞まわりの表示部品を集めるファイル。
// 歌詞の取得・解析は LyricsManager、PV表示とブラウズは PvLyricUi、ステータスバー歌詞は LyricsOverlayService が担当。

// 複数行モードの歌詞表示
@Composable
fun LauncherMultiLineLyrics(
    lines: List<LyricLine>,
    positionMs: Long,
    lyricOffsetMs: Long,
    translationEnabled: Boolean,
    translations: List<String>?,
    fontFamily: FontFamily?,
    enFontFamily: FontFamily? = null,
    lyricWeight: FontWeight,
    accentColor: Color,
    screenWidthDp: Float,
    topPaddingDp: Dp,
    dopagaki: Boolean = false,
    inLayoutPart: Boolean = false,
    lineWipe: Boolean = false
) {
    val multiLines = lines
    // ドパガキ中もサイズは通常のまま。今の行にだけ虹色グローをかける
    val curBase = 30f
    val sideBase = 18f
    val curShadow = if (dopagaki) Shadow(color = dopaRainbowColor(seed = 17).copy(alpha = 0.9f), blurRadius = 26f) else Shadow(color = accentColor.copy(alpha = 0.8f), blurRadius = 16f)
    val mPos = positionMs + lyricOffsetMs
    val mRaw = multiLines.indexOfLast { it.timeMs <= mPos }
    val mCur = multiLines.getOrNull(mRaw)
    val mNext = multiLines.getOrNull(mRaw + 1)
    val mInterlude = when {
        mCur == null -> true
        mNext == null -> (mPos - mCur.timeMs) > 8000
        else -> (mNext.timeMs - mCur.timeMs) > 15000 && (mPos - mCur.timeMs) > 5000
    }
    Crossfade(targetState = mRaw, animationSpec = tween(250), label = "multiLyrics") { rawIdx ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = if (inLayoutPart) 0.dp else 28.dp, end = 24.dp, top = if (inLayoutPart) 0.dp else topPaddingDp + 165.dp)
        ) {
            val prevText = multiLines.getOrNull(rawIdx - 1)?.text
            val curText = multiLines.getOrNull(rawIdx)?.text
            val nextText = multiLines.getOrNull(rawIdx + 1)?.text
            if (prevText != null) {
                Text(lyricMixedFontText(prevText, enFontFamily), color = Color.White.copy(alpha = 0.45f), fontSize = sideBase.sp, style = LocalTextStyle.current.copy(fontFamily = fontFamily), modifier = Modifier.padding(start = 0.dp))
                if (translationEnabled) {
                    val trP = translations?.getOrNull(rawIdx - 1)
                    if (!trP.isNullOrBlank()) {
                        Text(trP, color = Color.White.copy(alpha = 0.35f), fontSize = 10.sp, style = LocalTextStyle.current.copy(fontFamily = fontFamily))
                    }
                }
            } else {
                Spacer(Modifier.height(24.dp))
            }
            Spacer(Modifier.height(16.dp))
            val curLineObj = multiLines.getOrNull(rawIdx)
            if (!mInterlude && curLineObj != null) {
                KaraokeLyricText(
                    line = curLineObj,
                    positionMs = positionMs + lyricOffsetMs,
                    sungColor = accentColor,
                    baseColor = Color.White,
                    fontSize = curBase.sp,
                    fontWeight = lyricWeight,
                    fontFamily = fontFamily,
                    enFontFamily = enFontFamily,
                    maxLines = Int.MAX_VALUE,
                    shadow = curShadow,
                    lineWipe = lineWipe,
                    lineEndMs = multiLines.getOrNull(rawIdx + 1)?.timeMs ?: (curLineObj.timeMs + 10000L),
                    modifier = Modifier.padding(start = 28.dp)
                )
            } else {
                Text(
                    text = lyricMixedFontText(if (mInterlude) "♪" else (curText ?: ""), enFontFamily),
                    color = Color.White,
                    fontSize = curBase.sp,
                    fontWeight = lyricWeight,
                    style = LocalTextStyle.current.copy(fontFamily = fontFamily, shadow = curShadow),
                    modifier = Modifier.padding(start = 28.dp)
                )
            }
            if (translationEnabled && !mInterlude) {
                val trC = translations?.getOrNull(rawIdx)
                if (!trC.isNullOrBlank()) {
                    Text(trC, color = Color.White.copy(alpha = 0.75f), fontSize = 12.sp, style = LocalTextStyle.current.copy(fontFamily = fontFamily), modifier = Modifier.padding(start = 28.dp, top = 4.dp))
                }
            }
            Spacer(Modifier.height(16.dp))
            if (nextText != null) {
                Text(lyricMixedFontText(nextText, enFontFamily), color = Color.White.copy(alpha = 0.45f), fontSize = sideBase.sp, style = LocalTextStyle.current.copy(fontFamily = fontFamily), modifier = Modifier.padding(start = 56.dp))
                if (translationEnabled) {
                    val trN = translations?.getOrNull(rawIdx + 1)
                    if (!trN.isNullOrBlank()) {
                        Text(trN, color = Color.White.copy(alpha = 0.35f), fontSize = 10.sp, style = LocalTextStyle.current.copy(fontFamily = fontFamily), modifier = Modifier.padding(start = 56.dp))
                    }
                }
            }
        }
    }
}
