package dev.ajithgoveas.khatape.data.local.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dev.ajithgoveas.khatape.domain.repository.AuthState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "khatape_auth_prefs")

class AuthDataStoreManager(private val context: Context) {

    companion object {
        val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
        val USER_NAME = stringPreferencesKey("user_name")
        val USER_EMAIL = stringPreferencesKey("user_email")
        val USER_MOBILE = stringPreferencesKey("user_mobile")
        val USER_PASSWORD = stringPreferencesKey("user_password") // Offline MVP plain/hash storage

        // Notification Keys
        val HAS_SEEN_NOTIFICATION_RATIONALE = booleanPreferencesKey("has_seen_notification_rationale")
        val NOTIFICATIONS_ENABLED_IN_APP = booleanPreferencesKey("notifications_enabled_in_app")
    }

    val authStateFlow: Flow<AuthState> = context.dataStore.data.map { preferences ->
        val isLoggedIn = preferences[IS_LOGGED_IN] ?: false
        val name = preferences[USER_NAME] ?: ""
        val email = preferences[USER_EMAIL] ?: ""
        val mobile = preferences[USER_MOBILE] ?: ""
        val password = preferences[USER_PASSWORD] ?: ""

        if (isLoggedIn) {
            AuthState.Authenticated(name = name, email = email, mobile = mobile, password = password)
        } else {
            AuthState.Unauthenticated
        }
    }

    val hasSeenNotificationRationale: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[HAS_SEEN_NOTIFICATION_RATIONALE] ?: false
    }

    val notificationsEnabledInApp: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[NOTIFICATIONS_ENABLED_IN_APP] ?: false
    }

    suspend fun saveAuthData(name: String, email: String, mobile: String, passwordHash: String) {
        context.dataStore.edit { preferences ->
            preferences[IS_LOGGED_IN] = true
            preferences[USER_NAME] = name
            preferences[USER_EMAIL] = email
            preferences[USER_MOBILE] = mobile
            preferences[USER_PASSWORD] = passwordHash
        }
    }

    suspend fun login(email: String, passwordHash: String): Boolean {
        // Since this is an offline MVP, we'll verify against the currently stored local account
        var success = false
        context.dataStore.edit { preferences ->
            val storedEmail = preferences[USER_EMAIL]
            val storedPassword = preferences[USER_PASSWORD]
            
            if (storedEmail == email && storedPassword == passwordHash) {
                preferences[IS_LOGGED_IN] = true
                success = true
            }
        }
        return success
    }

    suspend fun clearAuthData() {
        context.dataStore.edit { preferences ->
            preferences[IS_LOGGED_IN] = false
            // Keep user details for easier re-login if desired, or clear completely.
            // For now, let's keep them so login just needs email/password match.
        }
    }

    suspend fun setHasSeenNotificationRationale(hasSeen: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[HAS_SEEN_NOTIFICATION_RATIONALE] = hasSeen
        }
    }

    suspend fun setNotificationsEnabledInApp(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[NOTIFICATIONS_ENABLED_IN_APP] = enabled
        }
    }
}
