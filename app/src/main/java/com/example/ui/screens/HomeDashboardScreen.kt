package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Functions
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.AppSettings
import com.example.data.local.HistoryEntity
import com.example.ui.components.GctLogoMark
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalScientificColors

data class DashboardModule(
    val route: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val accent: Color
)

object AppRoutes {
    const val HOME = "home"
    const val CALCULATOR = "calculator"
    const val SCIENTIFIC = "scientific"
    const val SOLVER = "solver"
    const val MATH_CLASSES = "math_classes"
    const val FORMULA_LIBRARY = "formula_library"
    const val PHYSICS = "physics"
    const val CHEMISTRY = "chemistry"
    const val ENGINEERING = "engineering"
    const val UNIT_CONVERTER = "unit_converter"
    const val GRAPH_PLOTTER = "graph_plotter"
    const val HISTORY = "history"
    const val SETTINGS = "settings"
}

@Composable
fun HomeDashboardScreen(
    settings: AppSettings,
    recentHistory: List<HistoryEntity>,
    onNavigate: (String) -> Unit,
    onReuseRecent: (HistoryEntity) -> Unit
) {
    val sciColors = LocalScientificColors.current
    val modules = listOf(
        DashboardModule(AppRoutes.CALCULATOR, "Basic Calculator", "BODMAS, fractions, % & numbers", Icons.Filled.Calculate, MaterialTheme.colorScheme.primary),
        DashboardModule(AppRoutes.SCIENTIFIC, "Scientific Calculator", "Trig, logs, roots & complex", Icons.Filled.Functions, MaterialTheme.colorScheme.secondary),
        DashboardModule(AppRoutes.SOLVER, "Mathematics Solver", "Step-by-step & AI Deep Think", Icons.Filled.Psychology, sciColors.solverAccent),
        DashboardModule(AppRoutes.FORMULA_LIBRARY, "Formula Library", "70+ formulas across 12 fields", Icons.AutoMirrored.Filled.MenuBook, MaterialTheme.colorScheme.primary),
        DashboardModule(AppRoutes.PHYSICS, "Physics Calculator", "Mechanics, optics, thermo & EM", Icons.Filled.Straighten, sciColors.physicsAccent),
        DashboardModule(AppRoutes.CHEMISTRY, "Chemistry Calculator", "Molar mass, balancer, gas & pH", Icons.Filled.Science, sciColors.chemistryAccent),
        DashboardModule(AppRoutes.ENGINEERING, "Electrical Engineering", "DAE AC/DC, 3-phase & resistors", Icons.Filled.Bolt, sciColors.engineeringAccent),
        DashboardModule(AppRoutes.UNIT_CONVERTER, "Unit Converter", "22 unit categories & prefixes", Icons.Filled.SwapHoriz, MaterialTheme.colorScheme.secondary),
        DashboardModule(AppRoutes.GRAPH_PLOTTER, "Graph Plotter", "Interactive 2D curves & tables", Icons.AutoMirrored.Filled.ShowChart, sciColors.graphAccent),
        DashboardModule(AppRoutes.HISTORY, "Calculation History", "${recentHistory.size} saved calculations", Icons.Filled.History, MaterialTheme.colorScheme.primary),
        DashboardModule(AppRoutes.MATH_CLASSES, "Math for All Classes", "Algebra, matrix, vectors & calc", Icons.Filled.School, MaterialTheme.colorScheme.tertiary),
        DashboardModule(AppRoutes.SETTINGS, "Settings", "Theme, font, DEG/RAD & Urdu", Icons.Filled.Settings, MaterialTheme.colorScheme.onSurfaceVariant)
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val columns = when {
            maxWidth >= 840.dp -> 4
            maxWidth >= 560.dp -> 3
            else -> 2
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 1040.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                GctCompactHeaderCard(
                    settings = settings,
                    onQuickCalculator = { onNavigate(AppRoutes.CALCULATOR) },
                    onQuickSolver = { onNavigate(AppRoutes.SOLVER) }
                )
            }

            if (recentHistory.isNotEmpty()) {
                item {
                    RecentCalculationStrip(
                        latest = recentHistory.first(),
                        onReuse = { onReuseRecent(recentHistory.first()) },
                        onViewAll = { onNavigate(AppRoutes.HISTORY) }
                    )
                }
            }

            item {
                Text(
                    text = "Tools & Scientific Suites",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            val rows = modules.chunked(columns)
            items(rows.size) { rowIndex ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rows[rowIndex].forEach { mod ->
                        DashboardModuleCard(
                            module = mod,
                            onClick = { onNavigate(mod.route) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    repeat(columns - rows[rowIndex].size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }
}

@Composable
private fun GctCompactHeaderCard(
    settings: AppSettings,
    onQuickCalculator: () -> Unit,
    onQuickSolver: () -> Unit
) {
    val sciColors = LocalScientificColors.current
    Card(
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(
                            sciColors.displayGlowStart,
                            sciColors.displayGlowEnd
                        )
                    )
                )
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                GctLogoMark(size = 48.dp)
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "GCT Smart Scientific Calculator",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        StatusBadgePill("Offline Engine", MaterialTheme.colorScheme.tertiaryContainer, MaterialTheme.colorScheme.onTertiaryContainer)
                        StatusBadgePill("${settings.angleUnit.label} • ${settings.decimalPrecision}dp", MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer)
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onQuickCalculator,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("hero_open_calculator")
                ) {
                    Icon(Icons.Filled.Calculate, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Calculator", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(
                    onClick = onQuickSolver,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("hero_open_solver")
                ) {
                    Icon(Icons.Filled.Psychology, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Math Solver", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
private fun StatusBadgePill(text: String, bg: Color, fg: Color) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = bg
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
private fun RecentCalculationStrip(
    latest: HistoryEntity,
    onReuse: () -> Unit,
    onViewAll: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onReuse)
            .testTag("recent_history_item_${latest.id}")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "RECENT • ${latest.category.uppercase()}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${latest.expression} = ${latest.result}",
                    style = MaterialTheme.typography.titleSmall,
                    fontFamily = JetBrainsMonoFamily,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "History",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onViewAll)
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            )
        }
    }
}

@Composable
private fun DashboardModuleCard(
    module: DashboardModule,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .heightIn(min = 132.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("dashboard_card_${module.route}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(module.accent.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = module.icon,
                        contentDescription = module.title,
                        tint = module.accent,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = module.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = module.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
