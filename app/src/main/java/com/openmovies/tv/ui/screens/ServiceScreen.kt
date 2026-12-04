package com.openmovies.tv.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.*
import coil.compose.AsyncImage
import com.openmovies.tv.data.api.TmdbClient
import com.openmovies.tv.data.model.MediaItem

data class StreamingService(
    val id: String,
    val name: String,
    val color: Long,
    val logoUrl: String
)

val streamingServices = listOf(
    StreamingService("8", "Netflix", 0xFFE50914, "https://image.tmdb.org/t/p/w185/pbpMk2JmcoNnQwx5JGpXngfoWtp.jpg"),
    StreamingService("337", "Disney+", 0xFF113CCF, "https://image.tmdb.org/t/p/w185/97yvRBw1GzX7fXprcF80er19ot.jpg"),
    StreamingService("1899", "HBO Max", 0xFF7B2BF9, "https://image.tmdb.org/t/p/w185/jbe4gVSfRlbPTdESXhEKpornsfu.jpg"),
    StreamingService("9", "Prime Video", 0xFF00A8E1, "https://image.tmdb.org/t/p/w185/pvske1MyAoymrs5bguRfVqYiM9a.jpg"),
    StreamingService("350", "Apple TV+", 0xFF222226, "https://image.tmdb.org/t/p/w185/mcbz1LgtErU9p4UdbZ0rG6RTWHX.jpg"),
    StreamingService("15", "Hulu", 0xFF1CE783, "https://image.tmdb.org/t/p/w185/bxBlRPEPpMVDc4jMhSrTf2339DW.jpg"),
    StreamingService("531", "Paramount+", 0xFF0064FF, "https://image.tmdb.org/t/p/w185/h5DcR0J2EESLitnhR8xLG1QymTE.jpg"),
    StreamingService("386", "Peacock", 0xFF2C2C2E, "https://image.tmdb.org/t/p/w185/2aGrp1xw3qhwCYvNGAJZPdjfeeX.jpg"),
    StreamingService("283", "Crunchyroll", 0xFFF47521, "https://image.tmdb.org/t/p/w185/fzN5Jok5Ig1eJ7gyNGoMhnLSCfh.jpg"),
    StreamingService("73", "Tubi", 0xFFA855F7, "https://image.tmdb.org/t/p/w185/zLYr7OPvpskMA4S79E3vlCi71iC.jpg"),
    StreamingService("300", "Pluto TV", 0xFF222226, "https://image.tmdb.org/t/p/w185/dB8G41Q6tSL5NBisrIeqByfepBc.jpg"),
    StreamingService("43", "Starz", 0xFF1C1C1E, "https://image.tmdb.org/t/p/w185/yIKwylTLP1u8gl84Is7FItpYLGL.jpg"),
    StreamingService("526", "AMC+", 0xFF22D3EE, "https://image.tmdb.org/t/p/w185/ovmu6uot1XVvsemM2dDySXLiX57.jpg"),
    StreamingService("34", "MGM+", 0xFFC8A45C, "https://image.tmdb.org/t/p/w185/ctiRpS16dlaTXQBSsiFncMrgWmh.jpg")
)

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun ServiceScreen(
    initialProviderId: String,
    onBack: () -> Unit,
    onItemClick: (MediaItem) -> Unit
) {
    var selectedService by remember(initialProviderId) {
        mutableStateOf(
            streamingServices.find { it.id == initialProviderId } ?: streamingServices.first()
        )
    }
    var isSeries by remember { mutableStateOf(false) }
    var itemsList by remember { mutableStateOf<List<MediaItem>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var isLoadingMore by remember { mutableStateOf(false) }
    var currentPage by remember { mutableIntStateOf(1) }
    var totalPages by remember { mutableIntStateOf(1) }
    val gridState = rememberLazyGridState()

    suspend fun fetchPage(page: Int) = if (isSeries) {
        TmdbClient.api.discoverTv(
            withWatchProviders = selectedService.id,
            watchRegion = "US",
            page = page
        )
    } else {
        TmdbClient.api.discoverMoviesByProvider(
            withWatchProviders = selectedService.id,
            watchRegion = "US",
            page = page
        )
    }

    LaunchedEffect(selectedService, isSeries) {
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

    LaunchedEffect(gridState, selectedService, isSeries) {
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
                AsyncImage(
                    model = selectedService.logoUrl,
                    contentDescription = selectedService.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(8.dp))
                )
                Text(
                    text = "${selectedService.name} ${if (isSeries) "Series" else "Movies"}",
                    color = Color.White,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold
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
                    Text("Films")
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

        Spacer(modifier = Modifier.height(16.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(streamingServices, key = { it.id }) { service ->
                val isSelected = service.id == selectedService.id
                Button(
                    onClick = { selectedService = service },
                    colors = ButtonDefaults.colors(
                        containerColor = if (isSelected) Color(service.color) else Color(0xFF222226),
                        contentColor = Color.White
                    )
                ) {
                    AsyncImage(
                        model = service.logoUrl,
                        contentDescription = service.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(20.dp)
                            .clip(RoundedCornerShape(4.dp))
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(service.name, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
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
