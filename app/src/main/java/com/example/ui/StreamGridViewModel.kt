package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.data.AppUpdateChecker
import com.example.data.SavedLink
import com.example.data.SavedLinksRepository
import com.example.data.UpdateCheckOutcome
import com.example.domain.YouTubeUrlParser
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicLong

class StreamGridViewModel(
    private val updateChecker: AppUpdateChecker = AppUpdateChecker(),
    private var savedLinksRepository: SavedLinksRepository = SavedLinksRepository(),
) : ViewModel() {

    private val idCounter = AtomicLong(1L)

    private val _uiState = MutableStateFlow(StreamGridUiState())
    val uiState: StateFlow<StreamGridUiState> = _uiState.asStateFlow()

    private val _commands = MutableSharedFlow<PlayerCommand>(extraBufferCapacity = 64)
    val commands: SharedFlow<PlayerCommand> = _commands.asSharedFlow()

    fun onUrlInputChange(newValue: String) {
        _uiState.update { state ->
            state.copy(
                urlInput = newValue,
                urlError = null,
            )
        }
    }

    fun onPasteUrl(pastedText: String) {
        val cleaned = pastedText.trim()
        _uiState.update { state ->
            state.copy(
                urlInput = cleaned,
                urlError = null,
            )
        }
    }

    fun onClearUrl() {
        _uiState.update { state ->
            state.copy(urlInput = "", urlError = null)
        }
    }

    fun onSelectSampleVideo(video: SampleYouTubeVideo) {
        _uiState.update { state ->
            state.copy(
                urlInput = video.url,
                urlError = null,
            )
        }
    }

    fun onTabCountTextChange(raw: String) {
        val digitsOnly = raw.filter { it.isDigit() }.take(2)
        if (digitsOnly.isEmpty()) {
            _uiState.update { it.copy(tabCountText = "") }
            return
        }
        val parsed = digitsOnly.toIntOrNull() ?: return
        val clamped = parsed.coerceIn(StreamGridUiState.MIN_TABS, StreamGridUiState.MAX_TABS)
        _uiState.update { state ->
            state.copy(
                tabCountText = clamped.toString(),
                tabCount = clamped,
            )
        }
    }

    fun onSelectTabCount(count: Int) {
        val clamped = count.coerceIn(StreamGridUiState.MIN_TABS, StreamGridUiState.MAX_TABS)
        _uiState.update { state ->
            state.copy(
                tabCount = clamped,
                tabCountText = clamped.toString(),
            )
        }
    }

    fun onDecrementTabCount() {
        onSelectTabCount(_uiState.value.tabCount - 1)
    }

    fun onIncrementTabCount() {
        onSelectTabCount(_uiState.value.tabCount + 1)
    }

    fun onToggleLoop() {
        val nextValue = !_uiState.value.isLoopEnabled
        _uiState.update { it.copy(isLoopEnabled = nextValue) }
        _commands.tryEmit(PlayerCommand.SetLoop(enabled = nextValue, targetTabId = null))
    }

    fun onToggleKeepAwake() {
        _uiState.update { it.copy(keepScreenAwake = !it.keepScreenAwake) }
    }

    fun onToggleConsoleExpanded() {
        _uiState.update { it.copy(isConsoleExpanded = !it.isConsoleExpanded) }
    }

    fun onLaunchTabs() {
        val current = _uiState.value
        val rawUrl = current.urlInput.trim()
        if (rawUrl.isEmpty()) {
            _uiState.update { it.copy(urlError = UrlValidationError.EMPTY) }
            return
        }

        val videoId = YouTubeUrlParser.extractVideoId(rawUrl)
        if (videoId == null) {
            _uiState.update { it.copy(urlError = UrlValidationError.INVALID) }
            return
        }

        val targetCount = current.tabCount.coerceIn(
            StreamGridUiState.MIN_TABS,
            StreamGridUiState.MAX_TABS,
        )

        // Small stagger reduces simultaneous decoder spikes when launching 6-12 tabs
        val newTabs = List(targetCount) { idx ->
            VideoTabState(
                id = idCounter.getAndIncrement(),
                indexLabel = idx + 1,
                videoId = videoId,
                isMuted = true,
                status = PlaybackStatus.Loading,
                reloadToken = 0,
                startDelayMs = idx * STAGGER_DELAY_MS,
            )
        }

        _uiState.update { state ->
            state.copy(
                urlError = null,
                tabCount = targetCount,
                tabCountText = targetCount.toString(),
                activeVideoId = videoId,
                tabs = newTabs,
                isConsoleExpanded = false,
            )
        }
    }

    fun onStopAll() {
        _uiState.update { state ->
            state.copy(
                activeVideoId = null,
                tabs = emptyList(),
                expandedTabId = null,
                editingTabId = null,
                isConsoleExpanded = true,
            )
        }
    }

    fun onPlayAll() {
        _commands.tryEmit(PlayerCommand.Play(targetTabId = null))
    }

    fun onPauseAll() {
        _commands.tryEmit(PlayerCommand.Pause(targetTabId = null))
    }

    fun onMuteAll() {
        _uiState.update { state ->
            state.copy(tabs = state.tabs.map { it.copy(isMuted = true) })
        }
        _commands.tryEmit(PlayerCommand.SetMuted(muted = true, targetTabId = null))
    }

    fun onReloadAll() {
        _uiState.update { state ->
            state.copy(
                tabs = state.tabs.mapIndexed { idx, tab ->
                    tab.copy(
                        isMuted = true,
                        status = PlaybackStatus.Loading,
                        reloadToken = tab.reloadToken + 1,
                        startDelayMs = idx * STAGGER_DELAY_MS,
                    )
                },
            )
        }
    }

    fun onToggleTabMute(tabId: Long) {
        var newMuted = true
        _uiState.update { state ->
            state.copy(
                tabs = state.tabs.map { tab ->
                    if (tab.id == tabId) {
                        newMuted = !tab.isMuted
                        tab.copy(isMuted = newMuted)
                    } else {
                        tab
                    }
                },
            )
        }
        _commands.tryEmit(PlayerCommand.SetMuted(muted = newMuted, targetTabId = tabId))
    }

    fun onReloadTab(tabId: Long) {
        _uiState.update { state ->
            state.copy(
                tabs = state.tabs.map { tab ->
                    if (tab.id == tabId) {
                        tab.copy(
                            isMuted = true,
                            status = PlaybackStatus.Loading,
                            reloadToken = tab.reloadToken + 1,
                            startDelayMs = 0L,
                        )
                    } else {
                        tab
                    }
                },
            )
        }
    }

    fun onCloseTab(tabId: Long) {
        _uiState.update { state ->
            val remaining = state.tabs.filterNot { it.id == tabId }
            val renumbered = remaining.mapIndexed { idx, tab ->
                tab.copy(indexLabel = idx + 1)
            }
            state.copy(
                tabs = renumbered,
                expandedTabId = if (state.expandedTabId == tabId) null else state.expandedTabId,
                editingTabId = if (state.editingTabId == tabId) null else state.editingTabId,
                activeVideoId = if (renumbered.isEmpty()) null else state.activeVideoId,
                isConsoleExpanded = if (renumbered.isEmpty()) true else state.isConsoleExpanded,
            )
        }
    }

    fun onSetGridColumns(columns: Int) {
        val clamped = columns.coerceIn(StreamGridUiState.MIN_COLUMNS, StreamGridUiState.MAX_COLUMNS)
        _uiState.update { it.copy(gridColumns = clamped) }
    }

    fun onAttachSavedLinksRepository(repository: SavedLinksRepository) {
        savedLinksRepository = repository
        _uiState.update { it.copy(savedLinks = repository.loadAll()) }
    }

    fun onOpenSaveLinkDialog() {
        val rawUrl = _uiState.value.urlInput.trim()
        if (rawUrl.isEmpty()) {
            _uiState.update { it.copy(urlError = UrlValidationError.EMPTY) }
            return
        }
        if (YouTubeUrlParser.extractVideoId(rawUrl) == null) {
            _uiState.update { it.copy(urlError = UrlValidationError.INVALID) }
            return
        }
        _uiState.update { it.copy(isSaveLinkDialogVisible = true) }
    }

    fun onDismissSaveLinkDialog() {
        _uiState.update { it.copy(isSaveLinkDialogVisible = false) }
    }

    fun onConfirmSaveCurrentLink(label: String): Boolean {
        val rawUrl = _uiState.value.urlInput.trim()
        val videoId = YouTubeUrlParser.extractVideoId(rawUrl) ?: return false
        val updated = savedLinksRepository.saveLink(
            videoId = videoId,
            url = rawUrl,
            label = label,
        )
        _uiState.update {
            it.copy(
                savedLinks = updated,
                isSaveLinkDialogVisible = false,
            )
        }
        return true
    }

    fun onApplySavedLink(link: SavedLink) {
        _uiState.update { state ->
            state.copy(
                urlInput = link.url,
                urlError = null,
            )
        }
    }

    fun onToggleFavoriteSavedLink(videoId: String) {
        val updated = savedLinksRepository.toggleFavorite(videoId)
        _uiState.update { it.copy(savedLinks = updated) }
    }

    fun onDeleteSavedLink(videoId: String) {
        val updated = savedLinksRepository.deleteLink(videoId)
        _uiState.update { it.copy(savedLinks = updated) }
    }

    fun onExpandTab(tabId: Long?) {
        _uiState.update { it.copy(expandedTabId = tabId) }
    }

    fun onOpenEditTabLink(tabId: Long) {
        _uiState.update { it.copy(editingTabId = tabId) }
    }

    fun onDismissEditTabLink() {
        _uiState.update { it.copy(editingTabId = null) }
    }

    fun onConfirmEditTabLink(tabId: Long, rawUrl: String): Boolean {
        val videoId = YouTubeUrlParser.extractVideoId(rawUrl.trim()) ?: return false
        _uiState.update { state ->
            state.copy(
                editingTabId = null,
                tabs = state.tabs.map { tab ->
                    if (tab.id == tabId) {
                        tab.copy(
                            videoId = videoId,
                            status = PlaybackStatus.Loading,
                            reloadToken = tab.reloadToken + 1,
                            startDelayMs = 0L,
                        )
                    } else {
                        tab
                    }
                },
            )
        }
        return true
    }

    fun onOpenAddTabDialog() {
        if (!_uiState.value.canAddTab) return
        _uiState.update { it.copy(isAddingCustomTab = true) }
    }

    fun onDismissAddTabDialog() {
        _uiState.update { it.copy(isAddingCustomTab = false) }
    }

    fun onConfirmAddTab(rawUrl: String): Boolean {
        if (!_uiState.value.canAddTab) return false
        val videoId = YouTubeUrlParser.extractVideoId(rawUrl.trim()) ?: return false
        _uiState.update { state ->
            val newTab = VideoTabState(
                id = idCounter.getAndIncrement(),
                indexLabel = state.tabs.size + 1,
                videoId = videoId,
                isMuted = true,
                status = PlaybackStatus.Loading,
                reloadToken = 0,
                startDelayMs = 0L,
            )
            state.copy(
                isAddingCustomTab = false,
                activeVideoId = state.activeVideoId ?: videoId,
                tabs = state.tabs + newTab,
            )
        }
        return true
    }

    fun onTabPlaybackStatus(tabId: Long, status: PlaybackStatus) {
        _uiState.update { state ->
            state.copy(
                tabs = state.tabs.map { tab ->
                    if (tab.id == tabId && tab.status != status) {
                        tab.copy(status = status)
                    } else {
                        tab
                    }
                },
            )
        }
    }

    fun onAppPaused() {
        if (_uiState.value.hasActiveTabs) {
            _commands.tryEmit(PlayerCommand.Pause(targetTabId = null))
        }
    }

    fun onInitRepoSlug(savedSlug: String?) {
        val resolved = savedSlug?.takeIf { it.isNotBlank() } ?: BuildConfig.GITHUB_REPO
        if (resolved.isNotBlank()) {
            _uiState.update { it.copy(updateRepoSlug = resolved) }
            onCheckForUpdates(repoOverride = resolved, showDialog = false)
        }
    }

    fun onOpenUpdateDialog() {
        _uiState.update { it.copy(isUpdateDialogVisible = true) }
        val state = _uiState.value
        if (state.updateState == AppUpdateUiState.Idle) {
            onCheckForUpdates(repoOverride = state.updateRepoSlug, showDialog = true)
        }
    }

    fun onDismissUpdateDialog() {
        _uiState.update { it.copy(isUpdateDialogVisible = false) }
    }

    fun onCheckForUpdates(repoOverride: String? = null, showDialog: Boolean = true) {
        val slug = (repoOverride ?: _uiState.value.updateRepoSlug)
            .trim()
            .removePrefix("https://github.com/")
            .trim('/')
        _uiState.update {
            it.copy(
                updateRepoSlug = slug,
                updateState = AppUpdateUiState.Checking,
                isUpdateDialogVisible = if (showDialog) true else it.isUpdateDialogVisible,
            )
        }
        viewModelScope.launch {
            val outcome = updateChecker.checkLatestRelease(
                repoSlug = slug,
                currentVersionCode = BuildConfig.VERSION_CODE,
            )
            val mapped = when (outcome) {
                UpdateCheckOutcome.NotConfigured -> AppUpdateUiState.NotConfigured
                is UpdateCheckOutcome.UpdateAvailable -> AppUpdateUiState.Available(outcome.release)
                is UpdateCheckOutcome.UpToDate -> AppUpdateUiState.UpToDate(outcome.latestTag)
                UpdateCheckOutcome.RepoPrivateOrMissing -> AppUpdateUiState.RepoPrivateOrMissing
                is UpdateCheckOutcome.NetworkError -> AppUpdateUiState.Error(outcome.reason)
            }
            _uiState.update { it.copy(updateState = mapped) }
        }
    }

    companion object {
        private const val STAGGER_DELAY_MS = 180L
    }
}
