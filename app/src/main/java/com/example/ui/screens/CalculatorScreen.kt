package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AppSettings
import com.example.engine.AngleUnit
import com.example.engine.ComplexNumberEngine
import com.example.engine.ComplexValue
import com.example.engine.MathExpressionEngine
import com.example.engine.NumberAnalysis
import com.example.engine.SolutionResult
import com.example.ui.CalculatorUiState
import com.example.ui.components.SolutionResultCard
import com.example.ui.components.triggerKeyFeedback
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalScientificColors
import kotlinx.coroutines.delay

enum class CalculatorMode(val title: String) {
    BASIC("Basic"),
    SCIENTIFIC("Scientific"),
    FRACTIONS("Fractions & Numbers"),
    COMPLEX("Complex & Polar")
}

@Composable
fun CalculatorScreen(
    initialMode: CalculatorMode,
    calcState: CalculatorUiState,
    settings: AppSettings,
    onAppendToken: (String) -> Unit,
    onToggleSign: () -> Unit,
    onDeleteLast: () -> Unit,
    onClearAll: () -> Unit,
    onEvaluate: (String) -> Unit,
    onToggleSecond: () -> Unit,
    onToggleAngleUnit: () -> Unit,
    onMemoryClear: () -> Unit,
    onMemoryRecall: () -> Unit,
    onMemoryAdd: () -> Unit,
    onMemorySubtract: () -> Unit,
    onSaveHistory: (String, String, String, String) -> Unit
) {
    var selectedTab by remember(initialMode) { mutableIntStateOf(initialMode.ordinal) }
    var showConstantsDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            edgePadding = 12.dp,
            containerColor = MaterialTheme.colorScheme.surface,
            divider = { HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant) }
        ) {
            CalculatorMode.entries.forEachIndexed { idx, mode ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = {
                        Text(
                            text = mode.title,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (selectedTab == idx) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1
                        )
                    },
                    modifier = Modifier.testTag("calc_tab_${mode.name.lowercase()}")
                )
            }
        }

        when (CalculatorMode.entries[selectedTab]) {
            CalculatorMode.BASIC -> StandardKeypadPane(
                isScientific = false,
                calcState = calcState,
                settings = settings,
                onAppendToken = onAppendToken,
                onToggleSign = onToggleSign,
                onDeleteLast = onDeleteLast,
                onClearAll = onClearAll,
                onEvaluate = { onEvaluate("Basic") },
                onToggleSecond = onToggleSecond,
                onToggleAngleUnit = onToggleAngleUnit,
                onMemoryClear = onMemoryClear,
                onMemoryRecall = onMemoryRecall,
                onMemoryAdd = onMemoryAdd,
                onMemorySubtract = onMemorySubtract,
                onOpenConstants = { showConstantsDialog = true }
            )
            CalculatorMode.SCIENTIFIC -> StandardKeypadPane(
                isScientific = true,
                calcState = calcState,
                settings = settings,
                onAppendToken = onAppendToken,
                onToggleSign = onToggleSign,
                onDeleteLast = onDeleteLast,
                onClearAll = onClearAll,
                onEvaluate = { onEvaluate("Scientific") },
                onToggleSecond = onToggleSecond,
                onToggleAngleUnit = onToggleAngleUnit,
                onMemoryClear = onMemoryClear,
                onMemoryRecall = onMemoryRecall,
                onMemoryAdd = onMemoryAdd,
                onMemorySubtract = onMemorySubtract,
                onOpenConstants = { showConstantsDialog = true }
            )
            CalculatorMode.FRACTIONS -> FractionsAndNumberToolsPane(
                onSaveHistory = onSaveHistory
            )
            CalculatorMode.COMPLEX -> ComplexCalculatorPane(
                angleUnit = settings.angleUnit,
                onSaveHistory = onSaveHistory
            )
        }
    }

    if (showConstantsDialog) {
        AlertDialog(
            onDismissRequest = { showConstantsDialog = false },
            title = {
                Text(
                    "Scientific Constants",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                LazyColumn(
                    modifier = Modifier.heightIn(max = 380.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(MathExpressionEngine.scientificConstants) { c ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    onAppendToken(c.symbol)
                                    showConstantsDialog = false
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        "${c.symbol} — ${c.name}",
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    Text(
                                        "${c.displayValue} ${c.unit}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontFamily = JetBrainsMonoFamily,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Text(
                                        "Insert",
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        style = MaterialTheme.typography.labelMedium,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showConstantsDialog = false }) { Text("Close") }
            }
        )
    }
}

@Composable
private fun StandardKeypadPane(
    isScientific: Boolean,
    calcState: CalculatorUiState,
    settings: AppSettings,
    onAppendToken: (String) -> Unit,
    onToggleSign: () -> Unit,
    onDeleteLast: () -> Unit,
    onClearAll: () -> Unit,
    onEvaluate: () -> Unit,
    onToggleSecond: () -> Unit,
    onToggleAngleUnit: () -> Unit,
    onMemoryClear: () -> Unit,
    onMemoryRecall: () -> Unit,
    onMemoryAdd: () -> Unit,
    onMemorySubtract: () -> Unit,
    onOpenConstants: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val view = LocalView.current

    fun press(action: () -> Unit) {
        triggerKeyFeedback(settings.hapticEnabled, settings.soundEnabled, haptic, view)
        action()
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        val isLandscape = maxWidth > maxHeight && maxWidth >= 520.dp
        val isCompactPortrait = !isLandscape && maxHeight < (if (isScientific) 690.dp else 520.dp)

        if (isLandscape) {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(0.44f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CalculatorDisplayCard(
                        isScientific = isScientific,
                        calcState = calcState,
                        settings = settings,
                        compactMode = true,
                        onToggleAngleUnit = { press(onToggleAngleUnit) },
                        onInsertAns = { press { onAppendToken("Ans") } },
                        onOpenConstants = onOpenConstants
                    )
                    QuickFunctionStrip(
                        onToken = { tok -> press { onAppendToken(tok) } }
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(0.56f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (isScientific) {
                        ScientificFunctionGrid(
                            isSecondFunc = calcState.isSecondFunc,
                            keyHeight = 48.dp,
                            onPress = ::press,
                            onToggleSecond = onToggleSecond,
                            onMemoryClear = onMemoryClear,
                            onMemoryRecall = onMemoryRecall,
                            onMemoryAdd = onMemoryAdd,
                            onMemorySubtract = onMemorySubtract,
                            onAppendToken = onAppendToken
                        )
                    }
                    CoreNumericKeypad(
                        keyHeight = 48.dp,
                        rowSpacing = 6.dp,
                        onPress = ::press,
                        onAppendToken = onAppendToken,
                        onToggleSign = onToggleSign,
                        onDeleteLast = onDeleteLast,
                        onClearAll = onClearAll,
                        onEvaluate = onEvaluate
                    )
                }
            }
        } else {
            val coreKeyHeight = when {
                isScientific && maxHeight >= 780.dp -> 54.dp
                isScientific -> 48.dp
                maxHeight >= 720.dp -> 62.dp
                maxHeight >= 600.dp -> 54.dp
                else -> 48.dp
            }
            val sciKeyHeight = 48.dp
            val containerModifier = if (isCompactPortrait) {
                Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp)
                    .align(Alignment.Center)
                    .verticalScroll(rememberScrollState())
            } else {
                Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp)
                    .align(Alignment.Center)
            }

            Column(
                modifier = containerModifier,
                verticalArrangement = if (isCompactPortrait) Arrangement.spacedBy(8.dp) else Arrangement.SpaceBetween
            ) {
                CalculatorDisplayCard(
                    isScientific = isScientific,
                    calcState = calcState,
                    settings = settings,
                    compactMode = isCompactPortrait,
                    onToggleAngleUnit = { press(onToggleAngleUnit) },
                    onInsertAns = { press { onAppendToken("Ans") } },
                    onOpenConstants = onOpenConstants
                )

                QuickFunctionStrip(
                    onToken = { tok -> press { onAppendToken(tok) } }
                )

                if (isScientific) {
                    ScientificFunctionGrid(
                        isSecondFunc = calcState.isSecondFunc,
                        keyHeight = sciKeyHeight,
                        onPress = ::press,
                        onToggleSecond = onToggleSecond,
                        onMemoryClear = onMemoryClear,
                        onMemoryRecall = onMemoryRecall,
                        onMemoryAdd = onMemoryAdd,
                        onMemorySubtract = onMemorySubtract,
                        onAppendToken = onAppendToken
                    )
                }

                CoreNumericKeypad(
                    keyHeight = coreKeyHeight,
                    rowSpacing = if (isScientific) 6.dp else 8.dp,
                    onPress = ::press,
                    onAppendToken = onAppendToken,
                    onToggleSign = onToggleSign,
                    onDeleteLast = onDeleteLast,
                    onClearAll = onClearAll,
                    onEvaluate = onEvaluate
                )
            }
        }
    }
}

@Composable
private fun CalculatorDisplayCard(
    isScientific: Boolean,
    calcState: CalculatorUiState,
    settings: AppSettings,
    compactMode: Boolean,
    onToggleAngleUnit: () -> Unit,
    onInsertAns: () -> Unit,
    onOpenConstants: () -> Unit
) {
    val sciColors = LocalScientificColors.current
    val clipboard = LocalClipboardManager.current
    var copiedFeedback by remember { mutableStateOf(false) }

    val exprScroll = rememberScrollState()
    val resultScroll = rememberScrollState()

    LaunchedEffect(calcState.expression) {
        exprScroll.animateScrollTo(exprScroll.maxValue)
    }
    LaunchedEffect(calcState.displayResult, calcState.livePreview) {
        resultScroll.scrollTo(resultScroll.maxValue)
    }
    LaunchedEffect(copiedFeedback) {
        if (copiedFeedback) {
            delay(1400)
            copiedFeedback = false
        }
    }

    val fracVal = remember(calcState.displayResult) {
        calcState.displayResult.toDoubleOrNull()?.let { d ->
            val fr = MathExpressionEngine.decimalToFraction(d)
            if (fr.denominator in 2..1000) fr.formatImproper() else null
        }
    }

    val mainText = calcState.errorMessage ?: if (calcState.livePreview.isNotBlank() && !calcState.justEvaluated) {
        "= ${calcState.livePreview}"
    } else {
        calcState.displayResult
    }

    val exprFontSize = when {
        calcState.expression.length > 32 -> 18.sp
        calcState.expression.length > 20 -> 21.sp
        else -> 25.sp
    }

    val resultFontSize = when {
        calcState.errorMessage != null -> 18.sp
        mainText.length > 18 -> 24.sp
        mainText.length > 12 -> 30.sp
        compactMode -> 34.sp
        else -> 40.sp
    }

    Card(
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, sciColors.keyBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(listOf(sciColors.displayGlowStart, sciColors.displayGlowEnd)))
                .padding(horizontal = 16.dp, vertical = if (compactMode) 10.dp else 14.dp)
        ) {
            // Top Status Indicators & Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onToggleAngleUnit)
                            .testTag("calc_angle_toggle")
                    ) {
                        Text(
                            text = settings.angleUnit.label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }

                    if (calcState.lastAns != 0.0 || calcState.justEvaluated) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f),
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(onClick = onInsertAns)
                                .testTag("calc_ans_indicator")
                        ) {
                            Text(
                                text = "Ans ${MathExpressionEngine.formatResult(calcState.lastAns, 4)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                            )
                        }
                    }

                    if (calcState.hasMemory) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Text(
                                text = "M=${MathExpressionEngine.formatResult(calcState.memory, 4)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                            )
                        }
                    }

                    if (fracVal != null) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.tertiaryContainer
                        ) {
                            Text(
                                text = "Frac: $fracVal",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                            )
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isScientific) {
                        IconButton(
                            onClick = onOpenConstants,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("open_constants_button")
                        ) {
                            Icon(
                                Icons.Filled.Science,
                                contentDescription = "Scientific Constants",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    AnimatedVisibility(visible = copiedFeedback, enter = fadeIn(), exit = fadeOut()) {
                        Text(
                            text = "Copied",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.padding(end = 2.dp)
                        )
                    }
                    IconButton(
                        onClick = {
                            clipboard.setText(AnnotatedString(calcState.displayResult))
                            copiedFeedback = true
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("copy_calc_result")
                    ) {
                        Icon(
                            imageVector = if (copiedFeedback) Icons.Filled.Check else Icons.Filled.ContentCopy,
                            contentDescription = "Copy result",
                            tint = if (copiedFeedback) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(if (compactMode) 4.dp else 8.dp))

            // Expression Input Display
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(exprScroll),
                contentAlignment = Alignment.CenterEnd
            ) {
                Text(
                    text = calcState.expression.ifEmpty { "0" },
                    style = MaterialTheme.typography.titleLarge.copy(fontSize = exprFontSize),
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Medium,
                    color = if (calcState.expression.isEmpty()) {
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    textAlign = TextAlign.End,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.testTag("calc_expression_text")
                )
            }

            if (calcState.livePreview.isNotBlank() && !calcState.justEvaluated && calcState.errorMessage == null) {
                Text(
                    text = "Preview",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.78f),
                    textAlign = TextAlign.End,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(if (compactMode) 6.dp else 10.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))
            Spacer(modifier = Modifier.height(if (compactMode) 6.dp else 10.dp))

            // Primary Final Result Display
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(resultScroll),
                contentAlignment = Alignment.CenterEnd
            ) {
                Text(
                    text = mainText,
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = resultFontSize,
                        lineHeight = (resultFontSize.value + 6f).sp
                    ),
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                    color = when {
                        calcState.errorMessage != null -> MaterialTheme.colorScheme.error
                        calcState.livePreview.isNotBlank() && !calcState.justEvaluated -> MaterialTheme.colorScheme.primary
                        else -> MaterialTheme.colorScheme.onSurface
                    },
                    textAlign = TextAlign.End,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.testTag("calc_result_text")
                )
            }
        }
    }
}

@Composable
private fun QuickFunctionStrip(
    onToken: (String) -> Unit
) {
    val sciColors = LocalScientificColors.current
    val quickTokens = remember {
        listOf(
            "x²" to "^2",
            "x³" to "^3",
            "√" to "sqrt(",
            "∛" to "cbrt(",
            "1/x" to "^(-1)",
            "mod" to " mod ",
            "π" to "π",
            "Ans" to "Ans"
        )
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        quickTokens.forEach { (label, tok) ->
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = sciColors.functionKey,
                border = BorderStroke(1.dp, sciColors.keyBorder),
                modifier = Modifier
                    .heightIn(min = 38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onToken(tok) }
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun ScientificFunctionGrid(
    isSecondFunc: Boolean,
    keyHeight: Dp,
    onPress: (() -> Unit) -> Unit,
    onToggleSecond: () -> Unit,
    onMemoryClear: () -> Unit,
    onMemoryRecall: () -> Unit,
    onMemoryAdd: () -> Unit,
    onMemorySubtract: () -> Unit,
    onAppendToken: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            SmallSciKey(if (isSecondFunc) "2nd*" else "2nd", Modifier.weight(1f).height(keyHeight), active = isSecondFunc, tag = "sci_2nd") { onPress(onToggleSecond) }
            SmallSciKey("MC", Modifier.weight(1f).height(keyHeight), tag = "sci_mc") { onPress(onMemoryClear) }
            SmallSciKey("MR", Modifier.weight(1f).height(keyHeight), tag = "sci_mr") { onPress(onMemoryRecall) }
            SmallSciKey("M+", Modifier.weight(1f).height(keyHeight), tag = "sci_mplus") { onPress(onMemoryAdd) }
            SmallSciKey("M−", Modifier.weight(1f).height(keyHeight), tag = "sci_mminus") { onPress(onMemorySubtract) }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            SmallSciKey(if (isSecondFunc) "asin" else "sin", Modifier.weight(1f).height(keyHeight), tag = "sci_sin") { onPress { onAppendToken(if (isSecondFunc) "asin(" else "sin(") } }
            SmallSciKey(if (isSecondFunc) "acos" else "cos", Modifier.weight(1f).height(keyHeight), tag = "sci_cos") { onPress { onAppendToken(if (isSecondFunc) "acos(" else "cos(") } }
            SmallSciKey(if (isSecondFunc) "atan" else "tan", Modifier.weight(1f).height(keyHeight), tag = "sci_tan") { onPress { onAppendToken(if (isSecondFunc) "atan(" else "tan(") } }
            SmallSciKey(if (isSecondFunc) "10ˣ" else "log", Modifier.weight(1f).height(keyHeight), tag = "sci_log") { onPress { onAppendToken(if (isSecondFunc) "10^(" else "log(") } }
            SmallSciKey(if (isSecondFunc) "eˣ" else "ln", Modifier.weight(1f).height(keyHeight), tag = "sci_ln") { onPress { onAppendToken(if (isSecondFunc) "exp(" else "ln(") } }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            SmallSciKey(if (isSecondFunc) "asinh" else "sinh", Modifier.weight(1f).height(keyHeight)) { onPress { onAppendToken(if (isSecondFunc) "asinh(" else "sinh(") } }
            SmallSciKey(if (isSecondFunc) "acosh" else "cosh", Modifier.weight(1f).height(keyHeight)) { onPress { onAppendToken(if (isSecondFunc) "acosh(" else "cosh(") } }
            SmallSciKey(if (isSecondFunc) "atanh" else "tanh", Modifier.weight(1f).height(keyHeight)) { onPress { onAppendToken(if (isSecondFunc) "atanh(" else "tanh(") } }
            SmallSciKey("xʸ", Modifier.weight(1f).height(keyHeight)) { onPress { onAppendToken("^") } }
            SmallSciKey("ⁿ√x", Modifier.weight(1f).height(keyHeight)) { onPress { onAppendToken("root(") } }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            SmallSciKey("x!", Modifier.weight(1f).height(keyHeight)) { onPress { onAppendToken("!") } }
            SmallSciKey("nPr", Modifier.weight(1f).height(keyHeight)) { onPress { onAppendToken("nPr(") } }
            SmallSciKey("nCr", Modifier.weight(1f).height(keyHeight)) { onPress { onAppendToken("nCr(") } }
            SmallSciKey("|x|", Modifier.weight(1f).height(keyHeight)) { onPress { onAppendToken("abs(") } }
            SmallSciKey(",", Modifier.weight(1f).height(keyHeight)) { onPress { onAppendToken(",") } }
        }
    }
}

@Composable
private fun CoreNumericKeypad(
    keyHeight: Dp,
    rowSpacing: Dp,
    onPress: (() -> Unit) -> Unit,
    onAppendToken: (String) -> Unit,
    onToggleSign: () -> Unit,
    onDeleteLast: () -> Unit,
    onClearAll: () -> Unit,
    onEvaluate: () -> Unit
) {
    val sciColors = LocalScientificColors.current

    Column(verticalArrangement = Arrangement.spacedBy(rowSpacing)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CalcButton("AC", sciColors.clearKey, MaterialTheme.colorScheme.error, Modifier.weight(1f).height(keyHeight), "key_ac") { onPress(onClearAll) }
            CalcButton("(", sciColors.functionKey, MaterialTheme.colorScheme.onSurface, Modifier.weight(1f).height(keyHeight), "key_lparen") { onPress { onAppendToken("(") } }
            CalcButton(")", sciColors.functionKey, MaterialTheme.colorScheme.onSurface, Modifier.weight(1f).height(keyHeight), "key_rparen") { onPress { onAppendToken(")") } }
            CalcButton("%", sciColors.functionKey, MaterialTheme.colorScheme.primary, Modifier.weight(1f).height(keyHeight), "key_percent") { onPress { onAppendToken("%") } }
            CalcButton("÷", sciColors.operatorKey, MaterialTheme.colorScheme.primary, Modifier.weight(1f).height(keyHeight), "key_div") { onPress { onAppendToken("÷") } }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CalcButton("7", sciColors.digitKey, MaterialTheme.colorScheme.onSurface, Modifier.weight(1f).height(keyHeight), "key_7") { onPress { onAppendToken("7") } }
            CalcButton("8", sciColors.digitKey, MaterialTheme.colorScheme.onSurface, Modifier.weight(1f).height(keyHeight), "key_8") { onPress { onAppendToken("8") } }
            CalcButton("9", sciColors.digitKey, MaterialTheme.colorScheme.onSurface, Modifier.weight(1f).height(keyHeight), "key_9") { onPress { onAppendToken("9") } }
            CalcButton("e", sciColors.functionKey, MaterialTheme.colorScheme.secondary, Modifier.weight(1f).height(keyHeight), "key_e") { onPress { onAppendToken("e") } }
            CalcButton("×", sciColors.operatorKey, MaterialTheme.colorScheme.primary, Modifier.weight(1f).height(keyHeight), "key_mul") { onPress { onAppendToken("×") } }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CalcButton("4", sciColors.digitKey, MaterialTheme.colorScheme.onSurface, Modifier.weight(1f).height(keyHeight), "key_4") { onPress { onAppendToken("4") } }
            CalcButton("5", sciColors.digitKey, MaterialTheme.colorScheme.onSurface, Modifier.weight(1f).height(keyHeight), "key_5") { onPress { onAppendToken("5") } }
            CalcButton("6", sciColors.digitKey, MaterialTheme.colorScheme.onSurface, Modifier.weight(1f).height(keyHeight), "key_6") { onPress { onAppendToken("6") } }
            CalcButton("+/-", sciColors.functionKey, MaterialTheme.colorScheme.onSurface, Modifier.weight(1f).height(keyHeight), "key_neg") { onPress(onToggleSign) }
            CalcButton("−", sciColors.operatorKey, MaterialTheme.colorScheme.primary, Modifier.weight(1f).height(keyHeight), "key_sub") { onPress { onAppendToken("−") } }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CalcButton("1", sciColors.digitKey, MaterialTheme.colorScheme.onSurface, Modifier.weight(1f).height(keyHeight), "key_1") { onPress { onAppendToken("1") } }
            CalcButton("2", sciColors.digitKey, MaterialTheme.colorScheme.onSurface, Modifier.weight(1f).height(keyHeight), "key_2") { onPress { onAppendToken("2") } }
            CalcButton("3", sciColors.digitKey, MaterialTheme.colorScheme.onSurface, Modifier.weight(1f).height(keyHeight), "key_3") { onPress { onAppendToken("3") } }
            CalcButton("E", sciColors.functionKey, MaterialTheme.colorScheme.secondary, Modifier.weight(1f).height(keyHeight), "key_sci_e") { onPress { onAppendToken("E") } }
            CalcButton("+", sciColors.operatorKey, MaterialTheme.colorScheme.primary, Modifier.weight(1f).height(keyHeight), "key_add") { onPress { onAppendToken("+") } }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CalcButton("0", sciColors.digitKey, MaterialTheme.colorScheme.onSurface, Modifier.weight(1.55f).height(keyHeight), "key_0") { onPress { onAppendToken("0") } }
            CalcButton(".", sciColors.digitKey, MaterialTheme.colorScheme.onSurface, Modifier.weight(1f).height(keyHeight), "key_dot") { onPress { onAppendToken(".") } }
            DeleteCalcButton(
                bgColor = sciColors.clearKey,
                borderColor = MaterialTheme.colorScheme.error.copy(alpha = 0.25f),
                modifier = Modifier.weight(1f).height(keyHeight),
                onClick = { onPress(onDeleteLast) }
            )
            CalcButton(
                label = "=",
                bgColor = sciColors.equalsKey,
                fgColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.weight(1.45f).height(keyHeight),
                tag = "key_eq",
                isPrimaryEquals = true
            ) { onPress(onEvaluate) }
        }
    }
}

@Composable
private fun CalcButton(
    label: String,
    bgColor: Color,
    fgColor: Color,
    modifier: Modifier,
    tag: String,
    isPrimaryEquals: Boolean = false,
    onClick: () -> Unit
) {
    val sciColors = LocalScientificColors.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "calc_key_scale"
    )

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = bgColor,
        border = if (isPrimaryEquals) null else BorderStroke(1.dp, sciColors.keyBorder),
        shadowElevation = if (isPressed) 0.dp else if (isPrimaryEquals) 5.dp else 2.dp,
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(18.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(),
                onClick = onClick
            )
            .testTag(tag)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = if (label.length > 2) 16.sp else 21.sp
                ),
                fontFamily = JetBrainsMonoFamily,
                fontWeight = if (isPrimaryEquals) FontWeight.Bold else FontWeight.SemiBold,
                color = fgColor,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun DeleteCalcButton(
    bgColor: Color,
    borderColor: Color,
    modifier: Modifier,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "del_key_scale"
    )

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = bgColor,
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = if (isPressed) 0.dp else 2.dp,
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(18.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(),
                onClick = onClick
            )
            .testTag("key_del")
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.Backspace,
                contentDescription = "Delete last",
                tint = MaterialTheme.colorScheme.error
            )
        }
    }
}

@Composable
private fun SmallSciKey(
    label: String,
    modifier: Modifier,
    active: Boolean = false,
    tag: String? = null,
    onClick: () -> Unit
) {
    val sciColors = LocalScientificColors.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "sci_key_scale"
    )

    Surface(
        shape = RoundedCornerShape(13.dp),
        color = if (active) MaterialTheme.colorScheme.primaryContainer else sciColors.functionKey,
        border = BorderStroke(
            1.dp,
            if (active) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f) else sciColors.keyBorder
        ),
        shadowElevation = if (isPressed) 0.dp else 1.dp,
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(13.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(),
                onClick = onClick
            )
            .let { if (tag != null) it.testTag(tag) else it }
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 2.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.SemiBold,
                color = if (active) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Clip
            )
        }
    }
}

@Composable
private fun FractionsAndNumberToolsPane(
    onSaveHistory: (String, String, String, String) -> Unit
) {
    var w1 by remember { mutableStateOf("1") }
    var n1 by remember { mutableStateOf("1") }
    var d1 by remember { mutableStateOf("2") }
    var op by remember { mutableStateOf("+") }
    var w2 by remember { mutableStateOf("0") }
    var n2 by remember { mutableStateOf("3") }
    var d2 by remember { mutableStateOf("4") }
    var fracSolution by remember { mutableStateOf<SolutionResult?>(null) }
    var fracError by remember { mutableStateOf<String?>(null) }

    var decInput by remember { mutableStateOf("0.625") }
    var sigFigCount by remember { mutableStateOf("3") }
    var numberInput by remember { mutableStateOf("360") }
    var hcfInputB by remember { mutableStateOf("480") }
    var numberAnalysis by remember { mutableStateOf<NumberAnalysis?>(MathExpressionEngine.analyzeNumber(360)) }

    var basePrice by remember { mutableStateOf("1200") }
    var pctChange by remember { mutableStateOf("15") }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Mixed & Improper Fraction Arithmetic", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(w1, { w1 = it }, label = { Text("Whole 1") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                            OutlinedTextField(n1, { n1 = it }, label = { Text("Num 1") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                            OutlinedTextField(d1, { d1 = it }, label = { Text("Den 1") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("+", "-", "×", "÷").forEach { symbol ->
                                FilterChip(
                                    selected = op == symbol,
                                    onClick = { op = symbol },
                                    label = { Text(symbol, fontFamily = JetBrainsMonoFamily) }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(w2, { w2 = it }, label = { Text("Whole 2") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                            OutlinedTextField(n2, { n2 = it }, label = { Text("Num 2") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                            OutlinedTextField(d2, { d2 = it }, label = { Text("Den 2") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = {
                                val res = MathExpressionEngine.operateFractions(
                                    w1.toLongOrNull() ?: 0L,
                                    n1.toLongOrNull() ?: 0L,
                                    d1.toLongOrNull() ?: 1L,
                                    op,
                                    w2.toLongOrNull() ?: 0L,
                                    n2.toLongOrNull() ?: 0L,
                                    d2.toLongOrNull() ?: 1L
                                )
                                res.fold(
                                    onSuccess = { (fr, steps) ->
                                        val dec = fr.sign * fr.improperNum.toDouble() / fr.denominator.toDouble()
                                        val sol = SolutionResult(
                                            title = "Fraction Result",
                                            formulaUsed = "Common Denominator / Reciprocal & GCD Reduction",
                                            exactAnswer = "Mixed: ${fr.formatMixed()}  |  Improper: ${fr.formatImproper()}",
                                            decimalAnswer = "Decimal: ${MathExpressionEngine.formatResult(dec, 6)}",
                                            steps = steps
                                        )
                                        fracSolution = sol
                                        fracError = null
                                        onSaveHistory("${w1}_${n1}/$d1 $op ${w2}_${n2}/$d2", fr.formatMixed(), "Fractions", "")
                                    },
                                    onFailure = { fracError = it.message; fracSolution = null }
                                )
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("calc_fraction_btn")
                        ) { Text("Calculate Fraction", fontWeight = FontWeight.SemiBold) }
                        if (fracError != null) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(fracError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                        }
                        fracSolution?.let {
                            Spacer(modifier = Modifier.height(12.dp))
                            SolutionResultCard(it)
                        }
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Decimal ↔ Fraction, Sig Figs & Scientific Notation", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(decInput, { decInput = it }, label = { Text("Number / Decimal") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(2f))
                            OutlinedTextField(sigFigCount, { sigFigCount = it }, label = { Text("Sig Figs") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                        }
                        val parsedDec = decInput.toDoubleOrNull()
                        if (parsedDec != null) {
                            val fr = MathExpressionEngine.decimalToFraction(parsedDec)
                            val sf = sigFigCount.toIntOrNull()?.coerceIn(1, 10) ?: 3
                            Spacer(modifier = Modifier.height(10.dp))
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("Improper: ${fr.formatImproper()}  |  Mixed: ${fr.formatMixed()}", fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
                                    Text("Sig Figs ($sf): ${MathExpressionEngine.roundToSignificantFigures(parsedDec, sf)}", fontFamily = JetBrainsMonoFamily, style = MaterialTheme.typography.bodyMedium)
                                    Text("Scientific: ${MathExpressionEngine.toScientificNotation(parsedDec, sf)}", fontFamily = JetBrainsMonoFamily, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("HCF/GCD, LCM, Primes, Factors & Bases", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(numberInput, { numberInput = it }, label = { Text("Integer A") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                            OutlinedTextField(hcfInputB, { hcfInputB = it }, label = { Text("Integer B") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = {
                                numberInput.toLongOrNull()?.let {
                                    numberAnalysis = MathExpressionEngine.analyzeNumber(it)
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) { Text("Analyze A & Compute HCF/LCM(A, B)", fontWeight = FontWeight.SemiBold) }
                        val aLong = numberInput.toLongOrNull()
                        val bLong = hcfInputB.toLongOrNull()
                        if (aLong != null && bLong != null) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                "HCF/GCD($aLong, $bLong) = ${MathExpressionEngine.gcd(aLong, bLong)}   |   LCM = ${MathExpressionEngine.lcm(aLong, bLong)}",
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        numberAnalysis?.let { info ->
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Prime: ${if (info.isPrime) "Yes (Prime)" else "No (Composite / Unit)"}", fontWeight = FontWeight.SemiBold)
                            Text("Prime Factors: ${info.primeFactors}", fontFamily = JetBrainsMonoFamily)
                            Text("Factors (${info.factors.size}): ${info.factors.take(16).joinToString(", ")}${if (info.factors.size > 16) "..." else ""}", style = MaterialTheme.typography.bodySmall)
                            Text("Multiples: ${info.multiples.joinToString(", ")}", style = MaterialTheme.typography.bodySmall)
                            Text("BIN: ${info.binary}  |  OCT: ${info.octal}  |  HEX: ${info.hex}", fontFamily = JetBrainsMonoFamily, style = MaterialTheme.typography.bodySmall)
                            Text("x²=${info.square}, x³=${info.cube}, √x=${info.sqrt}, 1/x=${info.reciprocal}", fontFamily = JetBrainsMonoFamily, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Percentage Increase/Decrease, Discount & Profit", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(basePrice, { basePrice = it }, label = { Text("Original Value") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                            OutlinedTextField(pctChange, { pctChange = it }, label = { Text("Percent (%)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                        }
                        val v = basePrice.toDoubleOrNull()
                        val p = pctChange.toDoubleOrNull()
                        if (v != null && p != null) {
                            val delta = v * p / 100.0
                            Spacer(modifier = Modifier.height(10.dp))
                            Text("Amount ($p% of $v): ${MathExpressionEngine.formatResult(delta, 4)}", fontFamily = JetBrainsMonoFamily)
                            Text("Increase / Profit (+$p%): ${MathExpressionEngine.formatResult(v + delta, 4)}", fontFamily = JetBrainsMonoFamily, color = MaterialTheme.colorScheme.tertiary, fontWeight = FontWeight.SemiBold)
                            Text("Discount / Decrease (-$p%): ${MathExpressionEngine.formatResult(v - delta, 4)}", fontFamily = JetBrainsMonoFamily, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ComplexCalculatorPane(
    angleUnit: AngleUnit,
    onSaveHistory: (String, String, String, String) -> Unit
) {
    var aReal by remember { mutableStateOf("3") }
    var aImag by remember { mutableStateOf("4") }
    var bReal by remember { mutableStateOf("1") }
    var bImag by remember { mutableStateOf("-2") }
    var op by remember { mutableStateOf("+") }
    var polarR by remember { mutableStateOf("5") }
    var polarTheta by remember { mutableStateOf("53.13") }
    var sol by remember { mutableStateOf<SolutionResult?>(null) }
    var err by remember { mutableStateOf<String?>(null) }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Complex Arithmetic (z₁ = a + bi, z₂ = c + di)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(aReal, { aReal = it }, label = { Text("a (Real z₁)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                            OutlinedTextField(aImag, { aImag = it }, label = { Text("b (Imag z₁)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("+", "-", "×", "÷").forEach { symbol ->
                                FilterChip(selected = op == symbol, onClick = { op = symbol }, label = { Text(symbol, fontFamily = JetBrainsMonoFamily) })
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(bReal, { bReal = it }, label = { Text("c (Real z₂)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                            OutlinedTextField(bImag, { bImag = it }, label = { Text("d (Imag z₂)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = {
                                val z1 = ComplexValue(aReal.toDoubleOrNull() ?: 0.0, aImag.toDoubleOrNull() ?: 0.0)
                                val z2 = ComplexValue(bReal.toDoubleOrNull() ?: 0.0, bImag.toDoubleOrNull() ?: 0.0)
                                ComplexNumberEngine.operate(z1, z2, op, angleUnit).fold(
                                    onSuccess = {
                                        sol = it
                                        err = null
                                        onSaveHistory("(${ComplexNumberEngine.formatRect(z1)}) $op (${ComplexNumberEngine.formatRect(z2)})", it.exactAnswer, "Complex", "")
                                    },
                                    onFailure = { err = it.message; sol = null }
                                )
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) { Text("Compute Complex Result", fontWeight = FontWeight.SemiBold) }
                        if (err != null) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(err!!, color = MaterialTheme.colorScheme.error)
                        }
                        sol?.let {
                            Spacer(modifier = Modifier.height(12.dp))
                            SolutionResultCard(it)
                        }
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Polar (r ∠ θ) → Rectangular (a + bi)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(polarR, { polarR = it }, label = { Text("Magnitude r") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                            OutlinedTextField(polarTheta, { polarTheta = it }, label = { Text("Angle θ (${angleUnit.label})") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                        }
                        val rVal = polarR.toDoubleOrNull()
                        val tVal = polarTheta.toDoubleOrNull()
                        if (rVal != null && tVal != null) {
                            val rect = ComplexNumberEngine.fromPolar(rVal, tVal, angleUnit)
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                "Rectangular: ${ComplexNumberEngine.formatRect(rect, 6)}",
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}
