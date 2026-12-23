package com.chemstudio.md3.ui.viewer3d

import android.content.res.Configuration
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CenterFocusStrong
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.automirrored.outlined.Label
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.ZoomIn
import androidx.compose.material.icons.outlined.ZoomOut
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconToggleButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.chemstudio.md3.data.Molecule3DLibrary
import com.chemstudio.md3.model.Molecule3D
import com.chemstudio.md3.ui.adaptive.WidthClass
import com.chemstudio.md3.ui.theme.ChemStudioTheme
import com.chemstudio.md3.ui.theme.LocalSpacing
import kotlin.math.hypot

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Viewer3DScreen(
    selectedMolecule: Molecule3D,
    availableMolecules: List<Molecule3D>,
    widthClass: WidthClass,
    reduceAnimation: Boolean,
    onSelectMolecule: (Molecule3D) -> Unit,
    onOpenSettings: () -> Unit,
) {
    val spacing = LocalSpacing.current
    var yaw by rememberSaveable(selectedMolecule.id) { mutableFloatStateOf(0.55f) }
    var pitch by rememberSaveable(selectedMolecule.id) { mutableFloatStateOf(0.35f) }
    var zoom by rememberSaveable(selectedMolecule.id) { mutableFloatStateOf(1.0f) }
    var renderStyleOrdinal by rememberSaveable { mutableIntStateOf(RenderStyle3D.BALL_AND_STICK.ordinal) }
    var showLabels by rememberSaveable { mutableStateOf(true) }
    var autoRotate by rememberSaveable { mutableStateOf(!reduceAnimation) }

    val renderStyle = RenderStyle3D.entries[renderStyleOrdinal]

    // 自动缓慢自转（尊重 reduceAnimation 与用户开关）
    LaunchedEffect(autoRotate, reduceAnimation) {
        if (!autoRotate || reduceAnimation) return@LaunchedEffect
        var lastNanos = 0L
        while (true) {
            withFrameNanos { frameNanos ->
                if (lastNanos != 0L) {
                    val dt = (frameNanos - lastNanos) / 1_000_000_000f
                    yaw += dt * 0.55f
                }
                lastNanos = frameNanos
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "3D 分子浏览器",
                            style = MaterialTheme.typography.titleLarge,
                        )
                        Text(
                            text = "${selectedMolecule.nameZh} · ${selectedMolecule.formula}",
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
        if (widthClass.isAtLeastExpanded) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = spacing.lg, vertical = spacing.sm),
                horizontalArrangement = Arrangement.spacedBy(spacing.lg),
            ) {
                Viewport3DCard(
                    molecule = selectedMolecule,
                    yaw = yaw,
                    pitch = pitch,
                    zoom = zoom,
                    renderStyle = renderStyle,
                    showLabels = showLabels,
                    autoRotate = autoRotate && !reduceAnimation,
                    onRotate = { dYaw, dPitch ->
                        autoRotate = false
                        yaw += dYaw
                        pitch = (pitch + dPitch).coerceIn(-1.52f, 1.52f)
                    },
                    onZoomChange = { factor -> zoom = (zoom * factor).coerceIn(0.45f, 2.4f) },
                    onToggleLabels = { showLabels = !showLabels },
                    onToggleAutoRotate = { autoRotate = !autoRotate },
                    onResetCamera = {
                        yaw = 0.55f
                        pitch = 0.35f
                        zoom = 1.0f
                    },
                    modifier = Modifier
                        .weight(1.4f)
                        .fillMaxHeight(),
                )

                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(spacing.md),
                ) {
                    item(key = "style_selector") {
                        RenderStyleSelector(
                            current = renderStyle,
                            onSelect = { renderStyleOrdinal = it.ordinal },
                        )
                    }
                    item(key = "mol_info") {
                        MoleculeInfoCard(molecule = selectedMolecule)
                    }
                    item(key = "mol_library_title") {
                        Text(
                            text = "分子模型库",
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }
                    items(availableMolecules, key = { it.id }) { mol ->
                        val selected = mol.id == selectedMolecule.id
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectMolecule(mol) },
                            label = { Text("${mol.nameZh} (${mol.formula})") },
                            leadingIcon = if (selected) {
                                { Icon(Icons.Outlined.Check, null, Modifier.size(18.dp)) }
                            } else null,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                verticalArrangement = Arrangement.spacedBy(spacing.sm),
            ) {
                // 分子库快速切换条
                LazyRow(
                    contentPadding = PaddingValues(horizontal = spacing.lg),
                    horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                ) {
                    items(availableMolecules, key = { it.id }) { mol ->
                        val selected = mol.id == selectedMolecule.id
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectMolecule(mol) },
                            label = { Text("${mol.nameZh} ${mol.formula}") },
                            leadingIcon = if (selected) {
                                { Icon(Icons.Outlined.Check, null, Modifier.size(16.dp)) }
                            } else null,
                        )
                    }
                }

                // 模型渲染风格切换（球棍 / 空间填充 / 线框）
                Box(modifier = Modifier.padding(horizontal = spacing.lg)) {
                    RenderStyleSelector(
                        current = renderStyle,
                        onSelect = { renderStyleOrdinal = it.ordinal },
                    )
                }

                // 3D 交互画布
                Viewport3DCard(
                    molecule = selectedMolecule,
                    yaw = yaw,
                    pitch = pitch,
                    zoom = zoom,
                    renderStyle = renderStyle,
                    showLabels = showLabels,
                    autoRotate = autoRotate && !reduceAnimation,
                    onRotate = { dYaw, dPitch ->
                        autoRotate = false
                        yaw += dYaw
                        pitch = (pitch + dPitch).coerceIn(-1.52f, 1.52f)
                    },
                    onZoomChange = { factor -> zoom = (zoom * factor).coerceIn(0.45f, 2.4f) },
                    onToggleLabels = { showLabels = !showLabels },
                    onToggleAutoRotate = { autoRotate = !autoRotate },
                    onResetCamera = {
                        yaw = 0.55f
                        pitch = 0.35f
                        zoom = 1.0f
                    },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = spacing.lg),
                )

                // 底部几何与物化信息卡片
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = spacing.lg)
                        .padding(bottom = spacing.md),
                ) {
                    MoleculeInfoCard(molecule = selectedMolecule)
                }
            }
        }
    }
}

@Composable
private fun RenderStyleSelector(
    current: RenderStyle3D,
    onSelect: (RenderStyle3D) -> Unit,
) {
    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        RenderStyle3D.entries.forEachIndexed { idx, style ->
            SegmentedButton(
                selected = current == style,
                onClick = { onSelect(style) },
                shape = SegmentedButtonDefaults.itemShape(
                    index = idx,
                    count = RenderStyle3D.entries.size,
                ),
                label = { Text(style.labelZh, maxLines = 1) },
            )
        }
    }
}

@Composable
private fun Viewport3DCard(
    molecule: Molecule3D,
    yaw: Float,
    pitch: Float,
    zoom: Float,
    renderStyle: RenderStyle3D,
    showLabels: Boolean,
    autoRotate: Boolean,
    onRotate: (Float, Float) -> Unit,
    onZoomChange: (Float) -> Unit,
    onToggleLabels: () -> Unit,
    onToggleAutoRotate: () -> Unit,
    onResetCamera: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = LocalSpacing.current
    val surfaceLow = MaterialTheme.colorScheme.surfaceContainerLowest
    val surfaceHigh = MaterialTheme.colorScheme.surfaceContainerHigh
    val bondNeutral = MaterialTheme.colorScheme.outline
    val labelStyle = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
    val textMeasurer = rememberTextMeasurer()

    Box(
        modifier = modifier
            .clip(MaterialTheme.shapes.extraLarge)
            .background(
                Brush.radialGradient(
                    colors = listOf(surfaceLow, surfaceHigh),
                )
            ),
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .semantics {
                    contentDescription = "3D 分子交互画布，当前展示 ${molecule.nameZh}，支持拖拽旋转与双指缩放"
                }
                .pointerInput(Unit) {
                    detectTapGestures(onDoubleTap = { onResetCamera() })
                }
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, gestureZoom, _ ->
                        if (gestureZoom != 1f) {
                            onZoomChange(gestureZoom)
                        }
                        if (pan != Offset.Zero) {
                            onRotate(pan.x * 0.0085f, pan.y * 0.0085f)
                        }
                    }
                },
        ) {
            if (molecule.atoms.isEmpty()) return@Canvas

            val cx = size.width / 2f
            val cy = size.height / 2f
            // 根据分子尺寸自动归一化缩放
            val maxExtent = molecule.atoms.maxOfOrNull {
                hypot(hypot(it.x, it.y), it.z)
            }?.coerceAtLeast(1.1f) ?: 1.5f
            val baseScale = (size.minDimension * 0.31f / maxExtent) * zoom

            // 1. 旋转与投影所有原子
            val rotatedList = molecule.atoms.map { a ->
                Molecule3DEngine.rotate(Vec3(a.x, a.y, a.z), yaw, pitch)
            }
            val projected = rotatedList.mapIndexed { idx, rv ->
                val (sx, sy, persp) = Molecule3DEngine.project(rv, cx, cy, baseScale)
                val symbol = molecule.atoms[idx].symbol
                val rPx = Molecule3DEngine.atomicRadius(symbol, renderStyle) * baseScale * persp
                ProjectedAtom(idx, symbol, sx, sy, rv.z, persp, rPx)
            }

            // 2. 构建 Painter 深度队列（原子球体 + 化学键柱体按 Z 从远到近排序）
            val queue = ArrayList<RenderItem3D>(projected.size + molecule.bonds.size)
            projected.forEach { queue.add(RenderItem3D.AtomItem(it)) }
            if (renderStyle != RenderStyle3D.SPACE_FILLING) {
                molecule.bonds.forEach { bond ->
                    val pa = projected.getOrNull(bond.fromIndex)
                    val pb = projected.getOrNull(bond.toIndex)
                    if (pa != null && pb != null) {
                        queue.add(RenderItem3D.BondItem(pa, pb, bond.order))
                    }
                }
            }
            queue.sortBy { it.zDepth }

            // 3. 逐项绘制（含深度雾化与高光球体）
            for (item in queue) {
                when (item) {
                    is RenderItem3D.BondItem -> {
                        draw3DBond(
                            a = item.a,
                            b = item.b,
                            order = item.order,
                            wireframe = renderStyle == RenderStyle3D.WIREFRAME,
                            baseColor = bondNeutral,
                        )
                    }
                    is RenderItem3D.AtomItem -> {
                        draw3DAtomSphere(
                            atom = item.atom,
                            wireframe = renderStyle == RenderStyle3D.WIREFRAME,
                            showLabel = showLabels && renderStyle != RenderStyle3D.WIREFRAME,
                            labelStyle = labelStyle,
                            textMeasurer = textMeasurer,
                        )
                    }
                }
            }
        }

        // 左上角手势提示标签
        Surface(
            shape = MaterialTheme.shapes.small,
            color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.85f),
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(spacing.md),
        ) {
            Text(
                text = "拖拽旋转 · 双指缩放 · 双击复位",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = spacing.sm, vertical = spacing.xs),
            )
        }

        // 底部 Material 3 1.5.0 Stable HorizontalFloatingToolbar
        HorizontalFloatingToolbar(
            expanded = true,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = spacing.md),
        ) {
            FilledIconToggleButton(
                checked = autoRotate,
                onCheckedChange = { onToggleAutoRotate() },
            ) {
                Icon(
                    imageVector = if (autoRotate) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                    contentDescription = if (autoRotate) "暂停自动旋转" else "开启自动旋转",
                )
            }
            FilledIconToggleButton(
                checked = showLabels,
                onCheckedChange = { onToggleLabels() },
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.Label,
                    contentDescription = if (showLabels) "隐藏原子标签" else "显示原子标签",
                )
            }
            IconButton(onClick = { onZoomChange(1.18f) }) {
                Icon(Icons.Outlined.ZoomIn, contentDescription = "放大分子")
            }
            IconButton(onClick = { onZoomChange(0.84f) }) {
                Icon(Icons.Outlined.ZoomOut, contentDescription = "缩小分子")
            }
            IconButton(onClick = onResetCamera) {
                Icon(Icons.Outlined.CenterFocusStrong, contentDescription = "重置 3D 视角")
            }
        }
    }
}

private sealed class RenderItem3D(val zDepth: Float) {
    class AtomItem(val atom: ProjectedAtom) : RenderItem3D(atom.depth)
    class BondItem(
        val a: ProjectedAtom,
        val b: ProjectedAtom,
        val order: Int,
    ) : RenderItem3D((a.depth + b.depth) / 2f)
}

private fun DrawScope.draw3DBond(
    a: ProjectedAtom,
    b: ProjectedAtom,
    order: Int,
    wireframe: Boolean,
    baseColor: Color,
) {
    val p1 = Offset(a.screenX, a.screenY)
    val p2 = Offset(b.screenX, b.screenY)
    val dx = p2.x - p1.x
    val dy = p2.y - p1.y
    val len = hypot(dx, dy).coerceAtLeast(1f)
    val nx = -dy / len
    val ny = dx / len

    val avgScale = (a.scale + b.scale) * 0.5f
    val width = if (wireframe) 3.dp.toPx() * avgScale else 6.5.dp.toPx() * avgScale
    val gap = (if (wireframe) 5.dp.toPx() else 7.5.dp.toPx()) * avgScale
    val mid = Offset((p1.x + p2.x) / 2f, (p1.y + p2.y) / 2f)

    val colorA = if (wireframe) Molecule3DEngine.cpkColor(a.symbol) else lerp(baseColor, Molecule3DEngine.cpkColor(a.symbol), 0.35f)
    val colorB = if (wireframe) Molecule3DEngine.cpkColor(b.symbol) else lerp(baseColor, Molecule3DEngine.cpkColor(b.symbol), 0.35f)

    fun strokeSegment(offset: Offset) {
        drawLine(colorA, p1 + offset, mid + offset, strokeWidth = width, cap = StrokeCap.Round)
        drawLine(colorB, mid + offset, p2 + offset, strokeWidth = width, cap = StrokeCap.Round)
    }

    when (order) {
        1 -> strokeSegment(Offset.Zero)
        2 -> {
            val off = Offset(nx * gap * 0.55f, ny * gap * 0.55f)
            strokeSegment(off)
            strokeSegment(-off)
        }
        else -> {
            val off = Offset(nx * gap * 0.9f, ny * gap * 0.9f)
            strokeSegment(Offset.Zero)
            strokeSegment(off)
            strokeSegment(-off)
        }
    }
}

private fun DrawScope.draw3DAtomSphere(
    atom: ProjectedAtom,
    wireframe: Boolean,
    showLabel: Boolean,
    labelStyle: TextStyle,
    textMeasurer: androidx.compose.ui.text.TextMeasurer,
) {
    val base = Molecule3DEngine.cpkColor(atom.symbol)
    val center = Offset(atom.screenX, atom.screenY)
    val r = atom.radiusPx.coerceAtLeast(4.dp.toPx())

    if (wireframe) {
        drawCircle(color = base, radius = r, center = center)
        return
    }

    // 逼真 3D 径向高光 + 暗部阴影模拟球面光照
    val highlightCenter = Offset(center.x - r * 0.32f, center.y - r * 0.32f)
    val highlightColor = lerp(base, Color.White, 0.72f)
    val shadowColor = lerp(base, Color.Black, 0.45f)

    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(highlightColor, base, shadowColor),
            center = highlightCenter,
            radius = r * 1.45f,
        ),
        radius = r,
        center = center,
    )

    if (showLabel && r >= 11.dp.toPx()) {
        val textColor = if (atom.symbol == "H" || atom.symbol == "S") Color(0xFF171D1E) else Color.White
        val layout = textMeasurer.measure(atom.symbol, style = labelStyle.copy(color = textColor))
        drawText(
            textLayoutResult = layout,
            topLeft = Offset(
                x = center.x - layout.size.width / 2f,
                y = center.y - layout.size.height / 2f,
            ),
        )
    }
}

@Composable
private fun MoleculeInfoCard(molecule: Molecule3D) {
    val spacing = LocalSpacing.current
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(spacing.lg),
            verticalArrangement = Arrangement.spacedBy(spacing.xs),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "${molecule.nameZh} · ${molecule.nameEn}",
                    style = MaterialTheme.typography.titleMedium,
                )
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.primaryContainer,
                ) {
                    Text(
                        text = molecule.formula,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = spacing.sm, vertical = spacing.xs),
                    )
                }
            }
            Text(
                text = "${molecule.geometry} · ${molecule.hybridization} · ${molecule.polarity}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.height(spacing.xxs))
            Text(
                text = molecule.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Preview(name = "3D分子·浅色", showBackground = true)
@Preview(name = "3D分子·深色", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun Viewer3DPreview() {
    ChemStudioTheme(dynamicColor = false) {
        Viewer3DScreen(
            selectedMolecule = Molecule3DLibrary.benzene,
            availableMolecules = Molecule3DLibrary.all,
            widthClass = WidthClass.Compact,
            reduceAnimation = true,
            onSelectMolecule = {},
            onOpenSettings = {},
        )
    }
}
