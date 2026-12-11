// SPDX-License-Identifier: AGPL-3.0-or-later
package btm.m.auraplayer.cosui

import android.os.Build

/**
 * OPPO / OnePlus / realme 设备与 ColorOS 版本识别。
 * 只读取系统属性，不需要任何权限；识别失败时安全降级为“非 ColorOS”。
 */
object CosuiDevice {

    private val OPPO_FAMILY = setOf("oppo", "oneplus", "realme")

    val manufacturer: String = Build.MANUFACTURER.orEmpty()
    val brand: String = Build.BRAND.orEmpty()
    val model: String = Build.MODEL.orEmpty()

    val isOppoFamily: Boolean = manufacturer.lowercase() in OPPO_FAMILY ||
        brand.lowercase() in OPPO_FAMILY

    /** 例如 `ColorOS 16.0.1`、`V15.0.2` 之类的原始 ROM 标识。 */
    val romVersion: String? = systemProperty(
        "ro.build.version.oplusrom",
        "ro.build.version.oplusrom.display",
        "ro.build.version.opporom",
        "ro.build.version.rom",
        "ro.rom.version",
    )

    val isColorOs: Boolean = isOppoFamily || !romVersion.isNullOrBlank()

    fun summary(): String = buildString {
        append(manufacturer.ifBlank { "unknown" })
        append(' ')
        append(model.ifBlank { "unknown" })
        append(" · Android ")
        append(Build.VERSION.RELEASE)
        append(" (API ")
        append(Build.VERSION.SDK_INT)
        append(')')
        if (!romVersion.isNullOrBlank()) {
            append(" · ")
            append(romVersion)
        }
    }

    private fun systemProperty(vararg keys: String): String? = runCatching {
        val clazz = Class.forName("android.os.SystemProperties")
        val get = clazz.getMethod("get", String::class.java)
        keys.firstNotNullOfOrNull { key ->
            (get.invoke(null, key) as? String)?.trim()?.takeIf { it.isNotEmpty() && it != "unknown" }
        }
    }.getOrNull()
}
