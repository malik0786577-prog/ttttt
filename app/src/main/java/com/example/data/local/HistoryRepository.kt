package com.example.data.local

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class HistoryRepository(
    private val historyDao: HistoryDao,
    private val formulaFavoriteDao: FormulaFavoriteDao
) {
    val allHistory: Flow<List<HistoryEntity>> = historyDao.getAllHistory()

    val favoriteFormulaIds: Flow<Set<String>> = formulaFavoriteDao.getFavoriteIds()
        .map { it.toSet() }

    suspend fun saveCalculation(
        expression: String,
        result: String,
        category: String,
        stepsSummary: String = ""
    ) {
        if (expression.isBlank() || result.isBlank()) return
        historyDao.insert(
            HistoryEntity(
                expression = expression,
                result = result,
                category = category,
                stepsSummary = stepsSummary
            )
        )
    }

    suspend fun toggleHistoryFavorite(id: Long, currentlyFavorite: Boolean) {
        historyDao.setFavorite(id, !currentlyFavorite)
    }

    suspend fun deleteHistoryItem(id: Long) {
        historyDao.deleteById(id)
    }

    suspend fun clearAllHistory() {
        historyDao.clearAll()
    }

    suspend fun toggleFormulaFavorite(formulaId: String, currentlyFavorite: Boolean) {
        if (currentlyFavorite) {
            formulaFavoriteDao.removeFavorite(formulaId)
        } else {
            formulaFavoriteDao.addFavorite(FormulaFavoriteEntity(formulaId))
        }
    }
}
