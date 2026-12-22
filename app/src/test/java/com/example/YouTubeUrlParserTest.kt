package com.example

import com.example.domain.YouTubeUrlParser
import com.example.ui.StreamGridViewModel
import com.example.ui.UrlValidationError
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class YouTubeUrlParserTest {

    @Test
    fun parsesCommonYouTubeFormats() {
        val expected = "dQw4w9WgXcQ"
        assertEquals(expected, YouTubeUrlParser.extractVideoId("https://www.youtube.com/watch?v=$expected"))
        assertEquals(expected, YouTubeUrlParser.extractVideoId("https://m.youtube.com/watch?v=$expected&t=42s"))
        assertEquals(expected, YouTubeUrlParser.extractVideoId("https://youtu.be/$expected?si=abc"))
        assertEquals(expected, YouTubeUrlParser.extractVideoId("https://www.youtube.com/shorts/$expected"))
        assertEquals(expected, YouTubeUrlParser.extractVideoId("https://www.youtube.com/live/$expected?feature=share"))
        assertEquals(expected, YouTubeUrlParser.extractVideoId("https://www.youtube.com/embed/$expected"))
        assertEquals(expected, YouTubeUrlParser.extractVideoId("youtu.be/$expected"))
        assertEquals(expected, YouTubeUrlParser.extractVideoId(expected))
    }

    @Test
    fun rejectsInvalidUrls() {
        assertNull(YouTubeUrlParser.extractVideoId(""))
        assertNull(YouTubeUrlParser.extractVideoId("https://example.com/watch?v=dQw4w9WgXcQ"))
        assertNull(YouTubeUrlParser.extractVideoId("https://www.youtube.com/watch?v=short"))
        assertNull(YouTubeUrlParser.extractVideoId("not a url"))
    }

    @Test
    fun viewModelValidatesAndLaunchesClampedTabs() {
        val vm = StreamGridViewModel()
        vm.onLaunchTabs()
        assertEquals(UrlValidationError.EMPTY, vm.uiState.value.urlError)

        vm.onUrlInputChange("https://youtu.be/invalid")
        vm.onLaunchTabs()
        assertEquals(UrlValidationError.INVALID, vm.uiState.value.urlError)

        vm.onUrlInputChange("https://youtu.be/dQw4w9WgXcQ")
        vm.onTabCountTextChange("99")
        assertEquals(12, vm.uiState.value.tabCount)

        vm.onSelectTabCount(6)
        vm.onLaunchTabs()
        assertEquals(6, vm.uiState.value.tabs.size)
        assertTrue(vm.uiState.value.tabs.all { it.isMuted })
        assertEquals(false, vm.uiState.value.isConsoleExpanded)

        vm.onToggleTabMute(vm.uiState.value.tabs[1].id)
        assertEquals(false, vm.uiState.value.tabs[1].isMuted)
        assertEquals(true, vm.uiState.value.tabs[0].isMuted)

        vm.onMuteAll()
        assertTrue(vm.uiState.value.allMuted)

        vm.onStopAll()
        assertTrue(vm.uiState.value.tabs.isEmpty())
        assertEquals(true, vm.uiState.value.isConsoleExpanded)
    }

    @Test
    fun sampleVideosAreValidAndSelectable() {
        val vm = StreamGridViewModel()
        vm.onLaunchTabs()
        assertEquals(UrlValidationError.EMPTY, vm.uiState.value.urlError)

        com.example.ui.StreamGridUiState.SAMPLE_VIDEOS.forEach { sample ->
            val extracted = YouTubeUrlParser.extractVideoId(sample.url)
            assertEquals(sample.id, extracted)
            vm.onSelectSampleVideo(sample)
            assertEquals(sample.url, vm.uiState.value.urlInput)
            assertNull(vm.uiState.value.urlError)
        }
    }

    @Test
    fun updateCheckerParsesTagsAndValidatesUrls() {
        assertEquals(7, com.example.data.AppUpdateChecker.parseBuildCodeFromTag("v1.0.7"))
        assertEquals(12, com.example.data.AppUpdateChecker.parseBuildCodeFromTag("V1.2.12"))
        assertEquals(0, com.example.data.AppUpdateChecker.parseBuildCodeFromTag("latest"))
        assertTrue(
            com.example.data.AppUpdateChecker.isTrustedGitHubUrl(
                "https://github.com/Shivamdev12/Multiview-browser/releases/download/v1.0.3/StreamGrid.apk",
            ),
        )
        assertTrue(
            com.example.data.AppUpdateChecker.isTrustedGitHubUrl(
                "https://objects.githubusercontent.com/some-asset",
            ),
        )
        assertEquals(
            false,
            com.example.data.AppUpdateChecker.isTrustedGitHubUrl("https://evil.example.com/fake.apk"),
        )
    }
}
