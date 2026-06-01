package dev.ajithgoveas.khatape.data.local

import android.content.Context
import androidx.core.content.edit
import dev.ajithgoveas.khatape.ui.theme.model.AppTheme
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class PreferenceManager(
    context: Context
) {
    private val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)

    private val _themeFlow = MutableStateFlow(loadTheme())
    val themeFlow = _themeFlow.asStateFlow()

    private val _budgetFlow = MutableStateFlow(loadBudget())
    val budgetFlow = _budgetFlow.asStateFlow()

    private val _onboardingCompletedFlow = MutableStateFlow(loadOnboardingCompleted())
    val onboardingCompletedFlow = _onboardingCompletedFlow.asStateFlow()

    fun saveTheme(theme: AppTheme) {
        prefs.edit { putString("theme_key", theme.name) }
        _themeFlow.value = theme
    }

    private fun loadTheme(): AppTheme {
        val name = prefs.getString("theme_key", AppTheme.SYSTEM.name)
        return AppTheme.valueOf(name ?: AppTheme.SYSTEM.name)
    }

    fun saveBudget(limit: Double) {
        prefs.edit { putFloat("budget_limit", limit.toFloat()) }
        _budgetFlow.value = limit
    }

    private fun loadBudget(): Double {
        return prefs.getFloat("budget_limit", 25000.0f).toDouble()
    }

    fun completeOnboarding() {
        prefs.edit { putBoolean("onboarding_completed", true) }
        _onboardingCompletedFlow.value = true
    }

    private fun loadOnboardingCompleted(): Boolean {
        return prefs.getBoolean("onboarding_completed", false)
    }
}
