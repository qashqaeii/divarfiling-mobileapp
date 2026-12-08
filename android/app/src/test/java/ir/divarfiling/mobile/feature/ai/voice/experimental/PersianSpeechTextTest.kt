package ir.divarfiling.mobile.feature.ai.voice.experimental

import org.junit.Assert.assertEquals
import org.junit.Test

class PersianSpeechTextTest {
    @Test fun domainPhrase() {
        assertEquals("قیمتِ مِلک ۱۲.۵ میلیارد", PersianSpeechText.prepare("قیمت ملک ۱۲.۵ میلیارد", true, emptyMap()))
    }
    @Test fun disabledRulesPreserveText() {
        assertEquals("قیمت ملک", PersianSpeechText.prepare("قیمت ملک", false, emptyMap()))
    }
    @Test fun explicitDiacriticsPreserved() {
        assertEquals("قیمت ملکِ", PersianSpeechText.prepare("قیمت ملکِ", true, emptyMap()))
    }
    @Test fun dictionaryOverride() {
        assertEquals("قیمتِ مِلکِ", PersianSpeechText.prepare("قیمت ملک", true, mapOf("قیمت ملک" to "قیمتِ مِلکِ")))
    }
    @Test fun doesNotReplaceWordFragments() {
        assertEquals("قیمت ملکی", PersianSpeechText.prepare("قیمت ملکی", true, emptyMap()))
    }
    @Test fun dictionaryParser() {
        assertEquals(mapOf("ملک" to "مِلک"), PersianSpeechText.parseDictionary("ملک=مِلک\ninvalid\n=empty"))
    }
}
