package com.chemstudio.md3.ui.periodic

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.automirrored.outlined.ViewList
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.chemstudio.md3.data.PeriodicTableData
import com.chemstudio.md3.model.ChemicalElement
import com.chemstudio.md3.model.ElementCategory
import com.chemstudio.md3.ui.adaptive.WidthClass
import com.chemstudio.md3.ui.theme.ChemStudioTheme
import com.chemstudio.md3.ui.theme.LocalChemColors
import com.chemstudio.md3.ui.theme.LocalSpacing
import java.util.Locale

private enum class PeriodicViewMode(val label: String) {
    GRID("周期表"),
    LIST("列表"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PeriodicTableScreen(
    widthClass: WidthClass,
    reduceAnimation: Boolean,
    onElementClick: (Int) -> Unit,
    onOpenIn3D: (String) -> Unit,
    onUseInCalculator: (String) -> Unit,
    onOpenSettings: () -> Unit,
) {
    val spacing = LocalSpacing.current
    var query by rememberSaveable { mutableStateOf("") }
    var selectedCategoryName by rememberSaveable { mutableStateOf<String?>(null) }
    var viewModeOrdinal by rememberSaveable { mutableIntStateOf(PeriodicViewMode.GRID.ordinal) }
    var selectedElementZ by rememberSaveable { mutableIntStateOf(6) } // 默认碳元素

    val selectedCategory = selectedCategoryName?.let { name ->
        ElementCategory.entries.firstOrNull { it.name == name }
    }
    val viewMode = PeriodicViewMode.entries[viewModeOrdinal]

    val filteredElements = remember(query, selectedCategory) {
        val trimmed = query.trim().lowercase(Locale.ROOT)
        PeriodicTableData.elements.filter { el ->
            val matchCat = selectedCategory == null || el.category == selectedCategory
            val matchQuery = trimmed.isEmpty() ||
                el.symbol.lowercase(Locale.ROOT).contains(trimmed) ||
                el.nameZh.contains(trimmed) ||
                el.nameEn.lowercase(Locale.ROOT).contains(trimmed) ||
                el.atomicNumber.toString() == trimmed
            matchCat && matchQuery
        }
    }
    val matchedNumbers = remember(filteredElements) {
        filteredElements.mapTo(HashSet()) { it.atomicNumber }
    }

    val handleSelectElement: (Int) -> Unit = { z ->
        selectedElementZ = z
        if (!widthClass.isAtLeastExpanded) {
            onElementClick(z)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "元素周期表",
                            style = MaterialTheme.typography.titleLarge,
                        )
                        Text(
                            text = "IUPAC 118 种元素 · 匹配 ${filteredElements.size} 项",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onOpenSettings) {
                        Icon(
                            imageVector = Icons.Outlined.Settings,
                            contentDescription = "打开外观与实验室设置",
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
            )
        },
    ) { padding ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            Column(
                modifier = Modifier
                    .weight(if (widthClass.isAtLeastExpanded) 1.35f else 1f)
                    .fillMaxHeight(),
            ) {
                // 搜索 + 视图切换行
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = spacing.lg, vertical = spacing.xs),
                    horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = { Text("搜索符号、名称或原子序数…") },
                        leadingIcon = {
                            Icon(Icons.Outlined.Search, contentDescription = null)
                        },
                        trailingIcon = {
                            if (query.isNotEmpty()) {
                                IconButton(onClick = { query = "" }) {
                                    Icon(Icons.Outlined.Clear, contentDescription = "清空搜索")
                                }
                            }
                        },
                        singleLine = true,
                        shape = MaterialTheme.shapes.large,
                        modifier = Modifier.weight(1f),
                    )

                    SingleChoiceSegmentedButtonRow {
                        PeriodicViewMode.entries.forEachIndexed { idx, mode ->
                            SegmentedButton(
                                selected = viewMode == mode,
                                onClick = { viewModeOrdinal = idx },
                                shape = SegmentedButtonDefaults.itemShape(
                                    index = idx,
                                    count = PeriodicViewMode.entries.size,
                                ),
                                icon = {
                                    Icon(
                                        imageVector = if (mode == PeriodicViewMode.GRID) {
                                            Icons.Outlined.GridView
                                        } else {
                                            Icons.AutoMirrored.Outlined.ViewList
                                        },
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                    )
                                },
                                label = {
                                    Text(
                                        text = mode.label,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                },
                            )
                        }
                    }
                }

                // 分类筛选 FilterChip（带勾选图标非颜色线索，符合 F2）
                LazyRow(
                    contentPadding = PaddingValues(horizontal = spacing.lg, vertical = spacing.xs),
                    horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                ) {
                    item(key = "all") {
                        val selected = selectedCategory == null
                        FilterChip(
                            selected = selected,
                            onClick = { selectedCategoryName = null },
                            label = { Text("全部") },
                            leadingIcon = if (selected) {
                                {
                                    Icon(
                                        imageVector = Icons.Outlined.Check,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            } else null,
                        )
                    }
                    items(ElementCategory.entries, key = { it.name }) { category ->
                        val selected = selectedCategory == category
                        FilterChip(
                            selected = selected,
                            onClick = {
                                selectedCategoryName = if (selected) null else category.name
                            },
                            label = { Text(category.shortLabel) },
                            leadingIcon = if (selected) {
                                {
                                    Icon(
                                        imageVector = Icons.Outlined.Check,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            } else null,
                        )
                    }
                }

                // 空态处理（E2：说明空原因并提供清除筛选入口）
                if (filteredElements.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(spacing.xl),
                        contentAlignment = Alignment.Center,
                    ) {
                        Card(
                            shape = MaterialTheme.shapes.extraLarge,
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                            ),
                        ) {
                            Column(
                                modifier = Modifier.padding(spacing.xl),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(spacing.md),
                            ) {
                                Text(
                                    text = "未找到匹配元素",
                                    style = MaterialTheme.typography.titleLarge,
                                )
                                Text(
                                    text = "当前搜索条件「$query」或分类筛选下没有对应元素。",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                FilledTonalButton(
                                    onClick = {
                                        query = ""
                                        selectedCategoryName = null
                                    },
                                ) {
                                    Text("清除全部筛选")
                                }
                            }
                        }
                    }
                } else if (viewMode == PeriodicViewMode.GRID) {
                    PeriodicGridContent(
                        matchedNumbers = matchedNumbers,
                        selectedElementZ = if (widthClass.isAtLeastExpanded) selectedElementZ else -1,
                        hasFilter = query.isNotBlank() || selectedCategory != null,
                        onSelectElement = handleSelectElement,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    PeriodicListContent(
                        elements = filteredElements,
                        selectedElementZ = if (widthClass.isAtLeastExpanded) selectedElementZ else -1,
                        onSelectElement = handleSelectElement,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }

            // Expanded 及以上宽度自动展开右侧详情栏（List-Detail 自适应双栏，D3/D5）
            if (widthClass.isAtLeastExpanded) {
                VerticalDivider()
                val detailElement = PeriodicTableData.byNumber[selectedElementZ]
                    ?: PeriodicTableData.elements.first()
                ElementDetailContent(
                    element = detailElement,
                    reduceAnimation = reduceAnimation,
                    onOpenIn3D = onOpenIn3D,
                    onUseInCalculator = onUseInCalculator,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                )
            }
        }
    }
}

@Composable
private fun PeriodicGridContent(
    matchedNumbers: Set<Int>,
    selectedElementZ: Int,
    hasFilter: Boolean,
    onSelectElement: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = LocalSpacing.current
    val hScroll = rememberScrollState()
    val vScroll = rememberScrollState()
    val cellWidth = 60.dp
    val cellHeight = 68.dp

    Column(
        modifier = modifier
            .verticalScroll(vScroll)
            .horizontalScroll(hScroll)
            .padding(spacing.lg),
        verticalArrangement = Arrangement.spacedBy(spacing.xs),
    ) {
        // 族号标题行 (1..18)
        Row(horizontalArrangement = Arrangement.spacedBy(spacing.xs)) {
            Spacer(Modifier.width(24.dp))
            for (group in 1..18) {
                Box(
                    modifier = Modifier.width(cellWidth),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = group.toString(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // 主表第 1..7 周期
        for (row in 1..7) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier.width(24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = row.toString(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                for (col in 1..18) {
                    val element = PeriodicTableData.byGridPosition[row to col]
                    when {
                        element != null -> {
                            ElementCell(
                                element = element,
                                highlighted = !hasFilter || element.atomicNumber in matchedNumbers,
                                selected = element.atomicNumber == selectedElementZ,
                                onClick = { onSelectElement(element.atomicNumber) },
                                modifier = Modifier.size(width = cellWidth, height = cellHeight),
                            )
                        }
                        row == 6 && col == 3 -> {
                            FBlockPlaceholderCell("57–71", "镧系", Modifier.size(cellWidth, cellHeight))
                        }
                        row == 7 && col == 3 -> {
                            FBlockPlaceholderCell("89–103", "锕系", Modifier.size(cellWidth, cellHeight))
                        }
                        else -> Spacer(Modifier.size(width = cellWidth, height = cellHeight))
                    }
                }
            }
        }

        Spacer(Modifier.height(spacing.md))

        // 镧系（row = 9）与锕系（row = 10）
        listOf(9 to "La", 10 to "Ac").forEach { (row, tag) ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier.width(24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = tag,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                for (col in 1..18) {
                    val element = PeriodicTableData.byGridPosition[row to col]
                    if (element != null) {
                        ElementCell(
                            element = element,
                            highlighted = !hasFilter || element.atomicNumber in matchedNumbers,
                            selected = element.atomicNumber == selectedElementZ,
                            onClick = { onSelectElement(element.atomicNumber) },
                            modifier = Modifier.size(width = cellWidth, height = cellHeight),
                        )
                    } else {
                        Spacer(Modifier.size(width = cellWidth, height = cellHeight))
                    }
                }
            }
        }
    }
}

@Composable
private fun ElementCell(
    element: ChemicalElement,
    highlighted: Boolean,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = LocalSpacing.current
    val catColors = LocalChemColors.current.forCategory(element.category)
    val bgColor = if (highlighted) {
        catColors.container
    } else {
        MaterialTheme.colorScheme.surfaceContainerLowest
    }
    val fgColor = if (highlighted) {
        catColors.onContainer
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.36f)
    }

    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.small,
        color = bgColor,
        contentColor = fgColor,
        border = if (selected) {
            BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
        } else {
            BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
        },
        modifier = modifier.semantics {
            contentDescription = "第 ${element.atomicNumber} 号元素 ${element.nameZh} ${element.symbol}，${element.category.labelZh}"
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(spacing.xs),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = element.atomicNumber.toString(),
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
            )
            Text(
                text = element.symbol,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )
            Text(
                text = element.nameZh,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )
        }
    }
}

@Composable
private fun FBlockPlaceholderCell(
    range: String,
    label: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = range,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
private fun PeriodicListContent(
    elements: List<ChemicalElement>,
    selectedElementZ: Int,
    onSelectElement: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = LocalSpacing.current
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(spacing.lg),
        verticalArrangement = Arrangement.spacedBy(spacing.sm),
    ) {
        items(elements, key = { it.atomicNumber }) { element ->
            val catColors = LocalChemColors.current.forCategory(element.category)
            val isSelected = element.atomicNumber == selectedElementZ

            Surface(
                onClick = { onSelectElement(element.atomicNumber) },
                shape = MaterialTheme.shapes.large,
                color = if (isSelected) {
                    MaterialTheme.colorScheme.secondaryContainer
                } else {
                    MaterialTheme.colorScheme.surfaceContainerLow
                },
                border = if (isSelected) {
                    BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                } else null,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 64.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(spacing.md),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(spacing.md),
                ) {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = catColors.container,
                        contentColor = catColors.onContainer,
                        modifier = Modifier.size(48.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = element.symbol,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${element.atomicNumber}. ${element.nameZh} · ${element.nameEn}",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = "${element.category.labelZh} · ${element.electronConfig}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    Text(
                        text = String.format(Locale.US, "%.2f", element.atomicMass),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
    }
}

@Preview(name = "周期表·浅色", showBackground = true)
@Preview(name = "周期表·深色", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun PeriodicTablePreview() {
    ChemStudioTheme(dynamicColor = false) {
        PeriodicTableScreen(
            widthClass = WidthClass.Compact,
            reduceAnimation = true,
            onElementClick = {},
            onOpenIn3D = {},
            onUseInCalculator = {},
            onOpenSettings = {},
        )
    }
}
