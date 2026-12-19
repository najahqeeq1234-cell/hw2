package com.example.youtubevideosearch.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.youtubevideosearch.data.model.SearchFilters
import com.example.youtubevideosearch.data.repository.SearchResult
import com.example.youtubevideosearch.data.repository.YouTubeRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Holds search state, active filters, and triggers off-main-thread YouTube API requests.
 */
class MainViewModel(
    private val repository: YouTubeRepository = YouTubeRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow<SearchUiState>(SearchUiState.Initial)
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    private val _filters = MutableStateFlow(SearchFilters())
    val filters: StateFlow<SearchFilters> = _filters.asStateFlow()

    private var lastQuery: String = ""
    private var searchJob: Job? = null

    fun search(query: String) {
        val trimmed = query.trim()
        if (trimmed.isNotEmpty()) {
            lastQuery = trimmed
        }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            if (trimmed.isNotEmpty()) {
                _uiState.value = SearchUiState.Loading
            }
            when (val result = repository.searchVideos(query, _filters.value)) {
                is SearchResult.Success -> {
                    _uiState.value = SearchUiState.Success(result.videos)
                }
                is SearchResult.Empty -> {
                    _uiState.value = SearchUiState.Empty(result.query)
                }
                is SearchResult.Error -> {
                    _uiState.value = SearchUiState.Error(result.type, result.message)
                }
            }
        }
    }

    fun retry() {
        search(lastQuery)
    }

    fun updateFilters(newFilters: SearchFilters, triggerSearchIfQueryPresent: Boolean = true) {
        _filters.value = newFilters
        if (triggerSearchIfQueryPresent && lastQuery.isNotBlank()) {
            search(lastQuery)
        }
    }

    fun resetFilters(triggerSearchIfQueryPresent: Boolean = true) {
        updateFilters(SearchFilters(), triggerSearchIfQueryPresent)
    }
}
