package com.example.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Functions
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Functions
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.engine.AngleUnit
import com.example.ui.components.GctLogoMark
import com.example.ui.components.GctSplashOverlay
import com.example.ui.screens.AppRoutes
import com.example.ui.screens.CalculatorMode
import com.example.ui.screens.CalculatorScreen
import com.example.ui.screens.ChemistryScreen
import com.example.ui.screens.EngineeringScreen
import com.example.ui.screens.FormulaLibraryScreen
import com.example.ui.screens.GraphPlotterScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.MathClassesScreen
import com.example.ui.screens.MathSolverScreen
import com.example.ui.screens.PhysicsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.UnitConverterScreen
import kotlinx.coroutines.launch

private data class NavSection(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector = selectedIcon
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SmartCalcApp(
    viewModel: MainViewModel,
    showSplashInitially: Boolean = true
) {
    val navController = rememberNavController()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var showSplash by remember { mutableStateOf(showSplashInitially) }

    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val calcState by viewModel.calcState.collectAsStateWithLifecycle()
    val historyList by viewModel.historyList.collectAsStateWithLifecycle()
    val favFormulas by viewModel.favoriteFormulaIds.collectAsStateWithLifecycle()
    val aiTutorState by viewModel.aiTutorState.collectAsStateWithLifecycle()
    val pendingSolverQuery by viewModel.pendingSolverQuery.collectAsStateWithLifecycle()

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: AppRoutes.HOME

    val primaryNavItems = listOf(
        NavSection(AppRoutes.HOME, "Home", Icons.Filled.Home, Icons.Outlined.Home),
        NavSection(AppRoutes.CALCULATOR, "Calculator", Icons.Filled.Calculate, Icons.Outlined.Calculate),
        NavSection(AppRoutes.SCIENTIFIC, "Scientific", Icons.Filled.Functions, Icons.Outlined.Functions),
        NavSection(AppRoutes.SOLVER, "Math Solver", Icons.Filled.Psychology, Icons.Outlined.Psychology),
        NavSection(AppRoutes.HISTORY, "History", Icons.Filled.History, Icons.Outlined.History)
    )

    val allSections = listOf(
        NavSection(AppRoutes.HOME, "GCT Smart Scientific", Icons.Filled.Home),
        NavSection(AppRoutes.CALCULATOR, "Basic Calculator", Icons.Filled.Calculate),
        NavSection(AppRoutes.SCIENTIFIC, "Scientific Calculator", Icons.Filled.Functions),
        NavSection(AppRoutes.SOLVER, "Mathematics Solver", Icons.Filled.Psychology),
        NavSection(AppRoutes.MATH_CLASSES, "Math for All Classes", Icons.Filled.School),
        NavSection(AppRoutes.GRAPH_PLOTTER, "Graph Plotter", Icons.AutoMirrored.Filled.ShowChart),
        NavSection(AppRoutes.UNIT_CONVERTER, "Unit Converter", Icons.Filled.SwapHoriz),
        NavSection(AppRoutes.FORMULA_LIBRARY, "Formula Library", Icons.AutoMirrored.Filled.MenuBook),
        NavSection(AppRoutes.PHYSICS, "Physics Calculator", Icons.Filled.Straighten),
        NavSection(AppRoutes.CHEMISTRY, "Chemistry Calculator", Icons.Filled.Science),
        NavSection(AppRoutes.ENGINEERING, "Electrical Engineering", Icons.Filled.Bolt),
        NavSection(AppRoutes.HISTORY, "Calculation History", Icons.Filled.History),
        NavSection(AppRoutes.SETTINGS, "Settings", Icons.Filled.Settings)
    )

    val currentTitle = allSections.firstOrNull { it.route == currentRoute }?.label
        ?: "GCT Smart Scientific"

    fun navigateTo(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                ModalDrawerSheet {
                    Column(
                        modifier = Modifier
                            .verticalScroll(rememberScrollState())
                            .padding(vertical = 14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
                        ) {
                            GctLogoMark(size = 38.dp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "GCT Smart Scientific",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Calculator & STEM Suite",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        HorizontalDivider()
                        Spacer(modifier = Modifier.height(6.dp))
                        allSections.forEach { sec ->
                            NavigationDrawerItem(
                                icon = { Icon(sec.selectedIcon, contentDescription = null) },
                                label = { Text(sec.label, style = MaterialTheme.typography.bodyLarge) },
                                selected = currentRoute == sec.route,
                                onClick = {
                                    scope.launch { drawerState.close() }
                                    navigateTo(sec.route)
                                },
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 1.dp)
                            )
                        }
                    }
                }
            }
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val isWideScreen = maxWidth >= 600.dp

                Scaffold(
                    contentWindowInsets = WindowInsets.safeDrawing,
                    topBar = {
                        TopAppBar(
                            title = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (currentRoute == AppRoutes.HOME) {
                                        GctLogoMark(size = 30.dp)
                                        Spacer(modifier = Modifier.width(10.dp))
                                    }
                                    Text(
                                        text = currentTitle,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            },
                            navigationIcon = {
                                if (currentRoute != AppRoutes.HOME && currentRoute !in primaryNavItems.map { it.route }) {
                                    IconButton(
                                        onClick = { navController.popBackStack() },
                                        modifier = Modifier.testTag("top_back_btn")
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                                    }
                                } else {
                                    IconButton(
                                        onClick = { scope.launch { drawerState.open() } },
                                        modifier = Modifier.testTag("top_drawer_btn")
                                    ) {
                                        Icon(Icons.Filled.Menu, contentDescription = "Open menu")
                                    }
                                }
                            },
                            actions = {
                                IconButton(
                                    onClick = { navigateTo(AppRoutes.SETTINGS) },
                                    modifier = Modifier.testTag("top_settings_btn")
                                ) {
                                    Icon(Icons.Filled.Settings, contentDescription = "Settings")
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            )
                        )
                    },
                    bottomBar = {
                        if (!isWideScreen) {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface,
                                tonalElevation = 3.dp,
                                windowInsets = WindowInsets.navigationBars
                            ) {
                                primaryNavItems.forEach { item ->
                                    val selected = currentRoute == item.route
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { navigateTo(item.route) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                contentDescription = item.label
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = item.label,
                                                style = MaterialTheme.typography.labelSmall,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        },
                                        alwaysShowLabel = true,
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = MaterialTheme.colorScheme.primary,
                                            selectedTextColor = MaterialTheme.colorScheme.primary,
                                            indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                        ),
                                        modifier = Modifier.testTag("bottom_nav_${item.route}")
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        if (isWideScreen) {
                            NavigationRail(
                                containerColor = MaterialTheme.colorScheme.surface
                            ) {
                                primaryNavItems.forEach { item ->
                                    val selected = currentRoute == item.route
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { navigateTo(item.route) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                contentDescription = item.label
                                            )
                                        },
                                        label = { Text(item.label, maxLines = 1) }
                                    )
                                }
                            }
                        }

                        NavHost(
                            navController = navController,
                            startDestination = AppRoutes.HOME,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                        ) {
                            composable(AppRoutes.HOME) {
                                HomeDashboardScreen(
                                    settings = settings,
                                    recentHistory = historyList,
                                    onNavigate = { navigateTo(it) },
                                    onReuseRecent = { item ->
                                        viewModel.setExpressionFromReuse(item.expression)
                                        navigateTo(AppRoutes.CALCULATOR)
                                    }
                                )
                            }
                            composable(AppRoutes.CALCULATOR) {
                                CalculatorScreen(
                                    initialMode = CalculatorMode.BASIC,
                                    calcState = calcState,
                                    settings = settings,
                                    onAppendToken = viewModel::appendToken,
                                    onToggleSign = viewModel::toggleSign,
                                    onDeleteLast = viewModel::deleteLast,
                                    onClearAll = viewModel::clearAll,
                                    onEvaluate = viewModel::evaluateExpression,
                                    onToggleSecond = viewModel::toggleSecondFunc,
                                    onToggleAngleUnit = {
                                        viewModel.setAngleUnit(if (settings.angleUnit == AngleUnit.DEG) AngleUnit.RAD else AngleUnit.DEG)
                                    },
                                    onMemoryClear = viewModel::memoryClear,
                                    onMemoryRecall = viewModel::memoryRecall,
                                    onMemoryAdd = viewModel::memoryAdd,
                                    onMemorySubtract = viewModel::memorySubtract,
                                    onSaveHistory = viewModel::saveHistory
                                )
                            }
                            composable(AppRoutes.SCIENTIFIC) {
                                CalculatorScreen(
                                    initialMode = CalculatorMode.SCIENTIFIC,
                                    calcState = calcState,
                                    settings = settings,
                                    onAppendToken = viewModel::appendToken,
                                    onToggleSign = viewModel::toggleSign,
                                    onDeleteLast = viewModel::deleteLast,
                                    onClearAll = viewModel::clearAll,
                                    onEvaluate = viewModel::evaluateExpression,
                                    onToggleSecond = viewModel::toggleSecondFunc,
                                    onToggleAngleUnit = {
                                        viewModel.setAngleUnit(if (settings.angleUnit == AngleUnit.DEG) AngleUnit.RAD else AngleUnit.DEG)
                                    },
                                    onMemoryClear = viewModel::memoryClear,
                                    onMemoryRecall = viewModel::memoryRecall,
                                    onMemoryAdd = viewModel::memoryAdd,
                                    onMemorySubtract = viewModel::memorySubtract,
                                    onSaveHistory = viewModel::saveHistory
                                )
                            }
                            composable(AppRoutes.SOLVER) {
                                MathSolverScreen(
                                    settings = settings,
                                    initialQuery = pendingSolverQuery,
                                    aiTutorState = aiTutorState,
                                    onAskDeepThinkAi = viewModel::askDeepThinkAi,
                                    onResetAiTutor = viewModel::resetAiTutor,
                                    onSaveHistory = viewModel::saveHistory
                                )
                            }
                            composable(AppRoutes.MATH_CLASSES) {
                                MathClassesScreen(
                                    settings = settings,
                                    onSaveHistory = viewModel::saveHistory
                                )
                            }
                            composable(AppRoutes.FORMULA_LIBRARY) {
                                FormulaLibraryScreen(
                                    settings = settings,
                                    favoriteIds = favFormulas,
                                    onToggleFavorite = viewModel::toggleFormulaFavorite,
                                    onSaveHistory = viewModel::saveHistory
                                )
                            }
                            composable(AppRoutes.PHYSICS) {
                                PhysicsScreen(
                                    settings = settings,
                                    onSaveHistory = viewModel::saveHistory
                                )
                            }
                            composable(AppRoutes.CHEMISTRY) {
                                ChemistryScreen(
                                    onSaveHistory = viewModel::saveHistory
                                )
                            }
                            composable(AppRoutes.ENGINEERING) {
                                EngineeringScreen(
                                    settings = settings,
                                    onSaveHistory = viewModel::saveHistory
                                )
                            }
                            composable(AppRoutes.UNIT_CONVERTER) {
                                UnitConverterScreen(
                                    settings = settings,
                                    onSaveHistory = viewModel::saveHistory
                                )
                            }
                            composable(AppRoutes.GRAPH_PLOTTER) {
                                GraphPlotterScreen(settings = settings)
                            }
                            composable(AppRoutes.HISTORY) {
                                HistoryScreen(
                                    historyList = historyList,
                                    onToggleFavorite = viewModel::toggleHistoryFavorite,
                                    onDeleteItem = viewModel::deleteHistoryItem,
                                    onClearAll = viewModel::clearAllHistory,
                                    onReuseItem = { item ->
                                        if (item.category.contains("Solver", ignoreCase = true)) {
                                            viewModel.setPendingSolverQuery(item.expression)
                                            navigateTo(AppRoutes.SOLVER)
                                        } else {
                                            viewModel.setExpressionFromReuse(item.expression)
                                            navigateTo(AppRoutes.CALCULATOR)
                                        }
                                    }
                                )
                            }
                            composable(AppRoutes.SETTINGS) {
                                SettingsScreen(
                                    settings = settings,
                                    onSetThemeMode = viewModel::setThemeMode,
                                    onSetAngleUnit = viewModel::setAngleUnit,
                                    onSetPrecision = viewModel::setDecimalPrecision,
                                    onSetHaptic = viewModel::setHapticEnabled,
                                    onSetSound = viewModel::setSoundEnabled,
                                    onSetFontSize = viewModel::setFontSizePreset,
                                    onSetLanguage = viewModel::setLanguage,
                                    onSetAutoSave = viewModel::setAutoSaveHistory,
                                    onResetSettings = viewModel::resetSettings,
                                    onClearHistory = viewModel::clearAllHistory
                                )
                            }
                        }
                    }
                }
            }
        }

        GctSplashOverlay(
            visible = showSplash,
            onFinished = { showSplash = false }
        )
    }
}
