// SPDX-License-Identifier: AGPL-3.0-or-later
// auraplayer-cosui：ColorOS 适配分支自有代码，与上游 AuraPlayer 保持文件级隔离。
package btm.m.auraplayer.lyrics

import org.json.JSONObject

/**
 * ColorOS / OPlus 原生锁屏歌词（`MediaMetadata["lyricInfo"]`）载荷构造。
 *
 * 这是系统自带的通道：把 JSON 写进播放器自己 MediaSession 的 MediaMetadata，
 * ColorOS 的锁屏歌词页、锁屏岛和 AOD 会直接消费并渲染，不需要悬浮窗、通知或 Root。
 * 字段含义见 ColorOS Live Lyrics Bridge 的播放器接入协议。
 *
 * 放在 `lyrics` 包内，是因为 [LyricLine] 的时间轴字段是包内可见的，不额外开公开 API。
 */
object LyricInfoPayload {

    /** `mm:ss.mmm`，ColorOS 两种时间标签都接受，统一用这一种。 */
    private fun stamp(ms: Int): String {
        val total = ms.coerceAtLeast(0)
        val minutes = total / 60_000
        val seconds = (total % 60_000) / 1_000
        val millis = total % 1_000
        return buildString(9) {
            append(minutes.toString().padStart(2, '0')).append(':')
            append(seconds.toString().padStart(2, '0')).append('.')
            append(millis.toString().padStart(3, '0'))
        }
    }

    private fun String.singleLine(): String = replace('\r', ' ').replace('\n', ' ').trim()

    /**
     * @param lines 已经过翻译源选择的歌词行；`translation` 有值时才写翻译轨。
     * @return 没有可用时间轴歌词时返回 null，调用方应保持元数据不变。
     */
    fun build(
        songName: String,
        artist: String,
        songId: String,
        trackKey: String,
        lines: List<LyricLine>,
    ): String? {
        if (lines.isEmpty()) return null
        val lyric = StringBuilder()
        val wordLyric = StringBuilder()
        val translation = StringBuilder()
        var previousStart = -1

        for (line in lines) {
            val text = line.text.singleLine()
            val start = line.start
            // 行起点必须单调，否则系统会认为时间轴非法。
            if (text.isEmpty() || start < previousStart) continue
            previousStart = start

            lyric.append('[').append(stamp(start)).append(']').append(text).append('\n')

            line.translation?.singleLine()?.takeIf { it.isNotEmpty() }?.let {
                translation.append('[').append(stamp(start)).append(']').append(it).append('\n')
            }

            val sylStart = line.sylStart
            val sylEnd = line.sylEnd
            val charEnd = line.charEnd
            if (sylStart == null || sylEnd == null || charEnd == null || sylStart.isEmpty()) continue

            wordLyric.append('[').append(stamp(start)).append(']')
            var cursor = 0
            for (index in sylStart.indices) {
                val cut = (charEnd.getOrNull(index) ?: text.length).coerceIn(cursor, text.length)
                if (cut > cursor) {
                    wordLyric.append('<').append(stamp(sylStart[index])).append('>')
                    wordLyric.append(text, cursor, cut)
                }
                cursor = cut
            }
            if (cursor < text.length) wordLyric.append(text.substring(cursor))
            wordLyric.append('<').append(stamp(sylEnd.last())).append('>').append('\n')
        }

        if (lyric.isEmpty()) return null

        return JSONObject().apply {
            put("songName", songName)
            put("artist", artist)
            put("songId", songId)
            put("trackKey", trackKey)
            put("lyricType", 0)
            put("lyric", lyric.toString())
            if (wordLyric.isNotEmpty()) put("rawLyric", wordLyric.toString())
            if (translation.isNotEmpty()) put("translationLyric", translation.toString())
            put("provider", PROVIDER)
            put("source", SOURCE)
            put("noLyric", false)
        }.toString()
    }

    const val PROVIDER = "btm.m.auraplayer"
    const val SOURCE = "auraplayer-cosui"
}
