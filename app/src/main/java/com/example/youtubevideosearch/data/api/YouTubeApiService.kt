package com.example.youtubevideosearch.data.api

import com.example.youtubevideosearch.data.model.YouTubeSearchResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Retrofit service definition for the YouTube Data API v3 search endpoint.
 */
interface YouTubeApiService {

    @GET("youtube/v3/search")
    suspend fun searchVideos(
        @Query("part") part: String = "snippet",
        @Query("type") type: String = "video",
        @Query("q") query: String,
        @Query("maxResults") maxResults: Int = DEFAULT_MAX_RESULTS,
        @Query("key") apiKey: String,
        @Query("order") order: String = "relevance",
        @Query("publishedAfter") publishedAfter: String? = null,
        @Query("videoDuration") videoDuration: String? = null,
        @Query("channelId") channelId: String? = null
    ): Response<YouTubeSearchResponse>

    companion object {
        const val BASE_URL = "https://www.googleapis.com/"
        const val DEFAULT_MAX_RESULTS = 25
    }
}
