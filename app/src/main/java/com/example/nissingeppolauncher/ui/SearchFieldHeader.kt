package com.example.nissingeppolauncher.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nissingeppolauncher.ui.components.LucideIcon
import com.example.nissingeppolauncher.ui.components.LucideSearch
import com.example.nissingeppolauncher.ui.components.pressScale

/**
 * 検索欄ヘッダー（Component、M218）。
 * 曲一覧・フォルダで検索が開いている間、SongInfoHeader と同じ場所に差し替わって表示される。
 * 開いた直後にフォーカスとキーボードを出す。
 */
@Composable
fun SearchFieldHeader(
    query: String,
    onQueryChange: (String) -> Unit,
    accentColor: Color,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
        keyboardController?.show()
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.height(56.dp)
    ) {
        LucideIcon(LucideSearch, 20.dp, Color.White.copy(alpha = 0.85f))
        Spacer(modifier = Modifier.width(10.dp))
        BasicTextField(
            value = query,
            onValueChange = onQueryChange,
            singleLine = true,
            textStyle = TextStyle(color = Color.White, fontSize = 16.sp, textAlign = TextAlign.Start),
            cursorBrush = SolidColor(accentColor),
            modifier = Modifier.weight(1f).focusRequester(focusRequester)
        ) { innerTextField ->
            Box(contentAlignment = Alignment.CenterStart) {
                if (query.isEmpty()) {
                    Text(
                        text = "アプリを検索…",
                        color = Color.White.copy(alpha = 0.6f),
                        fontSize = 15.sp,
                        textAlign = TextAlign.Start
                    )
                }
                innerTextField()
            }
        }
        Box(
            modifier = Modifier
                .pressScale()
                .clickable { onClose() }
                .padding(8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "✕", color = Color.White.copy(alpha = 0.9f), fontSize = 16.sp)
        }
    }
}
