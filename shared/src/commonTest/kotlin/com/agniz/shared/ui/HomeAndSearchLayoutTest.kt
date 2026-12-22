package com.agniz.shared.ui

import androidx.compose.ui.unit.dp
import com.agniz.shared.model.ArtistTiny
import com.agniz.shared.model.BrowseItem
import com.agniz.shared.model.HomeSection
import com.agniz.shared.model.SearchFilter
import com.agniz.shared.model.SongItem
import com.agniz.shared.settings.Settings
import com.agniz.shared.ui.screens.HomeContentText
import com.agniz.shared.ui.screens.HomeShelfBuilder
import com.agniz.shared.ui.screens.HomeShelfStyle
import com.agniz.shared.viewmodels.HomeViewModel
import com.agniz.shared.viewmodels.SearchGenreCategory
import com.agniz.shared.viewmodels.SearchViewModel
import com.agniz.shared.viewmodels.defaultSearchGenreCategories
import com.agniz.shared.viewmodels.mapRemoteGenresToCategories
import com.russhwolf.settings.MapSettings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class HomeAndSearchLayoutTest {
    private fun sampleSong(id: String) =
        SongItem(
            id = id,
            title = "Song $id",
            thumbnail = null,
            artists = listOf(ArtistTiny(id = "art_$id", name = "Artist $id")),
            album = null,
            duration = 200,
        )

    private fun testHomeText() =
        HomeContentText(
            moodsAndGenres = "Moods & genres",
            speedDial = "Speed dial",
            newReleases = "New releases",
            similarTo = "Similar to",
            podcastsForYou = "Podcasts for you",
            charts = "Trending",
            albumCharts = "Top albums",
            editorialPlaylists = "Editorial playlists",
            recapPlaylists = "Recap",
            shuffle = "Shuffle",
            playAll = "Play all",
            keepListening = "Listen again",
            quickPicks = "Quick picks",
            forgottenFavorites = "Forgotten favorites",
            loading = "Loading",
            tryAgain = "Try again",
            homeUnavailable = "Unavailable",
        )

    @Test
    fun homeShelfBuilderPlacesTrendingFirstAndSpeedDialDirectlyBelowIt() {
        Settings.replaceSharedForTest(Settings(MapSettings()))
        try {
            val trendingSongs = (1..8).map { sampleSong("trend_$it") }
            val speedDialSongs = (1..6).map { sampleSong("dial_$it") }
            val quickPickSongs = trendingSongs.take(2) + (1..6).map { sampleSong("pick_$it") }

            val state =
                HomeViewModel.HomeUiState(
                    trending = trendingSongs,
                    speedDialItems = speedDialSongs,
                    quickPicks = quickPickSongs,
                    sections =
                        listOf(
                            HomeSection(
                                title = "Quick picks",
                                items = quickPickSongs,
                                browseId = "FEmusic_quick_picks",
                            ),
                            HomeSection(
                                title = "Trending",
                                items = trendingSongs,
                                browseId = "FEmusic_charts",
                            ),
                        ),
                )

            val shelves =
                HomeShelfBuilder.build(
                    state = state,
                    text = testHomeText(),
                    pageWidth = 400.dp,
                )

            assertTrue(shelves.size >= 3)
            assertEquals("trending", shelves[0].key)
            assertEquals(HomeShelfStyle.TRENDING_GRID, shelves[0].style)
            assertEquals(8, shelves[0].items.size)

            assertEquals("speed_dial", shelves[1].key)
            assertEquals(HomeShelfStyle.SPEED_DIAL, shelves[1].style)

            assertEquals("quick_picks", shelves[2].key)
            assertFalse(shelves[2].items.any { it.id in trendingSongs.map(SongItem::id) })
        } finally {
            Settings.replaceSharedForTest(null)
        }
    }

    @Test
    fun searchGenreCategoriesHaveDistinctNonBluePaletteAndMapRemoteItems() {
        val defaults = defaultSearchGenreCategories()
        assertEquals(12, defaults.size)
        assertTrue(defaults.map(SearchGenreCategory::colorHex).toSet().size >= 10)

        val remote =
            listOf(
                BrowseItem(id = "FEmusic_moods_and_genres_category", title = "Indo Pop", params = "param1"),
                BrowseItem(id = "FEmusic_moods_and_genres_category", title = "Lo-Fi", params = "param2"),
            )
        val mapped = mapRemoteGenresToCategories(remote, defaults)
        assertEquals(2, mapped.size)
        assertEquals("Indo Pop", mapped[0].title)
        assertEquals("Indo Pop songs", mapped[0].searchQuery)
        assertEquals("param1", mapped[0].params)
        assertEquals(defaults, mapRemoteGenresToCategories(emptyList(), defaults))
    }

    @Test
    fun searchGenreUpdatesQueryAndFilterWithoutPollutingHistory() {
        Settings.replaceSharedForTest(Settings(MapSettings()))
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
        try {
            val viewModel = SearchViewModel(scope)
            val genre = defaultSearchGenreCategories().first()

            viewModel.searchGenre(genre)
            val state = viewModel.uiState.value

            assertEquals(genre.searchQuery, state.query)
            assertTrue(state.isQuerySubmitted)
            assertTrue(state.hasSearched)
            assertEquals(SearchFilter.SONG, state.selectedFilter)
            assertTrue(state.searchHistory.isEmpty())
        } finally {
            scope.cancel()
            Settings.replaceSharedForTest(null)
        }
    }
}
