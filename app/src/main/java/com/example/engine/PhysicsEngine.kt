package com.example.engine

import kotlin.math.*

data class StemFieldSpec(
    val key: String,
    val label: String,
    val unit: String,
    val defaultValue: String
)

data class StemCalculatorSpec(
    val id: String,
    val domain: String,
    val title: String,
    val formula: String,
    val description: String,
    val urduDescription: String,
    val fields: List<StemFieldSpec>
)

object PhysicsEngine {

    val calculators = listOf(
        StemCalculatorSpec(
            id = "kinematics_speed",
            domain = "Mechanics",
            title = "Speed, Velocity & Acceleration",
            formula = "v = u + at,  s = ut + ½at²",
            description = "Calculate final velocity and displacement under uniform acceleration.",
            urduDescription = "یکساں اسراع کے تحت حتمی رفتار اور فاصلہ معلوم کریں۔",
            fields = listOf(
                StemFieldSpec("u", "Initial Velocity (u)", "m/s", "0"),
                StemFieldSpec("a", "Acceleration (a)", "m/s²", "9.81"),
                StemFieldSpec("t", "Time (t)", "s", "5")
            )
        ),
        StemCalculatorSpec(
            id = "force_work_energy",
            domain = "Mechanics",
            title = "Force, Work, KE & Power",
            formula = "F = ma,  W = Fd·cosθ,  KE = ½mv²,  P = W/t",
            description = "Compute Newtonian force, mechanical work, kinetic energy, and power.",
            urduDescription = "نیوٹن کے قانون کے تحت قوت، کام، حرکی توانائی اور طاقت معلوم کریں۔",
            fields = listOf(
                StemFieldSpec("m", "Mass (m)", "kg", "10"),
                StemFieldSpec("a", "Acceleration (a)", "m/s²", "2.5"),
                StemFieldSpec("d", "Displacement (d)", "m", "15"),
                StemFieldSpec("v", "Velocity (v)", "m/s", "8"),
                StemFieldSpec("t", "Time (t)", "s", "4")
            )
        ),
        StemCalculatorSpec(
            id = "gravity_momentum",
            domain = "Mechanics",
            title = "Gravitation, Momentum & Pressure",
            formula = "F = Gm₁m₂/r²,  p = mv,  P = F/A,  ρ = m/V",
            description = "Universal gravitation, linear momentum, pressure, and density.",
            urduDescription = "کشش ثقل، مومینٹم، دباؤ اور کثافت کا حساب۔",
            fields = listOf(
                StemFieldSpec("m1", "Mass 1 (m₁)", "kg", "5.972e24"),
                StemFieldSpec("m2", "Mass 2 (m₂)", "kg", "70"),
                StemFieldSpec("r", "Distance (r)", "m", "6.371e6"),
                StemFieldSpec("area", "Surface Area (A)", "m²", "0.5")
            )
        ),
        StemCalculatorSpec(
            id = "friction_impulse",
            domain = "Mechanics",
            title = "Friction & Impulse",
            formula = "f = μ·m·g,  J = F·Δt",
            description = "Kinetic/static friction force and mechanical impulse.",
            urduDescription = "رگڑ کی قوت اور امپلس معلوم کریں۔",
            fields = listOf(
                StemFieldSpec("mu", "Friction Coefficient (μ)", "-", "0.35"),
                StemFieldSpec("m", "Mass (m)", "kg", "25"),
                StemFieldSpec("F", "Applied Force (F)", "N", "150"),
                StemFieldSpec("dt", "Contact Time (Δt)", "s", "0.2")
            )
        ),
        StemCalculatorSpec(
            id = "physics_electricity",
            domain = "Electricity",
            title = "Ohm's Law, Power & Energy",
            formula = "V = I·R,  P = V·I,  E = P·t",
            description = "Calculate current, power dissipation, and electrical energy in Joules & kWh.",
            urduDescription = "اوہم کے قانون کے تحت کرنٹ، طاقت اور برقی توانائی معلوم کریں۔",
            fields = listOf(
                StemFieldSpec("V", "Voltage (V)", "V", "220"),
                StemFieldSpec("R", "Resistance (R)", "Ω", "44"),
                StemFieldSpec("t", "Time (t)", "s", "3600")
            )
        ),
        StemCalculatorSpec(
            id = "series_parallel_r",
            domain = "Electricity",
            title = "Series & Parallel Resistors",
            formula = "R_s = R₁ + R₂ + R₃,  1/R_p = 1/R₁ + 1/R₂ + 1/R₃",
            description = "Equivalent resistance in series and parallel circuits.",
            urduDescription = "سیریز اور متوازی سرکٹ میں مساوی مزاحمت معلوم کریں۔",
            fields = listOf(
                StemFieldSpec("R1", "Resistor R₁", "Ω", "100"),
                StemFieldSpec("R2", "Resistor R₂", "Ω", "220"),
                StemFieldSpec("R3", "Resistor R₃", "Ω", "330")
            )
        ),
        StemCalculatorSpec(
            id = "heat_thermo",
            domain = "Thermal & Waves",
            title = "Specific Heat & Thermal Expansion",
            formula = "Q = m·c·ΔT,  ΔL = α·L₀·ΔT",
            description = "Heat energy transfer and linear thermal expansion.",
            urduDescription = "مخصوص حرارت اور حرارتی پھیلاؤ معلوم کریں۔",
            fields = listOf(
                StemFieldSpec("m", "Mass (m)", "kg", "2"),
                StemFieldSpec("c", "Specific Heat (c)", "J/kg·K", "4184"),
                StemFieldSpec("dT", "Temp Change (ΔT)", "K / °C", "25"),
                StemFieldSpec("L0", "Initial Length (L₀)", "m", "10"),
                StemFieldSpec("alpha", "Expansion Coeff (α)", "1/K", "1.2e-5")
            )
        ),
        StemCalculatorSpec(
            id = "waves_optics",
            domain = "Waves & Optics",
            title = "Waves, Lens Formula & Snell's Law",
            formula = "v = fλ,  1/f_lens = 1/v + 1/u,  n₁sinθ₁ = n₂sinθ₂",
            description = "Wave speed, thin lens image distance, and optical refraction angle.",
            urduDescription = "لہر کی رفتار، عدسے کا فارمولا اور انعطافِ نور کا زاویہ۔",
            fields = listOf(
                StemFieldSpec("freq", "Frequency (f)", "Hz", "500"),
                StemFieldSpec("lambda", "Wavelength (λ)", "m", "0.68"),
                StemFieldSpec("focal", "Lens Focal Length (f)", "cm", "15"),
                StemFieldSpec("u", "Object Distance (u)", "cm", "30"),
                StemFieldSpec("n1", "Refractive Index n₁", "-", "1.0"),
                StemFieldSpec("theta1", "Incident Angle θ₁", "deg", "35"),
                StemFieldSpec("n2", "Refractive Index n₂", "-", "1.5")
            )
        ),
        StemCalculatorSpec(
            id = "modern_physics",
            domain = "Modern Physics",
            title = "Einstein Energy & Photon Quantum",
            formula = "E = mc²,  E_photon = hf,  λ_dB = h / (mv)",
            description = "Mass-energy equivalence, photon energy in eV, and de Broglie wavelength.",
            urduDescription = "آئن سٹائن کی توانائی مساوات، فوٹون توانائی اور ڈی بروگلی طولِ موج۔",
            fields = listOf(
                StemFieldSpec("m", "Mass (m)", "kg", "1e-6"),
                StemFieldSpec("freq", "Photon Frequency (f)", "Hz", "6e14"),
                StemFieldSpec("v", "Particle Speed (v)", "m/s", "2e6")
            )
        )
    )

    fun compute(id: String, values: Map<String, Double>, lang: AppLanguage): Result<SolutionResult> {
        val f = { v: Double -> MathExpressionEngine.formatResult(v, 6) }
        return try {
            when (id) {
                "kinematics_speed" -> {
                    val u = values["u"] ?: 0.0
                    val a = values["a"] ?: 0.0
                    val t = values["t"] ?: 0.0
                    val v = u + a * t
                    val s = u * t + 0.5 * a * t * t
                    val vAvg = (u + v) / 2.0
                    Result.success(
                        SolutionResult(
                            title = "Uniform Acceleration Kinematics",
                            formulaUsed = "v = u + at,  s = ut + ½at²",
                            exactAnswer = "v = ${f(v)} m/s,  s = ${f(s)} m",
                            decimalAnswer = "Average Velocity = ${f(vAvg)} m/s",
                            steps = listOf(
                                SolutionStep("Final Velocity", "v = ${f(u)} + (${f(a)})(${f(t)}) = ${f(v)} m/s", "First equation of motion."),
                                SolutionStep("Displacement", "s = (${f(u)})(${f(t)}) + 0.5(${f(a)})(${f(t)})² = ${f(s)} m", "Second equation of motion.")
                            )
                        )
                    )
                }
                "force_work_energy" -> {
                    val m = values["m"] ?: 0.0
                    val a = values["a"] ?: 0.0
                    val d = values["d"] ?: 0.0
                    val v = values["v"] ?: 0.0
                    val t = values["t"] ?: 1.0
                    if (t == 0.0) return Result.failure(ArithmeticException("Time cannot be zero"))
                    val force = m * a
                    val work = force * d
                    val ke = 0.5 * m * v * v
                    val power = work / t
                    Result.success(
                        SolutionResult(
                            title = "Newtonian Force, Work & Energy",
                            formulaUsed = "F = ma,  W = Fd,  KE = ½mv²,  P = W/t",
                            exactAnswer = "F = ${f(force)} N,  W = ${f(work)} J",
                            decimalAnswer = "KE = ${f(ke)} J,  Power = ${f(power)} W",
                            steps = listOf(
                                SolutionStep("Force", "F = ${f(m)} × ${f(a)} = ${f(force)} N", "Newton's 2nd Law."),
                                SolutionStep("Work & Power", "W = ${f(force)} × ${f(d)} = ${f(work)} J,  P = ${f(power)} W", "Mechanical work over $t s."),
                                SolutionStep("Kinetic Energy", "KE = 0.5 × ${f(m)} × ${f(v)}² = ${f(ke)} J", "Energy of motion.")
                            )
                        )
                    )
                }
                "gravity_momentum" -> {
                    val m1 = values["m1"] ?: 0.0
                    val m2 = values["m2"] ?: 0.0
                    val r = values["r"] ?: 1.0
                    val area = values["area"] ?: 1.0
                    if (r == 0.0 || area == 0.0) return Result.failure(ArithmeticException("Distance and area must be non-zero"))
                    val gConst = 6.67430e-11
                    val fg = gConst * m1 * m2 / (r * r)
                    val gField = gConst * m1 / (r * r)
                    val pressure = fg / area
                    Result.success(
                        SolutionResult(
                            title = "Gravitation & Pressure",
                            formulaUsed = "F = G·m₁·m₂ / r²,  g = G·m₁ / r²,  P = F / A",
                            exactAnswer = "F_g = ${f(fg)} N",
                            decimalAnswer = "g = ${f(gField)} m/s²,  Pressure = ${f(pressure)} Pa",
                            steps = listOf(
                                SolutionStep("Gravitational Force", "F = (6.6743×10⁻¹¹ × ${f(m1)} × ${f(m2)}) / ${f(r)}² = ${f(fg)} N", "Newton's Law of Universal Gravitation."),
                                SolutionStep("Surface Gravity & Pressure", "g = ${f(gField)} m/s²,  P = ${f(pressure)} Pa", "Force per unit area.")
                            )
                        )
                    )
                }
                "friction_impulse" -> {
                    val mu = values["mu"] ?: 0.0
                    val m = values["m"] ?: 0.0
                    val fApp = values["F"] ?: 0.0
                    val dt = values["dt"] ?: 0.0
                    val normal = m * 9.80665
                    val friction = mu * normal
                    val netForce = fApp - friction
                    val impulse = fApp * dt
                    Result.success(
                        SolutionResult(
                            title = "Friction Force & Impulse",
                            formulaUsed = "N = mg,  f = μN,  J = F·Δt",
                            exactAnswer = "Friction f = ${f(friction)} N,  Impulse J = ${f(impulse)} N·s",
                            decimalAnswer = "Normal N = ${f(normal)} N | Net F = ${f(netForce)} N",
                            steps = listOf(
                                SolutionStep("Normal & Friction Force", "N = ${f(normal)} N → f = ${f(mu)} × ${f(normal)} = ${f(friction)} N", "Uses g = 9.80665 m/s²."),
                                SolutionStep("Impulse & Net Force", "J = ${f(fApp)} × ${f(dt)} = ${f(impulse)} N·s,  F_net = ${f(netForce)} N", "Change in momentum Δp = J.")
                            )
                        )
                    )
                }
                "physics_electricity" -> {
                    val v = values["V"] ?: 0.0
                    val r = values["R"] ?: 1.0
                    val t = values["t"] ?: 0.0
                    if (r == 0.0) return Result.failure(ArithmeticException("Resistance cannot be zero"))
                    val i = v / r
                    val p = v * i
                    val energyJ = p * t
                    val kwh = energyJ / 3_600_000.0
                    Result.success(
                        SolutionResult(
                            title = "Electrical Ohm's Law & Energy",
                            formulaUsed = "I = V/R,  P = V·I,  E = P·t",
                            exactAnswer = "I = ${f(i)} A,  P = ${f(p)} W",
                            decimalAnswer = "E = ${f(energyJ)} J (${f(kwh)} kWh)",
                            steps = listOf(
                                SolutionStep("Current", "I = ${f(v)} / ${f(r)} = ${f(i)} A", "Ohm's Law."),
                                SolutionStep("Power & Energy", "P = ${f(p)} W,  E = ${f(energyJ)} J = ${f(kwh)} kWh", "1 kWh = 3.6 × 10⁶ J.")
                            )
                        )
                    )
                }
                "series_parallel_r" -> {
                    val r1 = values["R1"] ?: 0.0
                    val r2 = values["R2"] ?: 0.0
                    val r3 = values["R3"] ?: 0.0
                    if (r1 <= 0 || r2 <= 0 || r3 <= 0) return Result.failure(ArithmeticException("All resistances must be > 0"))
                    val rs = r1 + r2 + r3
                    val rp = 1.0 / (1.0 / r1 + 1.0 / r2 + 1.0 / r3)
                    Result.success(
                        SolutionResult(
                            title = "Equivalent Resistance",
                            formulaUsed = "R_series = ΣRᵢ,  1/R_parallel = Σ(1/Rᵢ)",
                            exactAnswer = "R_series = ${f(rs)} Ω,  R_parallel = ${f(rp)} Ω",
                            decimalAnswer = "Conductance G_p = ${f(1.0 / rp)} S",
                            steps = listOf(
                                SolutionStep("Series Sum", "R_s = ${f(r1)} + ${f(r2)} + ${f(r3)} = ${f(rs)} Ω", "Total resistance increases in series."),
                                SolutionStep("Parallel Reciprocal Sum", "R_p = ${f(rp)} Ω", "Parallel resistance is always smaller than the smallest resistor.")
                            )
                        )
                    )
                }
                "heat_thermo" -> {
                    val m = values["m"] ?: 0.0
                    val c = values["c"] ?: 0.0
                    val dT = values["dT"] ?: 0.0
                    val l0 = values["L0"] ?: 0.0
                    val alpha = values["alpha"] ?: 0.0
                    val q = m * c * dT
                    val dL = alpha * l0 * dT
                    Result.success(
                        SolutionResult(
                            title = "Thermodynamics & Expansion",
                            formulaUsed = "Q = mcΔT,  ΔL = αL₀ΔT",
                            exactAnswer = "Heat Q = ${f(q)} J (${f(q / 1000.0)} kJ)",
                            decimalAnswer = "Expansion ΔL = ${f(dL)} m (${f(dL * 1000.0)} mm)",
                            steps = listOf(
                                SolutionStep("Heat Energy", "Q = ${f(m)} × ${f(c)} × ${f(dT)} = ${f(q)} J", "Thermal energy transferred."),
                                SolutionStep("Linear Expansion", "ΔL = ${f(alpha)} × ${f(l0)} × ${f(dT)} = ${f(dL)} m", "New length L = ${f(l0 + dL)} m.")
                            )
                        )
                    )
                }
                "waves_optics" -> {
                    val freq = values["freq"] ?: 0.0
                    val lambda = values["lambda"] ?: 0.0
                    val focal = values["focal"] ?: 1.0
                    val u = values["u"] ?: 1.0
                    val n1 = values["n1"] ?: 1.0
                    val theta1 = values["theta1"] ?: 0.0
                    val n2 = values["n2"] ?: 1.0
                    val waveSpeed = freq * lambda
                    val period = if (freq != 0.0) 1.0 / freq else 0.0
                    val invV = (1.0 / focal) - (1.0 / u)
                    val imageV = if (abs(invV) > 1e-12) 1.0 / invV else Double.POSITIVE_INFINITY
                    val mag = if (u != 0.0 && imageV.isFinite()) -imageV / u else 0.0
                    val sinTheta2 = (n1 * sin(Math.toRadians(theta1))) / n2
                    val snellStr = if (abs(sinTheta2) <= 1.0) "${f(Math.toDegrees(asin(sinTheta2)))}°" else "Total Internal Reflection!"
                    Result.success(
                        SolutionResult(
                            title = "Waves & Geometric Optics",
                            formulaUsed = "v = fλ,  1/f = 1/v + 1/u,  n₁sinθ₁ = n₂sinθ₂",
                            exactAnswer = "Wave v = ${f(waveSpeed)} m/s | Refracted θ₂ = $snellStr",
                            decimalAnswer = "Image v_img = ${if (imageV.isFinite()) "${f(imageV)} cm" else "∞"} (m = ${f(mag)})",
                            steps = listOf(
                                SolutionStep("Wave Equation", "v = ${f(freq)} × ${f(lambda)} = ${f(waveSpeed)} m/s,  T = ${f(period)} s", "Speed = frequency × wavelength."),
                                SolutionStep("Thin Lens & Magnification", "v_img = ${if (imageV.isFinite()) "${f(imageV)} cm" else "∞"},  m = ${f(mag)}", "Computed from 1/f - 1/u = 1/v."),
                                SolutionStep("Snell's Law", "sinθ₂ = ${f(sinTheta2)} → θ₂ = $snellStr", "Refraction across interface n₁ → n₂.")
                            )
                        )
                    )
                }
                "modern_physics" -> {
                    val m = values["m"] ?: 0.0
                    val freq = values["freq"] ?: 0.0
                    val v = values["v"] ?: 0.0
                    val c = 299792458.0
                    val h = 6.62607015e-34
                    val qe = 1.602176634e-19
                    val eRel = m * c * c
                    val ePhotonJ = h * freq
                    val ePhotonEv = ePhotonJ / qe
                    val deBroglie = if (m > 0 && v > 0) h / (m * v) else 0.0
                    Result.success(
                        SolutionResult(
                            title = "Modern & Quantum Physics",
                            formulaUsed = "E = mc²,  E = hf,  λ = h / mv",
                            exactAnswer = "E = ${f(eRel)} J | Photon = ${f(ePhotonEv)} eV",
                            decimalAnswer = "λ_deBroglie = ${f(deBroglie)} m",
                            steps = listOf(
                                SolutionStep("Mass-Energy Equivalence", "E = ${f(m)} × c² = ${f(eRel)} J", "Einstein's relativistic rest energy."),
                                SolutionStep("Photon Energy", "E = h·f = ${f(ePhotonJ)} J = ${f(ePhotonEv)} eV", "Converted Joules to electron-volts (÷ 1.602×10⁻¹⁹)."),
                                SolutionStep("de Broglie Wavelength", "λ = h/(mv) = ${f(deBroglie)} m", "Matter-wave duality wavelength.")
                            )
                        )
                    )
                }
                else -> Result.failure(IllegalArgumentException("Unknown physics module"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
