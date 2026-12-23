package com.chemstudio.md3.model

import androidx.compose.runtime.Immutable

@Immutable
data class Atom3D(
    val id: Int,
    val symbol: String,
    val x: Float,
    val y: Float,
    val z: Float,
)

@Immutable
data class Bond3D(
    val fromIndex: Int,
    val toIndex: Int,
    val order: Int = 1, // 1=single, 2=double, 3=triple
)

@Immutable
data class Molecule3D(
    val id: String,
    val nameZh: String,
    val nameEn: String,
    val formula: String,
    val geometry: String,
    val hybridization: String,
    val polarity: String,
    val description: String,
    val atoms: List<Atom3D>,
    val bonds: List<Bond3D>,
)
