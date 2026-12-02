package com.example.testme.data

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat

enum class ThemeMode {
    SYSTEM, LIGHT, DARK
}

enum class AppLanguage(val tag: String, val displayName: String) {
    SYSTEM("", "Systémový"),
    SK("sk", "Slovenčina"),
    CS("cs", "Čeština"),
    EN("en", "English")
}

class AppSettings(private val context: Context) {
    private val prefs = context.getSharedPreferences("app_settings_prefs", Context.MODE_PRIVATE)

    var themeMode: ThemeMode
        get() = runCatching { ThemeMode.valueOf(prefs.getString("theme_mode", ThemeMode.SYSTEM.name)!!) }.getOrDefault(ThemeMode.SYSTEM)
        set(value) {
            prefs.edit().putString("theme_mode", value.name).apply()
        }

    var appLanguage: AppLanguage
        get() = runCatching { AppLanguage.valueOf(prefs.getString("app_language", AppLanguage.SYSTEM.name)!!) }.getOrDefault(AppLanguage.SYSTEM)
        set(value) {
            prefs.edit().putString("app_language", value.name).apply()
            applyLanguage(value)
        }

    fun applyLanguage(lang: AppLanguage) {
        val locales = if (lang == AppLanguage.SYSTEM) {
            LocaleListCompat.getEmptyLocaleList()
        } else {
            LocaleListCompat.forLanguageTags(lang.tag)
        }
        AppCompatDelegate.setApplicationLocales(locales)
    }

    fun applyTheme() {
        when (themeMode) {
            ThemeMode.SYSTEM -> AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
            ThemeMode.LIGHT -> AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            ThemeMode.DARK -> AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
        }
    }
}
