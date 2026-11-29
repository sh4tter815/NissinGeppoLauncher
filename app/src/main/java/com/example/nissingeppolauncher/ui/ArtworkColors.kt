package com.example.nissingeppolauncher.ui

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import androidx.compose.foundation.border
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.changedToUp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.TransformOrigin
import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import android.view.HapticFeedbackConstants
import androidx.compose.ui.platform.LocalView
import androidx.compose.foundation.background
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.nissingeppolauncher.data.AppInfo
import com.example.nissingeppolauncher.data.AppRepository
import com.example.nissingeppolauncher.data.LyricLine
import com.example.nissingeppolauncher.data.UpdateChecker
import com.example.nissingeppolauncher.data.LyricsManager
import com.example.nissingeppolauncher.data.WidgetPlacement
import com.example.nissingeppolauncher.service.LauncherMediaListenerService
import com.example.nissingeppolauncher.ui.components.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.math.*

// アートワークからの色抽出と、配色ヘルパー一式。

fun contrastRatio(a: Color, b: Color): Float {
    fun luminance(c: Color): Float {
        fun lin(v: Float): Float = if (v <= 0.03928f) v / 12.92f else ((v + 0.055f) / 1.055f).pow(2.4f)
        return 0.2126f * lin(c.red) + 0.7152f * lin(c.green) + 0.0722f * lin(c.blue)
    }
    val l1 = luminance(a)
    val l2 = luminance(b)
    return (max(l1, l2) + 0.05f) / (min(l1, l2) + 0.05f)
}

/** 無彩色画像用: 元の色味を保ったまま、明度だけを指定値にしたグレー階調を作る */
fun grayToneOf(color: Color, value: Float): Color {
    val hsv = FloatArray(3)
    android.graphics.Color.RGBToHSV(
        (color.red * 255f).toInt().coerceIn(0, 255),
        (color.green * 255f).toInt().coerceIn(0, 255),
        (color.blue * 255f).toInt().coerceIn(0, 255),
        hsv
    )
    hsv[2] = value
    val c = android.graphics.Color.HSVToColor(hsv)
    return Color(
        red = android.graphics.Color.red(c),
        green = android.graphics.Color.green(c),
        blue = android.graphics.Color.blue(c)
    )
}

/** サブ色が一次色と似すぎている場合に、色相を補色寄り（+150度）へ逃がして区別できる色にする。
 *  無彩色同士は色相が意味を持たないため対象外（明度差で区別する） */
fun ensureSubDistinct(accent: Color, sub: Color): Color {
    val a = FloatArray(3)
    val s = FloatArray(3)
    android.graphics.Color.RGBToHSV(
        (accent.red * 255f).toInt().coerceIn(0, 255),
        (accent.green * 255f).toInt().coerceIn(0, 255),
        (accent.blue * 255f).toInt().coerceIn(0, 255),
        a
    )
    android.graphics.Color.RGBToHSV(
        (sub.red * 255f).toInt().coerceIn(0, 255),
        (sub.green * 255f).toInt().coerceIn(0, 255),
        (sub.blue * 255f).toInt().coerceIn(0, 255),
        s
    )
    if (a[1] < 0.08f || s[1] < 0.08f) return sub
    val hueDist = kotlin.math.min(kotlin.math.abs(a[0] - s[0]), 360f - kotlin.math.abs(a[0] - s[0]))
    val tooSimilar = hueDist < 50f || (hueDist < 90f && kotlin.math.abs(a[1] - s[1]) < 0.15f && kotlin.math.abs(a[2] - s[2]) < 0.15f)
    if (!tooSimilar) return sub
    s[0] = (a[0] + 150f) % 360f
    val c = android.graphics.Color.HSVToColor(s)
    return Color(
        red = android.graphics.Color.red(c),
        green = android.graphics.Color.green(c),
        blue = android.graphics.Color.blue(c)
    )
}

/** 色相だけを回した色を返す（サブ色のフォールバック生成用） */
fun rotateHueColor(color: Color, hueDelta: Float): Color {
    val hsv = FloatArray(3)
    android.graphics.Color.RGBToHSV(
        (color.red * 255f).toInt().coerceIn(0, 255),
        (color.green * 255f).toInt().coerceIn(0, 255),
        (color.blue * 255f).toInt().coerceIn(0, 255),
        hsv
    )
    hsv[0] = (hsv[0] + hueDelta + 360f) % 360f
    val c = android.graphics.Color.HSVToColor(hsv)
    return Color(
        red = android.graphics.Color.red(c),
        green = android.graphics.Color.green(c),
        blue = android.graphics.Color.blue(c)
    )
}

/** 同じ色相・彩度のまま、明度だけを下限まで上げる（白へ混ぜると彩度が落ちるため HSV で持ち上げる） */
fun raiseBrightnessKeepingHue(color: Color, minValue: Float): Color {
    val hsv = FloatArray(3)
    android.graphics.Color.RGBToHSV(
        (color.red * 255f).toInt().coerceIn(0, 255),
        (color.green * 255f).toInt().coerceIn(0, 255),
        (color.blue * 255f).toInt().coerceIn(0, 255),
        hsv
    )
    if (hsv[2] >= minValue) return color
    hsv[2] = minValue
    val c = android.graphics.Color.HSVToColor(hsv)
    return Color(
        red = android.graphics.Color.red(c),
        green = android.graphics.Color.green(c),
        blue = android.graphics.Color.blue(c)
    )
}

/** 同じ色相・彩度のまま明度を少しだけ上げる（コントラスト調整のステップ用） */
fun brightenStepKeepingHue(color: Color): Color {
    val hsv = FloatArray(3)
    android.graphics.Color.RGBToHSV(
        (color.red * 255f).toInt().coerceIn(0, 255),
        (color.green * 255f).toInt().coerceIn(0, 255),
        (color.blue * 255f).toInt().coerceIn(0, 255),
        hsv
    )
    hsv[2] = (hsv[2] + 0.07f).coerceAtMost(1f)
    val c = android.graphics.Color.HSVToColor(hsv)
    return Color(
        red = android.graphics.Color.red(c),
        green = android.graphics.Color.green(c),
        blue = android.graphics.Color.blue(c)
    )
}

/** アクセント用に彩度と明度を保証する: 黒・白・灰に寄った色は色味のある範囲へ寄せる。
 *  ほぼ無彩色（彩度0.08未満）の場合は色相が定まらないためそのまま返す */
fun vividAccentColor(color: Color): Color {
    val hsv = FloatArray(3)
    android.graphics.Color.RGBToHSV(
        (color.red * 255f).toInt().coerceIn(0, 255),
        (color.green * 255f).toInt().coerceIn(0, 255),
        (color.blue * 255f).toInt().coerceIn(0, 255),
        hsv
    )
    if (hsv[1] < 0.08f) return color
    hsv[1] = maxOf(hsv[1], 0.38f)
    hsv[2] = hsv[2].coerceIn(0.62f, 0.95f)
    val c = android.graphics.Color.HSVToColor(hsv)
    return Color(
        red = android.graphics.Color.red(c),
        green = android.graphics.Color.green(c),
        blue = android.graphics.Color.blue(c)
    )
}

/** アートワーク／壁紙から抽出したパレット（一次色・サブ・第3色・背景） */
data class ArtworkPalette(val primary: Color, val secondary: Color, val third: Color, val background: Color)

/** 2色の色相距離（0〜180度） */
fun hueDistanceOf(a: Color, b: Color): Float {
    val ha = FloatArray(3)
    val hb = FloatArray(3)
    android.graphics.Color.RGBToHSV((a.red * 255f).toInt().coerceIn(0, 255), (a.green * 255f).toInt().coerceIn(0, 255), (a.blue * 255f).toInt().coerceIn(0, 255), ha)
    android.graphics.Color.RGBToHSV((b.red * 255f).toInt().coerceIn(0, 255), (b.green * 255f).toInt().coerceIn(0, 255), (b.blue * 255f).toInt().coerceIn(0, 255), hb)
    val d = kotlin.math.abs(ha[0] - hb[0])
    return kotlin.math.min(d, 360f - d)
}

/** 再生中セッションのアートワークを定期取得する（Main の巨大なラムダから切り出したもの） */

fun extractArtworkColors(bitmap: Bitmap): ArtworkPalette {
    val size = 48
    val scaled = if (bitmap.width == size && bitmap.height == size) bitmap
        else Bitmap.createScaledBitmap(bitmap, size, size, true)
    val bucketCount = 12
    val counts = IntArray(bucketCount)
    val satSums = FloatArray(bucketCount)
    val rSums = LongArray(bucketCount)
    val gSums = LongArray(bucketCount)
    val bSums = LongArray(bucketCount)
    val hsv = FloatArray(3)
    var darkCount = 0
    var darkR = 0L; var darkG = 0L; var darkB = 0L
    var totalR = 0L; var totalG = 0L; var totalB = 0L
    val totalPx = size * size
    for (y in 0 until size) {
        for (x in 0 until size) {
            val px = scaled.getPixel(x, y)
            val r = android.graphics.Color.red(px)
            val g = android.graphics.Color.green(px)
            val b = android.graphics.Color.blue(px)
            totalR += r; totalG += g; totalB += b
            android.graphics.Color.RGBToHSV(r, g, b, hsv)
            if (hsv[1] > 0.22f && hsv[2] > 0.22f) {
                val bucket = (hsv[0] / 30f).toInt().coerceIn(0, bucketCount - 1)
                counts[bucket]++
                satSums[bucket] += hsv[1]
                rSums[bucket] += r; gSums[bucket] += g; bSums[bucket] += b
            }
            val lum = (0.299f * r + 0.587f * g + 0.114f * b) / 255f
            if (lum < 0.35f) {
                darkCount++; darkR += r; darkG += g; darkB += b
            }
        }
    }
    if (scaled !== bitmap) scaled.recycle()

    var bestBucket = -1
    var bestScore = -1f
    for (i in 0 until bucketCount) {
        if (counts[i] == 0) continue
        val score = counts[i] * (satSums[i] / counts[i])
        if (score > bestScore) {
            bestScore = score
            bestBucket = i
        }
    }
    if (bestBucket < 0) {
        // 救済パス: 白基調で色の要素が細いアートワークは、48pxへの縮小で色が薄まって消えてしまう。
        // 元画像を縮小せず等間隔にサンプリングして、もう一度だけバケット集計する
        // （bestBucket < 0 のとき集計配列は全て 0 なので、そのまま追記できる）
        val stepPx = maxOf(1, minOf(bitmap.width, bitmap.height) / 160)
        var sy = 0
        while (sy < bitmap.height) {
            var sx = 0
            while (sx < bitmap.width) {
                val px = bitmap.getPixel(sx, sy)
                val r = android.graphics.Color.red(px)
                val g = android.graphics.Color.green(px)
                val b = android.graphics.Color.blue(px)
                android.graphics.Color.RGBToHSV(r, g, b, hsv)
                if (hsv[1] > 0.22f && hsv[2] > 0.22f) {
                    val bucket = (hsv[0] / 30f).toInt().coerceIn(0, bucketCount - 1)
                    counts[bucket]++
                    satSums[bucket] += hsv[1]
                    rSums[bucket] += r
                    gSums[bucket] += g
                    bSums[bucket] += b
                }
                sx += stepPx
            }
            sy += stepPx
        }
        for (i in 0 until bucketCount) {
            if (counts[i] == 0) continue
            val score = counts[i] * (satSums[i] / counts[i])
            if (score > bestScore) {
                bestScore = score
                bestBucket = i
            }
        }
    }
    var accent = if (bestBucket >= 0) {
        Color(
            red = (rSums[bestBucket] / counts[bestBucket]).toInt(),
            green = (gSums[bestBucket] / counts[bestBucket]).toInt(),
            blue = (bSums[bestBucket] / counts[bestBucket]).toInt()
        )
    } else {
        // 無彩色寄りのアートワークでは全体の平均色を使う
        Color(
            red = (totalR / totalPx).toInt(),
            green = (totalG / totalPx).toInt(),
            blue = (totalB / totalPx).toInt()
        )
    }
    // 暗すぎるアクセントは、白へ混ぜずに同じ色相・彩度のまま明度だけを上げて視認性を確保する
    val accentLum = 0.299f * accent.red + 0.587f * accent.green + 0.114f * accent.blue
    if (accentLum < 0.22f) {
        accent = raiseBrightnessKeepingHue(accent, 0.65f)
    }

    accent = vividAccentColor(accent)

    // サブカラー: 一次色と色相が離れた（60度以上）バケットのうち最も強いもの。
    // 候補が弱い・無い場合は一次色の色相を40度回して作る
    var secondary = accent
    var third = accent
    var subBucket = -1
    if (bestBucket >= 0) {
        var subScore = -1f
        for (i in 0 until bucketCount) {
            if (counts[i] == 0) continue
            val dist = kotlin.math.min(kotlin.math.abs(i - bestBucket), bucketCount - kotlin.math.abs(i - bestBucket))
            if (dist < 2) continue
            val score = counts[i] * (satSums[i] / counts[i])
            if (score > subScore) { subScore = score; subBucket = i }
        }
        secondary = if (subBucket >= 0 && subScore > bestScore * 0.18f) {
            Color(
                red = (rSums[subBucket] / counts[subBucket]).toInt(),
                green = (gSums[subBucket] / counts[subBucket]).toInt(),
                blue = (bSums[subBucket] / counts[subBucket]).toInt()
            )
        } else {
            rotateHueColor(accent, 40f)
        }
        val subLum = 0.299f * secondary.red + 0.587f * secondary.green + 0.114f * secondary.blue
        if (subLum < 0.22f) {
            secondary = raiseBrightnessKeepingHue(secondary, 0.65f)
        }
        // 第3色（装飾専用）: 一次色・サブの両方から色相が離れたバケットのうち最も強いもの。
        // 無ければトライアド（120度/240度）のうちサブから遠い方で作る
        var thirdBucket = -1
        var thirdScore = -1f
        for (i in 0 until bucketCount) {
            if (counts[i] == 0) continue
            val dAcc = kotlin.math.min(kotlin.math.abs(i - bestBucket), bucketCount - kotlin.math.abs(i - bestBucket))
            if (dAcc < 2) continue
            if (subBucket >= 0) {
                val dSub = kotlin.math.min(kotlin.math.abs(i - subBucket), bucketCount - kotlin.math.abs(i - subBucket))
                if (dSub < 2) continue
            }
            val score = counts[i] * (satSums[i] / counts[i])
            if (score > thirdScore) { thirdScore = score; thirdBucket = i }
        }
        third = if (thirdBucket >= 0 && thirdScore > bestScore * 0.12f) {
            val rawThird = Color(
                red = (rSums[thirdBucket] / counts[thirdBucket]).toInt(),
                green = (gSums[thirdBucket] / counts[thirdBucket]).toInt(),
                blue = (bSums[thirdBucket] / counts[thirdBucket]).toInt()
            )
            val thirdLum = 0.299f * rawThird.red + 0.587f * rawThird.green + 0.114f * rawThird.blue
            if (thirdLum < 0.22f) raiseBrightnessKeepingHue(rawThird, 0.65f) else rawThird
        } else {
            val t120 = rotateHueColor(accent, 120f)
            val t240 = rotateHueColor(accent, 240f)
            if (hueDistanceOf(t120, secondary) >= hueDistanceOf(t240, secondary)) t120 else t240
        }
    }

    secondary = vividAccentColor(secondary)
    secondary = ensureSubDistinct(accent, secondary)
    third = vividAccentColor(third)
    if (hueDistanceOf(third, secondary) < 50f && hueDistanceOf(third, accent) >= 50f) {
        third = rotateHueColor(third, 90f)
    }

    var background = if (darkCount > 0) {
        Color(
            red = (darkR / darkCount).toInt(),
            green = (darkG / darkCount).toInt(),
            blue = (darkB / darkCount).toInt()
        )
    } else {
        Color(
            red = (totalR / totalPx).toInt(),
            green = (totalG / totalPx).toInt(),
            blue = (totalB / totalPx).toInt()
        )
    }
    // 背景が明るすぎる場合は文字が読める明るさまで落とす
    val bgLum = 0.299f * background.red + 0.587f * background.green + 0.114f * background.blue
    if (bgLum > 0.16f) {
        val f = 0.16f / bgLum
        background = Color(red = background.red * f, green = background.green * f, blue = background.blue * f)
    }
    if (bestBucket < 0) {
        // 無彩色（グレー系）の画像: 色味が取れないため、明るさの階調でパレットを作る。
        // 明るいグレーはアクセントとして使えるので、一次色は明るく、サブは一段暗くする
        val base = accent
        accent = grayToneOf(base, 0.85f)
        secondary = grayToneOf(base, 0.60f)
        third = grayToneOf(base, 0.45f)
    }
    return ArtworkPalette(accent, secondary, third, background)
}
