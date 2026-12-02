package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.AppSettings
import com.example.data.local.HistoryEntity
import com.example.data.local.HistoryRepository
import com.example.data.local.SettingsRepository
import com.example.engine.AngleUnit
import com.example.engine.AppLanguage
import com.example.engine.MathExpressionEngine
import com.example.firebase.AiMathTutorService
import com.example.firebase.AiTutorState
import com.example.ui.theme.FontSizePreset
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CalculatorUiState(
    val expression: String = "",
    val livePreview: String = "",
    val displayResult: String = "0",
    val errorMessage: String? = null,
    val lastAns: Double = 0.0,
    val memory: Double = 0.0,
    val hasMemory: Boolean = false,
    val isSecondFunc: Boolean = false,
    val justEvaluated: Boolean = false
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getInstance(application)
    private val historyRepo = HistoryRepository(
        database.historyDao(),
        database.formulaFavoriteDao()
    )
    private val settingsRepo = SettingsRepository(application)
    private val aiTutorService = AiMathTutorService()
    private var aiJob: Job? = null

    val settings: StateFlow<AppSettings> = settingsRepo.settingsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppSettings())

    val historyList: StateFlow<List<HistoryEntity>> = historyRepo.allHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoriteFormulaIds: StateFlow<Set<String>> = historyRepo.favoriteFormulaIds
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    private val _calcState = MutableStateFlow(CalculatorUiState())
    val calcState: StateFlow<CalculatorUiState> = _calcState.asStateFlow()

    private val _aiTutorState = MutableStateFlow<AiTutorState>(AiTutorState.Idle)
    val aiTutorState: StateFlow<AiTutorState> = _aiTutorState.asStateFlow()

    private val _pendingSolverQuery = MutableStateFlow("")
    val pendingSolverQuery: StateFlow<String> = _pendingSolverQuery.asStateFlow()

    fun appendToken(token: String) {
        _calcState.update { state ->
            val startsFresh = state.justEvaluated && token.all { it.isDigit() || it == '.' || it == '(' || it.isLetter() }
            val baseExpr = if (startsFresh) "" else if (state.justEvaluated) "Ans" else state.expression
            val nextExpr = baseExpr + token
            updatePreview(state.copy(expression = nextExpr, errorMessage = null, justEvaluated = false))
        }
    }

    fun toggleSign() {
        _calcState.update { state ->
            val expr = state.expression
            val next = if (expr.isBlank()) {
                "-"
            } else if (expr.startsWith("-(") && expr.endsWith(")")) {
                expr.substring(2, expr.length - 1)
            } else {
                "-($expr)"
            }
            updatePreview(state.copy(expression = next, errorMessage = null, justEvaluated = false))
        }
    }

    fun deleteLast() {
        _calcState.update { state ->
            if (state.expression.isEmpty()) return@update state
            val expr = state.expression
            val multiTokens = listOf(
                "asinh(", "acosh(", "atanh(", "sinh(", "cosh(", "tanh(",
                "asin(", "acos(", "atan(", "sqrt(", "cbrt(", "root(",
                "log2(", "sin(", "cos(", "tan(", "log(", "ln(", "exp(",
                "abs(", "nPr(", "nCr(", "gcd(", "lcm(", "mod", "Ans"
            )
            val matched = multiTokens.firstOrNull { expr.endsWith(it) }
            val next = if (matched != null) {
                expr.dropLast(matched.length)
            } else {
                expr.dropLast(1)
            }
            updatePreview(state.copy(expression = next, errorMessage = null, justEvaluated = false))
        }
    }

    fun clearAll() {
        _calcState.update {
            it.copy(
                expression = "",
                livePreview = "",
                displayResult = "0",
                errorMessage = null,
                justEvaluated = false
            )
        }
    }

    fun toggleSecondFunc() {
        _calcState.update { it.copy(isSecondFunc = !it.isSecondFunc) }
    }

    fun setExpressionFromReuse(expr: String) {
        _calcState.update {
            updatePreview(it.copy(expression = expr, errorMessage = null, justEvaluated = false))
        }
    }

    fun setPendingSolverQuery(query: String) {
        _pendingSolverQuery.value = query
    }

    fun evaluateExpression(categoryLabel: String = "Calculator") {
        val current = _calcState.value
        val expr = current.expression.ifBlank { return }
        val cfg = settings.value
        val res = MathExpressionEngine.evaluate(
            expression = expr,
            angleUnit = cfg.angleUnit,
            ans = current.lastAns,
            memory = current.memory
        )
        res.fold(
            onSuccess = { value ->
                val formatted = MathExpressionEngine.formatResult(value, cfg.decimalPrecision)
                _calcState.update {
                    it.copy(
                        displayResult = formatted,
                        livePreview = "",
                        errorMessage = null,
                        lastAns = value,
                        justEvaluated = true
                    )
                }
                if (cfg.autoSaveHistory) {
                    saveHistory(expr, formatted, categoryLabel)
                }
            },
            onFailure = { err ->
                _calcState.update {
                    it.copy(
                        errorMessage = err.message ?: "Syntax Error",
                        justEvaluated = false
                    )
                }
            }
        )
    }

    fun memoryAdd() = applyMemoryOperation { mem, currentVal -> mem + currentVal }
    fun memorySubtract() = applyMemoryOperation { mem, currentVal -> mem - currentVal }

    private fun applyMemoryOperation(op: (Double, Double) -> Double) {
        val current = _calcState.value
        val cfg = settings.value
        val valueToUse = if (current.expression.isNotBlank()) {
            MathExpressionEngine.evaluate(
                current.expression,
                cfg.angleUnit,
                current.lastAns,
                current.memory
            ).getOrNull() ?: current.lastAns
        } else {
            current.lastAns
        }
        val nextMem = op(current.memory, valueToUse)
        _calcState.update { it.copy(memory = nextMem, hasMemory = true) }
    }

    fun memoryRecall() {
        val memVal = _calcState.value.memory
        val formatted = MathExpressionEngine.formatResult(memVal, settings.value.decimalPrecision)
        appendToken(formatted)
    }

    fun memoryClear() {
        _calcState.update { it.copy(memory = 0.0, hasMemory = false) }
    }

    private fun updatePreview(state: CalculatorUiState): CalculatorUiState {
        if (state.expression.isBlank()) return state.copy(livePreview = "")
        val cfg = settings.value
        val preview = MathExpressionEngine.evaluate(
            expression = state.expression,
            angleUnit = cfg.angleUnit,
            ans = state.lastAns,
            memory = state.memory
        ).getOrNull()?.let { MathExpressionEngine.formatResult(it, cfg.decimalPrecision) }
        return state.copy(livePreview = preview ?: "")
    }

    fun saveHistory(expression: String, result: String, category: String, stepsSummary: String = "") {
        viewModelScope.launch {
            historyRepo.saveCalculation(expression, result, category, stepsSummary)
        }
    }

    fun toggleHistoryFavorite(item: HistoryEntity) {
        viewModelScope.launch {
            historyRepo.toggleHistoryFavorite(item.id, item.isFavorite)
        }
    }

    fun deleteHistoryItem(id: Long) {
        viewModelScope.launch { historyRepo.deleteHistoryItem(id) }
    }

    fun clearAllHistory() {
        viewModelScope.launch { historyRepo.clearAllHistory() }
    }

    fun toggleFormulaFavorite(formulaId: String) {
        viewModelScope.launch {
            val isFav = formulaId in favoriteFormulaIds.value
            historyRepo.toggleFormulaFavorite(formulaId, isFav)
        }
    }

    fun askDeepThinkAi(problem: String) {
        if (problem.isBlank()) return
        aiJob?.cancel()
        aiJob = viewModelScope.launch {
            aiTutorService.solveStream(problem, settings.value.language).collect { state ->
                _aiTutorState.value = state
            }
        }
    }

    fun resetAiTutor() {
        aiJob?.cancel()
        _aiTutorState.value = AiTutorState.Idle
    }

    // Settings updates
    fun setThemeMode(mode: ThemeMode) = viewModelScope.launch { settingsRepo.setThemeMode(mode) }
    fun setAngleUnit(unit: AngleUnit) = viewModelScope.launch { settingsRepo.setAngleUnit(unit) }
    fun setDecimalPrecision(p: Int) = viewModelScope.launch { settingsRepo.setDecimalPrecision(p) }
    fun setHapticEnabled(v: Boolean) = viewModelScope.launch { settingsRepo.setHapticEnabled(v) }
    fun setSoundEnabled(v: Boolean) = viewModelScope.launch { settingsRepo.setSoundEnabled(v) }
    fun setFontSizePreset(p: FontSizePreset) = viewModelScope.launch { settingsRepo.setFontSizePreset(p) }
    fun setLanguage(l: AppLanguage) = viewModelScope.launch { settingsRepo.setLanguage(l) }
    fun setAutoSaveHistory(v: Boolean) = viewModelScope.launch { settingsRepo.setAutoSaveHistory(v) }
    fun resetSettings() = viewModelScope.launch { settingsRepo.resetDefaults() }
}
