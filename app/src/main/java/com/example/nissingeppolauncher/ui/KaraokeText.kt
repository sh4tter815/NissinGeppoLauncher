package com.example.nissingeppolauncher.ui

// 時計ウィジェットが使うカラオケ表示部品（旧 PvLyricUi から分離）。
// ランチャーの歌詞機能は廃止したが、時計の karaokeLine 引数が参照するためこの2つだけ残す。

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.nissingeppolauncher.data.LyricLine
import com.example.nissingeppolauncher.ui.components.*
import kotlin.math.*
import androidx.compose.foundation.layout.Box

fun lyricMixedFontText(text: String, enFontFamily: FontFamily?): androidx.compose.ui.text.AnnotatedString {
    if (enFontFamily == null) return androidx.compose.ui.text.AnnotatedString(text)
    // 半角／全角のランに分ける
    val runs = mutableListOf<Triple<Int, Int, Boolean>>()
    var i = 0
    while (i < text.length) {
        val ascii = text[i] in ' '..'~'
        var j = i
        while (j < text.length && (text[j] in ' '..'~') == ascii) j++
        runs.add(Triple(i, j, ascii))
        i = j
    }
    // 英字・数字を含むランだけを「英語」として英語フォントにする
    val useEn = BooleanArray(runs.size)
    for (k in runs.indices) {
        val (s, e, ascii) = runs[k]
        if (!ascii) continue
        if (text.substring(s, e).any { it in 'a'..'z' || it in 'A'..'Z' || it in '0'..'9' }) useEn[k] = true
    }
    // 記号だけのランは直前のランの扱いに合わせる（先頭にある場合は直後を見る）
    for (k in runs.indices) {
        if (!runs[k].third || useEn[k]) continue
        useEn[k] = if (k > 0) useEn[k - 1] else (if (runs.size > 1) useEn[k + 1] else false)
    }
    // 1文字だけのランは、日本語を含む行では日本語の流れの一部として日本語フォントにする（「電ポルP」の P など）。
    // 行全体が半角だけ（英詞のみ）の場合は英字フォントのままにする
    val hasNonAscii = text.any { it !in ' '..'~' }
    for (k in runs.indices) {
        val (s, e, _) = runs[k]
        if (e - s == 1 && hasNonAscii) useEn[k] = false
    }
    return buildAnnotatedString {
        for (k in runs.indices) {
            val (s, e, _) = runs[k]
            if (useEn[k]) {
                withStyle(SpanStyle(fontFamily = enFontFamily)) { append(text.substring(s, e)) }
            } else {
                append(text.substring(s, e))
            }
        }
    }
}

@Composable
fun KaraokeLyricText(
    line: LyricLine,
    positionMs: Long,
    sungColor: Color,
    baseColor: Color,
    fontSize: androidx.compose.ui.unit.TextUnit,
    fontWeight: FontWeight = FontWeight.Normal,
    fontFamily: FontFamily? = null,
    enFontFamily: FontFamily? = null,
    letterSpacing: androidx.compose.ui.unit.TextUnit = androidx.compose.ui.unit.TextUnit.Unspecified,
    maxLines: Int = 1,
    textAlign: TextAlign = TextAlign.Start,
    shadow: Shadow? = null,
    sungUnderlay: Boolean = false,
    underlayHaloDp: Float = 0.75f,
    modifier: Modifier = Modifier
) {
    if (line.words.isEmpty()) {
        // 行同期: ワイプはできないので行全体を歌唱色で塗る。カラオケ風（白い下敷き）がONなら白枠も付ける
        Box(modifier = modifier) {
            if (sungUnderlay) {
                val halo = underlayHaloDp.dp
                val haloOffsets = listOf(
                    -halo to 0.dp, halo to 0.dp, 0.dp to -halo, 0.dp to halo,
                    -halo to -halo, halo to -halo, -halo to halo, halo to halo
                )
                for ((ox, oy) in haloOffsets) {
                    Text(
                        text = lyricMixedFontText(line.text, enFontFamily),
                        color = Color.White.copy(alpha = 0.95f),
                        fontSize = fontSize,
                        fontWeight = fontWeight,
                        letterSpacing = letterSpacing,
                        textAlign = textAlign,
                        maxLines = maxLines,
                        overflow = if (maxLines == 1) TextOverflow.Ellipsis else TextOverflow.Clip,
                        style = LocalTextStyle.current.copy(fontFamily = fontFamily),
                        modifier = Modifier.offset(x = ox, y = oy)
                    )
                }
            }
            Text(
                text = lyricMixedFontText(line.text, enFontFamily),
                color = sungColor,
                fontSize = fontSize,
                fontWeight = fontWeight,
                letterSpacing = letterSpacing,
                textAlign = textAlign,
                maxLines = maxLines,
                overflow = if (maxLines == 1) TextOverflow.Ellipsis else TextOverflow.Clip,
                style = LocalTextStyle.current.copy(fontFamily = fontFamily, shadow = shadow)
            )
        }
        return
    }
    // 文字ごとの開始・終了時刻（セグメントの中は均等割りで補間する）
    val timings = remember(line) {
        val list = mutableListOf<Pair<Long, Long>>()
        for (w in line.words) {
            val n = w.text.length.coerceAtLeast(1)
            val dur = (w.endMs - w.startMs).coerceAtLeast(0L)
            for (i in 0 until n) {
                list.add((w.startMs + dur * i / n) to (w.startMs + dur * (i + 1) / n))
            }
        }
        list
    }
    // 前後が半角でない孤立した1文字の半角は、日本語フォントのままにする
    // （行全体が半角だけ＝英詞のみの行では、1文字の単語も英字フォントにする）
    val lineHasNonAscii = line.text.any { it !in ' '..'~' }
    val enCharFlags = BooleanArray(line.text.length) { idx ->
        if (line.text[idx] !in ' '..'~') false
        else !lineHasNonAscii || (idx > 0 && line.text[idx - 1] in ' '..'~') || (idx < line.text.length - 1 && line.text[idx + 1] in ' '..'~')
    }
    // 位置情報は約0.3秒ごとの更新なので、届いた位置をアンカーにして経過時間で毎フレーム外挿する。
    // 追いかけ方式だと「進む→止まる」の波が出るため、アンカー＋外挿で一定速度に保つ
    var anchorPos by remember(line) { mutableStateOf(positionMs) }
    var anchorWall by remember(line) { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(positionMs, line) {
        anchorPos = positionMs
        anchorWall = System.currentTimeMillis()
    }
    var frameMs by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(line) {
        while (true) {
            withFrameMillis {
                // 外挿した再生位置が前フレームから変わっていない間は状態を書かない（無駄な再描画を止める）
                val now = System.currentTimeMillis()
                val prevDraw = anchorPos + (frameMs - anchorWall).coerceIn(0L, 350L)
                val nextDraw = anchorPos + (now - anchorWall).coerceIn(0L, 350L)
                if (nextDraw != prevDraw) frameMs = now
            }
        }
    }
    // 歌唱済みテキスト（英字フォントだけ span で切り替え、色は Text 側で一括指定）
    val sungAnnotated = buildAnnotatedString {
        var ci = 0
        for (ch in line.text) {
            withStyle(SpanStyle(fontFamily = if (enFontFamily != null && enCharFlags.getOrElse(ci) { false }) enFontFamily else null)) { append(ch) }
            ci++
        }
    }
    var layoutResult by remember { mutableStateOf<androidx.compose.ui.text.TextLayoutResult?>(null) }
    Box(modifier = modifier) {
        // ベース（未歌唱色）
        Text(
            text = lyricMixedFontText(line.text, enFontFamily),
            color = baseColor,
            fontSize = fontSize,
            fontWeight = fontWeight,
            letterSpacing = letterSpacing,
            textAlign = textAlign,
            maxLines = maxLines,
            overflow = if (maxLines == 1) TextOverflow.Ellipsis else TextOverflow.Clip,
            style = LocalTextStyle.current.copy(fontFamily = fontFamily, shadow = shadow)
        )
        // 歌唱済み（カラオケ式ワイプ: 境界のx座標で切り取って重ねる）
        Box(
            modifier = Modifier.drawWithContent {
                val lr = layoutResult ?: return@drawWithContent
                // 歌唱境界（文字単位の小数）: 文字タイミングから補間する
                var boundary = 0f
                val drawPos = anchorPos + (frameMs - anchorWall).coerceIn(0L, 350L)
                for (i in timings.indices) {
                    val st = timings[i].first
                    val en = timings[i].second
                    if (drawPos >= en) {
                        boundary = (i + 1).toFloat()
                    } else if (drawPos > st) {
                        boundary = i + (drawPos - st).toFloat() / (en - st).coerceAtLeast(1L).toFloat()
                        break
                    } else {
                        break
                    }
                }
                if (boundary <= 0f) return@drawWithContent
                val path = androidx.compose.ui.graphics.Path()
                if (boundary >= line.text.length.toFloat()) {
                    path.addRect(androidx.compose.ui.geometry.Rect(0f, 0f, size.width, size.height))
                } else {
                    val bi = boundary.toInt().coerceIn(0, line.text.length - 1)
                    val frac = (boundary - bi).coerceIn(0f, 1f)
                    val cbox = lr.getBoundingBox(bi)
                    val wipeX = cbox.left + cbox.width * frac
                    for (l in 0 until lr.lineCount) {
                        val top = lr.getLineTop(l)
                        val bottom = lr.getLineBottom(l)
                        if (bottom <= cbox.top + 1f) {
                            path.addRect(androidx.compose.ui.geometry.Rect(0f, top, lr.getLineRight(l), bottom))
                        } else if (top < cbox.bottom - 1f) {
                            path.addRect(androidx.compose.ui.geometry.Rect(0f, top, wipeX, bottom))
                            break
                        } else {
                            break
                        }
                    }
                }
                clipPath(path) { this@drawWithContent.drawContent() }
            }
        ) {
            if (sungUnderlay) {
                // 帯ではなく、少し太い白文字を下敷きにする（同じ字形を白で8方向にずらして重ねる）
                val halo = underlayHaloDp.dp
                val haloOffsets = listOf(
                    -halo to 0.dp, halo to 0.dp, 0.dp to -halo, 0.dp to halo,
                    -halo to -halo, halo to -halo, -halo to halo, halo to halo
                )
                for ((ox, oy) in haloOffsets) {
                    Text(
                        text = sungAnnotated,
                        color = Color.White.copy(alpha = 0.95f),
                        fontSize = fontSize,
                        fontWeight = fontWeight,
                        letterSpacing = letterSpacing,
                        textAlign = textAlign,
                        maxLines = maxLines,
                        overflow = if (maxLines == 1) TextOverflow.Ellipsis else TextOverflow.Clip,
                        style = LocalTextStyle.current.copy(fontFamily = fontFamily),
                        modifier = Modifier.offset(x = ox, y = oy)
                    )
                }
            }
            Text(
                text = sungAnnotated,
                color = sungColor,
                fontSize = fontSize,
                fontWeight = fontWeight,
                letterSpacing = letterSpacing,
                textAlign = textAlign,
                maxLines = maxLines,
                overflow = if (maxLines == 1) TextOverflow.Ellipsis else TextOverflow.Clip,
                style = LocalTextStyle.current.copy(fontFamily = fontFamily, shadow = shadow),
                onTextLayout = { layoutResult = it }
            )
        }
    }
}
