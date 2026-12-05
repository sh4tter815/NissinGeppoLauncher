package com.example.nissingeppolauncher.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nissingeppolauncher.ui.components.LucideIcon
import com.example.nissingeppolauncher.ui.components.LucideListMusic
import com.example.nissingeppolauncher.ui.components.LucideSettings

/** 検索の行き先1件（L475: 音楽アプリの共通部品を移植）。kind は "local" / "apps" / "settings" / 外部サービスのキー */
data class SearchDestination(val kind: String, val label: String)

/** 外部サービスの行き先一覧（表示順） */
val SEARCH_EXTERNAL_DESTINATIONS: List<SearchDestination> = listOf(
    SearchDestination("spotify", "Spotifyで検索"),
    SearchDestination("ytmusic", "YouTube Musicで検索"),
    SearchDestination("youtube", "YouTubeで検索"),
    SearchDestination("apple", "Apple Musicで検索"),
    SearchDestination("soundcloud", "SoundCloudで検索"),
    SearchDestination("niconico", "ニコニコ動画で検索"),
    SearchDestination("amazon", "Amazon Musicで検索"),
    SearchDestination("linemusic", "LINE MUSICで検索"),
    SearchDestination("awa", "AWAで検索")
)

/**
 * 検索の行き先パネル（共通部品、L475）。
 * 配置（画面上の位置）は呼び出し側の Box が決め、ここは中身だけを描く。
 */
@Composable
fun SearchDestinationPanel(
    accentColor: Color,
    destinations: List<SearchDestination>,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    // パネルの背景は、アクセントカラーを暗くした色にする
    val panelBg = accentColor.copy(
        red = accentColor.red * 0.22f,
        green = accentColor.green * 0.22f,
        blue = accentColor.blue * 0.22f,
        alpha = 0.92f
    )
    Column(
        modifier = modifier
            .width(320.dp)
            .background(panelBg, RoundedCornerShape(16.dp))
            .padding(vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "検索の行き先",
                color = Color.White.copy(alpha = 0.6f),
                fontSize = 11.sp
            )
        }
        destinations.forEach { dest ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelect(dest.kind) }
                    .padding(horizontal = 16.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                when (dest.kind) {
                    "settings" -> LucideIcon(LucideSettings, 20.dp, Color.White.copy(alpha = 0.9f))
                    "apps" -> LucideIcon(LucideListMusic, 20.dp, Color.White.copy(alpha = 0.9f))
                    else -> SearchDestinationIcon(dest.kind)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = dest.label,
                    color = Color.White,
                    fontSize = 14.sp
                )
            }
        }
    }
}
