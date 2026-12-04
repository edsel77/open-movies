package com.openmovies.tv

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.tv.material3.Button
import androidx.tv.material3.ButtonDefaults
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Surface
import androidx.tv.material3.SurfaceDefaults
import androidx.tv.material3.Text
import androidx.tv.material3.darkColorScheme
import com.openmovies.tv.ui.screens.CategoryScreen
import com.openmovies.tv.ui.screens.DetailsScreen
import com.openmovies.tv.ui.screens.HomeScreen
import com.openmovies.tv.ui.screens.MediaBrowseScreen
import com.openmovies.tv.ui.screens.PlayerScreen
import com.openmovies.tv.ui.screens.SearchScreen
import com.openmovies.tv.ui.screens.ServiceScreen
import com.openmovies.tv.update.AppUpdater
import com.openmovies.tv.update.UpdateInfo
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalTvMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                var availableUpdate by remember { mutableStateOf<UpdateInfo?>(null) }
                var showUpdateDialog by remember { mutableStateOf(false) }

                LaunchedEffect(Unit) {
                    val found = AppUpdater.checkForUpdate()
                    if (found != null) {
                        availableUpdate = found
                        showUpdateDialog = true
                    }
                }

                OpenMoviesNavHost(
                    hasUpdate = availableUpdate != null,
                    onUpdateClick = { showUpdateDialog = true }
                )

                val update = availableUpdate
                if (showUpdateDialog && update != null) {
                    UpdateCheckerDialog(
                        update = update,
                        onDismiss = { showUpdateDialog = false }
                    )
                }
            }
        }
    }
}

@Composable
private fun UpdateCheckerDialog(
    update: UpdateInfo,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isDownloading by remember { mutableStateOf(false) }
    var progress by remember { mutableFloatStateOf(0f) }

    Dialog(
        onDismissRequest = { if (!isDownloading) onDismiss() }
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            colors = SurfaceDefaults.colors(containerColor = Color(0xFF16181F)),
            border = androidx.tv.material3.Border(
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f))
            ),
            modifier = Modifier.width(420.dp)
        ) {
            Column(
                modifier = Modifier.padding(28.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Update Available",
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFFE50914).copy(alpha = 0.2f))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "v${update.versionName}",
                            color = Color(0xFFFF4D58),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = if (isDownloading) {
                        "Downloading update... ${(progress * 100).toInt()}%"
                    } else {
                        "A new version of OpenMovies is ready to install."
                    },
                    color = Color.White.copy(alpha = 0.72f),
                    fontSize = 14.sp
                )

                if (isDownloading) {
                    Spacer(modifier = Modifier.height(16.dp))
                    LinearProgressIndicator(
                        progress = { progress },
                        color = Color(0xFFE50914),
                        trackColor = Color.White.copy(alpha = 0.14f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.End)
                ) {
                    if (!isDownloading) {
                        Button(
                            onClick = onDismiss,
                            colors = ButtonDefaults.colors(
                                containerColor = Color.White.copy(alpha = 0.10f),
                                contentColor = Color.White,
                                focusedContainerColor = Color.White.copy(alpha = 0.24f),
                                focusedContentColor = Color.White
                            ),
                            shape = ButtonDefaults.shape(shape = RoundedCornerShape(10.dp))
                        ) {
                            Text("Later")
                        }
                    }

                    Button(
                        enabled = !isDownloading,
                        onClick = {
                            isDownloading = true
                            scope.launch {
                                val ok = AppUpdater.downloadAndInstall(
                                    context = context,
                                    downloadUrl = update.apkDownloadUrl,
                                    onProgress = { progress = it }
                                )
                                isDownloading = false
                                if (ok) onDismiss()
                            }
                        },
                        colors = ButtonDefaults.colors(
                            containerColor = Color(0xFFE50914),
                            contentColor = Color.White,
                            focusedContainerColor = Color(0xFFFF1F2B),
                            focusedContentColor = Color.White
                        ),
                        shape = ButtonDefaults.shape(shape = RoundedCornerShape(10.dp))
                    ) {
                        Text(if (isDownloading) "Downloading..." else "Update Now")
                    }
                }
            }
        }
    }
}

@Composable
private fun OpenMoviesNavHost(
    hasUpdate: Boolean,
    onUpdateClick: () -> Unit
) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "home") {
        composable("home") {
            HomeScreen(
                onItemClick = { item ->
                    val type = if (item.isTv) "tv" else "movie"
                    navController.navigate("details/$type/${item.id}")
                },
                onPlayClick = { item ->
                    val type = if (item.isTv) "tv" else "movie"
                    navController.navigate("player/$type/${item.id}/1/1/0")
                },
                onSearchClick = {
                    navController.navigate("search")
                },
                onCategoryClick = {
                    navController.navigate("categories")
                },
                onBrowseClick = { mediaType ->
                    navController.navigate("browse/$mediaType")
                },
                onServiceClick = { providerId ->
                    navController.navigate("service/$providerId")
                },
                hasUpdate = hasUpdate,
                onUpdateClick = onUpdateClick
            )
        }

        composable(
            route = "service/{providerId}",
            arguments = listOf(navArgument("providerId") { type = NavType.StringType })
        ) { backStackEntry ->
            val providerId = backStackEntry.arguments?.getString("providerId") ?: "8"
            ServiceScreen(
                initialProviderId = providerId,
                onBack = { navController.popBackStack() },
                onItemClick = { item ->
                    val type = if (item.isTv) "tv" else "movie"
                    navController.navigate("details/$type/${item.id}")
                }
            )
        }

        composable("categories") {
            CategoryScreen(
                onBack = { navController.popBackStack() },
                onItemClick = { item ->
                    val type = if (item.isTv) "tv" else "movie"
                    navController.navigate("details/$type/${item.id}")
                }
            )
        }

        composable(
            route = "browse/{mediaType}",
            arguments = listOf(navArgument("mediaType") { type = NavType.StringType })
        ) { backStackEntry ->
            val mediaType = backStackEntry.arguments?.getString("mediaType") ?: "movie"
            MediaBrowseScreen(
                initialMediaType = mediaType,
                onBack = { navController.popBackStack() },
                onItemClick = { item ->
                    val type = if (item.isTv) "tv" else "movie"
                    navController.navigate("details/$type/${item.id}")
                }
            )
        }

        composable("search") {
            SearchScreen(
                onBack = { navController.popBackStack() },
                onItemClick = { item ->
                    val type = if (item.isTv) "tv" else "movie"
                    navController.navigate("details/$type/${item.id}")
                }
            )
        }

        composable(
            route = "details/{mediaType}/{mediaId}",
            arguments = listOf(
                navArgument("mediaType") { type = NavType.StringType },
                navArgument("mediaId") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val mediaType = backStackEntry.arguments?.getString("mediaType") ?: "movie"
            val mediaId = backStackEntry.arguments?.getInt("mediaId") ?: 0
            val returnedServerIndex by backStackEntry.savedStateHandle
                .getStateFlow<Int?>("selectedServerIndex", null)
                .collectAsState()
            DetailsScreen(
                mediaType = mediaType,
                mediaId = mediaId,
                returnedServerIndex = returnedServerIndex,
                onBack = { navController.popBackStack() },
                onPlayClick = { type, id, season, episode, serverIndex ->
                    navController.navigate("player/$type/$id/$season/$episode/$serverIndex")
                },
                onItemClick = { item ->
                    val type = if (item.isTv) "tv" else "movie"
                    navController.navigate("details/$type/${item.id}")
                }
            )
        }

        composable(
            route = "player/{mediaType}/{mediaId}/{season}/{episode}/{serverIndex}",
            arguments = listOf(
                navArgument("mediaType") { type = NavType.StringType },
                navArgument("mediaId") { type = NavType.IntType },
                navArgument("season") { type = NavType.IntType },
                navArgument("episode") { type = NavType.IntType },
                navArgument("serverIndex") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val mediaType = backStackEntry.arguments?.getString("mediaType") ?: "movie"
            val mediaId = backStackEntry.arguments?.getInt("mediaId") ?: 0
            val season = backStackEntry.arguments?.getInt("season") ?: 1
            val episode = backStackEntry.arguments?.getInt("episode") ?: 1
            val serverIndex = backStackEntry.arguments?.getInt("serverIndex") ?: 0
            PlayerScreen(
                mediaType = mediaType,
                mediaId = mediaId,
                season = season,
                episode = episode,
                initialServerIndex = serverIndex,
                onServerChanged = { newIndex ->
                    navController.previousBackStackEntry?.savedStateHandle?.set("selectedServerIndex", newIndex)
                },
                onBack = { navController.popBackStack() }
            )
        }
    }
}
