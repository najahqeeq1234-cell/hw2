# YouTube Video Search App

An Android application built in **Kotlin** for **Mobile App Development 2 (Assignment 2)** that searches YouTube videos using the **YouTube Data API v3** and displays results in a clean `RecyclerView` interface.

## Features

- **Search Input**: `EditText` with both a **Search** button and keyboard search action (`IME_ACTION_SEARCH` / Enter).
- **YouTube Data API v3 Integration**: Fetches video results via Retrofit (`youtube/v3/search`) with `part=snippet`, `type=video`, and `maxResults=25`.
- **RecyclerView Display**: Each card displays:
  - Video thumbnail (loaded and cached with **Glide**)
  - Video title (HTML entities decoded)
  - Channel title
  - Formatted publish date
  - Video description
  - Tapping a card opens the video in YouTube / browser.
- **Loading Feedback**: Displays a `ProgressBar` while fetching data and hides it on completion or error.
- **Error Handling**:
  - Empty query validation
  - Network connection errors with a **Retry** button
  - Empty result sets ("No Results Found")
  - Invalid/missing API key and quota exceeded errors
- **Extra Credit — Sorting & Filtering**:
  - **Sort by**: Relevance, View Count, or Rating (`order`)
  - **Filter by**: Upload Date (`publishedAfter`), Video Duration (`videoDuration`), and optional Channel ID (`channelId`).

## Project Structure

```text
app/src/main/java/com/example/youtubevideosearch/
├── data/
│   ├── api/
│   │   ├── RetrofitClient.kt          # Singleton OkHttp + Retrofit client
│   │   └── YouTubeApiService.kt       # YouTube v3 search endpoint
│   ├── model/
│   │   ├── SearchFilters.kt           # Sort order, upload date, duration, channel filters
│   │   └── YouTubeSearchResponse.kt   # API response, error, and UI models
│   └── repository/
│       └── YouTubeRepository.kt       # Request execution, mapping, and error handling
├── ui/
│   ├── MainActivity.kt                # Search UI, filter panel, state rendering
│   ├── MainViewModel.kt               # Coroutine-based state management
│   ├── SearchUiState.kt               # Sealed UI states (Initial, Loading, Success, Empty, Error)
│   └── VideoAdapter.kt                # RecyclerView ListAdapter + Glide binding
└── util/
    └── DateAndTextUtils.kt            # ISO date formatting and HTML entity decoding
```

## Tech Stack

- **Language**: Kotlin
- **Networking**: Retrofit 2, Gson Converter, OkHttp Logging Interceptor
- **Concurrency**: Kotlin Coroutines & `ViewModel` (`viewModelScope`)
- **Image Loading**: Glide 4
- **UI**: Material Components 3, ConstraintLayout, ViewBinding, RecyclerView

## Setup Instructions

1. Clone this repository:
   ```bash
   git clone <your-repo-url>
   ```
2. Open the `YouTubeVideoSearchApp` folder in **Android Studio** (Giraffe or newer recommended).
3. Let Android Studio complete **Gradle Sync** (it will automatically use the configured Gradle version and download dependencies).
4. *(Optional)* To use your own YouTube Data API v3 key instead of the assignment default, add the following line to `local.properties`:
   ```properties
   YOUTUBE_API_KEY=your_api_key_here
   ```
5. Run the app on an Android Emulator or physical device (API 24+ / Android 7.0 or higher) with an active internet connection.

## Running Unit Tests

Run unit tests directly in **Android Studio** by right-clicking `app/src/test` and selecting **Run 'Tests'**, or from the terminal once Gradle is configured:
```bash
gradle testDebugUnitTest
```
