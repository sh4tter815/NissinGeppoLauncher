package com.example.nissingeppolauncher.service

import android.app.Service
import android.content.Intent
import android.os.IBinder
import com.example.nissingeppolauncher.data.AppPreferenceManager

/**
 * 音楽アプリからの共有（パレット＋アートワーク更新通知）の受け口。
 * もともとはステータスバー歌詞オーバーレイと兼用だったが、オーバーレイ撤去（L455）に伴い
 * 受け口ごと消えてしまい、背景のアートワーク適用が効かなくなっていたため、受け専用で復活させた。
 * 音楽アプリは sendPaletteToLauncher でこのクラス宛に startService する（クラス名は契約として維持）。
 * 受け取ったら共有パレットを保存してすぐ終了する（常駐しない）。
 */
class LyricsOverlayService : Service() {
    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == "com.example.nissingeppolauncher.action.OPEN_RACK") {
            RackOpenRequestState.signal.value += 1
        }
        if (intent?.action == "com.example.nissingeppolauncher.action.PALETTE") {
            try {
                val apm = AppPreferenceManager(this)
                if (intent.getBooleanExtra("cleared", false)) {
                    apm.clearSharedPalette()
                } else {
                    apm.setSharedPalette(
                        intent.getIntExtra("primary", 0),
                        intent.getIntExtra("sub", 0),
                        intent.getIntExtra("third", 0),
                        intent.getIntExtra("background", 0),
                        intent.getStringExtra("track") ?: "",
                        intent.getLongExtra("artVersion", 0L)
                    )
                }
            } catch (e: Exception) {
                // パレットの受け取りに失敗しても何もしない（次回の送信で回復する）
            }
        }
        stopSelf(startId)
        return START_NOT_STICKY
    }
}

    /** 音楽アプリのオーバーレイ円盤からの「ラックを開いて」要求カウンタ（Main が観察する） */
    object RackOpenRequestState {
        val signal = androidx.compose.runtime.mutableStateOf(0)
    }
