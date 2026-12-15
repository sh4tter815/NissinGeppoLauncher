package com.example.nissingeppolauncher.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateBottomPadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

/**
 * ナビゲーションバーの下地を黒で塗る（L478）。
 * edge-to-edge表示ではバー自体は透過で、色は背後に描かれている内容で決まる。
 * 壁紙やアートワークの下部が明るいとバーが白っぽくなってしまうため、
 * バーの高さ分だけ黒い下地を敷いて常に黒にする（アイコンは白のまま）。
 * ルートのBoxの最後（最前面）に置くこと
 */
@Composable
fun BoxScope.BlackNavigationBarScrim() {
    val bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    if (bottom.value > 0f) {
        Box(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(bottom)
                .background(Color.Black)
        )
    }
}
