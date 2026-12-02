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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.engine.SymbolicCalculusEngine
import com.example.firebase.AiTutorState
import com.example.ui.components.SolutionResultCard
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalScientificColors

enum class SolverMode(val label: String) {
    EQUATION_EXPR("Expression / Equation"),
    DERIVATIVE("Derivative d/dx"),
    INTEGRAL("Definite Integral ∫"),
    LIMIT("Limit lim(x→a)")
}

@Composable
fun MathSolverScreen(
    settings: AppSettings,
    initialQuery: String,
    aiTutorState: AiTutorState,
    onAskDeepThinkAi: (String) -> Unit,
    onResetAiTutor: () -> Unit,
    onSaveHistory: (String, String, String, String) -> Unit
) {
    var activeTab by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        TabRow(
            selectedTabIndex = activeTab,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Tab(
                selected = activeTab == 0,
                onClick = { activeTab = 0 },
                text = { Text("Offline Solver", fontWeight = FontWeight.SemiBold, maxLines = 1) },
                icon = { Icon(Icons.Filled.CloudOff, contentDescription = null, modifier = Modifier.size(18.dp)) },
                modifier = Modifier.testTag("solver_tab_offline")
            )
            Tab(
                selected = activeTab == 1,
                onClick = { activeTab = 1 },
                text = { Text("Deep Think AI", fontWeight = FontWeight.SemiBold, maxLines = 1) },
                icon = { Icon(Icons.Filled.Psychology, contentDescription = null, modifier = Modifier.size(18.dp)) },
                modifier = Modifier.testTag("solver_tab_ai")
            )
        }

        if (activeTab == 0) {
            OfflineMathSolverPane(
                settings = settings,
                initialQuery = initialQuery,
                onSaveHistory = onSaveHistory
            )
        } else {
            DeepThinkAiTutorPane(
                aiTutorState = aiTutorState,
                onAskDeepThinkAi = onAskDeepThinkAi,
                onReset = onResetAiTutor
            )
        }
    }
}

@Composable
private fun OfflineMathSolverPane(
    settings: AppSettings,
    initialQuery: String,
    onSaveHistory: (String, String, String, String) -> Unit
) {
    val sciColors = LocalScientificColors.current
    var mode by remember { mutableStateOf(SolverMode.EQUATION_EXPR) }
    var inputExpr by remember { mutableStateOf(initialQuery.ifBlank { "x^2 - 5*x + 6 = 0" }) }
    var extraParam1 by remember { mutableStateOf("2") }
    var extraParam2 by remember { mutableStateOf("4") }
    var solution by remember { mutableStateOf<SolutionResult?>(null) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(initialQuery) {
        if (initialQuery.isNotBlank()) {
            inputExpr = initialQuery
        }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().widthIn(max = 860.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SolverMode.entries.forEach { m ->
                    FilterChip(
                        selected = mode == m,
                        onClick = {
                            mode = m
                            solution = null
                            errorMsg = null
                            inputExpr = when (m) {
                                SolverMode.EQUATION_EXPR -> "2*x^2 - 5*x + 2 = 0"
                                SolverMode.DERIVATIVE -> "3*x^3 + sin(2*x)"
                                SolverMode.INTEGRAL -> "x^2 + 2*x"
                                SolverMode.LIMIT -> "(x^2 - 4)/(x - 2)"
                            }
                        },
                        label = { Text(m.label) }
                    )
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Enter Expression or Equation",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = inputExpr,
                        onValueChange = { inputExpr = it },
                        label = { Text(if (mode == SolverMode.EQUATION_EXPR) "e.g. 2*x+5=13 or x^2-5x+6=0" else "f(x) e.g. x^3 + cos(x)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("solver_input_field")
                    )

                    if (mode == SolverMode.DERIVATIVE) {
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = extraParam1,
                            onValueChange = { extraParam1 = it },
                            label = { Text("Evaluate at x₀ (optional)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else if (mode == SolverMode.INTEGRAL) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(extraParam1, { extraParam1 = it }, label = { Text("Lower a") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                            OutlinedTextField(extraParam2, { extraParam2 = it }, label = { Text("Upper b") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                        }
                    } else if (mode == SolverMode.LIMIT) {
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = extraParam1,
                            onValueChange = { extraParam1 = it },
                            label = { Text("Approach x → a") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val examples = listOf("2*x + 5 = 17", "x^2 - 7*x + 12 = 0", "sin(30) + cos(60)", "x^3 - 4*x")
                        examples.forEach { sample ->
                            OutlinedButton(
                                onClick = { inputExpr = sample },
                                shape = RoundedCornerShape(10.dp)
                            ) { Text(sample, style = MaterialTheme.typography.labelSmall, fontFamily = JetBrainsMonoFamily) }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = {
                            val res = when (mode) {
                                SolverMode.EQUATION_EXPR -> MathSolverEngine.solveGeneralExpression(inputExpr, settings.angleUnit, settings.language)
                                SolverMode.DERIVATIVE -> SymbolicCalculusEngine.differentiate(inputExpr, extraParam1.toDoubleOrNull(), settings.language)
                                SolverMode.INTEGRAL -> SymbolicCalculusEngine.integrateDefinite(
                                    inputExpr,
                                    extraParam1.toDoubleOrNull() ?: 0.0,
                                    extraParam2.toDoubleOrNull() ?: 1.0,
                                    settings.language
                                )
                                SolverMode.LIMIT -> SymbolicCalculusEngine.evaluateLimit(
                                    inputExpr,
                                    extraParam1.toDoubleOrNull() ?: 0.0,
                                    settings.language
                                )
                            }
                            res.fold(
                                onSuccess = {
                                    solution = it
                                    errorMsg = null
                                    onSaveHistory(inputExpr, it.exactAnswer, "Math Solver", it.formulaUsed)
                                },
                                onFailure = {
                                    errorMsg = it.message ?: "Could not solve expression"
                                    solution = null
                                }
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = sciColors.solverAccent),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("solver_solve_btn")
                    ) {
                        Text("Solve Step-by-Step (Offline)", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        if (errorMsg != null) {
            item {
                Text(
                    text = errorMsg!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        solution?.let { sol ->
            item {
                SolutionResultCard(
                    result = sol,
                    accentColor = sciColors.solverAccent
                )
            }
        }
    }
    }
}

@Composable
private fun DeepThinkAiTutorPane(
    aiTutorState: AiTutorState,
    onAskDeepThinkAi: (String) -> Unit,
    onReset: () -> Unit
) {
    val sciColors = LocalScientificColors.current
    var prompt by remember { mutableStateOf("Solve and explain step-by-step: A 3-phase 400V 50Hz induction motor draws 18A at 0.85 lagging power factor. Find apparent, real, and reactive power.") }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().widthIn(max = 860.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Optional Online Deep Thinking Mode: Uses high-reasoning AI for complex word problems, proofs, and STEM derivations. All standard calculator and math solver tools work 100% offline.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    OutlinedTextField(
                        value = prompt,
                        onValueChange = { prompt = it },
                        label = { Text("Ask any complex Math, Physics, Chemistry, or DAE problem") },
                        minLines = 3,
                        maxLines = 6,
                        modifier = Modifier.fillMaxWidth().testTag("ai_tutor_prompt_input")
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { onAskDeepThinkAi(prompt) },
                            enabled = aiTutorState !is AiTutorState.Thinking && aiTutorState !is AiTutorState.Streaming,
                            colors = ButtonDefaults.buttonColors(containerColor = sciColors.solverAccent),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("ai_tutor_submit_btn")
                        ) {
                            Text("Solve with Deep Think")
                        }
                        if (aiTutorState !is AiTutorState.Idle) {
                            OutlinedButton(onClick = onReset, modifier = Modifier.height(48.dp)) { Text("Clear") }
                        }
                    }
                }
            }
        }

        item {
            when (aiTutorState) {
                is AiTutorState.Idle -> {}
                is AiTutorState.Thinking -> {
                    Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text("Deep Thinking Mode reasoning...", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
                is AiTutorState.Streaming -> {
                    Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Streaming Derivation...", style = MaterialTheme.typography.labelLarge, color = sciColors.solverAccent)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(aiTutorState.text, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
                is AiTutorState.Success -> {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, sciColors.solverAccent.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Deep Think Solution", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = sciColors.solverAccent)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(aiTutorState.text, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
                is AiTutorState.Error -> {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.errorContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = aiTutorState.message,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            }
        }
    }
    }
}
