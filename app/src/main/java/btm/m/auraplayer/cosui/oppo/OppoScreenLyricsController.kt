// SPDX-License-Identifier: AGPL-3.0-or-later
package btm.m.auraplayer.cosui.oppo

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import btm.m.auraplayer.AuraApplication
import btm.m.auraplayer.MainActivity
import btm.m.auraplayer.R
import btm.m.auraplayer.cosui.CosuiRuntime
import btm.m.auraplayer.cosui.CosuiSettings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * 锁屏歌词（通用方案）。
 *
 * ColorOS 16 的「锁屏岛歌词」只对合作方白名单开放，三方包名无法直接接入。
 * 这里采用所有 Android 13+ 设备都能用的做法：只在息屏/锁屏期间，用一条
 * IMPORTANCE_LOW、无声、PUBLIC 的通知显示当前歌词行，亮屏解锁后立即撤销。
 *
 * 默认关闭，开关在「设置 → ColorOS 适配」。
 */
class OppoScreenLyricsController(
    private val app: AuraApplication,
    private val settings: CosuiSettings,
) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val manager: NotificationManager? = app.getSystemService(NotificationManager::class.java)

    private var started = false
    private var receiver: BroadcastReceiver? = null
    private var collectJob: Job? = null
    private var screenOff = false
    private var lastLine: String? = null

    fun start() {
        if (started) return
        started = true

        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_SCREEN_ON)
            addAction(Intent.ACTION_USER_PRESENT)
        }
        receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                when (intent?.action) {
                    Intent.ACTION_SCREEN_OFF -> screenOff = true
                    Intent.ACTION_SCREEN_ON -> screenOff = false
                    Intent.ACTION_USER_PRESENT -> {
                        screenOff = false
                        cancel()
                    }
                }
                evaluate()
            }
        }.also { registered ->
            runCatching { app.registerReceiver(registered, filter, Context.RECEIVER_NOT_EXPORTED) }
        }

        collectJob = scope.launch {
            settings.state.collect { state ->
                if (!state.lockscreenLyricsEnabled) cancel()
                evaluate()
            }
        }
        scope.launch {
            CosuiRuntime.fluidCloud?.payload?.collect { evaluate() }
        }
    }

    private fun evaluate() {
        val enabled = settings.state.value.lockscreenLyricsEnabled
        val payload = CosuiRuntime.fluidCloud?.payload?.value
        val line = payload?.lyricLine?.trim().orEmpty()
        val shouldShow = enabled &&
            screenOff &&
            payload != null &&
            payload.isPlaying &&
            line.isNotEmpty()

        if (!shouldShow) {
            cancel()
            return
        }
        if (line == lastLine && isPosted()) return
        post(payload!!, line)
    }

    private fun isPosted(): Boolean = runCatching {
        manager?.activeNotifications?.any { it.id == NOTIFICATION_ID } == true
    }.getOrDefault(false)

    private fun post(payload: FluidCloudPayload, line: String) {
        if (ContextCompat.checkSelfPermission(app, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        if (!ensureChannel()) return

        val openApp = PendingIntent.getActivity(
            app,
            0,
            Intent(app, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val subtitle = listOf(payload.title, payload.artist)
            .filter { it.isNotBlank() }
            .joinToString(" · ")
        val builder = NotificationCompat.Builder(app, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_media_lyrics_on)
            .setContentTitle(line)
            .setContentText(subtitle)
            .setStyle(NotificationCompat.BigTextStyle().bigText(line).setSummaryText(subtitle))
            .setContentIntent(openApp)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setShowWhen(false)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setCategory(NotificationCompat.CATEGORY_TRANSPORT)
            .setPriority(NotificationCompat.PRIORITY_LOW)
        if (payload.durationMs > 0L) {
            builder.setProgress(1000, payload.progressPermille, false)
        }
        runCatching { manager?.notify(NOTIFICATION_ID, builder.build()) }
        lastLine = line
    }

    private fun ensureChannel(): Boolean {
        val nm = manager ?: return false
        if (nm.getNotificationChannel(CHANNEL_ID) != null) return true
        val channel = NotificationChannel(
            CHANNEL_ID,
            "锁屏歌词",
            NotificationManager.IMPORTANCE_LOW,
        ).apply {
            description = "仅在锁屏/息屏时显示当前歌词行"
            setShowBadge(false)
            setSound(null, null)
            enableVibration(false)
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
        }
        nm.createNotificationChannel(channel)
        return true
    }

    private fun cancel() {
        if (lastLine == null && !isPosted()) return
        runCatching { manager?.cancel(NOTIFICATION_ID) }
        lastLine = null
    }

    private companion object {
        const val CHANNEL_ID = "aura.cosui.lockscreen_lyrics"
        const val NOTIFICATION_ID = 9010
    }
}
