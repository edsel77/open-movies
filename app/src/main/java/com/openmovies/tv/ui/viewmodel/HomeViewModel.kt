package com.openmovies.tv.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.openmovies.tv.data.api.TmdbClient
import com.openmovies.tv.data.model.MediaItem
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class MediaRow(
    val title: String,
    val items: List<MediaItem>
)

data class HomeUiState(
    val isLoading: Boolean = true,
    val error: String? = null,
    val featured: MediaItem? = null,
    val rows: List<MediaRow> = emptyList()
)

class HomeViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadHome()
    }

    fun loadHome() {
        viewModelScope.launch {
            _uiState.value = HomeUiState(isLoading = true)
            try {
                val trendingDayDeferred = async { TmdbClient.api.getTrending("all", "day").results }
                val trendingTodayMoviesDeferred = async { TmdbClient.api.getTrending("movie", "day").results }
                val animeDeferred = async {
                    TmdbClient.api.discoverTv(withGenres = "16", withOriginalLanguage = "ja").results
                }
                val kdramaDeferred = async {
                    TmdbClient.api.discoverTv(withOriginalLanguage = "ko").results
                }
                val netflixDeferred = async {
                    TmdbClient.api.discoverTv(withWatchProviders = "8", watchRegion = "US").results
                }
                val trendingDeferred = async { TmdbClient.api.getTrending().results }
                val popularMoviesDeferred = async { TmdbClient.api.getPopularMovies().results }
                val topMoviesDeferred = async { TmdbClient.api.getTopRatedMovies().results }
                val popularTvDeferred = async { TmdbClient.api.getPopularTv().results }
                val topTvDeferred = async { TmdbClient.api.getTopRatedTv().results }

                val trendingDay = trendingDayDeferred.await()
                val trending = trendingDeferred.await()
                val rows = listOf(
                    MediaRow("Top 10 Today", trendingDay.take(10)),
                    MediaRow("Trending Today", trendingTodayMoviesDeferred.await()),
                    MediaRow("Anime", animeDeferred.await()),
                    MediaRow("K-Drama", kdramaDeferred.await()),
                    MediaRow("Netflix", netflixDeferred.await()),
                    MediaRow("Trending This Week", trending),
                    MediaRow("Popular Movies", popularMoviesDeferred.await()),
                    MediaRow("Top Rated Movies", topMoviesDeferred.await()),
                    MediaRow("Popular TV Shows", popularTvDeferred.await()),
                    MediaRow("Top Rated TV Shows", topTvDeferred.await())
                ).filter { it.items.isNotEmpty() }

                _uiState.value = HomeUiState(
                    isLoading = false,
                    featured = trending.firstOrNull(),
                    rows = rows
                )
            } catch (e: Exception) {
                _uiState.value = HomeUiState(
                    isLoading = false,
                    error = e.localizedMessage ?: "Failed to load content"
                )
            }
        }
    }
}
