// SPDX-License-Identifier: AGPL-3.0-or-later
// auraplayer-cosui：ColorOS 适配分支自有代码，与上游 AuraPlayer 保持文件级隔离。
package btm.m.auraplayer.cosui

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * cosui 分支自己的设置项，单独存放在 `aura.cosui` 里，不修改上游的 AuraSettings/Appearance，
 * 这样上游怎么改设置结构都不会和我们冲突。
 */
class CosuiSettings(context: Context) {

    data class State(
        /** 是否启用 ColorOS 皮肤层（COUI-Kit 主题 + ColorOS 17 设计令牌）。 */
        val skinEnabled: Boolean = false,
        /** 是否把歌词写进 MediaSession 的 `lyricInfo`，由 ColorOS 原生锁屏岛/锁屏歌词页渲染。 */
        val lockscreenLyricsEnabled: Boolean = true,
        /** 是否把播放状态同步到 MediaSession extras / 已注册的流体云后端。 */
        val fluidCloudEnabled: Boolean = true,
    )

    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val mutableState = MutableStateFlow(read())
    val state: StateFlow<State> = mutableState.asStateFlow()

    fun update(transform: (State) -> State) {
        val next = transform(mutableState.value)
        if (next == mutableState.value) return
        mutableState.value = next
        prefs.edit()
            .putBoolean(KEY_SKIN, next.skinEnabled)
            .putBoolean(KEY_LOCKSCREEN_LYRICS, next.lockscreenLyricsEnabled)
            .putBoolean(KEY_FLUID_CLOUD, next.fluidCloudEnabled)
            .apply()
    }

    private fun read(): State = State(
        skinEnabled = prefs.getBoolean(KEY_SKIN, false),
        lockscreenLyricsEnabled = prefs.getBoolean(KEY_LOCKSCREEN_LYRICS, true),
        fluidCloudEnabled = prefs.getBoolean(KEY_FLUID_CLOUD, true),
    )

    private companion object {
        const val PREFS_NAME = "aura.cosui"
        const val KEY_SKIN = "skin_enabled"
        const val KEY_LOCKSCREEN_LYRICS = "lockscreen_lyrics_enabled"
        const val KEY_FLUID_CLOUD = "fluid_cloud_enabled"
    }
}
