package com.chemstudio.md3.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.chemstudio.md3.data.AppSettings
import com.chemstudio.md3.data.Molecule3DLibrary
import com.chemstudio.md3.data.ThemeMode
import com.chemstudio.md3.model.Molecule3D
import com.chemstudio.md3.model.Structure2DPresets
import com.chemstudio.md3.ui.adaptive.WidthClass
import com.chemstudio.md3.ui.adaptive.rememberWidthClass
import com.chemstudio.md3.ui.navigation.ElementDetailRoute
import com.chemstudio.md3.ui.navigation.PeriodicRoute
import com.chemstudio.md3.ui.navigation.SettingsRoute
import com.chemstudio.md3.ui.navigation.SketchRoute
import com.chemstudio.md3.ui.navigation.ToolkitRoute
import com.chemstudio.md3.ui.navigation.TopDestination
import com.chemstudio.md3.ui.navigation.Viewer3DRoute
import com.chemstudio.md3.ui.periodic.ElementDetailScreen
import com.chemstudio.md3.ui.periodic.PeriodicTableScreen
import com.chemstudio.md3.ui.settings.SettingsScreen
import com.chemstudio.md3.ui.sketch.SketchScreen
import com.chemstudio.md3.ui.toolkit.ToolkitScreen
import com.chemstudio.md3.ui.viewer3d.Viewer3DScreen

/**
 * 自适应主外壳（遵循 03-Android-Compose/adaptive-layout.md & navigation.md）：
 * - Compact (<600dp)：底部 NavigationBar；
 * - Medium / Expanded / Large / ExtraLarge (>=600dp)：左侧常驻 NavigationRail；
 * - NavHost 与 navController 保持单一实例，窗口宽度断点变化时绝不重建返回栈。
 */
@Composable
fun ChemStudioApp(
    settings: AppSettings,
    onThemeModeChange: (ThemeMode) -> Unit,
    onDynamicColorChange: (Boolean) -> Unit,
    onExpressiveMotionChange: (Boolean) -> Unit,
    onReduceAnimationChange: (Boolean) -> Unit,
) {
    val navController = rememberNavController()
    val widthClass = rememberWidthClass()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    val isTopLevel = currentDestination?.let { dest ->
        TopDestination.entries.any { dest.hasRoute(it.route::class) }
    } ?: true

    // 跨模块共享协作状态（2D 绘图板 ↔ 3D 分子浏览器 ↔ 分子量计算器）
    var sketchGraph by remember { mutableStateOf(Structure2DPresets.aspirin()) }
    var custom3DMolecule by remember { mutableStateOf<Molecule3D?>(null) }
    var active3DMolecule by remember { mutableStateOf(Molecule3DLibrary.benzene) }
    var pendingFormulaForToolkit by remember { mutableStateOf("") }

    val availableMolecules = remember(custom3DMolecule) {
        val custom = custom3DMolecule
        if (custom != null) listOf(custom) + Molecule3DLibrary.all else Molecule3DLibrary.all
    }

    val navContent: @Composable (Modifier) -> Unit = { hostModifier ->
        NavHost(
            navController = navController,
            startDestination = PeriodicRoute,
            modifier = hostModifier,
        ) {
            composable<PeriodicRoute> {
                PeriodicTableScreen(
                    widthClass = widthClass,
                    reduceAnimation = settings.reduceAnimation,
                    onElementClick = { z ->
                        navController.navigate(ElementDetailRoute(z)) {
                            launchSingleTop = true
                        }
                    },
                    onOpenIn3D = { symbol ->
                        active3DMolecule = Molecule3DLibrary.findForElement(symbol)
                        navController.navigateTopLevel(Viewer3DRoute)
                    },
                    onUseInCalculator = { symbol ->
                        pendingFormulaForToolkit = symbol
                        navController.navigateTopLevel(ToolkitRoute)
                    },
                    onOpenSettings = {
                        navController.navigate(SettingsRoute) { launchSingleTop = true }
                    },
                )
            }

            composable<ElementDetailRoute> { entry ->
                val route: ElementDetailRoute = entry.toRoute()
                ElementDetailScreen(
                    atomicNumber = route.atomicNumber,
                    reduceAnimation = settings.reduceAnimation,
                    onBack = { navController.popBackStack() },
                    onOpenIn3D = { symbol ->
                        active3DMolecule = Molecule3DLibrary.findForElement(symbol)
                        navController.navigateTopLevel(Viewer3DRoute)
                    },
                    onUseInCalculator = { symbol ->
                        pendingFormulaForToolkit = symbol
                        navController.navigateTopLevel(ToolkitRoute)
                    },
                )
            }

            composable<SketchRoute> {
                SketchScreen(
                    graph = sketchGraph,
                    onGraphChange = { sketchGraph = it },
                    onPreviewIn3D = { mol3d ->
                        custom3DMolecule = mol3d
                        active3DMolecule = mol3d
                        navController.navigateTopLevel(Viewer3DRoute)
                    },
                    onOpenSettings = {
                        navController.navigate(SettingsRoute) { launchSingleTop = true }
                    },
                )
            }

            composable<Viewer3DRoute> {
                Viewer3DScreen(
                    selectedMolecule = active3DMolecule,
                    availableMolecules = availableMolecules,
                    widthClass = widthClass,
                    reduceAnimation = settings.reduceAnimation,
                    onSelectMolecule = { active3DMolecule = it },
                    onOpenSettings = {
                        navController.navigate(SettingsRoute) { launchSingleTop = true }
                    },
                )
            }

            composable<ToolkitRoute> {
                ToolkitScreen(
                    initialFormula = pendingFormulaForToolkit,
                    onFormulaUsed = { pendingFormulaForToolkit = "" },
                    onOpenSettings = {
                        navController.navigate(SettingsRoute) { launchSingleTop = true }
                    },
                )
            }

            composable<SettingsRoute> {
                SettingsScreen(
                    settings = settings,
                    widthClass = widthClass,
                    onThemeModeChange = onThemeModeChange,
                    onDynamicColorChange = onDynamicColorChange,
                    onExpressiveMotionChange = onExpressiveMotionChange,
                    onReduceAnimationChange = onReduceAnimationChange,
                    onBack = { navController.popBackStack() },
                )
            }
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.surface,
    ) {
        if (widthClass == WidthClass.Compact) {
            Scaffold(
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                bottomBar = {
                    if (isTopLevel) {
                        NavigationBar {
                            TopDestination.entries.forEach { dest ->
                                val selected = currentDestination?.hasRoute(dest.route::class) == true
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navController.navigateTopLevel(dest.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.icon,
                                            contentDescription = null,
                                        )
                                    },
                                    label = { Text(dest.label) },
                                )
                            }
                        }
                    }
                },
            ) { padding ->
                navContent(
                    Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .consumeWindowInsets(padding),
                )
            }
        } else {
            Row(modifier = Modifier.fillMaxSize()) {
                NavigationRail(modifier = Modifier.fillMaxHeight()) {
                    TopDestination.entries.forEach { dest ->
                        val selected = currentDestination?.hasRoute(dest.route::class) == true
                        NavigationRailItem(
                            selected = selected,
                            onClick = { navController.navigateTopLevel(dest.route) },
                            icon = {
                                Icon(
                                    imageVector = if (selected) dest.selectedIcon else dest.icon,
                                    contentDescription = null,
                                )
                            },
                            label = { Text(dest.label) },
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                ) {
                    navContent(Modifier.fillMaxSize())
                }
            }
        }
    }
}

private fun NavHostController.navigateTopLevel(route: Any) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}
