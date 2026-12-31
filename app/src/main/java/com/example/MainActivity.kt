package com.example

import com.example.review.InAppReviewAndShareManager

import com.example.update.InAppUpdateController
import com.example.update.InAppUpdateHost

import android.app.PictureInPictureParams
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import android.util.Rational
import android.view.WindowManager
import java.io.ByteArrayOutputStream
import java.io.IOException
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.example.data.backup.LibraryBackupManager
import com.example.data.local.SmartPlaylistsEngine
import com.example.ui.RetroToonViewModel
import com.example.ui.detail.CartoonDetailDialog
import com.example.ui.donation.DonationDialog
import com.example.ui.engagement.SuggestionDialog
import com.example.ui.family.BedtimeLockDialog
import com.example.ui.family.ParentalPinDialog
import com.example.ui.favorites.SeriesCollectionDialog
import com.example.ui.home.HomeScreen
import com.example.ui.onboarding.WelcomeGuideDialog
import com.example.ui.player.RetroPlayerScreen
import com.example.ui.playlists.AddToPlaylistDialog
import com.example.ui.playlists.CreatePlaylistDialog
import com.example.ui.playlists.PlaylistDetailDialog
import com.example.ui.settings.SettingsDialog
import com.example.ui.splash.RetroSplashScreen
import com.example.ui.theme.RetroToonTheme

class MainActivity : ComponentActivity() {
    private lateinit var inAppReviewAndShareManager: InAppReviewAndShareManager

    private lateinit var inAppUpdateController: InAppUpdateController

    private val inAppUpdateLauncher = registerForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        inAppUpdateController.handleActivityResult(result.resultCode)
    }


    private val viewModel: RetroToonViewModel by viewModels()

    @Volatile
    private var isKeepScreenAwakeActive: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        inAppReviewAndShareManager = InAppReviewAndShareManager(this).also {
            it.recordAppLaunch()
        }
        inAppUpdateController = InAppUpdateController(this).also {
            it.attach(inAppUpdateLauncher)
        }
        inAppUpdateController.checkForUpdates(manual = false, autoLaunchFlow = true)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.parseColor("#09080D"))
        )
        if (savedInstanceState == null) {
            handleDeepLinkIntent(intent)
        }
        setContent {
            InAppUpdateHost(controller = inAppUpdateController) {

            RetroToonTheme {
                RetroToonApp(
                    viewModel = viewModel,
                    onEnterPip = { enterPipMode() },
                    onToggleOrientation = { toggleOrientation() },
                    onResetOrientation = { resetOrientationIfMobile() },
                    onKeepScreenAwakeChanged = { awake -> updateKeepScreenAwake(awake) }
                )
            }
        
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleDeepLinkIntent(intent)
    }

    private fun handleDeepLinkIntent(intent: Intent?) {
        val data = intent?.data ?: return
        if (intent.action == Intent.ACTION_VIEW &&
            data.scheme == "retrotoon" &&
            data.host == "play"
        ) {
            val cartoonId = data.getQueryParameter("id")
            if (!cartoonId.isNullOrBlank()) {
                viewModel.handleDeepLinkCartoonId(cartoonId)
            }
        }
    }

    internal fun updateKeepScreenAwake(awake: Boolean) {
        isKeepScreenAwakeActive = awake
        applyWindowKeepScreenOn(awake)
    }

    private fun applyWindowKeepScreenOn(keepOn: Boolean) {
        if (keepOn) {
            window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            window?.decorView?.keepScreenOn = true
        } else {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            window?.decorView?.keepScreenOn = false
        }
    }

    override fun onResume() {
        super.onResume()
        if (::inAppUpdateController.isInitialized) inAppUpdateController.resumeStalledUpdateIfNeeded()
        val shouldKeepAwake = isKeepScreenAwakeActive && viewModel.uiState.value.playingItem != null
        applyWindowKeepScreenOn(shouldKeepAwake)
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            val shouldKeepAwake = isKeepScreenAwakeActive && viewModel.uiState.value.playingItem != null
            applyWindowKeepScreenOn(shouldKeepAwake)
        }
    }

    private fun toggleOrientation() {
        val currentOrientation = resources.configuration.orientation
        requestedOrientation = if (currentOrientation == Configuration.ORIENTATION_LANDSCAPE) {
            ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        } else {
            ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        }
    }

    private fun resetOrientationIfMobile() {
        if (!packageManager.hasSystemFeature(PackageManager.FEATURE_LEANBACK) &&
            requestedOrientation != ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        ) {
            requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
    }

    private fun enterPipMode() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            try {
                val params = PictureInPictureParams.Builder()
                    .setAspectRatio(Rational(16, 9))
                    .build()
                enterPictureInPictureMode(params)
            } catch (_: Exception) {}
        }
    }

    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        if (viewModel.uiState.value.playingItem != null) {
            enterPipMode()
        }
    }

    override fun onPictureInPictureModeChanged(
        isInPictureInPictureMode: Boolean,
        newConfig: Configuration
    ) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)
        viewModel.setInPipMode(isInPictureInPictureMode)
        if (!isInPictureInPictureMode && isKeepScreenAwakeActive && viewModel.uiState.value.playingItem != null) {
            applyWindowKeepScreenOn(true)
        }
    }

    override fun onStart() {
        super.onStart()
        if (::inAppUpdateController.isInitialized) inAppUpdateController.onStart()
    }

    override fun onStop() {
        if (::inAppUpdateController.isInitialized) inAppUpdateController.onStop()
        super.onStop()
    }

    override fun onDestroy() {
        if (::inAppUpdateController.isInitialized) inAppUpdateController.onDestroy()
        super.onDestroy()
    }
}

@Composable
fun RetroToonApp(
    viewModel: RetroToonViewModel,
    onEnterPip: () -> Unit,
    onToggleOrientation: () -> Unit,
    onResetOrientation: () -> Unit = {},
    onKeepScreenAwakeChanged: (Boolean) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val coroutineScope = rememberCoroutineScope()

    val exportBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            coroutineScope.launch {
                val ok = try {
                    withContext(Dispatchers.IO) {
                        val json = viewModel.exportLibraryBackupJson()
                        val out = context.contentResolver.openOutputStream(uri, "wt")
                            ?: throw IOException("Cannot open output stream")
                        out.use { it.write(json.toByteArray(Charsets.UTF_8)) }
                    }
                    true
                } catch (_: Exception) {
                    false
                }
                if (ok) {
                    viewModel.showBackupExportSuccessToast()
                } else {
                    viewModel.showBackupExportErrorToast()
                }
            }
        }
    }

    val importBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            coroutineScope.launch {
                val json = try {
                    withContext(Dispatchers.IO) {
                        val maxBytes = 10 * 1024 * 1024 // 10 MB safety cap
                        val input = context.contentResolver.openInputStream(uri)
                            ?: throw IOException("Cannot open input stream")
                        input.use { stream ->
                            val buffer = ByteArray(8192)
                            val out = ByteArrayOutputStream()
                            var total = 0
                            while (true) {
                                val read = stream.read(buffer)
                                if (read == -1) break
                                total += read
                                if (total > maxBytes) {
                                    throw IOException("Backup file exceeds maximum allowed size")
                                }
                                out.write(buffer, 0, read)
                            }
                            out.toString(Charsets.UTF_8.name())
                        }
                    }
                } catch (_: Exception) {
                    ""
                }
                viewModel.importLibraryBackupJson(json)
            }
        }
    }

    // Ensure screen-awake lock clears cleanly whenever playback exits
    LaunchedEffect(uiState.playingItem == null) {
        if (uiState.playingItem == null) {
            onKeepScreenAwakeChanged(false)
            onResetOrientation()
        }
    }

    // Automatically dismiss any open IME keyboard when opening dialogs, starting video, or leaving Search
    LaunchedEffect(
        uiState.showDonationDialog,
        uiState.showSettingsDialog,
        uiState.selectedDetailItem != null,
        uiState.selectedSeries != null,
        uiState.selectedPlaylistId != null,
        uiState.playingItem != null,
        uiState.currentTab
    ) {
        if (uiState.showDonationDialog ||
            uiState.showSettingsDialog ||
            uiState.selectedDetailItem != null ||
            uiState.selectedSeries != null ||
            uiState.selectedPlaylistId != null ||
            uiState.playingItem != null ||
            (uiState.currentTab != "search" && !uiState.showCreatePlaylistDialog && uiState.playlistPickerItem == null)
        ) {
            keyboardController?.hide()
        }
    }

    Crossfade(
        targetState = uiState.isSplashVisible,
        animationSpec = tween(550),
        label = "splash_crossfade"
    ) { isSplash ->
        if (isSplash) {
            RetroSplashScreen(
                onFinished = { viewModel.dismissSplash() }
            )
        } else {
            Box(modifier = Modifier.fillMaxSize()) {
                if (uiState.playingItem != null) {
                    RetroPlayerScreen(
                        cartoon = uiState.playingItem!!,
                        upNextCartoon = uiState.upNextItem,
                        playbackQueue = uiState.playbackQueue,
                        playbackQueueIndex = uiState.playbackQueueIndex,
                        playbackQueueLabel = uiState.playbackQueueLabel,
                        activeLiveChannel = uiState.activeLiveChannel,
                        liveChannels = uiState.liveChannels,
                        liveStartOffsetMs = uiState.liveStartOffsetMs,
                        onTuneLiveChannel = { viewModel.tuneLiveChannel(it) },
                        streamUrl = uiState.resolvedStreamUrl,
                        subtitleUrl = uiState.resolvedSubtitleUrl,
                        hasAlternativeStream = uiState.candidateStreamUrls.size > 1,
                        isResolving = uiState.isResolvingStream,
                        isInPipMode = uiState.isInPipMode,
                        filmEffect = uiState.filmEffect,
                        aspectMode = uiState.aspectMode,
                        autoPlayMarathon = uiState.autoPlayMarathon,
                        defaultCaptionsEnabled = uiState.defaultCaptionsEnabled,
                        isKidsModeActive = uiState.kidsSafeSettings.isEnabled,
                        sleepTimerMode = uiState.sleepTimerMode,
                        sleepTimerRemainingMs = uiState.sleepTimerRemainingMs,
                        playbackSpeed = uiState.playbackSpeed,
                        subtitleSize = uiState.subtitleSize,
                        subtitleStyle = uiState.subtitleStyle,
                        onSelectPlaybackSpeed = { viewModel.setPlaybackSpeed(it) },
                        onSelectSubtitleSize = { viewModel.setSubtitleSize(it) },
                        onSelectSubtitleStyle = { viewModel.setSubtitleStyle(it) },
                        onSelectSleepTimer = { viewModel.setSleepTimer(it) },
                        onSleepTimerExpired = { viewModel.onSleepTimerExpired() },
                        onJumpToQueueIndex = { viewModel.jumpToQueueIndex(it) },
                        onMoveQueueItem = { fromIdx, toIdx -> viewModel.moveQueueItem(fromIdx, toIdx) },
                        onRemoveQueueItem = { viewModel.removeFromQueue(it) },
                        onClose = { viewModel.closePlayer() },
                        onPlayNext = { viewModel.playNext() },
                        onSkipUpNext = { viewModel.skipUpNextAndPlayAfter() },
                        onWatchTimeTickMs = { delta -> viewModel.recordPlaybackTimeTick(delta) },
                        onChannelSurf = { delta -> viewModel.surfLiveChannel(delta) },
                        onEffectChange = { viewModel.setFilmEffect(it) },
                        onAspectChange = { viewModel.setAspectMode(it) },
                        onSaveProgress = { id, pos, dur -> viewModel.saveProgress(id, pos, dur) },
                        onEnterPip = onEnterPip,
                        onRetryStream = { viewModel.retryStreamWithAlternative() },
                        onToggleOrientation = onToggleOrientation,
                        onOpenDonation = { viewModel.openDonationDialog() },
                        onKeepScreenAwakeChanged = onKeepScreenAwakeChanged,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Scaffold(
                        contentWindowInsets = WindowInsets(0, 0, 0, 0),
                        modifier = Modifier.fillMaxSize()
                    ) { _ ->
                        HomeScreen(
                            uiState = uiState,
                            onTabSelected = { viewModel.selectTab(it) },
                            onCategoryFilterSelected = { viewModel.setCategoryFilter(it) },
                            onPlay = { viewModel.playItem(it) },
                            onTuneLiveChannel = { viewModel.tuneLiveChannel(it) },
                            onSelectDetail = { viewModel.selectDetail(it) },
                            onToggleWatchlist = { viewModel.toggleWatchlist(it) },
                            onOpenSeries = { viewModel.openSeries(it) },
                            onPlaySeriesMarathon = { viewModel.playSeriesMarathon(it) },
                            onToggleFavoriteSeries = { viewModel.toggleFavoriteSeries(it) },
                            onPlayFavoritesMarathon = { viewModel.playFavoritesMarathon() },
                            onSetHero = { viewModel.setHero(it) },
                            onSearchQueryChanged = { viewModel.onSearchQueryChanged(it) },
                            onSubmitSearchHistory = { viewModel.submitSearchHistory(it) },
                            onRemoveSearchHistory = { viewModel.removeSearchHistory(it) },
                            onClearSearchHistory = { viewModel.clearSearchHistory() },
                            onSearchSortChanged = { viewModel.setSearchSortOption(it) },
                            onSearchDecadeChanged = { viewModel.setSearchDecadeFilter(it) },
                            onSearchStudioChanged = { viewModel.setSearchStudioFilter(it) },
                            onClearRecentlyWatched = { viewModel.clearRecentlyWatched() },
                            onRemoveRecentlyWatched = { viewModel.removeRecentlyWatched(it) },
                            onShufflePlay = { viewModel.playRandomShuffle() },
                            onOpenDonation = { viewModel.openDonationDialog() },
                            onDismissDonationBanner = { viewModel.dismissHomeDonationBanner() },
                            onRetryLoadCatalog = { viewModel.retryLoadCatalog() },
                            onPlayOfflineDownload = { viewModel.playOfflineDownload(it) },
                            onPlayOfflineMarathon = { viewModel.playOfflineMarathon() },
                            onRetryDownload = { viewModel.retryDownload(it) },
                            onCancelDownload = { viewModel.cancelDownload(it) },
                            onDeleteDownload = { viewModel.deleteDownload(it) },
                            onOpenSettings = { viewModel.requestOpenSettings() },
                            onDecadeFilterSelected = { viewModel.setDecadeFilter(it) },
                            onStudioFilterSelected = { viewModel.setStudioFilter(it) },
                            onClearDiscoveryFilters = { viewModel.clearDiscoveryFilters() },
                            onLoadMoreSection = { viewModel.loadMoreForSection(it) },
                            onOpenPlaylist = { viewModel.openPlaylistDetail(it.id) },
                            onPlayPlaylist = { viewModel.playPlaylist(it) },
                            onCreatePlaylist = { viewModel.openCreatePlaylistDialog() },
                            onQuickCreatePresetPlaylist = { name, iconKey ->
                                viewModel.createPlaylist(name = name, iconKey = iconKey)
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }

                // Series Collection Modal Dialog
                if (uiState.playingItem == null) {
                    uiState.selectedSeries?.let { series ->
                        SeriesCollectionDialog(
                            series = series,
                            episodes = uiState.selectedSeriesEpisodes,
                            onDismiss = { viewModel.closeSeries() },
                            onPlayEpisode = { viewModel.playItem(it) },
                            onPlayMarathon = { viewModel.playSeriesMarathon(it) },
                            onToggleFavoriteSeries = { viewModel.toggleFavoriteSeries(it) },
                            onToggleWatchlist = { viewModel.toggleWatchlist(it) }
                        )
                    }
                }

                // Details Modal Dialog
                if (uiState.playingItem == null && uiState.selectedSeries == null && uiState.selectedPlaylist == null) {
                    uiState.selectedDetailItem?.let { detailItem ->
                        val downloadRecord = uiState.downloadedItems.firstOrNull { it.id == detailItem.id }
                        CartoonDetailDialog(
                            cartoon = detailItem,
                            relatedSeries = viewModel.resolveSeriesForItem(detailItem),
                            downloadRecord = downloadRecord,
                            isKidsModeActive = uiState.kidsSafeSettings.isEnabled,
                            onDismiss = { viewModel.selectDetail(null) },
                            onPlay = { viewModel.playItem(it) },
                            onToggleWatchlist = { viewModel.toggleWatchlist(it) },
                            onToggleFavoriteSeries = { viewModel.toggleFavoriteSeries(it) },
                            onDownload = { viewModel.downloadCartoon(it) },
                            onCancelDownload = { downloadRecord?.let { viewModel.cancelDownload(it) } },
                            onDeleteDownload = { downloadRecord?.let { viewModel.deleteDownload(it) } },
                            onCopyStreamUrl = { viewModel.copyStreamUrl(it) },
                            onAddToPlaylist = { viewModel.openAddToPlaylistPicker(it) },
                            onQueuePlayNext = { viewModel.queuePlayNext(it) }
                        )
                    }
                }

                // Custom & Smart Playlist Detail Modal
                if (uiState.playingItem == null) {
                    uiState.selectedPlaylist?.let { playlist ->
                        PlaylistDetailDialog(
                            playlist = playlist,
                            isReadOnly = SmartPlaylistsEngine.isSmartPlaylistId(playlist.id),
                            onPlayAll = { viewModel.playPlaylist(playlist, startIndex = 0, shuffle = false) },
                            onShufflePlay = { viewModel.playPlaylist(playlist, startIndex = 0, shuffle = true) },
                            onPlayFromIndex = { index -> viewModel.playPlaylist(playlist, startIndex = index, shuffle = false) },
                            onMoveItem = { cartoonId, moveUp -> viewModel.moveCartoonInPlaylist(playlist.id, cartoonId, moveUp) },
                            onRemoveItem = { cartoonId -> viewModel.removeCartoonFromPlaylist(playlist.id, cartoonId) },
                            onDeletePlaylist = { viewModel.deletePlaylist(playlist) },
                            onDismiss = { viewModel.closePlaylistDetail() }
                        )
                    }
                }

                // Add to Playlist Picker Dialog
                if (uiState.playingItem == null) {
                    uiState.playlistPickerItem?.let { pickerItem ->
                        AddToPlaylistDialog(
                            cartoon = pickerItem,
                            playlists = uiState.customPlaylists,
                            onTogglePlaylist = { playlist -> viewModel.toggleCartoonInPlaylist(playlist, pickerItem) },
                            onCreateNewAndAdd = { name, iconKey ->
                                viewModel.createPlaylist(name = name, iconKey = iconKey, initialItem = pickerItem)
                            },
                            onDismiss = { viewModel.closeAddToPlaylistPicker() }
                        )
                    }
                }

                // Standalone Create Playlist Dialog
                if (uiState.playingItem == null && uiState.showCreatePlaylistDialog) {
                    CreatePlaylistDialog(
                        onCreate = { name, iconKey -> viewModel.createPlaylist(name = name, iconKey = iconKey) },
                        onDismiss = { viewModel.closeCreatePlaylistDialog() }
                    )
                }

                // Settings Hub Dialog
                if (uiState.showSettingsDialog) {
                    SettingsDialog(
                        filmEffect = uiState.filmEffect,
                        aspectMode = uiState.aspectMode,
                        autoPlayMarathon = uiState.autoPlayMarathon,
                        defaultCaptionsEnabled = uiState.defaultCaptionsEnabled,
                        sleepTimerMode = uiState.sleepTimerMode,
                        sleepTimerRemainingMs = uiState.sleepTimerRemainingMs,
                        completedDownloadsCount = uiState.completedDownloadsCount,
                        completedDownloadsBytes = uiState.completedDownloadsBytes,
                        wifiOnlyDownloads = uiState.wifiOnlyDownloads,
                        downloadStorageCapMb = uiState.downloadStorageCapMb,
                        recentlyWatchedCount = uiState.recentlyWatchedList.size,
                        isSupporter = uiState.isSupporter,
                        kidsSafeSettings = uiState.kidsSafeSettings,
                        playbackSpeed = uiState.playbackSpeed,
                        subtitleSize = uiState.subtitleSize,
                        subtitleStyle = uiState.subtitleStyle,
                        onSelectFilmEffect = { viewModel.setDefaultFilmEffect(it) },
                        onSelectAspectMode = { viewModel.setDefaultAspectMode(it) },
                        onSelectPlaybackSpeed = { viewModel.setPlaybackSpeed(it) },
                        onSelectSubtitleSize = { viewModel.setSubtitleSize(it) },
                        onSelectSubtitleStyle = { viewModel.setSubtitleStyle(it) },
                        onToggleAutoPlayMarathon = { viewModel.setAutoPlayMarathon(it) },
                        onToggleDefaultCaptions = { viewModel.setDefaultCaptionsEnabled(it) },
                        onToggleWifiOnlyDownloads = { viewModel.setWifiOnlyDownloads(it) },
                        onSelectDownloadStorageCap = { viewModel.setDownloadStorageCapMb(it) },
                        onSelectSleepTimer = { viewModel.setSleepTimer(it) },
                        onRequestToggleKidsMode = { viewModel.requestToggleKidsMode() },
                        onRequestSetOrChangePin = { viewModel.requestSetOrChangePin() },
                        onSelectDailyWatchLimit = { viewModel.setDailyWatchLimit(it) },
                        onRequestResetDailyWatchTime = { viewModel.requestResetDailyWatchTime() },
                        onClearAllDownloads = { viewModel.clearAllOfflineDownloads() },
                        onRefreshCatalog = { viewModel.clearCatalogCacheAndRefresh() },
                        onClearWatchHistory = { viewModel.clearRecentlyWatchedWithFeedback() },
                        onExportBackup = {
                            try {
                                exportBackupLauncher.launch(LibraryBackupManager.DEFAULT_BACKUP_FILENAME)
                            } catch (_: ActivityNotFoundException) {
                                viewModel.showBackupExportErrorToast()
                            }
                        },
                        onImportBackup = {
                            try {
                                importBackupLauncher.launch(arrayOf("application/json", "text/*"))
                            } catch (_: ActivityNotFoundException) {
                                viewModel.importLibraryBackupJson("")
                            }
                        },
                        onShowWelcomeGuide = { viewModel.openWelcomeGuide() },
                        onOpenDonation = { viewModel.openDonationDialog() },
                        onDismiss = { viewModel.closeSettingsDialog() }
                    )
                }

                // First-run & replayable TV + Mobile Welcome Guide
                if (uiState.showWelcomeGuide && uiState.playingItem == null) {
                    WelcomeGuideDialog(
                        onDismiss = { viewModel.dismissWelcomeGuide(markSeen = true) }
                    )
                }

                // Bedtime Lock Overlay (Kids Safe Mode daily limit reached)
                if (uiState.showBedtimeLockDialog) {
                    BedtimeLockDialog(
                        settings = uiState.kidsSafeSettings,
                        onRequestBonusMinutes = { viewModel.requestParentUnlockFromBedtime() },
                        onRequestDisableKidsMode = { viewModel.requestToggleKidsMode() },
                        onDismiss = { viewModel.dismissBedtimeLockDialog() }
                    )
                }

                // Parental 4-Digit PIN Dialog (renders above Settings/Bedtime dialogs)
                uiState.activePinPurpose?.let { purpose ->
                    ParentalPinDialog(
                        purpose = purpose,
                        onPinSubmitted = { pin -> viewModel.onPinEntered(pin) },
                        onDismiss = { viewModel.dismissPinDialog() }
                    )
                }

                // Donation Dialog (suppressed in Kids Safe Mode)
                if (uiState.showDonationDialog && !uiState.kidsSafeSettings.isEnabled) {
                    DonationDialog(
                        donationManager = viewModel.donationManager,
                        isSupporter = uiState.isSupporter,
                        onSupporterStatusUpdated = { viewModel.onSupporterStatusUpdated(it) },
                        onDismiss = { viewModel.closeDonationDialog() }
                    )
                }

                // Smart Suggestion Dialog (suppressed in Kids Safe Mode or while welcome guide is open)
                if (!uiState.kidsSafeSettings.isEnabled &&
                    !uiState.showWelcomeGuide &&
                    uiState.playingItem == null &&
                    uiState.selectedDetailItem == null &&
                    uiState.selectedSeries == null &&
                    uiState.selectedPlaylist == null &&
                    uiState.playlistPickerItem == null &&
                    !uiState.showCreatePlaylistDialog &&
                    !uiState.showSettingsDialog &&
                    !uiState.showDonationDialog &&
                    !uiState.showBedtimeLockDialog &&
                    uiState.activePinPurpose == null
                ) {
                    uiState.activeSuggestion?.let { suggestion ->
                        SuggestionDialog(
                            suggestion = suggestion,
                            onPrimaryAction = { viewModel.onSuggestionPrimary() },
                            onSecondaryAction = { viewModel.onSuggestionSecondary() },
                            onNeverShowAgain = { viewModel.onSuggestionNever() },
                            onDismiss = { viewModel.dismissSuggestion() }
                        )
                    }
                }
            }
        }
    }
}
