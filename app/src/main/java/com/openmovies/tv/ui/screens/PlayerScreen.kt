package com.openmovies.tv.ui.screens

import android.annotation.SuppressLint
import android.os.SystemClock
import android.view.MotionEvent
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.*
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Text
import kotlin.math.roundToInt

@OptIn(ExperimentalTvMaterial3Api::class)
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun PlayerScreen(
    mediaType: String,
    mediaId: Int,
    season: Int = 1,
    episode: Int = 1,
    initialServerIndex: Int = 0,
    onServerChanged: (Int) -> Unit = {},
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val focusRequester = remember { FocusRequester() }
    val serverBarFocusRequester = remember { FocusRequester() }
    var cursorActive by remember { mutableStateOf(true) }
    var showServerBar by remember { mutableStateOf(false) }
    var showCursor by remember { mutableStateOf(false) }
    var cursorActivityTick by remember { mutableIntStateOf(0) }
    var containerSize by remember { mutableStateOf(IntSize(1920, 1080)) }
    var cursorX by remember { mutableFloatStateOf(960f) }
    var cursorY by remember { mutableFloatStateOf(540f) }
    var isLoading by remember { mutableStateOf(true) }
    var errorText by remember { mutableStateOf<String?>(null) }
    var serverIndex by remember(initialServerIndex) { mutableIntStateOf(initialServerIndex) }

    val servers = remember(mediaType, mediaId, season, episode) {
        if (mediaType == "tv") {
            listOf(
                "vidlink.pro" to "https://vidlink.pro/tv/$mediaId/$season/$episode",
                "vidsrc.to" to "https://vidsrc.to/embed/tv/$mediaId/$season/$episode",
                "vidsrc.pm" to "https://vidsrc.pm/embed/tv/$mediaId/$season/$episode",
                "multiembed.mov" to "https://multiembed.mov/?video_id=$mediaId&tmdb=1&s=$season&e=$episode",
                "embed.su" to "https://embed.su/embed/tv/$mediaId/$season/$episode"
            )
        } else {
            listOf(
                "vidlink.pro" to "https://vidlink.pro/movie/$mediaId",
                "vidsrc.to" to "https://vidsrc.to/embed/movie/$mediaId",
                "vidsrc.pm" to "https://vidsrc.pm/embed/movie/$mediaId",
                "multiembed.mov" to "https://multiembed.mov/?video_id=$mediaId&tmdb=1",
                "embed.su" to "https://embed.su/embed/movie/$mediaId"
            )
        }
    }

    val currentServer = servers.getOrElse(serverIndex) { servers.first() }
    val playerUrl = currentServer.second

    fun tryNextServer() {
        if (serverIndex < servers.lastIndex) {
            serverIndex += 1
            onServerChanged(serverIndex)
            isLoading = true
            errorText = null
        } else {
            errorText = "All servers failed to load"
            isLoading = false
        }
    }

    val webView = remember {
        WebView(context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            isFocusable = false
            isFocusableInTouchMode = false
            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                databaseEnabled = true
                mediaPlaybackRequiresUserGesture = false
                mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                setSupportMultipleWindows(false)
                userAgentString = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"
            }
            webChromeClient = WebChromeClient()
            CookieManager.getInstance().setAcceptCookie(true)
            CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)
            webViewClient = object : WebViewClient() {
                override fun shouldInterceptRequest(
                    view: WebView?,
                    request: WebResourceRequest?
                ): android.webkit.WebResourceResponse? {
                    val url = request?.url?.toString().orEmpty().lowercase()
                    val adKeywords = listOf(
                        "doubleclick", "googlesyndication", "adsterra", "popads",
                        "propeller", "exoclick", "acscdn", "effectivegatecpm",
                        "highperformanceformat", "yandex", "opera.com"
                    )
                    if (adKeywords.any { url.contains(it) }) {
                        return android.webkit.WebResourceResponse(
                            "text/plain",
                            "utf-8",
                            java.io.ByteArrayInputStream(ByteArray(0))
                        )
                    }
                    return super.shouldInterceptRequest(view, request)
                }

                override fun shouldOverrideUrlLoading(
                    view: WebView?,
                    request: WebResourceRequest?
                ): Boolean {
                    val host = request?.url?.host.orEmpty()
                    val allowed = listOf("vidlink.pro", "vidsrc", "multiembed", "embed.su", "cloudnestra", "2embed")
                    // Block ad/popup redirects to unrelated domains (e.g. Lazada)
                    return allowed.none { host.contains(it, ignoreCase = true) }
                }

                override fun onPageFinished(view: WebView?, url: String?) {
                    isLoading = false
                    // Auto-switch if embed reports content not found, otherwise attempt auto-play
                    view?.evaluateJavascript(
                        "(function(){var t=(document.body&&document.body.innerText)||'';if(t.indexOf(\"Couldn't Find\")!==-1||t.indexOf('not found')!==-1){return 'NOT_FOUND';}var v=document.querySelector('video');if(v){v.muted=false;v.volume=1.0;v.play().catch(function(){});}return 'OK';})();"
                    ) { res ->
                        if (res?.contains("NOT_FOUND") == true) {
                            tryNextServer()
                        }
                    }
                }

                override fun onReceivedError(
                    view: WebView?,
                    request: WebResourceRequest?,
                    error: android.webkit.WebResourceError?
                ) {
                    if (request?.isForMainFrame == true) {
                        tryNextServer()
                    }
                }

                override fun onReceivedHttpError(
                    view: WebView?,
                    request: WebResourceRequest?,
                    errorResponse: android.webkit.WebResourceResponse?
                ) {
                    if (request?.isForMainFrame == true && (errorResponse?.statusCode ?: 0) >= 400) {
                        tryNextServer()
                    }
                }

                override fun onRenderProcessGone(
                    view: WebView?,
                    detail: android.webkit.RenderProcessGoneDetail?
                ): Boolean {
                    tryNextServer()
                    return true
                }
            }
            loadUrl(playerUrl)
        }
    }

    LaunchedEffect(playerUrl) {
        isLoading = true
        var videoPlaying = false
        webView.loadUrl(playerUrl)
        // Poll SPA content after load: auto-switch if "Couldn't Find" / "not found" appears or no video plays
        for (tick in 1..6) {
            kotlinx.coroutines.delay(2000)
            webView.evaluateJavascript(
                "(function(){var t=(document.body&&document.body.innerText)||'';if(t.indexOf(\"Couldn't Find\")!==-1||t.indexOf('not found')!==-1){return 'NOT_FOUND';}document.querySelectorAll('div,iframe').forEach(function(el){var s=window.getComputedStyle(el);if((s.position==='fixed'||s.position==='absolute')&&parseInt(s.zIndex)>1000&&!el.querySelector('video')&&el.tagName!=='VIDEO'){el.style.display='none';}});var v=document.querySelector('video');if(v&&v.readyState>0){v.muted=false;v.volume=1.0;v.play().catch(function(){});return 'PLAYING';}return 'WAIT';})();"
            ) { res ->
                if (res?.contains("NOT_FOUND") == true) {
                    tryNextServer()
                } else if (res?.contains("PLAYING") == true) {
                    videoPlaying = true
                    isLoading = false
                    if (cursorActive) {
                        showServerBar = false
                    }
                }
            }
            if (videoPlaying) break
        }
        if (!videoPlaying) {
            tryNextServer()
        }
    }

    fun dispatchTap(x: Float, y: Float) {
        val downTime = SystemClock.uptimeMillis()
        val down = MotionEvent.obtain(downTime, downTime, MotionEvent.ACTION_DOWN, x, y, 0)
        val up = MotionEvent.obtain(downTime, downTime + 50, MotionEvent.ACTION_UP, x, y, 0)
        webView.dispatchTouchEvent(down)
        webView.dispatchTouchEvent(up)
        down.recycle()
        up.recycle()
    }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    LaunchedEffect(isLoading) {
        if (!isLoading) {
            kotlinx.coroutines.delay(4000)
            if (cursorActive) {
                showServerBar = false
            }
        }
    }

    LaunchedEffect(cursorActivityTick, showCursor) {
        if (showCursor) {
            kotlinx.coroutines.delay(3000)
            showCursor = false
        }
    }

    LaunchedEffect(showServerBar, cursorActive) {
        if (showServerBar && !cursorActive) {
            runCatching { serverBarFocusRequester.requestFocus() }
        }
    }

    BackHandler {
        onBack()
    }

    DisposableEffect(Unit) {
        onDispose {
            webView.destroy()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .onSizeChanged { size ->
                containerSize = size
                cursorX = size.width / 2f
                cursorY = size.height / 2f
            }
            .focusRequester(focusRequester)
            .focusable()
            .onPreviewKeyEvent { event ->
                if (!cursorActive) {
                    if (event.type == KeyEventType.KeyDown && event.key == Key.DirectionUp) {
                        cursorActive = true
                        focusRequester.requestFocus()
                        true
                    } else {
                        false
                    }
                } else if (event.type == KeyEventType.KeyDown) {
                    val step = 72f
                    when (event.key) {
                        Key.DirectionUp -> {
                            showCursor = true
                            cursorActivityTick++
                            cursorY = (cursorY - step).coerceAtLeast(0f)
                            true
                        }
                        Key.DirectionDown -> {
                            showCursor = true
                            cursorActivityTick++
                            cursorY = (cursorY + step).coerceAtMost(containerSize.height.toFloat())
                            true
                        }
                        Key.DirectionLeft -> {
                            showCursor = true
                            cursorActivityTick++
                            cursorX = (cursorX - step).coerceAtLeast(0f)
                            true
                        }
                        Key.DirectionRight -> {
                            showCursor = true
                            cursorActivityTick++
                            cursorX = (cursorX + step).coerceAtMost(containerSize.width.toFloat())
                            true
                        }
                        Key.DirectionCenter, Key.Enter -> {
                            showCursor = true
                            cursorActivityTick++
                            dispatchTap(cursorX, cursorY)
                            true
                        }
                        Key.Back, Key.Escape -> {
                            onBack()
                            true
                        }
                        else -> false
                    }
                } else {
                    false
                }
            }
    ) {
        AndroidView(
            factory = { webView },
            modifier = Modifier.fillMaxSize()
        )

        if (isLoading) {
            androidx.compose.material3.CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center),
                color = Color(0xFFE50914)
            )
            Text(
                text = "Connecting to ${currentServer.first} (${serverIndex + 1}/${servers.size})...",
                color = Color(0xCCFFFFFF),
                fontSize = 13.sp,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(16.dp)
            )
        }

        // D-pad virtual cursor (auto-hides after inactivity)
        if (showCursor) {
            Box(
                modifier = Modifier
                    .offset { IntOffset(cursorX.roundToInt() - 12, cursorY.roundToInt() - 12) }
                    .size(24.dp)
                    .background(Color(0x99E50914), CircleShape)
                    .border(2.dp, Color.White, CircleShape)
            )
        }

        errorText?.let { err ->
            Text(
                text = "$err ($playerUrl)",
                color = Color(0xFFFF6B6B),
                fontSize = 12.sp,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 16.dp, bottom = 68.dp)
            )
        }

        // Bottom Server Bar (Cinex-style, auto-hides when playing)
        if (showServerBar) {
            LazyRow(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(Color(0xCC0D0D0F))
                    .padding(horizontal = 24.dp, vertical = 10.dp)
                    .focusRequester(serverBarFocusRequester),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Button(
                        onClick = {
                            isLoading = true
                            webView.reload()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF222226),
                            contentColor = Color.White
                        )
                    ) {
                        Text("Reload", fontSize = 12.sp)
                    }
                }
                itemsIndexed(servers) { index, (name, _) ->
                    val isSelected = index == serverIndex
                    Button(
                        onClick = {
                            serverIndex = index
                            isLoading = true
                            errorText = null
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isSelected) Color(0xFFE50914) else Color(0xFF222226),
                            contentColor = Color.White
                        )
                    ) {
                        Text("Server ${index + 1}", fontSize = 12.sp)
                    }
                }
            }
        }
    }
}
