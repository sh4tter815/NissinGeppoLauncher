package com.example.nissingeppolauncher.data

/** 歌詞の1行（同期歌詞用にタイムスタンプ付き） */
data class LyricLine(val timeMs: Long, val text: String, val words: List<LyricWord> = emptyList())

/** 文字同期の1セグメント（Kugou の KRC 由来。通常は1文字。開始・終了は曲頭からの絶対時刻ms） */
data class LyricWord(val text: String, val startMs: Long, val endMs: Long)
