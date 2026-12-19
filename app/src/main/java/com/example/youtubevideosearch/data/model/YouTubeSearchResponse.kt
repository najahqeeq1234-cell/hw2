package com.example.youtubevideosearch.data.model

import com.google.gson.annotations.SerializedName

/**
 * Top-level response returned by YouTube Data API v3 `search.list`.
 */
data class YouTubeSearchResponse(
    @SerializedName("items")
    val items: List<YouTubeSearchItem> = emptyList()
)

data class YouTubeSearchItem(
    @SerializedName("id")
    val id: VideoId? = null,
    @SerializedName("snippet")
    val snippet: VideoSnippet? = null
)

data class VideoId(
    @SerializedName("kind")
    val kind: String? = null,
    @SerializedName("videoId")
    val videoId: String? = null
)

data class VideoSnippet(
    @SerializedName("publishedAt")
    val publishedAt: String? = null,
    @SerializedName("publishTime")
    val publishTime: String? = null,
    @SerializedName("channelId")
    val channelId: String? = null,
    @SerializedName("title")
    val title: String? = null,
    @SerializedName("description")
    val description: String? = null,
    @SerializedName("thumbnails")
    val thumbnails: Thumbnails? = null,
    @SerializedName("channelTitle")
    val channelTitle: String? = null
)

data class Thumbnails(
    @SerializedName("default")
    val default: ThumbnailInfo? = null,
    @SerializedName("medium")
    val medium: ThumbnailInfo? = null,
    @SerializedName("high")
    val high: ThumbnailInfo? = null
)

data class ThumbnailInfo(
    @SerializedName("url")
    val url: String? = null,
    @SerializedName("width")
    val width: Int? = null,
    @SerializedName("height")
    val height: Int? = null
)

/**
 * Clean UI model representing a single YouTube video search result.
 */
data class VideoItem(
    val videoId: String,
    val title: String,
    val description: String,
    val publishTime: String,
    val channelTitle: String,
    val thumbnailUrl: String
)

/**
 * Error payload returned by Google APIs when a request fails (e.g., invalid API key).
 */
data class YouTubeErrorResponse(
    @SerializedName("error")
    val error: YouTubeApiError? = null
)

data class YouTubeApiError(
    @SerializedName("code")
    val code: Int? = null,
    @SerializedName("message")
    val message: String? = null,
    @SerializedName("errors")
    val errors: List<YouTubeErrorDetail>? = null
)

data class YouTubeErrorDetail(
    @SerializedName("reason")
    val reason: String? = null,
    @SerializedName("message")
    val message: String? = null
)
