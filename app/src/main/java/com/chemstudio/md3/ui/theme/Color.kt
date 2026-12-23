package com.chemstudio.md3.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.chemstudio.md3.model.ElementCategory

/**
 * 色彩体系（遵循 Android-MD3-Knowledge 03-Android-Compose/color-scheme.md & 07-Development-Rules C1/D1/D2）：
 * - 基于科学蓝青色种子 #006874 通过 Material Theme Builder 色调板规则生成的完整浅/深色方案。
 * - 完整覆盖 surfaceContainerLowest ~ surfaceContainerHighest 五档表面色阶，
 *   视觉层级通过表面色调差体现，不依赖废弃的 surfaceTint。
 * - 深色方案取对应高明度色调，而非浅色反相。
 */
val ChemLightColorScheme = lightColorScheme(
    primary = Color(0xFF006874),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFF9EEFFD),
    onPrimaryContainer = Color(0xFF001F24),
    secondary = Color(0xFF4A6267),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFCDE7EC),
    onSecondaryContainer = Color(0xFF051F23),
    tertiary = Color(0xFF525E7D),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFDAE2FF),
    onTertiaryContainer = Color(0xFF0E1B37),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    background = Color(0xFFF5FAFB),
    onBackground = Color(0xFF171D1E),
    surface = Color(0xFFF5FAFB),
    onSurface = Color(0xFF171D1E),
    surfaceVariant = Color(0xFFDBE4E6),
    onSurfaceVariant = Color(0xFF3F484A),
    outline = Color(0xFF6F797A),
    outlineVariant = Color(0xFFBFC8CA),
    scrim = Color(0xFF000000),
    inverseSurface = Color(0xFF2B3133),
    inverseOnSurface = Color(0xFFECF2F3),
    inversePrimary = Color(0xFF82D3E0),
    surfaceDim = Color(0xFFD5DBDC),
    surfaceBright = Color(0xFFF5FAFB),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFEFF5F6),
    surfaceContainer = Color(0xFFE9EFF0),
    surfaceContainerHigh = Color(0xFFE3E9EA),
    surfaceContainerHighest = Color(0xFFDEE3E5),
)

val ChemDarkColorScheme = darkColorScheme(
    primary = Color(0xFF82D3E0),
    onPrimary = Color(0xFF00363D),
    primaryContainer = Color(0xFF004F58),
    onPrimaryContainer = Color(0xFF9EEFFD),
    secondary = Color(0xFFB1CBD0),
    onSecondary = Color(0xFF1C3438),
    secondaryContainer = Color(0xFF334B4F),
    onSecondaryContainer = Color(0xFFCDE7EC),
    tertiary = Color(0xFFBAC6EA),
    onTertiary = Color(0xFF24304D),
    tertiaryContainer = Color(0xFF3B4664),
    onTertiaryContainer = Color(0xFFDAE2FF),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF0E1415),
    onBackground = Color(0xFFDEE3E5),
    surface = Color(0xFF0E1415),
    onSurface = Color(0xFFDEE3E5),
    surfaceVariant = Color(0xFF3F484A),
    onSurfaceVariant = Color(0xFFBFC8CA),
    outline = Color(0xFF899294),
    outlineVariant = Color(0xFF3F484A),
    scrim = Color(0xFF000000),
    inverseSurface = Color(0xFFDEE3E5),
    inverseOnSurface = Color(0xFF2B3133),
    inversePrimary = Color(0xFF006874),
    surfaceDim = Color(0xFF0E1415),
    surfaceBright = Color(0xFF343A3B),
    surfaceContainerLowest = Color(0xFF090F10),
    surfaceContainerLow = Color(0xFF171D1E),
    surfaceContainer = Color(0xFF1B2122),
    surfaceContainerHigh = Color(0xFF252B2C),
    surfaceContainerHighest = Color(0xFF303637),
)

/**
 * 化学领域扩展语义色对：每组均含成对 container / onContainer 与深浅两套（color-scheme.md）。
 * 本项目化学领域扩展令牌，非 MD3 官方内置角色。
 */
@Immutable
data class ColorPair(
    val container: Color,
    val onContainer: Color,
    val accent: Color,
)

@Immutable
data class ChemExtendedColors(
    val alkaliMetal: ColorPair,
    val alkalineEarth: ColorPair,
    val transitionMetal: ColorPair,
    val postTransitionMetal: ColorPair,
    val metalloid: ColorPair,
    val reactiveNonmetal: ColorPair,
    val halogen: ColorPair,
    val nobleGas: ColorPair,
    val lanthanide: ColorPair,
    val actinide: ColorPair,
    val success: ColorPair,
    val warning: ColorPair,
    val acid: ColorPair,
    val neutral: ColorPair,
    val base: ColorPair,
    val canvasBackground: Color,
    val canvasGrid: Color,
) {
    fun forCategory(category: ElementCategory): ColorPair = when (category) {
        ElementCategory.ALKALI_METAL -> alkaliMetal
        ElementCategory.ALKALINE_EARTH -> alkalineEarth
        ElementCategory.TRANSITION_METAL -> transitionMetal
        ElementCategory.POST_TRANSITION -> postTransitionMetal
        ElementCategory.METALLOID -> metalloid
        ElementCategory.REACTIVE_NONMETAL -> reactiveNonmetal
        ElementCategory.HALOGEN -> halogen
        ElementCategory.NOBLE_GAS -> nobleGas
        ElementCategory.LANTHANIDE -> lanthanide
        ElementCategory.ACTINIDE -> actinide
    }
}

val LightChemExtendedColors = ChemExtendedColors(
    alkaliMetal = ColorPair(Color(0xFFFFDAD6), Color(0xFF410002), Color(0xFFB3261E)),
    alkalineEarth = ColorPair(Color(0xFFFFE0B2), Color(0xFF3E2000), Color(0xFFAD5D00)),
    transitionMetal = ColorPair(Color(0xFFD6E3FF), Color(0xFF001B3E), Color(0xFF2B5EA7)),
    postTransitionMetal = ColorPair(Color(0xFFD0F0EC), Color(0xFF00201E), Color(0xFF1A6E68)),
    metalloid = ColorPair(Color(0xFFCFF2D2), Color(0xFF07210D), Color(0xFF256D34)),
    reactiveNonmetal = ColorPair(Color(0xFFE3F2C1), Color(0xFF1A2600), Color(0xFF4F6B13)),
    halogen = ColorPair(Color(0xFFCDECF9), Color(0xFF001F2A), Color(0xFF006684)),
    nobleGas = ColorPair(Color(0xFFEADDFF), Color(0xFF21005D), Color(0xFF6750A4)),
    lanthanide = ColorPair(Color(0xFFFFD8EC), Color(0xFF3B0027), Color(0xFF98386E)),
    actinide = ColorPair(Color(0xFFFADAE2), Color(0xFF3E001A), Color(0xFF9C3554)),
    success = ColorPair(Color(0xFFC8F0CD), Color(0xFF05210D), Color(0xFF1E6E35)),
    warning = ColorPair(Color(0xFFFFE4B5), Color(0xFF372200), Color(0xFF9A5B00)),
    acid = ColorPair(Color(0xFFFFDAD6), Color(0xFF410002), Color(0xFFBA1A1A)),
    neutral = ColorPair(Color(0xFFCFF2D2), Color(0xFF07210D), Color(0xFF256D34)),
    base = ColorPair(Color(0xFFD6E3FF), Color(0xFF001B3E), Color(0xFF2B5EA7)),
    canvasBackground = Color(0xFFFCFDFE),
    canvasGrid = Color(0xFFDBE4E6),
)

val DarkChemExtendedColors = ChemExtendedColors(
    alkaliMetal = ColorPair(Color(0xFF5C1916), Color(0xFFFFDAD6), Color(0xFFFFB4AB)),
    alkalineEarth = ColorPair(Color(0xFF563200), Color(0xFFFFDCBE), Color(0xFFFFB870)),
    transitionMetal = ColorPair(Color(0xFF1B3A66), Color(0xFFD6E3FF), Color(0xFFA9C7FF)),
    postTransitionMetal = ColorPair(Color(0xFF0E4541), Color(0xFFB5EEE8), Color(0xFF81D5CD)),
    metalloid = ColorPair(Color(0xFF184824), Color(0xFFCFF2D2), Color(0xFF93D89E)),
    reactiveNonmetal = ColorPair(Color(0xFF33470B), Color(0xFFE3F2C1), Color(0xFFBBD485)),
    halogen = ColorPair(Color(0xFF004C64), Color(0xFFCDECF9), Color(0xFF7FD0F0)),
    nobleGas = ColorPair(Color(0xFF46307B), Color(0xFFEADDFF), Color(0xFFD0BCFF)),
    lanthanide = ColorPair(Color(0xFF631E46), Color(0xFFFFD8EC), Color(0xFFFFAFDA)),
    actinide = ColorPair(Color(0xFF661A34), Color(0xFFFFD9E3), Color(0xFFFFB1C7)),
    success = ColorPair(Color(0xFF134B24), Color(0xFFC8F0CD), Color(0xFF8CD99B)),
    warning = ColorPair(Color(0xFF593800), Color(0xFFFFE4B5), Color(0xFFFFC266)),
    acid = ColorPair(Color(0xFF690005), Color(0xFFFFDAD6), Color(0xFFFFB4AB)),
    neutral = ColorPair(Color(0xFF184824), Color(0xFFCFF2D2), Color(0xFF93D89E)),
    base = ColorPair(Color(0xFF1B3A66), Color(0xFFD6E3FF), Color(0xFFA9C7FF)),
    canvasBackground = Color(0xFF121819),
    canvasGrid = Color(0xFF283234),
)

val LocalChemColors = staticCompositionLocalOf { LightChemExtendedColors }
