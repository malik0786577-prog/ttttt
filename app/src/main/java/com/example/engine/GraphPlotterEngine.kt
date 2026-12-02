package com.example.engine

import kotlin.math.abs

object GraphPlotterEngine {

    fun sampleFunction(
        expression: String,
        xMin: Double,
        xMax: Double,
        yMin: Double,
        yMax: Double,
        samples: Int = 360,
        angleUnit: AngleUnit = AngleUnit.RAD
    ): List<List<GraphPoint>> {
        if (expression.isBlank() || xMax <= xMin) return emptyList()
        val segments = mutableListOf<MutableList<GraphPoint>>()
        var currentSegment = mutableListOf<GraphPoint>()
        val step = (xMax - xMin) / samples
        val ySpan = (yMax - yMin).coerceAtLeast(1.0)
        var prevY: Double? = null

        for (i in 0..samples) {
            val x = xMin + i * step
            val res = MathExpressionEngine.evaluate(
                expression = expression,
                angleUnit = angleUnit,
                variables = mapOf("x" to x)
            )
            val y = res.getOrNull()
            if (y == null || y.isNaN() || y.isInfinite() || abs(y) > 1e6) {
                if (currentSegment.isNotEmpty()) {
                    segments.add(currentSegment)
                    currentSegment = mutableListOf()
                }
                prevY = null
            } else {
                // Break segment across vertical asymptotes (e.g., tan(x), 1/x)
                if (prevY != null && abs(y - prevY) > ySpan * 1.5 && ((y > 0 && prevY < 0) || (y < 0 && prevY > 0))) {
                    if (currentSegment.isNotEmpty()) {
                        segments.add(currentSegment)
                        currentSegment = mutableListOf()
                    }
                }
                currentSegment.add(GraphPoint(x, y))
                prevY = y
            }
        }
        if (currentSegment.isNotEmpty()) {
            segments.add(currentSegment)
        }
        return segments
    }

    fun generateTableOfValues(
        expression: String,
        startX: Double,
        endX: Double,
        step: Double,
        angleUnit: AngleUnit = AngleUnit.RAD
    ): List<Pair<Double, String>> {
        if (step <= 0.0 || endX < startX) return emptyList()
        val rows = mutableListOf<Pair<Double, String>>()
        var x = startX
        var count = 0
        while (x <= endX + 1e-9 && count < 60) {
            val res = MathExpressionEngine.evaluate(
                expression = expression,
                angleUnit = angleUnit,
                variables = mapOf("x" to x)
            )
            val yStr = res.fold(
                onSuccess = { MathExpressionEngine.formatResult(it, 5) },
                onFailure = { "Undefined" }
            )
            rows.add(x to yStr)
            x += step
            count++
        }
        return rows
    }
}
