package com.example.youtubevideosearch.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.youtubevideosearch.R
import com.example.youtubevideosearch.data.model.SearchFilters
import com.example.youtubevideosearch.data.model.SortOrder
import com.example.youtubevideosearch.data.model.UploadDateFilter
import com.example.youtubevideosearch.data.model.VideoDurationFilter
import com.example.youtubevideosearch.data.model.VideoItem
import com.example.youtubevideosearch.data.repository.ErrorType
import com.example.youtubevideosearch.databinding.ActivityMainBinding
import kotlinx.coroutines.launch

/**
 * Main screen allowing users to search YouTube videos, view results, and apply filters.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: MainViewModel by viewModels()
    private lateinit var videoAdapter: VideoAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupSearchInput()
        setupFilterPanel()
        observeViewModel()
    }

    private fun setupRecyclerView() {
        videoAdapter = VideoAdapter(::openVideoInYouTube)
        binding.rvVideos.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = videoAdapter
            setHasFixedSize(false)
        }
    }

    private fun setupSearchInput() {
        binding.btnSearch.setOnClickListener {
            triggerSearch()
        }

        binding.etSearchQuery.setOnEditorActionListener { _, actionId, event ->
            val isSearchAction = actionId == EditorInfo.IME_ACTION_SEARCH ||
                actionId == EditorInfo.IME_ACTION_DONE
            val isEnterKey = event?.keyCode == KeyEvent.KEYCODE_ENTER &&
                event.action == KeyEvent.ACTION_DOWN

            if (isSearchAction || isEnterKey) {
                triggerSearch()
                true
            } else {
                false
            }
        }

        binding.btnRetry.setOnClickListener {
            viewModel.retry()
        }
    }

    private fun setupFilterPanel() {
        val sortOptions = SortOrder.entries.map { it.displayLabel }
        binding.spinnerSortOrder.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            sortOptions
        )

        val dateOptions = UploadDateFilter.entries.map { it.displayLabel }
        binding.spinnerUploadDate.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            dateOptions
        )

        val durationOptions = VideoDurationFilter.entries.map { it.displayLabel }
        binding.spinnerDuration.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            durationOptions
        )

        binding.btnToggleFilters.setOnClickListener {
            val isVisible = binding.layoutFilters.visibility == View.VISIBLE
            binding.layoutFilters.visibility = if (isVisible) View.GONE else View.VISIBLE
        }

        binding.btnApplyFilters.setOnClickListener {
            val selectedFilters = SearchFilters(
                sortOrder = SortOrder.entries[binding.spinnerSortOrder.selectedItemPosition],
                uploadDate = UploadDateFilter.entries[binding.spinnerUploadDate.selectedItemPosition],
                videoDuration = VideoDurationFilter.entries[binding.spinnerDuration.selectedItemPosition],
                channelId = binding.etChannelId.text.toString().trim()
            )
            binding.layoutFilters.visibility = View.GONE
            viewModel.updateFilters(selectedFilters)
            if (binding.etSearchQuery.text.toString().trim().isNotEmpty()) {
                hideKeyboard()
            }
        }

        binding.btnResetFilters.setOnClickListener {
            binding.spinnerSortOrder.setSelection(0)
            binding.spinnerUploadDate.setSelection(0)
            binding.spinnerDuration.setSelection(0)
            binding.etChannelId.text?.clear()
            binding.layoutFilters.visibility = View.GONE
            viewModel.resetFilters()
        }
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.uiState.collect(::renderUiState)
                }
                launch {
                    viewModel.filters.collect(::renderFilterIndicator)
                }
            }
        }
    }

    private fun renderUiState(state: SearchUiState) {
        when (state) {
            is SearchUiState.Initial -> {
                binding.progressBar.visibility = View.GONE
                binding.rvVideos.visibility = View.GONE
                binding.tvResultsCount.visibility = View.GONE
                binding.layoutStatusState.visibility = View.VISIBLE
                binding.btnRetry.visibility = View.GONE
                binding.ivStatusIcon.setImageResource(R.drawable.ic_youtube_empty)
                binding.tvStatusTitle.text = getString(R.string.initial_title)
                binding.tvStatusMessage.text = getString(R.string.initial_message)
            }

            is SearchUiState.Loading -> {
                binding.progressBar.visibility = View.VISIBLE
                binding.rvVideos.visibility = View.GONE
                binding.tvResultsCount.visibility = View.GONE
                binding.layoutStatusState.visibility = View.GONE
            }

            is SearchUiState.Success -> {
                binding.progressBar.visibility = View.GONE
                binding.layoutStatusState.visibility = View.GONE
                binding.rvVideos.visibility = View.VISIBLE
                binding.tvResultsCount.visibility = View.VISIBLE
                binding.tvResultsCount.text = getString(R.string.results_count_format, state.videos.size)
                videoAdapter.submitList(state.videos) {
                    binding.rvVideos.scrollToPosition(0)
                }
            }

            is SearchUiState.Empty -> {
                binding.progressBar.visibility = View.GONE
                binding.rvVideos.visibility = View.GONE
                binding.tvResultsCount.visibility = View.GONE
                binding.layoutStatusState.visibility = View.VISIBLE
                binding.btnRetry.visibility = View.GONE
                binding.ivStatusIcon.setImageResource(R.drawable.ic_video_placeholder)
                binding.tvStatusTitle.text = getString(R.string.empty_title)
                binding.tvStatusMessage.text = getString(R.string.empty_message_format, state.query)
                videoAdapter.submitList(emptyList())
            }

            is SearchUiState.Error -> {
                binding.progressBar.visibility = View.GONE
                if (state.type == ErrorType.EMPTY_INPUT) {
                    binding.etSearchQuery.error = state.message
                    Toast.makeText(this, state.message, Toast.LENGTH_SHORT).show()
                    return
                }
                binding.rvVideos.visibility = View.GONE
                binding.tvResultsCount.visibility = View.GONE
                binding.layoutStatusState.visibility = View.VISIBLE
                binding.ivStatusIcon.setImageResource(R.drawable.ic_error_outline)
                binding.tvStatusTitle.text = getString(R.string.error_title)
                binding.tvStatusMessage.text = state.message
                binding.btnRetry.visibility = if (state.type == ErrorType.NETWORK) {
                    View.VISIBLE
                } else {
                    View.GONE
                }
                videoAdapter.submitList(emptyList())
            }
        }
    }

    private fun renderFilterIndicator(filters: SearchFilters) {
        val tintColor = if (filters.hasActiveFilters()) {
            R.color.youtube_red
        } else {
            R.color.text_primary
        }
        binding.btnToggleFilters.iconTint = ContextCompat.getColorStateList(this, tintColor)
    }

    private fun triggerSearch() {
        binding.etSearchQuery.error = null
        val query = binding.etSearchQuery.text.toString()
        if (query.trim().isEmpty()) {
            val message = "Please enter a search term before searching."
            binding.etSearchQuery.error = message
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
            return
        }
        hideKeyboard()
        viewModel.search(query)
    }

    private fun openVideoInYouTube(video: VideoItem) {
        val intent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("https://www.youtube.com/watch?v=${video.videoId}")
        )
        runCatching { startActivity(intent) }
    }

    private fun hideKeyboard() {
        val imm = getSystemService(INPUT_METHOD_SERVICE) as? InputMethodManager
        imm?.hideSoftInputFromWindow(binding.etSearchQuery.windowToken, 0)
    }
}
