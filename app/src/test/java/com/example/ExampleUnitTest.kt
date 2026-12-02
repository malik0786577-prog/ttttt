package com.example

import com.example.engine.AngleUnit
import com.example.engine.ChemistryEngine
import com.example.engine.ComplexNumberEngine
import com.example.engine.ComplexValue
import com.example.engine.ElectricalEngineeringEngine
import com.example.engine.GraphPlotterEngine
import com.example.engine.MathExpressionEngine
import com.example.engine.MathSolverEngine
import com.example.engine.PhysicsEngine
import com.example.engine.SymbolicCalculusEngine
import com.example.engine.UnitConverterEngine
import com.example.engine.AppLanguage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun basic_bodmas_and_percentage_are_accurate() {
        assertEquals(14.0, MathExpressionEngine.evaluate("2 + 3 * 4").getOrThrow(), 1e-9)
        assertEquals(20.0, MathExpressionEngine.evaluate("(2 + 3) * 4").getOrThrow(), 1e-9)
        assertEquals(30.0, MathExpressionEngine.evaluate("200 * 15%").getOrThrow(), 1e-9)
        assertEquals(2.0, MathExpressionEngine.evaluate("17 mod 5").getOrThrow(), 1e-9)
    }

    @Test
    fun scientific_trig_log_and_combinatorics() {
        assertEquals(0.5, MathExpressionEngine.evaluate("sin(30)", AngleUnit.DEG).getOrThrow(), 1e-9)
        assertEquals(-1.0, MathExpressionEngine.evaluate("cos(pi)", AngleUnit.RAD).getOrThrow(), 1e-9)
        assertEquals(3.0, MathExpressionEngine.evaluate("log(1000)").getOrThrow(), 1e-9)
        assertEquals(1.0, MathExpressionEngine.evaluate("ln(e)").getOrThrow(), 1e-9)
        assertEquals(120.0, MathExpressionEngine.evaluate("5!").getOrThrow(), 1e-9)
        assertEquals(120.0, MathExpressionEngine.evaluate("nCr(10, 3)").getOrThrow(), 1e-9)
        assertEquals(120L, MathExpressionEngine.gcd(360L, 480L))
        assertEquals(1440L, MathExpressionEngine.lcm(360L, 480L))
    }

    @Test
    fun fractions_and_complex_numbers() {
        val frac = MathExpressionEngine.decimalToFraction(0.625)
        assertEquals("5/8", frac.formatImproper())

        val opRes = MathExpressionEngine.operateFractions(1, 1, 2, "+", 0, 3, 4).getOrThrow().first
        assertEquals("2 1/4", opRes.formatMixed())

        val cRes = ComplexNumberEngine.operate(
            ComplexValue(3.0, 4.0),
            ComplexValue(1.0, -2.0),
            "×",
            AngleUnit.DEG
        ).getOrThrow()
        assertTrue(cRes.exactAnswer.contains("11") && cRes.exactAnswer.contains("2i"))
    }

    @Test
    fun solver_equations_calculus_and_matrices() {
        val quad = MathSolverEngine.solveQuadratic(1.0, -5.0, 6.0).getOrThrow()
        assertTrue(quad.decimalAnswer.contains("3") && quad.decimalAnswer.contains("2"))

        val sys = MathSolverEngine.solveSimultaneous2x2(2.0, 3.0, 13.0, 1.0, -2.0, -4.0).getOrThrow()
        assertTrue(sys.exactAnswer.contains("2") && sys.exactAnswer.contains("3"))

        val deriv = SymbolicCalculusEngine.differentiate("x^3 + sin(x)", 0.0).getOrThrow()
        assertTrue(deriv.decimalAnswer.contains("= 1"))

        val integral = SymbolicCalculusEngine.integrateDefinite("x^2", 0.0, 3.0).getOrThrow()
        assertTrue(integral.decimalAnswer.contains("9"))

        val limit = SymbolicCalculusEngine.evaluateLimit("(x^2 - 4)/(x - 2)", 2.0).getOrThrow()
        assertTrue(limit.decimalAnswer.contains("4"))

        val det = MathSolverEngine.solveMatrix2x2(listOf(4.0, 7.0, 2.0, 6.0), null, "DET").getOrThrow()
        assertEquals("10", det.exactAnswer)
    }

    @Test
    fun physics_chemistry_electrical_units_and_graph() {
        val phy = PhysicsEngine.compute("physics_electricity", mapOf("V" to 220.0, "R" to 44.0, "t" to 3600.0), AppLanguage.EN).getOrThrow()
        assertTrue(phy.exactAnswer.contains("5 A") && phy.exactAnswer.contains("1100 W"))

        val molar = ChemistryEngine.calculateMolarMass("H2SO4").getOrThrow()
        assertTrue(molar.exactAnswer.startsWith("98.07"))

        val balanced = ChemistryEngine.balanceEquation("Fe + O2 -> Fe2O3").getOrThrow()
        assertEquals("4Fe + 3O2 → 2Fe2O3", balanced.exactAnswer)

        val ph = ChemistryEngine.calculatePh(0.001).getOrThrow()
        assertTrue(ph.exactAnswer.contains("pH = 3"))

        val resCode = ElectricalEngineeringEngine.decodeResistor4Band(1, 0, 2, 10)
        assertTrue(resCode.exactAnswer.contains("1 kΩ") && resCode.exactAnswer.contains("5.0%"))

        val tempCat = UnitConverterEngine.categories.first { it.id == "temperature" }
        val degC = tempCat.units.first { it.id == "C" }
        val degF = tempCat.units.first { it.id == "F" }
        assertEquals(212.0, UnitConverterEngine.convert(tempCat, 100.0, degC, degF), 1e-6)

        val graphSegments = GraphPlotterEngine.sampleFunction("x^2 - 4", -5.0, 5.0, -10.0, 10.0)
        assertTrue(graphSegments.isNotEmpty() && graphSegments.first().size > 100)
    }
}
