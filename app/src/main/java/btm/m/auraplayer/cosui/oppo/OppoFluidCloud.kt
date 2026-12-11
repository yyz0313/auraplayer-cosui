// SPDX-License-Identifier: AGPL-3.0-or-later
package btm.m.auraplayer.cosui.oppo

import android.os.Bundle
import androidx.media3.session.MediaSession
import btm.m.auraplayer.AuraApplication
import btm.m.auraplayer.cosui.CosuiSettings
import btm.m.auraplayer.data.Song
import btm.m.auraplayer.lyrics.LyricLine
import btm.m.auraplayer.playback.PlaybackPreferences
import btm.m.auraplayer.playback.PlaybackService
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.util.concurrent.CopyOnWriteArrayList

/** 流体云/锁屏需要的最小播放快照，字段刻意与 ColorOS 媒体卡片一致。 */
data class FluidCloudPayload(
    val title: String,
    val artist: String,
    val album: String,
    val lyricLine: String?,
    val isPlaying: Boolean,
    val positionMs: Long,
    val durationMs: Long,
    val coverUri: String?,
) {
    val progressPermille: Int
        get() = if (durationMs <= 0L) 0 else ((positionMs.coerceIn(0L, durationMs) * 1000L) / durationMs).toInt()
}

/**
 * 流体云后端扩展点。
 *
 * ColorOS 的正式流体云卡片需要 OPPO 的泛在服务授权：先申请服务、用 UPK 做卡片模板，
 * 再由 SeedlingSupportSDK 推数据。授权只对登记的包名生效，因此本仓库不内置任何
 * “猜测的 oplus 私有 API”，而是留出这个接口：
 *
 * ```
 * CosuiRuntime.fluidCloud?.registerBackend(MySeedlingBackend(...))
 * ```
 *
 * 拿到 OPPO 授权与 SDK 后，实现本接口即可，不需要改上游任何文件。
 */
interface FluidCloudBackend {
    fun isAvailable(): Boolean
    fun publish(payload: FluidCloudPayload)
    fun clear()
}

/**
 * 播放状态 → 流体云 / MediaSession 的同步器。
 *
 * 它做两件不依赖任何厂商私有接口的事：
 * 1. 维护一份可直接喂给流体云后端的 [FluidCloudPayload]（标题、歌手、当前歌词行、进度）；
 * 2. 把同样的信息写进 MediaSession extras（`cosui.fluid_cloud.*`），供后续接入的
 *    Seedling SDK 或其它桥接层读取。
 *
 * 说明：ColorOS 状态栏的媒体“流体云”胶囊由系统组件 `com.oplus.mediacontroller`
 * 按白名单接管，普通三方包名只能被系统按媒体会话读取，不能被本应用强制唤起。
 */
class OppoFluidCloudController(
    private val app: AuraApplication,
    private val settings: CosuiSettings,
) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val playbackPreferences by lazy { PlaybackPreferences(app) }
    private val backends = CopyOnWriteArrayList<FluidCloudBackend>()

    private var loopJob: Job? = null
    private var lyricsJob: Job? = null
    private var session: MediaSession? = null
    private var lyricsKey: String? = null
    private val lyrics = ArrayList<LyricLine>()

    private val mutablePayload = MutableStateFlow<FluidCloudPayload?>(null)
    val payload: StateFlow<FluidCloudPayload?> = mutablePayload

    fun start() {
        if (loopJob != null) return
        loopJob = scope.launch {
            while (isActive) {
                runCatching { tick() }
                delay(TICK_MS)
            }
        }
    }

    fun stop() {
        loopJob?.cancel()
        loopJob = null
        lyricsJob?.cancel()
        lyricsJob = null
        scope.cancel()
    }

    fun attachSession(session: MediaSession?) {
        this.session = session
        if (session == null) {
            lyricsJob?.cancel()
            lyricsJob = null
            lyricsKey = null
            lyrics.clear()
            mutablePayload.value = null
        }
    }

    fun registerBackend(backend: FluidCloudBackend) {
        backends += backend
    }

    fun unregisterBackend(backend: FluidCloudBackend) {
        backends -= backend
    }

    private suspend fun tick() {
        if (!settings.state.value.fluidCloudEnabled) {
            if (mutablePayload.value != null) {
                mutablePayload.value = null
                publishToSession(null)
                backends.forEach { backend -> runCatching { backend.clear() } }
            }
            return
        }

        val snapshot = PlaybackService.activeInstance?.currentFloatingLyricsPlayback()
        val song = snapshot?.song
        if (snapshot == null || song == null) {
            if (mutablePayload.value != null) {
                mutablePayload.value = null
                publishToSession(null)
                backends.forEach { backend -> runCatching { backend.clear() } }
            }
            return
        }

        ensureLyrics(song)
        val current = FluidCloudPayload(
            title = song.title,
            artist = song.artist,
            album = song.album,
            lyricLine = activeLyricLine(snapshot.positionMs),
            isPlaying = snapshot.isPlaying,
            positionMs = snapshot.positionMs,
            durationMs = snapshot.durationMs.takeIf { it > 0L } ?: song.duration,
            coverUri = song.artwork.takeIf { it.isNotBlank() },
        )
        mutablePayload.value = current
        publishToSession(current)
        backends.forEach { backend ->
            if (backend.isAvailable()) runCatching { backend.publish(current) }
        }
    }

    private fun publishToSession(current: FluidCloudPayload?) {
        val target = session ?: return
        val extras = Bundle().apply {
            putString(KEY_TITLE, current?.title.orEmpty())
            putString(KEY_ARTIST, current?.artist.orEmpty())
            putString(KEY_ALBUM, current?.album.orEmpty())
            putString(KEY_LYRIC, current?.lyricLine.orEmpty())
            putBoolean(KEY_PLAYING, current?.isPlaying == true)
            putLong(KEY_POSITION_MS, current?.positionMs ?: 0L)
            putLong(KEY_DURATION_MS, current?.durationMs ?: 0L)
            putInt(KEY_PROGRESS_PERMILLE, current?.progressPermille ?: 0)
            putString(KEY_COVER_URI, current?.coverUri.orEmpty())
        }
        // 会话释放后调用会抛异常，这里静默失败即可。
        runCatching { target.setSessionExtras(extras) }
    }

    private fun ensureLyrics(song: Song) {
        val key = song.key
        if (key == lyricsKey) return
        lyricsKey = key
        lyricsJob?.cancel()
        lyrics.clear()
        lyricsJob = scope.launch {
            try {
                app.lyricsRepository.resolveLyrics(song).collect { resolved ->
                    if (lyricsKey != key) return@collect
                    val selected = resolved.select(playbackPreferences.translationSource)
                    lyrics.clear()
                    lyrics.addAll(selected)
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                // 歌词解析失败时退回到“只有歌曲信息”的形态。
            }
        }
    }

    private fun activeLyricLine(positionMs: Long): String? {
        val lines = lyrics
        if (lines.isEmpty()) return null
        var index = -1
        for (i in lines.indices) {
            if (lines[i].start <= positionMs) index = i else break
        }
        if (index < 0) return null
        for (i in index downTo 0) {
            val text = lines[i].text.trim()
            if (text.isNotEmpty()) return text
        }
        return null
    }

    private companion object {
        const val TICK_MS = 700L
        const val KEY_TITLE = "cosui.fluid_cloud.title"
        const val KEY_ARTIST = "cosui.fluid_cloud.artist"
        const val KEY_ALBUM = "cosui.fluid_cloud.album"
        const val KEY_LYRIC = "cosui.fluid_cloud.lyric"
        const val KEY_PLAYING = "cosui.fluid_cloud.playing"
        const val KEY_POSITION_MS = "cosui.fluid_cloud.position_ms"
        const val KEY_DURATION_MS = "cosui.fluid_cloud.duration_ms"
        const val KEY_PROGRESS_PERMILLE = "cosui.fluid_cloud.progress_permille"
        const val KEY_COVER_URI = "cosui.fluid_cloud.cover_uri"
    }
}
