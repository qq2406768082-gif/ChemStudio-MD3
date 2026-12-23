package com.chemstudio.md3

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chemstudio.md3.data.SettingsRepository
import com.chemstudio.md3.ui.ChemStudioApp
import com.chemstudio.md3.ui.theme.ChemStudioTheme

/**
 * 主入口（遵循 03-Android-Compose/window-insets.md & compose-coding-rules.md T2）：
 * - 使用 enableEdgeToEdge() 统一配置沉浸式透明系统栏，无旧式 statusBarColor 代码；
 * - 使用 collectAsStateWithLifecycle() 订阅设置流。
 */
class MainActivity : ComponentActivity() {

    private val settingsRepository by lazy { SettingsRepository(applicationContext) }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            val settings by settingsRepository.settings.collectAsStateWithLifecycle()

            ChemStudioTheme(
                themeMode = settings.themeMode,
                dynamicColor = settings.dynamicColor,
                expressiveMotion = settings.expressiveMotion,
            ) {
                ChemStudioApp(
                    settings = settings,
                    onThemeModeChange = settingsRepository::setThemeMode,
                    onDynamicColorChange = settingsRepository::setDynamicColor,
                    onExpressiveMotionChange = settingsRepository::setExpressiveMotion,
                    onReduceAnimationChange = settingsRepository::setReduceAnimation,
                )
            }
        }
    }
}
