package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarOutline
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AppSettings
import com.example.engine.AngleUnit
import com.example.engine.AppLanguage
import com.example.engine.FormulaItem
import com.example.engine.FormulaLibraryData
import com.example.engine.GraphPlotterEngine
import com.example.engine.MathExpressionEngine
import com.example.engine.UnitConverterEngine
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalScientificColors

@Composable
fun FormulaLibraryScreen(
    settings: AppSettings,
    favoriteIds: Set<String>,
    onToggleFavorite: (String) -> Unit,
    onSaveHistory: (String, String, String, String) -> Unit
) {
    var search by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var favoritesOnly by remember { mutableStateOf(false) }

    val filtered = remember(search, selectedCategory, favoritesOnly, favoriteIds) {
        FormulaLibraryData.formulas.filter { item ->
            val catOk = selectedCategory == "All" || item.category == selectedCategory
            val favOk = !favoritesOnly || item.id in favoriteIds
            val q = search.trim()
            val qOk = q.isEmpty() ||
                item.name.contains(q, ignoreCase = true) ||
                item.category.contains(q, ignoreCase = true) ||
                item.expression.contains(q, ignoreCase = true) ||
                item.explanation.contains(q, ignoreCase = true)
            catOk && favOk && qOk
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    placeholder = { Text("Search 70+ formulas, subjects, keywords") },
                    singleLine = true,
                    modifier = Modifier.weight(1f).testTag("formula_search_input")
                )
                FilterChip(
                    selected = favoritesOnly,
                    onClick = { favoritesOnly = !favoritesOnly },
                    label = { Icon(Icons.Filled.Star, contentDescription = "Favorites only", modifier = Modifier.size(18.dp)) }
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FormulaLibraryData.categories.forEach { cat ->
                    FilterChip(selected = selectedCategory == cat, onClick = { selectedCategory = cat }, label = { Text(cat) })
                }
            }
        }

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier.fillMaxSize().widthIn(max = 860.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (filtered.isEmpty()) {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                            Text("No formulas matched \"$search\".", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                } else {
                    items(filtered, key = { it.id }) { item ->
                        FormulaCard(
                            item = item,
                            isFavorite = item.id in favoriteIds,
                            language = settings.language,
                            angleUnit = settings.angleUnit,
                            onToggleFavorite = { onToggleFavorite(item.id) },
                            onSaveHistory = onSaveHistory
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FormulaCard(
    item: FormulaItem,
    isFavorite: Boolean,
    language: AppLanguage,
    angleUnit: AngleUnit,
    onToggleFavorite: () -> Unit,
    onSaveHistory: (String, String, String, String) -> Unit
) {
    var expanded by remember(item.id) { mutableStateOf(false) }
    val params = remember(item.id) {
        mutableStateMapOf<String, String>().apply {
            item.defaultParams.forEach { (k, v) -> put(k, MathExpressionEngine.formatResult(v, 6)) }
        }
    }
    var calcResult by remember(item.id) { mutableStateOf<String?>(null) }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth().clickable { expanded = !expanded }
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(item.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(item.category, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                }
                IconButton(onClick = onToggleFavorite, modifier = Modifier.testTag("fav_formula_${item.id}")) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Filled.Star else Icons.Filled.StarOutline,
                        contentDescription = "Favorite formula",
                        tint = if (isFavorite) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f), modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = item.expression,
                    style = MaterialTheme.typography.titleSmall,
                    fontFamily = JetBrainsMonoFamily,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(10.dp)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (language == AppLanguage.UR) item.urduExplanation else item.explanation,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text("Variables: ${item.variables}  •  Units: ${item.units}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("Example: ${item.example}", style = MaterialTheme.typography.labelSmall, fontFamily = JetBrainsMonoFamily, color = MaterialTheme.colorScheme.tertiary)

            if (expanded && item.evalExpression != null && item.defaultParams.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(8.dp))
                Text("Interactive Variable Calculator", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(6.dp))
                item.defaultParams.keys.chunked(2).forEach { pair ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        pair.forEach { key ->
                            OutlinedTextField(
                                value = params[key] ?: "",
                                onValueChange = { params[key] = it },
                                label = { Text(key) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.weight(1f).padding(bottom = 6.dp)
                            )
                        }
                        if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                    }
                }
                Button(
                    onClick = {
                        val vars = params.mapValues { it.value.toDoubleOrNull() ?: 0.0 }
                        MathExpressionEngine.evaluate(item.evalExpression, angleUnit, variables = vars).fold(
                            onSuccess = { v ->
                                val out = MathExpressionEngine.formatResult(v, 7)
                                calcResult = "$out (${item.units})"
                                onSaveHistory("${item.name}: ${item.evalExpression}", calcResult!!, "Formula", item.expression)
                            },
                            onFailure = { calcResult = "Error: ${it.message}" }
                        )
                    },
                    modifier = Modifier.fillMaxWidth().height(46.dp)
                ) { Text("Compute Formula") }
                calcResult?.let {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Result = $it", style = MaterialTheme.typography.titleMedium, fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

@Composable
fun UnitConverterScreen(
    settings: AppSettings,
    onSaveHistory: (String, String, String, String) -> Unit
) {
    var selectedCategory by remember { mutableStateOf(UnitConverterEngine.categories.first()) }
    var fromIndex by remember(selectedCategory) { mutableIntStateOf(0) }
    var toIndex by remember(selectedCategory) { mutableIntStateOf(minOf(2, selectedCategory.units.lastIndex)) }
    var inputText by remember { mutableStateOf("100") }

    val fromUnit = selectedCategory.units[fromIndex.coerceIn(0, selectedCategory.units.lastIndex)]
    val toUnit = selectedCategory.units[toIndex.coerceIn(0, selectedCategory.units.lastIndex)]
    val inputValue = inputText.toDoubleOrNull() ?: 0.0
    val convertedValue = UnitConverterEngine.convert(selectedCategory, inputValue, fromUnit, toUnit)
    val convertedStr = MathExpressionEngine.formatResult(convertedValue, settings.decimalPrecision)

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            UnitConverterEngine.categories.forEach { cat ->
                FilterChip(
                    selected = selectedCategory.id == cat.id,
                    onClick = { selectedCategory = cat },
                    label = { Text(cat.name) },
                    modifier = Modifier.testTag("unit_cat_${cat.id}")
                )
            }
        }

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier.fillMaxSize().widthIn(max = 860.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(selectedCategory.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(10.dp))
                            OutlinedTextField(
                                value = inputText,
                                onValueChange = { inputText = it },
                                label = { Text("Enter value in ${fromUnit.name} (${fromUnit.symbol})") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.fillMaxWidth().testTag("unit_input_field")
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text("From Unit", style = MaterialTheme.typography.labelMedium)
                            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                selectedCategory.units.forEachIndexed { idx, u ->
                                    FilterChip(selected = fromIndex == idx, onClick = { fromIndex = idx }, label = { Text("${u.symbol} (${u.name})") })
                                }
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                                IconButton(
                                    onClick = {
                                        val tmp = fromIndex
                                        fromIndex = toIndex
                                        toIndex = tmp
                                    },
                                    modifier = Modifier.size(48.dp).testTag("unit_swap_btn")
                                ) {
                                    Icon(Icons.Filled.SwapVert, contentDescription = "Swap units", tint = MaterialTheme.colorScheme.primary)
                                }
                            }
                            Text("To Unit", style = MaterialTheme.typography.labelMedium)
                            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                selectedCategory.units.forEachIndexed { idx, u ->
                                    FilterChip(selected = toIndex == idx, onClick = { toIndex = idx }, label = { Text("${u.symbol} (${u.name})") })
                                }
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.primaryContainer, modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text("${inputText.ifEmpty { "0" }} ${fromUnit.symbol} =", style = MaterialTheme.typography.bodyMedium, fontFamily = JetBrainsMonoFamily)
                                    Text(
                                        text = "$convertedStr ${toUnit.symbol}",
                                        style = MaterialTheme.typography.headlineMedium,
                                        fontFamily = JetBrainsMonoFamily,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.testTag("unit_result_text")
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Button(
                                onClick = {
                                    onSaveHistory("$inputText ${fromUnit.symbol} → ${toUnit.symbol}", "$convertedStr ${toUnit.symbol}", "Unit Converter", selectedCategory.name)
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) { Text("Save Conversion to History", fontWeight = FontWeight.SemiBold) }
                        }
                    }
                }

                item {
                    Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("All ${selectedCategory.name} Equivalents", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(8.dp))
                            selectedCategory.units.forEach { target ->
                                val v = UnitConverterEngine.convert(selectedCategory, inputValue, fromUnit, target)
                                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(target.name, style = MaterialTheme.typography.bodyMedium)
                                    Text("${MathExpressionEngine.formatResult(v, 6)} ${target.symbol}", fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GraphPlotterScreen(
    settings: AppSettings
) {
    val plotColors = listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary, MaterialTheme.colorScheme.tertiary)

    var fn1 by remember { mutableStateOf("x^2 - 4") }
    var fn2 by remember { mutableStateOf("2*sin(x)") }
    var fn3 by remember { mutableStateOf("") }
    var showFn2 by remember { mutableStateOf(true) }
    var centerX by remember { mutableDoubleStateOf(0.0) }
    var centerY by remember { mutableDoubleStateOf(0.0) }
    var halfSpan by remember { mutableDoubleStateOf(8.0) }
    var selectedTab by remember { mutableIntStateOf(0) }
    var inspectedX by remember { mutableStateOf<Double?>(null) }

    val xMin = centerX - halfSpan
    val xMax = centerX + halfSpan
    val yMin = centerY - halfSpan
    val yMax = centerY + halfSpan

    val activeFns = listOf(fn1 to true, fn2 to showFn2, fn3 to fn3.isNotBlank())

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        TabRow(selectedTabIndex = selectedTab, containerColor = MaterialTheme.colorScheme.surface) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("2D Graph", fontWeight = FontWeight.SemiBold) })
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Table of Values", fontWeight = FontWeight.SemiBold) })
        }

        if (selectedTab == 0) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp)
            ) {
                val isLandscape = maxWidth > maxHeight && maxWidth >= 560.dp

                val controlsPanel: @Composable (Modifier) -> Unit = { mod ->
                    Column(modifier = mod, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedTextField(
                                    value = fn1,
                                    onValueChange = { fn1 = it },
                                    label = { Text("y₁(x) e.g. x^2 - 4, sin(x)") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("graph_fn1_input")
                                )
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(fn2, { fn2 = it }, label = { Text("y₂(x)") }, singleLine = true, modifier = Modifier.weight(1f))
                                    Switch(checked = showFn2, onCheckedChange = { showFn2 = it })
                                }
                                OutlinedTextField(fn3, { fn3 = it }, label = { Text("y₃(x) optional e.g. ln(x)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "X:[${MathExpressionEngine.formatResult(xMin, 2)}, ${MathExpressionEngine.formatResult(xMax, 2)}] Y:[${MathExpressionEngine.formatResult(yMin, 2)}, ${MathExpressionEngine.formatResult(yMax, 2)}]",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontFamily = JetBrainsMonoFamily
                                )
                                inspectedX?.let { ix ->
                                    val iy = MathExpressionEngine.evaluate(
                                        fn1,
                                        AngleUnit.RAD,
                                        variables = mapOf("x" to ix)
                                    ).getOrNull()
                                    if (iy != null) {
                                        Text(
                                            text = "Trace: (${MathExpressionEngine.formatResult(ix, 3)}, ${MathExpressionEngine.formatResult(iy, 3)})",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontFamily = JetBrainsMonoFamily,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                            Row {
                                IconButton(onClick = { halfSpan = (halfSpan * 0.7).coerceAtLeast(0.5) }, modifier = Modifier.size(48.dp).testTag("graph_zoom_in")) {
                                    Icon(Icons.Filled.ZoomIn, contentDescription = "Zoom in")
                                }
                                IconButton(onClick = { halfSpan = (halfSpan * 1.4).coerceAtMost(200.0) }, modifier = Modifier.size(48.dp).testTag("graph_zoom_out")) {
                                    Icon(Icons.Filled.ZoomOut, contentDescription = "Zoom out")
                                }
                                IconButton(onClick = { centerX = 0.0; centerY = 0.0; halfSpan = 8.0; inspectedX = null }, modifier = Modifier.size(48.dp).testTag("graph_reset")) {
                                    Icon(Icons.Filled.CenterFocusStrong, contentDescription = "Reset view")
                                }
                            }
                        }
                    }
                }

                val gridColor = MaterialTheme.colorScheme.outlineVariant
                val axisColor = MaterialTheme.colorScheme.onSurfaceVariant
                val tickTextColor = MaterialTheme.colorScheme.onSurfaceVariant.toArgb()

                val graphCard: @Composable (Modifier) -> Unit = { mod ->
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = mod
                    ) {
                        Canvas(
                            modifier = Modifier
                                .fillMaxSize()
                                .pointerInput(halfSpan, centerX, centerY) {
                                    detectDragGestures { change, dragAmount ->
                                        change.consume()
                                        val w = size.width.toFloat().coerceAtLeast(1f)
                                        val h = size.height.toFloat().coerceAtLeast(1f)
                                        centerX -= (dragAmount.x / w) * (xMax - xMin)
                                        centerY += (dragAmount.y / h) * (yMax - yMin)
                                    }
                                }
                                .pointerInput(halfSpan, centerX) {
                                    detectTapGestures { offset ->
                                        val w = size.width.toFloat().coerceAtLeast(1f)
                                        inspectedX = xMin + (offset.x / w) * (xMax - xMin)
                                    }
                                }
                        ) {
                            val w = size.width
                            val h = size.height
                            fun toPxX(x: Double): Float = (((x - xMin) / (xMax - xMin)) * w).toFloat()
                            fun toPxY(y: Double): Float = (h - ((y - yMin) / (yMax - yMin)) * h).toFloat()

                            val step = when {
                                halfSpan <= 2.5 -> 0.5
                                halfSpan <= 12.0 -> 2.0
                                halfSpan <= 30.0 -> 5.0
                                else -> 10.0
                            }
                            val textPaint = android.graphics.Paint().apply {
                                color = tickTextColor
                                textSize = 10.sp.toPx()
                                isAntiAlias = true
                            }

                            var gx = kotlin.math.ceil(xMin / step) * step
                            while (gx <= xMax) {
                                val px = toPxX(gx)
                                drawLine(gridColor, Offset(px, 0f), Offset(px, h), strokeWidth = 1f)
                                if (kotlin.math.abs(gx) > 1e-6 && px in 24f..(w - 24f)) {
                                    val labelY = if (0.0 in yMin..yMax) {
                                        toPxY(0.0).coerceIn(28f, h - 10f) + 22f
                                    } else {
                                        h - 10f
                                    }
                                    drawContext.canvas.nativeCanvas.drawText(
                                        MathExpressionEngine.formatResult(gx, 1),
                                        px + 4f,
                                        labelY.coerceAtMost(h - 8f),
                                        textPaint
                                    )
                                }
                                gx += step
                            }
                            var gy = kotlin.math.ceil(yMin / step) * step
                            while (gy <= yMax) {
                                val py = toPxY(gy)
                                drawLine(gridColor, Offset(0f, py), Offset(w, py), strokeWidth = 1f)
                                if (kotlin.math.abs(gy) > 1e-6 && py in 20f..(h - 12f)) {
                                    val labelX = if (0.0 in xMin..xMax) {
                                        toPxX(0.0).coerceIn(8f, w - 50f) + 6f
                                    } else {
                                        10f
                                    }
                                    drawContext.canvas.nativeCanvas.drawText(
                                        MathExpressionEngine.formatResult(gy, 1),
                                        labelX,
                                        py - 4f,
                                        textPaint
                                    )
                                }
                                gy += step
                            }

                            if (0.0 in yMin..yMax) {
                                val y0 = toPxY(0.0)
                                drawLine(axisColor, Offset(0f, y0), Offset(w, y0), strokeWidth = 2.5f)
                            }
                            if (0.0 in xMin..xMax) {
                                val x0 = toPxX(0.0)
                                drawLine(axisColor, Offset(x0, 0f), Offset(x0, h), strokeWidth = 2.5f)
                            }

                            activeFns.forEachIndexed { idx, (expr, visible) ->
                                if (visible && expr.isNotBlank()) {
                                    val segments = GraphPlotterEngine.sampleFunction(
                                        expression = expr,
                                        xMin = xMin,
                                        xMax = xMax,
                                        yMin = yMin,
                                        yMax = yMax,
                                        samples = 340,
                                        angleUnit = AngleUnit.RAD
                                    )
                                    val strokeColor = plotColors[idx % plotColors.size]
                                    segments.forEach { pts ->
                                        if (pts.size >= 2) {
                                            val path = Path()
                                            path.moveTo(toPxX(pts.first().x), toPxY(pts.first().y))
                                            for (pIdx in 1 until pts.size) {
                                                path.lineTo(toPxX(pts[pIdx].x), toPxY(pts[pIdx].y))
                                            }
                                            drawPath(path, color = strokeColor, style = Stroke(width = 4.5f))
                                        }
                                    }
                                }
                            }

                            inspectedX?.let { ix ->
                                val px = toPxX(ix)
                                if (px in 0f..w) {
                                    drawLine(plotColors.first().copy(alpha = 0.4f), Offset(px, 0f), Offset(px, h), strokeWidth = 2f)
                                    val iy = MathExpressionEngine.evaluate(
                                        fn1,
                                        AngleUnit.RAD,
                                        variables = mapOf("x" to ix)
                                    ).getOrNull()
                                    if (iy != null && iy in yMin..yMax) {
                                        drawCircle(plotColors.first(), radius = 8f, center = Offset(px, toPxY(iy)))
                                    }
                                }
                            }
                        }
                    }
                }

                if (isLandscape) {
                    Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        controlsPanel(Modifier.weight(0.42f).fillMaxHeight().verticalScroll(rememberScrollState()))
                        graphCard(Modifier.weight(0.58f).fillMaxHeight())
                    }
                } else {
                    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        controlsPanel(Modifier.fillMaxWidth())
                        graphCard(Modifier.fillMaxWidth().weight(1f))
                    }
                }
            }
        } else {
            val tableRows = remember(fn1, xMin, xMax) {
                GraphPlotterEngine.generateTableOfValues(fn1, -5.0, 5.0, 1.0, AngleUnit.RAD)
            }
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().widthIn(max = 840.dp),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    item {
                        Text("Table of Values for y₁(x) = $fn1 (Radians)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                    items(tableRows) { (x, y) ->
                        Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant), modifier = Modifier.fillMaxWidth()) {
                            Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("x = ${MathExpressionEngine.formatResult(x, 3)}", fontFamily = JetBrainsMonoFamily)
                                Text("y = $y", fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        }
    }
}
