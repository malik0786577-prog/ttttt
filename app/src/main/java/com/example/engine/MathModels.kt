package com.example.engine

enum class AngleUnit(val label: String) {
    DEG("DEG"),
    RAD("RAD")
}

enum class AppLanguage(val label: String, val nativeLabel: String) {
    EN("English", "English"),
    UR("Urdu", "اردو")
}

data class SolutionStep(
    val title: String,
    val expression: String,
    val explanation: String
)

data class SolutionResult(
    val title: String,
    val formulaUsed: String,
    val exactAnswer: String,
    val decimalAnswer: String,
    val steps: List<SolutionStep>,
    val note: String = ""
)

data class FractionValue(
    val sign: Int,
    val whole: Long,
    val properNum: Long,
    val improperNum: Long,
    val denominator: Long
) {
    fun formatImproper(): String {
        val prefix = if (sign < 0) "-" else ""
        return if (denominator == 1L) "$prefix$improperNum" else "$prefix$improperNum/$denominator"
    }

    fun formatMixed(): String {
        val prefix = if (sign < 0) "-" else ""
        return when {
            denominator == 1L -> "$prefix$improperNum"
            whole == 0L -> "$prefix$properNum/$denominator"
            properNum == 0L -> "$prefix$whole"
            else -> "$prefix$whole $properNum/$denominator"
        }
    }
}

data class NumberAnalysis(
    val number: Long,
    val isPrime: Boolean,
    val primeFactors: String,
    val factors: List<Long>,
    val multiples: List<Long>,
    val binary: String,
    val octal: String,
    val hex: String,
    val square: String,
    val cube: String,
    val sqrt: String,
    val cbrt: String,
    val reciprocal: String
)

data class ComplexValue(
    val real: Double,
    val imag: Double
) {
    fun magnitude(): Double = kotlin.math.hypot(real, imag)
    fun angleRad(): Double = kotlin.math.atan2(imag, real)
    fun conjugate(): ComplexValue = ComplexValue(real, -imag)
}

data class GraphFunction(
    val id: Int,
    val expression: String,
    val colorIndex: Int,
    val visible: Boolean = true
)

data class GraphPoint(
    val x: Double,
    val y: Double
)
