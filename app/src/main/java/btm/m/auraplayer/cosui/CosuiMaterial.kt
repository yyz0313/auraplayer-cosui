// SPDX-License-Identifier: AGPL-3.0-or-later
package btm.m.auraplayer.cosui

import androidx.compose.ui.graphics.Color
import top.yukonga.miuix.kmp.theme.Colors

/**
 * ColorOS 17 的基础表面色。
 *
 * 这不是“另一套主题引擎”，而是把 COUI 的表面/卡片/分割线色值灌进 Miuix 的
 * [Colors]，这样上游所有页面在 `uiStyle = "cosui"` 时不用改结构就能得到
 * ColorOS 的底色、卡片和圆角观感；强调色沿用用户选择的主题色。
 */
internal fun Colors.withCosuiColors(accent: Color, dark: Boolean): Colors {
    // 取自 COUI-Kit CouiPresets（Light/Dark）的官方表面色，避免自造色值。
    val background = if (dark) Color(0xFF000000) else Color(0xFFF0F1F2)
    val card = if (dark) Color(0xFF1E1E1E) else Color(0xFFFFFFFF)
    val cardAlt = if (dark) Color(0xFF333333) else Color(0xFFF7F8FA)
    val segment = if (dark) Color(0xFF3A3A3A) else Color(0xFFE9EBEF)
    val text = if (dark) Color(0xE6FFFFFF) else Color(0xE6000000)
    val subText = if (dark) Color(0x8AFFFFFF) else Color(0x8A000000)
    val divider = if (dark) Color(0x33FFFFFF) else Color(0x1F000000)
    return copy(
        primary = accent,
        onPrimary = Color.White,
        primaryVariant = accent.copy(alpha = 0.14f),
        onPrimaryVariant = accent,
        disabledPrimary = text.copy(alpha = 0.12f),
        disabledOnPrimary = text.copy(alpha = 0.38f),
        disabledPrimaryButton = text.copy(alpha = 0.12f),
        disabledOnPrimaryButton = text.copy(alpha = 0.38f),
        disabledPrimarySlider = text.copy(alpha = 0.38f),
        primaryContainer = accent.copy(alpha = 0.12f),
        onPrimaryContainer = accent,
        secondary = accent,
        onSecondary = Color.White,
        secondaryVariant = accent.copy(alpha = 0.12f),
        onSecondaryVariant = accent,
        secondaryContainer = accent.copy(alpha = 0.12f),
        onSecondaryContainer = accent,
        secondaryContainerVariant = accent.copy(alpha = 0.08f),
        onSecondaryContainerVariant = accent,
        tertiaryContainer = cardAlt,
        onTertiaryContainer = text,
        tertiaryContainerVariant = cardAlt,
        background = background,
        onBackground = text,
        onBackgroundVariant = subText,
        surface = background,
        onSurface = text,
        surfaceVariant = cardAlt,
        onSurfaceSecondary = subText,
        onSurfaceVariantSummary = subText,
        onSurfaceVariantActions = subText,
        disabledOnSurface = text.copy(alpha = 0.38f),
        surfaceContainer = card,
        onSurfaceContainer = text,
        onSurfaceContainerVariant = subText,
        surfaceContainerHigh = cardAlt,
        onSurfaceContainerHigh = text,
        surfaceContainerHighest = segment,
        onSurfaceContainerHighest = text,
        outline = divider,
        dividerLine = divider,
        sliderKeyPoint = accent.copy(alpha = 0.35f),
        sliderKeyPointForeground = accent,
        sliderBackground = segment,
    )
}
