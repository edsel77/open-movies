package com.openmovies.tv.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.*
import coil.compose.AsyncImage
import com.openmovies.tv.data.api.TmdbClient
import com.openmovies.tv.data.model.Episode
import com.openmovies.tv.data.model.MediaDetail
import com.openmovies.tv.data.model.MediaItem

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun DetailsScreen(
    mediaType: String,
    mediaId: Int,
    returnedServerIndex: Int? = null,
    onBack: () -> Unit,
    onPlayClick: (mediaType: String, mediaId: Int, season: Int, episode: Int, serverIndex: Int) -> Unit,
    onItemClick: (MediaItem) -> Unit
) {
    var detail by remember(mediaType, mediaId) { mutableStateOf<MediaDetail?>(null) }
    var isLoading by remember(mediaType, mediaId) { mutableStateOf(true) }
    var selectedSeason by remember(mediaType, mediaId) { mutableIntStateOf(1) }
    var episodes by remember(mediaType, mediaId) { mutableStateOf<List<Episode>>(emptyList()) }
    val serverNames = remember { listOf("vidlink.pro", "vidsrc.to", "vidsrc.pm", "multiembed.mov", "embed.su") }
    var selectedServerIndex by remember { mutableIntStateOf(0) }
    LaunchedEffect(returnedServerIndex) {
        if (returnedServerIndex != null) {
            selectedServerIndex = returnedServerIndex
        }
    }
    val playFocusRequester = remember { FocusRequester() }
    val listState = rememberLazyListState()

    LaunchedEffect(detail) {
        if (detail != null) {
            playFocusRequester.requestFocus()
            kotlinx.coroutines.delay(100)
            listState.scrollToItem(0)
        }
    }

    LaunchedEffect(mediaType, mediaId) {
        isLoading = true
        detail = try {
            if (mediaType == "tv") {
                TmdbClient.api.getTvDetails(mediaId)
            } else {
                TmdbClient.api.getMovieDetails(mediaId)
            }
        } catch (_: Exception) {
            null
        }
        isLoading = false
    }

    LaunchedEffect(mediaType, mediaId, selectedSeason) {
        if (mediaType == "tv") {
            episodes = try {
                TmdbClient.api.getTvSeason(mediaId, selectedSeason).episodes
            } catch (_: Exception) {
                emptyList()
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0D0D0F))
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center),
                color = Color(0xFFE50914)
            )
        } else if (detail != null) {
            val item = detail!!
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
                        Brush.verticalGradient(
                            colors = listOf(Color(0x990D0D0F), Color(0xF20D0D0F))
                        )
                    )
            )

            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(48.dp)
            ) {
                item {
                    Button(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Back")
                    }
                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        text = item.displayTitle,
                        color = Color.White,
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    val meta = buildList {
                        if (item.displayYear.isNotEmpty()) add(item.displayYear)
                        if (item.voteAverage > 0) add("★ ${String.format("%.1f", item.voteAverage)}")
                        item.runtime?.let { add("${it}m") }
                        item.numberOfSeasons?.let { add("$it Seasons") }
                        if (item.genres.isNotEmpty()) add(item.genres.joinToString(", ") { it.name })
                    }.joinToString("  •  ")

                    Text(text = meta, color = Color(0xFFB0B0B0), fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = item.overview.orEmpty(),
                        color = Color(0xFFE0E0E0),
                        fontSize = 15.sp,
                        modifier = Modifier.fillMaxWidth(0.7f)
                    )
                    Spacer(modifier = Modifier.height(24.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(
                            onClick = { onPlayClick(mediaType, mediaId, selectedSeason, 1, selectedServerIndex) },
                            modifier = Modifier.focusRequester(playFocusRequester)
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(if (mediaType == "tv") "Play S${selectedSeason} E1" else "Play")
                        }

                        Button(
                            onClick = {
                                selectedServerIndex = (selectedServerIndex + 1) % serverNames.size
                            },
                            colors = ButtonDefaults.colors(
                                containerColor = Color(0xAA222226),
                                contentColor = Color.White
                            )
                        ) {
                            Text("Server ${selectedServerIndex + 1}")
                        }
                    }
                }

                if (mediaType == "tv" && (item.numberOfSeasons ?: 0) > 0) {
                    item {
                        Spacer(modifier = Modifier.height(28.dp))
                        Text(
                            text = "Episodes",
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items((1..(item.numberOfSeasons ?: 1)).toList()) { seasonNum ->
                                Button(onClick = { selectedSeason = seasonNum }) {
                                    Text(
                                        text = if (selectedSeason == seasonNum) "• Season $seasonNum" else "Season $seasonNum",
                                        fontSize = 14.sp
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            items(episodes, key = { it.id }) { ep ->
                                Card(
                                    onClick = {
                                        onPlayClick("tv", mediaId, ep.seasonNumber, ep.episodeNumber, selectedServerIndex)
                                    },
                                    modifier = Modifier
                                        .width(220.dp)
                                        .height(140.dp)
                                ) {
                                    Box(modifier = Modifier.fillMaxSize()) {
                                        AsyncImage(
                                            model = ep.stillUrl() ?: item.backdropUrl(),
                                            contentDescription = ep.name,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .align(Alignment.BottomCenter)
                                                .background(Color(0xCC000000))
                                                .padding(8.dp)
                                        ) {
                                            Text(
                                                text = "E${ep.episodeNumber}: ${ep.name}",
                                                color = Color.White,
                                                fontSize = 12.sp,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                val recs = item.recommendations?.results.orEmpty()
                if (recs.isNotEmpty()) {
                    item {
                        Spacer(modifier = Modifier.height(36.dp))
                        Text(
                            text = "More Like This",
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            items(recs, key = { it.id }) { rec ->
                                MediaPosterCard(item = rec, onClick = { onItemClick(rec) })
                            }
                        }
                    }
                }
            }
        }
    }
}
