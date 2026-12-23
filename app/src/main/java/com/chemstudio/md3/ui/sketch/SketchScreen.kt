package com.chemstudio.md3.ui.sketch

import android.content.res.Configuration
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Redo
import androidx.compose.material.icons.automirrored.outlined.Undo
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Create
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.Hexagon
import androidx.compose.material.icons.outlined.OpenWith
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.ViewInAr
import androidx.compose.material3.AssistChip
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconToggleButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.chemstudio.md3.model.Atom2D
import com.chemstudio.md3.model.Bond2D
import com.chemstudio.md3.model.BondOrder
import com.chemstudio.md3.model.ChemGraph2D
import com.chemstudio.md3.model.Molecule3D
import com.chemstudio.md3.model.Structure2DAnalyzer
import com.chemstudio.md3.model.Structure2DPresets
import com.chemstudio.md3.ui.theme.ChemStudioTheme
import com.chemstudio.md3.ui.theme.LocalChemColors
import com.chemstudio.md3.ui.theme.LocalSpacing
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.round
import kotlin.math.sin

private enum class SketchTool(val label: String) {
    DRAW("绘制"),
    RING("苯环"),
    MOVE("移动"),
    ERASE("橡皮"),
}

private val PALETTE_ELEMENTS = listOf("C", "N", "O", "H", "S", "P", "F", "Cl", "Br")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SketchScreen(
    graph: ChemGraph2D,
    onGraphChange: (ChemGraph2D) -> Unit,
    onPreviewIn3D: (Molecule3D) -> Unit,
    onOpenSettings: () -> Unit,
) {
    val spacing = LocalSpacing.current
    val chemColors = LocalChemColors.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var activeTool by remember { mutableStateOf(SketchTool.DRAW) }
    var activeElement by remember { mutableStateOf("C") }
    var activeBondOrder by remember { mutableStateOf(BondOrder.SINGLE) }
    var showSkeletalCarbon by remember { mutableStateOf(false) }

    var undoStack by remember { mutableStateOf(listOf<ChemGraph2D>()) }
    var redoStack by remember { mutableStateOf(listOf<ChemGraph2D>()) }

    // 拖拽时的实时临时预览状态
    var dragOriginAtomId by remember { mutableStateOf<Int?>(null) }
    var dragPreviewPoint by remember { mutableStateOf<Offset?>(null) }
    var movingAtomId by remember { mutableStateOf<Int?>(null) }

    val analysis = remember(graph) { Structure2DAnalyzer.analyze(graph) }
    val textMeasurer = rememberTextMeasurer()

    fun commitGraph(next: ChemGraph2D) {
        undoStack = (undoStack + graph).takeLast(30)
        redoStack = emptyList()
        onGraphChange(next)
    }

    fun undo() {
        val previous = undoStack.lastOrNull() ?: return
        redoStack = (redoStack + graph).takeLast(30)
        undoStack = undoStack.dropLast(1)
        onGraphChange(previous)
    }

    fun redo() {
        val next = redoStack.lastOrNull() ?: return
        undoStack = (undoStack + graph).takeLast(30)
        redoStack = redoStack.dropLast(1)
        onGraphChange(next)
    }

    fun clearCanvasWithUndo() {
        if (graph.atoms.isEmpty()) return
        val snapshot = graph
        commitGraph(ChemGraph2D())
        scope.launch {
            val res = snackbarHostState.showSnackbar(
                message = "已清空当前化学结构画布",
                actionLabel = "撤销",
                duration = SnackbarDuration.Short,
            )
            if (res == SnackbarResult.ActionPerformed) {
                onGraphChange(snapshot)
            }
        }
    }

    val bondColor = MaterialTheme.colorScheme.onSurface
    val accentPreviewColor = MaterialTheme.colorScheme.primary
    val canvasBg = chemColors.canvasBackground
    val gridColor = chemColors.canvasGrid
    val atomLabelStyle = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
    val subLabelStyle = MaterialTheme.typography.labelSmall

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "2D 结构绘图板",
                            style = MaterialTheme.typography.titleLarge,
                        )
                        Text(
                            text = "点按放置原子 · 拖拉成键 · 点键切换单双三键",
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            verticalArrangement = Arrangement.spacedBy(spacing.sm),
        ) {
            // 实时分子解析卡片（surfaceContainerLow 色调分层）
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = spacing.lg),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = spacing.lg, vertical = spacing.md),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(spacing.xxs),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                        ) {
                            Text(
                                text = analysis.formulaPretty,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            if (analysis.unsaturationIndex != null) {
                                Surface(
                                    shape = MaterialTheme.shapes.small,
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                ) {
                                    Text(
                                        text = "Ω = ${String.format(Locale.US, "%.1f", analysis.unsaturationIndex)}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.padding(
                                            horizontal = spacing.sm,
                                            vertical = spacing.xxs,
                                        ),
                                    )
                                }
                            }
                        }
                        Text(
                            text = if (analysis.molarMass > 0.0) {
                                String.format(
                                    Locale.US,
                                    "摩尔质量 %.2f g/mol · 原子 %d（重原子 %d）· 化学键 %d",
                                    analysis.molarMass,
                                    analysis.atomCountWithH,
                                    analysis.heavyAtomCount,
                                    analysis.bondCount,
                                )
                            } else {
                                "轻触画布开始绘制，或选择下方预设模板"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    Spacer(Modifier.width(spacing.sm))

                    FilledTonalButton(
                        onClick = {
                            val mol3d = Structure2DAnalyzer.toMolecule3D(graph)
                            onPreviewIn3D(mol3d)
                        },
                        enabled = graph.atoms.isNotEmpty(),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ViewInAr,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(spacing.xs))
                        Text("3D 视图")
                    }
                }
            }

            // 预设模板 + 键级 / 显隐切换行
            LazyRow(
                contentPadding = PaddingValues(horizontal = spacing.lg),
                horizontalArrangement = Arrangement.spacedBy(spacing.sm),
            ) {
                item(key = "preset_benzene") {
                    AssistChip(
                        onClick = { commitGraph(Structure2DPresets.benzene()) },
                        label = { Text("苯环") },
                    )
                }
                item(key = "preset_aspirin") {
                    AssistChip(
                        onClick = { commitGraph(Structure2DPresets.aspirin()) },
                        label = { Text("阿司匹林") },
                    )
                }
                item(key = "preset_phenol") {
                    AssistChip(
                        onClick = { commitGraph(Structure2DPresets.phenol()) },
                        label = { Text("苯酚") },
                    )
                }
                item(key = "preset_ethanol") {
                    AssistChip(
                        onClick = { commitGraph(Structure2DPresets.ethanol()) },
                        label = { Text("乙醇") },
                    )
                }
                item(key = "preset_acetic") {
                    AssistChip(
                        onClick = { commitGraph(Structure2DPresets.aceticAcid()) },
                        label = { Text("乙酸") },
                    )
                }
                item(key = "toggle_carbon") {
                    FilterChip(
                        selected = showSkeletalCarbon,
                        onClick = { showSkeletalCarbon = !showSkeletalCarbon },
                        label = { Text("显示 C 符号") },
                        leadingIcon = if (showSkeletalCarbon) {
                            {
                                Icon(
                                    Icons.Outlined.Check,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        } else null,
                    )
                }
            }

            // 元素与键级选择条（仅绘制模式高亮）
            LazyRow(
                contentPadding = PaddingValues(horizontal = spacing.lg),
                horizontalArrangement = Arrangement.spacedBy(spacing.xs),
            ) {
                items(BondOrder.entries, key = { it.name }) { order ->
                    val selected = activeBondOrder == order && activeTool == SketchTool.DRAW
                    FilterChip(
                        selected = selected,
                        onClick = {
                            activeBondOrder = order
                            activeTool = SketchTool.DRAW
                        },
                        label = { Text(order.labelZh) },
                    )
                }
                items(PALETTE_ELEMENTS, key = { it }) { sym ->
                    val selected = activeElement == sym && activeTool == SketchTool.DRAW
                    FilterChip(
                        selected = selected,
                        onClick = {
                            activeElement = sym
                            activeTool = SketchTool.DRAW
                        },
                        label = { Text(sym, fontWeight = FontWeight.Bold) },
                    )
                }
            }

            // 交互式 2D 矢量绘图画布 + 底部 Material 3 1.5.0 HorizontalFloatingToolbar
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = spacing.lg)
                    .padding(bottom = spacing.md)
                    .clip(MaterialTheme.shapes.extraLarge)
                    .background(canvasBg),
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .semantics {
                            contentDescription = "2D 化学结构交互画布，当前包含 ${graph.atoms.size} 个原子和 ${graph.bonds.size} 条化学键"
                        }
                        .pointerInput(graph, activeTool, activeElement, activeBondOrder) {
                            detectTapGestures { tap ->
                                when (activeTool) {
                                    SketchTool.DRAW -> {
                                        val hitAtom = findHitAtom(graph, tap)
                                        if (hitAtom != null) {
                                            // 点击已有原子 → 替换为当前选中元素
                                            if (hitAtom.symbol != activeElement) {
                                                val updated = graph.atoms.map {
                                                    if (it.id == hitAtom.id) it.copy(symbol = activeElement) else it
                                                }
                                                commitGraph(graph.copy(atoms = updated))
                                            }
                                            return@detectTapGestures
                                        }
                                        val hitBond = findHitBond(graph, tap)
                                        if (hitBond != null) {
                                            // 点击已有化学键 → 循环切换 单键 / 双键 / 三键
                                            val updatedBonds = graph.bonds.map {
                                                if (it.id == hitBond.id) it.copy(order = it.order.next()) else it
                                            }
                                            commitGraph(graph.copy(bonds = updatedBonds))
                                            return@detectTapGestures
                                        }
                                        // 空白处放置新原子
                                        val newAtom = Atom2D(graph.nextId, activeElement, tap.x, tap.y)
                                        commitGraph(
                                            graph.copy(
                                                atoms = graph.atoms + newAtom,
                                                nextId = graph.nextId + 1,
                                            )
                                        )
                                    }

                                    SketchTool.RING -> {
                                        val ring = Structure2DPresets.createRing(
                                            cx = tap.x,
                                            cy = tap.y,
                                            radius = 96f,
                                            sides = 6,
                                            aromatic = true,
                                            startId = graph.nextId,
                                        )
                                        commitGraph(
                                            ChemGraph2D(
                                                atoms = graph.atoms + ring.atoms,
                                                bonds = graph.bonds + ring.bonds,
                                                nextId = ring.nextId,
                                            )
                                        )
                                    }

                                    SketchTool.ERASE -> {
                                        val hitAtom = findHitAtom(graph, tap)
                                        if (hitAtom != null) {
                                            commitGraph(
                                                graph.copy(
                                                    atoms = graph.atoms.filterNot { it.id == hitAtom.id },
                                                    bonds = graph.bonds.filterNot {
                                                        it.fromId == hitAtom.id || it.toId == hitAtom.id
                                                    },
                                                )
                                            )
                                            return@detectTapGestures
                                        }
                                        val hitBond = findHitBond(graph, tap)
                                        if (hitBond != null) {
                                            commitGraph(
                                                graph.copy(bonds = graph.bonds.filterNot { it.id == hitBond.id })
                                            )
                                        }
                                    }

                                    SketchTool.MOVE -> Unit
                                }
                            }
                        }
                        .pointerInput(graph, activeTool, activeElement, activeBondOrder) {
                            detectDragGestures(
                                onDragStart = { start ->
                                    val hit = findHitAtom(graph, start)
                                    if (activeTool == SketchTool.DRAW && hit != null) {
                                        dragOriginAtomId = hit.id
                                        dragPreviewPoint = start
                                    } else if (activeTool == SketchTool.MOVE && hit != null) {
                                        movingAtomId = hit.id
                                        undoStack = (undoStack + graph).takeLast(30)
                                        redoStack = emptyList()
                                    }
                                },
                                onDragEnd = {
                                    val originId = dragOriginAtomId
                                    val targetPt = dragPreviewPoint
                                    if (activeTool == SketchTool.DRAW && originId != null && targetPt != null) {
                                        val origin = graph.atoms.firstOrNull { it.id == originId }
                                        if (origin != null) {
                                            val snapped = snapBondEndpoint(Offset(origin.x, origin.y), targetPt)
                                            val hitTarget = findHitAtom(graph, targetPt)?.takeIf { it.id != originId }
                                            if (hitTarget != null) {
                                                val exists = graph.bonds.any {
                                                    (it.fromId == originId && it.toId == hitTarget.id) ||
                                                        (it.fromId == hitTarget.id && it.toId == originId)
                                                }
                                                if (!exists) {
                                                    val newBond = Bond2D(graph.nextId, originId, hitTarget.id, activeBondOrder)
                                                    commitGraph(
                                                        graph.copy(
                                                            bonds = graph.bonds + newBond,
                                                            nextId = graph.nextId + 1,
                                                        )
                                                    )
                                                }
                                            } else if (hypot(snapped.x - origin.x, snapped.y - origin.y) > 36f) {
                                                val newAtomId = graph.nextId
                                                val newBondId = graph.nextId + 1
                                                val newAtom = Atom2D(newAtomId, activeElement, snapped.x, snapped.y)
                                                val newBond = Bond2D(newBondId, originId, newAtomId, activeBondOrder)
                                                commitGraph(
                                                    graph.copy(
                                                        atoms = graph.atoms + newAtom,
                                                        bonds = graph.bonds + newBond,
                                                        nextId = graph.nextId + 2,
                                                    )
                                                )
                                            }
                                        }
                                    }
                                    dragOriginAtomId = null
                                    dragPreviewPoint = null
                                    movingAtomId = null
                                },
                                onDragCancel = {
                                    dragOriginAtomId = null
                                    dragPreviewPoint = null
                                    movingAtomId = null
                                },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    if (activeTool == SketchTool.DRAW && dragOriginAtomId != null) {
                                        dragPreviewPoint = change.position
                                    } else if (activeTool == SketchTool.MOVE && movingAtomId != null) {
                                        val id = movingAtomId
                                        onGraphChange(
                                            graph.copy(
                                                atoms = graph.atoms.map {
                                                    if (it.id == id) {
                                                        it.copy(
                                                            x = (it.x + dragAmount.x).coerceIn(24f, size.width - 24f),
                                                            y = (it.y + dragAmount.y).coerceIn(24f, size.height - 24f),
                                                        )
                                                    } else it
                                                }
                                            )
                                        )
                                    }
                                },
                            )
                        },
                ) {
                    // 点阵网格背景
                    val step = 36.dp.toPx()
                    var gx = step
                    while (gx < size.width) {
                        var gy = step
                        while (gy < size.height) {
                            drawCircle(color = gridColor, radius = 1.5.dp.toPx(), center = Offset(gx, gy))
                            gy += step
                        }
                        gx += step
                    }

                    // 绘制全部化学键
                    val atomMap = graph.atoms.associateBy { it.id }
                    for (bond in graph.bonds) {
                        val a1 = atomMap[bond.fromId] ?: continue
                        val a2 = atomMap[bond.toId] ?: continue
                        drawChemicalBond(
                            p1 = Offset(a1.x, a1.y),
                            p2 = Offset(a2.x, a2.y),
                            order = bond.order,
                            color = bondColor,
                        )
                    }

                    // 绘制拖拽中的实时成键橡皮筋预览
                    val originAtom = dragOriginAtomId?.let { atomMap[it] }
                    val previewPt = dragPreviewPoint
                    if (originAtom != null && previewPt != null) {
                        val originOffset = Offset(originAtom.x, originAtom.y)
                        val snapped = snapBondEndpoint(originOffset, previewPt)
                        drawChemicalBond(
                            p1 = originOffset,
                            p2 = snapped,
                            order = activeBondOrder,
                            color = accentPreviewColor.copy(alpha = 0.72f),
                        )
                        drawCircle(
                            color = accentPreviewColor.copy(alpha = 0.22f),
                            radius = 16.dp.toPx(),
                            center = snapped,
                        )
                    }

                    // 绘制原子符号与隐式氢标注
                    for (atom in graph.atoms) {
                        val degree = graph.bonds.count { it.fromId == atom.id || it.toId == atom.id }
                        val showSymbol = showSkeletalCarbon || atom.symbol != "C" || degree == 0
                        if (showSymbol) {
                            val hCount = Structure2DAnalyzer.implicitHydrogenCount(atom, graph.bonds)
                            val display = buildString {
                                append(atom.symbol)
                                if (hCount == 1) append("H")
                                else if (hCount > 1) append("H${Structure2DAnalyzer.toSubscriptFormula(hCount.toString())}")
                            }
                            drawAtomBadge(
                                center = Offset(atom.x, atom.y),
                                text = display,
                                symbolColor = cpkTextColor(atom.symbol, bondColor),
                                backdropColor = canvasBg,
                                textMeasurer = textMeasurer,
                                style = if (display.length > 2) subLabelStyle.copy(fontWeight = FontWeight.Bold) else atomLabelStyle,
                            )
                        }
                    }
                }

                // Material 3 1.5.0 Stable HorizontalFloatingToolbar（遵循 02-Components/expressive-components.md）
                HorizontalFloatingToolbar(
                    expanded = true,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = spacing.md),
                ) {
                    FilledIconToggleButton(
                        checked = activeTool == SketchTool.DRAW,
                        onCheckedChange = { activeTool = SketchTool.DRAW },
                    ) {
                        Icon(Icons.Outlined.Create, contentDescription = "绘制原子与化学键")
                    }
                    FilledIconToggleButton(
                        checked = activeTool == SketchTool.RING,
                        onCheckedChange = { activeTool = SketchTool.RING },
                    ) {
                        Icon(Icons.Outlined.Hexagon, contentDescription = "放置苯环模板")
                    }
                    FilledIconToggleButton(
                        checked = activeTool == SketchTool.MOVE,
                        onCheckedChange = { activeTool = SketchTool.MOVE },
                    ) {
                        Icon(Icons.Outlined.OpenWith, contentDescription = "移动原子位置")
                    }
                    FilledIconToggleButton(
                        checked = activeTool == SketchTool.ERASE,
                        onCheckedChange = { activeTool = SketchTool.ERASE },
                    ) {
                        Icon(Icons.Outlined.DeleteOutline, contentDescription = "橡皮擦删除")
                    }
                    IconButton(onClick = ::undo, enabled = undoStack.isNotEmpty()) {
                        Icon(Icons.AutoMirrored.Outlined.Undo, contentDescription = "撤销上一步")
                    }
                    IconButton(onClick = ::redo, enabled = redoStack.isNotEmpty()) {
                        Icon(Icons.AutoMirrored.Outlined.Redo, contentDescription = "重做")
                    }
                    IconButton(onClick = ::clearCanvasWithUndo, enabled = graph.atoms.isNotEmpty()) {
                        Icon(Icons.Outlined.DeleteSweep, contentDescription = "清空画布")
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawChemicalBond(
    p1: Offset,
    p2: Offset,
    order: BondOrder,
    color: Color,
) {
    val dx = p2.x - p1.x
    val dy = p2.y - p1.y
    val len = hypot(dx, dy).coerceAtLeast(1f)
    val nx = -dy / len
    val ny = dx / len
    val stroke = 2.6.dp.toPx()
    val gap = 5.5.dp.toPx()

    when (order) {
        BondOrder.SINGLE -> {
            drawLine(color, p1, p2, strokeWidth = stroke, cap = StrokeCap.Round)
        }
        BondOrder.DOUBLE -> {
            val off = Offset(nx * gap * 0.55f, ny * gap * 0.55f)
            drawLine(color, p1 + off, p2 + off, strokeWidth = stroke, cap = StrokeCap.Round)
            drawLine(color, p1 - off, p2 - off, strokeWidth = stroke, cap = StrokeCap.Round)
        }
        BondOrder.TRIPLE -> {
            val off = Offset(nx * gap, ny * gap)
            drawLine(color, p1, p2, strokeWidth = stroke, cap = StrokeCap.Round)
            drawLine(color, p1 + off, p2 + off, strokeWidth = stroke, cap = StrokeCap.Round)
            drawLine(color, p1 - off, p2 - off, strokeWidth = stroke, cap = StrokeCap.Round)
        }
    }
}

private fun DrawScope.drawAtomBadge(
    center: Offset,
    text: String,
    symbolColor: Color,
    backdropColor: Color,
    textMeasurer: TextMeasurer,
    style: TextStyle,
) {
    val layout = textMeasurer.measure(text, style = style.copy(color = symbolColor))
    val radius = (maxOf(layout.size.width, layout.size.height) * 0.62f).coerceAtLeast(13.dp.toPx())
    drawCircle(color = backdropColor, radius = radius, center = center)
    drawText(
        textLayoutResult = layout,
        topLeft = Offset(
            x = center.x - layout.size.width / 2f,
            y = center.y - layout.size.height / 2f,
        ),
    )
}

private fun cpkTextColor(symbol: String, defaultColor: Color): Color = when (symbol) {
    "O" -> Color(0xFFD32F2F)
    "N" -> Color(0xFF1976D2)
    "S" -> Color(0xFFC49000)
    "P" -> Color(0xFFE65100)
    "F", "Cl" -> Color(0xFF2E7D32)
    "Br" -> Color(0xFF8D3B2B)
    else -> defaultColor
}

private fun snapBondEndpoint(origin: Offset, raw: Offset): Offset {
    val angle = atan2(raw.y - origin.y, raw.x - origin.x)
    val step = (PI / 6.0).toFloat() // 30 度步进对齐自然键角
    val snappedAngle = round(angle / step) * step
    val dist = hypot(raw.x - origin.x, raw.y - origin.y).coerceIn(72f, 150f)
    return Offset(
        x = origin.x + cos(snappedAngle) * dist,
        y = origin.y + sin(snappedAngle) * dist,
    )
}

private fun findHitAtom(graph: ChemGraph2D, pt: Offset, radius: Float = 44f): Atom2D? {
    return graph.atoms.minByOrNull { hypot(it.x - pt.x, it.y - pt.y) }
        ?.takeIf { hypot(it.x - pt.x, it.y - pt.y) <= radius }
}

private fun findHitBond(graph: ChemGraph2D, pt: Offset, threshold: Float = 26f): Bond2D? {
    val map = graph.atoms.associateBy { it.id }
    return graph.bonds.firstOrNull { bond ->
        val a1 = map[bond.fromId] ?: return@firstOrNull false
        val a2 = map[bond.toId] ?: return@firstOrNull false
        pointToSegmentDistance(pt, Offset(a1.x, a1.y), Offset(a2.x, a2.y)) <= threshold
    }
}

private fun pointToSegmentDistance(p: Offset, a: Offset, b: Offset): Float {
    val dx = b.x - a.x
    val dy = b.y - a.y
    val l2 = dx * dx + dy * dy
    if (l2 == 0f) return hypot(p.x - a.x, p.y - a.y)
    val t = (((p.x - a.x) * dx + (p.y - a.y) * dy) / l2).coerceIn(0f, 1f)
    val projX = a.x + t * dx
    val projY = a.y + t * dy
    return hypot(p.x - projX, p.y - projY)
}

@Preview(name = "结构绘图·浅色", showBackground = true)
@Preview(name = "结构绘图·深色", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SketchScreenPreview() {
    ChemStudioTheme(dynamicColor = false) {
        SketchScreen(
            graph = Structure2DPresets.aspirin(),
            onGraphChange = {},
            onPreviewIn3D = {},
            onOpenSettings = {},
        )
    }
}
