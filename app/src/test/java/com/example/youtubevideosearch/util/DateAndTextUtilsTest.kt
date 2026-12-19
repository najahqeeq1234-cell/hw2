package com.example.youtubevideosearch.util

import org.junit.Assert.assertEquals
import org.junit.Test

class DateAndTextUtilsTest {

    @Test
    fun formatPublishTime_formatsValidIsoTimestamp() {
        val formatted = DateAndTextUtils.formatPublishTime("2024-05-10T14:30:00Z")
        assertEquals("May 10, 2024", formatted)
    }

    @Test
    fun formatPublishTime_returnsFallbackWhenBlank() {
        assertEquals("Unknown date", DateAndTextUtils.formatPublishTime(""))
        assertEquals("Unknown date", DateAndTextUtils.formatPublishTime(null))
    }

    @Test
    fun decodeHtmlEntities_decodesCommonAndNumericEntities() {
        val raw = "Kotlin &amp; Android &#39;Live&#39; &quot;2024&quot; &#33;"
        assertEquals("Kotlin & Android 'Live' \"2024\" !", DateAndTextUtils.decodeHtmlEntities(raw))
    }
}
