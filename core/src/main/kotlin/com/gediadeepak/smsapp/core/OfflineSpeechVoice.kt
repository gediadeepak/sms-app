package com.gediadeepak.smsapp.core

import java.util.Locale

data class SpeechVoiceOption(val id: String, val locale: Locale, val networkRequired: Boolean, val installed: Boolean)

/** Never activate a network/missing voice, even when the preferred candidate fails. */
object OfflineSpeechVoice {
    // Samsung voices can expose ISO-639-2 languages (eng/hin), while Android's
    // device locale uses ISO-639-1 (en/hi). Compare the canonical language.
    private val languageAliases = Locale.getISOLanguages().mapNotNull { code ->
        runCatching { Locale.forLanguageTag(code).isO3Language to code }.getOrNull()
    }.toMap()
    private fun language(locale: Locale) = languageAliases[locale.language] ?: locale.language

    fun select(options: List<SpeechVoiceOption>, preferredId: String?, speechLocale: Locale?,
               deviceLocale: Locale, activate: (String) -> Boolean): String? {
        val languages = listOfNotNull(speechLocale?.let(::language), language(deviceLocale), "en").filter { it.isNotBlank() }.distinct()
        return options.filter { !it.networkRequired && it.installed && language(it.locale) in languages }
            .distinctBy { it.id }
            .sortedWith(compareBy<SpeechVoiceOption> { if (it.id == preferredId) -1 else languages.indexOf(language(it.locale)) }
                .thenBy { if (it.locale == speechLocale) 0 else if (it.locale == deviceLocale) 1 else 2 }
                .thenBy { it.id })
            .firstOrNull { activate(it.id) }?.id
    }
}
