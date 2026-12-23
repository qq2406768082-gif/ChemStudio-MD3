package com.chemstudio.md3.ui.viewer3d

import androidx.compose.ui.graphics.Color
import kotlin.math.cos
import kotlin.math.sin

data class Vec3(val x: Float, val y: Float, val z: Float)

data class ProjectedAtom(
    val index: Int,
    val symbol: String,
    val screenX: Float,
    val screenY: Float,
    val depth: Float,
    val scale: Float,
    val radiusPx: Float,
)

enum class RenderStyle3D(val labelZh: String) {
    BALL_AND_STICK("球棍模型"),
    SPACE_FILLING("空间填充"),
    WIREFRAME("线框模型"),
}

/**
 * 纯 Kotlin 3D 分子投影与 CPK 色彩半径计算引擎（零原生依赖，支持单元测试验证）。
 */
object Molecule3DEngine {

    fun rotate(v: Vec3, yawRad: Float, pitchRad: Float): Vec3 {
        val cy = cos(yawRad)
        val sy = sin(yawRad)
        // 绕 Y 轴旋转 (Yaw)
        val x1 = v.x * cy + v.z * sy
        val z1 = -v.x * sy + v.z * cy

        val cp = cos(pitchRad)
        val sp = sin(pitchRad)
        // 绕 X 轴旋转 (Pitch)
        val y2 = v.y * cp - z1 * sp
        val z2 = v.y * sp + z1 * cp
        return Vec3(x1, y2, z2)
    }

    fun project(
        rotated: Vec3,
        centerX: Float,
        centerY: Float,
        baseScale: Float,
        cameraDistance: Float = 10.5f,
    ): Triple<Float, Float, Float> {
        val perspective = cameraDistance / (cameraDistance - rotated.z).coerceAtLeast(2.0f)
        val sx = centerX + rotated.x * baseScale * perspective
        val sy = centerY - rotated.y * baseScale * perspective
        return Triple(sx, sy, perspective)
    }

    /** 标准 CPK 化学元素配色方案 */
    fun cpkColor(symbol: String): Color = when (symbol) {
        "H" -> Color(0xFFE8EEF2)
        "C" -> Color(0xFF45525B)
        "N" -> Color(0xFF2962FF)
        "O" -> Color(0xFFE53935)
        "S" -> Color(0xFFFBC02D)
        "P" -> Color(0xFFFB8C00)
        "F" -> Color(0xFF66BB6A)
        "Cl" -> Color(0xFF2E7D32)
        "Br" -> Color(0xFF8D3B2B)
        "I" -> Color(0xFF7B1FA2)
        "B" -> Color(0xFFF06292)
        "Si" -> Color(0xFF90A4AE)
        else -> Color(0xFF00838F)
    }

    /** 原子视觉基准半径（Ångström 比例） */
    fun atomicRadius(symbol: String, style: RenderStyle3D): Float {
        val vdw = when (symbol) {
            "H" -> 1.10f
            "C" -> 1.65f
            "N" -> 1.55f
            "O" -> 1.50f
            "S" -> 1.80f
            "P" -> 1.80f
            "F" -> 1.45f
            "Cl" -> 1.75f
            "Br" -> 1.85f
            else -> 1.65f
        }
        return when (style) {
            RenderStyle3D.BALL_AND_STICK -> vdw * 0.28f
            RenderStyle3D.SPACE_FILLING -> vdw * 0.78f
            RenderStyle3D.WIREFRAME -> 0.14f
        }
    }
}
