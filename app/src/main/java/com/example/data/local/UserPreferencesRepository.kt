package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.security.NexusCryptoVault
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "nexus_prefs")

enum class AppLanguage(val code: String, val label: String) {
    EN("en", "English"),
    HI("hi", "हिन्दी");

    companion object {
        fun fromCode(code: String?): AppLanguage = entries.firstOrNull { it.code == code } ?: EN
    }
}

data class UserProfilePrefs(
    val onboardingCompleted: Boolean = false,
    val signedIn: Boolean = false,
    val displayName: String = "",
    val email: String = "",
    val district: String = "Patna, Bihar",
    val language: AppLanguage = AppLanguage.EN,
    val autoSpeak: Boolean = true,
    val memoryEnabled: Boolean = true,
    val kaliBaseUrl: String = "http://192.168.1.10:8000",
    val kaliToken: String = "",
    val githubUsername: String = "",
    val githubToken: String = "",
    val companionBackendUrl: String = "",
    val companionBackendToken: String = ""
)

class UserPreferencesRepository(private val context: Context) {
    private object Keys {
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val SIGNED_IN = booleanPreferencesKey("signed_in")
        val DISPLAY_NAME = stringPreferencesKey("display_name")
        val EMAIL = stringPreferencesKey("email")
        val DISTRICT = stringPreferencesKey("district")
        val LANGUAGE = stringPreferencesKey("language")
        val AUTO_SPEAK = booleanPreferencesKey("auto_speak")
        val MEMORY_ENABLED = booleanPreferencesKey("memory_enabled")
        val KALI_BASE_URL = stringPreferencesKey("kali_base_url")
        val KALI_TOKEN = stringPreferencesKey("kali_token")
        val GITHUB_USER = stringPreferencesKey("github_user")
        val GITHUB_TOKEN = stringPreferencesKey("github_token")
        val COMPANION_BACKEND_URL = stringPreferencesKey("companion_backend_url")
        val COMPANION_BACKEND_TOKEN = stringPreferencesKey("companion_backend_token")
    }

    val userPrefs: Flow<UserProfilePrefs> = context.dataStore.data.map { prefs ->
        UserProfilePrefs(
            onboardingCompleted = prefs[Keys.ONBOARDING_DONE] ?: false,
            signedIn = prefs[Keys.SIGNED_IN] ?: false,
            displayName = prefs[Keys.DISPLAY_NAME] ?: "",
            email = prefs[Keys.EMAIL] ?: "",
            district = prefs[Keys.DISTRICT] ?: "Patna, Bihar",
            language = AppLanguage.fromCode(prefs[Keys.LANGUAGE]),
            autoSpeak = prefs[Keys.AUTO_SPEAK] ?: true,
            memoryEnabled = prefs[Keys.MEMORY_ENABLED] ?: true,
            kaliBaseUrl = prefs[Keys.KALI_BASE_URL] ?: "http://192.168.1.10:8000",
            kaliToken = NexusCryptoVault.decrypt(prefs[Keys.KALI_TOKEN] ?: ""),
            githubUsername = prefs[Keys.GITHUB_USER] ?: "",
            githubToken = NexusCryptoVault.decrypt(prefs[Keys.GITHUB_TOKEN] ?: ""),
            companionBackendUrl = prefs[Keys.COMPANION_BACKEND_URL] ?: "",
            companionBackendToken = NexusCryptoVault.decrypt(prefs[Keys.COMPANION_BACKEND_TOKEN] ?: "")
        )
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { it[Keys.ONBOARDING_DONE] = completed }
    }

    suspend fun saveAccount(name: String, email: String, district: String, language: AppLanguage) {
        context.dataStore.edit { prefs ->
            prefs[Keys.ONBOARDING_DONE] = true
            prefs[Keys.SIGNED_IN] = true
            prefs[Keys.DISPLAY_NAME] = name.trim()
            prefs[Keys.EMAIL] = email.trim()
            prefs[Keys.DISTRICT] = district.trim().ifBlank { "Patna, Bihar" }
            prefs[Keys.LANGUAGE] = language.code
        }
    }

    suspend fun updateProfile(name: String, email: String, district: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.DISPLAY_NAME] = name.trim()
            prefs[Keys.EMAIL] = email.trim()
            prefs[Keys.DISTRICT] = district.trim().ifBlank { "Patna, Bihar" }
        }
    }

    suspend fun signOut() {
        context.dataStore.edit { prefs ->
            prefs[Keys.SIGNED_IN] = false
        }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setAutoSpeak(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AUTO_SPEAK] = enabled }
    }

    suspend fun setMemoryEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.MEMORY_ENABLED] = enabled }
    }

    suspend fun saveKaliConfig(baseUrl: String, token: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.KALI_BASE_URL] = baseUrl.trim()
            prefs[Keys.KALI_TOKEN] = NexusCryptoVault.encrypt(token.trim())
        }
    }

    suspend fun saveGitHubConfig(username: String, token: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.GITHUB_USER] = username.trim()
            prefs[Keys.GITHUB_TOKEN] = NexusCryptoVault.encrypt(token.trim())
        }
    }

    suspend fun saveCompanionBackendConfig(baseUrl: String, token: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.COMPANION_BACKEND_URL] = baseUrl.trim()
            prefs[Keys.COMPANION_BACKEND_TOKEN] = NexusCryptoVault.encrypt(token.trim())
        }
    }
}
