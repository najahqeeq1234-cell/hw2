package com.example.youtubevideosearch.data.repository

import com.example.youtubevideosearch.BuildConfig
import com.example.youtubevideosearch.data.api.RetrofitClient
import com.example.youtubevideosearch.data.api.YouTubeApiService
import com.example.youtubevideosearch.data.model.SearchFilters
import com.example.youtubevideosearch.data.model.VideoItem
import com.example.youtubevideosearch.data.model.YouTubeErrorResponse
import com.example.youtubevideosearch.data.model.YouTubeSearchItem
import com.example.youtubevideosearch.util.DateAndTextUtils
import com.google.gson.Gson
import java.io.IOException

enum class ErrorType {
    EMPTY_INPUT,
    NETWORK,
    INVALID_API_KEY,
    QUOTA_EXCEEDED,
    UNKNOWN
}

sealed class SearchResult {
    data class Success(val videos: List<VideoItem>) : SearchResult()
    data class Empty(val query: String) : SearchResult()
    data class Error(val type: ErrorType, val message: String) : SearchResult()
}

/**
 * Coordinates YouTube search requests, response mapping, and structured error handling.
 */
class YouTubeRepository(
    private val apiService: YouTubeApiService = RetrofitClient.youTubeApiService,
    private val apiKey: String = BuildConfig.YOUTUBE_API_KEY,
    private val gson: Gson = Gson()
) {

    suspend fun searchVideos(
        rawQuery: String,
        filters: SearchFilters = SearchFilters(),
        maxResults: Int = YouTubeApiService.DEFAULT_MAX_RESULTS
    ): SearchResult {
        val query = rawQuery.trim()
        if (query.isEmpty()) {
            return SearchResult.Error(
                type = ErrorType.EMPTY_INPUT,
                message = "Please enter a search term before searching."
            )
        }

        if (apiKey.isBlank()) {
            return SearchResult.Error(
                type = ErrorType.INVALID_API_KEY,
                message = "YouTube API key is missing. Add YOUTUBE_API_KEY to continue."
            )
        }

        val normalizedChannelId = filters.channelId.trim().takeIf { it.isNotEmpty() }

        return try {
            val response = apiService.searchVideos(
                query = query,
                maxResults = maxResults,
                apiKey = apiKey,
                order = filters.sortOrder.apiValue,
                publishedAfter = filters.uploadDate.toPublishedAfterIso(),
                videoDuration = filters.videoDuration.apiValue,
                channelId = normalizedChannelId
            )

            if (response.isSuccessful) {
                val videos = response.body()?.items.orEmpty().mapNotNull(::mapToVideoItem)
                if (videos.isEmpty()) {
                    SearchResult.Empty(query)
                } else {
                    SearchResult.Success(videos)
                }
            } else {
                parseHttpError(response.code(), response.errorBody()?.string())
            }
        } catch (_: IOException) {
            SearchResult.Error(
                type = ErrorType.NETWORK,
                message = "Network error. Please check your internet connection and try again."
            )
        } catch (ex: Exception) {
            SearchResult.Error(
                type = ErrorType.UNKNOWN,
                message = ex.localizedMessage ?: "An unexpected error occurred."
            )
        }
    }

    private fun mapToVideoItem(item: YouTubeSearchItem): VideoItem? {
        val snippet = item.snippet ?: return null
        val videoId = item.id?.videoId ?: return null

        val rawTitle = DateAndTextUtils.decodeHtmlEntities(snippet.title)
        val rawDescription = DateAndTextUtils.decodeHtmlEntities(snippet.description)
        val rawChannel = DateAndTextUtils.decodeHtmlEntities(snippet.channelTitle)
        val rawPublishTime = snippet.publishTime ?: snippet.publishedAt
        val thumbnailUrl = snippet.thumbnails?.high?.url
            ?: snippet.thumbnails?.medium?.url
            ?: snippet.thumbnails?.default?.url
            ?: ""

        return VideoItem(
            videoId = videoId,
            title = rawTitle.ifBlank { "Untitled Video" },
            description = rawDescription.ifBlank { "No description available." },
            publishTime = DateAndTextUtils.formatPublishTime(rawPublishTime),
            channelTitle = rawChannel.ifBlank { "Unknown Channel" },
            thumbnailUrl = thumbnailUrl
        )
    }

    private fun parseHttpError(statusCode: Int, errorBody: String?): SearchResult.Error {
        val parsedError = runCatching {
            errorBody?.let { gson.fromJson(it, YouTubeErrorResponse::class.java) }
        }.getOrNull()

        val reason = parsedError?.error?.errors?.firstOrNull()?.reason.orEmpty()
        val apiMessage = parsedError?.error?.message.orEmpty()

        return when {
            reason.equals("quotaExceeded", ignoreCase = true) ||
                reason.equals("dailyLimitExceeded", ignoreCase = true) -> {
                SearchResult.Error(
                    type = ErrorType.QUOTA_EXCEEDED,
                    message = "YouTube API quota exceeded. Please try again later."
                )
            }
            reason.equals("keyInvalid", ignoreCase = true) ||
                apiMessage.contains("API key", ignoreCase = true) ||
                statusCode == 401 ||
                statusCode == 403 -> {
                SearchResult.Error(
                    type = ErrorType.INVALID_API_KEY,
                    message = "Invalid or unauthorized YouTube API key (HTTP $statusCode)."
                )
            }
            else -> {
                SearchResult.Error(
                    type = ErrorType.UNKNOWN,
                    message = apiMessage.ifBlank { "Request failed with status code $statusCode." }
                )
            }
        }
    }
}
