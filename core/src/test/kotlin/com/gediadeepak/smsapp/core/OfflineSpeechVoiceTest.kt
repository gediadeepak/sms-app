package com.gediadeepak.smsapp.core

import java.util.Locale
import org.junit.Assert.*
import org.junit.Test

class OfflineSpeechVoiceTest {
    private fun voice(id: String, locale: Locale = Locale.UK, network: Boolean = false, installed: Boolean = true) =
        SpeechVoiceOption(id, locale, network, installed)

    @Test fun `Samsung eng-default voice matches an en-IN phone locale`() {
        assertEquals("en-GB-default", OfflineSpeechVoice.select(listOf(voice("en-GB-default", Locale.forLanguageTag("eng-default"))),
            null, null, Locale.forLanguageTag("en-IN")) { true })
    }
    @Test fun `three letter speech language matches a two letter installed alternative`() {
        assertEquals("hindi", OfflineSpeechVoice.select(listOf(voice("english"), voice("hindi", Locale.forLanguageTag("hi-IN"))),
            null, Locale.forLanguageTag("hin-default"), Locale.UK) { true })
    }

    @Test fun `speech settings language can differ from phone language`() {
        val hindi = Locale.forLanguageTag("hi-IN")
        assertEquals("hindi", OfflineSpeechVoice.select(listOf(voice("english"), voice("hindi", hindi)), "hindi", hindi, Locale.UK) { true })
    }
    @Test fun `rejected first candidate tries another installed offline voice`() {
        val tried = mutableListOf<String>()
        assertEquals("second", OfflineSpeechVoice.select(listOf(voice("first"), voice("second")), "first", Locale.UK, Locale.UK) {
            tried.add(it); it == "second"
        })
        assertEquals(listOf("first", "second"), tried)
    }
    @Test fun `advertised but missing preferred voice cannot hide installed voice`() {
        assertEquals("ready", OfflineSpeechVoice.select(listOf(voice("missing", installed = false), voice("ready")), "missing", Locale.UK, Locale.UK) { true })
    }
    @Test fun `network voice never activated even after offline rejection`() {
        val tried = mutableListOf<String>()
        assertNull(OfflineSpeechVoice.select(listOf(voice("cloud", network = true), voice("local")), "cloud", Locale.UK, Locale.UK) {
            tried.add(it); false
        })
        assertEquals(listOf("local"), tried)
    }
    @Test fun `offline alternative preserves selected speech language before English fallback`() {
        val hindi = Locale.forLanguageTag("hi-IN")
        assertEquals("hindi-local", OfflineSpeechVoice.select(listOf(voice("english"), voice("hindi-cloud", hindi, network = true), voice("hindi-local", hindi)),
            "hindi-cloud", hindi, Locale.UK) { true })
    }
    @Test fun `unrelated installed language is not silently selected`() {
        assertNull(OfflineSpeechVoice.select(listOf(voice("french", Locale.FRANCE)), null, null, Locale.UK) { error("Must not activate") })
    }
}
