package com.openmovies.tv.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.*
import com.openmovies.tv.data.api.TmdbClient
import com.openmovies.tv.data.model.MediaItem

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun MediaBrowseScreen(
    initialMediaType: String,
    onBack: () -> Unit,
    onItemClick: (MediaItem) -> Unit
) {
    var isSeries by remember(initialMediaType) { mutableStateOf(initialMediaType == "tv") }
    var itemsList by remember { mutableStateOf<List<MediaItem>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var isLoadingMore by remember { mutableStateOf(false) }
    var currentPage by remember { mutableIntStateOf(1) }
    var totalPages by remember { mutableIntStateOf(1) }
    val gridState = rememberLazyGridState()

    suspend fun fetchPage(page: Int) = if (isSeries) {
        TmdbClient.api.getPopularTv(page = page)
    } else {
        TmdbClient.api.getPopularMovies(page = page)
    }

    LaunchedEffect(isSeries) {
        isLoading = true
        isLoadingMore = false
        currentPage = 1
        totalPages = 1
        itemsList = emptyList()
        try {
            val response = fetchPage(1)
            itemsList = response.results.distinctBy { it.id }
            totalPages = response.totalPages
        } catch (_: Exception) {
            itemsList = emptyList()
        }
        isLoading = false
    }

    LaunchedEffect(gridState, isSeries) {
        snapshotFlow {
            val layoutInfo = gridState.layoutInfo
            val lastVisible = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1
            lastVisible to layoutInfo.totalItemsCount
        }.collect { (lastVisible, totalItems) ->
            if (
                totalItems > 0 &&
                lastVisible >= totalItems - 10 &&
                !isLoading &&
                !isLoadingMore &&
                currentPage < totalPages
            ) {
                isLoadingMore = true
                val nextPage = currentPage + 1
                try {
                    val response = fetchPage(nextPage)
                    itemsList = (itemsList + response.results).distinctBy { it.id }
                    currentPage = nextPage
                    totalPages = response.totalPages
                } catch (_: Exception) {
                    // Keep existing items if loading the next page fails.
                }
                isLoadingMore = false
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0D0D0F))
            .padding(horizontal = 48.dp, vertical = 24.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Button(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Text(
                    text = if (isSeries) "Series" else "Movies",
                    color = Color.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { isSeries = false },
                    colors = ButtonDefaults.colors(
                        containerColor = if (!isSeries) Color(0xFFE50914) else Color(0xFF222226),
                        contentColor = Color.White
                    )
                ) {
                    Text("Movies")
                }
                Button(
                    onClick = { isSeries = true },
                    colors = ButtonDefaults.colors(
                        containerColor = if (isSeries) Color(0xFFE50914) else Color(0xFF222226),
                        contentColor = Color.White
                    )
                ) {
                    Text("Series")
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Box(modifier = Modifier.fillMaxSize()) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = Color(0xFFE50914)
                )
            } else {
                LazyVerticalGrid(
                    state = gridState,
                    columns = GridCells.Adaptive(minSize = 140.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(itemsList, key = { it.id }) { item ->
                        MediaPosterCard(item = item, onClick = { onItemClick(item) })
                    }
                    if (isLoadingMore) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = Color(0xFFE50914))
                            }
                        }
                    }
                }
            }
        }
    }
}
