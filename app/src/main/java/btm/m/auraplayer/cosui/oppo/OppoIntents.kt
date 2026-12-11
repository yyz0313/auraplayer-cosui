// SPDX-License-Identifier: AGPL-3.0-or-later
package btm.m.auraplayer.cosui.oppo

import android.annotation.SuppressLint
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.PowerManager
import android.provider.Settings

/**
 * ColorOS 上常用系统页面的跳转。
 *
 * 厂商设置页属于非公开接口，不同 ColorOS 版本可能改名/移除，因此这里全部走
 * “候选组件逐个尝试 + 失败回退到应用详情页”，任何一步失败都不会崩溃。
 */
object OppoIntents {

    private val AUTO_START_COMPONENTS = listOf(
        ComponentName(
            "com.coloros.safecenter",
            "com.coloros.safecenter.permission.startup.StartupAppListActivity",
        ),
        ComponentName(
            "com.coloros.safecenter",
            "com.coloros.safecenter.startupapp.StartupAppListActivity",
        ),
        ComponentName(
            "com.oplus.safecenter",
            "com.oplus.safecenter.permission.startup.StartupAppListActivity",
        ),
        ComponentName(
            "com.coloros.phonemanager",
            "com.coloros.phonemanager.startup.StartupAppListActivity",
        ),
    )

    fun isIgnoringBatteryOptimizations(context: Context): Boolean {
        val manager = context.getSystemService(Context.POWER_SERVICE) as? PowerManager ?: return false
        return manager.isIgnoringBatteryOptimizations(context.packageName)
    }

    fun openAutoStartSettings(context: Context): Boolean {
        AUTO_START_COMPONENTS.forEach { component ->
            val intent = Intent().apply {
                this.component = component
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (intent.resolveActivity(context.packageManager) == null) return@forEach
            if (runCatching { context.startActivity(intent) }.isSuccess) return true
        }
        return openAppDetails(context)
    }

    @SuppressLint("BatteryLife")
    fun requestIgnoreBatteryOptimizations(context: Context): Boolean {
        val request = Intent(
            Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
            Uri.parse("package:${context.packageName}"),
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        if (runCatching { context.startActivity(request) }.isSuccess) return true
        val list = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return runCatching { context.startActivity(list) }.isSuccess
    }

    /**
     * 打开本应用的通知设置。ColorOS 的“流体云”总开关在
     * 设置 → 通知与控制中心 → 流体云，属于系统页面，没有公开 Action，
     * 这里给出最近的一跳，具体路径在页面文案里说明。
     */
    fun openNotificationSettings(context: Context): Boolean {
        val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
            putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching { context.startActivity(intent) }.isSuccess || openAppDetails(context)
    }

    fun openAppDetails(context: Context): Boolean {
        val intent = Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.parse("package:${context.packageName}"),
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return runCatching { context.startActivity(intent) }.isSuccess
    }
}
