package com.chemstudio.md3.data

import com.chemstudio.md3.model.Atom3D
import com.chemstudio.md3.model.Bond3D
import com.chemstudio.md3.model.Molecule3D
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * 常用化学分子的精确 3D 笛卡尔坐标库（单位：Ångström）。
 */
object Molecule3DLibrary {

    val water = Molecule3D(
        id = "water",
        nameZh = "水",
        nameEn = "Water",
        formula = "H₂O",
        geometry = "V 形（键角 104.5°）",
        hybridization = "O: sp³ 杂化（2 对孤对电子）",
        polarity = "强极性分子（1.85 D）",
        description = "氧原子两对孤对电子排斥成键电子对，使 H-O-H 键角由 109.5° 压缩至 104.5°，分子间可形成强氢键网络。",
        atoms = listOf(
            Atom3D(0, "O", 0.00f, 0.00f, 0.12f),
            Atom3D(1, "H", 0.76f, 0.00f, -0.47f),
            Atom3D(2, "H", -0.76f, 0.00f, -0.47f),
        ),
        bonds = listOf(
            Bond3D(0, 1, 1),
            Bond3D(0, 2, 1),
        ),
    )

    val methane = Molecule3D(
        id = "methane",
        nameZh = "甲烷",
        nameEn = "Methane",
        formula = "CH₄",
        geometry = "正四面体（键角 109.5°）",
        hybridization = "C: sp³ 杂化",
        polarity = "非极性分子（0 D）",
        description = "最简单的烷烃，四个等效 C-H 键（键长 1.09 Å）指向正四面体顶点，高度对称。",
        atoms = listOf(
            Atom3D(0, "C", 0.00f, 0.00f, 0.00f),
            Atom3D(1, "H", 0.63f, 0.63f, 0.63f),
            Atom3D(2, "H", -0.63f, -0.63f, 0.63f),
            Atom3D(3, "H", -0.63f, 0.63f, -0.63f),
            Atom3D(4, "H", 0.63f, -0.63f, -0.63f),
        ),
        bonds = listOf(
            Bond3D(0, 1, 1),
            Bond3D(0, 2, 1),
            Bond3D(0, 3, 1),
            Bond3D(0, 4, 1),
        ),
    )

    val ammonia = Molecule3D(
        id = "ammonia",
        nameZh = "氨",
        nameEn = "Ammonia",
        formula = "NH₃",
        geometry = "三角锥形（键角 107.0°）",
        hybridization = "N: sp³ 杂化（1 对孤对电子）",
        polarity = "极性分子（1.47 D）",
        description = "氮原子顶端的一对孤对电子赋予氨分子强配位能力与碱性，也是哈伯法合成氨工业的基石。",
        atoms = listOf(
            Atom3D(0, "N", 0.00f, 0.00f, 0.28f),
            Atom3D(1, "H", 0.94f, 0.00f, -0.10f),
            Atom3D(2, "H", -0.47f, 0.81f, -0.10f),
            Atom3D(3, "H", -0.47f, -0.81f, -0.10f),
        ),
        bonds = listOf(
            Bond3D(0, 1, 1),
            Bond3D(0, 2, 1),
            Bond3D(0, 3, 1),
        ),
    )

    val carbonDioxide = Molecule3D(
        id = "co2",
        nameZh = "二氧化碳",
        nameEn = "Carbon Dioxide",
        formula = "CO₂",
        geometry = "直线形（键角 180°）",
        hybridization = "C: sp 杂化（离域 Π₃⁴ 键）",
        polarity = "非极性分子（0 D）",
        description = "两个极性 C=O 双键（键长 1.16 Å）呈 180° 反向抵消，整体为非极性分子，固态称干冰。",
        atoms = listOf(
            Atom3D(0, "C", 0.00f, 0.00f, 0.00f),
            Atom3D(1, "O", -1.16f, 0.00f, 0.00f),
            Atom3D(2, "O", 1.16f, 0.00f, 0.00f),
        ),
        bonds = listOf(
            Bond3D(0, 1, 2),
            Bond3D(0, 2, 2),
        ),
    )

    val benzene: Molecule3D = run {
        val rC = 1.39f
        val rH = 2.47f
        val atoms = buildList {
            for (i in 0 until 6) {
                val a = (2.0 * PI * i / 6.0).toFloat()
                add(Atom3D(i, "C", rC * cos(a), rC * sin(a), 0f))
            }
            for (i in 0 until 6) {
                val a = (2.0 * PI * i / 6.0).toFloat()
                add(Atom3D(6 + i, "H", rH * cos(a), rH * sin(a), 0f))
            }
        }
        val bonds = buildList {
            for (i in 0 until 6) {
                add(Bond3D(i, (i + 1) % 6, if (i % 2 == 0) 2 else 1))
                add(Bond3D(i, 6 + i, 1))
            }
        }
        Molecule3D(
            id = "benzene",
            nameZh = "苯",
            nameEn = "Benzene",
            formula = "C₆H₆",
            geometry = "平面正六边形（键角 120°）",
            hybridization = "C: sp² 杂化（6π 离域大键）",
            polarity = "非极性分子（0 D）",
            description = "芳香族化合物原型，所有 C-C 键完全等同（1.39 Å），符合休克尔 4n+2 芳香性规则。",
            atoms = atoms,
            bonds = bonds,
        )
    }

    val ethanol = Molecule3D(
        id = "ethanol",
        nameZh = "乙醇",
        nameEn = "Ethanol",
        formula = "C₂H₅OH",
        geometry = "四面体链状构象",
        hybridization = "C/O: sp³ 杂化",
        polarity = "极性分子（1.69 D）",
        description = "兼具亲水羟基（-OH）与亲脂乙基（-C₂H₅），能与水及多数有机溶剂任意比例互溶。",
        atoms = listOf(
            Atom3D(0, "C", -1.18f, -0.22f, 0.00f),
            Atom3D(1, "C", 0.28f, 0.21f, 0.00f),
            Atom3D(2, "O", 1.12f, -0.94f, 0.00f),
            Atom3D(3, "H", 2.04f, -0.66f, 0.00f),
            Atom3D(4, "H", -1.78f, 0.68f, 0.00f),
            Atom3D(5, "H", -1.42f, -0.80f, 0.89f),
            Atom3D(6, "H", -1.42f, -0.80f, -0.89f),
            Atom3D(7, "H", 0.52f, 0.80f, 0.89f),
            Atom3D(8, "H", 0.52f, 0.80f, -0.89f),
        ),
        bonds = listOf(
            Bond3D(0, 1, 1),
            Bond3D(1, 2, 1),
            Bond3D(2, 3, 1),
            Bond3D(0, 4, 1),
            Bond3D(0, 5, 1),
            Bond3D(0, 6, 1),
            Bond3D(1, 7, 1),
            Bond3D(1, 8, 1),
        ),
    )

    val sulfuricAcid = Molecule3D(
        id = "h2so4",
        nameZh = "硫酸",
        nameEn = "Sulfuric Acid",
        formula = "H₂SO₄",
        geometry = "畸变四面体",
        hybridization = "S: sp³ 杂化",
        polarity = "强极性分子（2.7 D）",
        description = "化学工业之母，中心硫原子与两个端氧（S=O）和两个羟基（S-OH）相连，具强酸性与脱水性。",
        atoms = listOf(
            Atom3D(0, "S", 0.00f, 0.00f, 0.00f),
            Atom3D(1, "O", 0.00f, 1.24f, 0.72f),
            Atom3D(2, "O", 0.00f, -1.24f, 0.72f),
            Atom3D(3, "O", 1.26f, 0.00f, -0.92f),
            Atom3D(4, "O", -1.26f, 0.00f, -0.92f),
            Atom3D(5, "H", 1.88f, 0.68f, -0.60f),
            Atom3D(6, "H", -1.88f, -0.68f, -0.60f),
        ),
        bonds = listOf(
            Bond3D(0, 1, 2),
            Bond3D(0, 2, 2),
            Bond3D(0, 3, 1),
            Bond3D(0, 4, 1),
            Bond3D(3, 5, 1),
            Bond3D(4, 6, 1),
        ),
    )

    val acetylene = Molecule3D(
        id = "acetylene",
        nameZh = "乙炔",
        nameEn = "Acetylene",
        formula = "C₂H₂",
        geometry = "直线形（键角 180°）",
        hybridization = "C: sp 杂化（C≡C 三键）",
        polarity = "非极性分子（0 D）",
        description = "最简单的炔烃，碳碳三键（1.20 Å）包含一个 σ 键和两个正交 π 键，氧炔焰温度可达 3000°C 以上。",
        atoms = listOf(
            Atom3D(0, "C", -0.60f, 0.00f, 0.00f),
            Atom3D(1, "C", 0.60f, 0.00f, 0.00f),
            Atom3D(2, "H", -1.66f, 0.00f, 0.00f),
            Atom3D(3, "H", 1.66f, 0.00f, 0.00f),
        ),
        bonds = listOf(
            Bond3D(0, 1, 3),
            Bond3D(0, 2, 1),
            Bond3D(1, 3, 1),
        ),
    )

    val caffeine = Molecule3D(
        id = "caffeine",
        nameZh = "咖啡因",
        nameEn = "Caffeine",
        formula = "C₈H₁₀N₄O₂",
        geometry = "平面嘌呤双环 + 三个甲基",
        hybridization = "环骨架 sp² · 甲基 sp³",
        polarity = "极性生物碱（3.64 D）",
        description = "经典黄嘌呤类生物碱，由六元嘧啶二酮环与五元咪唑环稠合而成，广泛存在于咖啡豆与茶叶中。",
        atoms = listOf(
            Atom3D(0, "N", -1.36f, 0.56f, 0.00f),
            Atom3D(1, "C", -1.32f, -0.82f, 0.00f),
            Atom3D(2, "N", -0.10f, -1.48f, 0.00f),
            Atom3D(3, "C", 1.04f, -0.72f, 0.00f),
            Atom3D(4, "C", 0.96f, 0.66f, 0.00f),
            Atom3D(5, "C", -0.26f, 1.36f, 0.00f),
            Atom3D(6, "N", 2.26f, 1.12f, 0.00f),
            Atom3D(7, "C", 3.04f, 0.02f, 0.00f),
            Atom3D(8, "N", 2.34f, -1.10f, 0.00f),
            Atom3D(9, "O", -2.38f, -1.46f, 0.00f),
            Atom3D(10, "O", -0.34f, 2.58f, 0.00f),
            // 三个甲基碳
            Atom3D(11, "C", -2.68f, 1.18f, 0.08f),
            Atom3D(12, "C", -0.02f, -2.94f, -0.08f),
            Atom3D(13, "C", 2.66f, 2.52f, 0.08f),
            Atom3D(14, "H", 4.12f, 0.06f, 0.00f),
        ),
        bonds = listOf(
            Bond3D(0, 1, 1), Bond3D(1, 2, 1), Bond3D(2, 3, 1),
            Bond3D(3, 4, 2), Bond3D(4, 5, 1), Bond3D(5, 0, 1),
            Bond3D(4, 6, 1), Bond3D(6, 7, 1), Bond3D(7, 8, 2), Bond3D(8, 3, 1),
            Bond3D(1, 9, 2), Bond3D(5, 10, 2),
            Bond3D(0, 11, 1), Bond3D(2, 12, 1), Bond3D(6, 13, 1),
            Bond3D(7, 14, 1),
        ),
    )

    val diamondCage = Molecule3D(
        id = "adamantane",
        nameZh = "金刚烷骨架",
        nameEn = "Adamantane Cage",
        formula = "C₁₀（金刚石单元）",
        geometry = "三维椅式四面体笼状结构",
        hybridization = "C: 全部 sp³ 杂化",
        polarity = "非极性高度对称（Td 群）",
        description = "金刚石晶格的最小无张力三维碳笼单元，四个椅式环己烷相互嵌套，赋予金刚石极高硬度。",
        atoms = listOf(
            // 4 bridgehead carbons (tetrahedral)
            Atom3D(0, "C", 0.89f, 0.89f, 0.89f),
            Atom3D(1, "C", -0.89f, -0.89f, 0.89f),
            Atom3D(2, "C", -0.89f, 0.89f, -0.89f),
            Atom3D(3, "C", 0.89f, -0.89f, -0.89f),
            // 6 methylene carbons (octahedral axes)
            Atom3D(4, "C", 0.00f, 0.00f, 1.78f),
            Atom3D(5, "C", 0.00f, 0.00f, -1.78f),
            Atom3D(6, "C", 0.00f, 1.78f, 0.00f),
            Atom3D(7, "C", 0.00f, -1.78f, 0.00f),
            Atom3D(8, "C", 1.78f, 0.00f, 0.00f),
            Atom3D(9, "C", -1.78f, 0.00f, 0.00f),
        ),
        bonds = listOf(
            Bond3D(0, 4, 1), Bond3D(1, 4, 1),
            Bond3D(2, 5, 1), Bond3D(3, 5, 1),
            Bond3D(0, 6, 1), Bond3D(2, 6, 1),
            Bond3D(1, 7, 1), Bond3D(3, 7, 1),
            Bond3D(0, 8, 1), Bond3D(3, 8, 1),
            Bond3D(1, 9, 1), Bond3D(2, 9, 1),
        ),
    )

    val all: List<Molecule3D> = listOf(
        benzene,
        caffeine,
        diamondCage,
        water,
        methane,
        ethanol,
        ammonia,
        sulfuricAcid,
        carbonDioxide,
        acetylene,
    )

    fun findById(id: String): Molecule3D? = all.firstOrNull { it.id == id }

    fun findForElement(symbol: String): Molecule3D {
        return all.firstOrNull { mol -> mol.atoms.any { it.symbol == symbol } } ?: benzene
    }
}
