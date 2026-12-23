package com.chemstudio.md3.model

import androidx.compose.runtime.Immutable

enum class ElementCategory(val labelZh: String, val shortLabel: String) {
    ALKALI_METAL("碱金属", "碱金属"),
    ALKALINE_EARTH("碱土金属", "碱土"),
    TRANSITION_METAL("过渡金属", "过渡"),
    POST_TRANSITION("贫金属", "贫金属"),
    METALLOID("类金属", "类金属"),
    REACTIVE_NONMETAL("活泼非金属", "非金属"),
    HALOGEN("卤素", "卤素"),
    NOBLE_GAS("稀有气体", "稀有气体"),
    LANTHANIDE("镧系元素", "镧系"),
    ACTINIDE("锕系元素", "锕系"),
}

enum class StandardState(val labelZh: String) {
    SOLID("固态"),
    LIQUID("液态"),
    GAS("气态"),
    UNKNOWN("未知"),
}

@Immutable
data class ChemicalElement(
    val atomicNumber: Int,
    val symbol: String,
    val nameZh: String,
    val nameEn: String,
    val atomicMass: Double,
    val category: ElementCategory,
    val period: Int,
    val group: Int, // 1..18; lanthanides/actinides positioned in f-block rows (col 4..18)
    val tableRow: Int, // 1..7 main, 9 lanthanides, 10 actinides
    val tableCol: Int, // 1..18
    val block: String,
    val state: StandardState,
    val electronegativity: Double?,
    val electronConfig: String,
    val shells: List<Int>,
    val oxidationStates: String,
    val meltingPointK: Double?,
    val boilingPointK: Double?,
    val summary: String,
)
