package com.example.ui.components

import android.annotation.SuppressLint
import android.graphics.Color
import android.os.Handler
import android.os.Looper
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import com.example.ui.PlaybackStatus
import com.example.ui.PlayerCommand
import com.example.ui.VideoTabState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharedFlow

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun YouTubeWebPlayer(
    tab: VideoTabState,
    isLoopEnabled: Boolean,
    commands: SharedFlow<PlayerCommand>,
    onStatusChange: (PlaybackStatus) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val mainHandler = remember { Handler(Looper.getMainLooper()) }
    val latestOnStatus by rememberUpdatedState(onStatusChange)
    val latestLoop by rememberUpdatedState(isLoopEnabled)
    val latestIsMuted by rememberUpdatedState(tab.isMuted)

    val safeVideoId = remember(tab.videoId) {
        tab.videoId.filter { it.isLetterOrDigit() || it == '_' || it == '-' }.take(11)
    }
    val baseUrl = remember(context.packageName) {
        "https://${context.packageName}/"
    }

    var shouldLoad by remember(tab.id, tab.reloadToken) {
        mutableStateOf(tab.startDelayMs <= 0L)
    }
    LaunchedEffect(tab.id, tab.reloadToken) {
        if (tab.startDelayMs > 0L) {
            delay(tab.startDelayMs)
            shouldLoad = true
        }
    }

    val webView = remember(tab.id) {
        WebView(context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT,
            )
            setBackgroundColor(Color.BLACK)
            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                mediaPlaybackRequiresUserGesture = false
                loadWithOverviewMode = true
                useWideViewPort = true
                cacheMode = WebSettings.LOAD_DEFAULT
                mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                setSupportZoom(false)
                builtInZoomControls = false
                displayZoomControls = false
                allowFileAccess = false
                allowContentAccess = false
            }
            isHorizontalScrollBarEnabled = false
            isVerticalScrollBarEnabled = false
            overScrollMode = WebView.OVER_SCROLL_NEVER
            webChromeClient = WebChromeClient()
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(
                    view: WebView?,
                    request: WebResourceRequest?,
                ): Boolean {
                    // Keep navigation contained inside the embedded player
                    val url = request?.url?.toString().orEmpty()
                    return !(url.startsWith("https://www.youtube.com/embed/") ||
                        url.startsWith("https://www.youtube-nocookie.com/embed/") ||
                        url.startsWith("about:blank"))
                }

                override fun onReceivedError(
                    view: WebView?,
                    request: WebResourceRequest?,
                    error: WebResourceError?,
                ) {
                    if (request?.isForMainFrame == true) {
                        val code = error?.errorCode ?: -1
                        mainHandler.post {
                            latestOnStatus(PlaybackStatus.Error(code))
                        }
                    }
                }
            }
            addJavascriptInterface(
                PlayerJsBridge(
                    onPlayerReady = {
                        mainHandler.post {
                            evaluateJavascript(
                                "window.sgSetLoop && window.sgSetLoop($latestLoop);" +
                                    "window.sgSetMuted && window.sgSetMuted($latestIsMuted);",
                                null,
                            )
                        }
                    },
                    onStateChange = { stateCode ->
                        val mapped = when (stateCode) {
                            1 -> PlaybackStatus.Playing
                            2 -> PlaybackStatus.Paused
                            3, -1 -> PlaybackStatus.Loading
                            0 -> if (latestLoop) PlaybackStatus.Loading else PlaybackStatus.Ended
                            else -> null
                        }
                        if (mapped != null) {
                            mainHandler.post {
                                latestOnStatus(mapped)
                            }
                        }
                    },
                    onErrorCode = { code ->
                        mainHandler.post {
                            latestOnStatus(PlaybackStatus.Error(code))
                        }
                    },
                ),
                "StreamGridBridge",
            )
        }
    }

    // Load or reload player HTML when ready
    LaunchedEffect(shouldLoad, tab.reloadToken, safeVideoId) {
        if (shouldLoad && safeVideoId.length == 11) {
            val html = buildYouTubePlayerHtml(
                videoId = safeVideoId,
                startLoop = latestLoop,
            )
            webView.loadDataWithBaseURL(baseUrl, html, "text/html", "UTF-8", null)
        }
    }

    // Keep live loop preference synchronized
    LaunchedEffect(isLoopEnabled) {
        webView.evaluateJavascript("window.sgSetLoop && window.sgSetLoop($isLoopEnabled);", null)
    }

    // Listen for broadcast or targeted playback commands
    LaunchedEffect(commands, tab.id) {
        commands.collect { command ->
            if (command.targetTabId != null && command.targetTabId != tab.id) return@collect
            when (command) {
                is PlayerCommand.Play -> {
                    webView.evaluateJavascript("window.sgPlay && window.sgPlay();", null)
                }
                is PlayerCommand.Pause -> {
                    webView.evaluateJavascript("window.sgPause && window.sgPause();", null)
                }
                is PlayerCommand.SetMuted -> {
                    webView.evaluateJavascript(
                        "window.sgSetMuted && window.sgSetMuted(${command.muted});",
                        null,
                    )
                }
                is PlayerCommand.SetLoop -> {
                    webView.evaluateJavascript(
                        "window.sgSetLoop && window.sgSetLoop(${command.enabled});",
                        null,
                    )
                }
            }
        }
    }

    // Dispose WebView cleanly to stop audio and reclaim decoder memory
    DisposableEffect(webView) {
        onDispose {
            runCatching {
                webView.evaluateJavascript("window.sgPause && window.sgPause();", null)
                webView.stopLoading()
                webView.removeJavascriptInterface("StreamGridBridge")
                webView.loadUrl("about:blank")
                webView.clearHistory()
                webView.removeAllViews()
                webView.destroy()
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surfaceContainerLowest),
    ) {
        AndroidView(
            factory = { webView },
            modifier = Modifier.fillMaxSize(),
        )
    }
}

private class PlayerJsBridge(
    private val onPlayerReady: () -> Unit,
    private val onStateChange: (Int) -> Unit,
    private val onErrorCode: (Int) -> Unit,
) {
    @JavascriptInterface
    fun onReady() {
        onPlayerReady()
    }

    @JavascriptInterface
    fun onState(code: Int) {
        onStateChange(code)
    }

    @JavascriptInterface
    fun onError(code: Int) {
        onErrorCode(code)
    }
}

private fun buildYouTubePlayerHtml(
    videoId: String,
    startLoop: Boolean,
): String {
    val loopFlag = if (startLoop) "true" else "false"
    val loopInt = if (startLoop) 1 else 0
    return """
        <!DOCTYPE html>
        <html lang="en">
        <head>
          <meta charset="utf-8" />
          <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no" />
          <meta name="referrer" content="strict-origin-when-cross-origin" />
          <style>
            * { margin: 0; padding: 0; box-sizing: border-box; }
            html, body {
              width: 100%;
              height: 100%;
              background: #050608;
              overflow: hidden;
            }
            #player, iframe {
              position: absolute;
              top: 0;
              left: 0;
              width: 100%;
              height: 100%;
              border: 0;
            }
          </style>
        </head>
        <body>
          <div id="player"></div>
          <script>
            var sgPlayer = null;
            var sgReady = false;
            var sgLoop = $loopFlag;
            var sgWantMuted = true;

            window.sgSetLoop = function(enabled) {
              sgLoop = !!enabled;
            };

            window.sgSetMuted = function(muted) {
              sgWantMuted = !!muted;
              if (!sgReady || !sgPlayer) return;
              try {
                if (sgWantMuted) {
                  sgPlayer.mute();
                } else {
                  sgPlayer.unMute();
                  sgPlayer.setVolume(100);
                }
              } catch (e) {}
            };

            window.sgPlay = function() {
              if (!sgReady || !sgPlayer) return;
              try { sgPlayer.playVideo(); } catch (e) {}
            };

            window.sgPause = function() {
              if (!sgReady || !sgPlayer) return;
              try { sgPlayer.pauseVideo(); } catch (e) {}
            };

            var tag = document.createElement('script');
            tag.src = 'https://www.youtube.com/iframe_api';
            tag.onerror = function() {
              if (window.StreamGridBridge) {
                window.StreamGridBridge.onError(-2);
              }
            };
            var firstScript = document.getElementsByTagName('script')[0];
            firstScript.parentNode.insertBefore(tag, firstScript);

            function onYouTubeIframeAPIReady() {
              sgPlayer = new YT.Player('player', {
                videoId: '$videoId',
                width: '100%',
                height: '100%',
                playerVars: {
                  autoplay: 1,
                  mute: 1,
                  controls: 1,
                  playsinline: 1,
                  rel: 0,
                  modestbranding: 1,
                  fs: 0,
                  loop: $loopInt,
                  playlist: '$videoId',
                  enablejsapi: 1
                },
                events: {
                  onReady: function(event) {
                    sgReady = true;
                    var iframe = event.target.getIframe();
                    if (iframe) {
                      iframe.setAttribute('referrerpolicy', 'strict-origin-when-cross-origin');
                      iframe.setAttribute('allow', 'accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture');
                    }
                    try {
                      if (sgWantMuted) {
                        event.target.mute();
                      } else {
                        event.target.unMute();
                      }
                      event.target.playVideo();
                    } catch (e) {}
                    if (window.StreamGridBridge) {
                      window.StreamGridBridge.onReady();
                    }
                  },
                  onStateChange: function(event) {
                    if (event.data === 0 && sgLoop) {
                      try {
                        event.target.seekTo(0);
                        event.target.playVideo();
                      } catch (e) {}
                    }
                    if (window.StreamGridBridge) {
                      window.StreamGridBridge.onState(event.data);
                    }
                  },
                  onError: function(event) {
                    if (window.StreamGridBridge) {
                      window.StreamGridBridge.onError(event.data);
                    }
                  }
                }
              });
            }
          </script>
        </body>
        </html>
    """.trimIndent()
}
