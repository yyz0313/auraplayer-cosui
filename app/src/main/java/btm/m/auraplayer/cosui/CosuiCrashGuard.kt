// SPDX-License-Identifier: AGPL-3.0-or-later
// auraplayer-cosui：ColorOS 适配分支自有代码，与上游 AuraPlayer 保持文件级隔离。
package btm.m.auraplayer.cosui

import android.content.Context
import android.util.Log
import btm.m.auraplayer.AuraApplication
import java.io.File

/**
 * ColorOS 风格切换的崩溃自愈与现场记录。
 *
 * 切换界面风格是即时生效的，一旦新风格在组合期抛异常，进程会直接退出，
 * 用户下次打开就被卡在同样的风格上。这里用「待确认标记」解决：
 *
 * 1. 点选 ColorOS 17 前写入 pending 与旧风格；
 * 2. 新风格成功渲染并稳定一帧后清掉 pending；
 * 3. 如果进程在清掉之前退出，下次启动自动回退旧风格，并记下原因。
 *
 * 同时挂一个未捕获异常记录器，把栈写到 `filesDir/cosui-last-crash.txt`，
 * 让「复制诊断信息」能直接带走现场，而不是靠猜。
 */
object CosuiCrashGuard {

    private const val PREFS = "aura.cosui.guard"
    private const val KEY_PENDING = "pending"
    private const val KEY_PREV = "prev_style"
    private const val KEY_REASON = "last_reason"
    private const val CRASH_FILE = "cosui-last-crash.txt"

    private fun prefs(app: AuraApplication) = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    /** 进程启动时调用：上一次没走完就回退。 */
    fun rollbackIfPending(app: AuraApplication) {
        val store = prefs(app)
        if (!store.getBoolean(KEY_PENDING, false)) return
        val previous = store.getString(KEY_PREV, "hyper") ?: "hyper"
        val current = app.settings.value.uiStyle
        if (current == "cosui") {
            runCatching { app.settings.update { it.copy(uiStyle = previous) } }
            store.edit()
                .putString(KEY_REASON, "上次切到 ColorOS 17 后进程异常退出，已自动回退到 $previous")
                .apply()
        }
        store.edit().putBoolean(KEY_PENDING, false).apply()
    }

    /** 点选 ColorOS 17 之前调用。 */
    fun markPending(app: AuraApplication) {
        val previous = app.settings.value.uiStyle.takeIf { it != "cosui" } ?: "hyper"
        prefs(app).edit().putBoolean(KEY_PENDING, true).putString(KEY_PREV, previous).apply()
    }

    /** 新风格稳定渲染后调用。 */
    fun confirm(app: AuraApplication) {
        val store = prefs(app)
        if (store.getBoolean(KEY_PENDING, false)) store.edit().putBoolean(KEY_PENDING, false).apply()
    }

    /** 诊断用：最近一次自愈原因。 */
    fun lastReason(app: AuraApplication): String? =
        prefs(app).getString(KEY_REASON, null)?.takeIf { it.isNotBlank() }

    /** 诊断用：最近一次崩溃栈的前若干行。 */
    fun lastCrash(app: AuraApplication, maxLines: Int = 24): String? = runCatching {
        val file = File(app.filesDir, CRASH_FILE)
        if (!file.isFile) return@runCatching null
        file.readLines().take(maxLines).joinToString("\n").takeIf { it.isNotBlank() }
    }.getOrNull()

    fun installCrashLogger(app: AuraApplication) {
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, error ->
            runCatching {
                File(app.filesDir, CRASH_FILE).writeText(
                    buildString {
                        appendLine("time=${System.currentTimeMillis()}")
                        appendLine("thread=${thread.name}")
                        appendLine("uiStyle=${app.settings.value.uiStyle}")
                        appendLine(Log.getStackTraceString(error))
                    },
                )
            }
            previous?.uncaughtException(thread, error)
        }
    }
}
