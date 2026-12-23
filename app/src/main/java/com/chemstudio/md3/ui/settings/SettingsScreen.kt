package com.chemstudio.md3.ui.settings

import android.content.res.Configuration
import android.os.Build
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.chemstudio.md3.data.AppSettings
import com.chemstudio.md3.data.ThemeMode
import com.chemstudio.md3.ui.adaptive.WidthClass
import com.chemstudio.md3.ui.theme.ChemStudioTheme
import com.chemstudio.md3.ui.theme.LocalSpacing

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settings: AppSettings,
    widthClass: WidthClass,
    onThemeModeChange: (ThemeMode) -> Unit,
    onDynamicColorChange: (Boolean) -> Unit,
    onExpressiveMotionChange: (Boolean) -> Unit,
    onReduceAnimationChange: (Boolean) -> Unit,
    onBack: () -> Unit,
) {
    val spacing = LocalSpacing.current
    val supportsDynamic = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("外观与规范设置", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "返回上一页",
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
            )
        },
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(spacing.lg),
                verticalArrangement = Arrangement.spacedBy(spacing.lg),
            ) {
                item(key = "theme_card") {
                    Card(
                        shape = MaterialTheme.shapes.extraLarge,
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(spacing.lg),
                            verticalArrangement = Arrangement.spacedBy(spacing.md),
                        ) {
                            Text("主题模式（深浅色双套验证）", style = MaterialTheme.typography.titleMedium)
                            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                                ThemeMode.entries.forEachIndexed { idx, mode ->
                                    SegmentedButton(
                                        selected = settings.themeMode == mode,
                                        onClick = { onThemeModeChange(mode) },
                                        shape = SegmentedButtonDefaults.itemShape(
                                            index = idx,
                                            count = ThemeMode.entries.size,
                                        ),
                                        label = { Text(mode.label) },
                                    )
                                }
                            }

                            HorizontalDivider()

                            SettingSwitchRow(
                                title = "Material You 动态取色",
                                subtitle = if (supportsDynamic) {
                                    "开启后从系统壁纸提取配色；关闭时回退至科学蓝青静态色调板"
                                } else {
                                    "当前系统低于 Android 12，已自动使用完整科学蓝青静态回退方案"
                                },
                                checked = settings.dynamicColor && supportsDynamic,
                                enabled = supportsDynamic,
                                onCheckedChange = onDynamicColorChange,
                            )

                            HorizontalDivider()

                            SettingSwitchRow(
                                title = "Expressive 弹簧动效方案",
                                subtitle = "开启使用 Material 3 1.5.0 Expressive 欠阻尼弹簧；关闭切回 Standard 标准弹簧",
                                checked = settings.expressiveMotion,
                                onCheckedChange = onExpressiveMotionChange,
                            )

                            HorizontalDivider()

                            SettingSwitchRow(
                                title = "减少连续动效（无障碍）",
                                subtitle = "暂停玻尔电子轨道与 3D 分子自动旋转，仍支持手动交互查看",
                                checked = settings.reduceAnimation,
                                onCheckedChange = onReduceAnimationChange,
                            )
                        }
                    }
                }

                item(key = "md3_info") {
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainer,
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(spacing.lg),
                            verticalArrangement = Arrangement.spacedBy(spacing.sm),
                        ) {
                            Text("Android-MD3-Knowledge 合规信息", style = MaterialTheme.typography.titleMedium)
                            InfoLine("设计规范基准", "lwhhz/Android-MD3-Knowledge (2026-12)")
                            InfoLine("依赖基线", "Compose BOM 2026.12.00 · Material 3 1.5.0")
                            InfoLine("当前窗口宽度断点", widthClass.name)
                            InfoLine("形状体系", "MD3 十档圆角 (0/4/8/12/16/20/28/32/48/Full)")
                            InfoLine("系统栏适配", "enableEdgeToEdge() + WindowInsets 消费")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    enabled: Boolean = true,
) {
    val spacing = LocalSpacing.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(spacing.md),
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(spacing.xxs),
        ) {
            Text(text = title, style = MaterialTheme.typography.titleSmall)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
        )
    }
}

@Composable
private fun InfoLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Preview(name = "设置·浅色", showBackground = true)
@Preview(name = "设置·深色", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SettingsPreview() {
    ChemStudioTheme(dynamicColor = false) {
        SettingsScreen(
            settings = AppSettings(),
            widthClass = WidthClass.Compact,
            onThemeModeChange = {},
            onDynamicColorChange = {},
            onExpressiveMotionChange = {},
            onReduceAnimationChange = {},
            onBack = {},
        )
    }
}
