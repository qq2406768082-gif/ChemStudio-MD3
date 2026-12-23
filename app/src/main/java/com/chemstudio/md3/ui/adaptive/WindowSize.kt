package com.chemstudio.md3.ui.adaptive

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.dp

/**
 * Material 3 五档窗口宽度断点（遵循 03-Android-Compose/adaptive-layout.md）：
 * 左闭右开：Compact <600 / Medium 600–839 / Expanded 840–1199 / Large 1200–1599 / ExtraLarge >=1600。
 * 仅依据当前窗口可用宽度判断，绝不按设备型号硬编码（D3）。
 */
enum class WidthClass {
    Compact,
    Medium,
    Expanded,
    Large,
    ExtraLarge;

    val isAtLeastMedium: Boolean get() = this != Compact
    val isAtLeastExpanded: Boolean get() = this == Expanded || this == Large || this == ExtraLarge
}

@Composable
fun rememberWidthClass(): WidthClass {
    val density = LocalDensity.current
    val widthPx = LocalWindowInfo.current.containerSize.width
    val width = with(density) { widthPx.toDp() }
    return when {
        width < 600.dp -> WidthClass.Compact
        width < 840.dp -> WidthClass.Medium
        width < 1200.dp -> WidthClass.Expanded
        width < 1600.dp -> WidthClass.Large
        else -> WidthClass.ExtraLarge
    }
}
