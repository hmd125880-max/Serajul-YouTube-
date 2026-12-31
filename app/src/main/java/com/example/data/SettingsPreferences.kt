package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "sirajul_youtube_prefs")

class SettingsPreferences(private val context: Context) {

    private object Keys {
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val LANGUAGE = stringPreferencesKey("language")
        val NOTIFICATIONS = booleanPreferencesKey("notifications_enabled")
        val PRIVATE_MODE = booleanPreferencesKey("private_mode")
        val USER_NAME = stringPreferencesKey("user_name")
        val USER_HANDLE = stringPreferencesKey("user_handle")
        val USER_EMAIL = stringPreferencesKey("user_email")
        val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
    }

    val settingsFlow: Flow<UserSettings> = context.dataStore.data.map { prefs ->
        UserSettings(
            darkMode = prefs[Keys.DARK_MODE] ?: false,
            language = prefs[Keys.LANGUAGE] ?: "bn",
            notificationsEnabled = prefs[Keys.NOTIFICATIONS] ?: true,
            privateMode = prefs[Keys.PRIVATE_MODE] ?: false,
            userName = prefs[Keys.USER_NAME] ?: "সিরাজুল হোসেন",
            userHandle = prefs[Keys.USER_HANDLE] ?: "@sirajul_official",
            userEmail = prefs[Keys.USER_EMAIL] ?: "sirajulhosen4321@gmail.com",
            isLoggedIn = prefs[Keys.IS_LOGGED_IN] ?: true
        )
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DARK_MODE] = enabled }
    }

    suspend fun setLanguage(langCode: String) {
        context.dataStore.edit { it[Keys.LANGUAGE] = langCode }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.NOTIFICATIONS] = enabled }
    }

    suspend fun setPrivateMode(enabled: Boolean) {
        context.dataStore.edit { it[Keys.PRIVATE_MODE] = enabled }
    }

    suspend fun updateAccount(name: String, handle: String, email: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.USER_NAME] = name
            prefs[Keys.USER_HANDLE] = handle
            prefs[Keys.USER_EMAIL] = email
        }
    }

    suspend fun setLoggedIn(loggedIn: Boolean) {
        context.dataStore.edit { it[Keys.IS_LOGGED_IN] = loggedIn }
    }
}
