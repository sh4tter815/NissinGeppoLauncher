package com.example.nissingeppolauncher

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.view.WindowCompat
import com.example.nissingeppolauncher.ui.MainLauncherScreen
import com.example.nissingeppolauncher.ui.components.DownloadedFontStore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // ダウンロード式フォントの置き場を初期化する（L468）
        DownloadedFontStore.init(this)

        // ステータスバー・ナビゲーションバーを透過させて全画面表示にする（ナビゲーションバー等もダーク表示に設定）
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowCompat.getInsetsController(window, window.decorView).let { controller ->
            controller.isAppearanceLightStatusBars = false
            controller.isAppearanceLightNavigationBars = false
        }

        setContent {
            MainLauncherScreen()
        }
    }
}
