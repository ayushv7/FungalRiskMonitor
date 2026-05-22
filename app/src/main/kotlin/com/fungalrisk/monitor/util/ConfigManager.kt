package com.fungalrisk.monitor.util

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

object ConfigManager {
    private const val PREFS_NAME = "secure_prefs"
    private const val KEY_GROQ_API = "groq_api_key"
    private const val KEY_THEME = "theme_mode"
    private const val KEY_MUTE_AI = "mute_ai_voice"

    const val THEME_LIGHT = 1
    const val THEME_DARK = 2
    const val THEME_SYSTEM = 0
    const val THEME_GLASS = 3

    fun saveMuteState(context: Context, isMuted: Boolean) {
        getEncryptedPrefs(context).edit().putBoolean(KEY_MUTE_AI, isMuted).apply()
    }

    fun isAiMuted(context: Context): Boolean {
        return getEncryptedPrefs(context).getBoolean(KEY_MUTE_AI, false)
    }

    private fun getEncryptedPrefs(context: Context): SharedPreferences {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()

        return EncryptedSharedPreferences.create(
            context,
            PREFS_NAME,
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }

    fun saveGroqApiKey(context: Context, apiKey: String) {
        getEncryptedPrefs(context).edit().putString(KEY_GROQ_API, apiKey).apply()
    }

    fun getGroqApiKey(context: Context): String? {
        return getEncryptedPrefs(context).getString(KEY_GROQ_API, null)
    }

    fun clearGroqApiKey(context: Context) {
        getEncryptedPrefs(context).edit().remove(KEY_GROQ_API).apply()
    }

    fun saveThemeMode(context: Context, themeMode: Int) {
        getEncryptedPrefs(context).edit().putInt(KEY_THEME, themeMode).apply()
    }

    fun getThemeMode(context: Context): Int {
        return getEncryptedPrefs(context).getInt(KEY_THEME, THEME_SYSTEM)
    }
}
