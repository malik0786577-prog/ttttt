package com.example.engine

import kotlin.math.*

object ComplexNumberEngine {

    fun formatRect(z: ComplexValue, precision: Int = 6): String {
        val r = MathExpressionEngine.formatResult(z.real, precision)
        val iAbs = MathExpressionEngine.formatResult(abs(z.imag), precision)
        return when {
            abs(z.imag) < 1e-12 -> r
            abs(z.real) < 1e-12 -> if (z.imag < 0) "-${iAbs}i" else "${iAbs}i"
            z.imag < 0 -> "$r - ${iAbs}i"
            else -> "$r + ${iAbs}i"
        }
    }

    fun formatPolar(z: ComplexValue, angleUnit: AngleUnit, precision: Int = 6): String {
        val mag = MathExpressionEngine.formatResult(z.magnitude(), precision)
        val ang = if (angleUnit == AngleUnit.DEG) Math.toDegrees(z.angleRad()) else z.angleRad()
        val angStr = MathExpressionEngine.formatResult(ang, precision)
        val unitSym = if (angleUnit == AngleUnit.DEG) "°" else " rad"
        return "$mag ∠ $angStr$unitSym"
    }

    fun fromPolar(r: Double, theta: Double, angleUnit: AngleUnit): ComplexValue {
        val rad = if (angleUnit == AngleUnit.DEG) Math.toRadians(theta) else theta
        return ComplexValue(r * cos(rad), r * sin(rad))
    }

    fun operate(
        a: ComplexValue,
        b: ComplexValue,
        op: String,
        angleUnit: AngleUnit
    ): Result<SolutionResult> {
        return try {
            val res: ComplexValue
            val steps = mutableListOf<SolutionStep>()
            val formula: String
            when (op) {
                "+" -> {
                    formula = "(a + bi) + (c + di) = (a + c) + (b + d)i"
                    res = ComplexValue(a.real + b.real, a.imag + b.imag)
                    steps.add(SolutionStep("Add real & imaginary parts", "(${a.real} + ${b.real}) + (${a.imag} + ${b.imag})i", "Combine like terms separately."))
                }
                "-" -> {
                    formula = "(a + bi) - (c + di) = (a - c) + (b - d)i"
                    res = ComplexValue(a.real - b.real, a.imag - b.imag)
                    steps.add(SolutionStep("Subtract real & imaginary parts", "(${a.real} - ${b.real}) + (${a.imag} - ${b.imag})i", "Subtract corresponding components."))
                }
                "×", "*" -> {
                    formula = "(a + bi)(c + di) = (ac - bd) + (ad + bc)i"
                    val re = a.real * b.real - a.imag * b.imag
                    val im = a.real * b.imag + a.imag * b.real
                    res = ComplexValue(re, im)
                    steps.add(SolutionStep("Expand using i² = -1", "(${a.real}×${b.real} - ${a.imag}×${b.imag}) + (${a.real}×${b.imag} + ${a.imag}×${b.real})i", "Apply distributive FOIL multiplication."))
                }
                "÷", "/" -> {
                    val denom = b.real * b.real + b.imag * b.imag
                    if (denom == 0.0) return Result.failure(ArithmeticException("Cannot divide by 0 + 0i"))
                    formula = "(a + bi)/(c + di) = [(ac + bd) + (bc - ad)i] / (c² + d²)"
                    val re = (a.real * b.real + a.imag * b.imag) / denom
                    val im = (a.imag * b.real - a.real * b.imag) / denom
                    res = ComplexValue(re, im)
                    steps.add(SolutionStep("Multiply by conjugate of denominator", "c² + d² = $denom", "Multiply numerator and denominator by ${formatRect(b.conjugate())}."))
                }
                else -> return Result.failure(IllegalArgumentException("Unknown complex operator"))
            }
            Result.success(
                SolutionResult(
                    title = "Complex Number Calculation",
                    formulaUsed = formula,
                    exactAnswer = formatRect(res),
                    decimalAnswer = "Polar: ${formatPolar(res, angleUnit)}",
                    steps = steps,
                    note = "|z| = ${MathExpressionEngine.formatResult(res.magnitude(), 6)}"
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
