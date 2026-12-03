package com.openmovies.tv.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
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
import com.openmovies.tv.data.model.Genre
import com.openmovies.tv.data.model.MediaItem

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun CategoryScreen(
    onBack: () -> Unit,
    onItemClick: (MediaItem) -> Unit
) {
    var isSeries by remember { mutableStateOf(false) }
    var genres by remember { mutableStateOf<List<Genre>>(emptyList()) }
    var selectedGenre by remember { mutableStateOf<Genre?>(null) }
    var itemsList by remember { mutableStateOf<List<MediaItem>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(isSeries) {
        isLoading = true
        try {
            val loaded = if (isSeries) {
                TmdbClient.api.getTvGenres().genres
            } else {
                TmdbClient.api.getMovieGenres().genres
            }
            genres = loaded
            selectedGenre = loaded.firstOrNull()
        } catch (_: Exception) {
            isLoading = false
        }
    }

    LaunchedEffect(selectedGenre, isSeries) {
        val genre = selectedGenre ?: return@LaunchedEffect
        isLoading = true
        itemsList = try {
            if (isSeries) {
                TmdbClient.api.discoverTv(withGenres = genre.id.toString()).results
            } else {
                TmdbClient.api.discoverMoviesByGenre(genre.id).results
            }
        } catch (_: Exception) {
            emptyList()
        }
        isLoading = false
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
                    text = "Categories",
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

        Spacer(modifier = Modifier.height(16.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(genres, key = { it.id }) { genre ->
                val isSelected = genre.id == selectedGenre?.id
                Button(
                    onClick = { selectedGenre = genre },
                    colors = ButtonDefaults.colors(
                        containerColor = if (isSelected) Color(0xFFE50914) else Color(0xFF222226),
                        contentColor = Color.White
                    )
                ) {
                    Text(genre.name, fontSize = 14.sp)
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
                    columns = GridCells.Adaptive(minSize = 140.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(itemsList, key = { it.id }) { item ->
                        MediaPosterCard(item = item, onClick = { onItemClick(item) })
                    }
                }
            }
        }
    }
}
