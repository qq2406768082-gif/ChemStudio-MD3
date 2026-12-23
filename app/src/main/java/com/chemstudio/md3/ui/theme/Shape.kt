package com.chemstudio.md3.ui.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.dp

/**
 * Material 3 十档形状系统（遵循 01-Foundations/shape-system.md）：
 * 0 / 4 / 8 / 12 / 16 / 20 / 28 / 32 / 48dp + full。
 * Material3 1.5.0 Stable 主构造器支持八档（含 largeIncreased / extraLargeIncreased / extraExtraLarge），
 * None 与 Full 通过 ChemShapeTokens 统一引用，避免组件内裸写非档位圆角。
 */
val ChemShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    largeIncreased = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
    extraLargeIncreased = RoundedCornerShape(32.dp),
    extraExtraLarge = RoundedCornerShape(48.dp),
)

object ChemShapeTokens {
    val none = RectangleShape
    val full = CircleShape

    /** 非对称顶部圆角：用于底部抽屉与贴底面板（同一十档体系作用在顶部两角） */
    val extraLargeTop = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    val largeTop = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
}
