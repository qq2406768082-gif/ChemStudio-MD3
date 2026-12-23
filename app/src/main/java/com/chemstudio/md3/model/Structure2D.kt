package com.chemstudio.md3.model

import androidx.compose.runtime.Immutable
import com.chemstudio.md3.data.PeriodicTableData
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

enum class BondOrder(val order: Int, val labelZh: String) {
    SINGLE(1, "单键"),
    DOUBLE(2, "双键"),
    TRIPLE(3, "三键");

    fun next(): BondOrder = when (this) {
        SINGLE -> DOUBLE
        DOUBLE -> TRIPLE
        TRIPLE -> SINGLE
    }
}

@Immutable
data class Atom2D(
    val id: Int,
    val symbol: String,
    val x: Float,
    val y: Float,
)

@Immutable
data class Bond2D(
    val id: Int,
    val fromId: Int,
    val toId: Int,
    val order: BondOrder = BondOrder.SINGLE,
)

@Immutable
data class ChemGraph2D(
    val atoms: List<Atom2D> = emptyList(),
    val bonds: List<Bond2D> = emptyList(),
    val nextId: Int = 1,
)

@Immutable
data class StructureAnalysis(
    val formulaPretty: String,
    val formulaPlain: String,
    val molarMass: Double,
    val atomCountWithH: Int,
    val heavyAtomCount: Int,
    val bondCount: Int,
    val unsaturationIndex: Double?,
    val elementCounts: Map<String, Int>,
)

object Structure2DAnalyzer {

    private val standardValence = mapOf(
        "H" to 1,
        "B" to 3,
        "C" to 4,
        "N" to 3,
        "O" to 2,
        "F" to 1,
        "Si" to 4,
        "P" to 3,
        "S" to 2,
        "Cl" to 1,
        "Br" to 1,
        "I" to 1,
    )

    fun implicitHydrogenCount(atom: Atom2D, bonds: List<Bond2D>): Int {
        val targetValence = standardValence[atom.symbol] ?: return 0
        if (atom.symbol == "H") return 0
        val used = bonds
            .filter { it.fromId == atom.id || it.toId == atom.id }
            .sumOf { it.order.order }
        return (targetValence - used).coerceAtLeast(0)
    }

    fun analyze(graph: ChemGraph2D): StructureAnalysis {
        if (graph.atoms.isEmpty()) {
            return StructureAnalysis(
                formulaPretty = "—",
                formulaPlain = "",
                molarMass = 0.0,
                atomCountWithH = 0,
                heavyAtomCount = 0,
                bondCount = 0,
                unsaturationIndex = null,
                elementCounts = emptyMap(),
            )
        }

        val counts = LinkedHashMap<String, Int>()
        var implicitH = 0
        for (atom in graph.atoms) {
            counts[atom.symbol] = (counts[atom.symbol] ?: 0) + 1
            implicitH += implicitHydrogenCount(atom, graph.bonds)
        }
        if (implicitH > 0) {
            counts["H"] = (counts["H"] ?: 0) + implicitH
        }

        // Hill 排序：含碳分子按 C, H, 其余字母序；不含碳则全按字母序
        val orderedSymbols = if (counts.containsKey("C")) {
            buildList {
                add("C")
                if (counts.containsKey("H")) add("H")
                addAll(counts.keys.filter { it != "C" && it != "H" }.sorted())
            }
        } else {
            counts.keys.sorted()
        }

        val plain = buildString {
            for (sym in orderedSymbols) {
                val n = counts[sym] ?: 0
                if (n > 0) {
                    append(sym)
                    if (n > 1) append(n)
                }
            }
        }
        val pretty = toSubscriptFormula(plain)

        val molarMass = counts.entries.sumOf { (sym, count) ->
            (PeriodicTableData.bySymbol[sym]?.atomicMass ?: 0.0) * count
        }

        val cCount = counts["C"] ?: 0
        val hCount = counts["H"] ?: 0
        val nCount = counts["N"] ?: 0
        val xCount = (counts["F"] ?: 0) + (counts["Cl"] ?: 0) + (counts["Br"] ?: 0) + (counts["I"] ?: 0)
        val ihd = if (cCount > 0) {
            cCount + 1.0 - (hCount + xCount - nCount) / 2.0
        } else null

        val totalAtoms = counts.values.sum()
        val heavyAtoms = graph.atoms.count { it.symbol != "H" }

        return StructureAnalysis(
            formulaPretty = pretty,
            formulaPlain = plain,
            molarMass = molarMass,
            atomCountWithH = totalAtoms,
            heavyAtomCount = heavyAtoms,
            bondCount = graph.bonds.size,
            unsaturationIndex = ihd,
            elementCounts = counts,
        )
    }

    /**
     * 将 2D 绘图结构智能提升为可交互旋转的 3D 球棍模型（含立体 Z 扰动与自动补全隐式氢原子）。
     */
    fun toMolecule3D(graph: ChemGraph2D, title: String = "自绘分子"): Molecule3D {
        val analysis = analyze(graph)
        if (graph.atoms.isEmpty()) {
            return Molecule3D(
                id = "custom_empty",
                nameZh = title,
                nameEn = "Custom Structure",
                formula = "—",
                geometry = "空白画布",
                hybridization = "—",
                polarity = "—",
                description = "请在 2D 绘图板中绘制分子结构。",
                atoms = emptyList(),
                bonds = emptyList(),
            )
        }

        val cx = graph.atoms.map { it.x }.average().toFloat()
        val cy = graph.atoms.map { it.y }.average().toFloat()

        // 估算平均键长并归一到 ~1.45 Å
        val avgLenPx = graph.bonds.mapNotNull { b ->
            val a1 = graph.atoms.firstOrNull { it.id == b.fromId }
            val a2 = graph.atoms.firstOrNull { it.id == b.toId }
            if (a1 != null && a2 != null) {
                sqrt((a1.x - a2.x) * (a1.x - a2.x) + (a1.y - a2.y) * (a1.y - a2.y))
            } else null
        }.takeIf { it.isNotEmpty() }?.average()?.toFloat()?.coerceAtLeast(24f) ?: 130f

        val scale = 1.48f / avgLenPx
        val atoms3D = mutableListOf<Atom3D>()
        val bonds3D = mutableListOf<Bond3D>()
        val idToIdx = HashMap<Int, Int>()

        graph.atoms.forEachIndexed { idx, a ->
            val attachedBonds = graph.bonds.filter { it.fromId == a.id || it.toId == a.id }
            val isSp3 = attachedBonds.all { it.order == BondOrder.SINGLE } && a.symbol == "C"
            val zOffset = if (isSp3) if (idx % 2 == 0) 0.24f else -0.24f else 0f
            idToIdx[a.id] = idx
            atoms3D.add(
                Atom3D(
                    id = idx,
                    symbol = a.symbol,
                    x = (a.x - cx) * scale,
                    y = -(a.y - cy) * scale,
                    z = zOffset,
                )
            )
        }

        for (b in graph.bonds) {
            val i1 = idToIdx[b.fromId] ?: continue
            val i2 = idToIdx[b.toId] ?: continue
            bonds3D.add(Bond3D(i1, i2, b.order.order))
        }

        // 自动按几何方向补全隐式氢原子，使 3D 视图真实饱满
        val baseCount = atoms3D.size
        for (i in 0 until baseCount) {
            val atom2d = graph.atoms[i]
            val hNeeded = implicitHydrogenCount(atom2d, graph.bonds)
            if (hNeeded <= 0) continue

            val origin = atoms3D[i]
            val neighborIndices = bonds3D.mapNotNull {
                when {
                    it.fromIndex == i -> it.toIndex
                    it.toIndex == i -> it.fromIndex
                    else -> null
                }
            }

            // 计算远离已有邻居的主方向
            var dirX = 0f
            var dirY = 0f
            var dirZ = 0f
            for (ni in neighborIndices) {
                val nb = atoms3D[ni]
                dirX += (origin.x - nb.x)
                dirY += (origin.y - nb.y)
                dirZ += (origin.z - nb.z)
            }
            val norm = sqrt(dirX * dirX + dirY * dirY + dirZ * dirZ)
            if (norm > 0.05f) {
                dirX /= norm; dirY /= norm; dirZ /= norm
            } else {
                dirX = 0f; dirY = 1f; dirZ = 0f
            }

            val bondLen = 1.06f
            for (hIdx in 0 until hNeeded) {
                val (hx, hy, hz) = when (hNeeded) {
                    1 -> Triple(
                        origin.x + dirX * bondLen,
                        origin.y + dirY * bondLen,
                        origin.z + dirZ * bondLen,
                    )
                    2 -> {
                        val sign = if (hIdx == 0) 1f else -1f
                        Triple(
                            origin.x + dirX * 0.72f * bondLen,
                            origin.y + dirY * 0.72f * bondLen,
                            origin.z + sign * 0.69f * bondLen,
                        )
                    }
                    else -> {
                        val angle = (2.0 * PI * hIdx / hNeeded).toFloat()
                        val perpX = -dirY
                        val perpY = dirX
                        val pNorm = sqrt(perpX * perpX + perpY * perpY).coerceAtLeast(0.001f)
                        val ux = perpX / pNorm
                        val uy = perpY / pNorm
                        val spread = 0.82f
                        val forward = 0.45f
                        Triple(
                            origin.x + (dirX * forward + ux * cos(angle) * spread) * bondLen,
                            origin.y + (dirY * forward + uy * cos(angle) * spread) * bondLen,
                            origin.z + (dirZ * forward + sin(angle) * spread) * bondLen,
                        )
                    }
                }
                val newIdx = atoms3D.size
                atoms3D.add(Atom3D(newIdx, "H", hx, hy, hz))
                bonds3D.add(Bond3D(i, newIdx, 1))
            }
        }

        return Molecule3D(
            id = "custom_drawn",
            nameZh = "$title (${analysis.formulaPretty})",
            nameEn = "Custom 2D → 3D Structure",
            formula = analysis.formulaPretty,
            geometry = "由 2D 绘图实时构建",
            hybridization = "自动价态补氢",
            polarity = "自定义分子",
            description = "基于 2D 结构绘图板自动推算隐式氢原子与空间立体构型生成的 3D 分子模型。支持自由拖拽旋转与缩放。",
            atoms = atoms3D,
            bonds = bonds3D,
        )
    }

    fun toSubscriptFormula(plain: String): String {
        val map = mapOf(
            '0' to '₀', '1' to '₁', '2' to '₂', '3' to '₃', '4' to '₄',
            '5' to '₅', '6' to '₆', '7' to '₇', '8' to '₈', '9' to '₉',
        )
        return buildString(plain.length) {
            for (ch in plain) {
                append(map[ch] ?: ch)
            }
        }
    }
}

object Structure2DPresets {

    fun benzene(cx: Float = 360f, cy: Float = 320f, radius: Float = 110f): ChemGraph2D {
        return createRing(cx, cy, radius, sides = 6, aromatic = true)
    }

    fun createRing(
        cx: Float,
        cy: Float,
        radius: Float,
        sides: Int,
        aromatic: Boolean,
        startId: Int = 1,
    ): ChemGraph2D {
        val atoms = (0 until sides).map { i ->
            val angle = (-PI / 2.0 + 2.0 * PI * i / sides).toFloat()
            Atom2D(
                id = startId + i,
                symbol = "C",
                x = cx + radius * cos(angle),
                y = cy + radius * sin(angle),
            )
        }
        val bonds = (0 until sides).map { i ->
            val from = atoms[i].id
            val to = atoms[(i + 1) % sides].id
            val order = if (aromatic && i % 2 == 0) BondOrder.DOUBLE else BondOrder.SINGLE
            Bond2D(id = startId + sides + i, fromId = from, toId = to, order = order)
        }
        return ChemGraph2D(atoms = atoms, bonds = bonds, nextId = startId + sides * 2)
    }

    fun ethanol(cx: Float = 360f, cy: Float = 320f): ChemGraph2D {
        val len = 115f
        val dy = len * 0.5f
        val dx = len * 0.866f
        val atoms = listOf(
            Atom2D(1, "C", cx - dx, cy + dy * 0.5f),
            Atom2D(2, "C", cx, cy - dy * 0.5f),
            Atom2D(3, "O", cx + dx, cy + dy * 0.5f),
        )
        val bonds = listOf(
            Bond2D(4, 1, 2, BondOrder.SINGLE),
            Bond2D(5, 2, 3, BondOrder.SINGLE),
        )
        return ChemGraph2D(atoms, bonds, nextId = 6)
    }

    fun aceticAcid(cx: Float = 360f, cy: Float = 320f): ChemGraph2D {
        val len = 110f
        val dx = len * 0.866f
        val dy = len * 0.5f
        val atoms = listOf(
            Atom2D(1, "C", cx - dx, cy + dy),
            Atom2D(2, "C", cx, cy),
            Atom2D(3, "O", cx, cy - len),
            Atom2D(4, "O", cx + dx, cy + dy),
        )
        val bonds = listOf(
            Bond2D(5, 1, 2, BondOrder.SINGLE),
            Bond2D(6, 2, 3, BondOrder.DOUBLE),
            Bond2D(7, 2, 4, BondOrder.SINGLE),
        )
        return ChemGraph2D(atoms, bonds, nextId = 8)
    }

    fun aspirin(cx: Float = 360f, cy: Float = 340f): ChemGraph2D {
        val r = 92f
        val ring = createRing(cx - 50f, cy, r, 6, aromatic = true, startId = 1)
        val atoms = ring.atoms.toMutableList()
        val bonds = ring.bonds.toMutableList()
        var nid = ring.nextId

        // 羧基 (-COOH) 接在 2 号碳 (右侧上角)
        val c1 = atoms[1]
        val cCarb = Atom2D(nid++, "C", c1.x + 86f, c1.y - 44f)
        val oDouble = Atom2D(nid++, "O", cCarb.x, cCarb.y - 84f)
        val oHydroxyl = Atom2D(nid++, "O", cCarb.x + 78f, cCarb.y + 42f)
        atoms.addAll(listOf(cCarb, oDouble, oHydroxyl))
        bonds.add(Bond2D(nid++, c1.id, cCarb.id, BondOrder.SINGLE))
        bonds.add(Bond2D(nid++, cCarb.id, oDouble.id, BondOrder.DOUBLE))
        bonds.add(Bond2D(nid++, cCarb.id, oHydroxyl.id, BondOrder.SINGLE))

        // 乙酰氧基 (-OCOCH3) 接在 3 号碳 (右侧下角)
        val c2 = atoms[2]
        val oEster = Atom2D(nid++, "O", c2.x + 86f, c2.y + 44f)
        val cAc = Atom2D(nid++, "C", oEster.x + 82f, oEster.y - 40f)
        val oAc = Atom2D(nid++, "O", cAc.x, cAc.y + 84f)
        val cMe = Atom2D(nid++, "C", cAc.x + 76f, cAc.y - 44f)
        atoms.addAll(listOf(oEster, cAc, oAc, cMe))
        bonds.add(Bond2D(nid++, c2.id, oEster.id, BondOrder.SINGLE))
        bonds.add(Bond2D(nid++, oEster.id, cAc.id, BondOrder.SINGLE))
        bonds.add(Bond2D(nid++, cAc.id, oAc.id, BondOrder.DOUBLE))
        bonds.add(Bond2D(nid++, cAc.id, cMe.id, BondOrder.SINGLE))

        return ChemGraph2D(atoms, bonds, nextId = nid)
    }

    fun phenol(cx: Float = 360f, cy: Float = 320f): ChemGraph2D {
        val ring = createRing(cx - 20f, cy, 100f, 6, aromatic = true, startId = 1)
        val atoms = ring.atoms.toMutableList()
        val bonds = ring.bonds.toMutableList()
        var nid = ring.nextId
        val cTop = atoms[0]
        val o = Atom2D(nid++, "O", cTop.x, cTop.y - 98f)
        atoms.add(o)
        bonds.add(Bond2D(nid++, cTop.id, o.id, BondOrder.SINGLE))
        return ChemGraph2D(atoms, bonds, nextId = nid)
    }
}
