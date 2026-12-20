package com.example.nissingeppolauncher.data

import com.atilika.kuromoji.ipadic.Tokenizer

/**
 * Kuromoji（IPADIC辞書）でアプリ名の読み仮名を推定する（音楽アプリから移植）。
 * 手動登録・辞書（app_yomi.json）に無い漢字名アプリの索引振り分けに使う。
 * 辞書の読みが無いトークンは、かな・英数字だけならそのまま使い、漢字が残る場合は推定失敗（null）にする。
 * トークナイザの初期化（辞書読み込み）は重いので、初回だけ遅延初期化して使い回す
 */
object YomiEstimator {

    @Volatile
    private var tokenizer: Tokenizer? = null

    private fun tokenizer(): Tokenizer {
        tokenizer?.let { return it }
        return synchronized(this) {
            tokenizer ?: Tokenizer().also { tokenizer = it }
        }
    }

    /** 名前の読み仮名を推定する（ひらがな。長音・中点は残す）。推定できなければ null */
    fun estimateYomi(name: String): String? {
        val cleaned = name.trim()
        if (cleaned.isEmpty()) return null
        val tokens = try {
            tokenizer().tokenize(cleaned)
        } catch (e: Exception) {
            return null
        }
        if (tokens.isEmpty()) return null
        val sb = StringBuilder()
        for (token in tokens) {
            val reading = token.reading?.takeIf { it.isNotBlank() && it != "*" }
            if (reading != null) {
                sb.append(reading)
            } else {
                val surface = token.surface
                // 読みが無いトークンは、かな・英数字だけならそのまま使う。それ以外（漢字など）があれば推定失敗
                val usable = surface.isNotEmpty() && surface.all {
                    it in 'ぁ'..'ヶ' || it in 'ァ'..'ヶ' || it == 'ー' || it == '・' ||
                        it in 'a'..'z' || it in 'A'..'Z' || it in '0'..'9'
                }
                if (!usable) return null
                sb.append(surface)
            }
        }
        var yomi = sb.toString().map { ch -> if (ch in 'ァ'..'ヶ') (ch.code - 0x60).toChar() else ch }.joinToString("")
        yomi = yomi.replace(" ", "").replace("　", "")
        if (yomi.isEmpty()) return null
        // 漢字が残っていたら失敗扱い（中途半端な読みを登録しない）
        if (yomi.any { it in '\u4E00'..'\u9FFF' }) return null
        return yomi
    }

}
