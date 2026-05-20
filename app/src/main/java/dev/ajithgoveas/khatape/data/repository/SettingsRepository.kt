package dev.ajithgoveas.khatape.data.repository

import dev.ajithgoveas.khatape.data.local.PreferenceManager
import dev.ajithgoveas.khatape.data.local.datastore.AuthDataStoreManager
import dev.ajithgoveas.khatape.ui.theme.model.AppTheme
import kotlinx.coroutines.flow.Flow

class SettingsRepository(
    private val preferenceManager: PreferenceManager,
    private val authDataStoreManager: AuthDataStoreManager
) {
    fun getTheme(): Flow<AppTheme> = preferenceManager.themeFlow

    fun setTheme(theme: AppTheme) {
        preferenceManager.saveTheme(theme)
    }

    fun getBudgetLimit(): Flow<Double> = preferenceManager.budgetFlow

    fun setBudgetLimit(limit: Double) {
        preferenceManager.saveBudget(limit)
    }

    fun getNotificationsEnabled(): Flow<Boolean> = authDataStoreManager.notificationsEnabledInApp

    fun getHasSeenNotificationRationale(): Flow<Boolean> = authDataStoreManager.hasSeenNotificationRationale

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        authDataStoreManager.setNotificationsEnabledInApp(enabled)
    }

    suspend fun setHasSeenNotificationRationale(hasSeen: Boolean) {
        authDataStoreManager.setHasSeenNotificationRationale(hasSeen)
    }
}
