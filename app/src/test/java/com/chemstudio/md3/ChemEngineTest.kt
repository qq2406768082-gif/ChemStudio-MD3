package com.chemstudio.md3

import com.chemstudio.md3.data.Molecule3DLibrary
import com.chemstudio.md3.data.PeriodicTableData
import com.chemstudio.md3.domain.BalanceResult
import com.chemstudio.md3.domain.EquationBalancer
import com.chemstudio.md3.domain.FormulaParseResult
import com.chemstudio.md3.domain.FormulaParser
import com.chemstudio.md3.domain.SolutionMath
import com.chemstudio.md3.model.Structure2DAnalyzer
import com.chemstudio.md3.model.Structure2DPresets
import com.chemstudio.md3.ui.viewer3d.Molecule3DEngine
import com.chemstudio.md3.ui.viewer3d.Vec3
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI

class ChemEngineTest {

    @Test
    fun periodicTable_containsAll118UniqueElements() {
        assertEquals(118, PeriodicTableData.elements.size)
        assertEquals((1..118).toList(), PeriodicTableData.elements.map { it.atomicNumber })
        assertEquals(118, PeriodicTableData.bySymbol.size)
        assertEquals(118, PeriodicTableData.byGridPosition.size)
        assertTrue(PeriodicTableData.elements.all { it.atomicMass > 0.0 && it.shells.sum() == it.atomicNumber })
    }

    @Test
    fun formulaParser_handlesNestedParenthesesAndHydrates() {
        val water = FormulaParser.parse("H2O") as FormulaParseResult.Success
        assertEquals(18.015, water.molarMass, 0.01)

        val hydrate = FormulaParser.parse("CuSO4·5H2O") as FormulaParseResult.Success
        assertEquals(mapOf("Cu" to 1, "S" to 1, "O" to 9, "H" to 10), hydrate.elementCounts)
        assertEquals(249.68, hydrate.molarMass, 0.05)

        val complex = FormulaParser.parse("K4[Fe(CN)6]") as FormulaParseResult.Success
        assertEquals(mapOf("K" to 4, "Fe" to 1, "C" to 6, "N" to 6), complex.elementCounts)
    }

    @Test
    fun formulaParser_reportsHelpfulErrors() {
        val err = FormulaParser.parse("Ca(OH2")
        assertTrue(err is FormulaParseResult.Error)
        val unknown = FormulaParser.parse("Xx2O")
        assertTrue(unknown is FormulaParseResult.Error)
    }

    @Test
    fun equationBalancer_balancesRedoxAndCombustionEquations() {
        val rust = EquationBalancer.balance("Fe + O2 -> Fe2O3") as BalanceResult.Success
        assertEquals(listOf(4, 3), rust.reactantCoefficients)
        assertEquals(listOf(2), rust.productCoefficients)

        val permanganate = EquationBalancer.balance("KMnO4 + HCl -> KCl + MnCl2 + H2O + Cl2") as BalanceResult.Success
        assertEquals(listOf(2, 16), permanganate.reactantCoefficients)
        assertEquals(listOf(2, 2, 8, 5), permanganate.productCoefficients)

        val glucose = EquationBalancer.balance("C6H12O6 + O2 -> CO2 + H2O") as BalanceResult.Success
        assertEquals(listOf(1, 6), glucose.reactantCoefficients)
        assertEquals(listOf(6, 6), glucose.productCoefficients)
    }

    @Test
    fun structure2DAnalyzer_computesAspirinAndBenzeneAndBuilds3D() {
        val benzene = Structure2DAnalyzer.analyze(Structure2DPresets.benzene())
        assertEquals("C6H6", benzene.formulaPlain)
        assertEquals(4.0, benzene.unsaturationIndex ?: -1.0, 0.01)

        val aspirin = Structure2DAnalyzer.analyze(Structure2DPresets.aspirin())
        assertEquals("C9H8O4", aspirin.formulaPlain)
        assertEquals(180.16, aspirin.molarMass, 0.05)
        assertEquals(6.0, aspirin.unsaturationIndex ?: -1.0, 0.01)

        val aspirin3D = Structure2DAnalyzer.toMolecule3D(Structure2DPresets.aspirin())
        assertEquals(21, aspirin3D.atoms.size) // 9 C + 4 O + 8 implicit H
        assertTrue(aspirin3D.bonds.size >= 21)
    }

    @Test
    fun viewer3D_libraryAndRotationPreserveDistance() {
        assertTrue(Molecule3DLibrary.all.size >= 10)
        val v = Vec3(1.5f, -0.7f, 0.9f)
        val rotated = Molecule3DEngine.rotate(v, (PI / 3.0).toFloat(), (PI / 5.0).toFloat())
        val lenBefore = v.x * v.x + v.y * v.y + v.z * v.z
        val lenAfter = rotated.x * rotated.x + rotated.y * rotated.y + rotated.z * rotated.z
        assertEquals(lenBefore, lenAfter, 0.001f)
    }

    @Test
    fun solutionMath_calculatesMassAndDilution() {
        val mass = SolutionMath.soluteMassGrams(0.1, 250.0, 58.44)
        assertEquals(1.461, mass, 0.001)
        val v1 = SolutionMath.stockVolumeMl(2.0, 0.1, 500.0)!!
        assertEquals(25.0, v1, 0.001)
    }
}
