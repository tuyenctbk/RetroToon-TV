package com.example.ui.home

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.Image
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Anchor
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DownloadDone
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.OfflinePin
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.example.R
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Public
import com.example.data.live.LiveTvChannel
import com.example.data.live.PublicDomainSuggestion
import com.example.data.local.CustomPlaylistWithItems
import com.example.data.local.DownloadedCartoonEntity
import com.example.data.model.CartoonItem
import com.example.data.settings.SearchSortOption
import com.example.data.model.CartoonSeries
import com.example.data.repository.CartoonRepository
import com.example.data.settings.KidsSafeSettings
import com.example.data.settings.SleepTimerMode
import com.example.ui.UiState
import com.example.ui.downloads.DownloadsScreen
import com.example.ui.family.KidsModeHeaderBadge
import com.example.ui.favorites.CartoonSeriesCard
import com.example.ui.favorites.MyFavoritesScreen
import com.example.ui.live.LiveTvGuideScreen
import com.example.ui.playlists.CustomPlaylistsSection
import com.example.ui.playlists.SmartPlaylistsSection
import com.example.ui.theme.CinemaBlack
import com.example.ui.theme.CinemaBorder
import com.example.ui.theme.CinemaDark
import com.example.ui.theme.CinemaSurface
import com.example.ui.theme.CinemaSurfaceVariant
import com.example.ui.theme.RetroCream
import com.example.ui.theme.RetroGold
import com.example.ui.theme.RetroRuby
import kotlinx.coroutines.delay

@Composable
fun HomeScreen(
    uiState: UiState,
    onTabSelected: (String) -> Unit,
    onCategoryFilterSelected: (String) -> Unit,
    onPlay: (CartoonItem) -> Unit,
    onSelectDetail: (CartoonItem) -> Unit,
    onToggleWatchlist: (CartoonItem) -> Unit,
    onSetHero: (CartoonItem) -> Unit,
    onSearchQueryChanged: (String) -> Unit,
    onTuneLiveChannel: (LiveTvChannel) -> Unit = {},
    onOpenSeries: (CartoonSeries) -> Unit = {},
    onPlaySeriesMarathon: (CartoonSeries) -> Unit = {},
    onToggleFavoriteSeries: (CartoonSeries) -> Unit = {},
    onPlayFavoritesMarathon: () -> Unit = {},
    onClearRecentlyWatched: () -> Unit = {},
    onRemoveRecentlyWatched: (String) -> Unit = {},
    onShufflePlay: () -> Unit = {},
    onOpenDonation: () -> Unit = {},
    onDismissDonationBanner: () -> Unit = {},
    onRetryLoadCatalog: () -> Unit = {},
    onPlayOfflineDownload: (DownloadedCartoonEntity) -> Unit = {},
    onPlayOfflineMarathon: () -> Unit = {},
    onRetryDownload: (DownloadedCartoonEntity) -> Unit = {},
    onCancelDownload: (DownloadedCartoonEntity) -> Unit = {},
    onDeleteDownload: (DownloadedCartoonEntity) -> Unit = {},
    onOpenSettings: () -> Unit = {},
    onDecadeFilterSelected: (String) -> Unit = {},
    onStudioFilterSelected: (String) -> Unit = {},
    onClearDiscoveryFilters: () -> Unit = {},
    onLoadMoreSection: (String) -> Unit = {},
    onOpenPlaylist: (CustomPlaylistWithItems) -> Unit = {},
    onPlayPlaylist: (CustomPlaylistWithItems) -> Unit = {},
    onCreatePlaylist: () -> Unit = {},
    onQuickCreatePresetPlaylist: (String, String) -> Unit = { _, _ -> },
    onSubmitSearchHistory: (String) -> Unit = {},
    onRemoveSearchHistory: (String) -> Unit = {},
    onClearSearchHistory: () -> Unit = {},
    onSearchSortChanged: (SearchSortOption) -> Unit = {},
    onSearchDecadeChanged: (String) -> Unit = {},
    onSearchStudioChanged: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    // TV Remote & Mobile Back navigation: return to Featured Home tab or clear active filters before exiting app
    BackHandler(enabled = uiState.currentTab != "home" || uiState.categoryFilter != "ALL" || uiState.hasActiveDiscoveryFilter) {
        if (uiState.currentTab != "home") {
            onTabSelected("home")
        } else if (uiState.hasActiveDiscoveryFilter) {
            onClearDiscoveryFilters()
        } else if (uiState.categoryFilter != "ALL") {
            onCategoryFilterSelected("ALL")
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(CinemaBlack)
    ) {
        val context = androidx.compose.ui.platform.LocalContext.current
        val isTelevision = remember(context) {
            context.packageManager.hasSystemFeature(android.content.pm.PackageManager.FEATURE_LEANBACK)
        }
        val isWideScreen = maxWidth >= 680.dp || isTelevision

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // Adaptive Header (Clean logo + TV navigation pills on wide screens / quick shortcuts on mobile)
            RetroMarqueeHeader(
                activeTab = uiState.currentTab,
                watchlistCount = uiState.totalFavoritesCount,
                downloadsCount = uiState.completedDownloadsCount,
                isWideScreen = isWideScreen,
                isSupporter = uiState.isSupporter,
                isSleepTimerActive = uiState.sleepTimerMode != SleepTimerMode.OFF,
                kidsSafeSettings = uiState.kidsSafeSettings,
                onTabSelected = onTabSelected,
                onOpenDonation = onOpenDonation,
                onOpenSettings = onOpenSettings
            )

            // Top-Level Instant Search Bar (shown on mobile portrait when not on Search tab; on TV/wide screens the Header Search pill is used to avoid D-Pad keyboard traps)
            AnimatedVisibility(
                visible = !isWideScreen && uiState.currentTab != "search",
                enter = fadeIn(tween(220)),
                exit = fadeOut(tween(180))
            ) {
                Surface(
                    color = CinemaDark,
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, CinemaBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = if (isWideScreen) 28.dp else 16.dp, vertical = 6.dp)
                ) {
                    OutlinedTextField(
                        value = uiState.searchQuery,
                        onValueChange = { query ->
                            onSearchQueryChanged(query)
                            if (query.isNotBlank() && uiState.currentTab != "search") {
                                onTabSelected("search")
                            }
                        },
                        placeholder = {
                            Text(
                                text = stringResource(R.string.search_placeholder),
                                color = Color.White.copy(alpha = 0.5f),
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = null,
                                tint = RetroGold,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        trailingIcon = {
                            if (uiState.searchQuery.isNotEmpty()) {
                                IconButton(onClick = { onSearchQueryChanged("") }) {
                                    Icon(
                                        imageVector = Icons.Default.Clear,
                                        contentDescription = stringResource(R.string.close),
                                        tint = Color.White.copy(alpha = 0.6f),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = RetroGold,
                            unfocusedBorderColor = Color.Transparent,
                            focusedContainerColor = CinemaSurfaceVariant,
                            unfocusedContainerColor = CinemaSurfaceVariant,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("top_level_search_bar")
                    )
                }
            }

            // Main Content Area with smooth tab transitions
            Box(modifier = Modifier.weight(1f)) {
                AnimatedContent(
                    targetState = uiState.currentTab,
                    transitionSpec = {
                        fadeIn(animationSpec = tween(240)) togetherWith fadeOut(animationSpec = tween(180))
                    },
                    label = "tab_content_transition"
                ) { tab ->
                    when (tab) {
                        "home" -> {
                            HomeCatalogView(
                                uiState = uiState,
                                isWideScreen = isWideScreen,
                                onCategoryFilterSelected = onCategoryFilterSelected,
                                onPlay = onPlay,
                                onTuneLiveChannel = onTuneLiveChannel,
                                onOpenLiveGuide = { onTabSelected("live") },
                                onOpenSeries = onOpenSeries,
                                onPlaySeriesMarathon = onPlaySeriesMarathon,
                                onToggleFavoriteSeries = onToggleFavoriteSeries,
                                onOpenFavorites = { onTabSelected("watchlist") },
                                onSelectDetail = onSelectDetail,
                                onToggleWatchlist = onToggleWatchlist,
                                onSetHero = onSetHero,
                                onClearRecentlyWatched = onClearRecentlyWatched,
                                onRemoveRecentlyWatched = onRemoveRecentlyWatched,
                                onShufflePlay = onShufflePlay,
                                onOpenDonation = onOpenDonation,
                                onDismissDonationBanner = onDismissDonationBanner,
                                onRetryLoadCatalog = onRetryLoadCatalog,
                                onOpenDownloads = { onTabSelected("downloads") },
                                onDecadeFilterSelected = onDecadeFilterSelected,
                                onStudioFilterSelected = onStudioFilterSelected,
                                onClearDiscoveryFilters = onClearDiscoveryFilters,
                                onLoadMoreSection = onLoadMoreSection,
                                onOpenPlaylist = onOpenPlaylist,
                                onPlayPlaylist = onPlayPlaylist,
                                onCreatePlaylist = onCreatePlaylist
                            )
                        }
                        "live" -> {
                            LiveTvGuideScreen(
                                channels = uiState.liveChannels,
                                isWideScreen = isWideScreen,
                                onTuneChannel = onTuneLiveChannel,
                                isLoading = uiState.isLoading,
                                onRetry = onRetryLoadCatalog
                            )
                        }
                        "search" -> {
                            SearchView(
                                searchQuery = uiState.searchQuery,
                                searchResults = uiState.searchResults,
                                searchFallbackSuggestion = uiState.searchFallbackSuggestion,
                                recentSearches = uiState.recentSearches,
                                searchSortOption = uiState.searchSortOption,
                                searchDecadeFilter = uiState.searchDecadeFilter,
                                searchStudioFilter = uiState.searchStudioFilter,
                                isSearching = uiState.isSearching,
                                isWideScreen = isWideScreen,
                                onQueryChange = onSearchQueryChanged,
                                onSubmitHistory = onSubmitSearchHistory,
                                onRemoveHistory = onRemoveSearchHistory,
                                onClearHistory = onClearSearchHistory,
                                onSortChange = onSearchSortChanged,
                                onDecadeFilterChange = onSearchDecadeChanged,
                                onStudioFilterChange = onSearchStudioChanged,
                                onPlay = onPlay,
                                onSelectDetail = onSelectDetail,
                                onToggleWatchlist = onToggleWatchlist
                            )
                        }
                        "watchlist" -> {
                            val recommendedSeries = remember(uiState.allSeries) {
                                uiState.allSeries.filter { !it.isFavorite }
                            }
                            MyFavoritesScreen(
                                favoriteSeries = uiState.favoriteSeries,
                                recommendedSeries = recommendedSeries,
                                savedEpisodes = uiState.watchlistItems,
                                customPlaylists = uiState.customPlaylists,
                                smartPlaylists = uiState.smartPlaylists,
                                isWideScreen = isWideScreen,
                                onOpenSeries = onOpenSeries,
                                onPlaySeriesMarathon = onPlaySeriesMarathon,
                                onToggleFavoriteSeries = onToggleFavoriteSeries,
                                onPlayEpisode = onPlay,
                                onSelectDetail = onSelectDetail,
                                onToggleWatchlist = onToggleWatchlist,
                                onPlayFavoritesMarathon = onPlayFavoritesMarathon,
                                onOpenPlaylist = onOpenPlaylist,
                                onPlayPlaylist = onPlayPlaylist,
                                onCreatePlaylist = onCreatePlaylist,
                                onQuickCreatePresetPlaylist = onQuickCreatePresetPlaylist,
                                onExploreClick = { onTabSelected("home") }
                            )
                        }
                        "downloads" -> {
                            DownloadsScreen(
                                downloads = uiState.downloadedItems,
                                isWideScreen = isWideScreen,
                                wifiOnlyDownloads = uiState.wifiOnlyDownloads,
                                downloadStorageCapMb = uiState.downloadStorageCapMb,
                                onPlayOffline = onPlayOfflineDownload,
                                onPlayOfflineMarathon = onPlayOfflineMarathon,
                                onRetryDownload = onRetryDownload,
                                onCancelDownload = onCancelDownload,
                                onDeleteDownload = onDeleteDownload,
                                onBrowseClick = { onTabSelected("home") }
                            )
                        }
                    }
                }
            }

            // Bottom Navigation Bar for Mobile Portrait / Compact screens
            if (!isWideScreen) {
                RetroBottomNavBar(
                    activeTab = uiState.currentTab,
                    watchlistCount = uiState.totalFavoritesCount,
                    downloadsCount = uiState.completedDownloadsCount,
                    onTabSelected = onTabSelected
                )
            }
        }
    }
}

@Composable
fun RetroMarqueeHeader(
    activeTab: String,
    watchlistCount: Int,
    downloadsCount: Int = 0,
    isWideScreen: Boolean,
    isSupporter: Boolean = false,
    isSleepTimerActive: Boolean = false,
    kidsSafeSettings: KidsSafeSettings = KidsSafeSettings(),
    onTabSelected: (String) -> Unit,
    onOpenDonation: () -> Unit = {},
    onOpenSettings: () -> Unit = {}
) {
    Surface(
        color = CinemaDark,
        tonalElevation = 6.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = if (isWideScreen) 28.dp else 16.dp, vertical = if (isWideScreen) 12.dp else 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Brand Logo (clickable on touch devices; on TV, "Featured" nav pill handles Home navigation so the logo doesn't steal D-Pad focus)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .weight(1f, fill = false)
                    .clip(RoundedCornerShape(8.dp))
                    .then(
                        if (!isWideScreen) Modifier.clickable { onTabSelected("home") }
                        else Modifier
                    )
                    .testTag("brand_logo_button")
            ) {
                Surface(
                    color = Color(0xFF100E26),
                    shape = RoundedCornerShape(10.dp),
                    border = androidx.compose.foundation.BorderStroke(1.2.dp, RetroGold.copy(alpha = 0.7f)),
                    modifier = Modifier.size(if (isWideScreen) 42.dp else 36.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_launcher_art),
                        contentDescription = stringResource(R.string.app_name),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Column(modifier = Modifier.weight(1f, fill = false)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = stringResource(R.string.brand_wordmark_main),
                            color = RetroGold,
                            fontSize = if (isWideScreen) 19.sp else 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.8.sp,
                            maxLines = 1,
                            softWrap = false
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = stringResource(R.string.brand_wordmark_badge),
                            color = RetroRuby,
                            fontSize = if (isWideScreen) 19.sp else 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                    Text(
                        text = if (isWideScreen) stringResource(R.string.public_domain_archive_header) else stringResource(R.string.public_domain_header),
                        color = Color.White.copy(alpha = 0.6f),
                        fontSize = if (isWideScreen) 10.sp else 8.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (isWideScreen) {
                // TV / Tablet Navigation Tabs
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    NavPillButton(
                        title = stringResource(R.string.nav_featured),
                        icon = Icons.Default.Tv,
                        selected = activeTab == "home",
                        onClick = { onTabSelected("home") },
                        tag = "nav_home_tab"
                    )

                    NavPillButton(
                        title = stringResource(R.string.nav_live_tv),
                        icon = Icons.Default.LiveTv,
                        selected = activeTab == "live",
                        isLiveBadge = true,
                        onClick = { onTabSelected("live") },
                        tag = "nav_live_tab"
                    )

                    NavPillButton(
                        title = stringResource(R.string.nav_search),
                        icon = Icons.Default.Search,
                        selected = activeTab == "search",
                        onClick = { onTabSelected("search") },
                        tag = "nav_search_tab"
                    )

                    NavPillButton(
                        title = if (watchlistCount > 0) "${stringResource(R.string.nav_favorites)} ($watchlistCount)" else stringResource(R.string.nav_favorites),
                        icon = Icons.Default.Favorite,
                        selected = activeTab == "watchlist",
                        onClick = { onTabSelected("watchlist") },
                        tag = "nav_watchlist_tab"
                    )

                    NavPillButton(
                        title = if (downloadsCount > 0) "${stringResource(R.string.nav_downloads)} ($downloadsCount)" else stringResource(R.string.nav_downloads),
                        icon = Icons.Default.OfflinePin,
                        selected = activeTab == "downloads",
                        onClick = { onTabSelected("downloads") },
                        tag = "nav_downloads_tab"
                    )

                    if (kidsSafeSettings.isEnabled) {
                        KidsModeHeaderBadge(
                            settings = kidsSafeSettings,
                            onClick = onOpenSettings
                        )
                    } else if (isSupporter) {
                        Surface(
                            color = RetroGold.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(16.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, RetroGold),
                            modifier = Modifier.clickable { onOpenDonation() }
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Icon(imageVector = Icons.Default.Star, contentDescription = null, tint = RetroGold, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(stringResource(R.string.supporter_badge), color = RetroGold, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    } else {
                        var supportFocused by remember { mutableStateOf(false) }
                        IconButton(
                            onClick = onOpenDonation,
                            modifier = Modifier
                                .size(48.dp)
                                .onFocusChanged { supportFocused = it.isFocused }
                                .padding(4.dp)
                                .background(
                                    if (supportFocused) RetroGold else RetroRuby.copy(alpha = 0.15f),
                                    CircleShape
                                )
                                .then(
                                    if (supportFocused) Modifier.border(2.dp, Color.White, CircleShape)
                                    else Modifier
                                )
                                .testTag("nav_support_header_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.VolunteerActivism,
                                contentDescription = stringResource(R.string.support),
                                tint = if (supportFocused) CinemaBlack else RetroGold,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    // Settings Hub Header Button (TV / Wide Screen)
                    HeaderSettingsIconButton(
                        isSleepTimerActive = isSleepTimerActive,
                        onClick = onOpenSettings
                    )
                }
            } else {
                // Compact mobile header quick actions (all >= 48dp touch targets)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    if (kidsSafeSettings.isEnabled) {
                        KidsModeHeaderBadge(
                            settings = kidsSafeSettings,
                            onClick = onOpenSettings
                        )
                    } else if (isSupporter) {
                        Surface(
                            color = RetroGold.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(12.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, RetroGold),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clickable { onOpenDonation() }
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = stringResource(R.string.supporter_badge),
                                    tint = RetroGold,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    } else {
                        var supportFocused by remember { mutableStateOf(false) }
                        IconButton(
                            onClick = onOpenDonation,
                            modifier = Modifier
                                .size(48.dp)
                                .onFocusChanged { supportFocused = it.isFocused }
                                .padding(4.dp)
                                .background(
                                    if (supportFocused) RetroGold else RetroRuby.copy(alpha = 0.15f),
                                    CircleShape
                                )
                                .then(
                                    if (supportFocused) Modifier.border(2.dp, Color.White, CircleShape)
                                    else Modifier
                                )
                                .testTag("nav_support_header_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.VolunteerActivism,
                                contentDescription = stringResource(R.string.support),
                                tint = if (supportFocused) CinemaBlack else RetroGold,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    IconButton(
                        onClick = { onTabSelected("search") },
                        modifier = Modifier
                            .size(48.dp)
                            .padding(4.dp)
                            .background(
                                if (activeTab == "search") RetroGold.copy(alpha = 0.2f) else Color.Transparent,
                                CircleShape
                            )
                            .testTag("nav_search_quick_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = stringResource(R.string.nav_search),
                            tint = if (activeTab == "search") RetroGold else Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    IconButton(
                        onClick = { onTabSelected("watchlist") },
                        modifier = Modifier
                            .size(48.dp)
                            .padding(4.dp)
                            .background(
                                if (activeTab == "watchlist") RetroGold.copy(alpha = 0.2f) else Color.Transparent,
                                CircleShape
                            )
                            .testTag("nav_watchlist_quick_button")
                    ) {
                        if (watchlistCount > 0) {
                            BadgedBox(
                                badge = {
                                    Badge(
                                        containerColor = RetroRuby,
                                        contentColor = Color.White
                                    ) {
                                        Text(
                                            text = watchlistCount.toString(),
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Favorite,
                                    contentDescription = stringResource(R.string.nav_favorites),
                                    tint = if (activeTab == "watchlist") RetroGold else RetroRuby,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        } else {
                            Icon(
                                imageVector = Icons.Default.FavoriteBorder,
                                contentDescription = stringResource(R.string.nav_favorites),
                                tint = if (activeTab == "watchlist") RetroGold else Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    // Settings Hub Header Button (Compact Mobile)
                    HeaderSettingsIconButton(
                        isSleepTimerActive = isSleepTimerActive,
                        onClick = onOpenSettings
                    )
                }
            }
        }
    }
}

@Composable
private fun HeaderSettingsIconButton(
    isSleepTimerActive: Boolean,
    onClick: () -> Unit
) {
    var settingsFocused by remember { mutableStateOf(false) }
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(48.dp)
            .onFocusChanged { settingsFocused = it.isFocused }
            .padding(4.dp)
            .background(
                when {
                    settingsFocused -> RetroGold
                    isSleepTimerActive -> RetroGold.copy(alpha = 0.2f)
                    else -> CinemaSurfaceVariant
                },
                CircleShape
            )
            .then(
                if (settingsFocused) Modifier.border(2.dp, Color.White, CircleShape)
                else if (isSleepTimerActive) Modifier.border(1.dp, RetroGold, CircleShape)
                else Modifier
            )
            .testTag("nav_settings_header_button")
    ) {
        if (isSleepTimerActive) {
            BadgedBox(
                badge = {
                    Badge(
                        containerColor = RetroGold,
                        modifier = Modifier.size(8.dp)
                    )
                }
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = stringResource(R.string.settings_title),
                    tint = if (settingsFocused) CinemaBlack else RetroGold,
                    modifier = Modifier.size(20.dp)
                )
            }
        } else {
            Icon(
                imageVector = Icons.Default.Settings,
                contentDescription = stringResource(R.string.settings_title),
                tint = if (settingsFocused) CinemaBlack else Color.White,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun RetroBottomNavBar(
    activeTab: String,
    watchlistCount: Int,
    downloadsCount: Int = 0,
    onTabSelected: (String) -> Unit
) {
    Surface(
        color = CinemaDark,
        tonalElevation = 8.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, CinemaBorder.copy(alpha = 0.6f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        NavigationBar(
            containerColor = CinemaDark,
            contentColor = Color.White,
            tonalElevation = 0.dp
        ) {
            NavigationBarItem(
                selected = activeTab == "home",
                onClick = { onTabSelected("home") },
                icon = {
                    Icon(
                        imageVector = Icons.Default.Tv,
                        contentDescription = stringResource(R.string.nav_featured),
                        modifier = Modifier.size(22.dp)
                    )
                },
                label = {
                    Text(
                        text = stringResource(R.string.nav_featured),
                        fontSize = 11.sp,
                        fontWeight = if (activeTab == "home") FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1,
                        softWrap = false
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = CinemaBlack,
                    selectedTextColor = RetroGold,
                    indicatorColor = RetroGold,
                    unselectedIconColor = Color.White.copy(alpha = 0.65f),
                    unselectedTextColor = Color.White.copy(alpha = 0.65f)
                ),
                modifier = Modifier.testTag("nav_home_tab")
            )

            NavigationBarItem(
                selected = activeTab == "live",
                onClick = { onTabSelected("live") },
                icon = {
                    BadgedBox(
                        badge = {
                            Badge(
                                containerColor = RetroRuby,
                                modifier = Modifier.size(8.dp)
                            )
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.LiveTv,
                            contentDescription = stringResource(R.string.nav_live_tv),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                },
                label = {
                    Text(
                        text = stringResource(R.string.nav_live_tv),
                        fontSize = 11.sp,
                        fontWeight = if (activeTab == "live") FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1,
                        softWrap = false
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = CinemaBlack,
                    selectedTextColor = RetroGold,
                    indicatorColor = RetroGold,
                    unselectedIconColor = Color.White.copy(alpha = 0.65f),
                    unselectedTextColor = Color.White.copy(alpha = 0.65f)
                ),
                modifier = Modifier.testTag("nav_live_tab")
            )

            NavigationBarItem(
                selected = activeTab == "search",
                onClick = { onTabSelected("search") },
                icon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = stringResource(R.string.nav_search),
                        modifier = Modifier.size(22.dp)
                    )
                },
                label = {
                    Text(
                        text = stringResource(R.string.nav_search),
                        fontSize = 11.sp,
                        fontWeight = if (activeTab == "search") FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1,
                        softWrap = false
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = CinemaBlack,
                    selectedTextColor = RetroGold,
                    indicatorColor = RetroGold,
                    unselectedIconColor = Color.White.copy(alpha = 0.65f),
                    unselectedTextColor = Color.White.copy(alpha = 0.65f)
                ),
                modifier = Modifier.testTag("nav_search_tab")
            )

            NavigationBarItem(
                selected = activeTab == "watchlist",
                onClick = { onTabSelected("watchlist") },
                icon = {
                    if (watchlistCount > 0) {
                        BadgedBox(
                            badge = {
                                Badge(
                                    containerColor = RetroRuby,
                                    contentColor = Color.White
                                ) {
                                    Text(
                                        text = watchlistCount.toString(),
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Favorite,
                                contentDescription = stringResource(R.string.nav_favorites),
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    } else {
                        Icon(
                            imageVector = Icons.Default.FavoriteBorder,
                            contentDescription = stringResource(R.string.nav_favorites),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                },
                label = {
                    Text(
                        text = stringResource(R.string.nav_favorites),
                        fontSize = 11.sp,
                        fontWeight = if (activeTab == "watchlist") FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1,
                        softWrap = false
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = CinemaBlack,
                    selectedTextColor = RetroGold,
                    indicatorColor = RetroGold,
                    unselectedIconColor = Color.White.copy(alpha = 0.65f),
                    unselectedTextColor = Color.White.copy(alpha = 0.65f)
                ),
                modifier = Modifier.testTag("nav_watchlist_tab")
            )

            NavigationBarItem(
                selected = activeTab == "downloads",
                onClick = { onTabSelected("downloads") },
                icon = {
                    if (downloadsCount > 0) {
                        BadgedBox(
                            badge = {
                                Badge(
                                    containerColor = Color(0xFF2E7D32),
                                    contentColor = Color.White
                                ) {
                                    Text(
                                        text = downloadsCount.toString(),
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.DownloadDone,
                                contentDescription = stringResource(R.string.nav_downloads),
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    } else {
                        Icon(
                            imageVector = Icons.Default.OfflinePin,
                            contentDescription = stringResource(R.string.nav_downloads),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                },
                label = {
                    Text(
                        text = stringResource(R.string.nav_downloads),
                        fontSize = 11.sp,
                        fontWeight = if (activeTab == "downloads") FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = CinemaBlack,
                    selectedTextColor = RetroGold,
                    indicatorColor = RetroGold,
                    unselectedIconColor = Color.White.copy(alpha = 0.65f),
                    unselectedTextColor = Color.White.copy(alpha = 0.65f)
                ),
                modifier = Modifier.testTag("nav_downloads_tab")
            )
        }
    }
}

@Composable
fun NavPillButton(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    tag: String,
    isLiveBadge: Boolean = false
) {
    var isFocused by remember { mutableStateOf(false) }
    val bgColor by animateColorAsState(if (selected) RetroGold else CinemaSurfaceVariant, label = "pill_bg")
    val contentColor by animateColorAsState(if (selected) CinemaBlack else Color.White, label = "pill_content")

    Surface(
        color = bgColor,
        contentColor = contentColor,
        shape = RoundedCornerShape(20.dp),
        border = if (isFocused) androidx.compose.foundation.BorderStroke(2.dp, Color.White) else null,
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .onFocusChanged { isFocused = it.isFocused }
            .clickable(onClick = onClick)
            .testTag(tag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isLiveBadge && !selected) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(RetroRuby)
                )
                Spacer(modifier = Modifier.width(6.dp))
            } else {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    modifier = Modifier.size(16.dp),
                    tint = if (selected) CinemaBlack else RetroGold
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = title,
                fontSize = 12.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private data class CategoryFilterItem(
    val key: String,
    val labelRes: Int,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)

@Composable
fun HomeCatalogView(
    uiState: UiState,
    isWideScreen: Boolean,
    onCategoryFilterSelected: (String) -> Unit,
    onPlay: (CartoonItem) -> Unit,
    onTuneLiveChannel: (LiveTvChannel) -> Unit = {},
    onOpenLiveGuide: () -> Unit = {},
    onOpenSeries: (CartoonSeries) -> Unit = {},
    onPlaySeriesMarathon: (CartoonSeries) -> Unit = {},
    onToggleFavoriteSeries: (CartoonSeries) -> Unit = {},
    onOpenFavorites: () -> Unit = {},
    onSelectDetail: (CartoonItem) -> Unit,
    onToggleWatchlist: (CartoonItem) -> Unit,
    onSetHero: (CartoonItem) -> Unit,
    onClearRecentlyWatched: () -> Unit = {},
    onRemoveRecentlyWatched: (String) -> Unit = {},
    onShufflePlay: () -> Unit = {},
    onOpenDonation: () -> Unit = {},
    onDismissDonationBanner: () -> Unit = {},
    onRetryLoadCatalog: () -> Unit = {},
    onOpenDownloads: () -> Unit = {},
    onDecadeFilterSelected: (String) -> Unit = {},
    onStudioFilterSelected: (String) -> Unit = {},
    onClearDiscoveryFilters: () -> Unit = {},
    onLoadMoreSection: (String) -> Unit = {},
    onOpenPlaylist: (CustomPlaylistWithItems) -> Unit = {},
    onPlayPlaylist: (CustomPlaylistWithItems) -> Unit = {},
    onCreatePlaylist: () -> Unit = {}
) {
    val categories = remember {
        listOf(
            CategoryFilterItem("ALL", R.string.category_all, Icons.Default.Movie),
            CategoryFilterItem("SLAPSTICK", R.string.category_slapstick_scifi, Icons.Default.AutoAwesome),
            CategoryFilterItem("CARTOONS", R.string.category_cartoons, Icons.Default.Tv),
            CategoryFilterItem("SERIALS", R.string.category_serials, Icons.Default.VideoLibrary),
            CategoryFilterItem("VINTAGE", R.string.category_vintage, Icons.Default.History),
            CategoryFilterItem("SUPERMAN", R.string.category_superman, Icons.Default.Bolt),
            CategoryFilterItem("POPEYE", R.string.category_popeye, Icons.Default.Anchor),
            CategoryFilterItem("BETTY", R.string.category_betty, Icons.Default.Star)
        )
    }

    val allCatalogPool = remember(
        uiState.featuredList,
        uiState.supermanList,
        uiState.classicsSciFiList,
        uiState.popeyeList,
        uiState.bettyList,
        uiState.serialsList
    ) {
        (uiState.featuredList +
            uiState.supermanList +
            uiState.classicsSciFiList +
            uiState.popeyeList +
            uiState.bettyList +
            uiState.serialsList).distinctBy { it.id }
    }

    val discoveryFilteredItems = remember(allCatalogPool, uiState.decadeFilter, uiState.studioFilter) {
        if (uiState.decadeFilter == "ALL" && uiState.studioFilter == "ALL") {
            emptyList()
        } else {
            allCatalogPool.filter { item ->
                matchesDecadeFilter(item, uiState.decadeFilter) &&
                    matchesStudioFilter(item, uiState.studioFilter)
            }
        }
    }

    val vintageList = remember(allCatalogPool) {
        allCatalogPool.filter { item ->
            val yearNum = item.year.filter { it.isDigit() }.toIntOrNull() ?: 1950
            yearNum < 1940
        }
    }

    val cartoonsList = remember(uiState.supermanList, uiState.classicsSciFiList, uiState.popeyeList, uiState.bettyList) {
        (uiState.supermanList + uiState.classicsSciFiList + uiState.popeyeList + uiState.bettyList).distinctBy { it.id }
    }

    fun getCategoryCount(key: String): Int {
        return when (key) {
            "ALL" -> allCatalogPool.size
            "SLAPSTICK" -> uiState.classicsSciFiList.size
            "CARTOONS" -> cartoonsList.size
            "SERIALS" -> uiState.serialsList.size
            "VINTAGE" -> vintageList.size
            "SUPERMAN" -> uiState.supermanList.size
            "POPEYE" -> uiState.popeyeList.size
            "BETTY" -> uiState.bettyList.size
            else -> 0
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("catalog_lazy_column"),
        contentPadding = PaddingValues(bottom = 48.dp)
    ) {
        // Live Catalog Loading or Offline Empty State (zero hardcoded fallback lists)
        if (!uiState.hasAnyCatalogContent) {
            item {
                Surface(
                    color = CinemaDark,
                    shape = RoundedCornerShape(16.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, RetroGold.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = if (isWideScreen) 28.dp else 16.dp, vertical = 20.dp)
                        .testTag(if (uiState.isLoading) "catalog_loading_state" else "catalog_offline_empty_state")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (uiState.isLoading) {
                            CircularProgressIndicator(
                                color = RetroGold,
                                strokeWidth = 3.dp,
                                modifier = Modifier.size(40.dp)
                            )
                            Text(
                                text = stringResource(R.string.loading_archive_catalog),
                                color = RetroCream,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.WifiOff,
                                contentDescription = null,
                                tint = RetroGold,
                                modifier = Modifier.size(42.dp)
                            )
                            Text(
                                text = stringResource(R.string.offline_catalog_title),
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                            Text(
                                text = stringResource(R.string.offline_catalog_subtitle),
                                color = Color.White.copy(alpha = 0.75f),
                                fontSize = 13.5.sp,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                var retryFocused by remember { mutableStateOf(false) }
                                Button(
                                    onClick = onRetryLoadCatalog,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = RetroGold,
                                        contentColor = CinemaBlack
                                    ),
                                    border = if (retryFocused) androidx.compose.foundation.BorderStroke(2.dp, Color.White) else null,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .onFocusChanged { retryFocused = it.isFocused }
                                        .testTag("retry_catalog_button")
                                ) {
                                    Icon(imageVector = Icons.Default.Refresh, contentDescription = null)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = stringResource(R.string.retry_connection),
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                if (uiState.completedDownloadsCount > 0) {
                                    var offlineBtnFocused by remember { mutableStateOf(false) }
                                    OutlinedButton(
                                        onClick = onOpenDownloads,
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            contentColor = RetroGold
                                        ),
                                        border = androidx.compose.foundation.BorderStroke(
                                            width = if (offlineBtnFocused) 2.dp else 1.dp,
                                            color = if (offlineBtnFocused) Color.White else RetroGold
                                        ),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .onFocusChanged { offlineBtnFocused = it.isFocused }
                                            .testTag("open_offline_downloads_button")
                                    ) {
                                        Icon(imageVector = Icons.Default.OfflinePin, contentDescription = null)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = stringResource(R.string.open_offline_downloads),
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Hero Featured Billboard (shown on ALL or when not filtering out hero)
        if (uiState.categoryFilter == "ALL") {
            uiState.heroItem?.let { hero ->
                item {
                    HeroBillboard(
                        cartoon = hero,
                        isWideScreen = isWideScreen,
                        onPlay = { onPlay(hero) },
                        onDetails = { onSelectDetail(hero) },
                        onToggleWatchlist = { onToggleWatchlist(hero) },
                        onShufflePlay = onShufflePlay,
                        featuredOptions = uiState.featuredList.take(5),
                        onSelectHero = onSetHero
                    )
                }
            }
        }

        // Home Screen Compact Donation Banner (Triggers after verified satisfaction)
        if (uiState.showHomeDonationBanner && !uiState.kidsSafeSettings.isEnabled) {
            item {
                HomeDonationBanner(
                    onSupportClick = onOpenDonation,
                    onDismiss = onDismissDonationBanner,
                    modifier = Modifier.padding(
                        horizontal = if (isWideScreen) 28.dp else 16.dp,
                        vertical = 8.dp
                    )
                )
            }
        }

        // Horizontal Category Filter Chips Section
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp)
            ) {
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("category_filter_chips_row"),
                    contentPadding = PaddingValues(horizontal = if (isWideScreen) 28.dp else 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(categories) { cat ->
                        val isSelected = uiState.categoryFilter == cat.key
                        var isFocused by remember { mutableStateOf(false) }
                        val count = getCategoryCount(cat.key)

                        Surface(
                            color = when {
                                isSelected -> RetroGold
                                isFocused -> CinemaDark
                                else -> CinemaSurfaceVariant
                            },
                            contentColor = when {
                                isSelected -> CinemaBlack
                                else -> Color.White
                            },
                            shape = RoundedCornerShape(20.dp),
                            border = androidx.compose.foundation.BorderStroke(
                                width = if (isSelected || isFocused) 1.5.dp else 1.dp,
                                color = when {
                                    isSelected -> RetroGold
                                    isFocused -> Color.White
                                    else -> CinemaBorder
                                }
                            ),
                            tonalElevation = if (isSelected) 4.dp else 0.dp,
                            modifier = Modifier
                                .heightIn(min = 40.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .onFocusChanged { isFocused = it.isFocused }
                                .clickable { onCategoryFilterSelected(cat.key) }
                                .testTag("category_chip_${cat.key.lowercase()}")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            ) {
                                Icon(
                                    imageVector = cat.icon,
                                    contentDescription = null,
                                    tint = if (isSelected) CinemaBlack else RetroGold,
                                    modifier = Modifier.size(16.dp)
                                )

                                Spacer(modifier = Modifier.width(6.dp))

                                Text(
                                    text = stringResource(cat.labelRes),
                                    fontSize = 12.5.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1,
                                    softWrap = false
                                )

                                if (count > 0) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Surface(
                                        color = if (isSelected) CinemaBlack.copy(alpha = 0.2f) else CinemaBlack.copy(alpha = 0.5f),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Text(
                                            text = "$count",
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) CinemaBlack else RetroCream,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Active Filter Status & Clear Button (when not ALL)
                if (uiState.categoryFilter != "ALL") {
                    val activeCategory = categories.firstOrNull { it.key == uiState.categoryFilter }
                    if (activeCategory != null) {
                        Surface(
                            color = CinemaDark,
                            shape = RoundedCornerShape(10.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, RetroGold.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = if (isWideScreen) 28.dp else 16.dp, vertical = 8.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f, fill = false)
                                ) {
                                    Icon(
                                        imageVector = activeCategory.icon,
                                        contentDescription = null,
                                        tint = RetroGold,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "${stringResource(R.string.category_filter_label)}: ${stringResource(activeCategory.labelRes)}",
                                        color = Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                var clearFilterFocused by remember { mutableStateOf(false) }
                                TextButton(
                                    onClick = { onCategoryFilterSelected("ALL") },
                                    colors = ButtonDefaults.textButtonColors(contentColor = RetroGold),
                                    border = if (clearFilterFocused) androidx.compose.foundation.BorderStroke(1.5.dp, RetroGold) else null,
                                    modifier = Modifier
                                        .onFocusChanged { clearFilterFocused = it.isFocused }
                                        .testTag("clear_filter_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Clear,
                                        contentDescription = null,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = stringResource(R.string.category_clear_filter),
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Decade & Studio Explorer Filter Row
        if (uiState.hasAnyCatalogContent) {
            item {
                DecadeStudioExplorerRow(
                    selectedDecade = uiState.decadeFilter,
                    selectedStudio = uiState.studioFilter,
                    isWideScreen = isWideScreen,
                    onSelectDecade = onDecadeFilterSelected,
                    onSelectStudio = onStudioFilterSelected,
                    onClearFilters = onClearDiscoveryFilters
                )
            }

            if (uiState.hasActiveDiscoveryFilter) {
                item {
                    val activeFilterDesc = buildDiscoveryFilterLabel(
                        decade = uiState.decadeFilter,
                        studio = uiState.studioFilter
                    )
                    if (discoveryFilteredItems.isNotEmpty()) {
                        CartoonCarouselRow(
                            title = stringResource(R.string.explorer_matching_results, activeFilterDesc),
                            items = discoveryFilteredItems,
                            isWideScreen = isWideScreen,
                            onPlay = onPlay,
                            onSelectDetail = onSelectDetail,
                            onToggleWatchlist = onToggleWatchlist
                        )
                    } else {
                        Surface(
                            color = CinemaDark,
                            shape = RoundedCornerShape(14.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, CinemaBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = if (isWideScreen) 28.dp else 16.dp, vertical = 10.dp)
                                .testTag("explorer_no_matches_card")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = stringResource(R.string.explorer_no_matches),
                                    color = RetroCream.copy(alpha = 0.85f),
                                    fontSize = 13.sp,
                                    modifier = Modifier.weight(1f).padding(end = 12.dp)
                                )
                                TextButton(
                                    onClick = onClearDiscoveryFilters,
                                    colors = ButtonDefaults.textButtonColors(contentColor = RetroGold),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("explorer_clear_empty_button")
                                ) {
                                    Text(
                                        text = stringResource(R.string.category_clear_filter),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Section: Recently Watched / Continue Watching History (from local Room database)
        if (uiState.recentlyWatchedList.isNotEmpty()) {
            item {
                RecentlyWatchedCarouselRow(
                    items = uiState.recentlyWatchedList,
                    isWideScreen = isWideScreen,
                    onPlay = onPlay,
                    onSelectDetail = onSelectDetail,
                    onToggleWatchlist = onToggleWatchlist,
                    onClearHistory = onClearRecentlyWatched,
                    onRemoveItem = onRemoveRecentlyWatched
                )
            }
        }

        // Section: Smart Auto-Playlists row on Home
        if (uiState.smartPlaylists.isNotEmpty() && uiState.categoryFilter == "ALL") {
            item {
                Spacer(modifier = Modifier.height(6.dp))
                SmartPlaylistsSection(
                    playlists = uiState.smartPlaylists,
                    isWideScreen = isWideScreen,
                    onOpenPlaylist = onOpenPlaylist,
                    onPlayPlaylist = onPlayPlaylist
                )
                Spacer(modifier = Modifier.height(6.dp))
            }
        }

        // Section: My Custom Playlists quick-access row on Home (when user has playlists)
        if (uiState.customPlaylists.isNotEmpty() && uiState.categoryFilter == "ALL") {
            item {
                Spacer(modifier = Modifier.height(6.dp))
                CustomPlaylistsSection(
                    playlists = uiState.customPlaylists,
                    isWideScreen = isWideScreen,
                    title = stringResource(R.string.playlists_home_title),
                    showEmptyState = false,
                    onOpenPlaylist = onOpenPlaylist,
                    onPlayPlaylist = onPlayPlaylist,
                    onCreatePlaylist = onCreatePlaylist
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
        }

        // Section: My Favorite Cartoon Series quick-access row (Room-backed)
        if (uiState.favoriteSeries.isNotEmpty()) {
            item {
                SeriesCarouselRow(
                    title = stringResource(R.string.my_favorite_series_home_title),
                    seriesList = uiState.favoriteSeries,
                    isWideScreen = isWideScreen,
                    onOpenSeries = onOpenSeries,
                    onPlaySeriesMarathon = onPlaySeriesMarathon,
                    onToggleFavoriteSeries = onToggleFavoriteSeries,
                    actionLabel = stringResource(R.string.my_favorites_title),
                    onActionClick = onOpenFavorites,
                    sectionTestTag = "home_favorite_series_row"
                )
            }
        }

        // Section: My List (Watchlist) row on Home Screen (from Room Watchlist table)
        if (uiState.watchlistItems.isNotEmpty()) {
            item {
                CartoonCarouselRow(
                    title = stringResource(R.string.my_list_title),
                    items = uiState.watchlistItems,
                    isWideScreen = isWideScreen,
                    onPlay = onPlay,
                    onSelectDetail = onSelectDetail,
                    onToggleWatchlist = onToggleWatchlist
                )
            }
        }

        // Section: Classic Cartoon Series (Browse & Heart any series to save locally via Room)
        if (uiState.categoryFilter == "ALL" && uiState.allSeries.isNotEmpty()) {
            item {
                SeriesCarouselRow(
                    title = stringResource(R.string.classic_series_section_title),
                    seriesList = uiState.allSeries,
                    isWideScreen = isWideScreen,
                    onOpenSeries = onOpenSeries,
                    onPlaySeriesMarathon = onPlaySeriesMarathon,
                    onToggleFavoriteSeries = onToggleFavoriteSeries,
                    sectionTestTag = "home_classic_series_row"
                )
            }
        }

        // Quick 24/7 Live TV Strip on Home Screen (shown on ALL)
        if (uiState.categoryFilter == "ALL" && uiState.liveChannels.isNotEmpty()) {
            item {
                var liveStripFocused by remember { mutableStateOf(false) }
                Surface(
                    color = CinemaDark,
                    shape = RoundedCornerShape(14.dp),
                    border = androidx.compose.foundation.BorderStroke(
                        width = if (liveStripFocused) 2.dp else 1.dp,
                        color = if (liveStripFocused) RetroGold else RetroRuby.copy(alpha = 0.55f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = if (isWideScreen) 28.dp else 16.dp, vertical = 8.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .onFocusChanged { liveStripFocused = it.isFocused }
                        .clickable { onOpenLiveGuide() }
                        .testTag("home_live_tv_banner")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        RetroRuby.copy(alpha = 0.22f),
                                        CinemaDark,
                                        RetroGold.copy(alpha = 0.12f)
                                    )
                                )
                            )
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                color = RetroRuby,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.LiveTv,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = stringResource(R.string.live_badge),
                                        color = Color.White,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.home_live_banner_title),
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = stringResource(R.string.home_live_banner_subtitle, uiState.liveChannels.size),
                                    color = RetroCream.copy(alpha = 0.72f),
                                    fontSize = 11.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Surface(
                            color = RetroGold,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onTuneLiveChannel(uiState.liveChannels.first()) }
                                .testTag("home_live_tune_ch1_button")
                        ) {
                            Text(
                                text = stringResource(R.string.live_tune_in_now),
                                color = CinemaBlack,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }
        }

        // Section: Popular Classics (shown on ALL)
        if (uiState.categoryFilter == "ALL" && uiState.featuredList.isNotEmpty()) {
            item {
                CartoonCarouselRow(
                    title = "🔥 ${stringResource(R.string.popular_cartoons)}",
                    items = uiState.featuredList,
                    isWideScreen = isWideScreen,
                    onPlay = onPlay,
                    onSelectDetail = onSelectDetail,
                    onToggleWatchlist = onToggleWatchlist,
                    sectionKey = CartoonRepository.SECTION_FEATURED,
                    isLoadingMore = uiState.loadingMoreSections.contains(CartoonRepository.SECTION_FEATURED),
                    isExhausted = uiState.exhaustedSections.contains(CartoonRepository.SECTION_FEATURED),
                    onLoadMore = { onLoadMoreSection(CartoonRepository.SECTION_FEATURED) }
                )
            }
        }

        // Section: Golden-Age Slapstick, Stone Age & Retro Sci-Fi (shown on ALL, CARTOONS, SLAPSTICK)
        if ((uiState.categoryFilter == "ALL" || uiState.categoryFilter == "CARTOONS" || uiState.categoryFilter == "SLAPSTICK") && uiState.classicsSciFiList.isNotEmpty()) {
            item {
                CartoonCarouselRow(
                    title = stringResource(R.string.row_slapstick_scifi_title),
                    items = uiState.classicsSciFiList,
                    isWideScreen = isWideScreen,
                    onPlay = onPlay,
                    onSelectDetail = onSelectDetail,
                    onToggleWatchlist = onToggleWatchlist,
                    sectionKey = CartoonRepository.SECTION_CLASSICS_SCIFI,
                    isLoadingMore = uiState.loadingMoreSections.contains(CartoonRepository.SECTION_CLASSICS_SCIFI),
                    isExhausted = uiState.exhaustedSections.contains(CartoonRepository.SECTION_CLASSICS_SCIFI),
                    onLoadMore = { onLoadMoreSection(CartoonRepository.SECTION_CLASSICS_SCIFI) }
                )
            }
        }

        // Section: Vintage Pre-1940 Treasures (shown on VINTAGE)
        if (uiState.categoryFilter == "VINTAGE" && vintageList.isNotEmpty()) {
            item {
                CartoonCarouselRow(
                    title = stringResource(R.string.row_vintage_title),
                    items = vintageList,
                    isWideScreen = isWideScreen,
                    onPlay = onPlay,
                    onSelectDetail = onSelectDetail,
                    onToggleWatchlist = onToggleWatchlist
                )
            }
        }

        // Section: Superman Serials (shown on ALL, CARTOONS, SUPERMAN)
        if ((uiState.categoryFilter == "ALL" || uiState.categoryFilter == "CARTOONS" || uiState.categoryFilter == "SUPERMAN") && uiState.supermanList.isNotEmpty()) {
            item {
                CartoonCarouselRow(
                    title = stringResource(R.string.row_superman_title),
                    items = uiState.supermanList,
                    isWideScreen = isWideScreen,
                    onPlay = onPlay,
                    onSelectDetail = onSelectDetail,
                    onToggleWatchlist = onToggleWatchlist,
                    sectionKey = CartoonRepository.SECTION_SUPERMAN,
                    isLoadingMore = uiState.loadingMoreSections.contains(CartoonRepository.SECTION_SUPERMAN),
                    isExhausted = uiState.exhaustedSections.contains(CartoonRepository.SECTION_SUPERMAN),
                    onLoadMore = { onLoadMoreSection(CartoonRepository.SECTION_SUPERMAN) }
                )
            }
        }

        // Section: Popeye The Sailor (shown on ALL, CARTOONS, POPEYE)
        if ((uiState.categoryFilter == "ALL" || uiState.categoryFilter == "CARTOONS" || uiState.categoryFilter == "POPEYE") && uiState.popeyeList.isNotEmpty()) {
            item {
                CartoonCarouselRow(
                    title = "⚓ ${stringResource(R.string.category_popeye)}",
                    items = uiState.popeyeList,
                    isWideScreen = isWideScreen,
                    onPlay = onPlay,
                    onSelectDetail = onSelectDetail,
                    onToggleWatchlist = onToggleWatchlist,
                    sectionKey = CartoonRepository.SECTION_POPEYE,
                    isLoadingMore = uiState.loadingMoreSections.contains(CartoonRepository.SECTION_POPEYE),
                    isExhausted = uiState.exhaustedSections.contains(CartoonRepository.SECTION_POPEYE),
                    onLoadMore = { onLoadMoreSection(CartoonRepository.SECTION_POPEYE) }
                )
            }
        }

        // Section: Betty Boop (shown on ALL, CARTOONS, VINTAGE, BETTY)
        if ((uiState.categoryFilter == "ALL" || uiState.categoryFilter == "CARTOONS" || uiState.categoryFilter == "VINTAGE" || uiState.categoryFilter == "BETTY") && uiState.bettyList.isNotEmpty()) {
            item {
                CartoonCarouselRow(
                    title = stringResource(R.string.row_betty_title),
                    items = uiState.bettyList,
                    isWideScreen = isWideScreen,
                    onPlay = onPlay,
                    onSelectDetail = onSelectDetail,
                    onToggleWatchlist = onToggleWatchlist,
                    sectionKey = CartoonRepository.SECTION_BETTY,
                    isLoadingMore = uiState.loadingMoreSections.contains(CartoonRepository.SECTION_BETTY),
                    isExhausted = uiState.exhaustedSections.contains(CartoonRepository.SECTION_BETTY),
                    onLoadMore = { onLoadMoreSection(CartoonRepository.SECTION_BETTY) }
                )
            }
        }

        // Section: Buster Keaton & Slapstick Serials (shown on ALL, SERIALS, VINTAGE)
        if ((uiState.categoryFilter == "ALL" || uiState.categoryFilter == "SERIALS") && uiState.serialsList.isNotEmpty()) {
            item {
                CartoonCarouselRow(
                    title = stringResource(R.string.row_serials_title),
                    items = uiState.serialsList,
                    isWideScreen = isWideScreen,
                    onPlay = onPlay,
                    onSelectDetail = onSelectDetail,
                    onToggleWatchlist = onToggleWatchlist,
                    sectionKey = CartoonRepository.SECTION_SERIALS,
                    isLoadingMore = uiState.loadingMoreSections.contains(CartoonRepository.SECTION_SERIALS),
                    isExhausted = uiState.exhaustedSections.contains(CartoonRepository.SECTION_SERIALS),
                    onLoadMore = { onLoadMoreSection(CartoonRepository.SECTION_SERIALS) }
                )
            }
        }
    }
}

@Composable
fun HeroBillboard(
    cartoon: CartoonItem,
    isWideScreen: Boolean,
    onPlay: () -> Unit,
    onDetails: () -> Unit,
    onToggleWatchlist: () -> Unit,
    onShufflePlay: () -> Unit = {},
    featuredOptions: List<CartoonItem>,
    onSelectHero: (CartoonItem) -> Unit
) {
    val heroPlayFocusRequester = remember { FocusRequester() }
    var playFocused by remember { mutableStateOf(false) }
    var listFocused by remember { mutableStateOf(false) }
    var shuffleFocused by remember { mutableStateOf(false) }
    var detailsFocused by remember { mutableStateOf(false) }
    val isSecondaryActionFocused = listFocused || shuffleFocused || detailsFocused

    LaunchedEffect(isWideScreen) {
        if (isWideScreen) {
            delay(280)
            try {
                heroPlayFocusRequester.requestFocus()
            } catch (_: Exception) {}
        }
    }

    // Auto-cycle hero if idle (pauses if TV user is actively inspecting secondary hero buttons)
    val latestFeaturedOptions by androidx.compose.runtime.rememberUpdatedState(featuredOptions)
    LaunchedEffect(cartoon.id, isSecondaryActionFocused, featuredOptions.size > 1) {
        if (!isSecondaryActionFocused) {
            delay(9500)
            val options = latestFeaturedOptions
            if (options.size > 1) {
                val currentIndex = options.indexOfFirst { it.id == cartoon.id }
                val nextIndex = if (currentIndex != -1) (currentIndex + 1) % options.size else 0
                if (options[nextIndex].id != cartoon.id) {
                    onSelectHero(options[nextIndex])
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(if (isWideScreen) 248.dp else 310.dp)
            .background(CinemaDark)
            .testTag("hero_billboard")
    ) {
        // High-res Background Image with smooth Crossfade when hero changes
        Crossfade(
            targetState = cartoon.thumbnailUrl,
            animationSpec = tween(550),
            label = "hero_image_crossfade",
            modifier = Modifier.fillMaxSize()
        ) { thumbUrl ->
            AsyncImage(
                model = thumbUrl,
                contentDescription = cartoon.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        // Vignette & Cinematic Dark Gradient
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            CinemaBlack.copy(alpha = 0.65f),
                            CinemaBlack
                        )
                    )
                )
        )

        if (isWideScreen) {
            // Horizontal gradient overlay for wide TV screens
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                CinemaBlack.copy(alpha = 0.9f),
                                CinemaBlack.copy(alpha = 0.4f),
                                Color.Transparent
                            )
                        )
                    )
            )
        }

        // Billboard Content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = if (isWideScreen) 32.dp else 20.dp, vertical = if (isWideScreen) 14.dp else 18.dp),
            verticalArrangement = Arrangement.Bottom
        ) {
            AnimatedContent(
                targetState = cartoon,
                contentKey = { it.id },
                transitionSpec = {
                    fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(110))
                },
                label = "hero_text_transition"
            ) { activeHero ->
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            color = RetroRuby,
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.leanback_featured),
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }

                        Text(
                            text = "${activeHero.year} • ${activeHero.creator}",
                            color = RetroGold,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // Title
                    Text(
                        text = activeHero.title,
                        color = Color.White,
                        fontSize = if (isWideScreen) 24.sp else 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = if (isWideScreen) 1 else 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    // Description
                    Text(
                        text = activeHero.description,
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 12.5.sp,
                        lineHeight = 17.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.widthIn(max = 620.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(if (isWideScreen) 12.dp else 14.dp))

            // Action Buttons & Switcher
            if (isWideScreen) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = onPlay,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = RetroGold,
                                contentColor = CinemaBlack
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .height(46.dp)
                                .focusRequester(heroPlayFocusRequester)
                                .onFocusChanged { playFocused = it.isFocused }
                                .then(
                                    if (playFocused) Modifier.border(2.5.dp, Color.White, RoundedCornerShape(8.dp))
                                    else Modifier
                                )
                                .testTag("hero_play_button")
                        ) {
                            Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.play_stream), fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 1, softWrap = false)
                        }

                        OutlinedButton(
                            onClick = onToggleWatchlist,
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = if (cartoon.isFavorite || listFocused) RetroGold else Color.White
                            ),
                            border = androidx.compose.foundation.BorderStroke(
                                width = if (listFocused) 2.dp else 1.dp,
                                color = if (listFocused) RetroGold else Color.White.copy(alpha = 0.5f)
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .height(46.dp)
                                .onFocusChanged { listFocused = it.isFocused }
                        ) {
                            Icon(
                                imageVector = if (cartoon.isFavorite) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                contentDescription = null,
                                tint = if (cartoon.isFavorite || listFocused) RetroGold else Color.White
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (cartoon.isFavorite) stringResource(R.string.saved) else stringResource(R.string.my_list), fontSize = 13.sp, maxLines = 1, softWrap = false)
                        }

                        OutlinedButton(
                            onClick = onShufflePlay,
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = if (shuffleFocused) RetroGold else RetroCream
                            ),
                            border = androidx.compose.foundation.BorderStroke(
                                width = if (shuffleFocused) 2.dp else 1.dp,
                                color = if (shuffleFocused) RetroGold else Color.White.copy(alpha = 0.5f)
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .height(46.dp)
                                .onFocusChanged { shuffleFocused = it.isFocused }
                                .testTag("hero_shuffle_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Shuffle,
                                contentDescription = stringResource(R.string.shuffle),
                                tint = RetroGold
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(stringResource(R.string.shuffle), fontSize = 13.sp, maxLines = 1, softWrap = false)
                        }

                        IconButton(
                            onClick = onDetails,
                            modifier = Modifier
                                .size(46.dp)
                                .onFocusChanged { detailsFocused = it.isFocused }
                                .background(
                                    if (detailsFocused) RetroGold.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.15f),
                                    RoundedCornerShape(8.dp)
                                )
                                .then(
                                    if (detailsFocused) Modifier.border(2.dp, RetroGold, RoundedCornerShape(8.dp))
                                    else Modifier
                                )
                                .testTag("hero_details_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = stringResource(R.string.details),
                                tint = if (detailsFocused) RetroGold else Color.White
                            )
                        }
                    }

                    // Animated Switcher Pills
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        featuredOptions.forEach { opt ->
                            val isCurrent = opt.id == cartoon.id
                            val dotWidth by animateDpAsState(
                                targetValue = if (isCurrent) 22.dp else 8.dp,
                                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                                label = "hero_dot_width"
                            )
                            Box(
                                modifier = Modifier
                                    .height(8.dp)
                                    .width(dotWidth)
                                    .clip(CircleShape)
                                    .background(if (isCurrent) RetroGold else Color.White.copy(alpha = 0.35f))
                                    .focusProperties { canFocus = false }
                                    .clickable { onSelectHero(opt) }
                            )
                        }
                    }
                }
            } else {
                // Compact mobile hero actions
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        featuredOptions.forEach { opt ->
                            val isCurrent = opt.id == cartoon.id
                            val dotWidth by animateDpAsState(
                                targetValue = if (isCurrent) 20.dp else 7.dp,
                                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                                label = "hero_mobile_dot_width"
                            )
                            Box(
                                modifier = Modifier
                                    .padding(horizontal = 3.dp)
                                    .height(7.dp)
                                    .width(dotWidth)
                                    .clip(CircleShape)
                                    .background(if (isCurrent) RetroGold else Color.White.copy(alpha = 0.35f))
                                    .clickable { onSelectHero(opt) }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = onPlay,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = RetroGold,
                                contentColor = CinemaBlack
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .weight(1.2f)
                                .height(44.dp)
                                .testTag("hero_play_button")
                        ) {
                            Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(stringResource(R.string.play), fontWeight = FontWeight.Bold, fontSize = 13.5.sp, maxLines = 1, softWrap = false)
                        }

                        OutlinedButton(
                            onClick = onToggleWatchlist,
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = if (cartoon.isFavorite) RetroGold else Color.White
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                        ) {
                            Icon(
                                imageVector = if (cartoon.isFavorite) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                contentDescription = null,
                                tint = if (cartoon.isFavorite) RetroGold else Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                if (cartoon.isFavorite) stringResource(R.string.saved) else stringResource(R.string.list_short),
                                fontSize = 12.5.sp,
                                maxLines = 1,
                                softWrap = false
                            )
                        }

                        IconButton(
                            onClick = onShufflePlay,
                            modifier = Modifier
                                .size(44.dp)
                                .background(Color.White.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                                .testTag("hero_shuffle_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Shuffle,
                                contentDescription = stringResource(R.string.shuffle),
                                tint = RetroGold,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        IconButton(
                            onClick = onDetails,
                            modifier = Modifier
                                .size(44.dp)
                                .background(Color.White.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                                .testTag("hero_details_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = stringResource(R.string.details),
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RecentlyWatchedCarouselRow(
    items: List<CartoonItem>,
    isWideScreen: Boolean,
    onPlay: (CartoonItem) -> Unit,
    onSelectDetail: (CartoonItem) -> Unit,
    onToggleWatchlist: (CartoonItem) -> Unit,
    onClearHistory: () -> Unit,
    onRemoveItem: (String) -> Unit = {}
) {
    if (items.isEmpty()) return

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 18.dp, bottom = 4.dp)
            .testTag("recently_watched_section")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = if (isWideScreen) 28.dp else 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    color = RetroGold.copy(alpha = 0.18f),
                    shape = CircleShape,
                    modifier = Modifier.size(28.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.History,
                            contentDescription = null,
                            tint = RetroGold,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = stringResource(R.string.recently_watched),
                        color = Color.White,
                        fontSize = if (isWideScreen) 18.sp else 16.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.3.sp
                    )
                    Text(
                        text = stringResource(R.string.continue_watching),
                        color = RetroGold,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            var clearHistoryFocused by remember { mutableStateOf(false) }
            TextButton(
                onClick = onClearHistory,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = if (clearHistoryFocused) RetroGold else Color.White.copy(alpha = 0.55f)
                ),
                border = if (clearHistoryFocused) androidx.compose.foundation.BorderStroke(1.5.dp, RetroGold) else null,
                modifier = Modifier
                    .onFocusChanged { clearHistoryFocused = it.isFocused }
                    .testTag("clear_history_button")
            ) {
                Text(
                    text = stringResource(R.string.clear_history),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        val cardWidth = if (isWideScreen) 230.dp else 180.dp
        LazyRow(
            contentPadding = PaddingValues(horizontal = if (isWideScreen) 28.dp else 20.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(items, key = { "recent_${it.id}" }) { item ->
                CartoonPosterCard(
                    cartoon = item,
                    isWideScreen = isWideScreen,
                    onClick = { onSelectDetail(item) },
                    onPlay = { onPlay(item) },
                    onToggleWatchlist = { onToggleWatchlist(item) },
                    onRemoveRecent = { onRemoveItem(item.id) },
                    modifier = Modifier.width(cardWidth)
                )
            }
        }
    }
}

@Composable
fun CartoonCarouselRow(
    title: String,
    items: List<CartoonItem>,
    isWideScreen: Boolean,
    onPlay: (CartoonItem) -> Unit,
    onSelectDetail: (CartoonItem) -> Unit,
    onToggleWatchlist: (CartoonItem) -> Unit,
    sectionKey: String? = null,
    isLoadingMore: Boolean = false,
    isExhausted: Boolean = false,
    onLoadMore: (() -> Unit)? = null
) {
    Column(modifier = Modifier.padding(top = 22.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = if (isWideScreen) 28.dp else 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = title,
                color = Color.White,
                fontSize = if (isWideScreen) 18.sp else 16.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.3.sp,
                maxLines = if (isWideScreen) 1 else 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = stringResource(R.string.shorts_count, items.size),
                color = Color.White.copy(alpha = 0.5f),
                fontSize = 11.sp,
                maxLines = 1,
                softWrap = false
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        val cardWidth = if (isWideScreen) 230.dp else 180.dp
        LazyRow(
            contentPadding = PaddingValues(horizontal = if (isWideScreen) 28.dp else 20.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(items, key = { it.id }) { item ->
                CartoonPosterCard(
                    cartoon = item,
                    isWideScreen = isWideScreen,
                    onClick = { onSelectDetail(item) },
                    onPlay = { onPlay(item) },
                    onToggleWatchlist = { onToggleWatchlist(item) },
                    modifier = Modifier.width(cardWidth)
                )
            }
            if (sectionKey != null && onLoadMore != null && !isExhausted) {
                item(key = "load_more_$sectionKey") {
                    LoadMoreCarouselCard(
                        sectionKey = sectionKey,
                        isLoading = isLoadingMore,
                        isWideScreen = isWideScreen,
                        onClick = onLoadMore,
                        modifier = Modifier.width(if (isWideScreen) 186.dp else 152.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun LoadMoreCarouselCard(
    sectionKey: String,
    isLoading: Boolean,
    isWideScreen: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isFocused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.06f else 1.0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "load_more_scale"
    )
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (isFocused) RetroGold.copy(alpha = 0.18f) else CinemaDark,
        border = androidx.compose.foundation.BorderStroke(
            width = if (isFocused) 2.dp else 1.dp,
            color = if (isFocused) RetroGold else CinemaBorder
        ),
        modifier = modifier
            .height(if (isWideScreen) 196.dp else 166.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .onFocusChanged { isFocused = it.isFocused }
            .clip(RoundedCornerShape(12.dp))
            .clickable(enabled = !isLoading, onClick = onClick)
            .testTag("load_more_$sectionKey")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    color = RetroGold,
                    strokeWidth = 2.5.dp,
                    modifier = Modifier.size(30.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = stringResource(R.string.loading_more_label),
                    color = RetroGold,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            } else {
                Icon(
                    imageVector = Icons.Default.AddCircleOutline,
                    contentDescription = stringResource(R.string.load_more_title),
                    tint = RetroGold,
                    modifier = Modifier.size(34.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.load_more_title),
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.load_more_subtitle),
                    color = RetroCream.copy(alpha = 0.65f),
                    fontSize = 11.sp,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun DecadeStudioExplorerRow(
    selectedDecade: String,
    selectedStudio: String,
    isWideScreen: Boolean,
    onSelectDecade: (String) -> Unit,
    onSelectStudio: (String) -> Unit,
    onClearFilters: () -> Unit
) {
    val decades = remember {
        listOf(
            "ALL" to R.string.decade_all,
            "1920s" to R.string.decade_1920s,
            "1930s" to R.string.decade_1930s,
            "1940s" to R.string.decade_1940s,
            "1950s" to R.string.decade_1950s
        )
    }
    val studios = remember {
        listOf(
            "FLEISCHER" to R.string.studio_fleischer,
            "FAMOUS" to R.string.studio_famous,
            "SCHLESINGER" to R.string.studio_schlesinger,
            "VAN_BEUREN" to R.string.studio_van_beuren
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp, bottom = 6.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = if (isWideScreen) 28.dp else 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = stringResource(R.string.explorer_decades_label),
                color = RetroCream.copy(alpha = 0.72f),
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp
            )
            if (selectedDecade != "ALL" || selectedStudio != "ALL") {
                TextButton(
                    onClick = onClearFilters,
                    colors = ButtonDefaults.textButtonColors(contentColor = RetroGold),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("explorer_clear_filters_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Clear,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.category_clear_filter),
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("decade_studio_filter_row"),
            contentPadding = PaddingValues(horizontal = if (isWideScreen) 28.dp else 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(decades, key = { "decade_${it.first}" }) { (key, labelRes) ->
                val isSelected = selectedDecade == key && (key != "ALL" || selectedStudio == "ALL")
                ExplorerPillChip(
                    label = stringResource(labelRes),
                    selected = isSelected,
                    accentColor = RetroGold,
                    onClick = {
                        if (key == "ALL") onClearFilters() else onSelectDecade(key)
                    },
                    testTag = "decade_chip_${key.lowercase()}"
                )
            }
            items(studios, key = { "studio_${it.first}" }) { (key, labelRes) ->
                val isSelected = selectedStudio == key
                ExplorerPillChip(
                    label = stringResource(labelRes),
                    selected = isSelected,
                    accentColor = RetroRuby,
                    onClick = { onSelectStudio(key) },
                    testTag = "studio_chip_${key.lowercase()}"
                )
            }
        }
    }
}

@Composable
private fun ExplorerPillChip(
    label: String,
    selected: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    testTag: String
) {
    var focused by remember { mutableStateOf(false) }
    val bgColor = when {
        focused -> RetroGold
        selected -> accentColor.copy(alpha = 0.24f)
        else -> CinemaDark
    }
    val textColor = when {
        focused -> CinemaBlack
        selected -> if (accentColor == RetroRuby) Color.White else RetroGold
        else -> Color.White.copy(alpha = 0.88f)
    }
    val borderColor = when {
        focused -> Color.White
        selected -> accentColor
        else -> CinemaBorder
    }

    Surface(
        color = bgColor,
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(if (focused || selected) 1.5.dp else 1.dp, borderColor),
        modifier = Modifier
            .heightIn(min = 48.dp)
            .onFocusChanged { focused = it.isFocused }
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                color = textColor,
                fontSize = 12.sp,
                fontWeight = if (selected || focused) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
private fun buildDiscoveryFilterLabel(decade: String, studio: String): String {
    val parts = mutableListOf<String>()
    when (decade) {
        "1920s" -> parts.add(stringResource(R.string.decade_1920s))
        "1930s" -> parts.add(stringResource(R.string.decade_1930s))
        "1940s" -> parts.add(stringResource(R.string.decade_1940s))
        "1950s" -> parts.add(stringResource(R.string.decade_1950s))
    }
    when (studio) {
        "FLEISCHER" -> parts.add(stringResource(R.string.studio_fleischer))
        "FAMOUS" -> parts.add(stringResource(R.string.studio_famous))
        "SCHLESINGER" -> parts.add(stringResource(R.string.studio_schlesinger))
        "VAN_BEUREN" -> parts.add(stringResource(R.string.studio_van_beuren))
    }
    return parts.joinToString(" • ")
}

internal fun matchesDecadeFilter(item: CartoonItem, decade: String): Boolean {
    if (decade == "ALL") return true
    val year = Regex("(19\\d{2})").find(item.year)?.groupValues?.get(1)?.toIntOrNull()
        ?: Regex("(19\\d{2})").find(item.title)?.groupValues?.get(1)?.toIntOrNull()
        ?: return false
    return when (decade) {
        "1920s" -> year in 1920..1929
        "1930s" -> year in 1930..1939
        "1940s" -> year in 1940..1949
        "1950s" -> year in 1950..1959
        else -> true
    }
}

internal fun matchesStudioFilter(item: CartoonItem, studio: String): Boolean {
    if (studio == "ALL") return true
    val haystack = "${item.creator} ${item.title} ${item.description} ${item.category}".lowercase()
    return when (studio) {
        "FLEISCHER" -> haystack.contains("fleischer") ||
            haystack.contains("betty boop") ||
            haystack.contains("inkwell") ||
            haystack.contains("superman")
        "FAMOUS" -> haystack.contains("famous") ||
            haystack.contains("noveltoon") ||
            haystack.contains("casper") ||
            haystack.contains("herman")
        "SCHLESINGER" -> haystack.contains("schlesinger") ||
            haystack.contains("merrie melodies") ||
            haystack.contains("looney") ||
            haystack.contains("daffy") ||
            haystack.contains("porky") ||
            haystack.contains("clampett")
        "VAN_BEUREN" -> haystack.contains("van beuren") ||
            haystack.contains("aesop") ||
            haystack.contains("rainbow parade") ||
            haystack.contains("felix")
        else -> true
    }
}

@Composable
fun CartoonPosterCard(
    cartoon: CartoonItem,
    isWideScreen: Boolean,
    onClick: () -> Unit,
    onPlay: () -> Unit,
    onToggleWatchlist: () -> Unit,
    onRemoveRecent: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var isFocused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.08f else 1.0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "poster_scale"
    )

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = CinemaSurface,
        tonalElevation = if (isFocused) 12.dp else 3.dp,
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .onFocusChanged { isFocused = it.isFocused }
            .clickable(onClick = onClick)
            .border(
                width = if (isFocused) 2.5.dp else 1.dp,
                color = if (isFocused) RetroGold else CinemaBorder,
                shape = RoundedCornerShape(12.dp)
            )
            .testTag("poster_card_${cartoon.id}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // 16:9 Landscape Video Thumbnail Container
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .background(CinemaDark)
            ) {
                AsyncImage(
                    model = cartoon.thumbnailUrl,
                    contentDescription = cartoon.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                // Subtle gradient for contrast
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.55f)
                                )
                            )
                        )
                )

                // Duration badge bottom-right
                Surface(
                    color = Color.Black.copy(alpha = 0.8f),
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(6.dp)
                ) {
                    Text(
                        text = cartoon.runtime,
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                    )
                }

                // Focus action badge when focused, or Resume badge when watch progress exists
                if (isFocused) {
                    Surface(
                        color = RetroGold,
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(6.dp)
                            .testTag("preview_badge_${cartoon.id}")
                    ) {
                        Text(
                            text = stringResource(R.string.watch_now_badge),
                            color = CinemaBlack,
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.4.sp,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                        )
                    }
                } else if (cartoon.watchProgressMs > 0) {
                    Surface(
                        color = RetroRuby.copy(alpha = 0.9f),
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(6.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.resume),
                            color = Color.White,
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.5.sp,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                        )
                    }
                }

                if (cartoon.watchProgressMs > 0) {
                    val progressFraction = if (cartoon.durationMs > 0) {
                        (cartoon.watchProgressMs.toFloat() / cartoon.durationMs.toFloat()).coerceIn(0.08f, 1f)
                    } else {
                        0.35f
                    }
                    LinearProgressIndicator(
                        progress = { progressFraction },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.5.dp)
                            .align(Alignment.BottomCenter),
                        color = RetroGold,
                        trackColor = Color.White.copy(alpha = 0.25f)
                    )
                }

                // Watchlist & optional Remove from History compact circular badges top-right
                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (onRemoveRecent != null && !isWideScreen) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.68f))
                                .border(0.75.dp, Color.White.copy(alpha = 0.22f), CircleShape)
                                .clickable(onClick = onRemoveRecent)
                                .testTag("remove_recent_${cartoon.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = stringResource(R.string.remove_from_history),
                                tint = Color.White.copy(alpha = 0.9f),
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.68f))
                            .border(
                                0.75.dp,
                                if (cartoon.isFavorite) RetroGold.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.22f),
                                CircleShape
                            )
                            .then(
                                if (!isWideScreen) Modifier.clickable(onClick = onToggleWatchlist)
                                else Modifier
                            )
                    ) {
                        Icon(
                            imageVector = if (cartoon.isFavorite) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = stringResource(R.string.nav_watchlist),
                            tint = if (cartoon.isFavorite) RetroGold else Color.White,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }

                // Play hover icon in center with animated focus highlight
                val playBtnBg by animateColorAsState(
                    targetValue = if (isFocused) RetroGold else Color.Black.copy(alpha = 0.65f),
                    label = "play_btn_bg"
                )
                val playIconTint by animateColorAsState(
                    targetValue = if (isFocused) CinemaBlack else RetroGold,
                    label = "play_icon_tint"
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(if (isFocused) 42.dp else 36.dp)
                        .clip(CircleShape)
                        .background(playBtnBg)
                        .border(1.dp, RetroGold.copy(alpha = 0.65f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = stringResource(R.string.play),
                        tint = playIconTint,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            // Info below thumbnail
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 9.dp)
            ) {
                Text(
                    text = cartoon.title,
                    color = if (isFocused) RetroGold else Color.White,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(3.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = cartoon.year,
                        color = RetroGold,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = cartoon.creator.take(18),
                        color = Color.White.copy(alpha = 0.55f),
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun SearchView(
    searchQuery: String,
    searchResults: List<CartoonItem>,
    searchFallbackSuggestion: PublicDomainSuggestion? = null,
    recentSearches: List<String> = emptyList(),
    searchSortOption: SearchSortOption = SearchSortOption.RELEVANCE,
    searchDecadeFilter: String = "ALL",
    searchStudioFilter: String = "ALL",
    isSearching: Boolean,
    isWideScreen: Boolean,
    onQueryChange: (String) -> Unit,
    onSubmitHistory: (String) -> Unit = {},
    onRemoveHistory: (String) -> Unit = {},
    onClearHistory: () -> Unit = {},
    onSortChange: (SearchSortOption) -> Unit = {},
    onDecadeFilterChange: (String) -> Unit = {},
    onStudioFilterChange: (String) -> Unit = {},
    onPlay: (CartoonItem) -> Unit,
    onSelectDetail: (CartoonItem) -> Unit,
    onToggleWatchlist: (CartoonItem) -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val quickPills = listOf(
        "Superman",
        "Popeye",
        "Looney Tunes",
        "Betty Boop",
        "Casper",
        "Herman and Katnip",
        "Stone Age",
        "Colonel Bleep",
        "Felix the Cat",
        "Three Stooges"
    )
    val decadeOptions = listOf("ALL", "1920s", "1930s", "1940s", "1950s")
    val studioOptions = listOf("ALL", "FLEISCHER", "FAMOUS", "SCHLESINGER", "VAN_BEUREN")
    val displayedResults = remember(searchResults, searchSortOption, searchDecadeFilter, searchStudioFilter) {
        val filtered = searchResults.filter { item ->
            matchesDecadeFilter(item, searchDecadeFilter) && matchesStudioFilter(item, searchStudioFilter)
        }
        when (searchSortOption) {
            SearchSortOption.RELEVANCE -> filtered
            SearchSortOption.POPULAR -> filtered.sortedByDescending { it.downloads }
            SearchSortOption.OLDEST -> filtered.sortedBy {
                Regex("(19\\d{2})").find(it.year)?.groupValues?.get(1)?.toIntOrNull() ?: Int.MAX_VALUE
            }
            SearchSortOption.NEWEST -> filtered.sortedByDescending {
                Regex("(19\\d{2})").find(it.year)?.groupValues?.get(1)?.toIntOrNull() ?: Int.MIN_VALUE
            }
        }
    }
    val firstPillFocusRequester = remember { FocusRequester() }
    val tvTextFieldFocusRequester = remember { FocusRequester() }
    var isTvKeyboardActive by remember { mutableStateOf(false) }
    var tvSearchBarFocused by remember { mutableStateOf(false) }
    var voiceMicFocused by remember { mutableStateOf(false) }

    // 100% Free On-Device Android Voice Search (zero permissions required via system RecognizerIntent)
    val voiceSearchLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val matches = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val spoken = matches?.firstOrNull().orEmpty()
            if (spoken.isNotBlank()) {
                val parsedQuery = com.example.data.ai.ArchivalHistorianHelper.extractSearchKeywordsFromVoice(spoken)
                onQueryChange(parsedQuery)
                onSubmitHistory(parsedQuery)
            }
        }
    }

    val launchVoiceSearch: () -> Unit = {
        try {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_PROMPT, context.getString(R.string.voice_search_prompt))
            }
            voiceSearchLauncher.launch(intent)
        } catch (_: Exception) {
            isTvKeyboardActive = true
        }
    }

    LaunchedEffect(isWideScreen) {
        if (isWideScreen) {
            delay(280)
            try {
                firstPillFocusRequester.requestFocus()
            } catch (_: Exception) {}
        }
    }

    var tvFieldHadFocus by remember(isTvKeyboardActive) { mutableStateOf(false) }

    LaunchedEffect(isTvKeyboardActive) {
        if (isTvKeyboardActive) {
            delay(80)
            try {
                tvTextFieldFocusRequester.requestFocus()
            } catch (_: Exception) {}
        }
    }

    LaunchedEffect(Unit) {
        if (!isWideScreen && searchQuery.isNotBlank()) {
            delay(80)
            try {
                tvTextFieldFocusRequester.requestFocus()
            } catch (_: Exception) {}
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(if (isWideScreen) 28.dp else 16.dp)
    ) {
        // Search Input (on TV, activates keyboard only on D-Pad Center so Up/Down navigation never gets trapped by IME)
        if (isWideScreen && !isTvKeyboardActive) {
            Surface(
                color = CinemaDark,
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(
                    width = if (tvSearchBarFocused) 2.dp else 1.dp,
                    color = if (tvSearchBarFocused) RetroGold else CinemaBorder
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .onFocusChanged { tvSearchBarFocused = it.isFocused }
                    .clickable { isTvKeyboardActive = true }
                    .testTag("search_text_field")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(imageVector = Icons.Default.Search, contentDescription = null, tint = RetroGold)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = searchQuery.ifEmpty {
                                stringResource(R.string.search_tv_hint)
                            },
                            color = if (searchQuery.isEmpty()) Color.White.copy(alpha = 0.6f) else Color.White,
                            fontSize = 14.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { onQueryChange("") },
                                modifier = Modifier.focusProperties { canFocus = false }
                            ) {
                                Icon(imageVector = Icons.Default.Clear, contentDescription = stringResource(R.string.clear_label), tint = Color.White)
                            }
                        }
                        IconButton(
                            onClick = launchVoiceSearch,
                            modifier = Modifier
                                .onFocusChanged { voiceMicFocused = it.isFocused }
                                .testTag("voice_search_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Mic,
                                contentDescription = stringResource(R.string.voice_search),
                                tint = if (voiceMicFocused) Color.White else RetroGold
                            )
                        }
                    }
                }
            }
        } else {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onQueryChange,
                placeholder = {
                    Text(
                        text = stringResource(R.string.search_placeholder),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(
                    onSearch = {
                        if (searchQuery.isNotBlank()) onSubmitHistory(searchQuery)
                    }
                ),
                leadingIcon = {
                    Icon(imageVector = Icons.Default.Search, contentDescription = null, tint = RetroGold)
                },
                trailingIcon = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { onQueryChange("") },
                                modifier = Modifier.focusProperties { canFocus = false }
                            ) {
                                Icon(imageVector = Icons.Default.Clear, contentDescription = stringResource(R.string.clear_label), tint = Color.White)
                            }
                        }
                        IconButton(
                            onClick = launchVoiceSearch,
                            modifier = Modifier.testTag("voice_search_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Mic,
                                contentDescription = stringResource(R.string.voice_search),
                                tint = RetroGold
                            )
                        }
                    }
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = RetroGold,
                    unfocusedBorderColor = CinemaBorder,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedContainerColor = CinemaDark,
                    unfocusedContainerColor = CinemaDark
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(tvTextFieldFocusRequester)
                    .onFocusChanged { state ->
                        if (isWideScreen) {
                            if (state.hasFocus) {
                                tvFieldHadFocus = true
                            } else if (tvFieldHadFocus) {
                                isTvKeyboardActive = false
                            }
                        }
                    }
                    .testTag("search_text_field")
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Quick Suggestions (D-Pad & Touch focusable)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(quickPills) { pill ->
                val isSelected = searchQuery.equals(pill, ignoreCase = true)
                val isFirst = pill == quickPills.first()
                var pillFocused by remember { mutableStateOf(false) }
                Surface(
                    color = when {
                        isSelected -> RetroGold
                        pillFocused -> CinemaDark
                        else -> CinemaSurfaceVariant
                    },
                    contentColor = if (isSelected) CinemaBlack else Color.White,
                    shape = RoundedCornerShape(16.dp),
                    border = if (pillFocused || isSelected) {
                        androidx.compose.foundation.BorderStroke(1.5.dp, if (pillFocused) Color.White else RetroGold)
                    } else null,
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .then(if (isFirst) Modifier.focusRequester(firstPillFocusRequester) else Modifier)
                        .onFocusChanged { pillFocused = it.isFocused }
                        .clickable {
                            onQueryChange(pill)
                            onSubmitHistory(pill)
                        }
                        .testTag("search_pill_${pill.lowercase().replace(" ", "_")}")
                ) {
                    Text(
                        text = pill,
                        fontSize = 12.sp,
                        fontWeight = if (isSelected || pillFocused) FontWeight.Bold else FontWeight.Medium,
                        color = when {
                            isSelected -> CinemaBlack
                            pillFocused -> RetroGold
                            else -> Color.White
                        },
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                    )
                }
            }
        }

        // Recent Search History Chips (persisted locally on-device with smooth enter/exit animation)
        AnimatedVisibility(
            visible = recentSearches.isNotEmpty(),
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(150))
        ) {
            Column {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.History,
                            contentDescription = null,
                            tint = RetroGold,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = stringResource(R.string.search_recent_title),
                            color = Color.White.copy(alpha = 0.78f),
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    TextButton(
                        onClick = onClearHistory,
                        modifier = Modifier.testTag("search_clear_history_button")
                    ) {
                        Text(
                            text = stringResource(R.string.search_clear_history),
                            color = RetroGold,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.testTag("search_history_row")
                ) {
                    items(recentSearches, key = { "hist_$it" }) { entry ->
                    var chipFocused by remember { mutableStateOf(false) }
                    Surface(
                        color = if (chipFocused) RetroGold.copy(alpha = 0.24f) else CinemaDark,
                        shape = RoundedCornerShape(16.dp),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (chipFocused) RetroGold else CinemaBorder
                        ),
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .onFocusChanged { chipFocused = it.isFocused }
                            .clickable {
                                onQueryChange(entry)
                                onSubmitHistory(entry)
                            }
                            .testTag("search_history_chip_${entry.lowercase().replace(" ", "_")}")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(start = 12.dp, end = 6.dp, top = 4.dp, bottom = 4.dp)
                        ) {
                            Text(
                                text = entry,
                                color = Color.White.copy(alpha = 0.9f),
                                fontSize = 11.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .clickable { onRemoveHistory(entry) }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Clear,
                                    contentDescription = stringResource(R.string.clear_label),
                                    tint = Color.White.copy(alpha = 0.7f),
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }
            }
            }
        }

        // Search Sort, Decade & Studio Filter Chips
        if (searchQuery.isNotEmpty() || searchDecadeFilter != "ALL" || searchStudioFilter != "ALL") {
            Spacer(modifier = Modifier.height(10.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.testTag("search_sort_row")
            ) {
                items(SearchSortOption.entries) { option ->
                    val selected = searchSortOption == option
                    var chipFocused by remember { mutableStateOf(false) }
                    Surface(
                        color = when {
                            selected -> RetroGold
                            chipFocused -> CinemaSurfaceVariant
                            else -> CinemaDark
                        },
                        shape = RoundedCornerShape(10.dp),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            when {
                                chipFocused -> Color.White
                                selected -> RetroGold
                                else -> CinemaBorder
                            }
                        ),
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .onFocusChanged { chipFocused = it.isFocused }
                            .clickable { onSortChange(option) }
                            .testTag("search_sort_${option.name.lowercase()}")
                    ) {
                        Text(
                            text = stringResource(option.labelRes),
                            color = if (selected) CinemaBlack else Color.White.copy(alpha = 0.88f),
                            fontSize = 11.5.sp,
                            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp)
                        )
                    }
                }
                items(decadeOptions) { decade ->
                    val selected = searchDecadeFilter == decade
                    val label = when (decade) {
                        "ALL" -> stringResource(R.string.decade_all)
                        "1920s" -> stringResource(R.string.decade_1920s)
                        "1930s" -> stringResource(R.string.decade_1930s)
                        "1940s" -> stringResource(R.string.decade_1940s)
                        "1950s" -> stringResource(R.string.decade_1950s)
                        else -> decade
                    }
                    var chipFocused by remember { mutableStateOf(false) }
                    Surface(
                        color = when {
                            selected -> RetroGold.copy(alpha = 0.24f)
                            chipFocused -> CinemaSurfaceVariant
                            else -> CinemaDark
                        },
                        shape = RoundedCornerShape(10.dp),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            when {
                                chipFocused -> Color.White
                                selected -> RetroGold
                                else -> CinemaBorder
                            }
                        ),
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .onFocusChanged { chipFocused = it.isFocused }
                            .clickable { onDecadeFilterChange(decade) }
                            .testTag("search_decade_${decade.lowercase()}")
                    ) {
                        Text(
                            text = label,
                            color = if (selected) RetroGold else Color.White.copy(alpha = 0.78f),
                            fontSize = 11.5.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                        )
                    }
                }
                items(studioOptions) { studio ->
                    val selected = searchStudioFilter == studio
                    val label = when (studio) {
                        "FLEISCHER" -> stringResource(R.string.studio_fleischer)
                        "FAMOUS" -> stringResource(R.string.studio_famous)
                        "SCHLESINGER" -> stringResource(R.string.studio_schlesinger)
                        "VAN_BEUREN" -> stringResource(R.string.studio_van_beuren)
                        else -> stringResource(R.string.studio_all)
                    }
                    var chipFocused by remember { mutableStateOf(false) }
                    Surface(
                        color = when {
                            selected -> RetroGold.copy(alpha = 0.24f)
                            chipFocused -> CinemaSurfaceVariant
                            else -> CinemaDark
                        },
                        shape = RoundedCornerShape(10.dp),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            when {
                                chipFocused -> Color.White
                                selected -> RetroGold
                                else -> CinemaBorder
                            }
                        ),
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .onFocusChanged { chipFocused = it.isFocused }
                            .clickable { onStudioFilterChange(studio) }
                            .testTag("search_studio_${studio.lowercase()}")
                    ) {
                        Text(
                            text = label,
                            color = if (selected) RetroGold else Color.White.copy(alpha = 0.78f),
                            fontSize = 11.5.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Smart Public Domain Vault Notice when user searches for copyrighted studio franchises
        if (searchFallbackSuggestion != null) {
            Surface(
                color = CinemaDark,
                shape = RoundedCornerShape(14.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, RetroGold.copy(alpha = 0.5f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 14.dp)
                    .testTag("search_public_domain_notice")
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Public,
                            contentDescription = null,
                            tint = RetroGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.search_pd_vault_title),
                            color = RetroGold,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.search_pd_vault_body, searchFallbackSuggestion.matchedFranchiseLabel),
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(searchFallbackSuggestion.recommendedQueries) { recQuery ->
                            var recFocused by remember { mutableStateOf(false) }
                            Surface(
                                color = if (recFocused) RetroGold else RetroGold.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(16.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, RetroGold),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .onFocusChanged { recFocused = it.isFocused }
                                    .clickable { onQueryChange(recQuery) }
                                    .testTag("search_pd_rec_${recQuery.lowercase().replace(" ", "_")}")
                            ) {
                                Text(
                                    text = recQuery,
                                    color = if (recFocused) CinemaBlack else RetroGold,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Search Results State
        if (isSearching) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = RetroGold)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = stringResource(R.string.searching_archive),
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 13.sp
                    )
                }
            }
        } else if (displayedResults.isEmpty() && (searchQuery.isNotEmpty() || searchDecadeFilter != "ALL" || searchStudioFilter != "ALL")) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = if (searchQuery.isNotBlank()) {
                        stringResource(R.string.no_cartoons_found, searchQuery)
                    } else {
                        stringResource(R.string.search_empty_pd_hint)
                    },
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
                if (searchQuery.isNotBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.search_empty_pd_hint),
                        color = Color.White.copy(alpha = 0.6f),
                        fontSize = 12.sp
                    )
                }
            }
        } else if (displayedResults.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 40.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.Tv,
                    contentDescription = null,
                    tint = RetroGold.copy(alpha = 0.4f),
                    modifier = Modifier.size(64.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = stringResource(R.string.stream_thousands_title),
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.stream_thousands_subtitle),
                    color = Color.White.copy(alpha = 0.6f),
                    fontSize = 13.sp
                )
            }
        } else {
            Text(
                text = stringResource(R.string.titles_found, displayedResults.size),
                color = RetroGold,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = if (isWideScreen) 220.dp else 150.dp),
                contentPadding = PaddingValues(bottom = 32.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(displayedResults, key = { it.id }) { item ->
                    CartoonPosterCard(
                        cartoon = item,
                        isWideScreen = isWideScreen,
                        onClick = { onSelectDetail(item) },
                        onPlay = { onPlay(item) },
                        onToggleWatchlist = { onToggleWatchlist(item) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun SeriesCarouselRow(
    title: String,
    seriesList: List<CartoonSeries>,
    isWideScreen: Boolean,
    onOpenSeries: (CartoonSeries) -> Unit,
    onPlaySeriesMarathon: (CartoonSeries) -> Unit,
    onToggleFavoriteSeries: (CartoonSeries) -> Unit,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    sectionTestTag: String
) {
    val horizontalPad = if (isWideScreen) 28.dp else 20.dp
    val cardWidth = if (isWideScreen) 270.dp else 224.dp

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 20.dp)
            .testTag(sectionTestTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = horizontalPad),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = title,
                color = Color.White,
                fontSize = if (isWideScreen) 18.sp else 16.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.3.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (actionLabel != null && onActionClick != null) {
                var seeAllFocused by remember { mutableStateOf(false) }
                TextButton(
                    onClick = onActionClick,
                    colors = ButtonDefaults.textButtonColors(contentColor = RetroGold),
                    border = if (seeAllFocused) androidx.compose.foundation.BorderStroke(1.5.dp, RetroGold) else null,
                    modifier = Modifier
                        .onFocusChanged { seeAllFocused = it.isFocused }
                        .testTag("${sectionTestTag}_see_all")
                ) {
                    Text(
                        text = actionLabel,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = stringResource(R.string.series_count_label, seriesList.size),
                    color = Color.White.copy(alpha = 0.5f),
                    fontSize = 11.sp,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        LazyRow(
            contentPadding = PaddingValues(horizontal = horizontalPad),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(seriesList, key = { "${sectionTestTag}_${it.id}" }) { series ->
                CartoonSeriesCard(
                    series = series,
                    isWideScreen = isWideScreen,
                    onOpenSeries = { onOpenSeries(series) },
                    onPlayMarathon = { onPlaySeriesMarathon(series) },
                    onToggleFavorite = { onToggleFavoriteSeries(series) },
                    modifier = Modifier.width(cardWidth)
                )
            }
        }
    }
}

