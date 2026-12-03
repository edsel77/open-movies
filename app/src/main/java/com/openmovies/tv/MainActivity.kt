package com.openmovies.tv

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.darkColorScheme
import com.openmovies.tv.ui.screens.CategoryScreen
import com.openmovies.tv.ui.screens.DetailsScreen
import com.openmovies.tv.ui.screens.HomeScreen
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
                OpenMoviesNavHost()
                UpdateCheckerDialog()
            }
        }
    }
}

@Composable
private fun UpdateCheckerDialog() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var availableUpdate by remember { mutableStateOf<UpdateInfo?>(null) }
    var isDownloading by remember { mutableStateOf(false) }
    var progress by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(Unit) {
        availableUpdate = AppUpdater.checkForUpdate()
    }

    val update = availableUpdate ?: return
    AlertDialog(
        onDismissRequest = { if (!isDownloading) availableUpdate = null },
        title = { Text("Update Available (v${update.versionName})") },
        text = {
            Column {
                Text(update.releaseNotes)
                if (isDownloading) {
                    Spacer(modifier = Modifier.height(12.dp))
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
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
                        if (ok) availableUpdate = null
                    }
                }
            ) {
                Text(if (isDownloading) "Downloading..." else "Update Now")
            }
        },
        dismissButton = {
            if (!isDownloading) {
                TextButton(onClick = { availableUpdate = null }) {
                    Text("Later")
                }
            }
        }
    )
}

@Composable
private fun OpenMoviesNavHost() {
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
                onServiceClick = { providerId ->
                    navController.navigate("service/$providerId")
                }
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
            DetailsScreen(
                mediaType = mediaType,
                mediaId = mediaId,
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
                onBack = { navController.popBackStack() }
            )
        }
    }
}
