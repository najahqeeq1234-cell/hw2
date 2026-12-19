package com.example.youtubevideosearch.data.repository

import com.example.youtubevideosearch.data.api.YouTubeApiService
import com.example.youtubevideosearch.data.model.SearchFilters
import com.example.youtubevideosearch.data.model.SortOrder
import com.example.youtubevideosearch.data.model.ThumbnailInfo
import com.example.youtubevideosearch.data.model.Thumbnails
import com.example.youtubevideosearch.data.model.VideoId
import com.example.youtubevideosearch.data.model.VideoSnippet
import com.example.youtubevideosearch.data.model.YouTubeSearchItem
import com.example.youtubevideosearch.data.model.YouTubeSearchResponse
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response
import java.io.IOException

class YouTubeRepositoryTest {

    @Test
    fun searchVideos_blankQuery_returnsEmptyInputError() = runTest {
        val repo = YouTubeRepository(apiService = FakeYouTubeApiService(), apiKey = "valid-key")
        val result = repo.searchVideos("   ")
        assertTrue(result is SearchResult.Error)
        assertEquals(ErrorType.EMPTY_INPUT, (result as SearchResult.Error).type)
    }

    @Test
    fun searchVideos_blankApiKey_returnsInvalidApiKeyError() = runTest {
        val repo = YouTubeRepository(apiService = FakeYouTubeApiService(), apiKey = "")
        val result = repo.searchVideos("android")
        assertTrue(result is SearchResult.Error)
        assertEquals(ErrorType.INVALID_API_KEY, (result as SearchResult.Error).type)
    }

    @Test
    fun searchVideos_networkException_returnsNetworkError() = runTest {
        val repo = YouTubeRepository(
            apiService = FakeYouTubeApiService(shouldThrowIo = true),
            apiKey = "valid-key"
        )
        val result = repo.searchVideos("android")
        assertTrue(result is SearchResult.Error)
        assertEquals(ErrorType.NETWORK, (result as SearchResult.Error).type)
    }

    @Test
    fun searchVideos_invalidApiKeyHttp400_returnsInvalidApiKeyError() = runTest {
        val errorJson = """
            {
              "error": {
                "code": 400,
                "message": "API key not valid. Please pass a valid API key.",
                "errors": [{ "reason": "keyInvalid" }]
              }
            }
        """.trimIndent()
        val repo = YouTubeRepository(
            apiService = FakeYouTubeApiService(
                httpErrorCode = 400,
                httpErrorJson = errorJson
            ),
            apiKey = "bad-key"
        )
        val result = repo.searchVideos("android")
        assertTrue(result is SearchResult.Error)
        assertEquals(ErrorType.INVALID_API_KEY, (result as SearchResult.Error).type)
    }

    @Test
    fun searchVideos_emptyItems_returnsEmptyResult() = runTest {
        val repo = YouTubeRepository(
            apiService = FakeYouTubeApiService(items = emptyList()),
            apiKey = "valid-key"
        )
        val result = repo.searchVideos("xyznonexistent")
        assertTrue(result is SearchResult.Empty)
        assertEquals("xyznonexistent", (result as SearchResult.Empty).query)
    }

    @Test
    fun searchVideos_validResponse_mapsVideoItemsAndForwardsFilters() = runTest {
        val fakeService = FakeYouTubeApiService(
            items = listOf(
                YouTubeSearchItem(
                    id = VideoId(kind = "youtube#video", videoId = "abc123"),
                    snippet = VideoSnippet(
                        publishedAt = "2024-06-01T10:00:00Z",
                        title = "Android &amp; Kotlin",
                        description = "Clean architecture guide",
                        channelTitle = "Dev Channel",
                        thumbnails = Thumbnails(high = ThumbnailInfo(url = "https://img.youtube.com/vi/abc123/hqdefault.jpg"))
                    )
                )
            )
        )
        val repo = YouTubeRepository(apiService = fakeService, apiKey = "valid-key")
        val filters = SearchFilters(sortOrder = SortOrder.VIEW_COUNT)

        val result = repo.searchVideos("kotlin", filters)

        assertTrue(result is SearchResult.Success)
        val videos = (result as SearchResult.Success).videos
        assertEquals(1, videos.size)
        assertEquals("Android & Kotlin", videos.first().title)
        assertEquals("Dev Channel", videos.first().channelTitle)
        assertEquals("Jun 1, 2024", videos.first().publishTime)
        assertEquals("viewCount", fakeService.lastOrder)
    }

    private class FakeYouTubeApiService(
        private val items: List<YouTubeSearchItem> = emptyList(),
        private val shouldThrowIo: Boolean = false,
        private val httpErrorCode: Int? = null,
        private val httpErrorJson: String? = null
    ) : YouTubeApiService {

        var lastOrder: String? = null

        override suspend fun searchVideos(
            part: String,
            type: String,
            query: String,
            maxResults: Int,
            apiKey: String,
            order: String,
            publishedAfter: String?,
            videoDuration: String?,
            channelId: String?
        ): Response<YouTubeSearchResponse> {
            lastOrder = order
            if (shouldThrowIo) {
                throw IOException("Simulated network failure")
            }
            if (httpErrorCode != null) {
                return Response.error(
                    httpErrorCode,
                    (httpErrorJson ?: "{}").toResponseBody("application/json".toMediaType())
                )
            }
            return Response.success(YouTubeSearchResponse(items = items))
        }
    }
}
