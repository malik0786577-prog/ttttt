package com.example.engine

import kotlin.math.*

data class ResistorBandColor(
    val name: String,
    val digit: Int?,
    val multiplier: Double?,
    val tolerancePct: Double?,
    val colorArgb: Long
)

object ElectricalEngineeringEngine {

    val resistorColors = listOf(
        ResistorBandColor("Black", 0, 1.0, null, 0xFF1E293B),
        ResistorBandColor("Brown", 1, 10.0, 1.0, 0xFF78350F),
        ResistorBandColor("Red", 2, 100.0, 2.0, 0xFFDC2626),
        ResistorBandColor("Orange", 3, 1_000.0, null, 0xFFF97316),
        ResistorBandColor("Yellow", 4, 10_000.0, null, 0xFFEAB308),
        ResistorBandColor("Green", 5, 100_000.0, 0.5, 0xFF16A34A),
        ResistorBandColor("Blue", 6, 1_000_000.0, 0.25, 0xFF2563EB),
        ResistorBandColor("Violet", 7, 10_000_000.0, 0.1, 0xFF7C3AED),
        ResistorBandColor("Grey", 8, 100_000_000.0, 0.05, 0xFF64748B),
        ResistorBandColor("White", 9, 1_000_000_000.0, null, 0xFFF8FAFC),
        ResistorBandColor("Gold", null, 0.1, 5.0, 0xFFD97706),
        ResistorBandColor("Silver", null, 0.01, 10.0, 0xFF94A3B8)
    )

    val calculators = listOf(
        StemCalculatorSpec(
            id = "dae_divider",
            domain = "Fundamentals",
            title = "Ohm's Law, Voltage & Current Divider",
            formula = "V_out = V_in·R₂/(R₁+R₂),  I₁ = I_total·R₂/(R₁+R₂)",
            description = "Essential DAE circuit divider and DC power analysis.",
            urduDescription = "وولٹیج اور کرنٹ ڈیوائیڈر اور ڈی سی پاور کا حساب۔",
            fields = listOf(
                StemFieldSpec("Vin", "Source Voltage (V_in)", "V", "12"),
                StemFieldSpec("R1", "Resistor R₁", "Ω", "1000"),
                StemFieldSpec("R2", "Resistor R₂", "Ω", "2000"),
                StemFieldSpec("Itot", "Total Current (I_total)", "A", "0.5")
            )
        ),
        StemCalculatorSpec(
            id = "dae_ac_rms",
            domain = "AC & DC",
            title = "AC RMS, Peak, Frequency & Power Triangle",
            formula = "V_rms = V_p/√2,  ω = 2πf,  S = V·I,  P = S·cosφ,  Q = S·sinφ",
            description = "Single-phase AC waveform parameters and Real/Reactive/Apparent power.",
            urduDescription = "اے سی وولٹیج، فریکونسی، پاور فیکٹر اور پاور ٹرائی اینگل۔",
            fields = listOf(
                StemFieldSpec("Vp", "Peak Voltage (V_p)", "V", "311.12"),
                StemFieldSpec("Irms", "RMS Current (I_rms)", "A", "10"),
                StemFieldSpec("f", "Frequency (f)", "Hz", "50"),
                StemFieldSpec("pf", "Power Factor (cos φ)", "-", "0.85")
            )
        ),
        StemCalculatorSpec(
            id = "dae_three_phase",
            domain = "AC & DC",
            title = "Three-Phase Star (Y) & Delta (Δ) Power",
            formula = "Star: V_L = √3·V_ph | Delta: I_L = √3·I_ph | P = √3·V_L·I_L·cosφ",
            description = "3-phase line/phase conversions and real, reactive, apparent power.",
            urduDescription = "تھری فیز سٹار اور ڈیلٹا سسٹم کی طاقت اور وولٹیج۔",
            fields = listOf(
                StemFieldSpec("VL", "Line Voltage (V_L)", "V", "400"),
                StemFieldSpec("IL", "Line Current (I_L)", "A", "25"),
                StemFieldSpec("pf", "Power Factor (cos φ)", "-", "0.88")
            )
        ),
        StemCalculatorSpec(
            id = "dae_transformer",
            domain = "Machines",
            title = "Transformer Turns Ratio & Efficiency",
            formula = "V₁/V₂ = N₁/N₂ = I₂/I₁,  η = P_out / (P_out + P_core + P_cu)",
            description = "Step-up/step-down turns ratio, currents, and machine efficiency.",
            urduDescription = "ٹرانسفارمر ٹرنز ریشو، کرنٹ اور کارکردگی کا حساب۔",
            fields = listOf(
                StemFieldSpec("V1", "Primary Voltage (V₁)", "V", "11000"),
                StemFieldSpec("N1", "Primary Turns (N₁)", "turns", "1000"),
                StemFieldSpec("N2", "Secondary Turns (N₂)", "turns", "40"),
                StemFieldSpec("I2", "Secondary Load Current (I₂)", "A", "50"),
                StemFieldSpec("Pcore", "Core Loss (P_i)", "W", "180"),
                StemFieldSpec("Pcu", "Copper Loss (P_cu)", "W", "320")
            )
        ),
        StemCalculatorSpec(
            id = "dae_motor",
            domain = "Machines",
            title = "AC Motor Speed, Slip & Torque",
            formula = "N_s = 120f / P,  %Slip = (N_s - N_r)/N_s × 100,  T = 9.55·P / N_r",
            description = "Induction motor synchronous speed, rotor slip, and shaft torque.",
            urduDescription = "اے سی موٹر کی رفتار، سلپ اور ٹارک معلوم کریں۔",
            fields = listOf(
                StemFieldSpec("f", "Supply Frequency (f)", "Hz", "50"),
                StemFieldSpec("P", "Number of Poles (P)", "-", "4"),
                StemFieldSpec("Nr", "Rotor Speed (N_r)", "RPM", "1440"),
                StemFieldSpec("PowerW", "Shaft Power (P_out)", "W", "3730")
            )
        ),
        StemCalculatorSpec(
            id = "dae_rlc",
            domain = "Electronics",
            title = "RLC Reactance, Impedance & Resonance",
            formula = "X_L = 2πfL,  X_C = 1/(2πfC),  Z = √(R²+(X_L-X_C)²),  f_r = 1/(2π√LC)",
            description = "AC inductive/capacitive reactance, impedance, phase angle, and resonance.",
            urduDescription = "انڈکٹو اور کیپیسٹو ری ایکٹینس، امپیڈنس اور ریزونینس۔",
            fields = listOf(
                StemFieldSpec("R", "Resistance (R)", "Ω", "50"),
                StemFieldSpec("L_mH", "Inductance (L)", "mH", "100"),
                StemFieldSpec("C_uF", "Capacitance (C)", "µF", "47"),
                StemFieldSpec("f", "Frequency (f)", "Hz", "50")
            )
        ),
        StemCalculatorSpec(
            id = "dae_bjt",
            domain = "Electronics",
            title = "BJT Transistor & Diode Bias",
            formula = "I_C = β·I_B,  I_E = I_B + I_C,  α = β / (β + 1)",
            description = "Bipolar Junction Transistor currents, current gains α & β, and LED/diode resistor.",
            urduDescription = "ٹرانزسٹر کے کرنٹ اور گین (α, β) معلوم کریں۔",
            fields = listOf(
                StemFieldSpec("beta", "Current Gain (β / h_FE)", "-", "120"),
                StemFieldSpec("Ib_uA", "Base Current (I_B)", "µA", "50"),
                StemFieldSpec("Vcc", "Supply Voltage (V_CC)", "V", "12"),
                StemFieldSpec("Vf", "Diode/LED Drop (V_f)", "V", "2.0")
            )
        ),
        StemCalculatorSpec(
            id = "dae_wire_bill",
            domain = "Technical Tools",
            title = "Wire Resistance & Electricity Bill Estimator",
            formula = "R = ρ·L / A,  kWh = (W × hrs × days) / 1000",
            description = "Copper/Aluminum cable resistance, voltage drop, and monthly electricity bill.",
            urduDescription = "تار کی مزاحمت اور ماہانہ بجلی کے بل کا تخمینہ۔",
            fields = listOf(
                StemFieldSpec("L", "Cable Length (L)", "m", "50"),
                StemFieldSpec("A_mm2", "Cross-Section Area (A)", "mm²", "2.5"),
                StemFieldSpec("LoadW", "Total Load Power", "W", "1500"),
                StemFieldSpec("HoursDay", "Usage Hours / Day", "hrs", "6"),
                StemFieldSpec("Days", "Billing Days", "days", "30"),
                StemFieldSpec("Rate", "Unit Tariff Rate", "cost/kWh", "35")
            )
        )
    )

    fun decodeResistor4Band(b1: Int, b2: Int, multIdx: Int, tolIdx: Int): SolutionResult {
        val c1 = resistorColors[b1.coerceIn(0, 9)]
        val c2 = resistorColors[b2.coerceIn(0, 9)]
        val cm = resistorColors[multIdx.coerceIn(0, resistorColors.lastIndex)]
        val ct = resistorColors[tolIdx.coerceIn(0, resistorColors.lastIndex)]
        val sig = (c1.digit ?: 0) * 10 + (c2.digit ?: 0)
        val mult = cm.multiplier ?: 1.0
        val ohms = sig * mult
        val tol = ct.tolerancePct ?: 20.0
        val formatted = formatOhms(ohms)
        return SolutionResult(
            title = "4-Band Resistor Color Code",
            formulaUsed = "R = (Band₁ × 10 + Band₂) × Multiplier ± Tolerance%",
            exactAnswer = "$formatted ± $tol%",
            decimalAnswer = "Range: ${formatOhms(ohms * (1 - tol / 100.0))} to ${formatOhms(ohms * (1 + tol / 100.0))}",
            steps = listOf(
                SolutionStep("Significant Digits", "${c1.name}(${c1.digit}) & ${c2.name}(${c2.digit}) → $sig", "First two bands form base digits."),
                SolutionStep("Multiplier & Tolerance", "× ${cm.multiplier} (${cm.name}), ±$tol% (${ct.name})", "Result: $formatted ± $tol%.")
            )
        )
    }

    fun formatOhms(ohms: Double): String {
        val f = { v: Double -> MathExpressionEngine.formatResult(v, 4) }
        return when {
            ohms >= 1_000_000.0 -> "${f(ohms / 1_000_000.0)} MΩ"
            ohms >= 1_000.0 -> "${f(ohms / 1_000.0)} kΩ"
            else -> "${f(ohms)} Ω"
        }
    }

    fun compute(id: String, values: Map<String, Double>): Result<SolutionResult> {
        val f = { v: Double -> MathExpressionEngine.formatResult(v, 5) }
        return try {
            when (id) {
                "dae_divider" -> {
                    val vin = values["Vin"] ?: 0.0
                    val r1 = values["R1"] ?: 0.0
                    val r2 = values["R2"] ?: 0.0
                    val itot = values["Itot"] ?: 0.0
                    if (r1 + r2 == 0.0) return Result.failure(ArithmeticException("R₁ + R₂ cannot be zero"))
                    val vout = vin * r2 / (r1 + r2)
                    val i1 = itot * r2 / (r1 + r2)
                    val i2 = itot * r1 / (r1 + r2)
                    val pTotal = vin * vin / (r1 + r2)
                    Result.success(
                        SolutionResult(
                            title = "Voltage & Current Divider",
                            formulaUsed = "V_out = V_in·R₂/(R₁+R₂),  I₁ = I·R₂/(R₁+R₂)",
                            exactAnswer = "V_out = ${f(vout)} V",
                            decimalAnswer = "I₁ = ${f(i1)} A,  I₂ = ${f(i2)} A,  P_series = ${f(pTotal)} W",
                            steps = listOf(
                                SolutionStep("Voltage Divider", "V_out = ${f(vin)} × ${f(r2)} / ${f(r1 + r2)} = ${f(vout)} V", "Series voltage across R₂."),
                                SolutionStep("Current Divider", "I₁ = ${f(i1)} A,  I₂ = ${f(i2)} A", "Parallel branch currents.")
                            )
                        )
                    )
                }
                "dae_ac_rms" -> {
                    val vp = values["Vp"] ?: 0.0
                    val irms = values["Irms"] ?: 0.0
                    val freq = values["f"] ?: 50.0
                    val pf = (values["pf"] ?: 1.0).coerceIn(-1.0, 1.0)
                    val vrms = vp / sqrt(2.0)
                    val vpp = 2.0 * vp
                    val periodMs = if (freq > 0) 1000.0 / freq else 0.0
                    val omega = 2.0 * PI * freq
                    val s = vrms * irms
                    val p = s * pf
                    val q = s * sqrt(max(0.0, 1.0 - pf * pf))
                    Result.success(
                        SolutionResult(
                            title = "Single-Phase AC & Power Triangle",
                            formulaUsed = "V_rms = V_p/√2,  S = V_rms·I_rms,  P = S·cosφ,  Q = S·sinφ",
                            exactAnswer = "V_rms = ${f(vrms)} V | P = ${f(p)} W",
                            decimalAnswer = "S = ${f(s)} VA, Q = ${f(q)} VAR | T = ${f(periodMs)} ms, ω = ${f(omega)} rad/s",
                            steps = listOf(
                                SolutionStep("Waveform Parameters", "V_rms = ${f(vrms)} V, V_pp = ${f(vpp)} V, T = ${f(periodMs)} ms", "Sinusoidal RMS = 0.7071 × Peak."),
                                SolutionStep("AC Power Triangle", "Real P = ${f(p)} W, Reactive Q = ${f(q)} VAR, Apparent S = ${f(s)} VA", "S² = P² + Q².")
                            )
                        )
                    )
                }
                "dae_three_phase" -> {
                    val vl = values["VL"] ?: 0.0
                    val il = values["IL"] ?: 0.0
                    val pf = (values["pf"] ?: 0.85).coerceIn(0.0, 1.0)
                    val vphStar = vl / sqrt(3.0)
                    val iphDelta = il / sqrt(3.0)
                    val s = sqrt(3.0) * vl * il
                    val p = s * pf
                    val q = s * sqrt(max(0.0, 1.0 - pf * pf))
                    Result.success(
                        SolutionResult(
                            title = "Three-Phase Star & Delta System",
                            formulaUsed = "P = √3·V_L·I_L·cosφ,  Star V_ph = V_L/√3,  Delta I_ph = I_L/√3",
                            exactAnswer = "P = ${f(p / 1000.0)} kW (${f(p)} W)",
                            decimalAnswer = "S = ${f(s / 1000.0)} kVA, Q = ${f(q / 1000.0)} kVAR",
                            steps = listOf(
                                SolutionStep("Star (Y) vs Delta (Δ)", "Star V_ph = ${f(vphStar)} V (I_ph = I_L = ${f(il)} A)\nDelta I_ph = ${f(iphDelta)} A (V_ph = V_L = ${f(vl)} V)", "Line-to-phase relationships."),
                                SolutionStep("3-Phase Power", "P = ${f(p / 1000.0)} kW,  S = ${f(s / 1000.0)} kVA,  Q = ${f(q / 1000.0)} kVAR", "Balanced 3-phase load.")
                            )
                        )
                    )
                }
                "dae_transformer" -> {
                    val v1 = values["V1"] ?: 0.0
                    val n1 = values["N1"] ?: 1.0
                    val n2 = values["N2"] ?: 1.0
                    val i2 = values["I2"] ?: 0.0
                    val pCore = values["Pcore"] ?: 0.0
                    val pCu = values["Pcu"] ?: 0.0
                    if (n1 <= 0 || n2 <= 0) return Result.failure(ArithmeticException("Turns must be > 0"))
                    val ratio = n1 / n2
                    val v2 = v1 / ratio
                    val i1 = i2 / ratio
                    val pOut = v2 * i2
                    val pIn = pOut + pCore + pCu
                    val eff = if (pIn > 0) (pOut / pIn) * 100.0 else 0.0
                    Result.success(
                        SolutionResult(
                            title = "Transformer Analysis",
                            formulaUsed = "V₁/V₂ = N₁/N₂ = I₂/I₁,  η = P_out / (P_out + Losses) × 100",
                            exactAnswer = "V₂ = ${f(v2)} V,  I₁ = ${f(i1)} A,  η = ${f(eff)}%",
                            decimalAnswer = "Turns Ratio K = ${f(ratio)} | P_out = ${f(pOut / 1000.0)} kW",
                            steps = listOf(
                                SolutionStep("Turns Ratio & Voltage", "N₁/N₂ = ${f(ratio)} → V₂ = ${f(v2)} V, I₁ = ${f(i1)} A", if (ratio > 1) "Step-Down Transformer." else "Step-Up Transformer."),
                                SolutionStep("Efficiency", "P_out = ${f(pOut)} W, Losses = ${f(pCore + pCu)} W → η = ${f(eff)}%", "Accounts for iron/core and copper I²R losses.")
                            )
                        )
                    )
                }
                "dae_motor" -> {
                    val freq = values["f"] ?: 50.0
                    val poles = values["P"] ?: 4.0
                    val nr = values["Nr"] ?: 1440.0
                    val pOut = values["PowerW"] ?: 3730.0
                    if (poles <= 0 || nr <= 0) return Result.failure(ArithmeticException("Poles and rotor speed must be > 0"))
                    val ns = 120.0 * freq / poles
                    val slipPct = ((ns - nr) / ns) * 100.0
                    val torque = (pOut * 60.0) / (2.0 * PI * nr)
                    val hp = pOut / 745.7
                    Result.success(
                        SolutionResult(
                            title = "AC Induction Motor",
                            formulaUsed = "N_s = 120f/P,  s = (N_s - N_r)/N_s × 100%,  T = 60·P/(2πN_r)",
                            exactAnswer = "N_s = ${f(ns)} RPM,  Slip = ${f(slipPct)}%",
                            decimalAnswer = "Torque T = ${f(torque)} N·m | Rating ≈ ${f(hp)} HP",
                            steps = listOf(
                                SolutionStep("Synchronous Speed & Slip", "N_s = 120×${f(freq)}/${f(poles)} = ${f(ns)} RPM,  Slip = ${f(slipPct)}%", "Magnetic field rotation speed."),
                                SolutionStep("Shaft Torque", "T = ${f(torque)} N·m (${f(hp)} HP)", "1 HP = 745.7 W.")
                            )
                        )
                    )
                }
                "dae_rlc" -> {
                    val r = values["R"] ?: 0.0
                    val l = (values["L_mH"] ?: 0.0) * 1e-3
                    val c = (values["C_uF"] ?: 0.0) * 1e-6
                    val freq = values["f"] ?: 50.0
                    if (c <= 0 || freq <= 0) return Result.failure(ArithmeticException("Capacitance and frequency must be > 0"))
                    val xl = 2.0 * PI * freq * l
                    val xc = 1.0 / (2.0 * PI * freq * c)
                    val z = hypot(r, xl - xc)
                    val phaseDeg = Math.toDegrees(atan2(xl - xc, r))
                    val fr = if (l > 0) 1.0 / (2.0 * PI * sqrt(l * c)) else 0.0
                    Result.success(
                        SolutionResult(
                            title = "RLC Reactance & Impedance",
                            formulaUsed = "X_L = 2πfL,  X_C = 1/(2πfC),  Z = √(R² + (X_L - X_C)²)",
                            exactAnswer = "Z = ${f(z)} Ω ∠ ${f(phaseDeg)}°",
                            decimalAnswer = "X_L = ${f(xl)} Ω, X_C = ${f(xc)} Ω, f_r = ${f(fr)} Hz",
                            steps = listOf(
                                SolutionStep("Reactances", "X_L = ${f(xl)} Ω,  X_C = ${f(xc)} Ω", if (xl > xc) "Net Inductive circuit." else "Net Capacitive circuit."),
                                SolutionStep("Impedance & Resonance", "Z = ${f(z)} Ω,  θ = ${f(phaseDeg)}°,  f_r = ${f(fr)} Hz", "At resonance f_r, X_L = X_C and Z = R.")
                            )
                        )
                    )
                }
                "dae_bjt" -> {
                    val beta = values["beta"] ?: 100.0
                    val ib = (values["Ib_uA"] ?: 0.0) * 1e-6
                    val vcc = values["Vcc"] ?: 12.0
                    val vf = values["Vf"] ?: 2.0
                    val ic = beta * ib
                    val ie = ib + ic
                    val alpha = beta / (beta + 1.0)
                    val rLed = if (ic > 0) (vcc - vf) / ic else 0.0
                    Result.success(
                        SolutionResult(
                            title = "BJT Transistor & Diode Bias",
                            formulaUsed = "I_C = β·I_B,  I_E = I_B + I_C,  α = β/(β+1),  R = (V_CC - V_f)/I_C",
                            exactAnswer = "I_C = ${f(ic * 1000)} mA,  I_E = ${f(ie * 1000)} mA",
                            decimalAnswer = "α = ${f(alpha)} | Series Bias R = ${f(rLed)} Ω",
                            steps = listOf(
                                SolutionStep("BJT Currents", "I_C = ${f(ic * 1000)} mA,  I_E = ${f(ie * 1000)} mA,  α = ${f(alpha)}", "Active region current gain."),
                                SolutionStep("Series Limiting Resistor", "R = (${f(vcc)} - ${f(vf)}) / ${f(ic)} = ${f(rLed)} Ω", "Protects LED/diode at collector current I_C.")
                            )
                        )
                    )
                }
                "dae_wire_bill" -> {
                    val len = values["L"] ?: 0.0
                    val areaMm2 = values["A_mm2"] ?: 1.0
                    val loadW = values["LoadW"] ?: 0.0
                    val hrs = values["HoursDay"] ?: 0.0
                    val days = values["Days"] ?: 30.0
                    val rate = values["Rate"] ?: 0.0
                    if (areaMm2 <= 0) return Result.failure(ArithmeticException("Wire area must be > 0"))
                    val rhoCopper = 1.68e-8
                    val wireR = rhoCopper * len / (areaMm2 * 1e-6)
                    val kwhMonth = (loadW * hrs * days) / 1000.0
                    val bill = kwhMonth * rate
                    Result.success(
                        SolutionResult(
                            title = "Wire Resistance & Energy Bill",
                            formulaUsed = "R = ρ·L/A (Cu ρ = 1.68×10⁻⁸ Ω·m),  Units = (W·h·days)/1000",
                            exactAnswer = "Wire R = ${f(wireR)} Ω | Energy = ${f(kwhMonth)} kWh",
                            decimalAnswer = "Estimated Bill = ${f(bill)}",
                            steps = listOf(
                                SolutionStep("Copper Wire Resistance", "R = 1.68×10⁻⁸ × ${f(len)} / (${f(areaMm2)}×10⁻⁶) = ${f(wireR)} Ω", "DC resistance for ${f(areaMm2)} mm² copper conductor."),
                                SolutionStep("Monthly Consumption & Cost", "${f(kwhMonth)} kWh × ${f(rate)} = ${f(bill)}", "Based on ${f(hrs)} hrs/day for ${f(days)} days.")
                            )
                        )
                    )
                }
                else -> Result.failure(IllegalArgumentException("Unknown electrical module"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
