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

// レイアウト編集まわりの表示部品（時計パーツ、ハンドル、ウィジェット層、完了バー）。

@Composable
fun LayoutClockPart(
    offsetX: Float,
    offsetY: Float,
    onOffsetChange: (Float, Float) -> Unit,
    onOffsetSave: () -> Unit,
    scale: Float,
    onScaleChange: (Float) -> Unit,
    onScaleSave: () -> Unit,
    layoutEditMode: Boolean,
    onEnterLayoutEdit: () -> Unit,
    accentColor: Color,
    topPaddingDp: Dp,
    content: @Composable () -> Unit
) {
    val latestScale by rememberUpdatedState(scale)
    Box(
        modifier = Modifier
            .padding(start = 28.dp, top = topPaddingDp + 48.dp)
            .offset(x = offsetX.dp, y = offsetY.dp)
            .zIndex(10f)
    ) {
        var partSize by remember { mutableStateOf(IntSize.Zero) }
        val partDensity = LocalDensity.current.density
        Box(
            modifier = Modifier
                .graphicsLayer { scaleX = scale; scaleY = scale; transformOrigin = TransformOrigin(0f, 0f) }
                .onSizeChanged { partSize = it }
                .pointerInput(layoutEditMode) {
                    if (layoutEditMode) {
                        detectDragGestures(
                            onDragEnd = { onOffsetSave() },
                            onDrag = { change, drag ->
                                change.consume()
                                onOffsetChange(drag.x / density * latestScale, drag.y / density * latestScale)
                            }
                        )
                    } else {
                        detectTapGestures(onLongPress = { onEnterLayoutEdit() })
                    }
                }
        ) {
            content()
        }
        if (layoutEditMode && partSize != IntSize.Zero) {
            Box(
                modifier = Modifier
                    .size(width = (partSize.width * scale / partDensity).dp, height = (partSize.height * scale / partDensity).dp)
                    .border(1.dp, accentColor.copy(alpha = 0.8f), RoundedCornerShape(10.dp))
            )
            MoveHandle(
                color = accentColor,
                modifier = Modifier
                    .offset(x = -12.dp, y = -12.dp)
                    .zIndex(20f)
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDragEnd = { onOffsetSave() },
                            onDrag = { change, drag ->
                                change.consume()
                                onOffsetChange(drag.x / density, drag.y / density)
                            }
                        )
                    }
            )
            ResizeHandle(
                color = accentColor,
                modifier = Modifier
                    .offset(x = (partSize.width * scale / partDensity).dp - 12.dp, y = (partSize.height * scale / partDensity).dp - 12.dp)
                    .zIndex(20f)
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDragEnd = { onScaleSave() },
                            onDrag = { change, drag ->
                                change.consume()
                                onScaleChange((drag.x + drag.y) / 2f / density / 150f)
                            }
                        )
                    }
            )
        }
    }
}

/** レイアウト編集モード用: 右下の拡縮ハンドル（アクセント色の丸＋白の斜め両矢印） */
@Composable
fun ResizeHandle(modifier: Modifier = Modifier, color: Color) {
    Box(
        modifier = modifier
            .size(24.dp)
            .background(color, CircleShape)
            .border(2.dp, Color.White, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.size(13.dp)) {
            val sw = 1.8.dp.toPx()
            val c = Color.White
            val a = Offset(size.width * 0.14f, size.height * 0.86f)
            val b = Offset(size.width * 0.86f, size.height * 0.14f)
            drawLine(c, a, b, strokeWidth = sw, cap = StrokeCap.Round)
            drawLine(c, b, Offset(size.width * 0.48f, size.height * 0.14f), strokeWidth = sw, cap = StrokeCap.Round)
            drawLine(c, b, Offset(size.width * 0.86f, size.height * 0.48f), strokeWidth = sw, cap = StrokeCap.Round)
            drawLine(c, a, Offset(size.width * 0.52f, size.height * 0.86f), strokeWidth = sw, cap = StrokeCap.Round)
            drawLine(c, a, Offset(size.width * 0.14f, size.height * 0.52f), strokeWidth = sw, cap = StrokeCap.Round)
        }
    }
}

/** レイアウト編集モード用: 移動ハンドル（アクセント色の丸＋白の十字両矢印） */
@Composable
fun MoveHandle(modifier: Modifier = Modifier, color: Color) {
    Box(
        modifier = modifier
            .size(24.dp)
            .background(color, CircleShape)
            .border(2.dp, Color.White, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.size(14.dp)) {
            val sw = 1.8.dp.toPx()
            val c = Color.White
            val cx = size.width / 2f
            val cy = size.height / 2f
            val l = size.width * 0.10f
            val r = size.width * 0.90f
            val tp = size.height * 0.10f
            val bt = size.height * 0.90f
            val ah = size.width * 0.20f
            drawLine(c, Offset(l, cy), Offset(r, cy), strokeWidth = sw, cap = StrokeCap.Round)
            drawLine(c, Offset(cx, tp), Offset(cx, bt), strokeWidth = sw, cap = StrokeCap.Round)
            drawLine(c, Offset(l, cy), Offset(l + ah, cy - ah), strokeWidth = sw, cap = StrokeCap.Round)
            drawLine(c, Offset(l, cy), Offset(l + ah, cy + ah), strokeWidth = sw, cap = StrokeCap.Round)
            drawLine(c, Offset(r, cy), Offset(r - ah, cy - ah), strokeWidth = sw, cap = StrokeCap.Round)
            drawLine(c, Offset(r, cy), Offset(r - ah, cy + ah), strokeWidth = sw, cap = StrokeCap.Round)
            drawLine(c, Offset(cx, tp), Offset(cx - ah, tp + ah), strokeWidth = sw, cap = StrokeCap.Round)
            drawLine(c, Offset(cx, tp), Offset(cx + ah, tp + ah), strokeWidth = sw, cap = StrokeCap.Round)
            drawLine(c, Offset(cx, bt), Offset(cx - ah, bt - ah), strokeWidth = sw, cap = StrokeCap.Round)
            drawLine(c, Offset(cx, bt), Offset(cx + ah, bt - ah), strokeWidth = sw, cap = StrokeCap.Round)
        }
    }
}


@Composable
fun LayoutEditHandles(
    repo: AppRepository, accentColor: Color, layoutEditMode: Boolean, currentPage: Int,
    topPaddingDp: Dp, headerTopDp: Dp, screenWidthDp: Float,
    pvOffset: State<Float>, onPvOffsetChange: (Float) -> Unit,
    pvTop: State<Float>, onPvTopChange: (Float) -> Unit,
    pvWidth: State<Float>, onPvWidthChange: (Float) -> Unit,
    pvHeight: State<Float>, onPvHeightChange: (Float) -> Unit,
    pvEffWidth: Float, pvEffHeight: Float,
    disc1CenterX: Float, disc1CenterY: Float, disc2CenterX: Float, disc2CenterY: Float,
    discOffsetY: State<Float>, onDiscOffsetYChange: (Float) -> Unit,
    animatedDisc1CenterX: Float, disc1RadiusDp: Float, lyricsDiscDrop: Float,
    tonearmScale: State<Float>, onTonearmScaleChange: (Float) -> Unit,
    headerOffsetY: State<Float>, onHeaderOffsetYChange: (Float) -> Unit
) {
    // レイアウト編集モード: PVの表示範囲を大きな四角で囲む（ホームのみ）
    if (layoutEditMode && currentPage == 1) {
        Box(
            modifier = Modifier
                .padding(start = (28f + pvOffset.value).coerceAtLeast(0f).dp, top = (topPaddingDp.value + 150f + pvTop.value).coerceAtLeast(0f).dp, end = 28.dp)
                .width(pvEffWidth.dp)
                .height(pvEffHeight.dp)
                .zIndex(190f)
                .drawBehind {
                    drawRoundRect(color = Color.Black.copy(alpha = 0.06f), cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx()))
                    drawRoundRect(
                        color = accentColor.copy(alpha = 0.6f),
                        cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx()),
                        style = Stroke(width = 1.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 9f), 0f))
                    )
                }
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragEnd = {
                            repo.prefManager.setPvOffsetX(pvOffset.value)
                            repo.prefManager.setPvTopOffsetDp(pvTop.value)
                        },
                        onDrag = { change, drag ->
                            change.consume()
                            onPvOffsetChange((pvOffset.value + drag.x / density).coerceAtLeast(-28f))
                            onPvTopChange((pvTop.value + drag.y / density).coerceAtLeast(-(topPaddingDp.value + 150f)))
                        }
                    )
                }
        ) {
            Text(
                text = "PV",
                color = Color.White.copy(alpha = 0.8f),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 30.dp, top = 10.dp, end = 10.dp, bottom = 10.dp)
            )
            MoveHandle(
                color = accentColor,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .offset(x = -6.dp, y = -6.dp)
                    .zIndex(5f)
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDragEnd = {
                                repo.prefManager.setPvOffsetX(pvOffset.value)
                                repo.prefManager.setPvTopOffsetDp(pvTop.value)
                            },
                            onDrag = { change, drag ->
                                change.consume()
                                onPvOffsetChange((pvOffset.value + drag.x / density).coerceAtLeast(-28f))
                                onPvTopChange((pvTop.value + drag.y / density).coerceAtLeast(-(topPaddingDp.value + 150f)))
                            }
                        )
                    }
            )
            ResizeHandle(
                color = accentColor,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = 6.dp, y = 6.dp)
                    .zIndex(5f)
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDragEnd = {
                                repo.prefManager.setPvWidth(pvWidth.value)
                                repo.prefManager.setPvHeight(pvHeight.value)
                            },
                            onDrag = { change, drag ->
                                change.consume()
                                val curW = if (pvWidth.value.isNaN()) screenWidthDp - 56f else pvWidth.value
                                val curH = if (pvHeight.value.isNaN()) 200f else pvHeight.value
                                onPvWidthChange((curW + drag.x / density).coerceIn(120f, 800f))
                                onPvHeightChange((curH + drag.y / density).coerceIn(80f, 800f))
                            }
                        )
                    }
            )
        }
    }

    // レイアウト編集モード: 円盤の位置ハンドル（ホームは左円=アートワークのみ、他ページは左右）
    if (layoutEditMode) {
        for ((discCx, discCy) in if (currentPage == 1) listOf(disc1CenterX to disc1CenterY) else listOf(disc1CenterX to disc1CenterY, disc2CenterX to disc2CenterY)) {
            Box(
                modifier = Modifier
                    .offset(x = (discCx - 165f).dp, y = (discCy - 165f).dp)
                    .size(330.dp)
                    .zIndex(190f)
                    .border(2.dp, accentColor.copy(alpha = 0.9f), CircleShape)
                    .background(Color.Black.copy(alpha = 0.15f), CircleShape)
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDragEnd = { repo.prefManager.setDiscOffset(0f, discOffsetY.value) },
                            onDrag = { change, drag ->
                                change.consume()
                                onDiscOffsetYChange(discOffsetY.value + drag.y / density)
                            }
                        )
                    }
            )
        }
        Box(
            modifier = Modifier
                .offset(x = ((if (currentPage == 1) disc1CenterX else disc2CenterX) - 30f).dp, y = ((if (currentPage == 1) disc1CenterY else disc2CenterY) - 185f).dp)
                .zIndex(191f)
                .background(Color.Black.copy(alpha = 0.55f), RoundedCornerShape(6.dp))
                .padding(horizontal = 8.dp, vertical = 3.dp)
        ) {
            Text(text = "円盤", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    }

    // レイアウト編集モード: レコード針の大きさハンドル（ホームのみ、針の軸の位置）
    if (layoutEditMode && currentPage == 1 && repo.prefManager.getTonearmStyle() != "none") {
        val pivotX = animatedDisc1CenterX + disc1RadiusDp * 1.02f
        val pivotY = disc1CenterY + lyricsDiscDrop - disc1RadiusDp * 1.02f
        Box(modifier = Modifier.fillMaxSize().zIndex(195f)) {
            ResizeHandle(
                color = accentColor,
                modifier = Modifier
                    .padding(start = (pivotX - 12f).dp.coerceAtLeast(0.dp), top = (pivotY - 12f).dp.coerceAtLeast(0.dp))
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDragEnd = { repo.prefManager.setTonearmScale(tonearmScale.value) },
                            onDrag = { change, drag ->
                                change.consume()
                                onTonearmScaleChange((tonearmScale.value + (drag.x + drag.y) / 2f / density / 150f).coerceIn(0.5f, 2f))
                            }
                        )
                    }
            )
        }
    }

    // レイアウト編集モード: ヘッダーの位置ハンドル（設定・アプリ一覧・フォルダ）
    if (layoutEditMode && (currentPage == 0 || currentPage == 2 || currentPage == 3)) {
        Box(
            modifier = Modifier
                .padding(top = headerTopDp + 4.dp, start = 16.dp, end = 16.dp)
                .fillMaxWidth()
                .height(118.dp)
                .zIndex(189f)
                .border(2.dp, accentColor.copy(alpha = 0.9f), RoundedCornerShape(10.dp))
                .background(Color.Black.copy(alpha = 0.15f), RoundedCornerShape(10.dp))
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragEnd = { repo.prefManager.setHeaderOffsetY(headerOffsetY.value) },
                        onDrag = { change, drag ->
                            change.consume()
                            onHeaderOffsetYChange((headerOffsetY.value + drag.y / density).coerceIn(-30f, 150f))
                        }
                    )
                }
        ) {
            Text(
                text = "ヘッダー",
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(8.dp)
            )
        }
    }
}

@Composable
fun HomeWidgetsLayer(
    placements: State<List<WidgetPlacement>>, onPlacementsChange: (List<WidgetPlacement>) -> Unit,
    appWidgetManager: android.appwidget.AppWidgetManager, appWidgetHost: android.appwidget.AppWidgetHost,
    layoutEditMode: Boolean, accentColor: Color, repo: AppRepository,
    pvActive: Boolean, pvLeft: Float, pvTop: Float, pvEffWidth: Float, pvEffHeight: Float
) {
    val coroutineScope = rememberCoroutineScope()
        placements.value.forEach { placement ->
            val info = appWidgetManager.getAppWidgetInfo(placement.id)
            // PV表示中は、PVの場所（レイアウト編集のPV枠の範囲）に重なるウィジェットを隠す。再生が止まってPVが消えれば自動で戻る
            val hiddenByPv = !layoutEditMode && pvActive &&
                placement.x < pvLeft + pvEffWidth && placement.x + placement.w > pvLeft &&
                placement.y < pvTop + pvEffHeight && placement.y + placement.h > pvTop
            if (info != null && !hiddenByPv) {
                androidx.compose.runtime.key(placement.id) {
                    Box(
                        modifier = Modifier
                            .offset(x = placement.x.dp, y = placement.y.dp)
                            .size(placement.w.dp, placement.h.dp)
                            .zIndex(if (layoutEditMode) 200f else 30f)
                    ) {
                        androidx.compose.ui.viewinterop.AndroidView(
                            factory = { ctx ->
                                try { appWidgetHost.createView(ctx, placement.id, info) }
                                catch (_: Exception) { android.view.View(ctx) }
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                        if (layoutEditMode) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .border(2.dp, accentColor, RoundedCornerShape(12.dp))
                                    .pointerInput(placement.id) {
                                        detectDragGestures(
                                            onDragEnd = { repo.prefManager.setWidgetPlacements(placements.value) },
                                            onDrag = { change, drag ->
                                                change.consume()
                                                onPlacementsChange(placements.value.map {
                                                    if (it.id == placement.id) it.copy(x = it.x + drag.x / density, y = it.y + drag.y / density) else it
                                                })
                                            }
                                        )
                                    }
                            )
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .offset(x = 6.dp, y = (-6).dp)
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFE5484D))
                                    .pressScale()
                                    .clickable {
                                        val removedId = placement.id
                                        val next = placements.value.filter { it.id != removedId }
                                        onPlacementsChange(next)
                                        repo.prefManager.setWidgetPlacements(next)
                                        coroutineScope.launch {
                                            kotlinx.coroutines.delay(80)
                                            try { appWidgetHost.deleteAppWidgetId(removedId) } catch (_: Exception) { }
                                        }
                                    }
                                    .zIndex(5f),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = "×", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            }
                            MoveHandle(
                                color = accentColor,
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .offset(x = -6.dp, y = -6.dp)
                                    .zIndex(5f)
                                    .pointerInput(placement.id) {
                                        detectDragGestures(
                                            onDragEnd = { repo.prefManager.setWidgetPlacements(placements.value) },
                                            onDrag = { change, drag ->
                                                change.consume()
                                                onPlacementsChange(placements.value.map {
                                                    if (it.id == placement.id) it.copy(x = it.x + drag.x / density, y = it.y + drag.y / density) else it
                                                })
                                            }
                                        )
                                    }
                            )
                            ResizeHandle(
                                color = accentColor,
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .offset(x = 6.dp, y = 6.dp)
                                    .pointerInput(placement.id) {
                                        detectDragGestures(
                                            onDragEnd = { repo.prefManager.setWidgetPlacements(placements.value) },
                                            onDrag = { change, drag ->
                                                change.consume()
                                                onPlacementsChange(placements.value.map {
                                                    if (it.id == placement.id) it.copy(
                                                        w = (it.w + drag.x / density).coerceIn(80f, 360f),
                                                        h = (it.h + drag.y / density).coerceIn(60f, 400f)
                                                    ) else it
                                                })
                                            }
                                        )
                                    }
                                    .zIndex(5f)
                            )
                        }
                    }
                }
            }
        }
}

@Composable
fun LayoutEditFinishBar(accentColor: Color, topPaddingDp: Dp, currentPage: Int, layoutEditMode: Boolean, onFinish: () -> Unit, onAddWidget: () -> Unit) {
    // レイアウト編集モード: 完了ボタンとヒント（全ページ共通）
    if (layoutEditMode) {
        Box(
            modifier = Modifier.fillMaxWidth().padding(top = topPaddingDp + 6.dp).zIndex(195f),
            contentAlignment = Alignment.TopCenter
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(accentColor)
                        .pressScale()
                        .clickable { onFinish() }
                        .padding(horizontal = 22.dp, vertical = 9.dp)
                ) {
                    Text(text = "完了", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
                if (currentPage == 1) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color.White.copy(alpha = 0.92f))
                            .pressScale()
                            .clickable { onAddWidget() }
                            .padding(horizontal = 18.dp, vertical = 9.dp)
                    ) {
                        Text(text = "＋ ウィジェット", color = Color(0xFF222222), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        Box(
            modifier = Modifier.fillMaxSize().padding(bottom = 108.dp).zIndex(195f),
            contentAlignment = Alignment.BottomCenter
        ) {
            Text(
                text = if (currentPage == 1) "時計・日付・秒・バッテリー・PV・円盤の枠をドラッグで移動、左上の矢印で移動、右下の矢印で大きさ変更（＋でウィジェット追加）" else "円盤とヘッダーの枠をドラッグで移動できます",
                color = Color.White.copy(alpha = 0.85f),
                fontSize = 12.sp
            )
        }
    }
}

/** ホーム右円の混合項目（アプリとフォルダを1つの並びで扱う） */
