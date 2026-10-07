package com.oleshchuk.teamties.core.common.android.locale

import android.content.Context
import android.content.res.Configuration
import android.os.Build
import android.widget.Toast
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.oleshchuk.teamties.core.common.android.R
import java.util.Locale

enum class AppLanguage(val tag: String, val displayName: String) {
    ENGLISH("en", "English"),
    UKRAINIAN("uk", "Українська");

    fun switchedMessage(context: Context): String {
        val configuration = Configuration(context.resources.configuration).apply { setLocale(Locale.forLanguageTag(tag)) }
        return context.createConfigurationContext(configuration).getString(R.string.common_language_switched)
    }

    companion object {

        fun current(): AppLanguage {
            val locales = AppCompatDelegate.getApplicationLocales()
            val language = if (locales.isEmpty) Locale.getDefault().language else locales[0]?.language
            return entries.firstOrNull { it.tag == language } ?: ENGLISH
        }

        fun switchTo(context: Context, language: AppLanguage) {
            if (language == current()) return
            val appContext = context.applicationContext
            AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(language.tag))
            syncApplicationResources(appContext)
            Toast.makeText(appContext, language.switchedMessage(appContext), Toast.LENGTH_SHORT).show()
        }

        fun applyDefault(context: Context) {
            if (AppCompatDelegate.getApplicationLocales().isEmpty) {
                AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(ENGLISH.tag))
            }
            syncApplicationResources(context)
        }

        fun syncApplicationResources(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) return
            val locale = AppCompatDelegate.getApplicationLocales()[0] ?: return
            Locale.setDefault(locale)
            val resources = context.applicationContext.resources
            val configuration = Configuration(resources.configuration).apply { setLocale(locale) }
            @Suppress("DEPRECATION")
            resources.updateConfiguration(configuration, resources.displayMetrics)
        }
    }
}
