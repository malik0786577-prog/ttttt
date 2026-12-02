package com.example.engine

import kotlin.math.*

sealed class SymNode {
    data class Num(val v: Double) : SymNode()
    data class Var(val name: String = "x") : SymNode()
    data class Neg(val inner: SymNode) : SymNode()
    data class Add(val l: SymNode, val r: SymNode) : SymNode()
    data class Sub(val l: SymNode, val r: SymNode) : SymNode()
    data class Mul(val l: SymNode, val r: SymNode) : SymNode()
    data class Div(val l: SymNode, val r: SymNode) : SymNode()
    data class Pow(val base: SymNode, val exp: SymNode) : SymNode()
    data class Func(val name: String, val arg: SymNode) : SymNode()
}

object SymbolicCalculusEngine {

    fun differentiate(expression: String, evalAtX: Double? = null, lang: AppLanguage = AppLanguage.EN): Result<SolutionResult> {
        return try {
            val ast = parse(expression)
            val rawDeriv = diff(ast)
            val simplified = simplify(rawDeriv)
            val formatted = format(simplified)
            val steps = mutableListOf(
                SolutionStep(
                    title = if (lang == AppLanguage.UR) "مسئلہ کی شناخت" else "Identify f(x)",
                    expression = "f(x) = ${format(simplify(ast))}",
                    explanation = if (lang == AppLanguage.UR) "تفریق کے اصول (پاور، پروڈکٹ، کوشنٹ اور چین رول) لاگو کریں۔"
                    else "Apply differentiation rules (Sum, Power, Product, Quotient, and Chain rules)."
                ),
                SolutionStep(
                    title = if (lang == AppLanguage.UR) "علامتی مشتق" else "Symbolic Derivative f'(x)",
                    expression = "f'(x) = $formatted",
                    explanation = if (lang == AppLanguage.UR) "مشتق حاصل کرنے کے بعد الجبری شکل کو سادہ بنایا گیا۔"
                    else "Differentiate term by term and simplify algebraic factors."
                )
            )
            var numericStr = "Symbolic only (enter x₀ for value)"
            if (evalAtX != null) {
                val valAtX = MathExpressionEngine.evaluate(
                    expression = formatted,
                    angleUnit = AngleUnit.RAD,
                    variables = mapOf("x" to evalAtX)
                ).getOrNull()
                if (valAtX != null) {
                    numericStr = "f'(${MathExpressionEngine.formatResult(evalAtX, 4)}) = ${MathExpressionEngine.formatResult(valAtX, 8)}"
                    steps.add(
                        SolutionStep(
                            title = if (lang == AppLanguage.UR) "نقطہ پر قیمت" else "Evaluate at x = ${MathExpressionEngine.formatResult(evalAtX, 4)}",
                            expression = numericStr,
                            explanation = if (lang == AppLanguage.UR) "مشتق میں x کی قیمت درج کی گئی۔"
                            else "Substitute x into f'(x) using radians for trigonometric functions."
                        )
                    )
                }
            }
            Result.success(
                SolutionResult(
                    title = if (lang == AppLanguage.UR) "مشتق (Derivative)" else "Symbolic Differentiation",
                    formulaUsed = "d/dx [xⁿ] = n·xⁿ⁻¹, d/dx [f(g(x))] = f'(g(x))·g'(x)",
                    exactAnswer = "f'(x) = $formatted",
                    decimalAnswer = numericStr,
                    steps = steps
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun integrateDefinite(
        expression: String,
        lowerA: Double,
        upperB: Double,
        lang: AppLanguage = AppLanguage.EN
    ): Result<SolutionResult> {
        return try {
            val n = 200
            val h = (upperB - lowerA) / n
            var sum = 0.0
            for (i in 0..n) {
                val x = lowerA + i * h
                val fx = MathExpressionEngine.evaluate(
                    expression = expression,
                    angleUnit = AngleUnit.RAD,
                    variables = mapOf("x" to x)
                ).getOrThrow()
                val weight = when {
                    i == 0 || i == n -> 1
                    i % 2 == 1 -> 4
                    else -> 2
                }
                sum += weight * fx
            }
            val integral = sum * h / 3.0
            val formatted = MathExpressionEngine.formatResult(integral, 8)
            val antideriv = tryAntiderivative(expression)
            val steps = mutableListOf(
                SolutionStep(
                    title = if (lang == AppLanguage.UR) "تکامل کا تعین" else "Set Up Definite Integral",
                    expression = "∫[${MathExpressionEngine.formatResult(lowerA, 4)} to ${MathExpressionEngine.formatResult(upperB, 4)}] ($expression) dx",
                    explanation = if (lang == AppLanguage.UR) "سمپسن کے 1/3 عددی اصول سے رقبہ معلوم کیا جا رہا ہے۔"
                    else "Evaluate using Composite Simpson's 1/3 Rule (n = 200 subintervals, radians)."
                )
            )
            if (antideriv != null) {
                steps.add(
                    SolutionStep(
                        title = if (lang == AppLanguage.UR) "غیر معین تکامل" else "Symbolic Antiderivative F(x)",
                        expression = "F(x) = $antideriv + C",
                        explanation = if (lang == AppLanguage.UR) "تکامل کے بنیادی اصول سے F(b) - F(a) حاصل ہوتا ہے۔"
                        else "By the Fundamental Theorem of Calculus, ∫ₐᵇ f(x)dx = F(b) - F(a)."
                    )
                )
            }
            steps.add(
                SolutionStep(
                    title = if (lang == AppLanguage.UR) "حتمی نتیجہ" else "Computed Integral Value",
                    expression = formatted,
                    explanation = if (lang == AppLanguage.UR) "حدود کے درمیان کل رقبہ $formatted ہے۔"
                    else "Net signed area under curve from $lowerA to $upperB is $formatted."
                )
            )
            Result.success(
                SolutionResult(
                    title = if (lang == AppLanguage.UR) "تکامل (Integration)" else "Definite & Indefinite Integration",
                    formulaUsed = "∫ₐᵇ f(x) dx ≈ (h/3)[f(x₀) + 4Σf(x_odd) + 2Σf(x_even) + f(xₙ)]",
                    exactAnswer = if (antideriv != null) "F(x) = $antideriv + C" else "Numerical Integral = $formatted",
                    decimalAnswer = "Definite Value = $formatted",
                    steps = steps
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun evaluateLimit(
        expression: String,
        approachX: Double,
        lang: AppLanguage = AppLanguage.EN
    ): Result<SolutionResult> {
        return try {
            val deltas = listOf(1e-2, 1e-4, 1e-6, 1e-8)
            val leftVals = deltas.mapNotNull { d ->
                MathExpressionEngine.evaluate(expression, AngleUnit.RAD, variables = mapOf("x" to (approachX - d))).getOrNull()
            }
            val rightVals = deltas.mapNotNull { d ->
                MathExpressionEngine.evaluate(expression, AngleUnit.RAD, variables = mapOf("x" to (approachX + d))).getOrNull()
            }
            if (leftVals.isEmpty() || rightVals.isEmpty()) {
                return Result.failure(ArithmeticException("Expression undefined near x = $approachX"))
            }
            val left = leftVals.last()
            val right = rightVals.last()
            val exists = abs(left - right) < 1e-3 && !left.isNaN() && !right.isNaN()
            val avg = (left + right) / 2.0
            val ans = if (exists) MathExpressionEngine.formatResult(avg, 7) else "Does Not Exist (LHL ≠ RHL)"
            val steps = listOf(
                SolutionStep(
                    title = if (lang == AppLanguage.UR) "بائیں طرف کی حد (LHL)" else "Left-Hand Limit (x → a⁻)",
                    expression = "LHL ≈ ${MathExpressionEngine.formatResult(left, 7)}",
                    explanation = if (lang == AppLanguage.UR) "x کی قیمت $approachX سے تھوڑی کم رکھ کر جانچ کی گئی۔"
                    else "Approached x = $approachX from the left."
                ),
                SolutionStep(
                    title = if (lang == AppLanguage.UR) "دائیں طرف کی حد (RHL)" else "Right-Hand Limit (x → a⁺)",
                    expression = "RHL ≈ ${MathExpressionEngine.formatResult(right, 7)}",
                    explanation = if (lang == AppLanguage.UR) "x کی قیمت $approachX سے تھوڑی زیادہ رکھ کر جانچ کی گئی۔"
                    else "Approached x = $approachX from the right."
                ),
                SolutionStep(
                    title = if (lang == AppLanguage.UR) "نتیجہ" else "Limit Existence Check",
                    expression = if (exists) "LHL = RHL = $ans" else "LHL ≠ RHL",
                    explanation = if (exists) {
                        if (lang == AppLanguage.UR) "دونوں اطراف کی حدود برابر ہیں، اس لیے حد موجود ہے۔"
                        else "Left-hand and right-hand limits converge to the same finite value."
                    } else {
                        if (lang == AppLanguage.UR) "دونوں اطراف کی حدود مختلف ہیں، اس لیے حد موجود نہیں۔"
                        else "Left and right limits disagree."
                    }
                )
            )
            Result.success(
                SolutionResult(
                    title = if (lang == AppLanguage.UR) "حد (Limit)" else "Limit Evaluation",
                    formulaUsed = "lim(x→a) f(x) exists iff lim(x→a⁻) f(x) = lim(x→a⁺) f(x)",
                    exactAnswer = "lim(x→${MathExpressionEngine.formatResult(approachX, 4)}) = $ans",
                    decimalAnswer = ans,
                    steps = steps
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun tryAntiderivative(expression: String): String? {
        val trimmed = expression.replace(" ", "").lowercase()
        return when (trimmed) {
            "sin(x)" -> "-cos(x)"
            "cos(x)" -> "sin(x)"
            "exp(x)", "e^x" -> "e^x"
            "1/x" -> "ln|x|"
            "x" -> "x² / 2"
            "x^2" -> "x³ / 3"
            "x^3" -> "x⁴ / 4"
            else -> {
                // Attempt simple polynomial ax^n + bx + c
                val ast = runCatching { parse(expression) }.getOrNull() ?: return null
                integrateSimpleAst(ast)?.let { format(simplify(it)) }
            }
        }
    }

    private fun integrateSimpleAst(node: SymNode): SymNode? {
        return when (node) {
            is SymNode.Num -> SymNode.Mul(node, SymNode.Var("x"))
            is SymNode.Var -> SymNode.Div(SymNode.Pow(node, SymNode.Num(2.0)), SymNode.Num(2.0))
            is SymNode.Neg -> integrateSimpleAst(node.inner)?.let { SymNode.Neg(it) }
            is SymNode.Add -> {
                val l = integrateSimpleAst(node.l) ?: return null
                val r = integrateSimpleAst(node.r) ?: return null
                SymNode.Add(l, r)
            }
            is SymNode.Sub -> {
                val l = integrateSimpleAst(node.l) ?: return null
                val r = integrateSimpleAst(node.r) ?: return null
                SymNode.Sub(l, r)
            }
            is SymNode.Mul -> {
                if (node.l is SymNode.Num) integrateSimpleAst(node.r)?.let { SymNode.Mul(node.l, it) }
                else if (node.r is SymNode.Num) integrateSimpleAst(node.l)?.let { SymNode.Mul(node.r, it) }
                else null
            }
            is SymNode.Pow -> {
                if (node.base is SymNode.Var && node.exp is SymNode.Num) {
                    val n = node.exp.v
                    if (abs(n + 1.0) < 1e-12) SymNode.Func("ln", node.base)
                    else SymNode.Div(SymNode.Pow(node.base, SymNode.Num(n + 1.0)), SymNode.Num(n + 1.0))
                } else null
            }
            is SymNode.Func -> when (node.name) {
                "sin" -> if (node.arg is SymNode.Var) SymNode.Neg(SymNode.Func("cos", node.arg)) else null
                "cos" -> if (node.arg is SymNode.Var) SymNode.Func("sin", node.arg) else null
                "exp" -> if (node.arg is SymNode.Var) SymNode.Func("exp", node.arg) else null
                else -> null
            }
            else -> null
        }
    }

    private fun diff(node: SymNode): SymNode = when (node) {
        is SymNode.Num -> SymNode.Num(0.0)
        is SymNode.Var -> SymNode.Num(1.0)
        is SymNode.Neg -> SymNode.Neg(diff(node.inner))
        is SymNode.Add -> SymNode.Add(diff(node.l), diff(node.r))
        is SymNode.Sub -> SymNode.Sub(diff(node.l), diff(node.r))
        is SymNode.Mul -> SymNode.Add(
            SymNode.Mul(diff(node.l), node.r),
            SymNode.Mul(node.l, diff(node.r))
        )
        is SymNode.Div -> SymNode.Div(
            SymNode.Sub(
                SymNode.Mul(diff(node.l), node.r),
                SymNode.Mul(node.l, diff(node.r))
            ),
            SymNode.Pow(node.r, SymNode.Num(2.0))
        )
        is SymNode.Pow -> {
            if (node.exp is SymNode.Num) {
                val n = node.exp.v
                SymNode.Mul(
                    SymNode.Mul(SymNode.Num(n), SymNode.Pow(node.base, SymNode.Num(n - 1.0))),
                    diff(node.base)
                )
            } else if (node.base is SymNode.Num) {
                SymNode.Mul(
                    SymNode.Mul(node, SymNode.Func("ln", node.base)),
                    diff(node.exp)
                )
            } else {
                // Generalized f(x)^g(x)
                SymNode.Mul(
                    node,
                    SymNode.Add(
                        SymNode.Mul(diff(node.exp), SymNode.Func("ln", node.base)),
                        SymNode.Mul(node.exp, SymNode.Div(diff(node.base), node.base))
                    )
                )
            }
        }
        is SymNode.Func -> {
            val u = node.arg
            val du = diff(u)
            val outer = when (node.name.lowercase()) {
                "sin" -> SymNode.Func("cos", u)
                "cos" -> SymNode.Neg(SymNode.Func("sin", u))
                "tan" -> SymNode.Div(SymNode.Num(1.0), SymNode.Pow(SymNode.Func("cos", u), SymNode.Num(2.0)))
                "ln" -> SymNode.Div(SymNode.Num(1.0), u)
                "log" -> SymNode.Div(SymNode.Num(1.0), SymNode.Mul(u, SymNode.Func("ln", SymNode.Num(10.0))))
                "exp" -> SymNode.Func("exp", u)
                "sqrt" -> SymNode.Div(SymNode.Num(1.0), SymNode.Mul(SymNode.Num(2.0), SymNode.Func("sqrt", u)))
                else -> throw IllegalArgumentException("Symbolic derivative unsupported for '${node.name}'")
            }
            SymNode.Mul(outer, du)
        }
    }

    private fun simplify(node: SymNode): SymNode {
        return when (node) {
            is SymNode.Neg -> {
                val s = simplify(node.inner)
                when (s) {
                    is SymNode.Num -> SymNode.Num(-s.v)
                    is SymNode.Neg -> s.inner
                    else -> SymNode.Neg(s)
                }
            }
            is SymNode.Add -> {
                val l = simplify(node.l)
                val r = simplify(node.r)
                when {
                    l is SymNode.Num && r is SymNode.Num -> SymNode.Num(l.v + r.v)
                    l is SymNode.Num && l.v == 0.0 -> r
                    r is SymNode.Num && r.v == 0.0 -> l
                    else -> SymNode.Add(l, r)
                }
            }
            is SymNode.Sub -> {
                val l = simplify(node.l)
                val r = simplify(node.r)
                when {
                    l is SymNode.Num && r is SymNode.Num -> SymNode.Num(l.v - r.v)
                    r is SymNode.Num && r.v == 0.0 -> l
                    l is SymNode.Num && l.v == 0.0 -> simplify(SymNode.Neg(r))
                    else -> SymNode.Sub(l, r)
                }
            }
            is SymNode.Mul -> {
                val l = simplify(node.l)
                val r = simplify(node.r)
                when {
                    l is SymNode.Num && r is SymNode.Num -> SymNode.Num(l.v * r.v)
                    (l is SymNode.Num && l.v == 0.0) || (r is SymNode.Num && r.v == 0.0) -> SymNode.Num(0.0)
                    l is SymNode.Num && l.v == 1.0 -> r
                    r is SymNode.Num && r.v == 1.0 -> l
                    l is SymNode.Num && r is SymNode.Mul && r.l is SymNode.Num ->
                        simplify(SymNode.Mul(SymNode.Num(l.v * r.l.v), r.r))
                    r is SymNode.Num && l !is SymNode.Num -> simplify(SymNode.Mul(r, l))
                    else -> SymNode.Mul(l, r)
                }
            }
            is SymNode.Div -> {
                val l = simplify(node.l)
                val r = simplify(node.r)
                when {
                    l is SymNode.Num && l.v == 0.0 -> SymNode.Num(0.0)
                    r is SymNode.Num && r.v == 1.0 -> l
                    l is SymNode.Num && r is SymNode.Num && r.v != 0.0 -> SymNode.Num(l.v / r.v)
                    else -> SymNode.Div(l, r)
                }
            }
            is SymNode.Pow -> {
                val b = simplify(node.base)
                val e = simplify(node.exp)
                when {
                    e is SymNode.Num && e.v == 0.0 -> SymNode.Num(1.0)
                    e is SymNode.Num && e.v == 1.0 -> b
                    b is SymNode.Num && e is SymNode.Num -> SymNode.Num(b.v.pow(e.v))
                    else -> SymNode.Pow(b, e)
                }
            }
            is SymNode.Func -> SymNode.Func(node.name, simplify(node.arg))
            else -> node
        }
    }

    private fun format(node: SymNode): String = when (node) {
        is SymNode.Num -> MathExpressionEngine.formatResult(node.v, 6)
        is SymNode.Var -> node.name
        is SymNode.Neg -> "-${wrapIfCompound(node.inner)}"
        is SymNode.Add -> "${format(node.l)} + ${format(node.r)}"
        is SymNode.Sub -> "${format(node.l)} - ${wrapIfAddSub(node.r)}"
        is SymNode.Mul -> {
            val lStr = wrapIfAddSub(node.l)
            val rStr = wrapIfAddSub(node.r)
            if (node.l is SymNode.Num && (node.r is SymNode.Var || node.r is SymNode.Func || node.r is SymNode.Pow)) {
                "$lStr·$rStr"
            } else {
                "$lStr·$rStr"
            }
        }
        is SymNode.Div -> "${wrapIfAddSub(node.l)} / ${wrapIfCompound(node.r)}"
        is SymNode.Pow -> "${wrapIfCompound(node.base)}^${wrapIfCompound(node.exp)}"
        is SymNode.Func -> "${node.name}(${format(node.arg)})"
    }

    private fun wrapIfAddSub(n: SymNode): String =
        if (n is SymNode.Add || n is SymNode.Sub) "(${format(n)})" else format(n)

    private fun wrapIfCompound(n: SymNode): String =
        if (n is SymNode.Add || n is SymNode.Sub || n is SymNode.Mul || n is SymNode.Div) "(${format(n)})" else format(n)

    private fun parse(raw: String): SymNode {
        val cleaned = raw.replace(" ", "").replace("×", "*").replace("÷", "/").replace("−", "-").replace("π", "pi")
        if (cleaned.isBlank()) throw IllegalArgumentException("Empty expression")
        val tokens = mutableListOf<String>()
        var i = 0
        while (i < cleaned.length) {
            val c = cleaned[i]
            when {
                c.isDigit() || c == '.' -> {
                    val sb = StringBuilder()
                    while (i < cleaned.length && (cleaned[i].isDigit() || cleaned[i] == '.')) sb.append(cleaned[i++])
                    tokens.add(sb.toString())
                }
                c.isLetter() -> {
                    val sb = StringBuilder()
                    while (i < cleaned.length && cleaned[i].isLetter()) sb.append(cleaned[i++])
                    tokens.add(sb.toString())
                }
                c in charArrayOf('+', '-', '*', '/', '^', '(', ')') -> {
                    tokens.add(c.toString())
                    i++
                }
                else -> throw IllegalArgumentException("Unsupported character '$c' in symbolic parser")
            }
        }
        // Implicit multiplication
        val expanded = mutableListOf<String>()
        val funcs = setOf("sin", "cos", "tan", "ln", "log", "exp", "sqrt")
        for (idx in tokens.indices) {
            val curr = tokens[idx]
            if (idx > 0) {
                val prev = tokens[idx - 1]
                val prevIsVal = prev.toDoubleOrNull() != null || prev == ")" || (prev.all { it.isLetter() } && prev !in funcs)
                val currIsVal = curr.toDoubleOrNull() != null || curr == "(" || curr.all { it.isLetter() }
                if (prevIsVal && currIsVal) expanded.add("*")
            }
            expanded.add(curr)
        }
        return SymParser(expanded, funcs).parseExpr()
    }

    private class SymParser(
        private val expanded: List<String>,
        private val funcs: Set<String>
    ) {
        private var p = 0
        private fun peek() = expanded.getOrNull(p)
        private fun next() = expanded[p++]

        fun parseExpr(): SymNode {
            var left = parseTerm()
            while (peek() == "+" || peek() == "-") {
                val op = next()
                val right = parseTerm()
                left = if (op == "+") SymNode.Add(left, right) else SymNode.Sub(left, right)
            }
            return left
        }

        private fun parseTerm(): SymNode {
            var left = parseUnary()
            while (peek() == "*" || peek() == "/") {
                val op = next()
                val right = parseUnary()
                left = if (op == "*") SymNode.Mul(left, right) else SymNode.Div(left, right)
            }
            return left
        }

        private fun parseUnary(): SymNode {
            if (peek() == "-") {
                next()
                return SymNode.Neg(parseUnary())
            }
            if (peek() == "+") {
                next()
                return parseUnary()
            }
            return parsePower()
        }

        private fun parsePower(): SymNode {
            val base = parsePrimary()
            if (peek() == "^") {
                next()
                return SymNode.Pow(base, parseUnary())
            }
            return base
        }

        private fun parsePrimary(): SymNode {
            if (p >= expanded.size) throw IllegalArgumentException("Unexpected end of symbolic expression")
            val tok = next()
            tok.toDoubleOrNull()?.let { return SymNode.Num(it) }
            if (tok == "(") {
                val inner = parseExpr()
                if (peek() == ")") next()
                return inner
            }
            if (tok == "pi") return SymNode.Num(Math.PI)
            if (tok == "e") return SymNode.Num(Math.E)
            if (tok.lowercase() in funcs && peek() == "(") {
                next()
                val arg = parseExpr()
                if (peek() == ")") next()
                return SymNode.Func(tok.lowercase(), arg)
            }
            return SymNode.Var(tok)
        }
    }
}
