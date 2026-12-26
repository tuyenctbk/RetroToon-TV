package com.example.ui

import android.app.Application
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.annotation.StringRes
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.backup.LibraryBackupManager
import com.example.data.donation.DonationManager
import com.example.data.download.DownloadHelper
import com.example.data.engagement.AppSuggestion
import com.example.data.engagement.EngagementManager
import com.example.data.live.LiveTvChannel
import com.example.data.live.LiveTvChannelEngine
import com.example.data.live.PublicDomainSuggestion
import com.example.data.local.CustomPlaylistEntity
import com.example.data.local.CustomPlaylistWithItems
import com.example.data.local.DownloadStatus
import com.example.data.local.DownloadedCartoonEntity
import com.example.data.local.SmartPlaylistsEngine
import com.example.data.model.CartoonItem
import com.example.data.model.CartoonSeries
import com.example.data.model.CartoonSeriesCatalog
import com.example.data.repository.CartoonRepository
import com.example.data.settings.KidsSafeSettings
import com.example.data.settings.PlaybackSpeedOption
import com.example.data.settings.SearchSortOption
import com.example.data.settings.SleepTimerMode
import com.example.data.settings.SubtitleSizeOption
import com.example.data.settings.SubtitleStyleOption
import com.example.data.settings.UserPreferencesManager
import com.example.data.tv.AndroidTvWatchNextHelper
import com.example.ui.family.PinDialogPurpose
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class FilmEffect(@param:StringRes val titleRes: Int) {
    CLEAN(R.string.effect_clean),
    SEPIA_GRAIN(R.string.effect_sepia_grain),
    BLACK_WHITE(R.string.effect_black_white),
    CRT_GLOW(R.string.effect_crt_glow)
}

enum class AspectMode(@param:StringRes val titleRes: Int) {
    ORIGINAL(R.string.aspect_original),
    FIT(R.string.aspect_fit),
    FILL(R.string.aspect_fill)
}

data class UiState(
    val isSplashVisible: Boolean = true,
    val isInPipMode: Boolean = false,
    val currentTab: String = "home", // "home", "live", "search", "watchlist", "downloads"
    val categoryFilter: String = "ALL",
    val heroItem: CartoonItem? = null,
    val featuredList: List<CartoonItem> = emptyList(),
    val supermanList: List<CartoonItem> = emptyList(),
    val popeyeList: List<CartoonItem> = emptyList(),
    val bettyList: List<CartoonItem> = emptyList(),
    val classicsSciFiList: List<CartoonItem> = emptyList(),
    val serialsList: List<CartoonItem> = emptyList(),
    val allSeries: List<CartoonSeries> = emptyList(),
    val favoriteSeries: List<CartoonSeries> = emptyList(),
    val selectedSeries: CartoonSeries? = null,
    val selectedSeriesEpisodes: List<CartoonItem> = emptyList(),
    val liveChannels: List<LiveTvChannel> = emptyList(),
    val activeLiveChannel: LiveTvChannel? = null,
    val liveStartOffsetMs: Long = 0L,
    val watchlistItems: List<CartoonItem> = emptyList(),
    val customPlaylists: List<CustomPlaylistWithItems> = emptyList(),
    val smartPlaylists: List<CustomPlaylistWithItems> = emptyList(),
    val selectedPlaylistId: String? = null,
    val showCreatePlaylistDialog: Boolean = false,
    val playlistPickerItem: CartoonItem? = null,
    val downloadedItems: List<DownloadedCartoonEntity> = emptyList(),
    val selectedDetailItem: CartoonItem? = null,
    val playingItem: CartoonItem? = null,
    val upNextItem: CartoonItem? = null,
    val playbackQueue: List<CartoonItem> = emptyList(),
    val playbackQueueIndex: Int = 0,
    val playbackQueueLabel: String? = null,
    val pendingUpNextItems: List<CartoonItem> = emptyList(),
    val resolvedStreamUrl: String? = null,
    val resolvedSubtitleUrl: String? = null,
    val candidateStreamUrls: List<String> = emptyList(),
    val activeStreamIndex: Int = 0,
    val isResolvingStream: Boolean = false,
    val streamError: String? = null,
    val searchQuery: String = "",
    val searchResults: List<CartoonItem> = emptyList(),
    val searchFallbackSuggestion: PublicDomainSuggestion? = null,
    val isSearching: Boolean = false,
    val recentSearches: List<String> = emptyList(),
    val searchSortOption: SearchSortOption = SearchSortOption.RELEVANCE,
    val searchDecadeFilter: String = "ALL",
    val searchStudioFilter: String = "ALL",
    val isLoading: Boolean = false,
    val isCatalogOfflineEmpty: Boolean = false,
    val filmEffect: FilmEffect = FilmEffect.CLEAN,
    val aspectMode: AspectMode = AspectMode.ORIGINAL,
    val autoPlayMarathon: Boolean = true,
    val defaultCaptionsEnabled: Boolean = true,
    val wifiOnlyDownloads: Boolean = false,
    val downloadStorageCapMb: Int = 0,
    val playbackSpeed: PlaybackSpeedOption = PlaybackSpeedOption.SPEED_100,
    val subtitleSize: SubtitleSizeOption = SubtitleSizeOption.NORMAL,
    val subtitleStyle: SubtitleStyleOption = SubtitleStyleOption.CLASSIC_YELLOW,
    val showWelcomeGuide: Boolean = false,
    val sleepTimerMode: SleepTimerMode = SleepTimerMode.OFF,
    val sleepTimerRemainingMs: Long = 0L,
    val showSettingsDialog: Boolean = false,
    val kidsSafeSettings: KidsSafeSettings = KidsSafeSettings(),
    val activePinPurpose: PinDialogPurpose? = null,
    val showBedtimeLockDialog: Boolean = false,
    val decadeFilter: String = "ALL", // "ALL", "1920s", "1930s", "1940s", "1950s"
    val studioFilter: String = "ALL", // "ALL", "FLEISCHER", "FAMOUS", "SCHLESINGER", "VAN_BEUREN"
    val sectionPages: Map<String, Int> = emptyMap(),
    val loadingMoreSections: Set<String> = emptySet(),
    val exhaustedSections: Set<String> = emptySet(),
    val activeSuggestion: AppSuggestion? = null,
    val isSupporter: Boolean = false,
    val supporterTier: String? = null,
    val showHomeDonationBanner: Boolean = false,
    val showDonationDialog: Boolean = false,
    val recentlyWatchedList: List<CartoonItem> = emptyList()
) {
    val selectedPlaylist: CustomPlaylistWithItems?
        get() = customPlaylists.firstOrNull { it.id == selectedPlaylistId }
            ?: smartPlaylists.firstOrNull { it.id == selectedPlaylistId }

    val totalFavoritesCount: Int
        get() = favoriteSeries.size + watchlistItems.size

    val completedDownloadsCount: Int
        get() = downloadedItems.count { it.status == DownloadStatus.COMPLETED }

    val completedDownloadsBytes: Long
        get() = downloadedItems
            .filter { it.status == DownloadStatus.COMPLETED }
            .sumOf { it.totalBytes.coerceAtLeast(it.downloadedBytes) }

    val hasActiveDiscoveryFilter: Boolean
        get() = decadeFilter != "ALL" || studioFilter != "ALL"

    val hasAnyCatalogContent: Boolean
        get() = featuredList.isNotEmpty() ||
            supermanList.isNotEmpty() ||
            popeyeList.isNotEmpty() ||
            bettyList.isNotEmpty() ||
            classicsSciFiList.isNotEmpty() ||
            serialsList.isNotEmpty()
}

class RetroToonViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = CartoonRepository(application.applicationContext)
    private val downloadHelper = DownloadHelper(application.applicationContext)
    private val userPreferences = UserPreferencesManager(application.applicationContext)
    private val engagementManager = EngagementManager(application.applicationContext)
    val donationManager = DonationManager(application.applicationContext)

    private val initialPrefs = userPreferences.loadPreferences()
    private val initialKidsSettings = userPreferences.loadKidsSafeSettings()
    private val _uiState = MutableStateFlow(
        UiState(
            filmEffect = initialPrefs.defaultFilmEffect,
            aspectMode = initialPrefs.defaultAspectMode,
            autoPlayMarathon = initialPrefs.autoPlayMarathon,
            defaultCaptionsEnabled = initialPrefs.defaultCaptionsEnabled,
            wifiOnlyDownloads = initialPrefs.wifiOnlyDownloads,
            downloadStorageCapMb = initialPrefs.downloadStorageCapMb,
            playbackSpeed = initialPrefs.playbackSpeed,
            subtitleSize = initialPrefs.subtitleSize,
            subtitleStyle = initialPrefs.subtitleStyle,
            recentSearches = userPreferences.loadRecentSearches(),
            kidsSafeSettings = initialKidsSettings
        )
    )
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()
    private var enableKidsModeAfterPinSetup: Boolean = false

    private data class SectionQueryConfig(
        val query: String,
        val categoryLabel: String,
        val rows: Int
    )

    private val sectionConfigs: Map<String, SectionQueryConfig> = mapOf(
        CartoonRepository.SECTION_FEATURED to SectionQueryConfig(
            query = "collection:(classic_cartoons) AND mediatype:(movies) AND NOT sound:(silent)",
            categoryLabel = "Classic",
            rows = 24
        ),
        CartoonRepository.SECTION_SUPERMAN to SectionQueryConfig(
            query = "collection:(classic_cartoons) AND title:(superman) AND NOT sound:(silent)",
            categoryLabel = "Superman",
            rows = 25
        ),
        CartoonRepository.SECTION_POPEYE to SectionQueryConfig(
            query = "collection:(classic_cartoons) AND title:(popeye) AND NOT sound:(silent)",
            categoryLabel = "Popeye",
            rows = 25
        ),
        CartoonRepository.SECTION_BETTY to SectionQueryConfig(
            query = "title:(betty boop) AND mediatype:(movies) AND NOT sound:(silent)",
            categoryLabel = "Betty Boop",
            rows = 25
        ),
        CartoonRepository.SECTION_CLASSICS_SCIFI to SectionQueryConfig(
            query = "(title:(casper) OR title:(herman) OR title:(daffy) OR title:(porky) OR title:(colonel bleep) OR title:(granite hotel)) AND mediatype:(movies) AND NOT sound:(silent)",
            categoryLabel = "Slapstick & Sci-Fi",
            rows = 25
        ),
        CartoonRepository.SECTION_SERIALS to SectionQueryConfig(
            query = "(title:(felix the cat) OR title:(three stooges) OR title:(buster keaton) OR title:(woody woodpecker)) AND mediatype:(movies) AND NOT sound:(silent)",
            categoryLabel = "Serials & Slapstick",
            rows = 25
        )
    )

    private var catalogLoadJob: Job? = null
    private var searchJob: Job? = null
    private var streamResolveJob: Job? = null
    private var sleepTimerJob: Job? = null
    private var latestFavoriteSeriesIds: Set<String> = emptySet()
    @Volatile
    private var lastWatchNextSyncMs: Long = 0L

    init {
        engagementManager.recordAppLaunch()
        donationManager.recordAppLaunch()
        updateSupporterAndBannerState()
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            DownloadHelper.reconcileOrphanedDownloads(getApplication<Application>())
        }
        loadInitialCatalog()
        observeWatchlist()
        observeFavoriteSeries()
        observeCustomPlaylists()
        observeRecentlyWatched()
        observeDownloadedCartoons()
    }

    private fun buildLiveChannelsFromState(state: UiState): List<LiveTvChannel> {
        return LiveTvChannelEngine.buildChannels(
            featured = state.featuredList,
            superman = state.supermanList,
            popeye = state.popeyeList,
            betty = state.bettyList,
            classicsAndSciFi = state.classicsSciFiList,
            serials = state.serialsList
        )
    }

    private fun buildSeriesFromState(state: UiState, favIds: Set<String>): List<CartoonSeries> {
        return CartoonSeriesCatalog.buildAllSeries(
            supermanList = state.supermanList,
            popeyeList = state.popeyeList,
            bettyList = state.bettyList,
            classicsSciFiList = state.classicsSciFiList,
            serialsList = state.serialsList,
            favoriteSeriesIds = favIds,
            context = getApplication(),
            featuredList = state.featuredList
        )
    }

    private fun allCatalogItemsFromState(state: UiState): List<CartoonItem> {
        return (state.featuredList +
            state.supermanList +
            state.popeyeList +
            state.bettyList +
            state.classicsSciFiList +
            state.serialsList +
            state.searchResults).distinctBy { it.id }
    }

    private fun buildSmartPlaylistsFromState(state: UiState): List<CustomPlaylistWithItems> {
        return SmartPlaylistsEngine.buildSmartPlaylists(
            context = getApplication(),
            allCatalogItems = allCatalogItemsFromState(state),
            recentlyWatched = state.recentlyWatchedList,
            downloadedItems = state.downloadedItems,
            watchlistIds = state.watchlistItems.map { it.id }.toSet()
        )
    }

    fun retryLoadCatalog() {
        loadInitialCatalog()
    }

    private fun loadInitialCatalog() {
        // Hydrate immediately from local cache of real previously-fetched Archive API results (no hardcoded lists)
        val cachedFeatured = repository.loadCachedCategory(CartoonRepository.SECTION_FEATURED)
        val cachedSuperman = repository.loadCachedCategory(CartoonRepository.SECTION_SUPERMAN)
        val cachedPopeye = repository.loadCachedCategory(CartoonRepository.SECTION_POPEYE)
        val cachedBetty = repository.loadCachedCategory(CartoonRepository.SECTION_BETTY)
        val cachedClassics = repository.loadCachedCategory(CartoonRepository.SECTION_CLASSICS_SCIFI)
        val cachedSerials = repository.loadCachedCategory(CartoonRepository.SECTION_SERIALS)
        val hasCached = cachedFeatured.isNotEmpty() || cachedSuperman.isNotEmpty() ||
            cachedPopeye.isNotEmpty() || cachedBetty.isNotEmpty() ||
            cachedClassics.isNotEmpty() || cachedSerials.isNotEmpty()

        _uiState.update { current ->
            val seeded = current.copy(
                isLoading = !hasCached,
                isCatalogOfflineEmpty = false,
                heroItem = current.heroItem ?: cachedFeatured.firstOrNull() ?: cachedSuperman.firstOrNull(),
                featuredList = cachedFeatured,
                supermanList = cachedSuperman,
                popeyeList = cachedPopeye,
                bettyList = cachedBetty,
                classicsSciFiList = cachedClassics,
                serialsList = cachedSerials
            )
            seeded.copy(
                allSeries = buildSeriesFromState(seeded, latestFavoriteSeriesIds),
                liveChannels = buildLiveChannelsFromState(seeded),
                smartPlaylists = buildSmartPlaylistsFromState(seeded)
            )
        }

        // Parallel async live fetch from Internet Archive API
        catalogLoadJob?.cancel()
        catalogLoadJob = viewModelScope.launch {
            try {
                coroutineScope {
                    val featuredCfg = sectionConfigs.getValue(CartoonRepository.SECTION_FEATURED)
                    val supermanCfg = sectionConfigs.getValue(CartoonRepository.SECTION_SUPERMAN)
                    val popeyeCfg = sectionConfigs.getValue(CartoonRepository.SECTION_POPEYE)
                    val bettyCfg = sectionConfigs.getValue(CartoonRepository.SECTION_BETTY)
                    val classicsCfg = sectionConfigs.getValue(CartoonRepository.SECTION_CLASSICS_SCIFI)
                    val serialsCfg = sectionConfigs.getValue(CartoonRepository.SECTION_SERIALS)

                    val featuredDeferred = async {
                        repository.fetchCategory(
                            sectionKey = CartoonRepository.SECTION_FEATURED,
                            query = featuredCfg.query,
                            categoryLabel = featuredCfg.categoryLabel,
                            rows = featuredCfg.rows,
                            page = 1
                        )
                    }
                    val supermanDeferred = async {
                        repository.fetchCategory(
                            sectionKey = CartoonRepository.SECTION_SUPERMAN,
                            query = supermanCfg.query,
                            categoryLabel = supermanCfg.categoryLabel,
                            rows = supermanCfg.rows,
                            page = 1
                        )
                    }
                    val popeyeDeferred = async {
                        repository.fetchCategory(
                            sectionKey = CartoonRepository.SECTION_POPEYE,
                            query = popeyeCfg.query,
                            categoryLabel = popeyeCfg.categoryLabel,
                            rows = popeyeCfg.rows,
                            page = 1
                        )
                    }
                    val bettyDeferred = async {
                        repository.fetchCategory(
                            sectionKey = CartoonRepository.SECTION_BETTY,
                            query = bettyCfg.query,
                            categoryLabel = bettyCfg.categoryLabel,
                            rows = bettyCfg.rows,
                            page = 1
                        )
                    }
                    val classicsDeferred = async {
                        repository.fetchCategory(
                            sectionKey = CartoonRepository.SECTION_CLASSICS_SCIFI,
                            query = classicsCfg.query,
                            categoryLabel = classicsCfg.categoryLabel,
                            rows = classicsCfg.rows,
                            page = 1
                        )
                    }
                    val serialsDeferred = async {
                        repository.fetchCategory(
                            sectionKey = CartoonRepository.SECTION_SERIALS,
                            query = serialsCfg.query,
                            categoryLabel = serialsCfg.categoryLabel,
                            rows = serialsCfg.rows,
                            page = 1
                        )
                    }

                    val liveFeatured = featuredDeferred.await()
                    val liveSuperman = supermanDeferred.await()
                    val livePopeye = popeyeDeferred.await()
                    val liveBetty = bettyDeferred.await()
                    val liveClassics = classicsDeferred.await()
                    val liveSerials = serialsDeferred.await()

                    _uiState.update { current ->
                        val mergedFeatured = liveFeatured.ifEmpty { current.featuredList }
                        val mergedSuperman = liveSuperman.ifEmpty { current.supermanList }
                        val mergedPopeye = livePopeye.ifEmpty { current.popeyeList }
                        val mergedBetty = liveBetty.ifEmpty { current.bettyList }
                        val mergedClassics = liveClassics.ifEmpty { current.classicsSciFiList }
                        val mergedSerials = liveSerials.ifEmpty { current.serialsList }

                        val updated = current.copy(
                            isLoading = false,
                            heroItem = current.heroItem
                                ?: mergedFeatured.firstOrNull()
                                ?: mergedSuperman.firstOrNull()
                                ?: mergedPopeye.firstOrNull(),
                            featuredList = repository.enrichWithUserData(mergedFeatured),
                            supermanList = repository.enrichWithUserData(mergedSuperman),
                            popeyeList = repository.enrichWithUserData(mergedPopeye),
                            bettyList = repository.enrichWithUserData(mergedBetty),
                            classicsSciFiList = repository.enrichWithUserData(mergedClassics),
                            serialsList = repository.enrichWithUserData(mergedSerials)
                        )
                        val rebuiltSeries = buildSeriesFromState(updated, latestFavoriteSeriesIds)
                        val refreshedSelectedSeries = updated.selectedSeries?.let { sel ->
                            rebuiltSeries.firstOrNull { it.id == sel.id } ?: sel
                        }
                        val refreshedEpisodes = refreshedSelectedSeries?.let { sel ->
                            CartoonSeriesCatalog.filterEpisodesForSeries(sel.id, allCatalogItemsFromState(updated))
                        } ?: emptyList()

                        updated.copy(
                            isCatalogOfflineEmpty = !updated.hasAnyCatalogContent,
                            allSeries = rebuiltSeries,
                            selectedSeries = refreshedSelectedSeries,
                            selectedSeriesEpisodes = refreshedEpisodes,
                            liveChannels = buildLiveChannelsFromState(updated),
                            smartPlaylists = buildSmartPlaylistsFromState(updated)
                        )
                    }
                }
            } catch (ce: kotlinx.coroutines.CancellationException) {
                throw ce
            } catch (_: Exception) {
                _uiState.update { current ->
                    current.copy(
                        isLoading = false,
                        isCatalogOfflineEmpty = !current.hasAnyCatalogContent
                    )
                }
            }
        }
    }

    private fun observeDownloadedCartoons() {
        viewModelScope.launch {
            repository.downloadedCartoons.collect { downloads ->
                _uiState.update { state ->
                    val next = state.copy(downloadedItems = downloads)
                    next.copy(smartPlaylists = buildSmartPlaylistsFromState(next))
                }
            }
        }
    }

    private fun observeCustomPlaylists() {
        viewModelScope.launch {
            repository.customPlaylists.collect { playlists ->
                _uiState.update { state ->
                    val validSelectedId = state.selectedPlaylistId?.takeIf { id ->
                        playlists.any { it.id == id } || SmartPlaylistsEngine.isSmartPlaylistId(id)
                    }
                    state.copy(
                        customPlaylists = playlists,
                        selectedPlaylistId = validSelectedId
                    )
                }
            }
        }
    }

    private fun observeFavoriteSeries() {
        viewModelScope.launch {
            repository.favoriteSeries.collect { savedSeries ->
                val savedIds = savedSeries.map { it.id }.toSet()
                latestFavoriteSeriesIds = savedIds
                _uiState.update { state ->
                    val updatedAllSeries = buildSeriesFromState(state, savedIds)
                    val catalogById = updatedAllSeries.associateBy { it.id }
                    val enrichedFavorites = savedSeries.map { saved ->
                        val live = catalogById[saved.id]
                        if (live != null) {
                            live.copy(isFavorite = true, addedTimestamp = saved.addedTimestamp)
                        } else {
                            saved.copy(isFavorite = true)
                        }
                    }
                    val updatedSelected = state.selectedSeries?.let { sel ->
                        catalogById[sel.id] ?: sel.copy(isFavorite = savedIds.contains(sel.id))
                    }
                    state.copy(
                        allSeries = updatedAllSeries,
                        favoriteSeries = enrichedFavorites,
                        selectedSeries = updatedSelected
                    )
                }
            }
        }
    }

    private fun observeWatchlist() {
        viewModelScope.launch {
            combine(
                repository.watchlist,
                repository.roomWatchlist,
                repository.watchProgress,
                repository.watchDuration
            ) { ids, roomItems, progressMap, durationMap ->
                _uiState.update { state ->
                    val allKnown = allCatalogItemsFromState(state)
                    val favFromKnown = allKnown.filter { ids.contains(it.id) }.map {
                        it.copy(
                            isFavorite = true,
                            watchProgressMs = progressMap[it.id] ?: it.watchProgressMs,
                            durationMs = durationMap[it.id] ?: it.durationMs
                        )
                    }
                    val combinedWatchlist = (roomItems + favFromKnown).distinctBy { it.id }
                    val updatedFeatured = repository.enrichWithUserData(state.featuredList)
                    val updatedSuperman = repository.enrichWithUserData(state.supermanList)
                    val updatedPopeye = repository.enrichWithUserData(state.popeyeList)
                    val updatedBetty = repository.enrichWithUserData(state.bettyList)
                    val updatedClassics = repository.enrichWithUserData(state.classicsSciFiList)
                    val updatedSerials = repository.enrichWithUserData(state.serialsList)
                    val updatedSearch = repository.enrichWithUserData(state.searchResults)
                    val updatedSeriesEpisodes = repository.enrichWithUserData(state.selectedSeriesEpisodes)

                    val next = state.copy(
                        watchlistItems = combinedWatchlist,
                        featuredList = updatedFeatured,
                        supermanList = updatedSuperman,
                        popeyeList = updatedPopeye,
                        bettyList = updatedBetty,
                        classicsSciFiList = updatedClassics,
                        serialsList = updatedSerials,
                        searchResults = updatedSearch,
                        selectedSeriesEpisodes = updatedSeriesEpisodes,
                        heroItem = state.heroItem?.let {
                            it.copy(
                                isFavorite = ids.contains(it.id),
                                watchProgressMs = progressMap[it.id] ?: it.watchProgressMs,
                                durationMs = durationMap[it.id] ?: it.durationMs
                            )
                        },
                        selectedDetailItem = state.selectedDetailItem?.let {
                            it.copy(
                                isFavorite = ids.contains(it.id),
                                watchProgressMs = progressMap[it.id] ?: it.watchProgressMs,
                                durationMs = durationMap[it.id] ?: it.durationMs
                            )
                        },
                        playingItem = state.playingItem?.let {
                            it.copy(isFavorite = ids.contains(it.id))
                        }
                    )
                    next.copy(smartPlaylists = buildSmartPlaylistsFromState(next))
                }
            }.collect {}
        }
    }

    private fun observeRecentlyWatched() {
        viewModelScope.launch {
            repository.recentlyWatched.collect { recents ->
                _uiState.update { state ->
                    val next = state.copy(recentlyWatchedList = recents)
                    next.copy(smartPlaylists = buildSmartPlaylistsFromState(next))
                }
            }
        }
    }

    fun dismissSplash() {
        val shouldShowWelcome = !userPreferences.loadPreferences().hasSeenWelcomeGuide &&
            !_uiState.value.kidsSafeSettings.isEnabled
        _uiState.update {
            it.copy(
                isSplashVisible = false,
                showWelcomeGuide = shouldShowWelcome
            )
        }
        if (!shouldShowWelcome) {
            viewModelScope.launch {
                delay(1500)
                checkSuggestions()
            }
        }
    }

    fun openWelcomeGuide() {
        _uiState.update { it.copy(showWelcomeGuide = true) }
    }

    fun dismissWelcomeGuide(markSeen: Boolean = true) {
        if (markSeen) {
            userPreferences.setHasSeenWelcomeGuide(true)
        }
        _uiState.update { it.copy(showWelcomeGuide = false) }
        viewModelScope.launch {
            delay(1200)
            checkSuggestions()
        }
    }

    fun setInPipMode(inPip: Boolean) {
        _uiState.update { it.copy(isInPipMode = inPip) }
    }

    fun setCategoryFilter(filter: String) {
        _uiState.update { it.copy(categoryFilter = filter) }
    }

    fun setDecadeFilter(decade: String) {
        _uiState.update { current ->
            val next = if (current.decadeFilter == decade && decade != "ALL") "ALL" else decade
            current.copy(decadeFilter = next)
        }
    }

    fun setStudioFilter(studio: String) {
        _uiState.update { current ->
            val next = if (current.studioFilter == studio && studio != "ALL") "ALL" else studio
            current.copy(studioFilter = next)
        }
    }

    fun clearDiscoveryFilters() {
        _uiState.update { it.copy(decadeFilter = "ALL", studioFilter = "ALL") }
    }

    fun loadMoreForSection(sectionKey: String) {
        val cfg = sectionConfigs[sectionKey] ?: return
        val currentState = _uiState.value
        if (currentState.loadingMoreSections.contains(sectionKey) ||
            currentState.exhaustedSections.contains(sectionKey)
        ) {
            return
        }
        val nextPage = (currentState.sectionPages[sectionKey] ?: 1) + 1
        _uiState.update {
            it.copy(loadingMoreSections = it.loadingMoreSections + sectionKey)
        }

        viewModelScope.launch {
            val appContext = getApplication<Application>()
            try {
                val pageItems = repository.fetchCategory(
                    sectionKey = sectionKey,
                    query = cfg.query,
                    categoryLabel = cfg.categoryLabel,
                    rows = cfg.rows,
                    page = nextPage
                )
                var addedCount = 0
                _uiState.update { state ->
                    val existingList = when (sectionKey) {
                        CartoonRepository.SECTION_FEATURED -> state.featuredList
                        CartoonRepository.SECTION_SUPERMAN -> state.supermanList
                        CartoonRepository.SECTION_POPEYE -> state.popeyeList
                        CartoonRepository.SECTION_BETTY -> state.bettyList
                        CartoonRepository.SECTION_CLASSICS_SCIFI -> state.classicsSciFiList
                        CartoonRepository.SECTION_SERIALS -> state.serialsList
                        else -> emptyList()
                    }
                    val existingIds = existingList.map { it.id }.toSet()
                    val freshUnique = pageItems.filterNot { existingIds.contains(it.id) }
                    addedCount = freshUnique.size
                    val combined = repository.enrichWithUserData((existingList + freshUnique).distinctBy { it.id })
                    val updated = when (sectionKey) {
                        CartoonRepository.SECTION_FEATURED -> state.copy(featuredList = combined)
                        CartoonRepository.SECTION_SUPERMAN -> state.copy(supermanList = combined)
                        CartoonRepository.SECTION_POPEYE -> state.copy(popeyeList = combined)
                        CartoonRepository.SECTION_BETTY -> state.copy(bettyList = combined)
                        CartoonRepository.SECTION_CLASSICS_SCIFI -> state.copy(classicsSciFiList = combined)
                        CartoonRepository.SECTION_SERIALS -> state.copy(serialsList = combined)
                        else -> state
                    }
                    val rebuiltSeries = buildSeriesFromState(updated, latestFavoriteSeriesIds)
                    val refreshedSelectedSeries = updated.selectedSeries?.let { sel ->
                        rebuiltSeries.firstOrNull { it.id == sel.id } ?: sel
                    }
                    val refreshedEpisodes = refreshedSelectedSeries?.let { sel ->
                        CartoonSeriesCatalog.filterEpisodesForSeries(sel.id, allCatalogItemsFromState(updated))
                    } ?: emptyList()
                    val next = updated.copy(
                        sectionPages = updated.sectionPages + (sectionKey to nextPage),
                        loadingMoreSections = updated.loadingMoreSections - sectionKey,
                        exhaustedSections = if (addedCount == 0) {
                            updated.exhaustedSections + sectionKey
                        } else {
                            updated.exhaustedSections
                        },
                        allSeries = rebuiltSeries,
                        selectedSeries = refreshedSelectedSeries,
                        selectedSeriesEpisodes = refreshedEpisodes,
                        liveChannels = buildLiveChannelsFromState(updated)
                    )
                    next.copy(smartPlaylists = buildSmartPlaylistsFromState(next))
                }
                if (addedCount == 0) {
                    Toast.makeText(
                        appContext,
                        appContext.getString(R.string.no_more_results_toast),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (ce: kotlinx.coroutines.CancellationException) {
                throw ce
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(loadingMoreSections = it.loadingMoreSections - sectionKey)
                }
            }
        }
    }

    fun selectTab(tab: String) {
        _uiState.update { it.copy(currentTab = tab) }
    }

    fun setHero(item: CartoonItem) {
        _uiState.update { it.copy(heroItem = item) }
    }

    fun selectDetail(item: CartoonItem?) {
        _uiState.update { it.copy(selectedDetailItem = item) }
    }

    fun resolveSeriesForItem(item: CartoonItem): CartoonSeries? {
        return CartoonSeriesCatalog.resolveSeriesForItem(item, _uiState.value.allSeries)
    }

    fun getDownloadStateForItem(itemId: String): DownloadedCartoonEntity? {
        return _uiState.value.downloadedItems.firstOrNull { it.id == itemId }
    }

    fun openSeries(series: CartoonSeries) {
        _uiState.update { state ->
            val liveSeries = state.allSeries.firstOrNull { it.id == series.id } ?: series
            val episodes = CartoonSeriesCatalog.filterEpisodesForSeries(
                seriesId = liveSeries.id,
                allItems = allCatalogItemsFromState(state)
            )
            state.copy(
                selectedSeries = liveSeries,
                selectedSeriesEpisodes = episodes,
                selectedDetailItem = null
            )
        }
    }

    fun closeSeries() {
        _uiState.update { it.copy(selectedSeries = null, selectedSeriesEpisodes = emptyList()) }
    }

    fun toggleFavoriteSeries(series: CartoonSeries) {
        val appContext = getApplication<Application>()
        viewModelScope.launch {
            val added = repository.toggleFavoriteSeries(series)
            if (added) {
                engagementManager.recordWatchlistAdd()
                donationManager.recordSuccessfulOperation()
                updateSupporterAndBannerState()
                Toast.makeText(
                    appContext,
                    appContext.getString(R.string.series_saved_toast, series.title),
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                Toast.makeText(
                    appContext,
                    appContext.getString(R.string.series_removed_toast, series.title),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    // Custom Playlists CRUD & Dialog State (100% local Room DB)
    fun openCreatePlaylistDialog() {
        _uiState.update { it.copy(showCreatePlaylistDialog = true) }
    }

    fun closeCreatePlaylistDialog() {
        _uiState.update { it.copy(showCreatePlaylistDialog = false) }
    }

    fun openPlaylistDetail(playlistId: String) {
        _uiState.update {
            it.copy(
                selectedPlaylistId = playlistId,
                selectedDetailItem = null,
                selectedSeries = null
            )
        }
    }

    fun closePlaylistDetail() {
        _uiState.update { it.copy(selectedPlaylistId = null) }
    }

    fun openAddToPlaylistPicker(item: CartoonItem) {
        _uiState.update { it.copy(playlistPickerItem = item) }
    }

    fun closeAddToPlaylistPicker() {
        _uiState.update { it.copy(playlistPickerItem = null) }
    }

    fun createPlaylist(
        name: String,
        iconKey: String = CustomPlaylistEntity.ICON_MORNING,
        initialItem: CartoonItem? = null
    ) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return
        val appContext = getApplication<Application>()
        viewModelScope.launch {
            val created = repository.createPlaylist(trimmed, iconKey)
            if (initialItem != null) {
                repository.addCartoonToPlaylist(created.id, initialItem)
                Toast.makeText(
                    appContext,
                    appContext.getString(R.string.playlist_added_toast, created.name),
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                Toast.makeText(
                    appContext,
                    appContext.getString(R.string.playlist_created_toast, created.name),
                    Toast.LENGTH_SHORT
                ).show()
            }
            _uiState.update {
                it.copy(
                    showCreatePlaylistDialog = false,
                    playlistPickerItem = null
                )
            }
        }
    }

    fun deletePlaylist(playlist: CustomPlaylistWithItems) {
        val appContext = getApplication<Application>()
        viewModelScope.launch {
            repository.deletePlaylist(playlist.id)
            _uiState.update { state ->
                state.copy(
                    selectedPlaylistId = if (state.selectedPlaylistId == playlist.id) null else state.selectedPlaylistId
                )
            }
            Toast.makeText(
                appContext,
                appContext.getString(R.string.playlist_deleted_toast, playlist.name),
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    fun toggleCartoonInPlaylist(playlist: CustomPlaylistWithItems, item: CartoonItem) {
        val appContext = getApplication<Application>()
        val alreadyIn = playlist.items.any { it.id == item.id }
        viewModelScope.launch {
            if (alreadyIn) {
                repository.removeCartoonFromPlaylist(playlist.id, item.id)
                Toast.makeText(
                    appContext,
                    appContext.getString(R.string.playlist_removed_toast, playlist.name),
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                repository.addCartoonToPlaylist(playlist.id, item)
                Toast.makeText(
                    appContext,
                    appContext.getString(R.string.playlist_added_toast, playlist.name),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    fun removeCartoonFromPlaylist(playlistId: String, cartoonId: String) {
        viewModelScope.launch {
            repository.removeCartoonFromPlaylist(playlistId, cartoonId)
        }
    }

    fun moveCartoonInPlaylist(playlistId: String, cartoonId: String, moveUp: Boolean) {
        viewModelScope.launch {
            repository.moveCartoonInPlaylist(playlistId, cartoonId, moveUp)
        }
    }

    fun playPlaylist(
        playlist: CustomPlaylistWithItems,
        startIndex: Int = 0,
        shuffle: Boolean = false
    ) {
        if (playlist.items.isEmpty()) return
        val ordered = if (shuffle) playlist.items.shuffled() else playlist.items
        val safeIdx = if (shuffle) 0 else startIndex.coerceIn(0, ordered.lastIndex)
        val first = ordered[safeIdx]
        val second = ordered.getOrNull(safeIdx + 1)
        closePlaylistDetail()
        startPlayback(
            item = first,
            upNext = second,
            liveChannel = null,
            liveOffsetMs = 0L,
            queue = ordered,
            queueIndex = safeIdx,
            queueLabel = playlist.name
        )
    }

    fun playSeriesMarathon(series: CartoonSeries) {
        val state = _uiState.value
        val episodes = CartoonSeriesCatalog.filterEpisodesForSeries(
            seriesId = series.id,
            allItems = allCatalogItemsFromState(state)
        )
        val first = episodes.firstOrNull() ?: return
        val second = episodes.getOrNull(1)
        closeSeries()
        startPlayback(
            item = first,
            upNext = second ?: resolveUpNextFor(first),
            liveChannel = null,
            liveOffsetMs = 0L,
            queue = episodes,
            queueIndex = 0,
            queueLabel = series.title
        )
    }

    fun playFavoritesMarathon() {
        val state = _uiState.value
        val appContext = getApplication<Application>()
        val allPool = allCatalogItemsFromState(state)
        val seriesEpisodes = state.favoriteSeries.flatMap { favSeries ->
            CartoonSeriesCatalog.filterEpisodesForSeries(favSeries.id, allPool)
        }
        val combinedPool = (state.watchlistItems + seriesEpisodes).distinctBy { it.id }
        val first = combinedPool.firstOrNull() ?: return
        val second = combinedPool.getOrNull(1)
        startPlayback(
            item = first,
            upNext = second ?: resolveUpNextFor(first),
            liveChannel = null,
            liveOffsetMs = 0L,
            queue = combinedPool,
            queueIndex = 0,
            queueLabel = appContext.getString(R.string.my_favorites_title)
        )
    }

    fun playOfflineDownload(download: DownloadedCartoonEntity) {
        val appContext = getApplication<Application>()
        val item = download.toCartoonItem(isFavorite = repository.watchlist.value.contains(download.id))
        val completed = _uiState.value.downloadedItems
            .filter { it.status == DownloadStatus.COMPLETED }
            .map { it.toCartoonItem(isFavorite = repository.watchlist.value.contains(it.id)) }
        val idx = completed.indexOfFirst { it.id == item.id }.coerceAtLeast(0)
        val queueList = if (completed.isNotEmpty()) completed else listOf(item)
        val upNext = queueList.getOrNull(idx + 1)
        startPlayback(
            item = item,
            upNext = upNext,
            liveChannel = null,
            liveOffsetMs = 0L,
            queue = queueList,
            queueIndex = idx.coerceIn(0, queueList.lastIndex),
            queueLabel = appContext.getString(R.string.offline_downloads_title)
        )
    }

    fun playOfflineMarathon() {
        val completed = _uiState.value.downloadedItems.filter { it.status == DownloadStatus.COMPLETED }
        val first = completed.firstOrNull() ?: return
        playOfflineDownload(first)
    }

    fun cancelDownload(download: DownloadedCartoonEntity) {
        downloadHelper.cancelDownload(download.id, download.title)
    }

    fun deleteDownload(download: DownloadedCartoonEntity) {
        viewModelScope.launch {
            downloadHelper.deleteDownload(download.id, download.title)
        }
    }

    fun retryDownload(download: DownloadedCartoonEntity) {
        val item = download.toCartoonItem(isFavorite = repository.watchlist.value.contains(download.id))
        downloadCartoon(item)
    }

    fun toggleWatchlist(item: CartoonItem) {
        val willBeAdded = !item.isFavorite
        repository.toggleWatchlist(item)
        if (willBeAdded) {
            engagementManager.recordWatchlistAdd()
            donationManager.recordSuccessfulOperation()
            updateSupporterAndBannerState()
            viewModelScope.launch {
                delay(600)
                checkSuggestions()
            }
        }
    }

    fun saveProgress(itemId: String, positionMs: Long, durationMs: Long = 0L) {
        repository.saveWatchProgress(itemId, positionMs, durationMs)
        val now = System.currentTimeMillis()
        val isTerminal = positionMs <= 0L || (durationMs > 0L && positionMs.toFloat() / durationMs.toFloat() >= 0.90f)
        if (!isTerminal && now - lastWatchNextSyncMs < 30_000L) {
            return
        }
        lastWatchNextSyncMs = now
        val appContext = getApplication<Application>()
        val targetItem = findCartoonById(itemId)
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            if (targetItem != null) {
                AndroidTvWatchNextHelper.updateWatchNext(
                    context = appContext,
                    item = targetItem,
                    positionMs = positionMs,
                    durationMs = durationMs
                )
            } else if (positionMs <= 0L) {
                AndroidTvWatchNextHelper.removeFromWatchNext(appContext, itemId)
            }
        }
    }

    private fun findCartoonById(cartoonId: String): CartoonItem? {
        val state = _uiState.value
        val playingMatch = state.playingItem?.takeIf { it.id == cartoonId }
        if (playingMatch != null) return playingMatch
        val playlistItems = state.customPlaylists.flatMap { it.items }
        val completedDownloads = state.downloadedItems
            .filter { it.status == DownloadStatus.COMPLETED }
            .map { it.toCartoonItem(isFavorite = repository.watchlist.value.contains(it.id)) }
        val allPool = buildList {
            addAll(allCatalogItemsFromState(state))
            addAll(state.watchlistItems)
            addAll(state.recentlyWatchedList)
            addAll(state.searchResults)
            addAll(playlistItems)
            addAll(completedDownloads)
        }
        return allPool.firstOrNull { it.id == cartoonId }
    }

    /**
     * Handles `retrotoon://play?id=...` deep links from Android TV Watch Next cards.
     */
    fun handleDeepLinkCartoonId(cartoonId: String) {
        val cleanId = cartoonId.trim()
        if (cleanId.isEmpty()) return
        _uiState.update { it.copy(isSplashVisible = false, showWelcomeGuide = false) }
        val localMatch = findCartoonById(cleanId)
        if (localMatch != null) {
            playItem(localMatch)
            return
        }
        viewModelScope.launch {
            val remoteResults = repository.searchCartoons("identifier:($cleanId)")
            val resolved = remoteResults.firstOrNull { it.id == cleanId }
                ?: remoteResults.firstOrNull()
            if (resolved != null) {
                playItem(resolved)
            }
        }
    }

    private fun buildContextualQueueFor(item: CartoonItem): List<CartoonItem> {
        val state = _uiState.value
        val completedDownloads = state.downloadedItems
            .filter { it.status == DownloadStatus.COMPLETED }
            .map { it.toCartoonItem(isFavorite = repository.watchlist.value.contains(it.id)) }
        val candidateLists = listOf(
            state.selectedSeriesEpisodes,
            state.supermanList,
            state.classicsSciFiList,
            state.popeyeList,
            state.bettyList,
            state.serialsList,
            state.watchlistItems,
            state.searchResults,
            state.featuredList,
            completedDownloads
        )
        val sourceList = candidateLists.firstOrNull { list -> list.size > 1 && list.any { it.id == item.id } }
            ?: allCatalogItemsFromState(state).ifEmpty { completedDownloads }

        val idx = sourceList.indexOfFirst { it.id == item.id }
        val rotated = if (idx >= 0) {
            sourceList.drop(idx) + sourceList.take(idx)
        } else {
            listOf(item) + sourceList
        }
        val pendingNext = state.pendingUpNextItems.filter { it.id != item.id }
        return (listOf(item) + pendingNext + rotated.drop(1))
            .distinctBy { it.id }
            .take(25)
    }

    private fun resolveUpNextFor(item: CartoonItem): CartoonItem? {
        return buildContextualQueueFor(item).getOrNull(1)
    }

    fun playItem(item: CartoonItem) {
        val queue = buildContextualQueueFor(item)
        _uiState.update { it.copy(pendingUpNextItems = emptyList()) }
        startPlayback(
            item = item,
            upNext = queue.getOrNull(1),
            liveChannel = null,
            liveOffsetMs = 0L,
            queue = queue,
            queueIndex = 0,
            queueLabel = item.category.ifBlank { null }
        )
    }

    fun tuneLiveChannel(channel: LiveTvChannel) {
        val program = LiveTvChannelEngine.getCurrentProgram(channel) ?: return
        val appContext = getApplication<Application>()
        val idx = channel.playlist.indexOfFirst { it.id == program.currentItem.id }
        val liveQueue = if (idx >= 0) {
            channel.playlist.drop(idx) + channel.playlist.take(idx)
        } else {
            listOf(program.currentItem) + channel.playlist.filter { it.id != program.currentItem.id }
        }
        startPlayback(
            item = program.currentItem,
            upNext = program.upNextItem,
            liveChannel = channel,
            liveOffsetMs = program.offsetMs,
            queue = liveQueue.distinctBy { it.id }.take(20),
            queueIndex = 0,
            queueLabel = appContext.getString(channel.nameRes)
        )
    }

    fun surfLiveChannel(delta: Int) {
        val channels = _uiState.value.liveChannels
        if (channels.isEmpty()) return
        val currentId = _uiState.value.activeLiveChannel?.id
        val currentIdx = channels.indexOfFirst { it.id == currentId }.takeIf { it >= 0 } ?: 0
        val nextIdx = Math.floorMod(currentIdx + delta, channels.size)
        tuneLiveChannel(channels[nextIdx])
    }

    private fun startPlayback(
        item: CartoonItem,
        upNext: CartoonItem?,
        liveChannel: LiveTvChannel?,
        liveOffsetMs: Long,
        queue: List<CartoonItem> = listOfNotNull(item, upNext).distinctBy { it.id },
        queueIndex: Int = 0,
        queueLabel: String? = null,
        preferOffline: Boolean = true
    ) {
        val freshKids = userPreferences.loadKidsSafeSettings()
        if (freshKids.isDailyLimitReached) {
            _uiState.update {
                it.copy(
                    kidsSafeSettings = freshKids,
                    showBedtimeLockDialog = true
                )
            }
            return
        }
        val safeQueue = queue.ifEmpty { listOf(item) }
        val safeIndex = queueIndex.coerceIn(0, safeQueue.lastIndex)
        val resolvedUpNext = safeQueue.getOrNull(safeIndex + 1) ?: upNext
        streamResolveJob?.cancel()
        _uiState.update {
            it.copy(
                kidsSafeSettings = freshKids,
                playingItem = item,
                upNextItem = resolvedUpNext,
                playbackQueue = safeQueue,
                playbackQueueIndex = safeIndex,
                playbackQueueLabel = queueLabel,
                activeLiveChannel = liveChannel,
                liveStartOffsetMs = liveOffsetMs,
                selectedDetailItem = null,
                selectedSeries = null,
                selectedSeriesEpisodes = emptyList(),
                selectedPlaylistId = null,
                playlistPickerItem = null,
                showCreatePlaylistDialog = false,
                activeSuggestion = null,
                isResolvingStream = true,
                resolvedStreamUrl = null,
                resolvedSubtitleUrl = null,
                candidateStreamUrls = emptyList(),
                activeStreamIndex = 0,
                streamError = null
            )
        }

        val expectedItemId = item.id
        val expectedChannelId = liveChannel?.id
        streamResolveJob = viewModelScope.launch {
            if (liveChannel == null) {
                try {
                    repository.recordRecentlyWatched(item)
                } catch (_: Exception) {}
            }

            // Offline-first resolution: local downloaded file plays immediately with zero network
            val candidates = repository.resolveAllStreamUrls(item, preferOffline = preferOffline)
            val primaryUrl = candidates.firstOrNull() ?: item.getResolvedStreamUrl()
            val subtitleUrl = if (primaryUrl.startsWith("file://")) null else repository.getSubtitleUrl(item.id)

            _uiState.update { currentState ->
                if (currentState.playingItem?.id == expectedItemId &&
                    currentState.activeLiveChannel?.id == expectedChannelId
                ) {
                    currentState.copy(
                        candidateStreamUrls = candidates,
                        resolvedStreamUrl = primaryUrl,
                        resolvedSubtitleUrl = subtitleUrl,
                        isResolvingStream = false
                    )
                } else {
                    currentState
                }
            }
        }
    }

    // Interactive Up Next Queue Controls
    fun jumpToQueueIndex(index: Int) {
        val state = _uiState.value
        if (state.activeLiveChannel != null) return
        if (index !in state.playbackQueue.indices) return
        val target = state.playbackQueue[index]
        startPlayback(
            item = target,
            upNext = state.playbackQueue.getOrNull(index + 1),
            liveChannel = null,
            liveOffsetMs = 0L,
            queue = state.playbackQueue,
            queueIndex = index,
            queueLabel = state.playbackQueueLabel
        )
    }

    fun queuePlayNext(item: CartoonItem) {
        val appContext = getApplication<Application>()
        val state = _uiState.value
        if (state.playingItem != null && state.activeLiveChannel == null && state.playbackQueue.isNotEmpty()) {
            val currentIdx = state.playbackQueueIndex.coerceIn(0, state.playbackQueue.lastIndex)
            val head = state.playbackQueue.take(currentIdx + 1)
            val tail = state.playbackQueue.drop(currentIdx + 1).filterNot { it.id == item.id }
            val updatedQueue = head + item + tail
            _uiState.update {
                it.copy(
                    playbackQueue = updatedQueue,
                    upNextItem = updatedQueue.getOrNull(currentIdx + 1)
                )
            }
        } else {
            _uiState.update { current ->
                val updatedPending = (listOf(item) + current.pendingUpNextItems.filterNot { it.id == item.id }).take(15)
                current.copy(pendingUpNextItems = updatedPending)
            }
        }
        Toast.makeText(
            appContext,
            appContext.getString(R.string.queue_added_next_toast, item.title),
            Toast.LENGTH_SHORT
        ).show()
    }

    fun removeFromQueue(index: Int) {
        val state = _uiState.value
        if (state.activeLiveChannel != null) return
        if (index !in state.playbackQueue.indices || index == state.playbackQueueIndex) return
        val mutable = state.playbackQueue.toMutableList()
        mutable.removeAt(index)
        val newIndex = if (index < state.playbackQueueIndex) {
            (state.playbackQueueIndex - 1).coerceAtLeast(0)
        } else {
            state.playbackQueueIndex.coerceIn(0, (mutable.size - 1).coerceAtLeast(0))
        }
        _uiState.update {
            it.copy(
                playbackQueue = mutable,
                playbackQueueIndex = newIndex,
                upNextItem = mutable.getOrNull(newIndex + 1)
            )
        }
    }

    fun moveQueueItem(fromIndex: Int, toIndex: Int) {
        val state = _uiState.value
        if (state.activeLiveChannel != null) return
        val currentIdx = state.playbackQueueIndex
        if (fromIndex <= currentIdx || toIndex <= currentIdx) return
        if (fromIndex !in state.playbackQueue.indices || toIndex !in state.playbackQueue.indices) return
        if (fromIndex == toIndex) return
        val mutable = state.playbackQueue.toMutableList()
        val moved = mutable.removeAt(fromIndex)
        mutable.add(toIndex, moved)
        _uiState.update {
            it.copy(
                playbackQueue = mutable,
                upNextItem = mutable.getOrNull(currentIdx + 1)
            )
        }
    }

    fun playRandomShuffle() {
        val state = _uiState.value
        val allPool = (allCatalogItemsFromState(state) + state.watchlistItems).distinctBy { it.id }
        if (allPool.isEmpty()) return
        val currentId = state.playingItem?.id ?: state.heroItem?.id
        val candidates = allPool.filter { it.id != currentId }.ifEmpty { allPool }
        val shuffled = candidates.shuffled().take(25)
        startPlayback(
            item = shuffled.first(),
            upNext = shuffled.getOrNull(1),
            liveChannel = null,
            liveOffsetMs = 0L,
            queue = shuffled,
            queueIndex = 0,
            queueLabel = getApplication<Application>().getString(R.string.shuffle)
        )
    }

    fun clearRecentlyWatched() {
        viewModelScope.launch {
            repository.clearRecentlyWatched()
            AndroidTvWatchNextHelper.clearAllWatchNext(getApplication<Application>())
        }
    }

    fun removeRecentlyWatched(id: String) {
        viewModelScope.launch {
            repository.removeRecentlyWatched(id)
            AndroidTvWatchNextHelper.removeFromWatchNext(getApplication<Application>(), id)
        }
    }

    fun retryStreamWithAlternative() {
        val state = _uiState.value
        val candidates = state.candidateStreamUrls
        if (candidates.size > 1) {
            val nextIndex = (state.activeStreamIndex + 1) % candidates.size
            _uiState.update {
                it.copy(
                    activeStreamIndex = nextIndex,
                    resolvedStreamUrl = candidates[nextIndex],
                    streamError = null,
                    isResolvingStream = false
                )
            }
        } else {
            val liveChannel = state.activeLiveChannel
            val item = state.playingItem ?: return
            val currentUrl = state.resolvedStreamUrl
            val wasLocal = currentUrl?.startsWith("file://", ignoreCase = true) == true ||
                currentUrl?.startsWith("content://", ignoreCase = true) == true
            startPlayback(
                item = item,
                upNext = state.upNextItem,
                liveChannel = liveChannel,
                liveOffsetMs = state.liveStartOffsetMs,
                queue = state.playbackQueue.ifEmpty { listOf(item) },
                queueIndex = state.playbackQueueIndex,
                queueLabel = state.playbackQueueLabel,
                preferOffline = !wasLocal
            )
        }
    }

    fun closePlayer(suppressPrompts: Boolean = false) {
        streamResolveJob?.cancel()
        val previousPlaying = _uiState.value.playingItem
        if (previousPlaying != null) {
            sleepTimerJob?.cancel()
            sleepTimerJob = null
        }
        _uiState.update {
            it.copy(
                playingItem = null,
                upNextItem = null,
                playbackQueue = emptyList(),
                playbackQueueIndex = 0,
                playbackQueueLabel = null,
                activeLiveChannel = null,
                liveStartOffsetMs = 0L,
                resolvedStreamUrl = null,
                resolvedSubtitleUrl = null,
                candidateStreamUrls = emptyList(),
                isResolvingStream = false,
                streamError = null,
                sleepTimerMode = if (previousPlaying != null) SleepTimerMode.OFF else it.sleepTimerMode,
                sleepTimerRemainingMs = if (previousPlaying != null) 0L else it.sleepTimerRemainingMs
            )
        }

        if (previousPlaying != null && !suppressPrompts && !_uiState.value.kidsSafeSettings.isEnabled) {
            engagementManager.recordShortCompleted()
            donationManager.recordSuccessfulOperation()
            updateSupporterAndBannerState()

            if (donationManager.shouldTriggerAutoPrompt()) {
                _uiState.update { it.copy(showDonationDialog = true) }
            } else {
                viewModelScope.launch {
                    delay(800)
                    checkSuggestions()
                }
            }
        }
    }

    fun playNext() {
        val state = _uiState.value
        val current = state.playingItem ?: return
        val liveChannel = state.activeLiveChannel
        if (liveChannel != null) {
            val nextInChannel = state.upNextItem
                ?: LiveTvChannelEngine.getNextItemInChannel(liveChannel, current.id)
                ?: return
            val afterNext = LiveTvChannelEngine.getNextItemInChannel(liveChannel, nextInChannel.id)
            val idx = liveChannel.playlist.indexOfFirst { it.id == nextInChannel.id }
            val rotated = if (idx >= 0) {
                liveChannel.playlist.drop(idx) + liveChannel.playlist.take(idx)
            } else {
                listOf(nextInChannel) + liveChannel.playlist.filter { it.id != nextInChannel.id }
            }
            startPlayback(
                item = nextInChannel,
                upNext = afterNext,
                liveChannel = liveChannel,
                liveOffsetMs = 0L,
                queue = rotated.distinctBy { it.id }.take(20),
                queueIndex = 0,
                queueLabel = state.playbackQueueLabel
            )
            return
        }
        val nextQueueIdx = state.playbackQueueIndex + 1
        if (nextQueueIdx in state.playbackQueue.indices) {
            val nextQueued = state.playbackQueue[nextQueueIdx]
            startPlayback(
                item = nextQueued,
                upNext = state.playbackQueue.getOrNull(nextQueueIdx + 1),
                liveChannel = null,
                liveOffsetMs = 0L,
                queue = state.playbackQueue,
                queueIndex = nextQueueIdx,
                queueLabel = state.playbackQueueLabel
            )
            return
        }
        val nextItem = state.upNextItem ?: resolveUpNextFor(current)
        if (nextItem != null) {
            playItem(nextItem)
        }
    }

    fun skipUpNextAndPlayAfter() {
        val state = _uiState.value
        val skipIdx = state.playbackQueueIndex + 2
        if (skipIdx in state.playbackQueue.indices && state.activeLiveChannel == null) {
            val target = state.playbackQueue[skipIdx]
            startPlayback(
                item = target,
                upNext = state.playbackQueue.getOrNull(skipIdx + 1),
                liveChannel = null,
                liveOffsetMs = 0L,
                queue = state.playbackQueue,
                queueIndex = skipIdx,
                queueLabel = state.playbackQueueLabel
            )
        } else {
            playNext()
        }
    }

    fun setFilmEffect(effect: FilmEffect) {
        _uiState.update { it.copy(filmEffect = effect) }
    }

    fun setAspectMode(mode: AspectMode) {
        _uiState.update { it.copy(aspectMode = mode) }
    }

    // Settings Hub & Living-Room Preferences
    fun requestOpenSettings() {
        val kids = userPreferences.loadKidsSafeSettings()
        if (kids.isEnabled && kids.hasPinSet) {
            _uiState.update { it.copy(kidsSafeSettings = kids, activePinPurpose = PinDialogPurpose.OPEN_SETTINGS) }
        } else {
            _uiState.update { it.copy(kidsSafeSettings = kids, showSettingsDialog = true) }
        }
    }

    fun openSettingsDialog() {
        _uiState.update { it.copy(showSettingsDialog = true) }
    }

    fun closeSettingsDialog() {
        _uiState.update { it.copy(showSettingsDialog = false) }
    }

    // Kids Safe Mode, Bedtime PIN Lock & Daily Watch Limit
    fun requestToggleKidsMode() {
        val kids = userPreferences.loadKidsSafeSettings()
        val appContext = getApplication<Application>()
        if (kids.isEnabled) {
            if (kids.hasPinSet) {
                _uiState.update { it.copy(activePinPurpose = PinDialogPurpose.DISABLE_KIDS_MODE) }
            } else {
                userPreferences.setKidsModeEnabled(false)
                _uiState.update {
                    it.copy(
                        kidsSafeSettings = userPreferences.loadKidsSafeSettings(),
                        showBedtimeLockDialog = false
                    )
                }
                updateSupporterAndBannerState()
                Toast.makeText(appContext, appContext.getString(R.string.kids_mode_disabled_toast), Toast.LENGTH_SHORT).show()
            }
        } else {
            if (!kids.hasPinSet) {
                enableKidsModeAfterPinSetup = true
                _uiState.update { it.copy(activePinPurpose = PinDialogPurpose.SETUP_PIN) }
            } else {
                userPreferences.setKidsModeEnabled(true)
                val updated = userPreferences.loadKidsSafeSettings()
                _uiState.update {
                    it.copy(
                        kidsSafeSettings = updated,
                        showHomeDonationBanner = false,
                        showDonationDialog = false,
                        activeSuggestion = null
                    )
                }
                Toast.makeText(appContext, appContext.getString(R.string.kids_mode_enabled_toast), Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun requestSetOrChangePin() {
        val kids = userPreferences.loadKidsSafeSettings()
        enableKidsModeAfterPinSetup = false
        _uiState.update {
            it.copy(
                activePinPurpose = if (kids.hasPinSet) PinDialogPurpose.CHANGE_PIN_OLD else PinDialogPurpose.SETUP_PIN
            )
        }
    }

    fun requestResetDailyWatchTime() {
        val kids = userPreferences.loadKidsSafeSettings()
        if (kids.isEnabled && kids.hasPinSet) {
            _uiState.update { it.copy(activePinPurpose = PinDialogPurpose.RESET_WATCH_TIME) }
        } else {
            val reset = userPreferences.resetDailyWatchTime()
            _uiState.update { it.copy(kidsSafeSettings = reset, showBedtimeLockDialog = false) }
            Toast.makeText(
                getApplication(),
                getApplication<Application>().getString(R.string.kids_watch_time_reset_toast),
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    fun requestParentUnlockFromBedtime() {
        val kids = userPreferences.loadKidsSafeSettings()
        if (kids.hasPinSet) {
            _uiState.update { it.copy(activePinPurpose = PinDialogPurpose.UNLOCK_BEDTIME) }
        } else {
            grantBedtimeBonusMinutes()
        }
    }

    fun grantBedtimeBonusMinutes(minutes: Int = 15) {
        val updated = userPreferences.grantBonusMinutes(minutes)
        _uiState.update {
            it.copy(
                kidsSafeSettings = updated,
                showBedtimeLockDialog = false
            )
        }
        Toast.makeText(
            getApplication(),
            getApplication<Application>().getString(R.string.bedtime_bonus_granted_toast, minutes),
            Toast.LENGTH_SHORT
        ).show()
    }

    fun setDailyWatchLimit(minutes: Int) {
        userPreferences.setDailyWatchLimitMinutes(minutes)
        val updated = userPreferences.loadKidsSafeSettings()
        val limitHitNow = updated.isDailyLimitReached
        _uiState.update {
            it.copy(
                kidsSafeSettings = updated,
                showBedtimeLockDialog = if (limitHitNow) true else it.showBedtimeLockDialog
            )
        }
        if (limitHitNow && _uiState.value.playingItem != null) {
            closePlayer(suppressPrompts = true)
        }
    }

    fun recordPlaybackTimeTick(deltaMs: Long) {
        if (deltaMs <= 0L || !_uiState.value.kidsSafeSettings.isEnabled) return
        val updated = userPreferences.addWatchedTimeMs(deltaMs)
        _uiState.update { it.copy(kidsSafeSettings = updated) }
        if (updated.isDailyLimitReached) {
            if (_uiState.value.playingItem != null) {
                closePlayer(suppressPrompts = true)
            }
            _uiState.update { it.copy(showBedtimeLockDialog = true) }
        }
    }

    fun onPinEntered(pin: String): Boolean {
        val purpose = _uiState.value.activePinPurpose ?: return false
        val appContext = getApplication<Application>()
        return when (purpose) {
            PinDialogPurpose.SETUP_PIN, PinDialogPurpose.CHANGE_PIN_NEW -> {
                if (pin.length != 4 || !pin.all { it.isDigit() }) return false
                userPreferences.setParentalPin(pin)
                if (enableKidsModeAfterPinSetup) {
                    userPreferences.setKidsModeEnabled(true)
                    enableKidsModeAfterPinSetup = false
                }
                val updated = userPreferences.loadKidsSafeSettings()
                _uiState.update {
                    it.copy(
                        kidsSafeSettings = updated,
                        activePinPurpose = null,
                        showHomeDonationBanner = if (updated.isEnabled) false else it.showHomeDonationBanner,
                        showDonationDialog = if (updated.isEnabled) false else it.showDonationDialog,
                        activeSuggestion = if (updated.isEnabled) null else it.activeSuggestion
                    )
                }
                Toast.makeText(appContext, appContext.getString(R.string.kids_pin_saved_toast), Toast.LENGTH_SHORT).show()
                true
            }
            PinDialogPurpose.CHANGE_PIN_OLD -> {
                if (!userPreferences.verifyParentalPin(pin)) return false
                _uiState.update { it.copy(activePinPurpose = PinDialogPurpose.CHANGE_PIN_NEW) }
                true
            }
            PinDialogPurpose.ENABLE_KIDS_MODE -> {
                if (!userPreferences.verifyParentalPin(pin)) return false
                userPreferences.setKidsModeEnabled(true)
                val updated = userPreferences.loadKidsSafeSettings()
                _uiState.update {
                    it.copy(
                        kidsSafeSettings = updated,
                        activePinPurpose = null,
                        showHomeDonationBanner = false,
                        showDonationDialog = false,
                        activeSuggestion = null
                    )
                }
                Toast.makeText(appContext, appContext.getString(R.string.kids_mode_enabled_toast), Toast.LENGTH_SHORT).show()
                true
            }
            PinDialogPurpose.DISABLE_KIDS_MODE -> {
                if (!userPreferences.verifyParentalPin(pin)) return false
                userPreferences.setKidsModeEnabled(false)
                val updated = userPreferences.loadKidsSafeSettings()
                _uiState.update {
                    it.copy(
                        kidsSafeSettings = updated,
                        activePinPurpose = null,
                        showBedtimeLockDialog = false
                    )
                }
                updateSupporterAndBannerState()
                Toast.makeText(appContext, appContext.getString(R.string.kids_mode_disabled_toast), Toast.LENGTH_SHORT).show()
                true
            }
            PinDialogPurpose.OPEN_SETTINGS -> {
                if (!userPreferences.verifyParentalPin(pin)) return false
                _uiState.update {
                    it.copy(
                        activePinPurpose = null,
                        showSettingsDialog = true
                    )
                }
                true
            }
            PinDialogPurpose.UNLOCK_BEDTIME -> {
                if (!userPreferences.verifyParentalPin(pin)) return false
                _uiState.update { it.copy(activePinPurpose = null) }
                grantBedtimeBonusMinutes(15)
                true
            }
            PinDialogPurpose.RESET_WATCH_TIME -> {
                if (!userPreferences.verifyParentalPin(pin)) return false
                val reset = userPreferences.resetDailyWatchTime()
                _uiState.update {
                    it.copy(
                        kidsSafeSettings = reset,
                        activePinPurpose = null,
                        showBedtimeLockDialog = false
                    )
                }
                Toast.makeText(appContext, appContext.getString(R.string.kids_watch_time_reset_toast), Toast.LENGTH_SHORT).show()
                true
            }
        }
    }

    fun dismissPinDialog() {
        enableKidsModeAfterPinSetup = false
        _uiState.update { it.copy(activePinPurpose = null) }
    }

    fun dismissBedtimeLockDialog() {
        _uiState.update { it.copy(showBedtimeLockDialog = false) }
    }

    fun setDefaultFilmEffect(effect: FilmEffect) {
        userPreferences.setDefaultFilmEffect(effect)
        _uiState.update { it.copy(filmEffect = effect) }
    }

    fun setDefaultAspectMode(mode: AspectMode) {
        userPreferences.setDefaultAspectMode(mode)
        _uiState.update { it.copy(aspectMode = mode) }
    }

    fun setAutoPlayMarathon(enabled: Boolean) {
        userPreferences.setAutoPlayMarathon(enabled)
        _uiState.update { it.copy(autoPlayMarathon = enabled) }
    }

    fun setDefaultCaptionsEnabled(enabled: Boolean) {
        userPreferences.setDefaultCaptionsEnabled(enabled)
        _uiState.update { it.copy(defaultCaptionsEnabled = enabled) }
    }

    fun setPlaybackSpeed(speed: PlaybackSpeedOption) {
        userPreferences.setPlaybackSpeed(speed)
        _uiState.update { it.copy(playbackSpeed = speed) }
    }

    fun setSubtitleSize(size: SubtitleSizeOption) {
        userPreferences.setSubtitleSize(size)
        _uiState.update { it.copy(subtitleSize = size) }
    }

    fun setSubtitleStyle(style: SubtitleStyleOption) {
        userPreferences.setSubtitleStyle(style)
        _uiState.update { it.copy(subtitleStyle = style) }
    }

    fun setWifiOnlyDownloads(enabled: Boolean) {
        userPreferences.setWifiOnlyDownloads(enabled)
        _uiState.update { it.copy(wifiOnlyDownloads = enabled) }
    }

    fun setDownloadStorageCapMb(capMb: Int) {
        userPreferences.setDownloadStorageCapMb(capMb)
        _uiState.update { it.copy(downloadStorageCapMb = capMb) }
    }

    fun submitSearchHistory(query: String) {
        val updated = userPreferences.addRecentSearch(query)
        _uiState.update { it.copy(recentSearches = updated) }
    }

    fun removeSearchHistory(query: String) {
        val updated = userPreferences.removeRecentSearch(query)
        _uiState.update { it.copy(recentSearches = updated) }
    }

    fun clearSearchHistory() {
        userPreferences.clearRecentSearches()
        _uiState.update { it.copy(recentSearches = emptyList()) }
    }

    fun setSearchSortOption(option: SearchSortOption) {
        _uiState.update { it.copy(searchSortOption = option) }
    }

    fun setSearchDecadeFilter(decade: String) {
        _uiState.update { it.copy(searchDecadeFilter = decade) }
    }

    fun setSearchStudioFilter(studio: String) {
        _uiState.update { it.copy(searchStudioFilter = studio) }
    }

    /**
     * Serializes custom playlists, favorites, favorite series, and non-sensitive preferences
     * to a local JSON string ready for SAF export (never includes parental PIN hash).
     */
    fun exportLibraryBackupJson(): String {
        val state = _uiState.value
        val currentPrefs = userPreferences.loadPreferences()
        return LibraryBackupManager.exportToJson(
            playlists = state.customPlaylists,
            watchlist = state.watchlistItems,
            favoriteSeries = state.favoriteSeries,
            preferences = currentPrefs,
            dailyLimitMinutes = state.kidsSafeSettings.dailyLimitMinutes
        )
    }

    /**
     * Parses and restores a JSON backup into local Room storage and SharedPreferences.
     */
    fun importLibraryBackupJson(rawJson: String) {
        val appContext = getApplication<Application>()
        viewModelScope.launch {
            try {
                val summary = LibraryBackupManager.importFromJson(
                    rawJson = rawJson,
                    repository = repository,
                    userPreferences = userPreferences
                )
                val reloadedPrefs = userPreferences.loadPreferences()
                val reloadedKids = userPreferences.loadKidsSafeSettings()
                _uiState.update {
                    it.copy(
                        filmEffect = reloadedPrefs.defaultFilmEffect,
                        aspectMode = reloadedPrefs.defaultAspectMode,
                        autoPlayMarathon = reloadedPrefs.autoPlayMarathon,
                        defaultCaptionsEnabled = reloadedPrefs.defaultCaptionsEnabled,
                        wifiOnlyDownloads = reloadedPrefs.wifiOnlyDownloads,
                        downloadStorageCapMb = reloadedPrefs.downloadStorageCapMb,
                        playbackSpeed = reloadedPrefs.playbackSpeed,
                        subtitleSize = reloadedPrefs.subtitleSize,
                        subtitleStyle = reloadedPrefs.subtitleStyle,
                        kidsSafeSettings = reloadedKids
                    )
                }
                Toast.makeText(
                    appContext,
                    appContext.getString(
                        R.string.backup_import_success_toast,
                        summary.playlistsImported,
                        summary.favoritesImported,
                        summary.seriesImported
                    ),
                    Toast.LENGTH_LONG
                ).show()
            } catch (_: Exception) {
                Toast.makeText(
                    appContext,
                    appContext.getString(R.string.backup_import_error_toast),
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    fun showBackupExportSuccessToast() {
        val appContext = getApplication<Application>()
        Toast.makeText(
            appContext,
            appContext.getString(R.string.backup_export_success_toast),
            Toast.LENGTH_SHORT
        ).show()
    }

    fun showBackupExportErrorToast() {
        val appContext = getApplication<Application>()
        Toast.makeText(
            appContext,
            appContext.getString(R.string.backup_export_error_toast),
            Toast.LENGTH_SHORT
        ).show()
    }

    fun clearCatalogCacheAndRefresh() {
        val appContext = getApplication<Application>()
        repository.clearCatalogCache()
        _uiState.update {
            it.copy(
                sectionPages = emptyMap(),
                loadingMoreSections = emptySet(),
                exhaustedSections = emptySet(),
                decadeFilter = "ALL",
                studioFilter = "ALL"
            )
        }
        Toast.makeText(
            appContext,
            appContext.getString(R.string.settings_cache_cleared_toast),
            Toast.LENGTH_SHORT
        ).show()
        loadInitialCatalog()
    }

    fun clearAllOfflineDownloads() {
        val appContext = getApplication<Application>()
        viewModelScope.launch {
            downloadHelper.clearAllDownloads()
            Toast.makeText(
                appContext,
                appContext.getString(R.string.settings_downloads_cleared_toast),
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    fun clearRecentlyWatchedWithFeedback() {
        val appContext = getApplication<Application>()
        viewModelScope.launch {
            repository.clearRecentlyWatched()
            AndroidTvWatchNextHelper.clearAllWatchNext(appContext)
            Toast.makeText(
                appContext,
                appContext.getString(R.string.settings_history_cleared_toast),
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    // Bedtime Sleep Timer
    fun setSleepTimer(mode: SleepTimerMode) {
        val appContext = getApplication<Application>()
        val wasActive = _uiState.value.sleepTimerMode != SleepTimerMode.OFF
        sleepTimerJob?.cancel()
        sleepTimerJob = null

        when {
            mode == SleepTimerMode.OFF -> {
                _uiState.update {
                    it.copy(sleepTimerMode = SleepTimerMode.OFF, sleepTimerRemainingMs = 0L)
                }
                if (wasActive) {
                    Toast.makeText(
                        appContext,
                        appContext.getString(R.string.sleep_timer_cancelled_toast),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
            mode == SleepTimerMode.END_OF_SHORT -> {
                _uiState.update {
                    it.copy(sleepTimerMode = SleepTimerMode.END_OF_SHORT, sleepTimerRemainingMs = 0L)
                }
                Toast.makeText(
                    appContext,
                    appContext.getString(R.string.sleep_timer_set_toast, mode.formatLabel(appContext)),
                    Toast.LENGTH_SHORT
                ).show()
            }
            else -> {
                val totalMs = mode.durationMinutes * 60_000L
                _uiState.update {
                    it.copy(sleepTimerMode = mode, sleepTimerRemainingMs = totalMs)
                }
                Toast.makeText(
                    appContext,
                    appContext.getString(R.string.sleep_timer_set_toast, mode.formatLabel(appContext)),
                    Toast.LENGTH_SHORT
                ).show()
                sleepTimerJob = viewModelScope.launch {
                    var remaining = totalMs
                    while (remaining > 0L) {
                        delay(1000L)
                        remaining = (remaining - 1000L).coerceAtLeast(0L)
                        _uiState.update { state ->
                            if (state.sleepTimerMode == mode) {
                                state.copy(sleepTimerRemainingMs = remaining)
                            } else {
                                state
                            }
                        }
                    }
                    onSleepTimerExpired()
                }
            }
        }
    }

    fun onSleepTimerExpired() {
        val appContext = getApplication<Application>()
        sleepTimerJob?.cancel()
        sleepTimerJob = null
        val hadActiveTimerOrPlayback =
            _uiState.value.sleepTimerMode != SleepTimerMode.OFF || _uiState.value.playingItem != null
        _uiState.update {
            it.copy(
                sleepTimerMode = SleepTimerMode.OFF,
                sleepTimerRemainingMs = 0L
            )
        }
        if (_uiState.value.playingItem != null) {
            closePlayer(suppressPrompts = true)
        }
        if (hadActiveTimerOrPlayback) {
            Toast.makeText(
                appContext,
                appContext.getString(R.string.sleep_timer_ended_toast),
                Toast.LENGTH_LONG
            ).show()
        }
    }

    fun onSearchQueryChanged(query: String) {
        val fallback = LiveTvChannelEngine.detectCopyrightedFranchiseQuery(query)
        _uiState.update {
            it.copy(
                searchQuery = query,
                searchFallbackSuggestion = fallback
            )
        }
        searchJob?.cancel()

        if (query.trim().isEmpty()) {
            _uiState.update {
                it.copy(
                    searchResults = emptyList(),
                    searchFallbackSuggestion = null,
                    isSearching = false
                )
            }
            return
        }

        searchJob = viewModelScope.launch {
            delay(360)
            _uiState.update { it.copy(isSearching = true) }
            val trimmed = query.trim()
            val state = _uiState.value
            val localMatches = (state.featuredList +
                state.supermanList +
                state.classicsSciFiList +
                state.popeyeList +
                state.bettyList +
                state.serialsList)
                .distinctBy { it.id }
                .filter {
                    it.title.contains(trimmed, ignoreCase = true) ||
                        it.creator.contains(trimmed, ignoreCase = true) ||
                        it.category.contains(trimmed, ignoreCase = true) ||
                        it.description.contains(trimmed, ignoreCase = true)
                }
            val archiveQuery = if (trimmed.contains(":")) {
                trimmed
            } else {
                "title:($trimmed) AND mediatype:(movies) AND (collection:(animationandcartoons) OR collection:(classic_cartoons) OR collection:(classic_tv) OR collection:(feature_films) OR subject:(cartoon) OR subject:(animation))"
            }
            val remoteResults = repository.searchCartoons(archiveQuery)
            val combinedResults = (localMatches + remoteResults).distinctBy { it.id }
            _uiState.update {
                it.copy(
                    searchResults = combinedResults,
                    isSearching = false
                )
            }
        }
    }

    // Engagement suggestion methods
    fun checkSuggestions() {
        val state = _uiState.value
        if (state.activeSuggestion == null &&
            !state.kidsSafeSettings.isEnabled &&
            state.playingItem == null &&
            !state.isSplashVisible &&
            !state.showWelcomeGuide &&
            state.selectedDetailItem == null &&
            state.selectedSeries == null &&
            !state.showSettingsDialog &&
            !state.showCreatePlaylistDialog &&
            !state.showBedtimeLockDialog &&
            state.activePinPurpose == null &&
            state.selectedPlaylistId == null &&
            state.playlistPickerItem == null
        ) {
            val suggestion = engagementManager.evaluatePendingSuggestion(isCurrentlyPlaying = false)
            if (suggestion != null) {
                _uiState.update { it.copy(activeSuggestion = suggestion) }
            }
        }
    }

    fun onSuggestionPrimary() {
        val current = _uiState.value.activeSuggestion ?: return
        engagementManager.onSuggestionActionTaken(current.type, isPositiveAction = true)
        _uiState.update { it.copy(activeSuggestion = null) }
    }

    fun onSuggestionSecondary() {
        val current = _uiState.value.activeSuggestion ?: return
        engagementManager.onSuggestionActionTaken(current.type, isPositiveAction = false)
        _uiState.update { it.copy(activeSuggestion = null) }
    }

    fun onSuggestionNever() {
        val current = _uiState.value.activeSuggestion ?: return
        engagementManager.dismissForever(current.type)
        _uiState.update { it.copy(activeSuggestion = null) }
    }

    fun dismissSuggestion() {
        val current = _uiState.value.activeSuggestion
        engagementManager.recordDismissed(current?.type)
        _uiState.update { it.copy(activeSuggestion = null) }
    }

    // Donation methods
    fun updateSupporterAndBannerState() {
        _uiState.update {
            it.copy(
                isSupporter = donationManager.isSupporter,
                supporterTier = donationManager.supporterTier,
                showHomeDonationBanner = if (it.kidsSafeSettings.isEnabled) false else donationManager.shouldShowHomeBanner()
            )
        }
    }

    fun openDonationDialog() {
        _uiState.update { it.copy(showDonationDialog = true) }
    }

    fun closeDonationDialog() {
        _uiState.update { it.copy(showDonationDialog = false) }
        donationManager.dismissAutoPrompt()
        updateSupporterAndBannerState()
    }

    fun dismissHomeDonationBanner() {
        donationManager.dismissHomeBanner()
        _uiState.update { it.copy(showHomeDonationBanner = false) }
    }

    fun onSupporterStatusUpdated(tier: String) {
        donationManager.markAsSupporter(tier)
        updateSupporterAndBannerState()
    }

    fun downloadCartoon(item: CartoonItem) {
        val wifiOnly = _uiState.value.wifiOnlyDownloads
        val storageCapMb = _uiState.value.downloadStorageCapMb
        viewModelScope.launch {
            val candidates = repository.resolveAllStreamUrls(item, preferOffline = false)
            val resolvedUrl = candidates.firstOrNull() ?: item.getResolvedStreamUrl()
            downloadHelper.downloadCartoon(
                cartoon = item,
                streamUrl = resolvedUrl,
                wifiOnly = wifiOnly,
                storageCapMb = storageCapMb
            )
        }
    }

    fun copyStreamUrl(item: CartoonItem) {
        val appContext = getApplication<Application>()
        viewModelScope.launch {
            val candidates = repository.resolveAllStreamUrls(item, preferOffline = false)
            val resolvedUrl = candidates.firstOrNull() ?: item.getResolvedStreamUrl()
            try {
                val clip = appContext.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                clip.setPrimaryClip(ClipData.newPlainText(appContext.getString(R.string.stream_url_label), resolvedUrl))
                Toast.makeText(appContext, appContext.getString(R.string.mp4_link_copied_toast), Toast.LENGTH_SHORT).show()
            } catch (_: Exception) {}
        }
    }
}
