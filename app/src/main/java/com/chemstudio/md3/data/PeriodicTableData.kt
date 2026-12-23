package com.chemstudio.md3.data

import com.chemstudio.md3.model.ChemicalElement
import com.chemstudio.md3.model.ElementCategory
import com.chemstudio.md3.model.ElementCategory.ACTINIDE
import com.chemstudio.md3.model.ElementCategory.ALKALINE_EARTH
import com.chemstudio.md3.model.ElementCategory.ALKALI_METAL
import com.chemstudio.md3.model.ElementCategory.HALOGEN
import com.chemstudio.md3.model.ElementCategory.LANTHANIDE
import com.chemstudio.md3.model.ElementCategory.METALLOID
import com.chemstudio.md3.model.ElementCategory.NOBLE_GAS
import com.chemstudio.md3.model.ElementCategory.POST_TRANSITION
import com.chemstudio.md3.model.ElementCategory.REACTIVE_NONMETAL
import com.chemstudio.md3.model.ElementCategory.TRANSITION_METAL
import com.chemstudio.md3.model.StandardState
import com.chemstudio.md3.model.StandardState.GAS
import com.chemstudio.md3.model.StandardState.LIQUID
import com.chemstudio.md3.model.StandardState.SOLID
import com.chemstudio.md3.model.StandardState.UNKNOWN

/**
 * 完整 118 种 IUPAC 化学元素离线数据库（含标准原子量、电子层分布、Pauling 电负性、熔沸点与典型化学性质）。
 */
object PeriodicTableData {

    private fun el(
        z: Int,
        sym: String,
        zh: String,
        en: String,
        mass: Double,
        cat: ElementCategory,
        period: Int,
        group: Int,
        row: Int,
        col: Int,
        block: String,
        state: StandardState,
        enVal: Double?,
        cfg: String,
        shells: List<Int>,
        ox: String,
        mp: Double?,
        bp: Double?,
        summary: String,
    ) = ChemicalElement(z, sym, zh, en, mass, cat, period, group, row, col, block, state, enVal, cfg, shells, ox, mp, bp, summary)

    val elements: List<ChemicalElement> = listOf(
        // Period 1
        el(1, "H", "氢", "Hydrogen", 1.008, REACTIVE_NONMETAL, 1, 1, 1, 1, "s", GAS, 2.20, "1s¹", listOf(1), "-1, +1", 13.99, 20.27, "宇宙中含量最丰富的元素，是最轻的气体，参与构成水与几乎所有有机化合物。"),
        el(2, "He", "氦", "Helium", 4.0026, NOBLE_GAS, 1, 18, 1, 18, "s", GAS, null, "1s²", listOf(2), "0", 0.95, 4.22, "最难液化的惰性气体，常用于超导磁体低温冷却与保护气氛。"),
        // Period 2
        el(3, "Li", "锂", "Lithium", 6.94, ALKALI_METAL, 2, 1, 2, 1, "s", SOLID, 0.98, "[He] 2s¹", listOf(2, 1), "+1", 453.65, 1603.0, "密度最小的金属，电化学势极低，是现代锂离子电池的核心材料。"),
        el(4, "Be", "铍", "Beryllium", 9.0122, ALKALINE_EARTH, 2, 2, 2, 2, "s", SOLID, 1.57, "[He] 2s²", listOf(2, 2), "+2", 1560.0, 2742.0, "质轻且刚度极高的碱土金属，X 射线穿透率高，常用于航天合金与 X 光窗口。"),
        el(5, "B", "硼", "Boron", 10.81, METALLOID, 2, 13, 2, 13, "p", SOLID, 2.04, "[He] 2s² 2p¹", listOf(2, 3), "+3", 2349.0, 4200.0, "缺电子类金属，可形成多中心硼烷簇及高耐热硼硅酸盐玻璃。"),
        el(6, "C", "碳", "Carbon", 12.011, REACTIVE_NONMETAL, 2, 14, 2, 14, "p", SOLID, 2.55, "[He] 2s² 2p²", listOf(2, 4), "-4, +2, +4", 3823.0, 4098.0, "有机化学与生命的骨架元素，具有金刚石、石墨、富勒烯与石墨烯等丰富同素异形体。"),
        el(7, "N", "氮", "Nitrogen", 14.007, REACTIVE_NONMETAL, 2, 15, 2, 15, "p", GAS, 3.04, "[He] 2s² 2p³", listOf(2, 5), "-3, +3, +5", 63.15, 77.36, "占大气 78%，N≡N 三键键能极高，是氨基酸、核酸与化肥工业的核心元素。"),
        el(8, "O", "氧", "Oxygen", 15.999, REACTIVE_NONMETAL, 2, 16, 2, 16, "p", GAS, 3.44, "[He] 2s² 2p⁴", listOf(2, 6), "-2, -1", 54.36, 90.19, "地壳中质量占比最高的元素，强氧化剂，支持燃烧与生物有氧呼吸。"),
        el(9, "F", "氟", "Fluorine", 18.998, HALOGEN, 2, 17, 2, 17, "p", GAS, 3.98, "[He] 2s² 2p⁵", listOf(2, 7), "-1", 53.48, 85.03, "电负性最强的元素，化学性质极活泼，广泛用于含氟高分子（如 PTFE）与医药分子修饰。"),
        el(10, "Ne", "氖", "Neon", 20.180, NOBLE_GAS, 2, 18, 2, 18, "p", GAS, null, "[He] 2s² 2p⁶", listOf(2, 8), "0", 24.56, 27.10, "单原子稀有气体，高压放电时发出标志性橙红色辉光，用于霓虹灯与激光器。"),
        // Period 3
        el(11, "Na", "钠", "Sodium", 22.990, ALKALI_METAL, 3, 1, 3, 1, "s", SOLID, 0.93, "[Ne] 3s¹", listOf(2, 8, 1), "+1", 370.94, 1156.0, "质软、遇水剧烈放氢的碱金属，钠离子在细胞电生理传导中至关重要。"),
        el(12, "Mg", "镁", "Magnesium", 24.305, ALKALINE_EARTH, 3, 2, 3, 2, "s", SOLID, 1.31, "[Ne] 3s²", listOf(2, 8, 2), "+2", 923.0, 1363.0, "叶绿素分子的中心金属离子，燃烧发出耀眼白光，也是常用轻质结构合金。"),
        el(13, "Al", "铝", "Aluminium", 26.982, POST_TRANSITION, 3, 13, 3, 13, "p", SOLID, 1.61, "[Ne] 3s² 3p¹", listOf(2, 8, 3), "+3", 933.47, 2743.0, "地壳中含量最丰富的金属，表面致密氧化膜赋予其优异耐腐蚀性与两性特征。"),
        el(14, "Si", "硅", "Silicon", 28.085, METALLOID, 3, 14, 3, 14, "p", SOLID, 1.90, "[Ne] 3s² 3p²", listOf(2, 8, 4), "-4, +4", 1687.0, 3538.0, "现代微电子芯片与光伏产业的半导体基石，也是硅酸盐岩石的主要成分。"),
        el(15, "P", "磷", "Phosphorus", 30.974, REACTIVE_NONMETAL, 3, 15, 3, 15, "p", SOLID, 2.19, "[Ne] 3s² 3p³", listOf(2, 8, 5), "-3, +3, +5", 317.3, 553.7, "构成 DNA 骨架与 ATP 能量分子的必需元素，常见白磷、红磷与黑磷同素异形体。"),
        el(16, "S", "硫", "Sulfur", 32.06, REACTIVE_NONMETAL, 3, 16, 3, 16, "p", SOLID, 2.58, "[Ne] 3s² 3p⁴", listOf(2, 8, 6), "-2, +4, +6", 388.36, 717.8, "多价态非金属，常温下常以 S₈ 环状分子存在，是硫酸工业与橡胶硫化的关键原料。"),
        el(17, "Cl", "氯", "Chlorine", 35.45, HALOGEN, 3, 17, 3, 17, "p", GAS, 3.16, "[Ne] 3s² 3p⁵", listOf(2, 8, 7), "-1, +1, +5, +7", 171.6, 239.11, "黄绿色刺激性卤素气体，强氧化剂，广泛用于水消毒、PVC 合成与精细化工。"),
        el(18, "Ar", "氩", "Argon", 39.948, NOBLE_GAS, 3, 18, 3, 18, "p", GAS, null, "[Ne] 3s² 3p⁶", listOf(2, 8, 8), "0", 83.81, 87.30, "大气中含量第三的气体，实验室无水无氧手套箱与 Schlenk 线常用惰性保护气。"),
        // Period 4
        el(19, "K", "钾", "Potassium", 39.098, ALKALI_METAL, 4, 1, 4, 1, "s", SOLID, 0.82, "[Ar] 4s¹", listOf(2, 8, 8, 1), "+1", 336.7, 1032.0, "比钠更活泼的碱金属，焰色反应呈紫色，是植物生长三大营养元素之一。"),
        el(20, "Ca", "钙", "Calcium", 40.078, ALKALINE_EARTH, 4, 2, 4, 2, "s", SOLID, 1.00, "[Ar] 4s²", listOf(2, 8, 8, 2), "+2", 1115.0, 1757.0, "骨骼与牙齿中羟基磷灰石的主要金属成分，广泛存在于石灰石和水泥建材中。"),
        el(21, "Sc", "钪", "Scandium", 44.956, TRANSITION_METAL, 4, 3, 4, 3, "d", SOLID, 1.36, "[Ar] 3d¹ 4s²", listOf(2, 8, 9, 2), "+3", 1814.0, 3109.0, "最轻的过渡金属，少量掺入铝合金即可显著提升强度与焊接性能。"),
        el(22, "Ti", "钛", "Titanium", 47.867, TRANSITION_METAL, 4, 4, 4, 4, "d", SOLID, 1.54, "[Ar] 3d² 4s²", listOf(2, 8, 10, 2), "+2, +3, +4", 1941.0, 3560.0, "高比强度、耐腐蚀且具生物相容性的金属，TiO₂ 是重要的光催化剂与白色颜料。"),
        el(23, "V", "钒", "Vanadium", 50.942, TRANSITION_METAL, 4, 5, 4, 5, "d", SOLID, 1.63, "[Ar] 3d³ 4s²", listOf(2, 8, 11, 2), "+2, +3, +4, +5", 2183.0, 3680.0, "不同价态离子呈现紫、绿、蓝、黄绚丽色彩，广泛用于全钒液流电池与高强钢。"),
        el(24, "Cr", "铬", "Chromium", 51.996, TRANSITION_METAL, 4, 6, 4, 6, "d", SOLID, 1.66, "[Ar] 3d⁵ 4s¹", listOf(2, 8, 13, 1), "+2, +3, +6", 2180.0, 2944.0, "半满 3d⁵ 电子排布例外元素，硬度高且抗锈蚀，是不锈钢不可或缺的合金元素。"),
        el(25, "Mn", "锰", "Manganese", 54.938, TRANSITION_METAL, 4, 7, 4, 7, "d", SOLID, 1.55, "[Ar] 3d⁵ 4s²", listOf(2, 8, 13, 2), "+2, +4, +7", 1519.0, 2334.0, "氧化态极为丰富，高锰酸钾（KMnO₄）是经典的强氧化剂与氧化还原滴定剂。"),
        el(26, "Fe", "铁", "Iron", 55.845, TRANSITION_METAL, 4, 8, 4, 8, "d", SOLID, 1.83, "[Ar] 3d⁶ 4s²", listOf(2, 8, 14, 2), "+2, +3", 1811.0, 3134.0, "人类工业文明最核心的金属，也是血红蛋白结合氧气的配位中心。"),
        el(27, "Co", "钴", "Cobalt", 58.933, TRANSITION_METAL, 4, 9, 4, 9, "d", SOLID, 1.88, "[Ar] 3d⁷ 4s²", listOf(2, 8, 15, 2), "+2, +3", 1768.0, 3200.0, "维生素 B₁₂ 的核心金属，用于三元锂电池正极材料、高温合金与钴蓝颜料。"),
        el(28, "Ni", "镍", "Nickel", 58.693, TRANSITION_METAL, 4, 10, 4, 10, "d", SOLID, 1.91, "[Ar] 3d⁸ 4s²", listOf(2, 8, 16, 2), "+2, +3", 1728.0, 3003.0, "优异的加氢催化剂（如雷尼镍），广泛用于不锈钢、电镀与储能电池。"),
        el(29, "Cu", "铜", "Copper", 63.546, TRANSITION_METAL, 4, 11, 4, 11, "d", SOLID, 1.90, "[Ar] 3d¹⁰ 4s¹", listOf(2, 8, 18, 1), "+1, +2", 1357.77, 2835.0, "导电与导热性能名列前茅的紫红色金属，其配合物常呈迷人的深蓝色或青绿色。"),
        el(30, "Zn", "锌", "Zinc", 65.38, TRANSITION_METAL, 4, 12, 4, 12, "d", SOLID, 1.65, "[Ar] 3d¹⁰ 4s²", listOf(2, 8, 18, 2), "+2", 692.68, 1180.0, "两性金属，常用于钢铁镀锌防腐、干电池负极以及多种生物酶的辅因子。"),
        el(31, "Ga", "镓", "Gallium", 69.723, POST_TRANSITION, 4, 13, 4, 13, "p", SOLID, 1.81, "[Ar] 3d¹⁰ 4s² 4p¹", listOf(2, 8, 18, 3), "+3", 302.91, 2673.0, "熔点仅 29.76°C 置于掌心即可熔化，GaN 与 GaAs 是射频和 LED 关键半导体。"),
        el(32, "Ge", "锗", "Germanium", 72.630, METALLOID, 4, 14, 4, 14, "p", SOLID, 2.01, "[Ar] 3d¹⁰ 4s² 4p²", listOf(2, 8, 18, 4), "+2, +4", 1211.4, 3106.0, "门捷列夫预言的「类硅」，曾用于首批晶体管，现广泛用于红外光学与光纤。"),
        el(33, "As", "砷", "Arsenic", 74.922, METALLOID, 4, 15, 4, 15, "p", SOLID, 2.18, "[Ar] 3d¹⁰ 4s² 4p³", listOf(2, 8, 18, 5), "-3, +3, +5", 1090.0, 887.0, "典型类金属，常压下加热直接升华，用于半导体掺杂剂（如砷化镓）。"),
        el(34, "Se", "硒", "Selenium", 78.971, REACTIVE_NONMETAL, 4, 16, 4, 16, "p", SOLID, 2.55, "[Ar] 3d¹⁰ 4s² 4p⁴", listOf(2, 8, 18, 6), "-2, +4, +6", 494.0, 958.0, "具有显著光电导效应，是人体谷胱甘肽过氧化物酶的必需微量元素。"),
        el(35, "Br", "溴", "Bromine", 79.904, HALOGEN, 4, 17, 4, 17, "p", LIQUID, 2.96, "[Ar] 3d¹⁰ 4s² 4p⁵", listOf(2, 8, 18, 7), "-1, +1, +5", 265.8, 332.0, "常温下唯一的液态非金属，呈深红棕色易挥发，有机化学中常用于烯烃加成检验。"),
        el(36, "Kr", "氪", "Krypton", 83.798, NOBLE_GAS, 4, 18, 4, 18, "p", GAS, 3.00, "[Ar] 3d¹⁰ 4s² 4p⁶", listOf(2, 8, 18, 8), "0, +2", 115.78, 119.93, "稀有气体，可与氟形成 KrF₂，曾用于定义国际单位制的「米」标准，也用于准分子激光。"),
        // Period 5
        el(37, "Rb", "铷", "Rubidium", 85.468, ALKALI_METAL, 5, 1, 5, 1, "s", SOLID, 0.82, "[Kr] 5s¹", listOf(2, 8, 18, 8, 1), "+1", 312.45, 961.0, "极易电离的碱金属，广泛应用于高精度铷原子钟与冷原子玻色-爱因斯坦凝聚实验。"),
        el(38, "Sr", "锶", "Strontium", 87.62, ALKALINE_EARTH, 5, 2, 5, 2, "s", SOLID, 0.95, "[Kr] 5s²", listOf(2, 8, 18, 8, 2), "+2", 1050.0, 1650.0, "焰色反应呈鲜艳洋红色，广泛用于烟火显色、光晶格原子钟与永磁铁氧体。"),
        el(39, "Y", "钇", "Yttrium", 88.906, TRANSITION_METAL, 5, 3, 5, 3, "d", SOLID, 1.22, "[Kr] 4d¹ 5s²", listOf(2, 8, 18, 9, 2), "+3", 1799.0, 3203.0, "稀土家族成员，用于 YAG 固体激光晶体与高温超导体 YBCO。"),
        el(40, "Zr", "锆", "Zirconium", 91.224, TRANSITION_METAL, 5, 4, 5, 4, "d", SOLID, 1.33, "[Kr] 4d² 5s²", listOf(2, 8, 18, 10, 2), "+4", 2128.0, 4650.0, "热中子吸收截面极低，用于核反应堆燃料包壳，ZrO₂ 陶瓷具有极高韧性。"),
        el(41, "Nb", "铌", "Niobium", 92.906, TRANSITION_METAL, 5, 5, 5, 5, "d", SOLID, 1.60, "[Kr] 4d⁴ 5s¹", listOf(2, 8, 18, 12, 1), "+5", 2750.0, 5017.0, "高熔点难熔金属，NbTi 与 Nb₃Sn 是 MRI 和粒子加速器最常用的超导磁体线材。"),
        el(42, "Mo", "钼", "Molybdenum", 95.95, TRANSITION_METAL, 5, 6, 5, 6, "d", SOLID, 2.16, "[Kr] 4d⁵ 5s¹", listOf(2, 8, 18, 13, 1), "+4, +6", 2896.0, 4912.0, "固氮酶核心金属元素，二硫化钼（MoS₂）是经典层状二维半导体与固体润滑剂。"),
        el(43, "Tc", "锝", "Technetium", 98.0, TRANSITION_METAL, 5, 7, 5, 7, "d", SOLID, 1.90, "[Kr] 4d⁵ 5s²", listOf(2, 8, 18, 13, 2), "+4, +7", 2430.0, 4538.0, "最轻的人工放射性元素，亚稳态 ⁹⁹ᵐTc 是核医学单光子显像最常用的示踪核素。"),
        el(44, "Ru", "钌", "Ruthenium", 101.07, TRANSITION_METAL, 5, 8, 5, 8, "d", SOLID, 2.20, "[Kr] 4d⁷ 5s¹", listOf(2, 8, 18, 15, 1), "+3, +4, +8", 2607.0, 4423.0, "铂族金属，Grubbs 烯烃复分解催化剂的中心金属，具有优异光催化与电催化活性。"),
        el(45, "Rh", "铑", "Rhodium", 102.91, TRANSITION_METAL, 5, 9, 5, 9, "d", SOLID, 2.28, "[Kr] 4d⁸ 5s¹", listOf(2, 8, 18, 16, 1), "+3", 2237.0, 3968.0, "高反射率贵金属，广泛用于汽车三元催化转化器及 Wilkinson 均相氢化催化剂。"),
        el(46, "Pd", "钯", "Palladium", 106.42, TRANSITION_METAL, 5, 10, 5, 10, "d", SOLID, 2.20, "[Kr] 4d¹⁰", listOf(2, 8, 18, 18), "+2, +4", 1828.05, 3236.0, "具有极强吸氢能力，是 Suzuki、Heck 等诺奖级交叉偶联反应的明星催化剂。"),
        el(47, "Ag", "银", "Silver", 107.87, TRANSITION_METAL, 5, 11, 5, 11, "d", SOLID, 1.93, "[Kr] 4d¹⁰ 5s¹", listOf(2, 8, 18, 18, 1), "+1", 1234.93, 2435.0, "所有金属中电导率、热导率与可见光反射率均居首位，卤化银具光敏特性。"),
        el(48, "Cd", "镉", "Cadmium", 112.41, TRANSITION_METAL, 5, 12, 5, 12, "d", SOLID, 1.69, "[Kr] 4d¹⁰ 5s²", listOf(2, 8, 18, 18, 2), "+2", 594.22, 1040.0, "低熔点重金属，CdSe/CdTe 量子点与薄膜太阳能电池中的关键半导体成分。"),
        el(49, "In", "铟", "Indium", 114.82, POST_TRANSITION, 5, 13, 5, 13, "p", SOLID, 1.78, "[Kr] 4d¹⁰ 5s² 5p¹", listOf(2, 8, 18, 18, 3), "+3", 429.75, 2345.0, "极软的银白色金属，氧化铟锡（ITO）是触摸屏与显示器透明导电膜的核心材料。"),
        el(50, "Sn", "锡", "Tin", 118.71, POST_TRANSITION, 5, 14, 5, 14, "p", SOLID, 1.96, "[Kr] 4d¹⁰ 5s² 5p²", listOf(2, 8, 18, 18, 4), "+2, +4", 505.08, 2875.0, "低熔点且易锻造，无铅焊料的主要成分，低温下白锡会转变为粉末状灰锡（锡疫）。"),
        el(51, "Sb", "锑", "Antimony", 121.76, METALLOID, 5, 15, 5, 15, "p", SOLID, 2.05, "[Kr] 4d¹⁰ 5s² 5p³", listOf(2, 8, 18, 18, 5), "-3, +3, +5", 903.78, 1908.0, "具热缩冷胀特性的类金属，广泛用于阻燃剂（Sb₂O₃）与铅酸电池合金硬化。"),
        el(52, "Te", "碲", "Tellurium", 127.60, METALLOID, 5, 16, 5, 16, "p", SOLID, 2.10, "[Kr] 4d¹⁰ 5s² 5p⁴", listOf(2, 8, 18, 18, 6), "-2, +4, +6", 722.66, 1261.0, "半导体类金属，Bi₂Te₃ 是室温性能最优异的热电制冷材料之一。"),
        el(53, "I", "碘", "Iodine", 126.90, HALOGEN, 5, 17, 5, 17, "p", SOLID, 2.66, "[Kr] 4d¹⁰ 5s² 5p⁵", listOf(2, 8, 18, 18, 7), "-1, +1, +5, +7", 386.85, 457.4, "紫黑色片状晶体，受热易升华呈紫色蒸气，遇淀粉变蓝，是甲状腺激素的必需元素。"),
        el(54, "Xe", "氙", "Xenon", 131.29, NOBLE_GAS, 5, 18, 5, 18, "p", GAS, 2.60, "[Kr] 4d¹⁰ 5s² 5p⁶", listOf(2, 8, 18, 18, 8), "0, +2, +4, +6", 161.4, 165.05, "最先被合成出化合物的稀有气体（XePtF₆），用于卫星离子推进器与高强度氙灯。"),
        // Period 6 (Main + Lanthanides)
        el(55, "Cs", "铯", "Caesium", 132.91, ALKALI_METAL, 6, 1, 6, 1, "s", SOLID, 0.79, "[Xe] 6s¹", listOf(2, 8, 18, 18, 8, 1), "+1", 301.7, 944.0, "稳定元素中金属性最强、电负性最低的元素，¹³³Cs 超精细跃迁定义了国际单位「秒」。"),
        el(56, "Ba", "钡", "Barium", 137.33, ALKALINE_EARTH, 6, 2, 6, 2, "s", SOLID, 0.89, "[Xe] 6s²", listOf(2, 8, 18, 18, 8, 2), "+2", 1000.0, 2118.0, "硫酸钡极难溶于水与酸且强烈吸收 X 射线，是医学消化道造影「钡餐」的主要成分。"),
        // Lanthanides (row 9, col 4..18)
        el(57, "La", "镧", "Lanthanum", 138.91, LANTHANIDE, 6, 3, 9, 4, "f", SOLID, 1.10, "[Xe] 5d¹ 6s²", listOf(2, 8, 18, 18, 9, 2), "+3", 1193.0, 3737.0, "镧系首元素，广泛用于高折射率相机光学玻璃、镍氢电池储氢合金与裂化催化剂。"),
        el(58, "Ce", "铈", "Cerium", 140.12, LANTHANIDE, 6, 3, 9, 5, "f", SOLID, 1.12, "[Xe] 4f¹ 5d¹ 6s²", listOf(2, 8, 18, 19, 9, 2), "+3, +4", 1068.0, 3716.0, "地壳中含量最高的稀土元素，CeO₂ 是精密光学玻璃抛光粉与储氧催化材料。"),
        el(59, "Pr", "镨", "Praseodymium", 140.91, LANTHANIDE, 6, 3, 9, 6, "f", SOLID, 1.13, "[Xe] 4f³ 6s²", listOf(2, 8, 18, 21, 8, 2), "+3", 1208.0, 3403.0, "用于制造高强度永磁体、航空发动机镁合金以及吹玻璃工人的滤黄光护目镜。"),
        el(60, "Nd", "钕", "Neodymium", 144.24, LANTHANIDE, 6, 3, 9, 7, "f", SOLID, 1.14, "[Xe] 4f⁴ 6s²", listOf(2, 8, 18, 22, 8, 2), "+3", 1297.0, 3347.0, "钕铁硼（Nd₂Fe₁₄B）是目前磁能积最高的永磁材料，驱动电动车电机与风力发电机。"),
        el(61, "Pm", "钷", "Promethium", 145.0, LANTHANIDE, 6, 3, 9, 8, "f", SOLID, 1.13, "[Xe] 4f⁵ 6s²", listOf(2, 8, 18, 23, 8, 2), "+3", 1315.0, 3273.0, "镧系中唯一的放射性元素，曾用于微型 β 伏特核电池与夜光涂料。"),
        el(62, "Sm", "钐", "Samarium", 150.36, LANTHANIDE, 6, 3, 9, 9, "f", SOLID, 1.17, "[Xe] 4f⁶ 6s²", listOf(2, 8, 18, 24, 8, 2), "+2, +3", 1345.0, 2173.0, "钐钴磁体耐高温性能优异，SmI₂（二碘化钐）是有机合成中著名的单电子还原剂。"),
        el(63, "Eu", "铕", "Europium", 151.96, LANTHANIDE, 6, 3, 9, 10, "f", SOLID, 1.20, "[Xe] 4f⁷ 6s²", listOf(2, 8, 18, 25, 8, 2), "+2, +3", 1099.0, 1802.0, "最活泼的稀土金属，Eu³⁺/Eu²⁺ 发射鲜艳红光与蓝光，广泛用于荧光防伪与显示发光粉。"),
        el(64, "Gd", "钆", "Gadolinium", 157.25, LANTHANIDE, 6, 3, 9, 11, "f", SOLID, 1.20, "[Xe] 4f⁷ 5d¹ 6s²", listOf(2, 8, 18, 25, 9, 2), "+3", 1585.0, 3273.0, "具有 7 个未成对 f 电子，强顺磁性使其螯合物成为核磁共振（MRI）核心造影剂。"),
        el(65, "Tb", "铽", "Terbium", 158.93, LANTHANIDE, 6, 3, 9, 12, "f", SOLID, 1.20, "[Xe] 4f⁹ 6s²", listOf(2, 8, 18, 27, 8, 2), "+3", 1629.0, 3396.0, "发强绿光的稀土发光离子，也是磁致伸缩合金（Terfenol-D）的重要组分。"),
        el(66, "Dy", "镝", "Dysprosium", 162.50, LANTHANIDE, 6, 3, 9, 13, "f", SOLID, 1.22, "[Xe] 4f¹⁰ 6s²", listOf(2, 8, 18, 28, 8, 2), "+3", 1680.0, 2840.0, "磁矩极大的重稀土元素，添加至钕铁硼磁体可显著提高高温抗退磁能力。"),
        el(67, "Ho", "钬", "Holmium", 164.93, LANTHANIDE, 6, 3, 9, 14, "f", SOLID, 1.23, "[Xe] 4f¹¹ 6s²", listOf(2, 8, 18, 29, 8, 2), "+3", 1734.0, 2873.0, "天然元素中磁化强度最高，钬激光（2.1 μm）广泛用于泌尿外科微创碎石手术。"),
        el(68, "Er", "铒", "Erbium", 167.26, LANTHANIDE, 6, 3, 9, 15, "f", SOLID, 1.24, "[Xe] 4f¹² 6s²", listOf(2, 8, 18, 30, 8, 2), "+3", 1802.0, 3141.0, "掺铒光纤放大器（EDFA）实现了 1550 nm 光信号直接放大，支撑全球海底光缆通信。"),
        el(69, "Tm", "铥", "Thulium", 168.93, LANTHANIDE, 6, 3, 9, 16, "f", SOLID, 1.25, "[Xe] 4f¹³ 6s²", listOf(2, 8, 18, 31, 8, 2), "+3", 1818.0, 2223.0, "最稀有的稳定稀土金属之一，用于便携式 X 射线源与医疗光纤激光器。"),
        el(70, "Yb", "镱", "Ytterbium", 173.05, LANTHANIDE, 6, 3, 9, 17, "f", SOLID, 1.10, "[Xe] 4f¹⁴ 6s²", listOf(2, 8, 18, 32, 8, 2), "+2, +3", 1097.0, 1469.0, "高功率工业光纤激光器核心增益离子，也用于构建超高精度光钟。"),
        el(71, "Lu", "镥", "Lutetium", 174.97, LANTHANIDE, 6, 3, 9, 18, "d", SOLID, 1.27, "[Xe] 4f¹⁴ 5d¹ 6s²", listOf(2, 8, 18, 32, 9, 2), "+3", 1925.0, 3675.0, "最重、最硬的镧系元素，硅酸镥闪烁晶体用于正电子发射断层扫描（PET）。"),
        // Period 6 continued
        el(72, "Hf", "铪", "Hafnium", 178.49, TRANSITION_METAL, 6, 4, 6, 4, "d", SOLID, 1.30, "[Xe] 4f¹⁴ 5d² 6s²", listOf(2, 8, 18, 32, 10, 2), "+4", 2506.0, 4876.0, "二氧化铪（HfO₂）是先进制程芯片高介电常数（High-k）栅介质的核心材料。"),
        el(73, "Ta", "钽", "Tantalum", 180.95, TRANSITION_METAL, 6, 5, 6, 5, "d", SOLID, 1.50, "[Xe] 4f¹⁴ 5d³ 6s²", listOf(2, 8, 18, 32, 11, 2), "+5", 3290.0, 5731.0, "极耐强酸腐蚀（常温不溶于王水），广泛用于高可靠钽电容器与外科植入物。"),
        el(74, "W", "钨", "Tungsten", 183.84, TRANSITION_METAL, 6, 6, 6, 6, "d", SOLID, 2.36, "[Xe] 4f¹⁴ 5d⁴ 6s²", listOf(2, 8, 18, 32, 12, 2), "+4, +6", 3695.0, 6203.0, "所有纯金属中熔点最高（3422°C），碳化钨是超硬切削刀具的工业牙齿。"),
        el(75, "Re", "铼", "Rhenium", 186.21, TRANSITION_METAL, 6, 7, 6, 7, "d", SOLID, 1.90, "[Xe] 4f¹⁴ 5d⁵ 6s²", listOf(2, 8, 18, 32, 13, 2), "+4, +7", 3459.0, 5869.0, "地壳最稀有的稳定金属之一，镍基单晶高温合金添加铼可制造航空发动机涡轮叶片。"),
        el(76, "Os", "锇", "Osmium", 190.23, TRANSITION_METAL, 6, 8, 6, 8, "d", SOLID, 2.20, "[Xe] 4f¹⁴ 5d⁶ 6s²", listOf(2, 8, 18, 32, 14, 2), "+4, +8", 3306.0, 5285.0, "自然界密度最大的单质（22.59 g/cm³），四氧化锇（OsO₄）是经典的烯烃顺式双羟化试剂。"),
        el(77, "Ir", "铱", "Iridium", 192.22, TRANSITION_METAL, 6, 9, 6, 9, "d", SOLID, 2.20, "[Xe] 4f¹⁴ 5d⁷ 6s²", listOf(2, 8, 18, 32, 15, 2), "+3, +4", 2739.0, 4403.0, "最耐腐蚀的金属，白垩纪地层铱异常揭示了小行星撞击事件；用于 OLED 磷光发光材料。"),
        el(78, "Pt", "铂", "Platinum", 195.08, TRANSITION_METAL, 6, 10, 6, 10, "d", SOLID, 2.28, "[Xe] 4f¹⁴ 5d⁹ 6s¹", listOf(2, 8, 18, 32, 17, 1), "+2, +4", 2041.4, 4098.0, "贵金属催化剂之王，应用于燃料电池电极、催化重整以及抗癌药物顺铂（Cisplatin）。"),
        el(79, "Au", "金", "Gold", 196.97, TRANSITION_METAL, 6, 11, 6, 11, "d", SOLID, 2.54, "[Xe] 4f¹⁴ 5d¹⁰ 6s¹", listOf(2, 8, 18, 32, 18, 1), "+1, +3", 1337.33, 3243.0, "相对论效应赋予其独特金黄色泽与极高化学惰性，纳米金粒子呈现丰富表面等离子体颜色。"),
        el(80, "Hg", "汞", "Mercury", 200.59, TRANSITION_METAL, 6, 12, 6, 12, "d", LIQUID, 2.00, "[Xe] 4f¹⁴ 5d¹⁰ 6s²", listOf(2, 8, 18, 32, 18, 2), "+1, +2", 234.32, 629.88, "常温下唯一的液态金属，相对论 6s 轨道收缩弱化金属键，易与多数金属形成汞齐。"),
        el(81, "Tl", "铊", "Thallium", 204.38, POST_TRANSITION, 6, 13, 6, 13, "p", SOLID, 1.62, "[Xe] 4f¹⁴ 5d¹⁰ 6s² 6p¹", listOf(2, 8, 18, 32, 18, 3), "+1, +3", 577.0, 1746.0, "因惰性电子对效应 +1 价稳定，光谱呈鲜明绿色，剧毒，需严格实验室管控。"),
        el(82, "Pb", "铅", "Lead", 207.2, POST_TRANSITION, 6, 14, 6, 14, "p", SOLID, 1.87, "[Xe] 4f¹⁴ 5d¹⁰ 6s² 6p²", listOf(2, 8, 18, 32, 18, 4), "+2, +4", 600.61, 2022.0, "高密度易延展重金属，用于辐射屏蔽、铅酸蓄电池以及钙钛矿太阳能电池研究。"),
        el(83, "Bi", "铋", "Bismuth", 208.98, POST_TRANSITION, 6, 15, 6, 15, "p", SOLID, 2.02, "[Xe] 4f¹⁴ 5d¹⁰ 6s² 6p³", listOf(2, 8, 18, 32, 18, 5), "+3, +5", 544.7, 1837.0, "最强的抗磁性金属之一，结晶时能生长出阶梯状彩虹氧化膜晶体，毒性极低。"),
        el(84, "Po", "钋", "Polonium", 209.0, POST_TRANSITION, 6, 16, 6, 16, "p", SOLID, 2.00, "[Xe] 4f¹⁴ 5d¹⁰ 6s² 6p⁴", listOf(2, 8, 18, 32, 18, 6), "+2, +4", 527.0, 1235.0, "居里夫妇发现的强 α 放射性元素，唯一常温下采取简单立方晶格的金属单质。"),
        el(85, "At", "砹", "Astatine", 210.0, HALOGEN, 6, 17, 6, 17, "p", SOLID, 2.20, "[Xe] 4f¹⁴ 5d¹⁰ 6s² 6p⁵", listOf(2, 8, 18, 32, 18, 7), "-1, +1", 575.0, 610.0, "地壳中最稀有的天然放射性卤素，²¹¹At 正在研究用于靶向 α 粒子肿瘤治疗。"),
        el(86, "Rn", "氡", "Radon", 222.0, NOBLE_GAS, 6, 18, 6, 18, "p", GAS, 2.20, "[Xe] 4f¹⁴ 5d¹⁰ 6s² 6p⁶", listOf(2, 8, 18, 32, 18, 8), "0, +2", 202.0, 211.5, "无色无味的放射性稀有气体，来源于铀/钍衰变链，需注意地下室通风防护。"),
        // Period 7 (Main + Actinides)
        el(87, "Fr", "钫", "Francium", 223.0, ALKALI_METAL, 7, 1, 7, 1, "s", SOLID, 0.70, "[Rn] 7s¹", listOf(2, 8, 18, 32, 18, 8, 1), "+1", 300.0, 950.0, "半衰期仅 22 分钟的极不稳定碱金属，是最后被在自然界中发现的元素。"),
        el(88, "Ra", "镭", "Radium", 226.0, ALKALINE_EARTH, 7, 2, 7, 2, "s", SOLID, 0.90, "[Rn] 7s²", listOf(2, 8, 18, 32, 18, 8, 2), "+2", 973.0, 2010.0, "强放射性碱土金属，居里夫妇从沥青铀矿中分离，能在暗处发出微弱蓝光。"),
        // Actinides (row 10, col 4..18)
        el(89, "Ac", "锕", "Actinium", 227.0, ACTINIDE, 7, 3, 10, 4, "f", SOLID, 1.10, "[Rn] 6d¹ 7s²", listOf(2, 8, 18, 32, 18, 9, 2), "+3", 1323.0, 3471.0, "锕系首元素，强放射性使其周围空气电离发出淡蓝辉光，²²⁵Ac 用于靶向核药。"),
        el(90, "Th", "钍", "Thorium", 232.04, ACTINIDE, 7, 3, 10, 5, "f", SOLID, 1.30, "[Rn] 6d² 7s²", listOf(2, 8, 18, 32, 18, 10, 2), "+4", 2023.0, 5061.0, "地壳储量远高于铀的弱放射性金属，是第四代钍基熔盐核反应堆的潜力燃料。"),
        el(91, "Pa", "镤", "Protactinium", 231.04, ACTINIDE, 7, 3, 10, 6, "f", SOLID, 1.50, "[Rn] 5f² 6d¹ 7s²", listOf(2, 8, 18, 32, 20, 9, 2), "+4, +5", 1841.0, 4300.0, "稀有且高毒性的放射性锕系金属，主要存在于铀矿石中，用于地质年代测定。"),
        el(92, "U", "铀", "Uranium", 238.03, ACTINIDE, 7, 3, 10, 7, "f", SOLID, 1.38, "[Rn] 5f³ 6d¹ 7s²", listOf(2, 8, 18, 32, 21, 9, 2), "+4, +6", 1405.3, 4404.0, "核能发电的核心裂变燃料（²³⁵U），天然存在最重的大量元素，铀盐玻璃在紫外线下呈荧光绿。"),
        el(93, "Np", "镎", "Neptunium", 237.0, ACTINIDE, 7, 3, 10, 8, "f", SOLID, 1.36, "[Rn] 5f⁴ 6d¹ 7s²", listOf(2, 8, 18, 32, 22, 9, 2), "+3, +4, +5, +6", 917.0, 4273.0, "首个被人工合成的超铀元素，核反应堆乏燃料中的长寿命次锕系核素。"),
        el(94, "Pu", "钚", "Plutonium", 244.0, ACTINIDE, 7, 3, 10, 9, "f", SOLID, 1.28, "[Rn] 5f⁶ 7s²", listOf(2, 8, 18, 32, 24, 8, 2), "+3, +4, +5, +6", 912.5, 3505.0, "具有六种复杂同素异形体，²³⁸Pu 放射性同位素热电机为旅行者号与火星车提供数十年电力。"),
        el(95, "Am", "镅", "Americium", 243.0, ACTINIDE, 7, 3, 10, 10, "f", SOLID, 1.30, "[Rn] 5f⁷ 7s²", listOf(2, 8, 18, 32, 25, 8, 2), "+3, +4", 1449.0, 2880.0, "²⁴¹Am 发射低能 α 与 γ 射线，曾广泛应用于电离式烟雾报警器。"),
        el(96, "Cm", "锔", "Curium", 247.0, ACTINIDE, 7, 3, 10, 11, "f", SOLID, 1.30, "[Rn] 5f⁷ 6d¹ 7s²", listOf(2, 8, 18, 32, 25, 9, 2), "+3", 1613.0, 3383.0, "以居里夫妇命名，²⁴⁴Cm 作为 α 粒子源搭载于火星车岩石成分分析仪（APXS）。"),
        el(97, "Bk", "锫", "Berkelium", 247.0, ACTINIDE, 7, 3, 10, 12, "f", SOLID, 1.30, "[Rn] 5f⁹ 7s²", listOf(2, 8, 18, 32, 27, 8, 2), "+3, +4", 1259.0, 2900.0, "以加州伯克利命名，²⁴⁹Bk 曾作为靶材与 ⁴⁸Ca 轰击合成 117 号元素 Ts。"),
        el(98, "Cf", "锎", "Californium", 251.0, ACTINIDE, 7, 3, 10, 13, "f", SOLID, 1.30, "[Rn] 5f¹⁰ 7s²", listOf(2, 8, 18, 32, 28, 8, 2), "+3", 1173.0, 1743.0, "²⁵²Cf 是极强的自发裂变中子源，用于反应堆启动、矿石分析与无损中子照相。"),
        el(99, "Es", "锿", "Einsteinium", 252.0, ACTINIDE, 7, 3, 10, 14, "f", SOLID, 1.30, "[Rn] 5f¹¹ 7s²", listOf(2, 8, 18, 32, 29, 8, 2), "+3", 1133.0, 1269.0, "以爱因斯坦命名，强放射性金属，2021 年科学家首次精确测得其配合物键长。"),
        el(100, "Fm", "镄", "Fermium", 257.0, ACTINIDE, 7, 3, 10, 15, "f", SOLID, 1.30, "[Rn] 5f¹² 7s²", listOf(2, 8, 18, 32, 30, 8, 2), "+3", 1800.0, null, "以恩里科·费米命名，是通过中子俘获所能合成的最重元素。"),
        el(101, "Md", "钔", "Mendelevium", 258.0, ACTINIDE, 7, 3, 10, 16, "f", SOLID, 1.30, "[Rn] 5f¹³ 7s²", listOf(2, 8, 18, 32, 31, 8, 2), "+2, +3", 1100.0, null, "纪念元素周期表创始人门捷列夫，只能通过粒子加速器逐个原子合成。"),
        el(102, "No", "锘", "Nobelium", 259.0, ACTINIDE, 7, 3, 10, 17, "f", SOLID, 1.30, "[Rn] 5f¹⁴ 7s²", listOf(2, 8, 18, 32, 32, 8, 2), "+2, +3", 1100.0, null, "以阿尔弗雷德·诺贝尔命名，水溶液中 +2 价反而比 +3 价更稳定。"),
        el(103, "Lr", "铹", "Lawrencium", 266.0, ACTINIDE, 7, 3, 10, 18, "d", SOLID, 1.30, "[Rn] 5f¹⁴ 7s² 7p¹", listOf(2, 8, 18, 32, 32, 8, 3), "+3", 1900.0, null, "锕系末尾元素，因强相对论效应其基态价电子排布预计为 7p¹ 而非 6d¹。"),
        // Period 7 continued (Superheavy elements 104-118)
        el(104, "Rf", "𬬻", "Rutherfordium", 267.0, TRANSITION_METAL, 7, 4, 7, 4, "d", UNKNOWN, null, "[Rn] 5f¹⁴ 6d² 7s²", listOf(2, 8, 18, 32, 32, 10, 2), "+4", null, null, "首个超锕系元素，以核物理之父卢瑟福命名，化学性质与同族的铪相似。"),
        el(105, "Db", "𬭊", "Dubnium", 268.0, TRANSITION_METAL, 7, 5, 7, 5, "d", UNKNOWN, null, "[Rn] 5f¹⁴ 6d³ 7s²", listOf(2, 8, 18, 32, 32, 11, 2), "+5", null, null, "以杜布纳联合核研究所命名，人工合成超重过渡金属。"),
        el(106, "Sg", "𬭳", "Seaborgium", 269.0, TRANSITION_METAL, 7, 6, 7, 6, "d", UNKNOWN, null, "[Rn] 5f¹⁴ 6d⁴ 7s²", listOf(2, 8, 18, 32, 32, 12, 2), "+6", null, null, "纪念超铀元素先驱西博格，已成功合成六羰基𬭳 Sg(CO)₆。"),
        el(107, "Bh", "𬭛", "Bohrium", 270.0, TRANSITION_METAL, 7, 7, 7, 7, "d", UNKNOWN, null, "[Rn] 5f¹⁴ 6d⁵ 7s²", listOf(2, 8, 18, 32, 32, 13, 2), "+7", null, null, "以量子力学先驱尼尔斯·玻尔命名，气相色谱实验证实其挥发性氯氧化物类似铼。"),
        el(108, "Hs", "𬭶", "Hassium", 277.0, TRANSITION_METAL, 7, 8, 7, 8, "d", UNKNOWN, null, "[Rn] 5f¹⁴ 6d⁶ 7s²", listOf(2, 8, 18, 32, 32, 14, 2), "+8", null, null, "以德国黑森州命名，可生成挥发性四氧化物 HsO₄，行为类似四氧化锇。"),
        el(109, "Mt", "鿏", "Meitnerium", 278.0, TRANSITION_METAL, 7, 9, 7, 9, "d", UNKNOWN, null, "[Rn] 5f¹⁴ 6d⁷ 7s²", listOf(2, 8, 18, 32, 32, 15, 2), "+3", null, null, "以核裂变发现者莉泽·迈特纳命名，极短寿命的人工合成超重元素。"),
        el(110, "Ds", "𫟼", "Darmstadtium", 281.0, TRANSITION_METAL, 7, 10, 7, 10, "d", UNKNOWN, null, "[Rn] 5f¹⁴ 6d⁸ 7s²", listOf(2, 8, 18, 32, 32, 16, 2), "+2", null, null, "在德国达姆施塔特 GSI 首次合成，位于铂族正下方。"),
        el(111, "Rg", "𬬭", "Roentgenium", 282.0, TRANSITION_METAL, 7, 11, 7, 11, "d", UNKNOWN, null, "[Rn] 5f¹⁴ 6d⁹ 7s²", listOf(2, 8, 18, 32, 32, 17, 2), "+3", null, null, "纪念 X 射线发现者伦琴，位于第 11 族铜银金下方。"),
        el(112, "Cn", "鿔", "Copernicium", 285.0, TRANSITION_METAL, 7, 12, 7, 12, "d", UNKNOWN, null, "[Rn] 5f¹⁴ 6d¹⁰ 7s²", listOf(2, 8, 18, 32, 32, 18, 2), "+2", null, null, "纪念天文学家哥白尼，强相对论效应使其表现出类似稀有气体的高挥发性。"),
        el(113, "Nh", "鿭", "Nihonium", 286.0, POST_TRANSITION, 7, 13, 7, 13, "p", UNKNOWN, null, "[Rn] 5f¹⁴ 6d¹⁰ 7s² 7p¹", listOf(2, 8, 18, 32, 32, 18, 3), "+1", null, null, "首个由亚洲科研机构（日本理化学研究所）发现并命名的元素。"),
        el(114, "Fl", "𫓧", "Flerovium", 289.0, POST_TRANSITION, 7, 14, 7, 14, "p", UNKNOWN, null, "[Rn] 5f¹⁴ 6d¹⁰ 7s² 7p²", listOf(2, 8, 18, 32, 32, 18, 4), "+2", null, null, "逼近理论「稳定岛」质子幻数区域，表现出异常低的化学反应活性。"),
        el(115, "Mc", "镆", "Moscovium", 290.0, POST_TRANSITION, 7, 15, 7, 15, "p", UNKNOWN, null, "[Rn] 5f¹⁴ 6d¹⁰ 7s² 7p³", listOf(2, 8, 18, 32, 32, 18, 5), "+1, +3", null, null, "第 15 族超重人工元素，由 ²⁴³Am 与 ⁴⁸Ca 熔合反应制得。"),
        el(116, "Lv", "𫟷", "Livermorium", 293.0, POST_TRANSITION, 7, 16, 7, 16, "p", UNKNOWN, null, "[Rn] 5f¹⁴ 6d¹⁰ 7s² 7p⁴", listOf(2, 8, 18, 32, 32, 18, 6), "+2", null, null, "以劳伦斯利弗莫尔国家实验室命名，位于第 16 族钋下方。"),
        el(117, "Ts", "鿬", "Tennessine", 294.0, HALOGEN, 7, 17, 7, 17, "p", UNKNOWN, null, "[Rn] 5f¹⁴ 6d¹⁰ 7s² 7p⁵", listOf(2, 8, 18, 32, 32, 18, 7), "-1, +1", null, null, "最重的卤族成员，受自旋-轨道耦合影响预计呈类金属特征。"),
        el(118, "Og", "鿫", "Oganesson", 294.0, NOBLE_GAS, 7, 18, 7, 18, "p", UNKNOWN, null, "[Rn] 5f¹⁴ 6d¹⁰ 7s² 7p⁶", listOf(2, 8, 18, 32, 32, 18, 8), "0, +2", null, null, "目前元素周期表最后一号元素，理论预测其受相对论效应影响常温下可能为固态半导体。"),
    )

    val byNumber: Map<Int, ChemicalElement> = elements.associateBy { it.atomicNumber }
    val bySymbol: Map<String, ChemicalElement> = elements.associateBy { it.symbol }
    val byGridPosition: Map<Pair<Int, Int>, ChemicalElement> =
        elements.associateBy { it.tableRow to it.tableCol }
}
