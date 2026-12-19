package com.example.youtubevideosearch.util

import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

/**
 * Formatting and text-cleaning utilities for YouTube API fields.
 */
object DateAndTextUtils {

    private val inputFormats = listOf(
        "yyyy-MM-dd'T'HH:mm:ss'Z'",
        "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'"
    )

    private val htmlEntityRegex = Regex("&#(\\d+);")

    /**
     * Converts an ISO-8601 UTC timestamp (e.g. `2024-05-10T14:30:00Z`) into `May 10, 2024`.
     * Returns the original string if parsing fails.
     */
    fun formatPublishTime(isoTimestamp: String?): String {
        if (isoTimestamp.isNullOrBlank()) return "Unknown date"

        val outputFormat = SimpleDateFormat("MMM d, yyyy", Locale.US)
        for (pattern in inputFormats) {
            try {
                val parser = SimpleDateFormat(pattern, Locale.US).apply {
                    timeZone = TimeZone.getTimeZone("UTC")
                    isLenient = false
                }
                val parsed = parser.parse(isoTimestamp)
                if (parsed != null) {
                    return outputFormat.format(parsed)
                }
            } catch (_: ParseException) {
                // Try the next supported ISO pattern.
            }
        }
        return isoTimestamp
    }

    /**
     * Decodes common HTML entities returned by YouTube snippets (e.g. `&amp;`, `&#39;`).
     */
    fun decodeHtmlEntities(text: String?): String {
        if (text.isNullOrBlank()) return ""
        val namedReplaced = text
            .replace("&amp;", "&")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&quot;", "\"")
            .replace("&apos;", "'")
            .replace("&#39;", "'")

        return htmlEntityRegex.replace(namedReplaced) { match ->
            val codePoint = match.groupValues[1].toIntOrNull()
            if (codePoint != null && codePoint in 1..0x10FFFF) {
                String(Character.toChars(codePoint))
            } else {
                match.value
            }
        }
    }
}
