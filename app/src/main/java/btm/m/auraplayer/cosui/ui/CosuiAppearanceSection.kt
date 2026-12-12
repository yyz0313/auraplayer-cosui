// SPDX-License-Identifier: AGPL-3.0-or-later
// auraplayer-cosui：ColorOS 适配分支自有代码，与上游 AuraPlayer 保持文件级隔离。
package btm.m.auraplayer.cosui.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import android.widget.Toast
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import btm.m.auraplayer.AuraViewModel
import btm.m.auraplayer.cosui.CosuiDevice
import btm.m.auraplayer.cosui.CosuiRuntime
import btm.m.auraplayer.cosui.CosuiSettings
import btm.m.auraplayer.cosui.oppo.OppoIntents
import btm.m.auraplayer.ui.AppUiStyle
import btm.m.auraplayer.ui.Group
import btm.m.auraplayer.ui.LocalAppUiStyle
import btm.m.auraplayer.ui.Preference
import btm.m.auraplayer.ui.SwitchPreference
import btm.m.auraplayer.ui.tr
import com.itos.coui.layout.CouiPageColors
import com.itos.coui.layout.CouiPageDefaults
import com.itos.coui.layout.Divider
import com.itos.coui.layout.Group as CouiGroup
import com.itos.coui.layout.Item as CouiItem
import com.itos.coui.switch.Switch as CouiSwitch
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.Text as CouiText
import com.itos.coui.theme.CouiTheme

private const val COSUI_VERSION = "0.3.0"

/**
 * 外观页里的 ColorOS 适配分组。
 *
 * 不再单独开设置页：皮肤、流体云、锁屏歌词、系统入口都挂在「外观」下，
 * 与上游的材质/导航栏设置并列，避免出现两套互相覆盖的外观开关。
 *
 * 当界面风格是 ColorOS 17 时，直接使用 COUI-Kit 的 Group/Item/Switch 渲染，
 * 与系统设置页保持同一套行高、圆角与分隔线；其他风格回退到上游组件。
 */
@Composable
fun CosuiAppearanceSection(model: AuraViewModel) {
    val context = LocalContext.current
    val store = CosuiRuntime.settings ?: return
    val state by store.state.collectAsState()
    val cosui = LocalAppUiStyle.current == AppUiStyle.COSUI

    if (cosui) {
        CosuiNativeSection(model, store, state, context)
        return
    }

    Group(tr("cosui_section", "ColorOS 适配")) {
        SwitchPreference(
            title = tr("cosui_skin", "ColorOS 17 皮肤层"),
            summary = tr("cosui_skin_summary", "在其他界面风格下也套用 COUI-Kit 令牌；界面风格选 ColorOS 17 时自动启用"),
            checked = state.skinEnabled || cosui,
            enabled = !cosui,
        ) { enabled -> store.update { it.copy(skinEnabled = enabled) } }
        Preference(
            title = tr("cosui_apply_accent", "套用 ColorOS 蓝"),
            summary = tr("cosui_apply_accent_summary", "把外观里的自定义主题色写成 COUI 官方蓝 #0080FF，全局生效"),
        ) { applyCosuiAccent(model, context) }
        SwitchPreference(
            title = tr("cosui_fluid_cloud_enable", "同步播放状态到流体云"),
            summary = tr("cosui_fluid_cloud_enable_summary", "持续维护标题/歌手/歌词行/进度并写入 MediaSession extras；拿到 OPPO 泛在服务授权后可直接接 Seedling SDK"),
            checked = state.fluidCloudEnabled,
        ) { enabled -> store.update { it.copy(fluidCloudEnabled = enabled) } }
        Preference(
            title = tr("cosui_fluid_cloud_settings", "流体云通知设置"),
            summary = tr("cosui_fluid_cloud_settings_summary", "总开关在「设置 → 通知与控制中心 → 流体云」，系统按应用白名单接管媒体卡片"),
        ) { openNotificationSettings(context) }
        SwitchPreference(
            title = tr("cosui_lockscreen_lyrics", "ColorOS 锁屏岛歌词"),
            summary = tr("cosui_lockscreen_lyrics_summary", "把歌词写进本应用 MediaSession 的 lyricInfo，由 ColorOS 原生锁屏岛/锁屏歌词页渲染，不改动播放与通知"),
            checked = state.lockscreenLyricsEnabled,
        ) { enabled ->
            store.update { it.copy(lockscreenLyricsEnabled = enabled) }
            if (!enabled) btm.m.auraplayer.cosui.oppo.CosuiLockScreenLyrics.clear(null)
        }
        Preference(
            title = tr("cosui_autostart", "自启动 / 后台运行"),
            summary = tr("cosui_autostart_summary", "ColorOS 会限制三方后台，建议允许自启动并把本应用加入后台运行白名单"),
        ) { openAutoStartSettings(context) }
        Preference(
            title = tr("cosui_battery", "忽略电池优化"),
            summary = if (OppoIntents.isIgnoringBatteryOptimizations(context)) {
                tr("cosui_battery_done", "已忽略电池优化")
            } else {
                tr("cosui_battery_summary", "申请加入电池优化白名单，减少后台播放被冻结")
            },
        ) { requestIgnoreBattery(context) }
        Preference(
            title = tr("cosui_app_details", "应用详情"),
            summary = tr("cosui_app_details_summary", "权限、通知、耗电管理的系统入口"),
        ) { OppoIntents.openAppDetails(context) }
        Preference(
            title = tr("cosui_copy_diagnostics", "复制诊断信息"),
            summary = tr("cosui_copy_diagnostics_summary", "机型、ColorOS 版本、包名、通知与电池状态、当前流体云载荷"),
        ) { copyDiagnostics(context, model) }
    }
}

/** COUI-Kit 原生设置组：与 ColorOS 系统设置的行高、圆角、分隔线完全一致。 */
@Composable
private fun CosuiNativeSection(
    model: AuraViewModel,
    store: CosuiSettings,
    state: CosuiSettings.State,
    context: Context,
) {
    val dark = CouiTheme.isDark
    val colors = CouiPageDefaults.themeColors(dark)

    CouiGroup(title = tr("cosui_section", "ColorOS 适配"), colors = colors) {
        CouiSwitchRow(
            title = tr("cosui_skin", "ColorOS 17 皮肤层"),
            summary = tr("cosui_skin_summary", "在其他界面风格下也套用 COUI-Kit 令牌；界面风格选 ColorOS 17 时自动启用"),
            checked = true,
            enabled = false,
            colors = colors,
            dark = dark,
        ) { }
        Divider(color = colors.divider)
        CouiItemRow(
            title = tr("cosui_apply_accent", "套用 ColorOS 蓝"),
            summary = tr("cosui_apply_accent_summary", "把外观里的自定义主题色写成 COUI 官方蓝 #0080FF，全局生效"),
            colors = colors,
        ) { applyCosuiAccent(model, context) }
        Divider(color = colors.divider)
        CouiSwitchRow(
            title = tr("cosui_fluid_cloud_enable", "同步播放状态到流体云"),
            summary = tr("cosui_fluid_cloud_enable_summary", "持续维护标题/歌手/歌词行/进度并写入 MediaSession extras；拿到 OPPO 泛在服务授权后可直接接 Seedling SDK"),
            checked = state.fluidCloudEnabled,
            colors = colors,
            dark = dark,
        ) { enabled -> store.update { it.copy(fluidCloudEnabled = enabled) } }
        Divider(color = colors.divider)
        CouiItemRow(
            title = tr("cosui_fluid_cloud_settings", "流体云通知设置"),
            summary = tr("cosui_fluid_cloud_settings_summary", "总开关在「设置 → 通知与控制中心 → 流体云」，系统按应用白名单接管媒体卡片"),
            colors = colors,
        ) { openNotificationSettings(context) }
        Divider(color = colors.divider)
        CouiSwitchRow(
            title = tr("cosui_lockscreen_lyrics", "ColorOS 锁屏岛歌词"),
            summary = tr("cosui_lockscreen_lyrics_summary", "把歌词写进本应用 MediaSession 的 lyricInfo，由 ColorOS 原生锁屏岛/锁屏歌词页渲染，不改动播放与通知"),
            checked = state.lockscreenLyricsEnabled,
            colors = colors,
            dark = dark,
        ) { enabled ->
            store.update { it.copy(lockscreenLyricsEnabled = enabled) }
            if (!enabled) btm.m.auraplayer.cosui.oppo.CosuiLockScreenLyrics.clear(null)
        }
        Divider(color = colors.divider)
        CouiItemRow(
            title = tr("cosui_autostart", "自启动 / 后台运行"),
            summary = tr("cosui_autostart_summary", "ColorOS 会限制三方后台，建议允许自启动并把本应用加入后台运行白名单"),
            colors = colors,
        ) { openAutoStartSettings(context) }
        Divider(color = colors.divider)
        CouiItemRow(
            title = tr("cosui_battery", "忽略电池优化"),
            summary = if (OppoIntents.isIgnoringBatteryOptimizations(context)) {
                tr("cosui_battery_done", "已忽略电池优化")
            } else {
                tr("cosui_battery_summary", "申请加入电池优化白名单，减少后台播放被冻结")
            },
            colors = colors,
        ) { requestIgnoreBattery(context) }
        Divider(color = colors.divider)
        CouiItemRow(
            title = tr("cosui_app_details", "应用详情"),
            summary = tr("cosui_app_details_summary", "权限、通知、耗电管理的系统入口"),
            colors = colors,
        ) { OppoIntents.openAppDetails(context) }
        Divider(color = colors.divider)
        CouiItemRow(
            title = tr("cosui_copy_diagnostics", "复制诊断信息"),
            summary = tr("cosui_copy_diagnostics_summary", "机型、ColorOS 版本、包名、通知与电池状态、当前流体云载荷"),
            colors = colors,
        ) { copyDiagnostics(context, model) }
    }
}

@Composable
private fun CouiItemRow(
    title: String,
    summary: String,
    colors: CouiPageColors,
    onClick: () -> Unit,
) {
    CouiItem(
        summary = {
            CouiText(
                text = summary,
                kind = CouiTextKind.PreferenceSummary,
                color = colors.summary,
            )
        },
        onClick = onClick,
    ) {
        CouiText(text = title, kind = CouiTextKind.PreferenceTitle, color = colors.title)
    }
}

@Composable
private fun CouiSwitchRow(
    title: String,
    summary: String,
    checked: Boolean,
    colors: CouiPageColors,
    dark: Boolean,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit,
) {
    CouiItem(
        summary = {
            CouiText(
                text = summary,
                kind = CouiTextKind.PreferenceSummary,
                color = colors.summary,
            )
        },
        trailing = {
            CouiSwitch(
                modifier = Modifier.padding(start = 16.dp),
                checked = checked,
                onCheckedChange = onCheckedChange,
                dark = dark,
                enabled = enabled,
            )
        },
    ) {
        CouiText(text = title, kind = CouiTextKind.PreferenceTitle, color = colors.title)
    }
}

private fun applyCosuiAccent(model: AuraViewModel, context: Context) {
    model.updateSettings { it.copy(color = "custom", customColor = 0xFF0080FF.toInt()) }
    Toast.makeText(context, tr("cosui_apply_accent_done", "已套用 ColorOS 蓝"), Toast.LENGTH_SHORT).show()
}

private fun openNotificationSettings(context: Context) {
    if (!OppoIntents.openNotificationSettings(context)) {
        Toast.makeText(context, tr("cosui_open_failed", "当前系统没有可跳转的设置页"), Toast.LENGTH_SHORT).show()
    }
}

private fun openAutoStartSettings(context: Context) {
    if (!OppoIntents.openAutoStartSettings(context)) {
        Toast.makeText(context, tr("cosui_open_failed", "当前系统没有可跳转的设置页"), Toast.LENGTH_SHORT).show()
    }
}

private fun requestIgnoreBattery(context: Context) {
    if (!OppoIntents.requestIgnoreBatteryOptimizations(context)) {
        Toast.makeText(context, tr("cosui_open_failed", "当前系统没有可跳转的设置页"), Toast.LENGTH_SHORT).show()
    }
}

private fun copyDiagnostics(context: Context, model: AuraViewModel) {
    val store = CosuiRuntime.settings
    val payload = CosuiRuntime.fluidCloud?.payload?.value
    val versionName = runCatching {
        context.packageManager.getPackageInfo(context.packageName, 0).versionName
    }.getOrNull()
    val text = buildString {
        appendLine("auraplayer-cosui $COSUI_VERSION")
        appendLine("app: ${context.packageName} $versionName")
        appendLine("device: ${CosuiDevice.summary()}")
        appendLine("manufacturer/brand/model: ${Build.MANUFACTURER}/${Build.BRAND}/${Build.MODEL}")
        appendLine("coloros: ${CosuiDevice.isColorOs} (${CosuiDevice.romVersion ?: "unknown"})")
        appendLine("skin=${store?.state?.value?.skinEnabled} fluidCloud=${store?.state?.value?.fluidCloudEnabled} lockscreenLyrics=${store?.state?.value?.lockscreenLyricsEnabled}")
        appendLine("batteryOptimized=${OppoIntents.isIgnoringBatteryOptimizations(context)}")
        appendLine("uiStyle=${model.settings.value.uiStyle}")
        appendLine("payload=${payload?.let { "${it.title} / ${it.artist} / ${it.lyricLine} / ${it.positionMs}ms" } ?: "null"}")
        runCatching {
            val app = model.getApplication<btm.m.auraplayer.AuraApplication>()
            btm.m.auraplayer.cosui.CosuiCrashGuard.lastReason(app)?.let { appendLine("lastGuard=$it") }
            btm.m.auraplayer.cosui.CosuiCrashGuard.lastCrash(app)?.let { appendLine("lastCrash:"); appendLine(it) }
        }
    }
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    clipboard?.setPrimaryClip(ClipData.newPlainText("cosui diagnostics", text))
    Toast.makeText(context, tr("cosui_diagnostics_copied", "诊断信息已复制"), Toast.LENGTH_SHORT).show()
}
