package com.example

import android.graphics.Color
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.StreamGridScreen
import com.example.ui.StreamGridViewModel
import com.example.ui.theme.StreamGridTheme

class MainActivity : ComponentActivity() {

    private val viewModel: StreamGridViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        setContent {
            StreamGridTheme {
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                val lifecycleOwner = LocalLifecycleOwner.current

                // Keep screen awake while active tabs are running and toggle is ON
                DisposableEffect(uiState.keepScreenAwake, uiState.hasActiveTabs) {
                    if (uiState.keepScreenAwake && uiState.hasActiveTabs) {
                        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                    } else {
                        window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                    }
                    onDispose {
                        window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                    }
                }

                // Pause all WebView players cleanly when app goes to background
                DisposableEffect(lifecycleOwner) {
                    val observer = LifecycleEventObserver { _, event ->
                        if (event == Lifecycle.Event.ON_PAUSE) {
                            viewModel.onAppPaused()
                        }
                    }
                    lifecycleOwner.lifecycle.addObserver(observer)
                    onDispose {
                        lifecycleOwner.lifecycle.removeObserver(observer)
                    }
                }

                StreamGridScreen(
                    uiState = uiState,
                    commands = viewModel.commands,
                    onUrlChange = viewModel::onUrlInputChange,
                    onPasteUrl = viewModel::onPasteUrl,
                    onClearUrl = viewModel::onClearUrl,
                    onSelectSample = viewModel::onSelectSampleVideo,
                    onTabCountTextChange = viewModel::onTabCountTextChange,
                    onSelectTabCount = viewModel::onSelectTabCount,
                    onDecrementTabs = viewModel::onDecrementTabCount,
                    onIncrementTabs = viewModel::onIncrementTabCount,
                    onToggleLoop = viewModel::onToggleLoop,
                    onToggleKeepAwake = viewModel::onToggleKeepAwake,
                    onToggleConsoleExpanded = viewModel::onToggleConsoleExpanded,
                    onLaunchTabs = viewModel::onLaunchTabs,
                    onPlayAll = viewModel::onPlayAll,
                    onPauseAll = viewModel::onPauseAll,
                    onMuteAll = viewModel::onMuteAll,
                    onReloadAll = viewModel::onReloadAll,
                    onStopAll = viewModel::onStopAll,
                    onToggleTabMute = viewModel::onToggleTabMute,
                    onReloadTab = viewModel::onReloadTab,
                    onCloseTab = viewModel::onCloseTab,
                    onTabStatusChange = viewModel::onTabPlaybackStatus,
                )
            }
        }
    }
}
