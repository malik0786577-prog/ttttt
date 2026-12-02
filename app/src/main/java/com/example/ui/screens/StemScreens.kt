package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.AppSettings
import com.example.engine.ChemistryEngine
import com.example.engine.ElectricalEngineeringEngine
import com.example.engine.PhysicsEngine
import com.example.engine.SolutionResult
import com.example.ui.components.SolutionResultCard
import com.example.ui.components.StemCalculatorCard
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalScientificColors

@Composable
fun PhysicsScreen(
    settings: AppSettings,
    onSaveHistory: (String, String, String, String) -> Unit
) {
    val sciColors = LocalScientificColors.current
    val domains = listOf("All", "Mechanics", "Electricity", "Thermal & Waves", "Waves & Optics", "Modern Physics")
    var selectedDomain by remember { mutableStateOf("All") }
    val filtered = remember(selectedDomain) {
        if (selectedDomain == "All") PhysicsEngine.calculators
        else PhysicsEngine.calculators.filter { it.domain == selectedDomain }
    }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            domains.forEach { d ->
                FilterChip(
                    selected = selectedDomain == d,
                    onClick = { selectedDomain = d },
                    label = { Text(d) },
                    modifier = Modifier.testTag("physics_filter_$d")
                )
            }
        }

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier.fillMaxSize().widthIn(max = 860.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(filtered, key = { it.id }) { spec ->
                    StemCalculatorCard(
                        spec = spec,
                        accentColor = sciColors.physicsAccent,
                        language = settings.language,
                        onCompute = { PhysicsEngine.compute(spec.id, it, settings.language) },
                        onSaveHistory = { expr, res, cat -> onSaveHistory(expr, res, "Physics: $cat", spec.formula) }
                    )
                }
            }
        }
    }
}

@Composable
fun ChemistryScreen(
    onSaveHistory: (String, String, String, String) -> Unit
) {
    val sciColors = LocalScientificColors.current
    val accent = sciColors.chemistryAccent
    val tabs = listOf("Molar Mass", "Balancer", "Molarity", "Ideal Gas", "pH / pOH", "Empirical")
    var selectedTab by remember { mutableIntStateOf(0) }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            tabs.forEachIndexed { idx, label ->
                FilterChip(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    label = { Text(label) },
                    modifier = Modifier.testTag("chem_tab_$idx")
                )
            }
        }

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier.fillMaxSize().widthIn(max = 860.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                when (selectedTab) {
                    0 -> item { MolarMassCard(accent, onSaveHistory) }
                    1 -> item { EquationBalancerCard(accent, onSaveHistory) }
                    2 -> item { MolarityCard(accent, onSaveHistory) }
                    3 -> item { IdealGasCard(accent, onSaveHistory) }
                    4 -> item { PhCalculatorCard(accent, onSaveHistory) }
                    5 -> item { EmpiricalFormulaCard(accent, onSaveHistory) }
                }
            }
        }
    }
}

@Composable
private fun MolarMassCard(accent: Color, onSave: (String, String, String, String) -> Unit) {
    var formula by remember { mutableStateOf("H2SO4") }
    var massG by remember { mutableStateOf("49") }
    var sol by remember { mutableStateOf<SolutionResult?>(null) }
    var err by remember { mutableStateOf<String?>(null) }

    Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Molar Mass, % Composition & Moles", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(6.dp))
            Text("Supports formulas with brackets e.g. H2SO4, Ca(OH)2, C6H12O6, KMnO4", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(formula, { formula = it }, label = { Text("Chemical Formula") }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("chem_formula_input"))
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(massG, { massG = it }, label = { Text("Sample Mass in grams (optional)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = {
                    ChemistryEngine.calculateMolarMass(formula, massG.toDoubleOrNull()).fold(
                        { sol = it; err = null; onSave("MolarMass($formula)", it.exactAnswer, "Chemistry", "") },
                        { err = it.message; sol = null }
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = accent),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("chem_molar_btn")
            ) { Text("Calculate Molar Mass") }
            if (err != null) Text(err!!, color = MaterialTheme.colorScheme.error)
            sol?.let { Spacer(modifier = Modifier.height(10.dp)); SolutionResultCard(it, accentColor = accent) }
        }
    }
}

@Composable
private fun EquationBalancerCard(accent: Color, onSave: (String, String, String, String) -> Unit) {
    var eq by remember { mutableStateOf("Fe + O2 -> Fe2O3") }
    var sol by remember { mutableStateOf<SolutionResult?>(null) }
    var err by remember { mutableStateOf<String?>(null) }

    Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Chemical Equation Balancer", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(eq, { eq = it }, label = { Text("Reaction e.g. CH4 + O2 -> CO2 + H2O") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = {
                    ChemistryEngine.balanceEquation(eq).fold(
                        { sol = it; err = null; onSave(eq, it.exactAnswer, "Chemistry", "") },
                        { err = it.message; sol = null }
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = accent),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) { Text("Balance Equation") }
            if (err != null) Text(err!!, color = MaterialTheme.colorScheme.error)
            sol?.let { Spacer(modifier = Modifier.height(10.dp)); SolutionResultCard(it, accentColor = accent) }
        }
    }
}

@Composable
private fun MolarityCard(accent: Color, onSave: (String, String, String, String) -> Unit) {
    var moles by remember { mutableStateOf("0.5") }; var vol by remember { mutableStateOf("0.25") }
    var m1 by remember { mutableStateOf("2.0") }; var v1 by remember { mutableStateOf("0.1") }; var m2 by remember { mutableStateOf("0.5") }
    var sol by remember { mutableStateOf<SolutionResult?>(null) }
    var err by remember { mutableStateOf<String?>(null) }

    Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Molarity & Dilution (M₁V₁ = M₂V₂)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(moles, { moles = it }, label = { Text("Moles n") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                OutlinedTextField(vol, { vol = it }, label = { Text("Volume V (L)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(m1, { m1 = it }, label = { Text("M₁") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                OutlinedTextField(v1, { v1 = it }, label = { Text("V₁ (L)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                OutlinedTextField(m2, { m2 = it }, label = { Text("M₂") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = {
                    ChemistryEngine.calculateMolarityDilution(
                        moles.toDoubleOrNull() ?: 0.0, vol.toDoubleOrNull() ?: 1.0,
                        m1.toDoubleOrNull() ?: 0.0, v1.toDoubleOrNull() ?: 0.0, m2.toDoubleOrNull() ?: 1.0
                    ).fold({ sol = it; err = null; onSave("Molarity", it.exactAnswer, "Chemistry", "") }, { err = it.message; sol = null })
                },
                colors = ButtonDefaults.buttonColors(containerColor = accent),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) { Text("Calculate Molarity & Dilution") }
            if (err != null) Text(err!!, color = MaterialTheme.colorScheme.error)
            sol?.let { Spacer(modifier = Modifier.height(10.dp)); SolutionResultCard(it, accentColor = accent) }
        }
    }
}

@Composable
private fun IdealGasCard(accent: Color, onSave: (String, String, String, String) -> Unit) {
    var p by remember { mutableStateOf("") }; var v by remember { mutableStateOf("22.414") }
    var n by remember { mutableStateOf("1.0") }; var t by remember { mutableStateOf("273.15") }
    var sol by remember { mutableStateOf<SolutionResult?>(null) }
    var err by remember { mutableStateOf<String?>(null) }

    Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Ideal Gas Law (PV = nRT)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text("Leave any ONE field empty to solve for it.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(p, { p = it }, label = { Text("P (atm)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                OutlinedTextField(v, { v = it }, label = { Text("V (L)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(n, { n = it }, label = { Text("n (mol)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                OutlinedTextField(t, { t = it }, label = { Text("T (K)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = {
                    ChemistryEngine.calculateIdealGas(p.toDoubleOrNull(), v.toDoubleOrNull(), n.toDoubleOrNull(), t.toDoubleOrNull())
                        .fold({ sol = it; err = null; onSave("PV=nRT", it.exactAnswer, "Chemistry", "") }, { err = it.message; sol = null })
                },
                colors = ButtonDefaults.buttonColors(containerColor = accent),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) { Text("Solve Unknown Gas Variable") }
            if (err != null) Text(err!!, color = MaterialTheme.colorScheme.error)
            sol?.let { Spacer(modifier = Modifier.height(10.dp)); SolutionResultCard(it, accentColor = accent) }
        }
    }
}

@Composable
private fun PhCalculatorCard(accent: Color, onSave: (String, String, String, String) -> Unit) {
    var hConc by remember { mutableStateOf("0.001") }
    var sol by remember { mutableStateOf<SolutionResult?>(null) }
    var err by remember { mutableStateOf<String?>(null) }

    Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("pH, pOH & Hydroxide Calculator", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(hConc, { hConc = it }, label = { Text("[H⁺] Concentration (mol/L, e.g. 1e-4)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = {
                    ChemistryEngine.calculatePh(hConc.toDoubleOrNull() ?: -1.0)
                        .fold({ sol = it; err = null; onSave("pH([H+]=$hConc)", it.exactAnswer, "Chemistry", "") }, { err = it.message; sol = null })
                },
                colors = ButtonDefaults.buttonColors(containerColor = accent),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) { Text("Calculate pH & pOH") }
            if (err != null) Text(err!!, color = MaterialTheme.colorScheme.error)
            sol?.let { Spacer(modifier = Modifier.height(10.dp)); SolutionResultCard(it, accentColor = accent) }
        }
    }
}

@Composable
private fun EmpiricalFormulaCard(accent: Color, onSave: (String, String, String, String) -> Unit) {
    var e1 by remember { mutableStateOf("C") }; var p1 by remember { mutableStateOf("40.0") }
    var e2 by remember { mutableStateOf("H") }; var p2 by remember { mutableStateOf("6.7") }
    var e3 by remember { mutableStateOf("O") }; var p3 by remember { mutableStateOf("53.3") }
    var mm by remember { mutableStateOf("180.16") }
    var sol by remember { mutableStateOf<SolutionResult?>(null) }
    var err by remember { mutableStateOf<String?>(null) }

    Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Empirical & Molecular Formula", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(e1, { e1 = it }, label = { Text("El 1") }, singleLine = true, modifier = Modifier.weight(1f))
                OutlinedTextField(p1, { p1 = it }, label = { Text("% 1") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(e2, { e2 = it }, label = { Text("El 2") }, singleLine = true, modifier = Modifier.weight(1f))
                OutlinedTextField(p2, { p2 = it }, label = { Text("% 2") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(e3, { e3 = it }, label = { Text("El 3") }, singleLine = true, modifier = Modifier.weight(1f))
                OutlinedTextField(p3, { p3 = it }, label = { Text("% 3") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
            }
            OutlinedTextField(mm, { mm = it }, label = { Text("Target Molar Mass g/mol (optional)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = {
                    ChemistryEngine.calculateEmpiricalFormula(
                        e1, p1.toDoubleOrNull() ?: 0.0,
                        e2, p2.toDoubleOrNull() ?: 0.0,
                        e3.ifBlank { null }, p3.toDoubleOrNull(),
                        mm.toDoubleOrNull()
                    ).fold({ sol = it; err = null; onSave("Empirical", it.exactAnswer, "Chemistry", "") }, { err = it.message; sol = null })
                },
                colors = ButtonDefaults.buttonColors(containerColor = accent),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) { Text("Find Empirical & Molecular Formula") }
            if (err != null) Text(err!!, color = MaterialTheme.colorScheme.error)
            sol?.let { Spacer(modifier = Modifier.height(10.dp)); SolutionResultCard(it, accentColor = accent) }
        }
    }
}

@Composable
fun EngineeringScreen(
    settings: AppSettings,
    onSaveHistory: (String, String, String, String) -> Unit
) {
    val sciColors = LocalScientificColors.current
    val accent = sciColors.engineeringAccent
    val domains = listOf("All", "Resistor Code", "Fundamentals", "AC & DC", "Machines", "Electronics", "Technical Tools")
    var selectedDomain by remember { mutableStateOf("All") }

    val filtered = remember(selectedDomain) {
        when (selectedDomain) {
            "All", "Resistor Code" -> if (selectedDomain == "Resistor Code") emptyList() else ElectricalEngineeringEngine.calculators
            else -> ElectricalEngineeringEngine.calculators.filter { it.domain == selectedDomain }
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            domains.forEach { d ->
                FilterChip(
                    selected = selectedDomain == d,
                    onClick = { selectedDomain = d },
                    label = { Text(d) },
                    modifier = Modifier.testTag("ee_filter_$d")
                )
            }
        }

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier.fillMaxSize().widthIn(max = 860.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (selectedDomain == "All" || selectedDomain == "Resistor Code" || selectedDomain == "Electronics") {
                    item { ResistorColorCodeCard(accent) }
                }
                items(filtered, key = { it.id }) { spec ->
                    StemCalculatorCard(
                        spec = spec,
                        accentColor = accent,
                        language = settings.language,
                        onCompute = { ElectricalEngineeringEngine.compute(spec.id, it) },
                        onSaveHistory = { expr, res, cat -> onSaveHistory(expr, res, "DAE EE: $cat", spec.formula) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ResistorColorCodeCard(accent: Color) {
    var b1 by remember { mutableIntStateOf(1) } // Brown
    var b2 by remember { mutableIntStateOf(0) } // Black
    var mult by remember { mutableIntStateOf(2) } // Red (x100 = 1k)
    var tol by remember { mutableIntStateOf(10) } // Gold (5%)
    val result = remember(b1, b2, mult, tol) { ElectricalEngineeringEngine.decodeResistor4Band(b1, b2, mult, tol) }
    val colors = ElectricalEngineeringEngine.resistorColors

    Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("4-Band Resistor Color Code Decoder", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(10.dp))
            // Visual Resistor Diagram
            Row(
                modifier = Modifier.fillMaxWidth().height(54.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Box(modifier = Modifier.width(34.dp).height(4.dp).background(MaterialTheme.colorScheme.outline))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.width(190.dp).height(46.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 18.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        listOf(b1, b2, mult, tol).forEach { idx ->
                            Box(
                                modifier = Modifier
                                    .width(14.dp)
                                    .height(44.dp)
                                    .background(Color(colors[idx].colorArgb))
                            )
                        }
                    }
                }
                Box(modifier = Modifier.width(34.dp).height(4.dp).background(MaterialTheme.colorScheme.outline))
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(result.exactAnswer, style = MaterialTheme.typography.titleLarge, fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold, color = accent)
            Text(result.decimalAnswer, style = MaterialTheme.typography.bodySmall, fontFamily = JetBrainsMonoFamily, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(10.dp))

            BandSelectorRow("Band 1", (0..9).toList(), b1) { b1 = it }
            BandSelectorRow("Band 2", (0..9).toList(), b2) { b2 = it }
            BandSelectorRow("Mult", colors.indices.toList(), mult) { mult = it }
            BandSelectorRow("Tol", colors.indices.filter { colors[it].tolerancePct != null }, tol) { tol = it }
        }
    }
}

@Composable
private fun BandSelectorRow(label: String, indices: List<Int>, selected: Int, onSelect: (Int) -> Unit) {
    val colors = ElectricalEngineeringEngine.resistorColors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .horizontalScroll(rememberScrollState()),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(label, style = MaterialTheme.typography.labelMedium, modifier = Modifier.width(56.dp))
        indices.forEach { idx ->
            val item = colors[idx]
            val isSel = selected == idx
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .clickable { onSelect(idx) }
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(Color(item.colorArgb))
                        .border(
                            width = if (isSel) 3.dp else 1.dp,
                            color = if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                            shape = CircleShape
                        )
                )
            }
        }
        Spacer(modifier = Modifier.width(4.dp))
        Text(colors[selected].name, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
    }
}
