package com.example.mp4videosplitter

import android.app.LocaleManager
import android.content.Context
import android.content.res.Configuration
import android.os.Build
import android.os.LocaleList
import androidx.core.content.edit
import java.util.Locale

enum class Appearance(val nightMode: Int) {
    SYSTEM(Configuration.UI_MODE_NIGHT_UNDEFINED),
    LIGHT(Configuration.UI_MODE_NIGHT_NO),
    DARK(Configuration.UI_MODE_NIGHT_YES);

    companion object {
        fun fromStored(value: String?): Appearance = entries.firstOrNull { it.name == value } ?: SYSTEM
    }
}

enum class AppLanguage(val tag: String, val nativeName: String) {
    SYSTEM("", ""),
    TRADITIONAL("zh-TW", "繁體中文"),
    SIMPLIFIED("zh-CN", "简体中文"),
    ENGLISH("en", "English"),
    JAPANESE("ja", "日本語");

    companion object {
        fun fromTag(tag: String): AppLanguage {
            val locale = Locale.forLanguageTag(tag)
            return when (locale.language) {
                "en" -> ENGLISH
                "ja" -> JAPANESE
                "zh" -> when {
                    locale.script == "Hant" -> TRADITIONAL
                    locale.script == "Hans" -> SIMPLIFIED
                    locale.country in setOf("TW", "HK", "MO") -> TRADITIONAL
                    else -> SIMPLIFIED
                }
                else -> SYSTEM
            }
        }
    }
}

class AppPreferences(private val context: Context) {
    private val prefs = context.getSharedPreferences("app_preferences", Context.MODE_PRIVATE)

    var appearance: Appearance
        get() = Appearance.fromStored(prefs.getString("appearance", null))
        set(value) = prefs.edit { putString("appearance", value.name) }

    // On Android 13+ the framework owns the selection, including changes in Settings.
    var language: AppLanguage
        get() {
            val tag = if (Build.VERSION.SDK_INT >= 33) {
                context.getSystemService(LocaleManager::class.java).applicationLocales
                    .toLanguageTags().substringBefore(',')
            } else {
                prefs.getString("language", null).orEmpty()
            }
            return AppLanguage.fromTag(tag)
        }
        set(value) {
            if (Build.VERSION.SDK_INT >= 33) {
                context.getSystemService(LocaleManager::class.java).applicationLocales =
                    LocaleList.forLanguageTags(value.tag)
            } else {
                prefs.edit { putString("language", value.tag) }
            }
        }

    // Override only selected fields so density, font scale and other system settings stay live.
    fun overrides(): Configuration = Configuration().apply {
        if (Build.VERSION.SDK_INT < 33) {
            val choice = language
            if (choice != AppLanguage.SYSTEM) setLocales(LocaleList.forLanguageTags(choice.tag))
        }
        uiMode = appearance.nightMode
    }

    // A ViewModel outlives the Activity. Resolve fresh resources for each media operation.
    fun mediaContext(): Context = if (Build.VERSION.SDK_INT < 33 && language != AppLanguage.SYSTEM) {
        context.createConfigurationContext(overrides())
    } else context
}
