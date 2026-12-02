package com.example.engine

import kotlin.math.*

object MathSolverEngine {

    fun solveGeneralExpression(
        input: String,
        angleUnit: AngleUnit = AngleUnit.DEG,
        lang: AppLanguage = AppLanguage.EN
    ): Result<SolutionResult> {
        val trimmed = input.trim()
        if (trimmed.contains("=")) {
            return solveEquationString(trimmed, lang)
        }
        val eval = MathExpressionEngine.evaluate(trimmed, angleUnit)
        return eval.map { value ->
            val fmt = MathExpressionEngine.formatResult(value, 10)
            val frac = MathExpressionEngine.decimalToFraction(value)
            val fracDisplay = if (frac.denominator in 2..1000) " (${frac.formatImproper()})" else ""
            SolutionResult(
                title = if (lang == AppLanguage.UR) "حسابی حل (BODMAS)" else "Expression Evaluation (BODMAS/PEMDAS)",
                formulaUsed = "Brackets → Orders/Exponents → Division/Multiplication → Addition/Subtraction",
                exactAnswer = "$fmt$fracDisplay",
                decimalAnswer = fmt,
                steps = listOf(
                    SolutionStep(
                        title = if (lang == AppLanguage.UR) "دی گئی عبارت" else "Parse Expression",
                        expression = trimmed,
                        explanation = if (lang == AppLanguage.UR) "زاویہ موڈ: ${angleUnit.label}۔ حسابی ترتیب کے مطابق عمل کیا گیا۔"
                        else "Parsed using ${angleUnit.label} mode with BODMAS operator precedence."
                    ),
                    SolutionStep(
                        title = if (lang == AppLanguage.UR) "حتمی جواب" else "Final Result",
                        expression = "$trimmed = $fmt",
                        explanation = if (lang == AppLanguage.UR) "سائنسی نوٹیشن: ${MathExpressionEngine.toScientificNotation(value)}"
                        else "Scientific notation: ${MathExpressionEngine.toScientificNotation(value)}"
                    )
                )
            )
        }
    }

    fun solveEquationString(equation: String, lang: AppLanguage = AppLanguage.EN): Result<SolutionResult> {
        val parts = equation.split("=")
        if (parts.size != 2) return Result.failure(IllegalArgumentException("Equation must contain exactly one '='"))
        val lhs = parts[0].trim()
        val rhs = parts[1].trim()
        // Evaluate f(x) = (lhs) - (rhs) at x = 0, 1, -1, 2 to detect linear vs quadratic
        val f = { x: Double ->
            val l = MathExpressionEngine.evaluate(lhs, AngleUnit.RAD, variables = mapOf("x" to x)).getOrThrow()
            val r = MathExpressionEngine.evaluate(rhs, AngleUnit.RAD, variables = mapOf("x" to x)).getOrThrow()
            l - r
        }
        return try {
            val f0 = f(0.0)
            val f1 = f(1.0)
            val fm1 = f(-1.0)
            val f2 = f(2.0)
            val a = (f1 + fm1 - 2.0 * f0) / 2.0
            val b = (f1 - fm1) / 2.0
            val c = f0
            // Check if cubic/nonlinear by comparing f(2) vs a*4 + b*2 + c
            val quadCheck = 4.0 * a + 2.0 * b + c
            if (abs(f2 - quadCheck) < 1e-6) {
                if (abs(a) < 1e-9) {
                    solveLinear(b, c, lang)
                } else {
                    solveQuadratic(a, b, c, lang)
                }
            } else {
                // Numerical Newton-Raphson root finder around starting points
                val roots = mutableListOf<Double>()
                for (seed in listOf(-10.0, -3.0, -1.0, 0.0, 0.5, 1.0, 2.0, 5.0, 10.0)) {
                    var x = seed
                    for (iter in 0..40) {
                        val y = f(x)
                        if (abs(y) < 1e-10) {
                            if (roots.none { abs(it - x) < 1e-4 }) roots.add(x)
                            break
                        }
                        val h = 1e-6
                        val dy = (f(x + h) - f(x - h)) / (2 * h)
                        if (abs(dy) < 1e-12) break
                        x -= y / dy
                    }
                }
                if (roots.isEmpty()) {
                    Result.failure(ArithmeticException("No real root found in [-10, 10]"))
                } else {
                    val rootStr = roots.sorted().joinToString(", ") { "x ≈ ${MathExpressionEngine.formatResult(it, 7)}" }
                    Result.success(
                        SolutionResult(
                            title = if (lang == AppLanguage.UR) "مساوات کا عددی حل" else "Numerical Equation Solver",
                            formulaUsed = "Newton-Raphson: xₙ₊₁ = xₙ - f(xₙ) / f'(xₙ)",
                            exactAnswer = rootStr,
                            decimalAnswer = rootStr,
                            steps = listOf(
                                SolutionStep("Move terms to one side", "f(x) = ($lhs) - ($rhs) = 0", "Rewrite equation in root-finding form."),
                                SolutionStep("Iterative Convergence", rootStr, "Found real roots where |f(x)| < 10⁻¹⁰.")
                            )
                        )
                    )
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun solveLinear(a: Double, b: Double, lang: AppLanguage = AppLanguage.EN): Result<SolutionResult> {
        if (abs(a) < 1e-12) {
            return Result.failure(ArithmeticException(if (abs(b) < 1e-12) "Infinite solutions (0 = 0)" else "No solution ($b = 0)"))
        }
        val x = -b / a
        val xFmt = MathExpressionEngine.formatResult(x, 8)
        val frac = MathExpressionEngine.decimalToFraction(x)
        val exact = if (frac.denominator > 1 && frac.denominator <= 1000) frac.formatImproper() else xFmt
        return Result.success(
            SolutionResult(
                title = if (lang == AppLanguage.UR) "یک درجی مساوات (Linear Equation)" else "Linear Equation: ax + b = 0",
                formulaUsed = "x = -b / a",
                exactAnswer = "x = $exact",
                decimalAnswer = "x = $xFmt",
                steps = listOf(
                    SolutionStep(
                        if (lang == AppLanguage.UR) "معیاری شکل" else "Standard Form",
                        "${MathExpressionEngine.formatResult(a, 5)}x + (${MathExpressionEngine.formatResult(b, 5)}) = 0",
                        if (lang == AppLanguage.UR) "عددی قیمت کو دوسری طرف منتقل کریں۔" else "Isolate the x term by moving constant b to the right side."
                    ),
                    SolutionStep(
                        if (lang == AppLanguage.UR) "حل" else "Divide by Coefficient a",
                        "x = -(${MathExpressionEngine.formatResult(b, 5)}) / ${MathExpressionEngine.formatResult(a, 5)} = $xFmt",
                        if (lang == AppLanguage.UR) "مطلوبہ قیمت حاصل ہوئی۔" else "Exact fraction: $exact."
                    )
                )
            )
        )
    }

    fun solveSimultaneous2x2(
        a1: Double, b1: Double, c1: Double,
        a2: Double, b2: Double, c2: Double,
        lang: AppLanguage = AppLanguage.EN
    ): Result<SolutionResult> {
        val det = a1 * b2 - a2 * b1
        if (abs(det) < 1e-12) {
            return Result.failure(ArithmeticException("Determinant is 0: Lines are parallel or coincident"))
        }
        val dx = c1 * b2 - c2 * b1
        val dy = a1 * c2 - a2 * c1
        val x = dx / det
        val y = dy / det
        val xStr = MathExpressionEngine.formatResult(x, 7)
        val yStr = MathExpressionEngine.formatResult(y, 7)
        return Result.success(
            SolutionResult(
                title = if (lang == AppLanguage.UR) "ہم زاد خطی مساوات" else "Simultaneous Equations (2×2 Cramer's Rule)",
                formulaUsed = "D = a₁b₂ - a₂b₁,  x = Dₓ/D,  y = Dᵧ/D",
                exactAnswer = "x = $xStr,  y = $yStr",
                decimalAnswer = "($xStr, $yStr)",
                steps = listOf(
                    SolutionStep("Compute Determinant D", "D = ($a1)($b2) - ($a2)($b1) = ${MathExpressionEngine.formatResult(det, 6)}", "Check D ≠ 0 for a unique solution."),
                    SolutionStep("Compute Dₓ and Dᵧ", "Dₓ = ${MathExpressionEngine.formatResult(dx, 6)}, Dᵧ = ${MathExpressionEngine.formatResult(dy, 6)}", "Replace x-column and y-column with constants c₁, c₂."),
                    SolutionStep("Solve for x and y", "x = $xStr,  y = $yStr", "Divide Dₓ and Dᵧ by D.")
                )
            )
        )
    }

    fun solveQuadratic(a: Double, b: Double, c: Double, lang: AppLanguage = AppLanguage.EN): Result<SolutionResult> {
        if (abs(a) < 1e-12) return solveLinear(b, c, lang)
        val d = b * b - 4.0 * a * c
        val dFmt = MathExpressionEngine.formatResult(d, 7)
        val vertexX = -b / (2.0 * a)
        val vertexY = a * vertexX * vertexX + b * vertexX + c
        val steps = mutableListOf(
            SolutionStep(
                if (lang == AppLanguage.UR) "امتیازی قیمت (Discriminant)" else "Calculate Discriminant Δ = b² - 4ac",
                "Δ = (${MathExpressionEngine.formatResult(b, 5)})² - 4(${MathExpressionEngine.formatResult(a, 5)})(${MathExpressionEngine.formatResult(c, 5)}) = $dFmt",
                if (d > 0) "Δ > 0 → Two distinct real roots." else if (abs(d) < 1e-12) "Δ = 0 → One repeated real root." else "Δ < 0 → Two complex conjugate roots."
            )
        )
        val exact: String
        val decimal: String
        if (d >= 0) {
            val sqrtD = sqrt(d)
            val x1 = (-b + sqrtD) / (2.0 * a)
            val x2 = (-b - sqrtD) / (2.0 * a)
            val x1Str = MathExpressionEngine.formatResult(x1, 7)
            val x2Str = MathExpressionEngine.formatResult(x2, 7)
            val f1 = MathExpressionEngine.decimalToFraction(x1)
            val f2 = MathExpressionEngine.decimalToFraction(x2)
            exact = "x₁ = ${if (f1.denominator in 2..500) f1.formatImproper() else x1Str},  x₂ = ${if (f2.denominator in 2..500) f2.formatImproper() else x2Str}"
            decimal = "x₁ = $x1Str,  x₂ = $x2Str"
            steps.add(
                SolutionStep(
                    if (lang == AppLanguage.UR) "کواڈریٹک فارمولا" else "Apply Quadratic Formula",
                    "x = (-b ± √Δ) / 2a → $decimal",
                    if (lang == AppLanguage.UR) "دو حقیقی جڑیں حاصل ہوئیں۔" else "Vertex at (${MathExpressionEngine.formatResult(vertexX, 4)}, ${MathExpressionEngine.formatResult(vertexY, 4)})."
                )
            )
        } else {
            val real = -b / (2.0 * a)
            val imag = sqrt(-d) / (2.0 * a)
            val rStr = MathExpressionEngine.formatResult(real, 6)
            val iStr = MathExpressionEngine.formatResult(abs(imag), 6)
            exact = "x = $rStr ± ${iStr}i"
            decimal = "x₁ = $rStr + ${iStr}i,  x₂ = $rStr - ${iStr}i"
            steps.add(
                SolutionStep(
                    if (lang == AppLanguage.UR) "پیچیدہ جڑیں" else "Compute Complex Conjugate Roots",
                    decimal,
                    "Since Δ < 0, √($dFmt) = ${MathExpressionEngine.formatResult(sqrt(-d), 5)}i."
                )
            )
        }
        return Result.success(
            SolutionResult(
                title = if (lang == AppLanguage.UR) "دو درجی مساوات (Quadratic)" else "Quadratic Equation: ax² + bx + c = 0",
                formulaUsed = "x = (-b ± √(b² - 4ac)) / 2a",
                exactAnswer = exact,
                decimalAnswer = decimal,
                steps = steps,
                note = "Factorized form: ${MathExpressionEngine.formatResult(a, 4)}·(x - x₁)(x - x₂)"
            )
        )
    }

    fun solveMatrix2x2(
        m1: List<Double>,
        m2: List<Double>?,
        operation: String
    ): Result<SolutionResult> {
        if (m1.size != 4) return Result.failure(IllegalArgumentException("Requires 2×2 matrix"))
        val a = m1[0]; val b = m1[1]; val c = m1[2]; val d = m1[3]
        val f = { v: Double -> MathExpressionEngine.formatResult(v, 5) }
        return when (operation) {
            "DET" -> {
                val det = a * d - b * c
                Result.success(
                    SolutionResult(
                        title = "2×2 Matrix Determinant",
                        formulaUsed = "det(A) = ad - bc",
                        exactAnswer = f(det),
                        decimalAnswer = f(det),
                        steps = listOf(
                            SolutionStep("Cross-multiply diagonals", "(${f(a)} × ${f(d)}) - (${f(b)} × ${f(c)})", "Subtract anti-diagonal product from main diagonal product."),
                            SolutionStep("Result", f(det), "Determinant indicates scaling factor and invertibility.")
                        )
                    )
                )
            }
            "INV" -> {
                val det = a * d - b * c
                if (abs(det) < 1e-12) return Result.failure(ArithmeticException("Singular matrix (det = 0); inverse does not exist"))
                val inv = listOf(d / det, -b / det, -c / det, a / det)
                val formatted = "[ ${f(inv[0])} , ${f(inv[1])} ]\n[ ${f(inv[2])} , ${f(inv[3])} ]"
                Result.success(
                    SolutionResult(
                        title = "2×2 Matrix Inverse A⁻¹",
                        formulaUsed = "A⁻¹ = (1 / det(A)) · [d, -b; -c, a]",
                        exactAnswer = formatted,
                        decimalAnswer = "det(A) = ${f(det)}",
                        steps = listOf(
                            SolutionStep("Compute det(A)", "det(A) = ${f(det)}", "Verify det(A) ≠ 0."),
                            SolutionStep("Adjugate & Scale", formatted, "Swap main diagonal (a↔d), negate off-diagonal (-b, -c), divide by ${f(det)}.")
                        )
                    )
                )
            }
            "TRANS" -> {
                val formatted = "[ ${f(a)} , ${f(c)} ]\n[ ${f(b)} , ${f(d)} ]"
                Result.success(
                    SolutionResult(
                        title = "2×2 Matrix Transpose Aᵀ",
                        formulaUsed = "(Aᵀ)ᵢⱼ = Aⱼᵢ",
                        exactAnswer = formatted,
                        decimalAnswer = formatted,
                        steps = listOf(SolutionStep("Swap rows and columns", formatted, "Row 1 becomes Column 1; Row 2 becomes Column 2."))
                    )
                )
            }
            "MUL" -> {
                val n = m2 ?: return Result.failure(IllegalArgumentException("Second matrix required"))
                val r00 = a * n[0] + b * n[2]
                val r01 = a * n[1] + b * n[3]
                val r10 = c * n[0] + d * n[2]
                val r11 = c * n[1] + d * n[3]
                val formatted = "[ ${f(r00)} , ${f(r01)} ]\n[ ${f(r10)} , ${f(r11)} ]"
                Result.success(
                    SolutionResult(
                        title = "2×2 Matrix Multiplication A × B",
                        formulaUsed = "Cᵢⱼ = Σ Aᵢₖ · Bₖⱼ",
                        exactAnswer = formatted,
                        decimalAnswer = formatted,
                        steps = listOf(
                            SolutionStep("Row × Column Dot Products", "c₁₁ = ${f(a)}·${f(n[0])} + ${f(b)}·${f(n[2])} = ${f(r00)}", "Multiply each row of A by each column of B."),
                            SolutionStep("Product Matrix", formatted, "Completed 2×2 matrix multiplication.")
                        )
                    )
                )
            }
            "ADD" -> {
                val n = m2 ?: return Result.failure(IllegalArgumentException("Second matrix required"))
                val formatted = "[ ${f(a + n[0])} , ${f(b + n[1])} ]\n[ ${f(c + n[2])} , ${f(d + n[3])} ]"
                Result.success(
                    SolutionResult(
                        title = "2×2 Matrix Addition A + B",
                        formulaUsed = "Cᵢⱼ = Aᵢⱼ + Bᵢⱼ",
                        exactAnswer = formatted,
                        decimalAnswer = formatted,
                        steps = listOf(SolutionStep("Add corresponding entries", formatted, "Element-wise sum."))
                    )
                )
            }
            else -> Result.failure(IllegalArgumentException("Unknown matrix operation"))
        }
    }

    fun solveVector3D(
        ax: Double, ay: Double, az: Double,
        bx: Double, by: Double, bz: Double
    ): SolutionResult {
        val magA = sqrt(ax * ax + ay * ay + az * az)
        val magB = sqrt(bx * bx + by * by + bz * bz)
        val dot = ax * bx + ay * by + az * bz
        val cx = ay * bz - az * by
        val cy = az * bx - ax * bz
        val cz = ax * by - ay * bx
        val angleDeg = if (magA > 1e-12 && magB > 1e-12) {
            Math.toDegrees(acos((dot / (magA * magB)).coerceIn(-1.0, 1.0)))
        } else 0.0
        val f = { v: Double -> MathExpressionEngine.formatResult(v, 5) }
        return SolutionResult(
            title = "3D Vector Operations",
            formulaUsed = "A·B = |A||B|cosθ,  A×B = (aᵧb_z - a_zbᵧ, a_zbₓ - aₓb_z, aₓbᵧ - aᵧbₓ)",
            exactAnswer = "A·B = ${f(dot)} | A×B = (${f(cx)}, ${f(cy)}, ${f(cz)})",
            decimalAnswer = "|A| = ${f(magA)}, |B| = ${f(magB)}, θ = ${f(angleDeg)}°",
            steps = listOf(
                SolutionStep("Magnitudes", "|A| = ${f(magA)}, |B| = ${f(magB)}", "√(x² + y² + z²)"),
                SolutionStep("Sum A + B", "(${f(ax + bx)}, ${f(ay + by)}, ${f(az + bz)})", "Add corresponding i, j, k components."),
                SolutionStep("Dot Product & Angle", "A·B = ${f(dot)},  θ = ${f(angleDeg)}°", "Scalar projection product."),
                SolutionStep("Cross Product A × B", "(${f(cx)})i + (${f(cy)})j + (${f(cz)})k", "Vector perpendicular to both A and B.")
            )
        )
    }

    fun solveStatistics(values: List<Double>): Result<SolutionResult> {
        if (values.isEmpty()) return Result.failure(IllegalArgumentException("Enter at least one number"))
        val sorted = values.sorted()
        val n = values.size
        val mean = values.sum() / n
        val median = if (n % 2 == 1) sorted[n / 2] else (sorted[n / 2 - 1] + sorted[n / 2]) / 2.0
        val freq = values.groupingBy { it }.eachCount()
        val maxCount = freq.values.maxOrNull() ?: 1
        val modes = freq.filterValues { it == maxCount }.keys
        val modeStr = if (maxCount == 1 && n > 1) "None (all unique)" else modes.joinToString(", ") { MathExpressionEngine.formatResult(it, 5) }
        val popVar = values.sumOf { (it - mean).pow(2) } / n
        val sampVar = if (n > 1) values.sumOf { (it - mean).pow(2) } / (n - 1) else 0.0
        val f = { v: Double -> MathExpressionEngine.formatResult(v, 6) }
        return Result.success(
            SolutionResult(
                title = "Statistics & Dispersion (n = $n)",
                formulaUsed = "μ = Σx/n,  σ = √(Σ(x - μ)² / n)",
                exactAnswer = "Mean = ${f(mean)}, Median = ${f(median)}, StdDev (σ) = ${f(sqrt(popVar))}",
                decimalAnswer = "Variance σ² = ${f(popVar)} | Sample s = ${f(sqrt(sampVar))}",
                steps = listOf(
                    SolutionStep("Sort Data", sorted.joinToString(", ") { f(it) }, "Ordered ascending for median and range."),
                    SolutionStep("Central Tendency", "Mean = ${f(mean)}, Median = ${f(median)}, Mode = $modeStr", "Measures of center."),
                    SolutionStep("Dispersion", "Range = ${f(sorted.last() - sorted.first())}, σ = ${f(sqrt(popVar))}, s = ${f(sqrt(sampVar))}", "Population and sample standard deviation.")
                )
            )
        )
    }

    fun solveSequence(firstA: Double, stepOrRatio: Double, nTerms: Int, isGeometric: Boolean): Result<SolutionResult> {
        if (nTerms < 1 || nTerms > 10_000) return Result.failure(IllegalArgumentException("n must be between 1 and 10,000"))
        val f = { v: Double -> MathExpressionEngine.formatResult(v, 6) }
        return if (!isGeometric) {
            val nth = firstA + (nTerms - 1) * stepOrRatio
            val sum = nTerms / 2.0 * (2.0 * firstA + (nTerms - 1) * stepOrRatio)
            Result.success(
                SolutionResult(
                    title = "Arithmetic Progression (AP)",
                    formulaUsed = "aₙ = a + (n - 1)d,  Sₙ = (n/2)[2a + (n - 1)d]",
                    exactAnswer = "a_$nTerms = ${f(nth)},  S_$nTerms = ${f(sum)}",
                    decimalAnswer = "First 5: ${(1..min(5, nTerms)).joinToString(", ") { f(firstA + (it - 1) * stepOrRatio) }}",
                    steps = listOf(
                        SolutionStep("Find nth Term", "a_$nTerms = ${f(firstA)} + (${nTerms - 1})(${f(stepOrRatio)}) = ${f(nth)}", "Linear step d = ${f(stepOrRatio)}."),
                        SolutionStep("Sum of $nTerms Terms", "S_$nTerms = ${f(sum)}", "Sum using arithmetic series formula.")
                    )
                )
            )
        } else {
            val nth = firstA * stepOrRatio.pow(nTerms - 1)
            val sum = if (abs(stepOrRatio - 1.0) < 1e-12) firstA * nTerms else firstA * (1.0 - stepOrRatio.pow(nTerms)) / (1.0 - stepOrRatio)
            val infNote = if (abs(stepOrRatio) < 1.0) " | S∞ = ${f(firstA / (1.0 - stepOrRatio))}" else ""
            Result.success(
                SolutionResult(
                    title = "Geometric Progression (GP)",
                    formulaUsed = "aₙ = a·rⁿ⁻¹,  Sₙ = a(1 - rⁿ)/(1 - r)",
                    exactAnswer = "a_$nTerms = ${f(nth)},  S_$nTerms = ${f(sum)}$infNote",
                    decimalAnswer = "First 5: ${(1..min(5, nTerms)).joinToString(", ") { f(firstA * stepOrRatio.pow(it - 1)) }}",
                    steps = listOf(
                        SolutionStep("Find nth Term", "a_$nTerms = ${f(firstA)} × (${f(stepOrRatio)})^${nTerms - 1} = ${f(nth)}", "Common ratio r = ${f(stepOrRatio)}."),
                        SolutionStep("Sum of $nTerms Terms", "S_$nTerms = ${f(sum)}$infNote", "Applied finite (and infinite if |r| < 1) GP formula.")
                    )
                )
            )
        }
    }

    fun solveTriangleSSS(a: Double, b: Double, c: Double): Result<SolutionResult> {
        if (a <= 0 || b <= 0 || c <= 0 || a + b <= c || a + c <= b || b + c <= a) {
            return Result.failure(IllegalArgumentException("Invalid triangle sides (violates triangle inequality)"))
        }
        val cosA = ((b * b + c * c - a * a) / (2 * b * c)).coerceIn(-1.0, 1.0)
        val cosB = ((a * a + c * c - b * b) / (2 * a * c)).coerceIn(-1.0, 1.0)
        val angA = Math.toDegrees(acos(cosA))
        val angB = Math.toDegrees(acos(cosB))
        val angC = 180.0 - angA - angB
        val s = (a + b + c) / 2.0
        val area = sqrt(s * (s - a) * (s - b) * (s - c))
        val f = { v: Double -> MathExpressionEngine.formatResult(v, 5) }
        return Result.success(
            SolutionResult(
                title = "Triangle Solver (Cosine & Heron's Rules)",
                formulaUsed = "cos(A) = (b² + c² - a²) / (2bc),  Area = √(s(s-a)(s-b)(s-c))",
                exactAnswer = "∠A = ${f(angA)}°, ∠B = ${f(angB)}°, ∠C = ${f(angC)}°",
                decimalAnswer = "Area = ${f(area)} sq units | Perimeter = ${f(2 * s)}",
                steps = listOf(
                    SolutionStep("Compute Angles via Cosine Rule", "∠A=${f(angA)}°, ∠B=${f(angB)}°, ∠C=${f(angC)}°", "Verified ∠A + ∠B + ∠C = 180°."),
                    SolutionStep("Compute Area via Heron's Formula", "s = ${f(s)},  Area = ${f(area)}", "Semi-perimeter s = (a+b+c)/2.")
                )
            )
        )
    }

    fun solveMensuration3D(shape: String, p1: Double, p2: Double, p3: Double): Result<SolutionResult> {
        val f = { v: Double -> MathExpressionEngine.formatResult(v, 6) }
        if (p1 <= 0) return Result.failure(IllegalArgumentException("Primary dimension must be positive"))
        return when (shape) {
            "Cube" -> {
                val vol = p1.pow(3)
                val tsa = 6 * p1 * p1
                val lsa = 4 * p1 * p1
                Result.success(SolutionResult("Cube (side a = ${f(p1)})", "V = a³, TSA = 6a², LSA = 4a²", "Volume = ${f(vol)}", "TSA = ${f(tsa)}, LSA = ${f(lsa)}", listOf(SolutionStep("Calculate", "V=${f(vol)}, TSA=${f(tsa)}, LSA=${f(lsa)}", "All 6 faces are squares."))))
            }
            "Cuboid" -> {
                if (p2 <= 0 || p3 <= 0) return Result.failure(IllegalArgumentException("Enter positive l, w, h"))
                val vol = p1 * p2 * p3
                val tsa = 2 * (p1 * p2 + p2 * p3 + p1 * p3)
                val lsa = 2 * p3 * (p1 + p2)
                Result.success(SolutionResult("Cuboid (${f(p1)}×${f(p2)}×${f(p3)})", "V = lwh, TSA = 2(lw+wh+lh)", "Volume = ${f(vol)}", "TSA = ${f(tsa)}, LSA = ${f(lsa)}", listOf(SolutionStep("Calculate", "V=${f(vol)}, TSA=${f(tsa)}", "Rectangular prism."))))
            }
            "Cylinder" -> {
                if (p2 <= 0) return Result.failure(IllegalArgumentException("Enter positive radius r and height h"))
                val vol = PI * p1 * p1 * p2
                val csa = 2 * PI * p1 * p2
                val tsa = csa + 2 * PI * p1 * p1
                Result.success(SolutionResult("Cylinder (r=${f(p1)}, h=${f(p2)})", "V = πr²h, CSA = 2πrh, TSA = 2πr(r+h)", "Volume = ${f(vol)}", "CSA = ${f(csa)}, TSA = ${f(tsa)}", listOf(SolutionStep("Calculate", "V=${f(vol)}, CSA=${f(csa)}, TSA=${f(tsa)}", "Circular cylinder."))))
            }
            "Cone" -> {
                if (p2 <= 0) return Result.failure(IllegalArgumentException("Enter positive radius r and height h"))
                val l = hypot(p1, p2)
                val vol = PI * p1 * p1 * p2 / 3.0
                val csa = PI * p1 * l
                val tsa = csa + PI * p1 * p1
                Result.success(SolutionResult("Right Circular Cone (r=${f(p1)}, h=${f(p2)})", "l = √(r²+h²), V = ⅓πr²h, CSA = πrl", "Volume = ${f(vol)}", "Slant l = ${f(l)}, CSA = ${f(csa)}, TSA = ${f(tsa)}", listOf(SolutionStep("Slant Height & Area", "l=${f(l)}, V=${f(vol)}, TSA=${f(tsa)}", "Used Pythagoras for slant height l."))))
            }
            "Sphere" -> {
                val vol = (4.0 / 3.0) * PI * p1.pow(3)
                val sa = 4 * PI * p1 * p1
                Result.success(SolutionResult("Sphere (r=${f(p1)})", "V = (4/3)πr³, Surface Area = 4πr²", "Volume = ${f(vol)}", "Surface Area = ${f(sa)}", listOf(SolutionStep("Calculate", "V=${f(vol)}, SA=${f(sa)}", "Uniform 3D sphere."))))
            }
            "Hemisphere" -> {
                val vol = (2.0 / 3.0) * PI * p1.pow(3)
                val csa = 2 * PI * p1 * p1
                val tsa = 3 * PI * p1 * p1
                Result.success(SolutionResult("Hemisphere (r=${f(p1)})", "V = (2/3)πr³, CSA = 2πr², TSA = 3πr²", "Volume = ${f(vol)}", "CSA = ${f(csa)}, TSA = ${f(tsa)}", listOf(SolutionStep("Calculate", "V=${f(vol)}, CSA=${f(csa)}, TSA=${f(tsa)}", "Half sphere including flat base."))))
            }
            else -> Result.failure(IllegalArgumentException("Unknown shape"))
        }
    }
}
