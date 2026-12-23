package com.chemstudio.md3.ui.periodic

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.ViewInAr
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.chemstudio.md3.data.PeriodicTableData
import com.chemstudio.md3.model.ChemicalElement
import com.chemstudio.md3.ui.theme.ChemStudioTheme
import com.chemstudio.md3.ui.theme.LocalChemColors
import com.chemstudio.md3.ui.theme.LocalSpacing
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ElementDetailScreen(
    atomicNumber: Int,
    reduceAnimation: Boolean,
    onBack: () -> Unit,
    onOpenIn3D: (String) -> Unit,
    onUseInCalculator: (String) -> Unit,
) {
    val element = PeriodicTableData.byNumber[atomicNumber] ?: PeriodicTableData.elements.first()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "${element.nameZh} · ${element.symbol}",
                        style = MaterialTheme.typography.titleLarge,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "返回元素周期表",
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                ),
            )
        },
    ) { padding ->
        ElementDetailContent(
            element = element,
            reduceAnimation = reduceAnimation,
            onOpenIn3D = onOpenIn3D,
            onUseInCalculator = onUseInCalculator,
            contentPadding = padding,
            modifier = Modifier.fillMaxSize(),
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ElementDetailContent(
    element: ChemicalElement,
    reduceAnimation: Boolean,
    onOpenIn3D: (String) -> Unit,
    onUseInCalculator: (String) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp),
) {
    val spacing = LocalSpacing.current
    val catColors = LocalChemColors.current.forCategory(element.category)

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(
            start = spacing.lg,
            end = spacing.lg,
            top = contentPadding.calculateTopPadding() + spacing.sm,
            bottom = contentPadding.calculateBottomPadding() + spacing.xl,
        ),
        verticalArrangement = Arrangement.spacedBy(spacing.lg),
    ) {
        // 1. 英雄概览卡片：外层 extraLarge (28dp)，色彩使用类别容器对，提供色块+文字双重语义（F2）
        item(key = "hero") {
            Surface(
                shape = MaterialTheme.shapes.extraLarge,
                color = catColors.container,
                contentColor = catColors.onContainer,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(spacing.xl),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(spacing.xs),
                    ) {
                        Text(
                            text = "原子序数 #${element.atomicNumber} · ${element.block} 区",
                            style = MaterialTheme.typography.labelLarge,
                            color = catColors.onContainer.copy(alpha = 0.8f),
                        )
                        Text(
                            text = element.symbol,
                            style = MaterialTheme.typography.displayMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "${element.nameZh} (${element.nameEn})",
                            style = MaterialTheme.typography.titleLarge,
                        )
                        Spacer(Modifier.height(spacing.xs))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                            verticalArrangement = Arrangement.spacedBy(spacing.xs),
                        ) {
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = catColors.accent.copy(alpha = 0.18f),
                            ) {
                                Text(
                                    text = element.category.labelZh,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = catColors.onContainer,
                                    modifier = Modifier.padding(
                                        horizontal = spacing.sm,
                                        vertical = spacing.xs,
                                    ),
                                )
                            }
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = catColors.accent.copy(alpha = 0.18f),
                            ) {
                                Text(
                                    text = "常温：${element.state.labelZh}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = catColors.onContainer,
                                    modifier = Modifier.padding(
                                        horizontal = spacing.sm,
                                        vertical = spacing.xs,
                                    ),
                                )
                            }
                        }
                    }

                    Spacer(Modifier.width(spacing.md))

                    BohrAtomCanvas(
                        element = element,
                        reduceAnimation = reduceAnimation,
                        size = 132.dp,
                    )
                }
            }
        }

        // 2. 快捷操作区：遵循 B2 突出一个主操作 + 一个次操作
        item(key = "actions") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.md),
            ) {
                Button(
                    onClick = { onOpenIn3D(element.symbol) },
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ViewInAr,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(spacing.sm))
                    Text("3D 相关分子")
                }

                FilledTonalButton(
                    onClick = { onUseInCalculator(element.symbol) },
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Calculate,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(spacing.sm))
                    Text("摩尔质量计算")
                }
            }
        }

        // 3. 简介卡片（surfaceContainerLow 色调分层，不使用阴影）
        item(key = "summary") {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                ),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(spacing.lg),
                    verticalArrangement = Arrangement.spacedBy(spacing.sm),
                ) {
                    Text(
                        text = "元素特性与实验室应用",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = element.summary,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // 4. 电子结构卡片
        item(key = "electrons") {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                ),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(spacing.lg),
                    verticalArrangement = Arrangement.spacedBy(spacing.md),
                ) {
                    Text(
                        text = "电子排布与价态",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    PropertyRow(label = "电子排布式", value = element.electronConfig)
                    PropertyRow(label = "常见氧化态", value = element.oxidationStates)
                    Text(
                        text = "各电子层排布（K → Q）",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                        verticalArrangement = Arrangement.spacedBy(spacing.xs),
                    ) {
                        val shellNames = listOf("K", "L", "M", "N", "O", "P", "Q")
                        element.shells.forEachIndexed { idx, count ->
                            AssistChip(
                                onClick = {},
                                label = {
                                    Text("${shellNames.getOrElse(idx) { "n${idx + 1}" }}: $count")
                                },
                            )
                        }
                    }
                }
            }
        }

        // 5. 物理化学常数网格
        item(key = "metrics") {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.md)) {
                Text(
                    text = "关键物化参数",
                    style = MaterialTheme.typography.titleMedium,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.md),
                ) {
                    MetricTile(
                        label = "相对原子质量",
                        value = String.format(Locale.US, "%.4g u", element.atomicMass),
                        modifier = Modifier.weight(1f),
                    )
                    MetricTile(
                        label = "Pauling 电负性",
                        value = element.electronegativity?.let {
                            String.format(Locale.US, "%.2f", it)
                        } ?: "无标定值",
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.md),
                ) {
                    MetricTile(
                        label = "熔点",
                        value = formatKelvinAndCelsius(element.meltingPointK),
                        modifier = Modifier.weight(1f),
                    )
                    MetricTile(
                        label = "沸点",
                        value = formatKelvinAndCelsius(element.boilingPointK),
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.md),
                ) {
                    MetricTile(
                        label = "周期 / 族",
                        value = "第 ${element.period} 周期 · 第 ${element.group} 族",
                        modifier = Modifier.weight(1f),
                    )
                    MetricTile(
                        label = "分区",
                        value = "${element.block} 区元素",
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun PropertyRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun MetricTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    val spacing = LocalSpacing.current
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(spacing.md),
            verticalArrangement = Arrangement.spacedBy(spacing.xs),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

private fun formatKelvinAndCelsius(kelvin: Double?): String {
    if (kelvin == null) return "未测定"
    val celsius = kelvin - 273.15
    return String.format(Locale.US, "%.1f K (%.1f °C)", kelvin, celsius)
}

@Preview(name = "元素详情·浅色", showBackground = true)
@Preview(name = "元素详情·深色", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(name = "元素详情·大字号200%", showBackground = true, fontScale = 2.0f)
@Composable
private fun ElementDetailPreview() {
    ChemStudioTheme(dynamicColor = false) {
        Surface {
            ElementDetailScreen(
                atomicNumber = 29,
                reduceAnimation = true,
                onBack = {},
                onOpenIn3D = {},
                onUseInCalculator = {},
            )
        }
    }
}
