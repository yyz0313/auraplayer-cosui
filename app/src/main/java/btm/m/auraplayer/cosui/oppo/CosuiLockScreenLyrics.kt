// SPDX-License-Identifier: AGPL-3.0-or-later
// auraplayer-cosui：ColorOS 适配分支自有代码，与上游 AuraPlayer 保持文件级隔离。
package btm.m.auraplayer.cosui.oppo

import android.os.Bundle
import androidx.media3.common.Player
import btm.m.auraplayer.cosui.CosuiRuntime
import btm.m.auraplayer.data.Song
import btm.m.auraplayer.lyrics.LyricInfoPayload
import btm.m.auraplayer.lyrics.LyricLine

/**
 * ColorOS 锁屏岛歌词：走系统原生通道，不用通知、不用悬浮窗、不用 Root。
 *
 * ColorOS 的锁屏歌词页 / 锁屏岛 / AOD 会读播放器自己 MediaSession 上的
 * `MediaMetadata["lyricInfo"]`。我们只把歌词 JSON 写回当前 MediaItem 的元数据，
 * 播放位置、缓冲、通知卡片都不动，系统那边就是原生渲染。
 *
 * 同一首歌同一份载荷只写一次，避免每次进度刷新都替换媒体项。
 */
object CosuiLockScreenLyrics {

    const val KEY = "lyricInfo"

    @Volatile
    private var lastSongKey: String? = null

    @Volatile
    private var lastPayload: String? = null

    /** 关闭开关后清掉上一次写入的载荷，避免系统继续显示旧歌词。 */
    fun clear(player: Player?) {
        lastSongKey = null
        lastPayload = null
        if (player == null) return
        runCatching {
            val index = currentIndexFor(player, player.currentMediaItem?.mediaId.orEmpty())
            if (index < 0) return
            val item = player.getMediaItemAt(index)
            if (item.mediaMetadata.extras?.containsKey(KEY) != true) return
            player.replaceMediaItem(index, item.withLyricInfo(null))
        }
    }

    /**
     * 把当前歌曲的歌词写进 MediaSession 元数据。
     *
     * 必须在主线程调用（MediaController / Player 的约束）。
     */
    fun publish(player: Player?, song: Song, lines: List<LyricLine>) {
        val enabled = CosuiRuntime.settings?.state?.value?.lockscreenLyricsEnabled ?: true
        if (!enabled) {
            clear(player)
            return
        }
        if (player == null) return

        val payload = LyricInfoPayload.build(
            songName = song.title,
            artist = song.artist,
            songId = song.key,
            trackKey = song.key,
            lines = lines,
        ) ?: return
        if (lastSongKey == song.key && lastPayload == payload) return

        runCatching {
            val index = currentIndexFor(player, song.key)
            if (index < 0) return
            player.replaceMediaItem(index, player.getMediaItemAt(index).withLyricInfo(payload))
            lastSongKey = song.key
            lastPayload = payload
        }
    }

    private fun androidx.media3.common.MediaItem.withLyricInfo(payload: String?) =
        buildUpon().setMediaMetadata(
            mediaMetadata.buildUpon().setExtras(
                Bundle().apply {
                    mediaMetadata.extras?.let { putAll(it) }
                    if (payload == null) remove(KEY) else putString(KEY, payload)
                },
            ).build(),
        ).build()

    private fun currentIndexFor(player: Player, songKey: String): Int {
        val count = player.mediaItemCount
        if (count <= 0) return -1
        val current = player.currentMediaItemIndex
        if (current in 0 until count && player.getMediaItemAt(current).mediaId == songKey) return current
        for (index in 0 until count) if (player.getMediaItemAt(index).mediaId == songKey) return index
        return -1
    }
}
