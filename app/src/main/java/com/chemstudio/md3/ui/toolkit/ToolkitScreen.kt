package com.chemstudio.md3.ui.toolkit

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.chemstudio.md3.domain.BalanceResult
import com.chemstudio.md3.domain.EquationBalancer
import com.chemstudio.md3.domain.FormulaParseResult
import com.chemstudio.md3.domain.FormulaParser
import com.chemstudio.md3.domain.LabReferenceData
import com.chemstudio.md3.domain.SolutionMath
import com.chemstudio.md3.ui.theme.ChemStudioTheme
import com.chemstudio.md3.ui.theme.LocalChemColors
import com.chemstudio.md3.ui.theme.LocalSpacing
import java.util.Locale

private enum class ToolkitTab(val label: String) {
    MOLAR_MASS("摩尔质量"),
    BALANCER("方程配平"),
    SOLUTION_PH("溶液与 pH"),
    REFERENCE("实验速查"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ToolkitScreen(
    initialFormula: String,
    onFormulaUsed: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val spacing = LocalSpacing.current
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var formulaInput by rememberSaveable { mutableStateOf("CuSO4·5H2O") }
    var equationInput by rememberSaveable { mutableStateOf("KMnO4 + HCl -> KCl + MnCl2 + H2O + Cl2") }

    // 接收从元素详情页传入的化学符号
    if (initialFormula.isNotBlank()) {
        formulaInput = initialFormula
        selectedTab = ToolkitTab.MOLAR_MASS.ordinal
        onFormulaUsed()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "化学工具箱",
                            style = MaterialTheme.typography.titleLarge,
                        )
                        Text(
                            text = "分子量解析 · 方程式配平 · 溶液 pH · 实验速查",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onOpenSettings) {
                        Icon(
                            imageVector = Icons.Outlined.Settings,
                            contentDescription = "打开设置",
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
                .padding(padding)
                .imePadding(),
            contentAlignment = Alignment.TopCenter,
        ) {
            // 大屏正文限宽 760dp 居中（遵循 D5 / adaptive-layout.md）
            Column(
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .fillMaxSize(),
            ) {
                PrimaryScrollableTabRow(
                    selectedTabIndex = selectedTab,
                    edgePadding = spacing.lg,
                ) {
                    ToolkitTab.entries.forEachIndexed { idx, tab ->
                        Tab(
                            selected = selectedTab == idx,
                            onClick = { selectedTab = idx },
                            text = { Text(tab.label) },
                        )
                    }
                }

                when (ToolkitTab.entries[selectedTab]) {
                    ToolkitTab.MOLAR_MASS -> MolarMassTab(
                        formula = formulaInput,
                        onFormulaChange = { formulaInput = it },
                    )
                    ToolkitTab.BALANCER -> EquationBalancerTab(
                        equation = equationInput,
                        onEquationChange = { equationInput = it },
                    )
                    ToolkitTab.SOLUTION_PH -> SolutionAndPhTab()
                    ToolkitTab.REFERENCE -> LabReferenceTab()
                }
            }
        }
    }
}

@Composable
private fun MolarMassTab(
    formula: String,
    onFormulaChange: (String) -> Unit,
) {
    val spacing = LocalSpacing.current
    val result = remember(formula) { FormulaParser.parse(formula) }
    val presets = listOf("H2O", "Ca(OH)2", "CuSO4·5H2O", "C6H12O6", "K4[Fe(CN)6]", "(NH4)2SO4")

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(spacing.lg),
        verticalArrangement = Arrangement.spacedBy(spacing.lg),
    ) {
        item(key = "input") {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                OutlinedTextField(
                    value = formula,
                    onValueChange = onFormulaChange,
                    label = { Text("输入化学式（支持括号与结晶水 ·）") },
                    isError = result is FormulaParseResult.Error && formula.isNotBlank(),
                    supportingText = {
                        if (result is FormulaParseResult.Error) {
                            Text(result.message)
                        } else {
                            Text("区分大小写，例如 Co 为钴，CO 为一氧化碳")
                        }
                    },
                    trailingIcon = {
                        if (formula.isNotEmpty()) {
                            IconButton(onClick = { onFormulaChange("") }) {
                                Icon(Icons.Outlined.Clear, contentDescription = "清空化学式")
                            }
                        }
                    },
                    singleLine = true,
                    shape = MaterialTheme.shapes.large,
                    modifier = Modifier.fillMaxWidth(),
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
                    items(presets, key = { it }) { preset ->
                        AssistChip(
                            onClick = { onFormulaChange(preset) },
                            label = { Text(preset) },
                        )
                    }
                }
            }
        }

        if (result is FormulaParseResult.Success) {
            item(key = "hero_mass") {
                Surface(
                    shape = MaterialTheme.shapes.extraLarge,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(spacing.xl),
                        verticalArrangement = Arrangement.spacedBy(spacing.xs),
                    ) {
                        Text(
                            text = result.prettyFormula,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = String.format(Locale.US, "%.4f g/mol", result.molarMass),
                            style = MaterialTheme.typography.displaySmall,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "包含 ${result.compositions.size} 种元素，共 ${result.elementCounts.values.sum()} 个原子",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            }

            item(key = "composition_title") {
                Text(
                    text = "元素质量分数分析",
                    style = MaterialTheme.typography.titleMedium,
                )
            }

            items(result.compositions, key = { it.symbol }) { item ->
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
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "${item.symbol} · ${item.nameZh} × ${item.count}",
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Text(
                                text = String.format(
                                    Locale.US,
                                    "%.2f%%  (%.3f g)",
                                    item.massPercent,
                                    item.massContribution,
                                ),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        // Material 3 1.5.0 Stable LinearWavyProgressIndicator
                        LinearWavyProgressIndicator(
                            progress = { (item.massPercent / 100.0).toFloat().coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EquationBalancerTab(
    equation: String,
    onEquationChange: (String) -> Unit,
) {
    val spacing = LocalSpacing.current
    val chemColors = LocalChemColors.current
    val result = remember(equation) { EquationBalancer.balance(equation) }
    val presets = listOf(
        "Fe + O2 -> Fe2O3",
        "KMnO4 + HCl -> KCl + MnCl2 + H2O + Cl2",
        "C6H12O6 + O2 -> CO2 + H2O",
        "Cu + HNO3 -> Cu(NO3)2 + NO + H2O",
        "Al + H2SO4 -> Al2(SO4)3 + H2",
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(spacing.lg),
        verticalArrangement = Arrangement.spacedBy(spacing.lg),
    ) {
        item(key = "eq_input") {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                OutlinedTextField(
                    value = equation,
                    onValueChange = onEquationChange,
                    label = { Text("输入未配平化学方程式（用 -> 或 = 分隔）") },
                    isError = result is BalanceResult.Error && equation.isNotBlank(),
                    supportingText = {
                        if (result is BalanceResult.Error) {
                            Text(result.message)
                        } else {
                            Text("采用精确有理数高斯-若尔当消元算法自动求解最小正整数计量系数")
                        }
                    },
                    trailingIcon = {
                        if (equation.isNotEmpty()) {
                            IconButton(onClick = { onEquationChange("") }) {
                                Icon(Icons.Outlined.Clear, contentDescription = "清空方程式")
                            }
                        }
                    },
                    shape = MaterialTheme.shapes.large,
                    modifier = Modifier.fillMaxWidth(),
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
                    items(presets, key = { it }) { preset ->
                        AssistChip(
                            onClick = { onEquationChange(preset) },
                            label = { Text(preset) },
                        )
                    }
                }
            }
        }

        if (result is BalanceResult.Success) {
            item(key = "eq_result") {
                Surface(
                    shape = MaterialTheme.shapes.extraLarge,
                    color = chemColors.success.container,
                    contentColor = chemColors.success.onContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(spacing.xl),
                        verticalArrangement = Arrangement.spacedBy(spacing.sm),
                    ) {
                        Text(
                            text = "配平结果（原子守恒已验证）",
                            style = MaterialTheme.typography.labelLarge,
                        )
                        Text(
                            text = result.balancedPretty,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }

            item(key = "eq_verify") {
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
                            text = "各元素左右原子数核对",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        result.atomBalanceSummary.forEach { (sym, count) ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(sym, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = "左侧 $count = 右侧 $count",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SolutionAndPhTab() {
    val spacing = LocalSpacing.current
    val chemColors = LocalChemColors.current

    // 溶液配制参数
    var molarityText by rememberSaveable { mutableStateOf("0.1") }
    var volumeMlText by rememberSaveable { mutableStateOf("250") }
    var molarMassText by rememberSaveable { mutableStateOf("58.44") }

    // 稀释计算 c1V1 = c2V2
    var c1Text by rememberSaveable { mutableStateOf("2.0") }
    var c2Text by rememberSaveable { mutableStateOf("0.1") }
    var v2Text by rememberSaveable { mutableStateOf("500") }

    // pH 交互滑块（严格对齐 Material 3 1.5.0 rememberSliderState + Slider(state, onValueChange) 签名）
    val phSliderState = rememberSliderState(value = 7.0f, trackRange = 0f..14f)

    val requiredMass = remember(molarityText, volumeMlText, molarMassText) {
        val c = molarityText.toDoubleOrNull()
        val v = volumeMlText.toDoubleOrNull()
        val m = molarMassText.toDoubleOrNull()
        if (c != null && v != null && m != null && c >= 0 && v >= 0 && m >= 0) {
            SolutionMath.soluteMassGrams(c, v, m)
        } else null
    }

    val stockVolume = remember(c1Text, c2Text, v2Text) {
        val c1 = c1Text.toDoubleOrNull()
        val c2 = c2Text.toDoubleOrNull()
        val v2 = v2Text.toDoubleOrNull()
        if (c1 != null && c2 != null && v2 != null && c1 > 0 && c2 >= 0 && v2 >= 0) {
            SolutionMath.stockVolumeMl(c1, c2, v2)
        } else null
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(spacing.lg),
        verticalArrangement = Arrangement.spacedBy(spacing.lg),
    ) {
        // 1. 交互式 pH / pOH 转换卡片
        item(key = "ph_card") {
            val ph = phSliderState.value.toDouble()
            val poh = 14.0 - ph
            val (phStatus, phColors) = when {
                ph < 6.8 -> "酸性溶液" to chemColors.acid
                ph > 7.2 -> "碱性溶液" to chemColors.base
                else -> "中性溶液" to chemColors.neutral
            }
            Card(
                shape = MaterialTheme.shapes.extraLarge,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(spacing.lg),
                    verticalArrangement = Arrangement.spacedBy(spacing.sm),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("25°C 酸碱度 pH 换算", style = MaterialTheme.typography.titleMedium)
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = phColors.container,
                            contentColor = phColors.onContainer,
                        ) {
                            Text(
                                text = phStatus,
                                style = MaterialTheme.typography.labelLarge,
                                modifier = Modifier.padding(horizontal = spacing.sm, vertical = spacing.xs),
                            )
                        }
                    }

                    Text(
                        text = String.format(Locale.US, "pH = %.2f   ·   pOH = %.2f", ph, poh),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )

                    Slider(
                        state = phSliderState,
                        onValueChange = { phSliderState.value = it },
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = String.format(Locale.US, "[H⁺] = %.2e mol/L", SolutionMath.hPlusFromPh(ph)),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Text(
                            text = String.format(Locale.US, "[OH⁻] = %.2e mol/L", SolutionMath.ohMinusFromPh(ph)),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            }
        }

        // 2. 标准溶液配制计算器 (m = c · V · M)
        item(key = "prep_card") {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(spacing.lg),
                    verticalArrangement = Arrangement.spacedBy(spacing.md),
                ) {
                    Text("标准溶液配制（m = c · V · M）", style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
                        OutlinedTextField(
                            value = molarityText,
                            onValueChange = { molarityText = it },
                            label = { Text("浓度 c (mol/L)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedTextField(
                            value = volumeMlText,
                            onValueChange = { volumeMlText = it },
                            label = { Text("体积 V (mL)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    OutlinedTextField(
                        value = molarMassText,
                        onValueChange = { molarMassText = it },
                        label = { Text("溶质摩尔质量 M (g/mol，如 NaCl=58.44)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = if (requiredMass != null) {
                                String.format(Locale.US, "需称取溶质质量：%.4f g", requiredMass)
                            } else {
                                "请输入有效的非负数值"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(spacing.md),
                        )
                    }
                }
            }
        }

        // 3. 溶液稀释计算器 (c1V1 = c2V2)
        item(key = "dilution_card") {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(spacing.lg),
                    verticalArrangement = Arrangement.spacedBy(spacing.md),
                ) {
                    Text("母液稀释计算（c₁V₁ = c₂V₂）", style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
                        OutlinedTextField(
                            value = c1Text,
                            onValueChange = { c1Text = it },
                            label = { Text("母液 c₁") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedTextField(
                            value = c2Text,
                            onValueChange = { c2Text = it },
                            label = { Text("目标 c₂") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedTextField(
                            value = v2Text,
                            onValueChange = { v2Text = it },
                            label = { Text("目标 V₂ (mL)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = if (stockVolume != null) {
                                String.format(Locale.US, "需移取母液体积 V₁ = %.2f mL", stockVolume)
                            } else {
                                "母液浓度 c₁ 必须大于 0"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(spacing.md),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LabReferenceTab() {
    val spacing = LocalSpacing.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(spacing.lg),
        verticalArrangement = Arrangement.spacedBy(spacing.lg),
    ) {
        item(key = "constants") {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(spacing.lg),
                    verticalArrangement = Arrangement.spacedBy(spacing.sm),
                ) {
                    Text("基本物理化学常数", style = MaterialTheme.typography.titleMedium)
                    LabReferenceData.constants.forEachIndexed { idx, c ->
                        if (idx > 0) HorizontalDivider()
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = spacing.xs),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(c.nameZh, style = MaterialTheme.typography.bodyMedium)
                                Text(
                                    text = c.symbol,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(c.value, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = c.unit,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }

        item(key = "indicators") {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(spacing.lg),
                    verticalArrangement = Arrangement.spacedBy(spacing.sm),
                ) {
                    Text("常用酸碱指示剂变色范围", style = MaterialTheme.typography.titleMedium)
                    LabReferenceData.indicators.forEachIndexed { idx, ind ->
                        if (idx > 0) HorizontalDivider()
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = spacing.xs),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(ind.nameZh, style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = "pH ${ind.phRange}",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = "${ind.acidColor} → ${ind.baseColor}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }

        item(key = "solubility") {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(spacing.lg),
                    verticalArrangement = Arrangement.spacedBy(spacing.sm),
                ) {
                    Text("水溶液常见离子溶解性规律", style = MaterialTheme.typography.titleMedium)
                    LabReferenceData.solubilityRules.forEachIndexed { idx, rule ->
                        if (idx > 0) HorizontalDivider()
                        Column(
                            modifier = Modifier.padding(vertical = spacing.xs),
                            verticalArrangement = Arrangement.spacedBy(spacing.xxs),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(rule.ionGroup, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = rule.rule,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                            Text(
                                text = "例外：${rule.exceptions}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(name = "化学工具箱·浅色", showBackground = true)
@Preview(name = "化学工具箱·深色", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ToolkitPreview() {
    ChemStudioTheme(dynamicColor = false) {
        ToolkitScreen(
            initialFormula = "",
            onFormulaUsed = {},
            onOpenSettings = {},
        )
    }
}
