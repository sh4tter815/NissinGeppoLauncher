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

import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

// 再生中セッションの状態ホルダー。曲情報・再生位置・同期歌詞・対訳・アートワークを保持し、
// 監視と同期は MusicSessionEffects が回す。操作（シーク・スキップ・再生切替）はメソッドで提供する。
class MusicController(
    val context: android.content.Context,
    val prefManager: com.example.nissingeppolauncher.data.AppPreferenceManager
) {
    var trackTitle by mutableStateOf("")
    var trackArtist by mutableStateOf("")
    var trackAlbum by mutableStateOf("")
    var durationMs by mutableLongStateOf(0L)
    var isPlaying by mutableStateOf(false)
    var positionMs by mutableLongStateOf(0L)
    var lyricLines by mutableStateOf<List<LyricLine>>(emptyList())
    var lyricOffsetMs by mutableLongStateOf(0L)
    var lyricsSource by mutableStateOf("")
    var lyricsLoading by mutableStateOf(false)
    var currentLineText by mutableStateOf("")
    var translations by mutableStateOf<List<String>?>(null)
    var translationsHead by mutableStateOf<List<String>?>(null)
    var art by mutableStateOf<Bitmap?>(null)
    var artKey by mutableStateOf("")

    var refreshTick by mutableIntStateOf(0)
        private set

    fun refreshLyrics() { refreshTick++ }

// 再生中セッションへシークする（対応していないプレイヤーでは何も起きない）
    fun seekTo(posMs: Long) {
        try {
            val msm = context.getSystemService(android.content.Context.MEDIA_SESSION_SERVICE) as? android.media.session.MediaSessionManager
            val comp = android.content.ComponentName(context, com.example.nissingeppolauncher.service.LauncherMediaListenerService::class.java)
            val controllers = msm?.getActiveSessions(comp)
            val active = controllers?.firstOrNull {
                it.playbackState?.state == android.media.session.PlaybackState.STATE_PLAYING
            } ?: controllers?.firstOrNull()
            active?.transportControls?.seekTo(posMs.coerceAtLeast(0L))
        } catch (e: Exception) {
            // シークできないセッションでは何もしない
        }
    }

    // 再生中セッションの次の曲へ進む（対応していないプレイヤーでは何も起きない）
    fun skipToNext() {
        try {
            val msm = context.getSystemService(android.content.Context.MEDIA_SESSION_SERVICE) as? android.media.session.MediaSessionManager
            val comp = android.content.ComponentName(context, com.example.nissingeppolauncher.service.LauncherMediaListenerService::class.java)
            val controllers = msm?.getActiveSessions(comp)
            val active = controllers?.firstOrNull {
                it.playbackState?.state == android.media.session.PlaybackState.STATE_PLAYING
            } ?: controllers?.firstOrNull()
            active?.transportControls?.skipToNext()
        } catch (e: Exception) {
            // 次へ進めないセッションでは何もしない
        }
    }

    // 再生中セッションの再生／一時停止を切り替える（右円の空き場所タップ用）
    fun togglePlayback() {
        try {
            val msm = context.getSystemService(android.content.Context.MEDIA_SESSION_SERVICE) as? android.media.session.MediaSessionManager
            val comp = android.content.ComponentName(context, com.example.nissingeppolauncher.service.LauncherMediaListenerService::class.java)
            val controllers = msm?.getActiveSessions(comp)
            val active = controllers?.firstOrNull {
                it.playbackState?.state == android.media.session.PlaybackState.STATE_PLAYING
            } ?: controllers?.firstOrNull()
            val tc = active?.transportControls ?: return
            if (active.playbackState?.state == android.media.session.PlaybackState.STATE_PLAYING) tc.pause() else tc.play()
        } catch (e: Exception) {
            // 操作できないセッションでは何もしない
        }
    }

    // 「前回のページ」を覚える（起動時に開くページ設定用）
}

@Composable
fun MusicSessionEffects(music: MusicController, translationEnabled: Boolean) {
    val context = LocalContext.current
// 再生中セッションの曲情報を定期取得する（歌詞の照合用）
    LaunchedEffect(Unit) {
        val mediaSessionManager = context.getSystemService(android.content.Context.MEDIA_SESSION_SERVICE) as? android.media.session.MediaSessionManager
        val listenerComponent = android.content.ComponentName(context, com.example.nissingeppolauncher.service.LauncherMediaListenerService::class.java)
        while (true) {
            if (!(context.getSystemService(android.content.Context.POWER_SERVICE) as android.os.PowerManager).isInteractive) {
                delay(2000)
                continue
            }
            try {
                val controllers = mediaSessionManager?.getActiveSessions(listenerComponent)
                val activeController = controllers?.firstOrNull {
                    it.playbackState?.state == android.media.session.PlaybackState.STATE_PLAYING
                } ?: controllers?.firstOrNull()
                val metadata = activeController?.metadata
                music.trackTitle = metadata?.getString(android.media.MediaMetadata.METADATA_KEY_TITLE) ?: ""
                music.trackArtist = metadata?.getString(android.media.MediaMetadata.METADATA_KEY_ARTIST) ?: ""
                music.trackAlbum = metadata?.getString(android.media.MediaMetadata.METADATA_KEY_ALBUM) ?: ""
                music.durationMs = metadata?.getLong(android.media.MediaMetadata.METADATA_KEY_DURATION) ?: 0L
                music.isPlaying = activeController?.playbackState?.state == android.media.session.PlaybackState.STATE_PLAYING
            } catch (e: Exception) {
                music.trackTitle = ""
                music.trackArtist = ""
                music.trackAlbum = ""
                music.durationMs = 0L
                music.isPlaying = false
            }
            delay(1500)
        }
    }

// 曲が変わったら同期歌詞を取り直す
    LaunchedEffect(music.trackTitle, music.trackArtist, music.refreshTick) {
        // 曲が変わったら前の歌詞を即リセットして、読み込み表示にする（音楽アプリと同じ挙動）
        music.lyricLines = emptyList()
        music.lyricsSource = ""
        music.currentLineText = ""
        if (music.trackTitle.isBlank()) {
            music.lyricsLoading = false
            return@LaunchedEffect
        }
        music.lyricsLoading = true
        delay(600)
        val lines = LyricsManager.getSyncedLyrics(
            context, music.trackTitle, music.trackArtist, music.trackAlbum, music.durationMs, null
        )
        music.lyricLines = lines ?: emptyList()
        music.lyricsSource = if (lines != null) LyricsManager.lastFetchSource else ""
        if (lines == null) music.currentLineText = ""
        music.lyricOffsetMs = music.prefManager.getLyricOffsetMs(music.trackTitle, music.trackArtist)
        music.lyricsLoading = false
    }

// 再生位置に合わせて現在の歌詞行を更新する
    LaunchedEffect(music.lyricLines) {
        if (music.lyricLines.isEmpty()) return@LaunchedEffect
        val mediaSessionManager = context.getSystemService(android.content.Context.MEDIA_SESSION_SERVICE) as? android.media.session.MediaSessionManager
        val listenerComponent = android.content.ComponentName(context, com.example.nissingeppolauncher.service.LauncherMediaListenerService::class.java)
        // Spotify などはセッションの再生位置の更新が粗く、位置が止まって見えることがある。
        // そのため「最後に信じられた位置＋経過時間」で自前でも位置を進め、
        // セッション側の位置と大きく（3秒超）ズレたらそちらに合わせ直す（シーク追随）
        var anchorPosMs = -1L
        var anchorTimeMs = 0L
        while (true) {
            if (!(context.getSystemService(android.content.Context.POWER_SERVICE) as android.os.PowerManager).isInteractive) {
                delay(2000)
                continue
            }
            try {
                val controllers = mediaSessionManager?.getActiveSessions(listenerComponent)
                val activeController = controllers?.firstOrNull {
                    it.playbackState?.state == android.media.session.PlaybackState.STATE_PLAYING
                } ?: controllers?.firstOrNull()
                val ps = activeController?.playbackState
                if (ps != null) {
                    val nowMs = android.os.SystemClock.elapsedRealtime()
                    val playing = ps.state == android.media.session.PlaybackState.STATE_PLAYING
                    val reportedMs = if (playing) {
                        ps.position + ((nowMs - ps.lastPositionUpdateTime) * ps.playbackSpeed).toLong()
                    } else {
                        ps.position
                    }
                    if (anchorPosMs < 0L || !playing) {
                        anchorPosMs = reportedMs
                        anchorTimeMs = nowMs
                    }
                    var posMs = if (playing) anchorPosMs + (nowMs - anchorTimeMs) else anchorPosMs
                    if (playing && kotlin.math.abs(reportedMs - posMs) > 3000) {
                        anchorPosMs = reportedMs
                        anchorTimeMs = nowMs
                        posMs = reportedMs
                    }
                    music.positionMs = posMs
                    // 間奏（次の行まで間が空いている区間）では歌詞の代わりに音符マークを出す
                    val curIdx = music.lyricLines.indexOfLast { it.timeMs <= posMs }
                    val curLine = music.lyricLines.getOrNull(curIdx)
                    val nextLine = music.lyricLines.getOrNull(curIdx + 1)
                    val inInterlude = when {
                        curLine == null -> nextLine != null && (nextLine.timeMs - posMs) > com.example.nissingeppolauncher.ui.lyricInterludeThresholdMs(music.lyricLines)
                        nextLine == null -> (posMs - curLine.timeMs) > 15000
                        else -> (nextLine.timeMs - curLine.timeMs) > com.example.nissingeppolauncher.ui.lyricInterludeThresholdMs(music.lyricLines) && (posMs - curLine.timeMs) > 10000
                    }
                    music.currentLineText = when {
                        inInterlude -> "♪"
                        curLine != null -> curLine.text
                        else -> ""
                    }
                }
            } catch (e: Exception) {
                // セッションが取れないときは表示を維持する
            }
            delay(300)
        }
    }

LaunchedEffect(music.lyricLines, translationEnabled) {
        music.translations = null
        music.translationsHead = null
        if (translationEnabled && music.lyricLines.isNotEmpty()) {
            // PV・行表示は文のまとまりの全行に同じ訳を出す。全体歌詞は先頭の行だけ
            music.translations = LyricsManager.translateToJapanese(
                context, music.trackTitle, music.trackArtist, music.trackAlbum, music.lyricLines,
                fillChunkLines = true
            )
            music.translationsHead = LyricsManager.translateToJapanese(
                context, music.trackTitle, music.trackArtist, music.trackAlbum, music.lyricLines,
                placeAtGroupEnd = true
            )
        }
    }
}
