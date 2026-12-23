package com.chemstudio.md3.domain

import androidx.compose.runtime.Immutable
import com.chemstudio.md3.data.PeriodicTableData
import com.chemstudio.md3.model.Structure2DAnalyzer
import kotlin.math.abs
import kotlin.math.pow

@Immutable
data class ElementComposition(
    val symbol: String,
    val nameZh: String,
    val count: Int,
    val massContribution: Double,
    val massPercent: Double,
)

sealed interface FormulaParseResult {
    data class Success(
        val normalizedFormula: String,
        val prettyFormula: String,
        val molarMass: Double,
        val compositions: List<ElementComposition>,
        val elementCounts: Map<String, Int>,
    ) : FormulaParseResult

    data class Error(val message: String) : FormulaParseResult
}

/**
 * 化学式递归下降解析器：支持多层嵌套括号 () / [] 与结晶水（· 或 .），例如 CuSO4·5H2O、K4[Fe(CN)6]。
 */
object FormulaParser {

    fun parse(raw: String): FormulaParseResult {
        val cleaned = raw.trim().replace(" ", "")
        if (cleaned.isEmpty()) {
            return FormulaParseResult.Error("请输入化学式，例如 H2O、Ca(OH)2 或 CuSO4·5H2O")
        }

        val parts = cleaned.split('·', '.', '•', '*')
        val totalCounts = LinkedHashMap<String, Int>()

        for (part in parts) {
            if (part.isEmpty()) {
                return FormulaParseResult.Error("结晶水或连接符两侧不能为空")
            }
            var idx = 0
            var partMultiplier = 1
            if (part[0].isDigit()) {
                val start = idx
                while (idx < part.length && part[idx].isDigit()) idx++
                partMultiplier = part.substring(start, idx).toIntOrNull()
                    ?: return FormulaParseResult.Error("系数超出范围：${part.substring(start, idx)}")
                if (partMultiplier <= 0) return FormulaParseResult.Error("系数必须大于 0")
            }
            val subFormula = part.substring(idx)
            if (subFormula.isEmpty()) {
                return FormulaParseResult.Error("缺少化学式主体：$part")
            }
            val subCounts = try {
                parseGroup(subFormula, intArrayOf(0), endChar = null)
            } catch (e: IllegalArgumentException) {
                return FormulaParseResult.Error(e.message ?: "化学式语法错误")
            }
            for ((sym, cnt) in subCounts) {
                totalCounts[sym] = (totalCounts[sym] ?: 0) + cnt * partMultiplier
            }
        }

        if (totalCounts.isEmpty()) {
            return FormulaParseResult.Error("未识别到有效化学元素")
        }

        var totalMass = 0.0
        for ((sym, cnt) in totalCounts) {
            val el = PeriodicTableData.bySymbol[sym]
                ?: return FormulaParseResult.Error("未知元素符号：$sym（请区分大小写，如 Co 与 CO）")
            totalMass += el.atomicMass * cnt
        }

        val compositions = totalCounts.entries.map { (sym, cnt) ->
            val el = PeriodicTableData.bySymbol.getValue(sym)
            val contrib = el.atomicMass * cnt
            ElementComposition(
                symbol = sym,
                nameZh = el.nameZh,
                count = cnt,
                massContribution = contrib,
                massPercent = if (totalMass > 0.0) (contrib / totalMass) * 100.0 else 0.0,
            )
        }.sortedByDescending { it.massPercent }

        return FormulaParseResult.Success(
            normalizedFormula = cleaned,
            prettyFormula = Structure2DAnalyzer.toSubscriptFormula(cleaned),
            molarMass = totalMass,
            compositions = compositions,
            elementCounts = totalCounts,
        )
    }

    private fun parseGroup(s: String, cursor: IntArray, endChar: Char?): Map<String, Int> {
        val counts = LinkedHashMap<String, Int>()
        while (cursor[0] < s.length) {
            val ch = s[cursor[0]]
            when {
                endChar != null && ch == endChar -> {
                    cursor[0]++
                    return counts
                }
                ch == '(' || ch == '[' -> {
                    val expectedClose = if (ch == '(') ')' else ']'
                    cursor[0]++
                    val inner = parseGroup(s, cursor, expectedClose)
                    val mult = readNumber(s, cursor)
                    for ((sym, cnt) in inner) {
                        counts[sym] = (counts[sym] ?: 0) + cnt * mult
                    }
                }
                ch == ')' || ch == ']' -> {
                    throw IllegalArgumentException("括号不匹配：多余的 '$ch'")
                }
                ch.isUpperCase() -> {
                    val start = cursor[0]
                    cursor[0]++
                    while (cursor[0] < s.length && s[cursor[0]].isLowerCase()) {
                        cursor[0]++
                    }
                    val sym = s.substring(start, cursor[0])
                    if (!PeriodicTableData.bySymbol.containsKey(sym)) {
                        throw IllegalArgumentException("未知元素符号：$sym（请检查大小写）")
                    }
                    val mult = readNumber(s, cursor)
                    counts[sym] = (counts[sym] ?: 0) + mult
                }
                else -> {
                    throw IllegalArgumentException("无法识别的字符 '$ch'（位置 ${cursor[0] + 1}）")
                }
            }
        }
        if (endChar != null) {
            throw IllegalArgumentException("括号未闭合，缺少 '$endChar'")
        }
        return counts
    }

    private fun readNumber(s: String, cursor: IntArray): Int {
        val start = cursor[0]
        while (cursor[0] < s.length && s[cursor[0]].isDigit()) {
            cursor[0]++
        }
        if (cursor[0] == start) return 1
        val num = s.substring(start, cursor[0]).toIntOrNull()
            ?: throw IllegalArgumentException("下标数字过大")
        if (num <= 0) throw IllegalArgumentException("原子计数必须大于 0")
        return num
    }
}

sealed interface BalanceResult {
    data class Success(
        val balancedPretty: String,
        val balancedPlain: String,
        val reactantCoefficients: List<Int>,
        val productCoefficients: List<Int>,
        val atomBalanceSummary: Map<String, Int>,
    ) : BalanceResult

    data class Error(val message: String) : BalanceResult
}

/**
 * 精确有理数类（避免浮点精度误差），用于化学计量矩阵的高斯-若尔当消元。
 */
private data class Rational(val num: Long, val den: Long = 1L) {
    val isZero: Boolean get() = num == 0L

    operator fun plus(o: Rational): Rational = reduce(num * o.den + o.num * den, den * o.den)
    operator fun minus(o: Rational): Rational = reduce(num * o.den - o.num * den, den * o.den)
    operator fun times(o: Rational): Rational = reduce(num * o.num, den * o.den)
    operator fun div(o: Rational): Rational = reduce(num * o.den, den * o.num)
    operator fun unaryMinus(): Rational = Rational(-num, den)

    companion object {
        val ZERO = Rational(0, 1)
        val ONE = Rational(1, 1)

        fun reduce(n: Long, d: Long): Rational {
            if (d == 0L) throw ArithmeticException("Division by zero")
            if (n == 0L) return ZERO
            val sign = if (d < 0) -1L else 1L
            val g = gcd(abs(n), abs(d))
            return Rational(sign * n / g, sign * d / g)
        }

        fun gcd(a: Long, b: Long): Long {
            var x = abs(a)
            var y = abs(b)
            while (y != 0L) {
                val t = x % y
                x = y
                y = t
            }
            return if (x == 0L) 1L else x
        }

        fun lcm(a: Long, b: Long): Long = if (a == 0L || b == 0L) 0L else abs(a / gcd(a, b) * b)
    }
}

/**
 * 化学方程式自动配平引擎（线性代数精确有理数零空间求解）。
 */
object EquationBalancer {

    fun balance(rawEquation: String): BalanceResult {
        val normalized = rawEquation
            .replace("→", "->")
            .replace("==", "->")
            .replace("=", "->")
            .trim()
        val sides = normalized.split("->")
        if (sides.size != 2) {
            return BalanceResult.Error("请使用 -> 或 = 分隔反应物与生成物，例如 Fe + O2 -> Fe2O3")
        }

        val reactantTokens = sides[0].split('+').map { stripLeadingCoeff(it.trim()) }.filter { it.isNotEmpty() }
        val productTokens = sides[1].split('+').map { stripLeadingCoeff(it.trim()) }.filter { it.isNotEmpty() }
        if (reactantTokens.isEmpty() || productTokens.isEmpty()) {
            return BalanceResult.Error("反应物和生成物两侧均不能为空")
        }

        val parsedReactants = mutableListOf<Map<String, Int>>()
        for (tok in reactantTokens) {
            when (val res = FormulaParser.parse(tok)) {
                is FormulaParseResult.Success -> parsedReactants.add(res.elementCounts)
                is FormulaParseResult.Error -> return BalanceResult.Error("反应物 $tok：${res.message}")
            }
        }
        val parsedProducts = mutableListOf<Map<String, Int>>()
        for (tok in productTokens) {
            when (val res = FormulaParser.parse(tok)) {
                is FormulaParseResult.Success -> parsedProducts.add(res.elementCounts)
                is FormulaParseResult.Error -> return BalanceResult.Error("生成物 $tok：${res.message}")
            }
        }

        val reactantElements = parsedReactants.flatMap { it.keys }.toSet()
        val productElements = parsedProducts.flatMap { it.keys }.toSet()
        if (reactantElements != productElements) {
            val missingRight = reactantElements - productElements
            val missingLeft = productElements - reactantElements
            val hint = buildString {
                if (missingRight.isNotEmpty()) append("生成物缺少元素：${missingRight.joinToString("、")} ")
                if (missingLeft.isNotEmpty()) append("反应物缺少元素：${missingLeft.joinToString("、")}")
            }
            return BalanceResult.Error("两侧元素不守恒：$hint")
        }

        val allElements = reactantElements.sorted()
        val totalSpecies = reactantTokens.size + productTokens.size
        val rows = allElements.size

        // 构造矩阵 M * x = 0（反应物取正，生成物取负）
        val matrix = Array(rows) { r ->
            val elem = allElements[r]
            Array(totalSpecies) { c ->
                val count = if (c < reactantTokens.size) {
                    parsedReactants[c][elem] ?: 0
                } else {
                    -(parsedProducts[c - reactantTokens.size][elem] ?: 0)
                }
                Rational(count.toLong())
            }
        }

        // 高斯-若尔当消元至简化行阶梯形 (RREF)
        val pivotCols = mutableListOf<Int>()
        var pivotRow = 0
        for (col in 0 until totalSpecies) {
            if (pivotRow >= rows) break
            var swapRow = pivotRow
            while (swapRow < rows && matrix[swapRow][col].isZero) swapRow++
            if (swapRow == rows) continue

            val tmp = matrix[pivotRow]
            matrix[pivotRow] = matrix[swapRow]
            matrix[swapRow] = tmp

            val pivotVal = matrix[pivotRow][col]
            for (j in col until totalSpecies) {
                matrix[pivotRow][j] = matrix[pivotRow][j] / pivotVal
            }
            for (r in 0 until rows) {
                if (r != pivotRow && !matrix[r][col].isZero) {
                    val factor = matrix[r][col]
                    for (j in col until totalSpecies) {
                        matrix[r][j] = matrix[r][j] - factor * matrix[pivotRow][j]
                    }
                }
            }
            pivotCols.add(col)
            pivotRow++
        }

        val freeCols = (0 until totalSpecies).filter { it !in pivotCols }
        if (freeCols.isEmpty()) {
            return BalanceResult.Error("该方程式无非零正整数配平解，请检查化学式是否正确")
        }

        // 取零空间基向量之和（单自由变量时唯一；多自由变量时给出一组合法最小正整数解）
        val solution = Array(totalSpecies) { Rational.ZERO }
        for (fc in freeCols) {
            solution[fc] = Rational.ONE
        }
        for (i in pivotCols.indices) {
            val pCol = pivotCols[i]
            var acc = Rational.ZERO
            for (fc in freeCols) {
                acc -= matrix[i][fc] * solution[fc]
            }
            solution[pCol] = acc
        }

        // 化为互质正整数系数
        var commonDen = 1L
        for (r in solution) {
            commonDen = Rational.lcm(commonDen, r.den)
        }
        var ints = solution.map { (it.num * (commonDen / it.den)) }
        if (ints.all { it < 0L }) {
            ints = ints.map { -it }
        }
        if (ints.any { it <= 0L }) {
            return BalanceResult.Error("无法求得全为正整数的配平系数，请核对反应物与生成物")
        }
        val overallGcd = ints.reduce { acc, v -> Rational.gcd(acc, v) }
        val finalCoeffs = ints.map { (it / overallGcd).toInt() }

        val rCoeffs = finalCoeffs.take(reactantTokens.size)
        val pCoeffs = finalCoeffs.drop(reactantTokens.size)

        // 二次校验原子守恒
        val balanceSummary = LinkedHashMap<String, Int>()
        for (elem in allElements) {
            val leftSum = parsedReactants.indices.sumOf { (parsedReactants[it][elem] ?: 0) * rCoeffs[it] }
            val rightSum = parsedProducts.indices.sumOf { (parsedProducts[it][elem] ?: 0) * pCoeffs[it] }
            if (leftSum != rightSum) {
                return BalanceResult.Error("内部守恒校验未通过：$elem 左侧 $leftSum ≠ 右侧 $rightSum")
            }
            balanceSummary[elem] = leftSum
        }

        fun formatSide(tokens: List<String>, coeffs: List<Int>, pretty: Boolean): String {
            return tokens.indices.joinToString(" + ") { i ->
                val c = if (coeffs[i] == 1) "" else "${coeffs[i]}"
                val f = if (pretty) Structure2DAnalyzer.toSubscriptFormula(tokens[i]) else tokens[i]
                "$c$f"
            }
        }

        val plainOut = "${formatSide(reactantTokens, rCoeffs, false)} -> ${formatSide(productTokens, pCoeffs, false)}"
        val prettyOut = "${formatSide(reactantTokens, rCoeffs, true)} → ${formatSide(productTokens, pCoeffs, true)}"

        return BalanceResult.Success(
            balancedPretty = prettyOut,
            balancedPlain = plainOut,
            reactantCoefficients = rCoeffs,
            productCoefficients = pCoeffs,
            atomBalanceSummary = balanceSummary,
        )
    }

    private fun stripLeadingCoeff(token: String): String {
        var i = 0
        while (i < token.length && token[i].isDigit()) i++
        return token.substring(i).trim()
    }
}

object SolutionMath {
    /** 需称量溶质质量 (g) = 浓度 (mol/L) × 体积 (L) × 摩尔质量 (g/mol) */
    fun soluteMassGrams(molarityMolPerL: Double, volumeMl: Double, molarMass: Double): Double {
        return molarityMolPerL * (volumeMl / 1000.0) * molarMass
    }

    /** 稀释公式 V1 = (c2 * V2) / c1 */
    fun stockVolumeMl(c1: Double, c2: Double, v2Ml: Double): Double? {
        if (c1 <= 0.0) return null
        return (c2 * v2Ml) / c1
    }

    fun hPlusFromPh(ph: Double): Double = 10.0.pow(-ph)
    fun ohMinusFromPh(ph: Double): Double = 10.0.pow(-(14.0 - ph))
}

@Immutable
data class LabConstant(
    val symbol: String,
    val nameZh: String,
    val value: String,
    val unit: String,
)

@Immutable
data class AcidBaseIndicator(
    val nameZh: String,
    val phRange: String,
    val acidColor: String,
    val baseColor: String,
)

@Immutable
data class SolubilityRule(
    val ionGroup: String,
    val rule: String,
    val exceptions: String,
)

object LabReferenceData {
    val constants = listOf(
        LabConstant("Nₐ", "阿伏伽德罗常数", "6.02214076 × 10²³", "mol⁻¹"),
        LabConstant("R", "摩尔气体常数", "8.3144626", "J·mol⁻¹·K⁻¹"),
        LabConstant("F", "法拉第常数", "96485.33", "C·mol⁻¹"),
        LabConstant("Vₘ", "标准状况气体摩尔体积 (STP)", "22.414", "L·mol⁻¹"),
        LabConstant("h", "普朗克常数", "6.62607015 × 10⁻³⁴", "J·s"),
        LabConstant("k_B", "玻尔兹曼常数", "1.380649 × 10⁻²³", "J·K⁻¹"),
        LabConstant("c", "真空光速", "2.99792458 × 10⁸", "m·s⁻¹"),
        LabConstant("K_w", "25°C 水的离子积常数", "1.0 × 10⁻¹⁴", "mol²·L⁻²"),
    )

    val indicators = listOf(
        AcidBaseIndicator("甲基紫", "0.1 – 1.5", "黄", "蓝紫"),
        AcidBaseIndicator("甲基橙", "3.1 – 4.4", "红", "黄"),
        AcidBaseIndicator("甲基红", "4.4 – 6.2", "红", "黄"),
        AcidBaseIndicator("石蕊", "5.0 – 8.0", "红", "蓝"),
        AcidBaseIndicator("溴百里酚蓝", "6.0 – 7.6", "黄", "蓝"),
        AcidBaseIndicator("酚红", "6.8 – 8.4", "黄", "红"),
        AcidBaseIndicator("酚酞", "8.2 – 10.0", "无色", "紫红"),
        AcidBaseIndicator("百里酚酞", "9.4 – 10.6", "无色", "蓝"),
    )

    val solubilityRules = listOf(
        SolubilityRule("K⁺, Na⁺, NH₄⁺, NO₃⁻", "全溶", "无常见难溶例外"),
        SolubilityRule("Cl⁻, Br⁻, I⁻", "多数可溶", "Ag⁺, Pb²⁺, Hg₂²⁺ 难溶"),
        SolubilityRule("SO₄²⁻", "多数可溶", "Ba²⁺, Pb²⁺ 难溶；Ca²⁺, Ag⁺ 微溶"),
        SolubilityRule("OH⁻", "多数难溶", "K⁺, Na⁺, Ba²⁺ 可溶；Ca²⁺ 微溶"),
        SolubilityRule("CO₃²⁻, PO₄³⁻, SO₃²⁻", "多数难溶", "K⁺, Na⁺, NH₄⁺ 可溶"),
        SolubilityRule("S²⁻", "多数难溶", "K⁺, Na⁺, NH₄⁺, Ca²⁺, Ba²⁺ 可溶"),
    )
}
