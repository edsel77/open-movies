package com.openmovies.tv.ui.screens

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.*
import com.openmovies.tv.data.api.TmdbClient
import com.openmovies.tv.data.model.MediaItem
import kotlinx.coroutines.launch

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun SearchScreen(
    onBack: () -> Unit,
    onItemClick: (MediaItem) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var results by remember { mutableStateOf<List<MediaItem>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }
    var showNumbers by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("open_movies_prefs", Context.MODE_PRIVATE) }
    var recentSearches by remember {
        val saved = prefs.getString("recent_searches", "")
            ?.split("|")
            ?.filter { it.isNotBlank() }
            .orEmpty()
        mutableStateOf(saved)
    }

    val suggestedSearches = remember {
        listOf("spider-man", "stranger things", "avengers", "oppenheimer", "anime")
    }
    val leftList = remember(recentSearches) {
        (recentSearches + suggestedSearches.filter { sug ->
            recentSearches.none { it.equals(sug, ignoreCase = true) }
        }).take(5)
    }

    fun clearRecentSearches() {
        recentSearches = emptyList()
        prefs.edit().remove("recent_searches").apply()
    }

    fun saveRecentSearch(term: String) {
        val clean = term.trim()
        if (clean.length < 2) return
        val updated = (listOf(clean) + recentSearches.filterNot { it.equals(clean, ignoreCase = true) }).take(5)
        recentSearches = updated
        prefs.edit().putString("recent_searches", updated.joinToString("|")).apply()
    }

    fun performSearch(searchQuery: String = query, saveToRecent: Boolean = true) {
        if (searchQuery.isBlank()) {
            results = emptyList()
            return
        }
        if (saveToRecent) {
            saveRecentSearch(searchQuery)
        }
        scope.launch {
            isLoading = true
            try {
                results = TmdbClient.api.searchMulti(searchQuery.trim()).results
                    .filter { it.posterPath != null && (it.mediaType == "movie" || it.mediaType == "tv") }
            } catch (_: Exception) {
                results = emptyList()
            } finally {
                isLoading = false
            }
        }
    }

    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
            if (!spoken.isNullOrBlank()) {
                query = spoken
                performSearch(spoken)
            }
        }
    }

    LaunchedEffect(query) {
        if (query.trim().length >= 2) {
            kotlinx.coroutines.delay(400)
            performSearch(query, saveToRecent = false)
        } else if (query.isEmpty()) {
            results = emptyList()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F0F0F))
            .padding(horizontal = 40.dp, vertical = 20.dp)
    ) {
        // Top Bar: Back + Mic + Search Pill + Brand
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Button(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }

            Button(onClick = {
                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(
                        RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                        RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                    )
                    putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak a movie or TV show...")
                }
                try {
                    speechLauncher.launch(intent)
                } catch (_: Exception) {
                    // Speech recognizer not available on this device
                }
            }) {
                Icon(Icons.Default.Mic, contentDescription = "Voice Search")
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .background(Color(0xFF272727), RoundedCornerShape(24.dp))
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Text(
                    text = if (query.isEmpty()) "Search movies & TV shows" else query,
                    color = if (query.isEmpty()) Color(0xFFAAAAAA) else Color.White,
                    fontSize = 16.sp
                )
            }

            Text(
                text = "OPENMOVIES",
                color = Color(0xFFE50914),
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.5.sp
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Middle Section: Left Suggestions + Right YouTube-style 7-col Keyboard
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(40.dp),
            verticalAlignment = Alignment.Top
        ) {
            // Left: Recent searches + Suggested searches (always 5 rows)
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.width(240.dp)
            ) {
                leftList.forEach { term ->
                    val isRecent = recentSearches.any { it.equals(term, ignoreCase = true) }
                    Button(
                        onClick = {
                            query = term
                            performSearch(term)
                        },
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            if (isRecent) Icons.Default.History else Icons.Default.Search,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(term, fontSize = 14.sp)
                    }
                }

                if (recentSearches.isNotEmpty()) {
                    Button(
                        onClick = { clearRecentSearches() },
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Clear searches", fontSize = 13.sp, color = Color(0xFFFF8A80))
                    }
                }
            }

            // Right: YouTube-style compact keyboard
            YouTubeTvKeyboard(
                showNumbers = showNumbers,
                onToggleNumbers = { showNumbers = !showNumbers },
                onChar = { ch -> query += ch },
                onSpace = { if (query.isNotEmpty() && !query.endsWith(" ")) query += " " },
                onBackspace = { if (query.isNotEmpty()) query = query.dropLast(1) },
                onClear = { query = "" },
                onSearch = { performSearch() }
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Bottom Section: Horizontal Results Row
        Text(
            text = if (query.isBlank()) "Search results will appear here" else "Results for \"$query\"",
            color = Color(0xFFCCCCCC),
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(10.dp))

        Box(modifier = Modifier.fillMaxSize()) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = Color(0xFFE50914)
                )
            } else {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(results, key = { "${it.mediaType}_${it.id}" }) { item ->
                        MediaPosterCard(item = item, onClick = { onItemClick(item) })
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun YouTubeTvKeyboard(
    showNumbers: Boolean,
    onToggleNumbers: () -> Unit,
    onChar: (String) -> Unit,
    onSpace: () -> Unit,
    onBackspace: () -> Unit,
    onClear: () -> Unit,
    onSearch: () -> Unit
) {
    val rows = if (showNumbers) {
        listOf(
            listOf("1", "2", "3", "4", "5", "6", "7"),
            listOf("8", "9", "0", "-", ":", "'", ".")
        )
    } else {
        listOf(
            listOf("A", "B", "C", "D", "E", "F", "G"),
            listOf("H", "I", "J", "K", "L", "M", "N"),
            listOf("O", "P", "Q", "R", "S", "T", "U"),
            listOf("V", "W", "X", "Y", "Z", "-", "'")
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        rows.forEachIndexed { index, row ->
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                row.forEach { key ->
                    Button(
                        onClick = { onChar(key.lowercase()) },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(key, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
                if (index == 0) {
                    Button(
                        onClick = onBackspace,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.Backspace,
                            contentDescription = "Backspace",
                            modifier = Modifier.size(16.dp)
                        )
                    }
                } else if (index == 1) {
                    Button(
                        onClick = onToggleNumbers,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(if (showNumbers) "ABC" else "&123", fontSize = 12.sp)
                    }
                }
            }
        }

        // Bottom action row: SPACE | CLEAR | SEARCH
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = onSpace,
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 6.dp)
            ) {
                Text("SPACE", fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = onClear,
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 6.dp)
            ) {
                Text("CLEAR", fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = onSearch,
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 6.dp)
            ) {
                Text("SEARCH", fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
