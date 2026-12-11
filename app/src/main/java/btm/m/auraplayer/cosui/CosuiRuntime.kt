// SPDX-License-Identifier: AGPL-3.0-or-later
package btm.m.auraplayer.cosui

import androidx.media3.session.MediaSession
import btm.m.auraplayer.AuraApplication
import btm.m.auraplayer.cosui.oppo.OppoFluidCloudController
import btm.m.auraplayer.cosui.oppo.OppoScreenLyricsController

/**
 * cosui 适配层的唯一入口。
 *
 * 上游代码只需要在 [AuraApplication.onCreate] 末尾调用 [attach]，以及在
 * PlaybackService 建好 MediaSession 后调用 [onSessionAvailable]，其余全部收敛在本包内。
 */
object CosuiRuntime {

    @Volatile
    var settings: CosuiSettings? = null
        private set

    @Volatile
    var fluidCloud: OppoFluidCloudController? = null
        private set

    @Volatile
    var screenLyrics: OppoScreenLyricsController? = null
        private set

    private val attachLock = Any()

    fun attach(app: AuraApplication) {
        synchronized(attachLock) {
            if (settings != null) return
            val store = CosuiSettings(app)
            settings = store
            fluidCloud = OppoFluidCloudController(app, store).also { it.start() }
            screenLyrics = OppoScreenLyricsController(app, store).also { it.start() }
        }
    }

    fun onSessionAvailable(session: MediaSession?) {
        fluidCloud?.attachSession(session)
    }

    fun onSessionReleased() {
        fluidCloud?.attachSession(null)
    }
}
