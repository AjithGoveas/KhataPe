package dev.ajithgoveas.khatape.data.repository

import dev.ajithgoveas.khatape.data.local.PreferenceManager
import dev.ajithgoveas.khatape.ui.theme.model.AppTheme
import kotlinx.coroutines.flow.Flow

class SettingsRepository(
    private val preferenceManager: PreferenceManager
) {
    fun getTheme(): Flow<AppTheme> = preferenceManager.themeFlow

    fun setTheme(theme: AppTheme) {
        preferenceManager.saveTheme(theme)
    }

    fun getBudgetLimit(): Flow<Double> = preferenceManager.budgetFlow

    fun setBudgetLimit(limit: Double) {
        preferenceManager.saveBudget(limit)
    }
}
