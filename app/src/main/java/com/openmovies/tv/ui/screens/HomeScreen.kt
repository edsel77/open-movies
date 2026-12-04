package com.openmovies.tv.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusRestorer
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.tv.material3.*
import coil.compose.AsyncImage
import com.openmovies.tv.R
import com.openmovies.tv.data.model.MediaItem
import com.openmovies.tv.ui.viewmodel.HomeViewModel

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun HomeScreen(
    onItemClick: (MediaItem) -> Unit,
    onPlayClick: (MediaItem) -> Unit,
    onSearchClick: () -> Unit,
    onCategoryClick: () -> Unit,
    onBrowseClick: (String) -> Unit,
    onServiceClick: (String) -> Unit,
    hasUpdate: Boolean = false,
    onUpdateClick: () -> Unit = {},
    viewModel: HomeViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()
    var mediaFilter by remember { mutableStateOf("all") } // "all", "movie", "tv"

    val filteredRows = remember(state.rows, mediaFilter) {
        when (mediaFilter) {
            "movie" -> state.rows.filter {
                it.title.contains("Movie", ignoreCase = true) ||
                    it.title.contains("Trending", ignoreCase = true) ||
                    it.title.contains("Top 10", ignoreCase = true)
            }
            "tv" -> state.rows.filter {
                it.title.contains("TV", ignoreCase = true) ||
                    it.title.contains("Anime", ignoreCase = true) ||
                    it.title.contains("Drama", ignoreCase = true) ||
                    it.title.contains("Netflix", ignoreCase = true)
            }
            else -> state.rows
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0D0D0F))
    ) {
        when {
            state.isLoading -> {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = Color(0xFFE50914)
                )
            }
            state.error != null -> {
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(text = state.error ?: "Error", color = Color.White)
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = { viewModel.loadHome() }) {
                        Text("Retry")
                    }
                }
            }
            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 48.dp)
                ) {
                    val featuredItems = filteredRows.firstOrNull()?.items?.take(5).orEmpty()
                    if (featuredItems.isNotEmpty()) {
                        item {
                            FeaturedBanner(
                                items = featuredItems,
                                onPlayClick = onPlayClick,
                                onMoreInfoClick = onItemClick,
                                onSearchClick = onSearchClick,
                                onCategoryClick = onCategoryClick,
                                onBrowseClick = onBrowseClick,
                                hasUpdate = hasUpdate,
                                onUpdateClick = onUpdateClick,
                                mediaFilter = mediaFilter,
                                onFilterChange = { selected ->
                                    mediaFilter = if (mediaFilter == selected) "all" else selected
                                }
                            )
                        }
                    } else {
                        item {
                            TopHeader(
                                onSearchClick = onSearchClick,
                                onCategoryClick = onCategoryClick,
                                onBrowseClick = onBrowseClick,
                                hasUpdate = hasUpdate,
                                onUpdateClick = onUpdateClick,
                                mediaFilter = mediaFilter,
                                onFilterChange = { selected ->
                                    mediaFilter = if (mediaFilter == selected) "all" else selected
                                }
                            )
                        }
                    }

                    item {
                        PickServiceRow(onServiceClick = onServiceClick)
                    }

                    items(filteredRows) { row ->
                        MediaRowSection(
                            title = row.title,
                            items = row.items,
                            onItemClick = onItemClick
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun TopHeader(
    onSearchClick: () -> Unit,
    onCategoryClick: () -> Unit,
    onBrowseClick: (String) -> Unit,
    hasUpdate: Boolean,
    onUpdateClick: () -> Unit,
    mediaFilter: String,
    onFilterChange: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 48.dp, vertical = 20.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.app_logo),
                contentDescription = "OpenMovies Logo",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(8.dp))
            )
            Text(
                text = "OPENMOVIES",
                style = TextStyle(
                    fontFamily = FontFamily(Font(R.font.bebas_neue)),
                    color = Color.White,
                    fontSize = 32.sp,
                    letterSpacing = 3.sp,
                    shadow = Shadow(
                        color = Color(0xFFE50914),
                        offset = Offset(0f, 2f),
                        blurRadius = 8f
                    )
                )
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = { onBrowseClick("movie") },
                colors = ButtonDefaults.colors(
                    containerColor = if (mediaFilter == "movie") Color(0xFFE50914) else Color(0xAA222226),
                    contentColor = Color.White
                )
            ) {
                Text("Movies")
            }

            Button(
                onClick = { onBrowseClick("tv") },
                colors = ButtonDefaults.colors(
                    containerColor = if (mediaFilter == "tv") Color(0xFFE50914) else Color(0xAA222226),
                    contentColor = Color.White
                )
            ) {
                Text("Series")
            }

            Button(onClick = onCategoryClick) {
                Text("Categories")
            }

            Button(onClick = onSearchClick) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Search")
            }

            if (hasUpdate) {
                Button(
                    onClick = onUpdateClick,
                    colors = ButtonDefaults.colors(
                        containerColor = Color(0xFFE50914),
                        contentColor = Color.White,
                        focusedContainerColor = Color(0xFFFF1F2B),
                        focusedContentColor = Color.White
                    )
                ) {
                    Text("Update")
                }
            }
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun FeaturedBanner(
    items: List<MediaItem>,
    onPlayClick: (MediaItem) -> Unit,
    onMoreInfoClick: (MediaItem) -> Unit,
    onSearchClick: () -> Unit,
    onCategoryClick: () -> Unit,
    onBrowseClick: (String) -> Unit,
    hasUpdate: Boolean,
    onUpdateClick: () -> Unit,
    mediaFilter: String,
    onFilterChange: (String) -> Unit
) {
    var currentIndex by remember { mutableIntStateOf(0) }
    val item = items.getOrElse(currentIndex) { items.first() }
    val playFocusRequester = remember { FocusRequester() }

    LaunchedEffect(items.size) {
        while (items.size > 1) {
            kotlinx.coroutines.delay(6000)
            currentIndex = (currentIndex + 1) % items.size
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(430.dp)
    ) {
        AsyncImage(
            model = item.backdropUrl(),
            contentDescription = item.displayTitle,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(Color(0xE60D0D0F), Color(0x400D0D0F), Color.Transparent)
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0x990D0D0F), Color(0x330D0D0F), Color(0xFF0D0D0F))
                    )
                )
        )
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .focusProperties { down = playFocusRequester }
        ) {
            TopHeader(
                onSearchClick = onSearchClick,
                onCategoryClick = onCategoryClick,
                onBrowseClick = onBrowseClick,
                hasUpdate = hasUpdate,
                onUpdateClick = onUpdateClick,
                mediaFilter = mediaFilter,
                onFilterChange = onFilterChange
            )
        }
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(32.dp)
                .fillMaxWidth(0.55f)
        ) {
            Text(
                text = item.displayTitle.uppercase(),
                style = TextStyle(
                    color = Color.White,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp,
                    shadow = Shadow(
                        color = Color(0xCC000000),
                        offset = Offset(2f, 4f),
                        blurRadius = 10f
                    )
                ),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(6.dp))
            val meta = buildList {
                if (item.voteAverage > 0) add("★ ${String.format("%.1f", item.voteAverage)}")
                if (item.displayYear.isNotEmpty()) add(item.displayYear)
            }.joinToString("  •  ")
            if (meta.isNotEmpty()) {
                Text(text = meta, color = Color(0xFFFFB400), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(6.dp))
            }
            Text(
                text = item.overview.orEmpty(),
                color = Color(0xFFCCCCCC),
                fontSize = 14.sp,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = { onPlayClick(item) },
                    colors = ButtonDefaults.colors(
                        containerColor = Color.White,
                        contentColor = Color.Black
                    ),
                    modifier = Modifier.focusRequester(playFocusRequester)
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("PLAY", fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = { onMoreInfoClick(item) },
                    colors = ButtonDefaults.colors(
                        containerColor = Color(0xAA222226),
                        contentColor = Color.White
                    )
                ) {
                    Icon(Icons.Default.Info, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("More Info")
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items.indices.forEach { idx ->
                    Box(
                        modifier = Modifier
                            .width(if (idx == currentIndex) 24.dp else 14.dp)
                            .height(4.dp)
                            .background(if (idx == currentIndex) Color(0xFFE50914) else Color(0x66FFFFFF))
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
private fun PickServiceRow(onServiceClick: (String) -> Unit) {
    Column(modifier = Modifier.padding(top = 20.dp)) {
        Text(
            text = "Streaming Services",
            color = Color.White,
            fontSize = 20.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 48.dp, vertical = 8.dp)
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 48.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.focusRestorer()
        ) {
            items(streamingServices, key = { it.id }) { service ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Card(
                        onClick = { onServiceClick(service.id) },
                        modifier = Modifier.size(92.dp)
                    ) {
                        AsyncImage(
                            model = service.logoUrl,
                            contentDescription = service.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Text(
                        text = service.name,
                        color = Color(0xFFCCCCCC),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
private fun MediaRowSection(
    title: String,
    items: List<MediaItem>,
    onItemClick: (MediaItem) -> Unit
) {
    Column(modifier = Modifier.padding(top = 24.dp)) {
        Text(
            text = title,
            color = Color.White,
            fontSize = 20.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 48.dp, vertical = 8.dp)
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 48.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.focusRestorer()
        ) {
            items(items, key = { "${it.mediaType}_${it.id}" }) { item ->
                MediaPosterCard(item = item, onClick = { onItemClick(item) })
            }
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun MediaPosterCard(
    item: MediaItem,
    onClick: () -> Unit
) {
    Column(modifier = Modifier.width(140.dp)) {
        Card(
            onClick = onClick,
            border = CardDefaults.border(
                focusedBorder = Border(
                    border = BorderStroke(3.dp, Color(0xFFE50914))
                )
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
        ) {
            AsyncImage(
                model = item.posterUrl(),
                contentDescription = item.displayTitle,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = item.displayTitle,
            color = Color.White,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(2.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Star,
                contentDescription = null,
                tint = Color(0xFFE50914),
                modifier = Modifier.size(12.dp)
            )
            val metaParts = buildList {
                add(String.format("%.1f", item.voteAverage))
                if (item.displayYear.isNotBlank()) add(item.displayYear)
                add(if (item.isTv) "TV Show" else "Movie")
            }
            Text(
                text = metaParts.joinToString(" • "),
                color = Color(0xFF9CA3AF),
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
