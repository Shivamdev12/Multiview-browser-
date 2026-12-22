package com.example.ui

sealed class PlaybackStatus {
    data object Loading : PlaybackStatus()
    data object Playing : PlaybackStatus()
    data object Paused : PlaybackStatus()
    data object Ended : PlaybackStatus()
    data class Error(val code: Int) : PlaybackStatus()
}

data class VideoTabState(
    val id: Long,
    val indexLabel: Int,
    val videoId: String,
    val isMuted: Boolean = true,
    val status: PlaybackStatus = PlaybackStatus.Loading,
    val reloadToken: Int = 0,
    val startDelayMs: Long = 0L,
)

data class SampleYouTubeVideo(
    val id: String,
    val titleResId: Int,
    val tagResId: Int,
    val url: String,
)

sealed interface AppUpdateUiState {
    data object Idle : AppUpdateUiState
    data object Checking : AppUpdateUiState
    data class Available(val release: com.example.data.ReleaseInfo) : AppUpdateUiState
    data class UpToDate(val latestTag: String) : AppUpdateUiState
    data object NotConfigured : AppUpdateUiState
    data object RepoPrivateOrMissing : AppUpdateUiState
    data class Error(val reason: String) : AppUpdateUiState
}

enum class UrlValidationError {
    EMPTY,
    INVALID,
}

data class StreamGridUiState(
    val urlInput: String = "",
    val tabCountText: String = "4",
    val tabCount: Int = 4,
    val gridColumns: Int = 2,
    val urlError: UrlValidationError? = null,
    val activeVideoId: String? = null,
    val isLoopEnabled: Boolean = true,
    val keepScreenAwake: Boolean = true,
    val isConsoleExpanded: Boolean = true,
    val tabs: List<VideoTabState> = emptyList(),
    val savedLinks: List<com.example.data.SavedLink> = emptyList(),
    val expandedTabId: Long? = null,
    val editingTabId: Long? = null,
    val isAddingCustomTab: Boolean = false,
    val isSaveLinkDialogVisible: Boolean = false,
    val updateRepoSlug: String = com.example.BuildConfig.GITHUB_REPO,
    val updateState: AppUpdateUiState = AppUpdateUiState.Idle,
    val isUpdateDialogVisible: Boolean = false,
) {
    val hasActiveTabs: Boolean get() = tabs.isNotEmpty()
    val canAddTab: Boolean get() = tabs.size < MAX_TABS
    val playingCount: Int get() = tabs.count { it.status == PlaybackStatus.Playing }
    val loadingCount: Int get() = tabs.count { it.status == PlaybackStatus.Loading }
    val unmutedCount: Int get() = tabs.count { !it.isMuted }
    val allMuted: Boolean get() = tabs.all { it.isMuted }
    val hasUpdateAvailable: Boolean get() = updateState is AppUpdateUiState.Available
    val expandedTab: VideoTabState? get() = tabs.firstOrNull { it.id == expandedTabId }
    val editingTab: VideoTabState? get() = tabs.firstOrNull { it.id == editingTabId }

    companion object {
        const val MIN_TABS = 1
        const val MAX_TABS = 12
        const val MIN_COLUMNS = 1
        const val MAX_COLUMNS = 3
        val PRESET_TAB_COUNTS = listOf(2, 4, 6, 8, 12)
        val SAMPLE_VIDEOS = listOf(
            SampleYouTubeVideo(
                id = "YE7VzlLtp-4",
                titleResId = com.example.R.string.sample_big_buck_bunny,
                tagResId = com.example.R.string.sample_tag_hd,
                url = "https://www.youtube.com/watch?v=YE7VzlLtp-4",
            ),
            SampleYouTubeVideo(
                id = "oFDeNcu3mnc",
                titleResId = com.example.R.string.sample_nasa_earth,
                tagResId = com.example.R.string.sample_tag_space,
                url = "https://www.youtube.com/watch?v=oFDeNcu3mnc",
            ),
            SampleYouTubeVideo(
                id = "eRsGyueVLvQ",
                titleResId = com.example.R.string.sample_sintel,
                tagResId = com.example.R.string.sample_tag_film,
                url = "https://www.youtube.com/watch?v=eRsGyueVLvQ",
            ),
            SampleYouTubeVideo(
                id = "jfKfPfyJRdk",
                titleResId = com.example.R.string.sample_lofi_live,
                tagResId = com.example.R.string.sample_tag_live,
                url = "https://www.youtube.com/watch?v=jfKfPfyJRdk",
            ),
        )
    }
}

sealed interface PlayerCommand {
    val targetTabId: Long? // null means broadcast to all tabs

    data class Play(override val targetTabId: Long? = null) : PlayerCommand
    data class Pause(override val targetTabId: Long? = null) : PlayerCommand
    data class SetMuted(val muted: Boolean, override val targetTabId: Long? = null) : PlayerCommand
    data class SetLoop(val enabled: Boolean, override val targetTabId: Long? = null) : PlayerCommand
}
