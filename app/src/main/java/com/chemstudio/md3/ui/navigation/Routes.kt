package com.chemstudio.md3.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Draw
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.ViewInAr
import androidx.compose.ui.graphics.vector.ImageVector
import kotlinx.serialization.Serializable

/**
 * 类型安全路由定义（遵循 03-Android-Compose/navigation.md：使用 Kotlinx Serialization，禁止字符串拼接路由）。
 */
@Serializable
data object PeriodicRoute

@Serializable
data class ElementDetailRoute(val atomicNumber: Int)

@Serializable
data object SketchRoute

@Serializable
data object Viewer3DRoute

@Serializable
data object ToolkitRoute

@Serializable
data object SettingsRoute

enum class TopDestination(
    val route: Any,
    val label: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector,
) {
    PERIODIC(PeriodicRoute, "周期表", Icons.Outlined.Science, Icons.Filled.Science),
    SKETCH(SketchRoute, "绘图", Icons.Outlined.Draw, Icons.Filled.Draw),
    VIEWER_3D(Viewer3DRoute, "3D 分子", Icons.Outlined.ViewInAr, Icons.Filled.ViewInAr),
    TOOLKIT(ToolkitRoute, "工具箱", Icons.Outlined.Calculate, Icons.Filled.Calculate),
}
