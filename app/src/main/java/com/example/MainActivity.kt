package com.example

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AppUpdateChecker
import com.example.data.SavedLinksRepository
import com.example.ui.StreamGridScreen
import com.example.ui.StreamGridViewModel
import com.example.ui.theme.StreamGridTheme

class MainActivity : ComponentActivity() {

    private val viewModel: StreamGridViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
        )
        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val savedLinksRepo = SavedLinksRepository(applicationContext)
        setContent {
            StreamGridTheme {
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                val lifecycleOwner = LocalLifecycleOwner.current

                LaunchedEffect(Unit) {
                    viewModel.onAttachSavedLinksRepository(savedLinksRepo)
                    val savedRepo = prefs.getString(KEY_REPO_SLUG, null)
                    viewModel.onInitRepoSlug(savedRepo)
                }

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
                    onSaveCurrentClick = viewModel::onOpenSaveLinkDialog,
                    onConfirmSaveCurrentLink = viewModel::onConfirmSaveCurrentLink,
                    onDismissSaveLinkDialog = viewModel::onDismissSaveLinkDialog,
                    onSelectSavedLink = viewModel::onApplySavedLink,
                    onToggleFavoriteLink = viewModel::onToggleFavoriteSavedLink,
                    onDeleteSavedLink = viewModel::onDeleteSavedLink,
                    onTabCountTextChange = viewModel::onTabCountTextChange,
                    onSelectTabCount = viewModel::onSelectTabCount,
                    onDecrementTabs = viewModel::onDecrementTabCount,
                    onIncrementTabs = viewModel::onIncrementTabCount,
                    onSetGridColumns = viewModel::onSetGridColumns,
                    onToggleLoop = viewModel::onToggleLoop,
                    onToggleKeepAwake = viewModel::onToggleKeepAwake,
                    onToggleConsoleExpanded = viewModel::onToggleConsoleExpanded,
                    onLaunchTabs = viewModel::onLaunchTabs,
                    onPlayAll = viewModel::onPlayAll,
                    onPauseAll = viewModel::onPauseAll,
                    onMuteAll = viewModel::onMuteAll,
                    onReloadAll = viewModel::onReloadAll,
                    onStopAll = viewModel::onStopAll,
                    onOpenAddTabDialog = viewModel::onOpenAddTabDialog,
                    onConfirmAddTab = viewModel::onConfirmAddTab,
                    onDismissAddTabDialog = viewModel::onDismissAddTabDialog,
                    onToggleTabMute = viewModel::onToggleTabMute,
                    onExpandTab = viewModel::onExpandTab,
                    onOpenEditTabLink = viewModel::onOpenEditTabLink,
                    onConfirmEditTabLink = viewModel::onConfirmEditTabLink,
                    onDismissEditTabLink = viewModel::onDismissEditTabLink,
                    onReloadTab = viewModel::onReloadTab,
                    onCloseTab = viewModel::onCloseTab,
                    onTabStatusChange = viewModel::onTabPlaybackStatus,
                    onOpenUpdateDialog = viewModel::onOpenUpdateDialog,
                    onDismissUpdateDialog = viewModel::onDismissUpdateDialog,
                    onCheckForUpdates = { slug ->
                        val cleaned = slug.trim().removePrefix("https://github.com/").trim('/')
                        if (cleaned.isNotEmpty()) {
                            prefs.edit().putString(KEY_REPO_SLUG, cleaned).apply()
                        }
                        viewModel.onCheckForUpdates(repoOverride = cleaned, showDialog = true)
                    },
                    onDownloadUpdate = { url ->
                        if (AppUpdateChecker.isTrustedGitHubUrl(url)) {
                            runCatching {
                                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                            }
                        }
                    },
                )
            }
        }
    }

    companion object {
        private const val PREFS_NAME = "streamgrid_prefs"
        private const val KEY_REPO_SLUG = "github_repo_slug"
    }
}
