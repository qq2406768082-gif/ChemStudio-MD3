package com.chemstudio.md3.ui.periodic

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.chemstudio.md3.model.ChemicalElement
import com.chemstudio.md3.ui.theme.LocalChemColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * 玻尔原子电子层可视化组件：
 * - 按元素真实 shells（如 Cu: 2, 8, 18, 1）绘制同心轨道与价电子；
 * - 支持 reduceAnimation（关闭连续旋转但保留清晰静态轨道结构，符合 C5 减少动效要求）；
 * - 颜色均来自主题语义角色与 LocalChemColors。
 */
@Composable
fun BohrAtomCanvas(
    element: ChemicalElement,
    reduceAnimation: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 156.dp,
) {
    val categoryColors = LocalChemColors.current.forCategory(element.category)
    val orbitColor = categoryColors.onContainer.copy(alpha = 0.24f)
    val innerElectronColor = categoryColors.accent
    val valenceElectronColor = MaterialTheme.colorScheme.primary
    val nucleusBg = categoryColors.accent

    val phase = if (reduceAnimation) {
        0f
    } else {
        val transition = rememberInfiniteTransition(label = "bohr_orbit")
        val animated by transition.animateFloat(
            initialValue = 0f,
            targetValue = (2.0 * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 16000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "orbit_angle",
        )
        animated
    }

    Box(
        modifier = modifier
            .size(size)
            .semantics {
                contentDescription = "${element.nameZh} 原子核外电子排布，共 ${element.shells.size} 层：${element.shells.joinToString("-")}"
            },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(this.size.width / 2f, this.size.height / 2f)
            val maxRadius = (this.size.minDimension / 2f) - 8.dp.toPx()
            val nucleusRadius = (this.size.minDimension * 0.145f).coerceAtLeast(16.dp.toPx())
            val shellCount = element.shells.size.coerceAtLeast(1)

            // 柔和核光晕
            drawCircle(
                color = nucleusBg.copy(alpha = 0.16f),
                radius = nucleusRadius * 1.4f,
                center = center,
            )
            // 原子核本体
            drawCircle(
                color = nucleusBg,
                radius = nucleusRadius,
                center = center,
            )

            // 电子层与电子点
            val usableSpan = (maxRadius - nucleusRadius - 10.dp.toPx()).coerceAtLeast(12.dp.toPx())
            element.shells.forEachIndexed { index, electronCount ->
                val fraction = (index + 1).toFloat() / shellCount.toFloat()
                val r = nucleusRadius + 10.dp.toPx() + usableSpan * fraction
                val isValence = index == element.shells.lastIndex

                drawCircle(
                    color = if (isValence) orbitColor.copy(alpha = 0.42f) else orbitColor,
                    radius = r,
                    center = center,
                    style = Stroke(width = if (isValence) 1.6.dp.toPx() else 1.dp.toPx()),
                )

                val direction = if (index % 2 == 0) 1f else -1f
                val speedFactor = (1.6f - index * 0.16f).coerceAtLeast(0.45f)
                val baseAngle = phase * direction * speedFactor
                val electronRadius = if (isValence) 3.8.dp.toPx() else 2.8.dp.toPx()
                val dotColor: Color = if (isValence) valenceElectronColor else innerElectronColor

                for (e in 0 until electronCount) {
                    val theta = baseAngle + (2.0 * PI * e / electronCount).toFloat()
                    val pos = Offset(
                        x = center.x + r * cos(theta),
                        y = center.y + r * sin(theta),
                    )
                    drawCircle(
                        color = dotColor,
                        radius = electronRadius,
                        center = pos,
                    )
                }
            }
        }

        Text(
            text = element.symbol,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.surface,
        )
    }
}
