// SPDX-License-Identifier: AGPL-3.0-or-later
package btm.m.auraplayer.cosui.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.MutableStateFlow
import btm.m.auraplayer.AuraViewModel
import btm.m.auraplayer.cosui.CosuiDevice
import btm.m.auraplayer.cosui.CosuiRuntime
import btm.m.auraplayer.cosui.LocalCosuiTokens
import btm.m.auraplayer.cosui.oppo.FluidCloudPayload
import btm.m.auraplayer.cosui.oppo.OppoIntents
import btm.m.auraplayer.ui.Group
import btm.m.auraplayer.ui.Preference
import btm.m.auraplayer.ui.SwitchPreference
import btm.m.auraplayer.ui.tr
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

private val EmptyPayload = MutableStateFlow<FluidCloudPayload?>(null)

private const val COSUI_VERSION = "0.1.0"

/**
 * 设置 → ColorOS 适配。
 *
 * 页面本身走上游的 Preference/SwitchPreference 组件（保证三套界面风格都正常），
 * 配色与圆角来自 [LocalCosuiTokens]，开启皮肤后即使用 COUI-Kit 的 ColorOS 令牌。
 */
@Composable
fun CosuiSettingsPage(model: AuraViewModel, padding: PaddingValues) {
    val context = LocalContext.current
    val store = CosuiRuntime.settings
    if (store == null) {
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = padding,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Group(tr("cosui_settings", "ColorOS 适配")) {
                    Text(
                        text = tr("cosui_not_ready", "适配层尚未初始化，请重启应用后重试。"),
                        modifier = Modifier.padding(16.dp),
                        style = MiuixTheme.textStyles.body2,
                    )
                }
            }
        }
        return
    }

    val state by store.state.collectAsState()
    val controller = CosuiRuntime.fluidCloud
    val payload by (controller?.payload ?: EmptyPayload).collectAsState()
    val tokens = LocalCosuiTokens.current

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = padding,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(tokens.cardCorner))
                    .background(tokens.container)
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = tr("cosui_hero_title", "ColorOS 适配"),
                        style = MiuixTheme.textStyles.title3,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = "  cosui $COSUI_VERSION",
                        style = MiuixTheme.textStyles.footnote1,
                        color = tokens.onSurfaceVariant,
                    )
                }
                Text(
                    text = CosuiDevice.summary(),
                    style = MiuixTheme.textStyles.body2,
                    color = tokens.onSurfaceVariant,
                )
                Text(
                    text = if (CosuiDevice.isColorOs) {
                        tr("cosui_device_detected", "已识别为 ColorOS 设备，可使用下面的系统适配入口。")
                    } else {
                        tr("cosui_device_generic", "当前不是 OPPO/OnePlus/realme 设备，系统入口会自动回退到标准设置页。")
                    },
                    style = MiuixTheme.textStyles.footnote1,
                    color = tokens.onSurfaceVariant,
                )
            }
        }

        item {
            Group(tr("cosui_status", "运行状态")) {
                InfoRow(tr("cosui_status_playback", "当前播放"), payload?.let { it.title.ifBlank { "-" } } ?: tr("cosui_status_idle", "未在播放"))
                InfoRow(tr("cosui_status_lyric", "当前歌词行"), payload?.lyricLine?.takeIf { it.isNotBlank() } ?: "-")
                InfoRow(tr("cosui_status_fluid", "流体云同步"), if (state.fluidCloudEnabled) tr("cosui_on", "已开启") else tr("cosui_off", "已关闭"))
                InfoRow(tr("cosui_status_screen_lyrics", "锁屏歌词"), if (state.lockscreenLyricsEnabled) tr("cosui_on", "已开启") else tr("cosui_off", "已关闭"))
                InfoRow(tr("cosui_status_skin", "ColorOS 皮肤"), if (state.skinEnabled) tr("cosui_on", "已开启") else tr("cosui_off", "已关闭"))
            }
        }

        item {
            Group(tr("cosui_appearance", "外观")) {
                SwitchPreference(
                    title = tr("cosui_skin", "ColorOS 皮肤层"),
                    summary = tr("cosui_skin_summary", "用 COUI-Kit 承载 ColorOS 17 令牌（强调色、卡片圆角、表面色），新页面优先使用这套令牌"),
                    checked = state.skinEnabled,
                ) { enabled -> store.update { it.copy(skinEnabled = enabled) } }
                Preference(
                    title = tr("cosui_apply_accent", "套用 ColorOS 蓝"),
                    summary = tr("cosui_apply_accent_summary", "把外观里的自定义主题色写成 ColorOS 品牌蓝 #0A59F7，全局生效"),
                ) {
                    model.settings.update { it.copy(color = "custom", customColor = 0xFF0A59F7.toInt()) }
                    Toast.makeText(context, tr("cosui_apply_accent_done", "已套用 ColorOS 蓝"), Toast.LENGTH_SHORT).show()
                }
            }
        }

        item {
            Group(tr("cosui_fluid_cloud", "流体云")) {
                SwitchPreference(
                    title = tr("cosui_fluid_cloud_enable", "把播放状态同步给流体云后端"),
                    summary = tr("cosui_fluid_cloud_enable_summary", "持续维护标题/歌手/歌词行/进度，并写入 MediaSession extras；拿到 OPPO 泛在服务授权后可直接接 Seedling SDK"),
                    checked = state.fluidCloudEnabled,
                ) { enabled -> store.update { it.copy(fluidCloudEnabled = enabled) } }
                Preference(
                    title = tr("cosui_fluid_cloud_settings", "打开通知设置"),
                    summary = tr("cosui_fluid_cloud_settings_summary", "流体云总开关在「设置 → 通知与控制中心 → 流体云」，系统按应用白名单接管媒体卡片"),
                ) {
                    if (!OppoIntents.openNotificationSettings(context)) {
                        Toast.makeText(context, tr("cosui_open_failed", "当前系统没有可跳转的设置页"), Toast.LENGTH_SHORT).show()
                    }
                }
                Text(
                    text = tr(
                        "cosui_fluid_cloud_note",
                        "说明：状态栏媒体胶囊由系统组件 com.oplus.mediacontroller 按白名单渲染，普通三方包名无法自行唤起；本仓库预留 FluidCloudBackend 接口，用于接入 OPPO 官方授权的泛在服务卡片。",
                    ),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    style = MiuixTheme.textStyles.footnote1,
                    color = tokens.onSurfaceVariant,
                )
            }
        }

        item {
            Group(tr("cosui_lockscreen", "锁屏")) {
                SwitchPreference(
                    title = tr("cosui_lockscreen_lyrics", "锁屏歌词（通用方案）"),
                    summary = tr("cosui_lockscreen_lyrics_summary", "仅息屏/锁屏时用一条低优先级通知显示当前歌词行，解锁后自动消失；非 ColorOS 锁屏岛歌词"),
                    checked = state.lockscreenLyricsEnabled,
                ) { enabled ->
                    store.update { it.copy(lockscreenLyricsEnabled = enabled) }
                    if (enabled) {
                        Toast.makeText(context, tr("cosui_lockscreen_hint", "锁屏并息屏后生效，需要通知权限"), Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }

        item {
            Group(tr("cosui_system", "系统适配")) {
                Preference(
                    title = tr("cosui_autostart", "自启动 / 后台运行"),
                    summary = tr("cosui_autostart_summary", "ColorOS 会限制三方后台，建议允许自启动并把本应用加入后台运行白名单"),
                ) {
                    if (!OppoIntents.openAutoStartSettings(context)) {
                        Toast.makeText(context, tr("cosui_open_failed", "当前系统没有可跳转的设置页"), Toast.LENGTH_SHORT).show()
                    }
                }
                Preference(
                    title = tr("cosui_battery", "忽略电池优化"),
                    summary = if (OppoIntents.isIgnoringBatteryOptimizations(context)) {
                        tr("cosui_battery_done", "已忽略电池优化")
                    } else {
                        tr("cosui_battery_summary", "申请加入电池优化白名单，减少后台播放被冻结")
                    },
                ) {
                    if (!OppoIntents.requestIgnoreBatteryOptimizations(context)) {
                        Toast.makeText(context, tr("cosui_open_failed", "当前系统没有可跳转的设置页"), Toast.LENGTH_SHORT).show()
                    }
                }
                Preference(
                    title = tr("cosui_app_details", "应用详情"),
                    summary = tr("cosui_app_details_summary", "权限、通知、耗电管理的系统入口"),
                ) { OppoIntents.openAppDetails(context) }
            }
        }

        item {
            Group(tr("cosui_diagnostics", "诊断")) {
                Preference(
                    title = tr("cosui_copy_diagnostics", "复制诊断信息"),
                    summary = tr("cosui_copy_diagnostics_summary", "机型、ColorOS 版本、包名、通知与电池状态、当前流体云载荷"),
                ) { copyDiagnostics(context, model) }
            }
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(end = 4.dp),
            style = MiuixTheme.textStyles.body2,
        )
        Text(
            text = value,
            modifier = Modifier.weight(1f),
            style = MiuixTheme.textStyles.body2,
            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
        )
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
    }
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    clipboard?.setPrimaryClip(ClipData.newPlainText("cosui diagnostics", text))
    Toast.makeText(context, tr("cosui_diagnostics_copied", "诊断信息已复制"), Toast.LENGTH_SHORT).show()
}
