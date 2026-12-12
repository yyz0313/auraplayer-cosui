// SPDX-License-Identifier: AGPL-3.0-or-later
package btm.m.auraplayer.cosui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.itos.coui.theme.CouiColorScheme
import com.itos.coui.theme.CouiPresets
import com.itos.coui.theme.CouiTheme
import btm.m.auraplayer.ui.AppUiStyle
import btm.m.auraplayer.ui.LocalAppUiStyle
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * ColorOS 17 语义令牌。
 *
 * 这里只放“跨页面复用”的少量令牌，避免把上游的主题体系整包重写；
 * 新页面（以及后续逐页迁移的页面）从这里取色和圆角，保证观感一致。
 */
@Immutable
data class CosuiTokens(
    val dark: Boolean,
    val accent: Color,
    val onAccent: Color,
    val surface: Color,
    val container: Color,
    val onSurface: Color,
    val onSurfaceVariant: Color,
    val outline: Color,
    val cardCorner: Dp = 22.dp,
    val controlCorner: Dp = 16.dp,
    val pillCorner: Dp = 999.dp,
)

val LocalCosuiTokens = staticCompositionLocalOf {
    CosuiTokens(
        dark = false,
        accent = Color(0xFF0080FF),
        onAccent = Color.White,
        surface = Color(0xFFF7F8FA),
        container = Color.White,
        onSurface = Color(0xE6000000),
        onSurfaceVariant = Color(0x8A000000),
        outline = Color(0x1F000000),
    )
}

/**
 * 皮肤层入口：`skinEnabled` 打开时，用 COUI-Kit 的主题包住宿主内容，
 * 同时把 ColorOS 令牌放进 [LocalCosuiTokens]。
 *
 * 注意：这是“增量皮肤”，不是把上游所有页面一次性重写。
 * 上游组件仍然按 MIUIX/Material/One 三套各自的规则渲染，新页面优先使用本令牌；
 * 逐页迁移清单见 docs/ADAPTATION.md。
 */
@Composable
fun ProvideCosuiSkin(content: @Composable () -> Unit) {
    val store = CosuiRuntime.settings
    if (store == null) {
        content()
        return
    }
    val state by store.state.collectAsState()
    val scheme = MiuixTheme.colorScheme
    val dark = scheme.surface.luminance() < 0.5f
    val tokens = remember(scheme, dark) {
        CosuiTokens(
            dark = dark,
            accent = if (dark) CouiPresets.Dark.accent else CouiPresets.Light.accent,
            onAccent = Color.White,
            surface = scheme.surface,
            container = scheme.surfaceContainer,
            onSurface = scheme.onSurface,
            onSurfaceVariant = scheme.onSurfaceVariantSummary,
            outline = scheme.outline,
        )
    }
    CompositionLocalProvider(LocalCosuiTokens provides tokens) {
        if (state.skinEnabled || LocalAppUiStyle.current == AppUiStyle.COSUI) {
            CouiTheme(
                darkTheme = dark,
                colorScheme = CouiColorScheme(
                    accent = tokens.accent,
                    onAccent = tokens.onAccent,
                    surface = tokens.surface,
                    container = tokens.container,
                    onSurface = tokens.onSurface,
                    onSurfaceVariant = tokens.onSurfaceVariant,
                    outlineVariant = tokens.outline,
                    background = tokens.surface,
                    card = tokens.container,
                ),
                materialTint = if (dark) Color.Transparent else scheme.surface,
                content = content,
            )
        } else {
            content()
        }
    }
}
