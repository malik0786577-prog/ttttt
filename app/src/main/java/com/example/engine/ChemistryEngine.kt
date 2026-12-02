package com.example.engine

import kotlin.math.*

data class ElementInfo(
    val number: Int,
    val symbol: String,
    val name: String,
    val atomicMass: Double
)

object ChemistryEngine {

    val elements = listOf(
        ElementInfo(1, "H", "Hydrogen", 1.008),
        ElementInfo(2, "He", "Helium", 4.0026),
        ElementInfo(3, "Li", "Lithium", 6.94),
        ElementInfo(4, "Be", "Beryllium", 9.0122),
        ElementInfo(5, "B", "Boron", 10.81),
        ElementInfo(6, "C", "Carbon", 12.011),
        ElementInfo(7, "N", "Nitrogen", 14.007),
        ElementInfo(8, "O", "Oxygen", 15.999),
        ElementInfo(9, "F", "Fluorine", 18.998),
        ElementInfo(10, "Ne", "Neon", 20.180),
        ElementInfo(11, "Na", "Sodium", 22.990),
        ElementInfo(12, "Mg", "Magnesium", 24.305),
        ElementInfo(13, "Al", "Aluminum", 26.982),
        ElementInfo(14, "Si", "Silicon", 28.085),
        ElementInfo(15, "P", "Phosphorus", 30.974),
        ElementInfo(16, "S", "Sulfur", 32.06),
        ElementInfo(17, "Cl", "Chlorine", 35.45),
        ElementInfo(18, "Ar", "Argon", 39.948),
        ElementInfo(19, "K", "Potassium", 39.098),
        ElementInfo(20, "Ca", "Calcium", 40.078),
        ElementInfo(22, "Ti", "Titanium", 47.867),
        ElementInfo(24, "Cr", "Chromium", 51.996),
        ElementInfo(25, "Mn", "Manganese", 54.938),
        ElementInfo(26, "Fe", "Iron", 55.845),
        ElementInfo(27, "Co", "Cobalt", 58.933),
        ElementInfo(28, "Ni", "Nickel", 58.693),
        ElementInfo(29, "Cu", "Copper", 63.546),
        ElementInfo(30, "Zn", "Zinc", 65.38),
        ElementInfo(35, "Br", "Bromine", 79.904),
        ElementInfo(47, "Ag", "Silver", 107.868),
        ElementInfo(53, "I", "Iodine", 126.904),
        ElementInfo(56, "Ba", "Barium", 137.327),
        ElementInfo(79, "Au", "Gold", 196.967),
        ElementInfo(80, "Hg", "Mercury", 200.592),
        ElementInfo(82, "Pb", "Lead", 207.2)
    )

    private val elementMap = elements.associateBy { it.symbol }

    fun parseFormulaComposition(formula: String): Result<Map<String, Int>> {
        val cleaned = formula.trim()
        if (cleaned.isEmpty()) return Result.failure(IllegalArgumentException("Enter a chemical formula e.g. H2SO4"))
        return try {
            val stack = ArrayDeque<MutableMap<String, Int>>()
            stack.addLast(mutableMapOf())
            var i = 0
            while (i < cleaned.length) {
                val c = cleaned[i]
                when {
                    c == '(' || c == '[' -> {
                        stack.addLast(mutableMapOf())
                        i++
                    }
                    c == ')' || c == ']' -> {
                        if (stack.size <= 1) throw IllegalArgumentException("Unmatched closing bracket")
                        val top = stack.removeLast()
                        i++
                        val mult = readNumber(cleaned, i).also { i = it.second }.first
                        val current = stack.last()
                        top.forEach { (el, cnt) ->
                            current[el] = (current[el] ?: 0) + cnt * mult
                        }
                    }
                    c.isUpperCase() -> {
                        val sb = StringBuilder().append(c)
                        i++
                        while (i < cleaned.length && cleaned[i].isLowerCase()) {
                            sb.append(cleaned[i++])
                        }
                        val sym = sb.toString()
                        if (!elementMap.containsKey(sym)) {
                            throw IllegalArgumentException("Unknown element '$sym'")
                        }
                        val mult = readNumber(cleaned, i).also { i = it.second }.first
                        val current = stack.last()
                        current[sym] = (current[sym] ?: 0) + mult
                    }
                    else -> throw IllegalArgumentException("Invalid character '$c' in formula")
                }
            }
            if (stack.size != 1) throw IllegalArgumentException("Unclosed bracket in formula")
            Result.success(stack.last())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun readNumber(s: String, start: Int): Pair<Int, Int> {
        var i = start
        while (i < s.length && s[i].isDigit()) i++
        val num = if (i > start) s.substring(start, i).toInt() else 1
        return num to i
    }

    fun calculateMolarMass(formula: String, massGrams: Double? = null): Result<SolutionResult> {
        return parseFormulaComposition(formula).map { comp ->
            var total = 0.0
            val steps = mutableListOf<SolutionStep>()
            val breakdown = mutableListOf<String>()
            comp.forEach { (sym, count) ->
                val info = elementMap[sym]!!
                val part = info.atomicMass * count
                total += part
                breakdown.add("$sym: $count × ${info.atomicMass} = ${MathExpressionEngine.formatResult(part, 4)} g/mol")
            }
            steps.add(
                SolutionStep(
                    "Atomic Mass Summation",
                    breakdown.joinToString("\n"),
                    "Sum (count × standard atomic weight) for each element in $formula."
                )
            )
            val pctLines = comp.entries.joinToString(", ") { (sym, count) ->
                val part = elementMap[sym]!!.atomicMass * count
                val pct = (part / total) * 100.0
                "$sym: ${MathExpressionEngine.formatResult(pct, 2)}%"
            }
            steps.add(SolutionStep("Percentage Composition", pctLines, "Mass fraction of each element × 100%."))
            var moleNote = "Molecular / Molar Mass = ${MathExpressionEngine.formatResult(total, 4)} g/mol"
            if (massGrams != null && massGrams > 0) {
                val moles = massGrams / total
                val particles = moles * 6.02214076e23
                moleNote = "n = ${MathExpressionEngine.formatResult(moles, 5)} mol | N = ${MathExpressionEngine.formatResult(particles, 4)} particles"
                steps.add(SolutionStep("Moles & Avogadro Particles", moleNote, "n = m/M and N = n × 6.022×10²³."))
            }
            SolutionResult(
                title = "Molar Mass & Composition ($formula)",
                formulaUsed = "M = Σ(nᵢ · Aᵢ),  n = m / M,  N = n · N_A",
                exactAnswer = "${MathExpressionEngine.formatResult(total, 4)} g/mol",
                decimalAnswer = moleNote,
                steps = steps
            )
        }
    }

    fun calculateMolarityDilution(
        moles: Double,
        volumeL: Double,
        m1: Double,
        v1: Double,
        m2: Double
    ): Result<SolutionResult> {
        if (volumeL <= 0 || m2 <= 0) return Result.failure(IllegalArgumentException("Volume and M₂ must be > 0"))
        val molarity = moles / volumeL
        val v2 = (m1 * v1) / m2
        val f = { v: Double -> MathExpressionEngine.formatResult(v, 5) }
        return Result.success(
            SolutionResult(
                title = "Molarity & Dilution",
                formulaUsed = "M = n / V(L),  M₁V₁ = M₂V₂",
                exactAnswer = "Molarity = ${f(molarity)} mol/L (M)",
                decimalAnswer = "Diluted Volume V₂ = ${f(v2)} L (${f(v2 * 1000)} mL)",
                steps = listOf(
                    SolutionStep("Molarity", "M = ${f(moles)} / ${f(volumeL)} = ${f(molarity)} M", "Moles of solute per liter of solution."),
                    SolutionStep("Dilution Equation", "V₂ = (${f(m1)} × ${f(v1)}) / ${f(m2)} = ${f(v2)} L", "Conservation of solute moles during dilution.")
                )
            )
        )
    }

    fun calculateIdealGas(pAtm: Double?, vL: Double?, nMol: Double?, tKelvin: Double?): Result<SolutionResult> {
        val r = 0.082057366 // L·atm/(mol·K)
        val missing = listOf(pAtm, vL, nMol, tKelvin).count { it == null }
        if (missing != 1) return Result.failure(IllegalArgumentException("Leave exactly ONE field blank to solve for it"))
        val f = { v: Double -> MathExpressionEngine.formatResult(v, 5) }
        return try {
            val (label, valStr) = when {
                pAtm == null -> {
                    if (vL!! <= 0) throw ArithmeticException("Volume must be > 0")
                    "Pressure P" to "${f(nMol!! * r * tKelvin!! / vL)} atm"
                }
                vL == null -> {
                    if (pAtm <= 0) throw ArithmeticException("Pressure must be > 0")
                    "Volume V" to "${f(nMol!! * r * tKelvin!! / pAtm)} L"
                }
                nMol == null -> {
                    if (tKelvin!! <= 0) throw ArithmeticException("Temperature (K) must be > 0")
                    "Moles n" to "${f(pAtm * vL / (r * tKelvin))} mol"
                }
                else -> {
                    if (nMol <= 0) throw ArithmeticException("Moles must be > 0")
                    "Temperature T" to "${f(pAtm * vL / (nMol * r))} K"
                }
            }
            Result.success(
                SolutionResult(
                    title = "Ideal Gas Law (PV = nRT)",
                    formulaUsed = "PV = nRT  (R = 0.082057 L·atm / mol·K)",
                    exactAnswer = "$label = $valStr",
                    decimalAnswer = valStr,
                    steps = listOf(
                        SolutionStep("Rearrange Ideal Gas Equation", "$label = $valStr", "Solved using R = 0.082057 L·atm·mol⁻¹·K⁻¹.")
                    )
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun calculatePh(hPlusConc: Double): Result<SolutionResult> {
        if (hPlusConc <= 0) return Result.failure(IllegalArgumentException("[H⁺] concentration must be > 0 mol/L"))
        val ph = -log10(hPlusConc)
        val poh = 14.0 - ph
        val ohConc = 10.0.pow(-poh)
        val nature = when {
            ph < 6.99 -> "Acidic"
            ph > 7.01 -> "Basic / Alkaline"
            else -> "Neutral"
        }
        val f = { v: Double -> MathExpressionEngine.formatResult(v, 4) }
        return Result.success(
            SolutionResult(
                title = "pH & pOH Equilibrium ($nature)",
                formulaUsed = "pH = -log₁₀[H⁺],  pH + pOH = 14,  [OH⁻] = 10^(-pOH)",
                exactAnswer = "pH = ${f(ph)},  pOH = ${f(poh)}",
                decimalAnswer = "[OH⁻] = ${f(ohConc)} M | Solution is $nature",
                steps = listOf(
                    SolutionStep("Compute pH", "pH = -log₁₀(${f(hPlusConc)}) = ${f(ph)}", "Acidity measure at 25 °C."),
                    SolutionStep("Compute pOH & [OH⁻]", "pOH = 14 - ${f(ph)} = ${f(poh)},  [OH⁻] = ${f(ohConc)} M", "Water auto-ionization Kw = 10⁻¹⁴.")
                )
            )
        )
    }

    fun calculateEmpiricalFormula(
        el1: String, pct1: Double,
        el2: String, pct2: Double,
        el3: String?, pct3: Double?,
        targetMolarMass: Double?
    ): Result<SolutionResult> {
        val entries = mutableListOf(el1.trim() to pct1, el2.trim() to pct2)
        if (!el3.isNullOrBlank() && pct3 != null && pct3 > 0) entries.add(el3.trim() to pct3)
        val moles = entries.map { (sym, pct) ->
            val info = elementMap[sym] ?: return Result.failure(IllegalArgumentException("Unknown element '$sym'"))
            if (pct <= 0) return Result.failure(IllegalArgumentException("Percentages must be > 0"))
            Triple(sym, info.atomicMass, pct / info.atomicMass)
        }
        val minMol = moles.minOf { it.third }
        val ratios = moles.map { it.first to (it.third / minMol) }
        // Scale by 1..6 to make near-integers
        var bestMult = 1
        for (m in 1..6) {
            if (ratios.all { abs(it.second * m - round(it.second * m)) < 0.12 }) {
                bestMult = m
                break
            }
        }
        val empCounts = ratios.map { it.first to max(1, round(it.second * bestMult).toInt()) }
        val empFormula = empCounts.joinToString("") { (s, c) -> if (c == 1) s else "$s$c" }
        val empMass = empCounts.sumOf { (s, c) -> elementMap[s]!!.atomicMass * c }
        val molFormula = if (targetMolarMass != null && targetMolarMass > 0) {
            val factor = max(1, round(targetMolarMass / empMass).toInt())
            empCounts.joinToString("") { (s, c) -> val fc = c * factor; if (fc == 1) s else "$s$fc" }
        } else empFormula

        return Result.success(
            SolutionResult(
                title = "Empirical & Molecular Formula",
                formulaUsed = "Moles = Mass% / Atomic Mass → Divide by smallest mole",
                exactAnswer = "Empirical: $empFormula",
                decimalAnswer = if (targetMolarMass != null) "Molecular: $molFormula (Emp Mass = ${MathExpressionEngine.formatResult(empMass, 3)} g/mol)"
                else "Empirical Mass = ${MathExpressionEngine.formatResult(empMass, 3)} g/mol",
                steps = listOf(
                    SolutionStep("Convert % to Moles", moles.joinToString(", ") { "${it.first}: ${MathExpressionEngine.formatResult(it.third, 4)} mol" }, "Assume 100 g sample."),
                    SolutionStep("Simplest Whole Ratio", empCounts.joinToString(" : ") { "${it.first}=${it.second}" }, "Divide by min (${MathExpressionEngine.formatResult(minMol, 4)}) and scale by $bestMult.")
                )
            )
        )
    }

    fun balanceEquation(equation: String): Result<SolutionResult> {
        val normalized = equation.replace("→", "->").replace("=", "->").trim()
        val sides = normalized.split("->")
        if (sides.size != 2) return Result.failure(IllegalArgumentException("Use format like: Fe + O2 -> Fe2O3"))
        val reactants = sides[0].split("+").map { it.trim() }.filter { it.isNotEmpty() }
        val products = sides[1].split("+").map { it.trim() }.filter { it.isNotEmpty() }
        if (reactants.isEmpty() || products.isEmpty()) {
            return Result.failure(IllegalArgumentException("Both reactants and products are required"))
        }
        val allSpecies = reactants + products
        val parsed = allSpecies.map { sp ->
            parseFormulaComposition(sp).getOrElse { return Result.failure(it) }
        }
        val allElements = parsed.flatMap { it.keys }.distinct()
        val numSpecies = allSpecies.size
        // Search integer coefficients 1..12 (supports virtually all school/college equations deterministically)
        val coeffs = IntArray(numSpecies)
        fun checkBalanced(): Boolean {
            for (el in allElements) {
                var lhs = 0
                for (i in reactants.indices) lhs += coeffs[i] * (parsed[i][el] ?: 0)
                var rhs = 0
                for (j in products.indices) rhs += coeffs[reactants.size + j] * (parsed[reactants.size + j][el] ?: 0)
                if (lhs != rhs) return false
            }
            return true
        }

        val maxC = if (numSpecies <= 4) 12 else if (numSpecies == 5) 8 else 6
        fun search(idx: Int): Boolean {
            if (idx == numSpecies) return checkBalanced()
            for (c in 1..maxC) {
                coeffs[idx] = c
                if (search(idx + 1)) return true
            }
            return false
        }

        if (!search(0)) {
            return Result.failure(IllegalArgumentException("Could not find small integer balance (check element symbols on both sides)"))
        }

        // Reduce by overall GCD
        var g = coeffs[0]
        for (k in 1 until numSpecies) g = MathExpressionEngine.gcd(g.toLong(), coeffs[k].toLong()).toInt()
        for (k in coeffs.indices) coeffs[k] /= g

        val lhsStr = reactants.indices.joinToString(" + ") { i ->
            if (coeffs[i] == 1) reactants[i] else "${coeffs[i]}${reactants[i]}"
        }
        val rhsStr = products.indices.joinToString(" + ") { j ->
            val c = coeffs[reactants.size + j]
            if (c == 1) products[j] else "$c${products[j]}"
        }
        val balanced = "$lhsStr → $rhsStr"
        val atomCheck = allElements.joinToString(", ") { el ->
            val cnt = reactants.indices.sumOf { i -> coeffs[i] * (parsed[i][el] ?: 0) }
            "$el: $cnt=$cnt"
        }
        return Result.success(
            SolutionResult(
                title = "Balanced Chemical Equation",
                formulaUsed = "Conservation of Mass: Atoms(Reactants) = Atoms(Products)",
                exactAnswer = balanced,
                decimalAnswer = "Coefficients: ${coeffs.joinToString(", ")}",
                steps = listOf(
                    SolutionStep("Count Atoms by Element", atomCheck, "Matched atom counts on both sides."),
                    SolutionStep("Smallest Integer Coefficients", balanced, "Reduced coefficients by GCD = $g.")
                )
            )
        )
    }
}
