package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.AppSettings
import com.example.engine.MathSolverEngine
import com.example.engine.SolutionResult
import com.example.ui.components.SolutionResultCard

enum class MathClassTopic(val label: String) {
    ALGEBRA("Algebra & Equations"),
    MATRICES_VECTORS("Matrices & Vectors"),
    SEQUENCES_TRIG("Sequences & Trig"),
    GEOMETRY_3D("Geometry & 3D"),
    STATISTICS("Statistics")
}

@Composable
fun MathClassesScreen(
    settings: AppSettings,
    onSaveHistory: (String, String, String, String) -> Unit
) {
    var topic by remember { mutableStateOf(MathClassTopic.ALGEBRA) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MathClassTopic.entries.forEach { t ->
                FilterChip(
                    selected = topic == t,
                    onClick = { topic = t },
                    label = { Text(t.label) },
                    modifier = Modifier.testTag("math_topic_${t.name.lowercase()}")
                )
            }
        }

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().widthIn(max = 860.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            when (topic) {
                MathClassTopic.ALGEBRA -> {
                    item { QuadraticCard(settings, onSaveHistory) }
                    item { Simultaneous2x2Card(settings, onSaveHistory) }
                }
                MathClassTopic.MATRICES_VECTORS -> {
                    item { Matrix2x2Card(onSaveHistory) }
                    item { Vector3DCard(onSaveHistory) }
                }
                MathClassTopic.SEQUENCES_TRIG -> {
                    item { SequenceProgressionCard(onSaveHistory) }
                    item { TriangleSolverCard(onSaveHistory) }
                }
                MathClassTopic.GEOMETRY_3D -> {
                    item { Mensuration3DCard(onSaveHistory) }
                }
                MathClassTopic.STATISTICS -> {
                    item { StatisticsCard(onSaveHistory) }
                }
            }
        }
        }
    }
}

@Composable
private fun QuadraticCard(settings: AppSettings, onSave: (String, String, String, String) -> Unit) {
    var a by remember { mutableStateOf("1") }
    var b by remember { mutableStateOf("-5") }
    var c by remember { mutableStateOf("6") }
    var sol by remember { mutableStateOf<SolutionResult?>(null) }
    var err by remember { mutableStateOf<String?>(null) }

    Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Quadratic Equation Solver (ax² + bx + c = 0)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(a, { a = it }, label = { Text("a") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                OutlinedTextField(b, { b = it }, label = { Text("b") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                OutlinedTextField(c, { c = it }, label = { Text("c") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = {
                    MathSolverEngine.solveQuadratic(a.toDoubleOrNull() ?: 0.0, b.toDoubleOrNull() ?: 0.0, c.toDoubleOrNull() ?: 0.0, settings.language)
                        .fold({ sol = it; err = null; onSave("${a}x² + ${b}x + $c = 0", it.exactAnswer, "Algebra", "") }, { err = it.message; sol = null })
                },
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) { Text("Solve Quadratic") }
            if (err != null) Text(err!!, color = MaterialTheme.colorScheme.error)
            sol?.let { Spacer(modifier = Modifier.height(10.dp)); SolutionResultCard(it) }
        }
    }
}

@Composable
private fun Simultaneous2x2Card(settings: AppSettings, onSave: (String, String, String, String) -> Unit) {
    var a1 by remember { mutableStateOf("2") }; var b1 by remember { mutableStateOf("3") }; var c1 by remember { mutableStateOf("13") }
    var a2 by remember { mutableStateOf("1") }; var b2 by remember { mutableStateOf("-2") }; var c2 by remember { mutableStateOf("-4") }
    var sol by remember { mutableStateOf<SolutionResult?>(null) }
    var err by remember { mutableStateOf<String?>(null) }

    Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Simultaneous Linear Equations (2×2)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(a1, { a1 = it }, label = { Text("a₁x") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                OutlinedTextField(b1, { b1 = it }, label = { Text("b₁y") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                OutlinedTextField(c1, { c1 = it }, label = { Text("= c₁") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(a2, { a2 = it }, label = { Text("a₂x") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                OutlinedTextField(b2, { b2 = it }, label = { Text("b₂y") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                OutlinedTextField(c2, { c2 = it }, label = { Text("= c₂") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = {
                    MathSolverEngine.solveSimultaneous2x2(
                        a1.toDoubleOrNull() ?: 0.0, b1.toDoubleOrNull() ?: 0.0, c1.toDoubleOrNull() ?: 0.0,
                        a2.toDoubleOrNull() ?: 0.0, b2.toDoubleOrNull() ?: 0.0, c2.toDoubleOrNull() ?: 0.0,
                        settings.language
                    ).fold({ sol = it; err = null; onSave("2x2 System", it.exactAnswer, "Algebra", "") }, { err = it.message; sol = null })
                },
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) { Text("Solve System") }
            if (err != null) Text(err!!, color = MaterialTheme.colorScheme.error)
            sol?.let { Spacer(modifier = Modifier.height(10.dp)); SolutionResultCard(it) }
        }
    }
}

@Composable
private fun Matrix2x2Card(onSave: (String, String, String, String) -> Unit) {
    var a11 by remember { mutableStateOf("4") }; var a12 by remember { mutableStateOf("7") }
    var a21 by remember { mutableStateOf("2") }; var a22 by remember { mutableStateOf("6") }
    var b11 by remember { mutableStateOf("1") }; var b12 by remember { mutableStateOf("0") }
    var b21 by remember { mutableStateOf("3") }; var b22 by remember { mutableStateOf("2") }
    var op by remember { mutableStateOf("INV") }
    var sol by remember { mutableStateOf<SolutionResult?>(null) }
    var err by remember { mutableStateOf<String?>(null) }

    Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("2×2 Matrix Calculator", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("DET" to "det(A)", "INV" to "A⁻¹", "TRANS" to "Aᵀ", "ADD" to "A+B", "MUL" to "A×B").forEach { (k, lbl) ->
                    FilterChip(selected = op == k, onClick = { op = k }, label = { Text(lbl) })
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text("Matrix A", style = MaterialTheme.typography.labelMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(a11, { a11 = it }, label = { Text("a₁₁") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                OutlinedTextField(a12, { a12 = it }, label = { Text("a₁₂") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(a21, { a21 = it }, label = { Text("a₂₁") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                OutlinedTextField(a22, { a22 = it }, label = { Text("a₂₂") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
            }
            if (op == "ADD" || op == "MUL") {
                Spacer(modifier = Modifier.height(6.dp))
                Text("Matrix B", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(b11, { b11 = it }, label = { Text("b₁₁") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                    OutlinedTextField(b12, { b12 = it }, label = { Text("b₁₂") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(b21, { b21 = it }, label = { Text("b₂₁") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                    OutlinedTextField(b22, { b22 = it }, label = { Text("b₂₂") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = {
                    val m1 = listOf(a11, a12, a21, a22).map { it.toDoubleOrNull() ?: 0.0 }
                    val m2 = listOf(b11, b12, b21, b22).map { it.toDoubleOrNull() ?: 0.0 }
                    MathSolverEngine.solveMatrix2x2(m1, m2, op).fold(
                        { sol = it; err = null; onSave("Matrix $op", it.exactAnswer.replace("\n", " "), "Matrices", "") },
                        { err = it.message; sol = null }
                    )
                },
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) { Text("Calculate Matrix") }
            if (err != null) Text(err!!, color = MaterialTheme.colorScheme.error)
            sol?.let { Spacer(modifier = Modifier.height(10.dp)); SolutionResultCard(it) }
        }
    }
}

@Composable
private fun Vector3DCard(onSave: (String, String, String, String) -> Unit) {
    var ax by remember { mutableStateOf("2") }; var ay by remember { mutableStateOf("3") }; var az by remember { mutableStateOf("1") }
    var bx by remember { mutableStateOf("-1") }; var by by remember { mutableStateOf("4") }; var bz by remember { mutableStateOf("2") }
    var sol by remember { mutableStateOf<SolutionResult?>(null) }

    Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("3D Vectors (Dot, Cross & Angle)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(ax, { ax = it }, label = { Text("Ax") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                OutlinedTextField(ay, { ay = it }, label = { Text("Ay") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                OutlinedTextField(az, { az = it }, label = { Text("Az") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(bx, { bx = it }, label = { Text("Bx") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                OutlinedTextField(by, { by = it }, label = { Text("By") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                OutlinedTextField(bz, { bz = it }, label = { Text("Bz") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = {
                    val res = MathSolverEngine.solveVector3D(
                        ax.toDoubleOrNull() ?: 0.0, ay.toDoubleOrNull() ?: 0.0, az.toDoubleOrNull() ?: 0.0,
                        bx.toDoubleOrNull() ?: 0.0, by.toDoubleOrNull() ?: 0.0, bz.toDoubleOrNull() ?: 0.0
                    )
                    sol = res
                    onSave("Vector3D", res.exactAnswer, "Vectors", "")
                },
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) { Text("Analyze Vectors") }
            sol?.let { Spacer(modifier = Modifier.height(10.dp)); SolutionResultCard(it) }
        }
    }
}

@Composable
private fun SequenceProgressionCard(onSave: (String, String, String, String) -> Unit) {
    var firstA by remember { mutableStateOf("2") }
    var diffOrRatio by remember { mutableStateOf("3") }
    var nTerms by remember { mutableStateOf("10") }
    var isGp by remember { mutableStateOf(false) }
    var sol by remember { mutableStateOf<SolutionResult?>(null) }
    var err by remember { mutableStateOf<String?>(null) }

    Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Sequences & Series (AP / GP)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = !isGp, onClick = { isGp = false }, label = { Text("Arithmetic (AP)") })
                FilterChip(selected = isGp, onClick = { isGp = true }, label = { Text("Geometric (GP)") })
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(firstA, { firstA = it }, label = { Text("First a") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                OutlinedTextField(diffOrRatio, { diffOrRatio = it }, label = { Text(if (isGp) "Ratio r" else "Diff d") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                OutlinedTextField(nTerms, { nTerms = it }, label = { Text("n terms") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = {
                    MathSolverEngine.solveSequence(firstA.toDoubleOrNull() ?: 0.0, diffOrRatio.toDoubleOrNull() ?: 0.0, nTerms.toIntOrNull() ?: 1, isGp)
                        .fold({ sol = it; err = null; onSave("${if (isGp) "GP" else "AP"} n=$nTerms", it.exactAnswer, "Sequences", "") }, { err = it.message; sol = null })
                },
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) { Text("Compute nth Term & Sum") }
            if (err != null) Text(err!!, color = MaterialTheme.colorScheme.error)
            sol?.let { Spacer(modifier = Modifier.height(10.dp)); SolutionResultCard(it) }
        }
    }
}

@Composable
private fun TriangleSolverCard(onSave: (String, String, String, String) -> Unit) {
    var sideA by remember { mutableStateOf("5") }
    var sideB by remember { mutableStateOf("7") }
    var sideC by remember { mutableStateOf("8") }
    var sol by remember { mutableStateOf<SolutionResult?>(null) }
    var err by remember { mutableStateOf<String?>(null) }

    Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Triangle Solver (Cosine Rule & Area)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(sideA, { sideA = it }, label = { Text("Side a") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                OutlinedTextField(sideB, { sideB = it }, label = { Text("Side b") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                OutlinedTextField(sideC, { sideC = it }, label = { Text("Side c") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = {
                    MathSolverEngine.solveTriangleSSS(sideA.toDoubleOrNull() ?: 0.0, sideB.toDoubleOrNull() ?: 0.0, sideC.toDoubleOrNull() ?: 0.0)
                        .fold({ sol = it; err = null; onSave("Triangle ($sideA,$sideB,$sideC)", it.exactAnswer, "Trigonometry", "") }, { err = it.message; sol = null })
                },
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) { Text("Solve Triangle") }
            if (err != null) Text(err!!, color = MaterialTheme.colorScheme.error)
            sol?.let { Spacer(modifier = Modifier.height(10.dp)); SolutionResultCard(it) }
        }
    }
}

@Composable
private fun Mensuration3DCard(onSave: (String, String, String, String) -> Unit) {
    val shapes = listOf("Cube", "Cuboid", "Cylinder", "Cone", "Sphere", "Hemisphere")
    var selectedShape by remember { mutableStateOf("Cylinder") }
    var p1 by remember { mutableStateOf("5") }
    var p2 by remember { mutableStateOf("10") }
    var p3 by remember { mutableStateOf("4") }
    var sol by remember { mutableStateOf<SolutionResult?>(null) }
    var err by remember { mutableStateOf<String?>(null) }

    Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("3D Mensuration (Volume, CSA & TSA)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                shapes.forEach { s -> FilterChip(selected = selectedShape == s, onClick = { selectedShape = s }, label = { Text(s) }) }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(p1, { p1 = it }, label = { Text(if (selectedShape in listOf("Cube", "Cuboid")) "Side / Length" else "Radius r") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                if (selectedShape in listOf("Cuboid", "Cylinder", "Cone")) {
                    OutlinedTextField(p2, { p2 = it }, label = { Text(if (selectedShape == "Cuboid") "Width" else "Height h") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                }
                if (selectedShape == "Cuboid") {
                    OutlinedTextField(p3, { p3 = it }, label = { Text("Height") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = {
                    MathSolverEngine.solveMensuration3D(selectedShape, p1.toDoubleOrNull() ?: 0.0, p2.toDoubleOrNull() ?: 0.0, p3.toDoubleOrNull() ?: 0.0)
                        .fold({ sol = it; err = null; onSave(selectedShape, it.exactAnswer, "Mensuration", "") }, { err = it.message; sol = null })
                },
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) { Text("Calculate Volume & Area") }
            if (err != null) Text(err!!, color = MaterialTheme.colorScheme.error)
            sol?.let { Spacer(modifier = Modifier.height(10.dp)); SolutionResultCard(it) }
        }
    }
}

@Composable
private fun StatisticsCard(onSave: (String, String, String, String) -> Unit) {
    var dataText by remember { mutableStateOf("12, 15, 18, 18, 22, 25, 30") }
    var sol by remember { mutableStateOf<SolutionResult?>(null) }
    var err by remember { mutableStateOf<String?>(null) }

    Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Statistics (Mean, Median, Mode, Variance & SD)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = dataText,
                onValueChange = { dataText = it },
                label = { Text("Comma-separated numbers") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = {
                    val nums = dataText.split(",", " ").mapNotNull { it.trim().toDoubleOrNull() }
                    MathSolverEngine.solveStatistics(nums).fold(
                        { sol = it; err = null; onSave("Stats(${nums.size})", it.exactAnswer, "Statistics", "") },
                        { err = it.message; sol = null }
                    )
                },
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) { Text("Compute Statistics") }
            if (err != null) Text(err!!, color = MaterialTheme.colorScheme.error)
            sol?.let { Spacer(modifier = Modifier.height(10.dp)); SolutionResultCard(it) }
        }
    }
}
