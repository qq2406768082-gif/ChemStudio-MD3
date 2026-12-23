package com.chemstudio.md3.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Typography
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalContext
import com.chemstudio.md3.data.ThemeMode

/**
 * 应用唯一主题入口（遵循 compose-coding-rules.md C1/C2/C3 & material-theme.md）：
 * 1. 动态色三条路径齐全：开启且 API 31+ → 系统动态色；关闭或 API < 31 → 完整科学蓝青色调板。
 * 2. 动效使用 Material 3 1.5.0 弹簧物理系统（Expressive / Standard 可切换）。
 * 3. 扩展化学语义色与间距令牌通过 staticCompositionLocalOf 注入。
 * 4. 字体完全沿用 M3 官方字阶（含 1.5.0 *Emphasized），保留系统字体缩放能力。
 */
@Composable
fun ChemStudioTheme(
    themeMode: ThemeMode = ThemeMode.System,
    dynamicColor: Boolean = true,
    expressiveMotion: Boolean = true,
    content: @Composable () -> Unit,
) {
    val darkTheme = when (themeMode) {
        ThemeMode.System -> isSystemInDarkTheme()
        ThemeMode.Light -> false
        ThemeMode.Dark -> true
    }

    val context = LocalContext.current
    val colorScheme: ColorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> ChemDarkColorScheme
        else -> ChemLightColorScheme
    }

    val chemColors = if (darkTheme) DarkChemExtendedColors else LightChemExtendedColors

    MaterialTheme(
        colorScheme = colorScheme,
        shapes = ChemShapes,
        typography = Typography(),
        motionScheme = if (expressiveMotion) MotionScheme.expressive() else MotionScheme.standard(),
    ) {
        CompositionLocalProvider(
            LocalSpacing provides ChemSpacing(),
            LocalChemColors provides chemColors,
            content = content,
        )
    }
}
