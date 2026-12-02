package com.example.engine

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import kotlin.math.*

data class ScientificConstant(
    val symbol: String,
    val name: String,
    val value: Double,
    val unit: String,
    val displayValue: String
)

object MathExpressionEngine {

    val scientificConstants = listOf(
        ScientificConstant("c", "Speed of light", 299792458.0, "m/s", "2.99792458 × 10⁸"),
        ScientificConstant("g", "Standard gravity", 9.80665, "m/s²", "9.80665"),
        ScientificConstant("G", "Gravitational constant", 6.67430e-11, "N·m²/kg²", "6.67430 × 10⁻¹¹"),
        ScientificConstant("h", "Planck constant", 6.62607015e-34, "J·s", "6.62607 × 10⁻³⁴"),
        ScientificConstant("NA", "Avogadro's number", 6.02214076e23, "mol⁻¹", "6.02214 × 10²³"),
        ScientificConstant("R", "Ideal gas constant", 8.314462618, "J/(mol·K)", "8.31446"),
        ScientificConstant("kB", "Boltzmann constant", 1.380649e-23, "J/K", "1.38065 × 10⁻²³"),
        ScientificConstant("qe", "Elementary charge", 1.602176634e-19, "C", "1.60218 × 10⁻¹⁹"),
        ScientificConstant("me", "Electron mass", 9.1093837015e-31, "kg", "9.10938 × 10⁻³¹"),
        ScientificConstant("mp", "Proton mass", 1.67262192369e-27, "kg", "1.67262 × 10⁻²⁷"),
        ScientificConstant("eps0", "Vacuum permittivity", 8.8541878128e-12, "F/m", "8.85419 × 10⁻¹²"),
        ScientificConstant("mu0", "Vacuum permeability", 1.25663706212e-6, "H/m", "1.25664 × 10⁻⁶"),
        ScientificConstant("atm", "Standard atmosphere", 101325.0, "Pa", "101325"),
        ScientificConstant("F", "Faraday constant", 96485.33212, "C/mol", "96485.33")
    )

    fun evaluate(
        expression: String,
        angleUnit: AngleUnit = AngleUnit.DEG,
        ans: Double = 0.0,
        memory: Double = 0.0,
        variables: Map<String, Double> = emptyMap()
    ): Result<Double> {
        return try {
            val cleaned = preprocess(expression)
            if (cleaned.isBlank()) return Result.failure(IllegalArgumentException("Empty expression"))
            val tokens = tokenize(cleaned)
            val parser = Parser(tokens, angleUnit, ans, memory, variables)
            val value = parser.parseExpression()
            if (!parser.isAtEnd()) {
                return Result.failure(IllegalArgumentException("Unexpected token near '${parser.peek().raw}'"))
            }
            if (value.isNaN()) {
                return Result.failure(ArithmeticException("Result is undefined (NaN)"))
            }
            if (value.isInfinite()) {
                return Result.failure(ArithmeticException("Division by zero or overflow"))
            }
            Result.success(snapNearZero(value))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun snapNearZero(v: Double): Double {
        return if (abs(v) < 1e-14) 0.0 else v
    }

    private fun preprocess(input: String): String {
        return input
            .replace("×", "*")
            .replace("·", "*")
            .replace("÷", "/")
            .replace("−", "-")
            .replace("–", "-")
            .replace("π", "pi")
            .replace("√(", "sqrt(")
            .replace("∛(", "cbrt(")
            .replace("√", "sqrt ")
            .replace("∛", "cbrt ")
            .replace("²", "^2")
            .replace("³", "^3")
            .replace("⁻¹", "^(-1)")
            .replace(" ", "")
            .let { balanceParenthesesIfNeeded(it) }
    }

    private fun balanceParenthesesIfNeeded(expr: String): String {
        var open = 0
        for (ch in expr) {
            if (ch == '(') open++
            else if (ch == ')') open--
        }
        return if (open > 0) expr + ")".repeat(open) else expr
    }

    private enum class TokenType {
        NUMBER, IDENT, OP, LPAREN, RPAREN, COMMA, PERCENT, FACTORIAL
    }

    private data class Token(val type: TokenType, val raw: String)

    private fun tokenize(input: String): List<Token> {
        val rawTokens = mutableListOf<Token>()
        var i = 0
        while (i < input.length) {
            val c = input[i]
            when {
                input.startsWith("mod", ignoreCase = true, startIndex = i) &&
                    (i == 0 || !input[i - 1].isLetter()) -> {
                    rawTokens.add(Token(TokenType.OP, "mod"))
                    i += 3
                }
                c.isDigit() || c == '.' -> {
                    val sb = StringBuilder()
                    while (i < input.length && (input[i].isDigit() || input[i] == '.')) {
                        sb.append(input[i])
                        i++
                    }
                    // Scientific notation e.g. 1.5E-3 or 2e5
                    if (i < input.length && (input[i] == 'E' || input[i] == 'e')) {
                        val nextIdx = i + 1
                        if (nextIdx < input.length &&
                            (input[nextIdx].isDigit() ||
                                ((input[nextIdx] == '+' || input[nextIdx] == '-') &&
                                    nextIdx + 1 < input.length && input[nextIdx + 1].isDigit()))
                        ) {
                            sb.append(input[i])
                            i++
                            if (input[i] == '+' || input[i] == '-') {
                                sb.append(input[i])
                                i++
                            }
                            while (i < input.length && input[i].isDigit()) {
                                sb.append(input[i])
                                i++
                            }
                        }
                    }
                    rawTokens.add(Token(TokenType.NUMBER, sb.toString()))
                }
                c.isLetter() || c == '_' -> {
                    val sb = StringBuilder()
                    while (i < input.length && (input[i].isLetterOrDigit() || input[i] == '_')) {
                        sb.append(input[i])
                        i++
                    }
                    val word = sb.toString()
                    if (word.equals("mod", ignoreCase = true)) {
                        rawTokens.add(Token(TokenType.OP, "mod"))
                    } else {
                        rawTokens.add(Token(TokenType.IDENT, word))
                    }
                }
                c == '(' -> {
                    rawTokens.add(Token(TokenType.LPAREN, "("))
                    i++
                }
                c == ')' -> {
                    rawTokens.add(Token(TokenType.RPAREN, ")"))
                    i++
                }
                c == ',' -> {
                    rawTokens.add(Token(TokenType.COMMA, ","))
                    i++
                }
                c == '%' -> {
                    rawTokens.add(Token(TokenType.PERCENT, "%"))
                    i++
                }
                c == '!' -> {
                    rawTokens.add(Token(TokenType.FACTORIAL, "!"))
                    i++
                }
                c in charArrayOf('+', '-', '*', '/', '^') -> {
                    rawTokens.add(Token(TokenType.OP, c.toString()))
                    i++
                }
                else -> throw IllegalArgumentException("Unsupported character '$c'")
            }
        }

        // Insert implicit multiplication tokens where mathematically standard
        val result = mutableListOf<Token>()
        for (idx in rawTokens.indices) {
            val curr = rawTokens[idx]
            if (idx > 0) {
                val prev = rawTokens[idx - 1]
                val prevCanMultiply = prev.type in setOf(
                    TokenType.NUMBER,
                    TokenType.RPAREN,
                    TokenType.FACTORIAL,
                    TokenType.PERCENT
                ) || (prev.type == TokenType.IDENT && !isFunctionName(prev.raw))
                val currCanFollowMul = curr.type in setOf(
                    TokenType.NUMBER,
                    TokenType.LPAREN,
                    TokenType.IDENT
                )
                if (prevCanMultiply && currCanFollowMul) {
                    result.add(Token(TokenType.OP, "*"))
                }
            }
            result.add(curr)
        }
        return result
    }

    private fun isFunctionName(name: String): Boolean {
        return name.lowercase() in setOf(
            "sin", "cos", "tan", "asin", "acos", "atan",
            "csc", "sec", "cot",
            "sinh", "cosh", "tanh", "asinh", "acosh", "atanh",
            "log", "ln", "log2", "exp", "sqrt", "cbrt", "root",
            "abs", "floor", "ceil", "round", "fact", "npr", "ncr", "gcd", "lcm"
        )
    }

    private class Parser(
        private val tokens: List<Token>,
        private val angleUnit: AngleUnit,
        private val ans: Double,
        private val memory: Double,
        private val variables: Map<String, Double>
    ) {
        private var pos = 0

        fun isAtEnd(): Boolean = pos >= tokens.size
        fun peek(): Token = tokens[pos]
        private fun consume(): Token = tokens[pos++]

        fun parseExpression(): Double {
            var left = parseTerm()
            while (!isAtEnd() && peek().type == TokenType.OP && (peek().raw == "+" || peek().raw == "-")) {
                val op = consume().raw
                val right = parseTerm()
                left = if (op == "+") left + right else left - right
            }
            return left
        }

        private fun parseTerm(): Double {
            var left = parseUnary()
            while (!isAtEnd() && peek().type == TokenType.OP &&
                (peek().raw == "*" || peek().raw == "/" || peek().raw == "mod")
            ) {
                val op = consume().raw
                val right = parseUnary()
                left = when (op) {
                    "*" -> left * right
                    "/" -> {
                        if (right == 0.0) throw ArithmeticException("Division by zero")
                        left / right
                    }
                    "mod" -> {
                        if (right == 0.0) throw ArithmeticException("Modulo by zero")
                        left % right
                    }
                    else -> left
                }
            }
            return left
        }

        private fun parseUnary(): Double {
            if (!isAtEnd() && peek().type == TokenType.OP && (peek().raw == "+" || peek().raw == "-")) {
                val op = consume().raw
                val operand = parseUnary()
                return if (op == "-") -operand else operand
            }
            return parsePower()
        }

        private fun parsePower(): Double {
            val base = parsePostfix()
            if (!isAtEnd() && peek().type == TokenType.OP && peek().raw == "^") {
                consume()
                val exponent = parseUnary()
                return base.pow(exponent)
            }
            return base
        }

        private fun parsePostfix(): Double {
            var value = parsePrimary()
            while (!isAtEnd() && (peek().type == TokenType.FACTORIAL || peek().type == TokenType.PERCENT)) {
                val tok = consume()
                value = when (tok.type) {
                    TokenType.FACTORIAL -> factorial(value)
                    TokenType.PERCENT -> value / 100.0
                    else -> value
                }
            }
            return value
        }

        private fun parsePrimary(): Double {
            if (isAtEnd()) throw IllegalArgumentException("Unexpected end of expression")
            val tok = consume()
            return when (tok.type) {
                TokenType.NUMBER -> tok.raw.toDoubleOrNull()
                    ?: throw IllegalArgumentException("Invalid number '${tok.raw}'")
                TokenType.LPAREN -> {
                    val value = parseExpression()
                    if (isAtEnd() || peek().type != TokenType.RPAREN) {
                        throw IllegalArgumentException("Missing closing parenthesis ')'")
                    }
                    consume()
                    value
                }
                TokenType.IDENT -> {
                    val name = tok.raw
                    if (!isAtEnd() && peek().type == TokenType.LPAREN) {
                        consume() // '('
                        val args = mutableListOf<Double>()
                        if (!isAtEnd() && peek().type != TokenType.RPAREN) {
                            args.add(parseExpression())
                            while (!isAtEnd() && peek().type == TokenType.COMMA) {
                                consume()
                                args.add(parseExpression())
                            }
                        }
                        if (isAtEnd() || peek().type != TokenType.RPAREN) {
                            throw IllegalArgumentException("Missing ')' after $name(")
                        }
                        consume()
                        evalFunction(name, args)
                    } else if (isFunctionName(name) && !isAtEnd()) {
                        // Support √9 or sin 30 without parens
                        val arg = parseUnary()
                        evalFunction(name, listOf(arg))
                    } else {
                        resolveVariableOrConstant(name)
                    }
                }
                else -> throw IllegalArgumentException("Unexpected '${tok.raw}'")
            }
        }

        private fun resolveVariableOrConstant(name: String): Double {
            variables[name]?.let { return it }
            variables[name.lowercase()]?.let { return it }
            return when (name.lowercase()) {
                "pi" -> Math.PI
                "e" -> Math.E
                "ans" -> ans
                "m", "mem" -> memory
                else -> scientificConstants.firstOrNull {
                    it.symbol.equals(name, ignoreCase = false)
                }?.value ?: throw IllegalArgumentException("Unknown symbol '$name'")
            }
        }

        private fun toRad(x: Double): Double = if (angleUnit == AngleUnit.DEG) Math.toRadians(x) else x
        private fun fromRad(x: Double): Double = if (angleUnit == AngleUnit.DEG) Math.toDegrees(x) else x

        private fun evalFunction(name: String, args: List<Double>): Double {
            fun require1(): Double {
                if (args.size != 1) throw IllegalArgumentException("$name expects 1 argument")
                return args[0]
            }
            fun require2(): Pair<Double, Double> {
                if (args.size != 2) throw IllegalArgumentException("$name expects 2 arguments")
                return args[0] to args[1]
            }
            return when (name.lowercase()) {
                "sin" -> sin(toRad(require1()))
                "cos" -> cos(toRad(require1()))
                "tan" -> {
                    val rad = toRad(require1())
                    if (abs(cos(rad)) < 1e-15) throw ArithmeticException("tan is undefined at 90° + k·180°")
                    tan(rad)
                }
                "csc" -> {
                    val s = sin(toRad(require1()))
                    if (abs(s) < 1e-15) throw ArithmeticException("csc is undefined")
                    1.0 / s
                }
                "sec" -> {
                    val c = cos(toRad(require1()))
                    if (abs(c) < 1e-15) throw ArithmeticException("sec is undefined")
                    1.0 / c
                }
                "cot" -> {
                    val t = tan(toRad(require1()))
                    if (abs(t) < 1e-15) throw ArithmeticException("cot is undefined")
                    1.0 / t
                }
                "asin" -> {
                    val v = require1()
                    if (v < -1.0 || v > 1.0) throw ArithmeticException("asin domain is [-1, 1]")
                    fromRad(asin(v))
                }
                "acos" -> {
                    val v = require1()
                    if (v < -1.0 || v > 1.0) throw ArithmeticException("acos domain is [-1, 1]")
                    fromRad(acos(v))
                }
                "atan" -> fromRad(atan(require1()))
                "sinh" -> sinh(require1())
                "cosh" -> cosh(require1())
                "tanh" -> tanh(require1())
                "asinh" -> asinh(require1())
                "acosh" -> {
                    val v = require1()
                    if (v < 1.0) throw ArithmeticException("acosh domain is [1, ∞)")
                    acosh(v)
                }
                "atanh" -> {
                    val v = require1()
                    if (v <= -1.0 || v >= 1.0) throw ArithmeticException("atanh domain is (-1, 1)")
                    atanh(v)
                }
                "log" -> {
                    val v = require1()
                    if (v <= 0.0) throw ArithmeticException("log domain is (0, ∞)")
                    log10(v)
                }
                "ln" -> {
                    val v = require1()
                    if (v <= 0.0) throw ArithmeticException("ln domain is (0, ∞)")
                    ln(v)
                }
                "log2" -> {
                    val v = require1()
                    if (v <= 0.0) throw ArithmeticException("log2 domain is (0, ∞)")
                    log2(v)
                }
                "exp" -> exp(require1())
                "sqrt" -> {
                    val v = require1()
                    if (v < 0.0) throw ArithmeticException("Square root of negative number is imaginary")
                    sqrt(v)
                }
                "cbrt" -> cbrt(require1())
                "root" -> {
                    val (n, x) = require2()
                    if (n == 0.0) throw ArithmeticException("0th root is undefined")
                    if (x < 0 && n % 2 == 0.0) throw ArithmeticException("Even root of negative number")
                    if (x < 0) -(-x).pow(1.0 / n) else x.pow(1.0 / n)
                }
                "abs" -> abs(require1())
                "floor" -> floor(require1())
                "ceil" -> ceil(require1())
                "round" -> round(require1())
                "fact" -> factorial(require1())
                "npr" -> {
                    val (n, r) = require2()
                    permutation(n.roundToLong(), r.roundToLong()).toDouble()
                }
                "ncr" -> {
                    val (n, r) = require2()
                    combination(n.roundToLong(), r.roundToLong()).toDouble()
                }
                "gcd" -> {
                    val (a, b) = require2()
                    gcd(abs(a.roundToLong()), abs(b.roundToLong())).toDouble()
                }
                "lcm" -> {
                    val (a, b) = require2()
                    lcm(abs(a.roundToLong()), abs(b.roundToLong())).toDouble()
                }
                else -> throw IllegalArgumentException("Unknown function '$name'")
            }
        }
    }

    fun factorial(v: Double): Double {
        if (v < 0 || v != floor(v)) {
            throw ArithmeticException("Factorial requires a non-negative integer")
        }
        val n = v.toInt()
        if (n > 170) throw ArithmeticException("Factorial overflow (max 170!)")
        var acc = 1.0
        for (i in 2..n) acc *= i
        return acc
    }

    fun permutation(n: Long, r: Long): Long {
        if (n < 0 || r < 0 || r > n) throw ArithmeticException("Requires 0 ≤ r ≤ n")
        var res = 1L
        for (i in 0 until r) {
            res = Math.multiplyExact(res, n - i)
        }
        return res
    }

    fun combination(n: Long, r: Long): Long {
        if (n < 0 || r < 0 || r > n) throw ArithmeticException("Requires 0 ≤ r ≤ n")
        val k = min(r, n - r)
        var res = 1L
        for (i in 1..k) {
            res = res * (n - k + i) / i
        }
        return res
    }

    fun gcd(a: Long, b: Long): Long {
        var x = abs(a)
        var y = abs(b)
        while (y != 0L) {
            val t = x % y
            x = y
            y = t
        }
        return x
    }

    fun lcm(a: Long, b: Long): Long {
        if (a == 0L || b == 0L) return 0L
        return abs(a / gcd(a, b) * b)
    }

    fun formatResult(value: Double, precision: Int = 8): String {
        if (value.isNaN()) return "NaN"
        if (value.isInfinite()) return if (value > 0) "∞" else "-∞"
        val clean = if (abs(value) < 1e-14) 0.0 else value
        if (clean == 0.0) return "0"

        val absVal = abs(clean)
        val p = precision.coerceIn(2, 12)
        return if (absVal >= 1e12 || absVal < 1e-6) {
            val bd = BigDecimal(clean, MathContext(p, RoundingMode.HALF_UP)).stripTrailingZeros()
            bd.toString()
        } else {
            val bd = BigDecimal.valueOf(clean)
                .setScale(p, RoundingMode.HALF_UP)
                .stripTrailingZeros()
            val plain = bd.toPlainString()
            if (plain == "-0") "0" else plain
        }
    }

    fun toScientificNotation(value: Double, sigFigs: Int = 5): String {
        if (value == 0.0) return "0 × 10⁰"
        val bd = BigDecimal(value, MathContext(sigFigs.coerceIn(1, 12), RoundingMode.HALF_UP))
        val sci = String.format("%.${(sigFigs - 1).coerceAtLeast(0)}E", bd.toDouble())
        return sci.replace("E", " × 10^")
    }

    fun roundToSignificantFigures(value: Double, sigFigs: Int): String {
        if (value == 0.0) return "0"
        val bd = BigDecimal(value, MathContext(sigFigs.coerceIn(1, 12), RoundingMode.HALF_UP))
        return bd.stripTrailingZeros().toPlainString()
    }

    fun decimalToFraction(value: Double, maxDenom: Long = 10_000L): FractionValue {
        if (value.isNaN() || value.isInfinite()) {
            return FractionValue(1, 0, 0, 0, 1)
        }
        val sign = if (value < 0) -1 else 1
        val x = abs(value)
        val wholePart = floor(x).toLong()
        val frac = x - wholePart
        if (frac < 1e-10) {
            return FractionValue(sign, wholePart, 0, wholePart, 1)
        }
        var h1 = 1L
        var h2 = 0L
        var k1 = 0L
        var k2 = 1L
        var b = frac
        for (iter in 0..32) {
            val a = floor(b).toLong()
            val auxH = h1
            h1 = a * h1 + h2
            h2 = auxH
            val auxK = k1
            k1 = a * k1 + k2
            k2 = auxK
            if (k1 > maxDenom) {
                h1 = h2
                k1 = k2
                break
            }
            val rem = b - a
            if (rem < 1e-11) break
            b = 1.0 / rem
        }
        val g = gcd(h1, k1).coerceAtLeast(1L)
        val pNum = h1 / g
        val den = k1 / g
        val impNum = wholePart * den + pNum
        return FractionValue(sign, wholePart, pNum, impNum, den)
    }

    fun operateFractions(
        w1: Long, n1: Long, d1: Long,
        op: String,
        w2: Long, n2: Long, d2: Long
    ): Result<Pair<FractionValue, List<SolutionStep>>> {
        if (d1 == 0L || d2 == 0L) {
            return Result.failure(ArithmeticException("Denominator cannot be zero"))
        }
        val imp1 = (if (w1 < 0 || n1 < 0) -1 else 1) * (abs(w1) * abs(d1) + abs(n1))
        val den1 = abs(d1)
        val imp2 = (if (w2 < 0 || n2 < 0) -1 else 1) * (abs(w2) * abs(d2) + abs(n2))
        val den2 = abs(d2)

        val steps = mutableListOf<SolutionStep>()
        steps.add(
            SolutionStep(
                "Convert to Improper Fractions",
                "($imp1/$den1) $op ($imp2/$den2)",
                "Multiply whole part by denominator and add numerator."
            )
        )

        var resNum: Long
        var resDen: Long
        when (op) {
            "+" -> {
                val common = lcm(den1, den2)
                val m1 = common / den1
                val m2 = common / den2
                resNum = imp1 * m1 + imp2 * m2
                resDen = common
                steps.add(
                    SolutionStep(
                        "Find Common Denominator (LCM = $common)",
                        "${imp1 * m1}/$common + ${imp2 * m2}/$common = $resNum/$resDen",
                        "Align both fractions to LCM($den1, $den2) = $common and add numerators."
                    )
                )
            }
            "-" -> {
                val common = lcm(den1, den2)
                val m1 = common / den1
                val m2 = common / den2
                resNum = imp1 * m1 - imp2 * m2
                resDen = common
                steps.add(
                    SolutionStep(
                        "Find Common Denominator (LCM = $common)",
                        "${imp1 * m1}/$common - ${imp2 * m2}/$common = $resNum/$resDen",
                        "Align both fractions to LCM($den1, $den2) = $common and subtract numerators."
                    )
                )
            }
            "×", "*" -> {
                resNum = imp1 * imp2
                resDen = den1 * den2
                steps.add(
                    SolutionStep(
                        "Multiply Numerators & Denominators",
                        "($imp1 × $imp2) / ($den1 × $den2) = $resNum/$resDen",
                        "Multiply top-by-top and bottom-by-bottom."
                    )
                )
            }
            "÷", "/" -> {
                if (imp2 == 0L) return Result.failure(ArithmeticException("Cannot divide by zero fraction"))
                resNum = imp1 * den2
                resDen = den1 * imp2
                if (resDen < 0) {
                    resNum = -resNum
                    resDen = -resDen
                }
                steps.add(
                    SolutionStep(
                        "Multiply by Reciprocal",
                        "($imp1/$den1) × ($den2/$imp2) = $resNum/$resDen",
                        "Invert the second fraction and multiply."
                    )
                )
            }
            else -> return Result.failure(IllegalArgumentException("Unknown fraction operator $op"))
        }

        val g = gcd(abs(resNum), abs(resDen)).coerceAtLeast(1L)
        val simpNum = resNum / g
        val simpDen = resDen / g
        val sign = if (simpNum < 0) -1 else 1
        val absN = abs(simpNum)
        val whole = absN / simpDen
        val proper = absN % simpDen
        val fracResult = FractionValue(sign, whole, proper, absN, simpDen)
        steps.add(
            SolutionStep(
                "Simplify by GCD($resNum, $resDen) = $g",
                "Improper: ${fracResult.formatImproper()} | Mixed: ${fracResult.formatMixed()}",
                "Divide numerator and denominator by $g to reduce to lowest terms."
            )
        )
        return Result.success(fracResult to steps)
    }

    fun analyzeNumber(n: Long): NumberAnalysis {
        val absN = abs(n)
        val isPrime = if (absN < 2L) false else {
            var prime = true
            var d = 2L
            while (d * d <= absN) {
                if (absN % d == 0L) {
                    prime = false
                    break
                }
                d++
            }
            prime
        }

        val factors = mutableListOf<Long>()
        if (absN > 0 && absN <= 1_000_000L) {
            var d = 1L
            while (d * d <= absN) {
                if (absN % d == 0L) {
                    factors.add(d)
                    if (d != absN / d) factors.add(absN / d)
                }
                d++
            }
            factors.sort()
        }

        val primeFactorText = if (absN < 2L) {
            "N/A"
        } else {
            var temp = absN
            val parts = mutableListOf<String>()
            var d = 2L
            while (d * d <= temp) {
                var count = 0
                while (temp % d == 0L) {
                    count++
                    temp /= d
                }
                if (count > 0) parts.add(if (count == 1) "$d" else "$d^$count")
                d++
            }
            if (temp > 1L) parts.add("$temp")
            parts.joinToString(" × ")
        }

        val multiples = (1L..8L).map { n * it }
        return NumberAnalysis(
            number = n,
            isPrime = isPrime && n > 1,
            primeFactors = primeFactorText,
            factors = factors,
            multiples = multiples,
            binary = java.lang.Long.toBinaryString(n),
            octal = java.lang.Long.toOctalString(n),
            hex = java.lang.Long.toHexString(n).uppercase(),
            square = formatResult(n.toDouble().pow(2), 10),
            cube = formatResult(n.toDouble().pow(3), 10),
            sqrt = if (n >= 0) formatResult(sqrt(n.toDouble()), 8) else "${formatResult(sqrt(-n.toDouble()), 6)}i",
            cbrt = formatResult(cbrt(n.toDouble()), 8),
            reciprocal = if (n != 0L) formatResult(1.0 / n.toDouble(), 8) else "Undefined"
        )
    }
}
