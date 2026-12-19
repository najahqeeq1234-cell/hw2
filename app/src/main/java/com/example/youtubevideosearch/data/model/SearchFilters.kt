package com.example.youtubevideosearch.data.model

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

/**
 * Supported sort orders for YouTube search.list (`order` query parameter).
 */
enum class SortOrder(val apiValue: String, val displayLabel: String) {
    RELEVANCE("relevance", "Relevance"),
    VIEW_COUNT("viewCount", "View Count"),
    RATING("rating", "Rating")
}

/**
 * Upload date presets converted into RFC 3339 timestamps for `publishedAfter`.
 */
enum class UploadDateFilter(val displayLabel: String, private val daysBack: Int?) {
    ANY("Any time", null),
    TODAY("Today", 1),
    THIS_WEEK("This week", 7),
    THIS_MONTH("This month", 30),
    THIS_YEAR("This year", 365);

    fun toPublishedAfterIso(nowMillis: Long = System.currentTimeMillis()): String? {
        val days = daysBack ?: return null
        val calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            timeInMillis = nowMillis
            add(Calendar.DAY_OF_YEAR, -days)
        }
        val formatter = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        return formatter.format(calendar.time)
    }
}

/**
 * Supported video duration buckets for `videoDuration`.
 */
enum class VideoDurationFilter(val apiValue: String?, val displayLabel: String) {
    ANY(null, "Any duration"),
    SHORT("short", "Short (< 4 min)"),
    MEDIUM("medium", "Medium (4–20 min)"),
    LONG("long", "Long (> 20 min)")
}

/**
 * Combined optional sorting and filtering parameters for a search query.
 */
data class SearchFilters(
    val sortOrder: SortOrder = SortOrder.RELEVANCE,
    val uploadDate: UploadDateFilter = UploadDateFilter.ANY,
    val videoDuration: VideoDurationFilter = VideoDurationFilter.ANY,
    val channelId: String = ""
) {
    fun hasActiveFilters(): Boolean {
        return sortOrder != SortOrder.RELEVANCE ||
            uploadDate != UploadDateFilter.ANY ||
            videoDuration != VideoDurationFilter.ANY ||
            channelId.isNotBlank()
    }
}
