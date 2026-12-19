package com.example.youtubevideosearch.ui

import com.example.youtubevideosearch.data.model.VideoItem
import com.example.youtubevideosearch.data.repository.ErrorType

/**
 * Represents all visual states of the YouTube search screen.
 */
sealed class SearchUiState {
    object Initial : SearchUiState()
    object Loading : SearchUiState()
    data class Success(val videos: List<VideoItem>) : SearchUiState()
    data class Empty(val query: String) : SearchUiState()
    data class Error(val type: ErrorType, val message: String) : SearchUiState()
}
