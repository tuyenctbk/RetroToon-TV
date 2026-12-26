package com.example.ui.player

import android.app.Activity
import android.content.Context
import android.net.Uri
import android.view.KeyEvent
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.FrameLayout
import androidx.activity.compose.BackHandler
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ClosedCaption
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.HighQuality
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.MovieFilter
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PictureInPicture
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.pointer.pointerInput
import android.content.ContextWrapper
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.Tracks
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.audio.AudioSink
import androidx.media3.exoplayer.audio.DefaultAudioSink
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.CaptionStyleCompat
import androidx.media3.ui.PlayerView
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Subtitles
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import com.example.data.ai.CartoonTriviaAiService
import com.example.data.ai.DidYouKnowFact
import com.example.data.live.LiveTvChannel
import com.example.data.model.CartoonItem
import com.example.data.settings.PlaybackSpeedOption
import com.example.data.settings.SleepTimerMode
import com.example.data.settings.SubtitleSizeOption
import com.example.data.settings.SubtitleStyleOption
import com.example.playback.RetroPlaybackService
import com.example.ui.AspectMode
import com.example.ui.FilmEffect
import com.example.ui.settings.formatSleepTimerBadge
import com.example.ui.settings.formatSleepTimerCountdown
import com.example.ui.theme.CinemaBlack
import com.example.ui.theme.CinemaBorder
import com.example.ui.theme.CinemaDark
import com.example.ui.theme.CinemaSurface
import com.example.ui.theme.CinemaSurfaceVariant
import com.example.ui.theme.RetroCream
import com.example.ui.theme.RetroGold
import com.example.ui.theme.RetroRuby
import kotlinx.coroutines.delay

@OptIn(UnstableApi::class)
@Composable
fun RetroPlayerScreen(
    cartoon: CartoonItem,
    upNextCartoon: CartoonItem? = null,
    playbackQueue: List<CartoonItem> = emptyList(),
    playbackQueueIndex: Int = 0,
    playbackQueueLabel: String? = null,
    activeLiveChannel: LiveTvChannel? = null,
    liveChannels: List<LiveTvChannel> = emptyList(),
    liveStartOffsetMs: Long = 0L,
    onTuneLiveChannel: (LiveTvChannel) -> Unit = {},
    streamUrl: String?,
    subtitleUrl: String? = null,
    hasAlternativeStream: Boolean = false,
    isResolving: Boolean,
    isInPipMode: Boolean,
    filmEffect: FilmEffect,
    aspectMode: AspectMode,
    autoPlayMarathon: Boolean = true,
    defaultCaptionsEnabled: Boolean = true,
    isKidsModeActive: Boolean = false,
    sleepTimerMode: SleepTimerMode = SleepTimerMode.OFF,
    sleepTimerRemainingMs: Long = 0L,
    playbackSpeed: PlaybackSpeedOption = PlaybackSpeedOption.SPEED_100,
    subtitleSize: SubtitleSizeOption = SubtitleSizeOption.NORMAL,
    subtitleStyle: SubtitleStyleOption = SubtitleStyleOption.CLASSIC_YELLOW,
    onSelectPlaybackSpeed: (PlaybackSpeedOption) -> Unit = {},
    onSelectSubtitleSize: (SubtitleSizeOption) -> Unit = {},
    onSelectSubtitleStyle: (SubtitleStyleOption) -> Unit = {},
    onSelectSleepTimer: (SleepTimerMode) -> Unit = {},
    onSleepTimerExpired: () -> Unit = {},
    onJumpToQueueIndex: (Int) -> Unit = {},
    onMoveQueueItem: (Int, Int) -> Unit = { _, _ -> },
    onRemoveQueueItem: (Int) -> Unit = {},
    onClose: () -> Unit,
    onPlayNext: () -> Unit,
    onSkipUpNext: () -> Unit = {},
    onWatchTimeTickMs: (Long) -> Unit = {},
    onChannelSurf: (Int) -> Unit = {},
    onEffectChange: (FilmEffect) -> Unit,
    onAspectChange: (AspectMode) -> Unit,
    onSaveProgress: (String, Long, Long) -> Unit,
    onEnterPip: () -> Unit,
    onRetryStream: () -> Unit,
    onToggleOrientation: () -> Unit,
    onOpenDonation: () -> Unit = {},
    onKeepScreenAwakeChanged: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val hostView = LocalView.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val isTelevision = remember(context) {
        context.packageManager.hasSystemFeature(android.content.pm.PackageManager.FEATURE_LEANBACK)
    }
    val isOfflinePlayback = remember(streamUrl) {
        streamUrl?.startsWith("file://") == true || streamUrl?.startsWith("content://") == true
    }
    val focusRequester = remember { FocusRequester() }
    val filmEffectFocusRequester = remember { FocusRequester() }
    val nextShortFocusRequester = remember { FocusRequester() }
    val playNextBannerFocusRequester = remember { FocusRequester() }
    val queueDrawerFocusRequester = remember { FocusRequester() }
    var isRootPlayerFocused by remember { mutableStateOf(false) }

    val isLiveTvMode = activeLiveChannel != null
    val latestCartoon by rememberUpdatedState(cartoon)
    val latestIsLiveTvMode by rememberUpdatedState(isLiveTvMode)
    val latestAspectMode by rememberUpdatedState(aspectMode)
    val latestOnAspectChange by rememberUpdatedState(onAspectChange)
    val latestOnChannelSurf by rememberUpdatedState(onChannelSurf)
    val latestSleepTimerMode by rememberUpdatedState(sleepTimerMode)
    val latestOnKeepScreenAwakeChanged by rememberUpdatedState(onKeepScreenAwakeChanged)
    val latestOnPlayNext by rememberUpdatedState(onPlayNext)
    val latestOnSaveProgress by rememberUpdatedState(onSaveProgress)
    val latestOnRetryStream by rememberUpdatedState(onRetryStream)
    val latestHasAlternativeStream by rememberUpdatedState(hasAlternativeStream)
    val latestOnSleepTimerExpired by rememberUpdatedState(onSleepTimerExpired)
    val latestOnWatchTimeTickMs by rememberUpdatedState(onWatchTimeTickMs)
    val latestIsResolving by rememberUpdatedState(isResolving)
    val latestStreamUrl by rememberUpdatedState(streamUrl)
    var showSleepTimerPanel by remember { mutableStateOf(false) }
    var showQueueDrawer by remember { mutableStateOf(false) }
    var showSpeedSubtitlePanel by remember { mutableStateOf(false) }
    var showLiveMiniGuide by remember { mutableStateOf(false) }
    val restoreRootFocus: () -> Unit = {
        try {
            focusRequester.requestFocus()
        } catch (_: Exception) {}
    }
    val hasOpenOverlayPanel = showLiveMiniGuide || showQueueDrawer || showSpeedSubtitlePanel || showSleepTimerPanel
    val closeAllOverlayPanels: () -> Unit = {
        showLiveMiniGuide = false
        showQueueDrawer = false
        showSpeedSubtitlePanel = false
        showSleepTimerPanel = false
        restoreRootFocus()
    }

    // Brief animated 2.2s Retro Station Bumper when tuning into a Live TV channel or transitioning live shorts
    var showStationBumper by remember(activeLiveChannel?.id, cartoon.id) {
        mutableStateOf(activeLiveChannel != null)
    }
    LaunchedEffect(activeLiveChannel?.id, cartoon.id) {
        if (activeLiveChannel != null) {
            showStationBumper = true
            delay(2200L)
            showStationBumper = false
        } else {
            showStationBumper = false
        }
    }

    LaunchedEffect(cartoon.id) {
        try {
            focusRequester.requestFocus()
        } catch (_: Exception) {}
    }

    LaunchedEffect(showQueueDrawer) {
        if (showQueueDrawer) {
            delay(80)
            try {
                queueDrawerFocusRequester.requestFocus()
            } catch (_: Exception) {}
        }
    }

    var areControlsVisible by remember { mutableStateOf(true) }

    BackHandler(enabled = !isInPipMode) {
        when {
            hasOpenOverlayPanel -> closeAllOverlayPanels()
            isTelevision && areControlsVisible && !isRootPlayerFocused -> {
                areControlsVisible = false
                restoreRootFocus()
            }
            else -> onClose()
        }
    }

    var isPlaying by remember { mutableStateOf(true) }
    var currentPositionMs by remember { mutableLongStateOf(cartoon.watchProgressMs) }
    var durationMs by remember { mutableLongStateOf(cartoon.durationMs) }
    var isBuffering by remember { mutableStateOf(true) }
    var isEnded by remember { mutableStateOf(false) }
    var playbackError by remember { mutableStateOf<String?>(null) }
    var hasAutoRetried by remember { mutableStateOf(false) }
    var lastInteractionTime by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var isUserSeeking by remember { mutableStateOf(false) }
    var seekSliderPosition by remember { mutableFloatStateOf(0f) }
    var areSubtitlesEnabled by remember(defaultCaptionsEnabled) { mutableStateOf(defaultCaptionsEnabled) }
    var prevCartoonId by remember { mutableStateOf<String?>(null) }
    var prevIsLiveTvMode by remember { mutableStateOf(false) }
    var lastAppliedSubtitleConfig by remember { mutableStateOf<Pair<SubtitleSizeOption, SubtitleStyleOption>?>(null) }

    // Audio Engine: Optical Loudness Boost + 0-Amplitude Silence Detector + 1920s Theater Piano
    var audioMode by remember { mutableStateOf(PlayerAudioMode.NORMAL) }
    var isSilentFilmAutoPiano by remember { mutableStateOf(false) }
    var hasTriedAudioFallback by remember { mutableStateOf(false) }
    val silenceDetector = remember { SilenceDetectingAudioProcessor() }
    val ragtimePiano = remember { RagtimePianoSynthesizer() }
    val audioBooster = remember { VintageAudioBooster() }
    val latestAudioMode by rememberUpdatedState(audioMode)

    // Gesture animated indicators
    var showRewindGesture by remember { mutableStateOf(false) }
    var showForwardGesture by remember { mutableStateOf(false) }

    // Optional "Did You Know?" AI Historical Context cards during playback
    var isDidYouKnowEnabled by remember { mutableStateOf(false) }
    var didYouKnowFacts by remember {
        mutableStateOf(CartoonTriviaAiService.buildCuratedHistoricalFacts(context, cartoon))
    }
    var activeFactIndex by remember { mutableIntStateOf(0) }

    LaunchedEffect(cartoon.id) {
        didYouKnowFacts = CartoonTriviaAiService.buildCuratedHistoricalFacts(context, cartoon)
        activeFactIndex = 0
        didYouKnowFacts = CartoonTriviaAiService.getDidYouKnowFacts(context, cartoon)
        activeFactIndex = 0
    }

    LaunchedEffect(isDidYouKnowEnabled, isPlaying, didYouKnowFacts.size, cartoon.id) {
        if (isDidYouKnowEnabled && didYouKnowFacts.size > 1) {
            while (isDidYouKnowEnabled) {
                delay(12_000L)
                if (isPlaying) {
                    activeFactIndex = (activeFactIndex + 1) % didYouKnowFacts.size
                }
            }
        }
    }

    // Marathon autoplay countdown & Up Next controls
    var marathonCountdown by remember { mutableIntStateOf(5) }
    var isAutoplayCancelled by remember { mutableStateOf(false) }
    var isUpNextPeekDismissed by remember { mutableStateOf(false) }

    // ExoPlayer initialization with decoder fallback, silence-detecting AudioSink, and movie audio attributes
    val exoPlayer = remember {
        val renderersFactory = object : DefaultRenderersFactory(context) {
            override fun buildAudioSink(
                context: Context,
                enableFloatOutput: Boolean,
                enableAudioTrackPlaybackParams: Boolean
            ): AudioSink? {
                return DefaultAudioSink.Builder(context)
                    .setEnableFloatOutput(false)
                    .setEnableAudioTrackPlaybackParams(enableAudioTrackPlaybackParams)
                    .setAudioProcessors(arrayOf(silenceDetector))
                    .build()
            }
        }.setEnableDecoderFallback(true)

        ExoPlayer.Builder(context, renderersFactory)
            .setSeekBackIncrementMs(10_000L)
            .setSeekForwardIncrementMs(10_000L)
            .build()
            .apply {
                playWhenReady = true
                volume = 1f
                setWakeMode(C.WAKE_MODE_NETWORK)
                setHandleAudioBecomingNoisy(true)
                val audioAttr = AudioAttributes.Builder()
                    .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
                    .setUsage(C.USAGE_MEDIA)
                    .build()
                setAudioAttributes(audioAttr, true)
                trackSelectionParameters = trackSelectionParameters
                    .buildUpon()
                    .setTrackTypeDisabled(C.TRACK_TYPE_AUDIO, false)
                    .build()
            }
    }

    // Unified, multi-layer Android TV / Google TV screensaver & DreamService prevention while actively playing
    val shouldKeepScreenAwake = isPlaying || isBuffering || isResolving || isEnded || isLiveTvMode || exoPlayer.playWhenReady
    val latestKeepScreenAwake by rememberUpdatedState(shouldKeepScreenAwake)

    LaunchedEffect(shouldKeepScreenAwake, hostView, context) {
        hostView.keepScreenOn = shouldKeepScreenAwake
        val activityWindow = context.findHostActivity()?.window
        if (shouldKeepScreenAwake) {
            activityWindow?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            activityWindow?.decorView?.keepScreenOn = true
        } else {
            activityWindow?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            activityWindow?.decorView?.keepScreenOn = false
        }
        latestOnKeepScreenAwakeChanged(shouldKeepScreenAwake)
    }

    DisposableEffect(hostView, context, lifecycleOwner) {
        val prevKeepScreenOn = hostView.keepScreenOn
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME && latestKeepScreenAwake) {
                hostView.keepScreenOn = true
                val activityWindow = context.findHostActivity()?.window
                activityWindow?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                activityWindow?.decorView?.keepScreenOn = true
                latestOnKeepScreenAwakeChanged(true)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            hostView.keepScreenOn = prevKeepScreenOn
            val activityWindow = context.findHostActivity()?.window
            activityWindow?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            activityWindow?.decorView?.keepScreenOn = false
            latestOnKeepScreenAwakeChanged(false)
        }
    }

    // Sync volume, optical LoudnessEnhancer (+5.5 dB), and 1920s Ragtime Piano score
    LaunchedEffect(audioMode, isSilentFilmAutoPiano, isPlaying, isBuffering, isEnded, playbackError) {
        exoPlayer.volume = when (audioMode) {
            PlayerAudioMode.BOOST, PlayerAudioMode.NORMAL -> 1f
            PlayerAudioMode.PIANO, PlayerAudioMode.MUTE -> 0f
        }
        audioBooster.update(
            audioSessionId = exoPlayer.audioSessionId,
            enableBoost = audioMode == PlayerAudioMode.BOOST && !isSilentFilmAutoPiano
        )
        val shouldPlayPiano = isPlaying &&
            !isBuffering &&
            !isEnded &&
            playbackError == null &&
            audioMode != PlayerAudioMode.MUTE &&
            (audioMode == PlayerAudioMode.PIANO || isSilentFilmAutoPiano)
        ragtimePiano.setPlaying(shouldPlayPiano)
    }

    // Apply playback speed preset (keep 1.0x in Live TV mode so schedule stays synchronized)
    LaunchedEffect(exoPlayer, playbackSpeed, isLiveTvMode) {
        exoPlayer.setPlaybackSpeed(if (isLiveTvMode) 1.0f else playbackSpeed.speed)
    }

    var lastPreparedMediaKey by remember { mutableStateOf<String?>(null) }

    // Cleanly stop previous media and reset per-cartoon state on every transition
    LaunchedEffect(cartoon.id, activeLiveChannel?.id) {
        val oldId = prevCartoonId
        if (oldId != null && oldId != cartoon.id && !prevIsLiveTvMode && !isEnded &&
            exoPlayer.currentMediaItem?.mediaId == oldId
        ) {
            val prevPos = exoPlayer.currentPosition.coerceAtLeast(0L)
            val prevDur = exoPlayer.duration.coerceAtLeast(durationMs)
            if (prevPos > 0L) {
                latestOnSaveProgress(oldId, prevPos, prevDur)
            }
        }
        if (oldId != null && (oldId != cartoon.id || prevIsLiveTvMode != isLiveTvMode)) {
            exoPlayer.stop()
            exoPlayer.clearMediaItems()
            silenceDetector.resetForNewMedia()
            isPlaying = false
            isBuffering = true
            isEnded = false
            playbackError = null
            hasAutoRetried = false
            isUserSeeking = false
            seekSliderPosition = 0f
            isSilentFilmAutoPiano = false
            hasTriedAudioFallback = false
            marathonCountdown = 5
            isAutoplayCancelled = false
            isUpNextPeekDismissed = false
            currentPositionMs = if (isLiveTvMode) liveStartOffsetMs.coerceAtLeast(0L) else cartoon.watchProgressMs.coerceAtLeast(0L)
            durationMs = cartoon.durationMs.coerceAtLeast(0L)
        }
        prevCartoonId = cartoon.id
        prevIsLiveTvMode = isLiveTvMode
    }

    // Connect streamUrl with rich MediaMetadata & optional sidecar subtitles
    LaunchedEffect(streamUrl, subtitleUrl, cartoon.id, activeLiveChannel?.id) {
        if (!streamUrl.isNullOrBlank()) {
            val currentMediaKey = "${activeLiveChannel?.id ?: "vod"}:${cartoon.id}"
            val isSameMediaSwitch = lastPreparedMediaKey == currentMediaKey
            val resumePos = when {
                isSameMediaSwitch && currentPositionMs > 0L -> currentPositionMs
                activeLiveChannel != null -> liveStartOffsetMs.coerceAtLeast(0L)
                else -> cartoon.watchProgressMs.coerceAtLeast(0L)
            }
            lastPreparedMediaKey = currentMediaKey
            playbackError = null
            isBuffering = true
            isEnded = false
            isSilentFilmAutoPiano = false
            exoPlayer.stop()
            exoPlayer.clearMediaItems()
            silenceDetector.resetForNewMedia()
            val metadata = MediaMetadata.Builder()
                .setTitle(cartoon.title)
                .setArtist(cartoon.creator)
                .setDisplayTitle("${cartoon.title} (${cartoon.year})")
                .setArtworkUri(Uri.parse(cartoon.thumbnailUrl))
                .build()
            val itemBuilder = MediaItem.Builder()
                .setUri(Uri.parse(streamUrl))
                .setMediaId(cartoon.id)
                .setMediaMetadata(metadata)
            if (!subtitleUrl.isNullOrBlank()) {
                val subMime = if (subtitleUrl.lowercase().endsWith(".vtt")) {
                    MimeTypes.TEXT_VTT
                } else {
                    MimeTypes.APPLICATION_SUBRIP
                }
                val subConfig = MediaItem.SubtitleConfiguration.Builder(Uri.parse(subtitleUrl))
                    .setMimeType(subMime)
                    .setLanguage("en")
                    .setSelectionFlags(C.SELECTION_FLAG_DEFAULT)
                    .build()
                itemBuilder.setSubtitleConfigurations(listOf(subConfig))
            }
            exoPlayer.setMediaItem(itemBuilder.build())
            exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters
                .buildUpon()
                .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, !areSubtitlesEnabled)
                .build()
            exoPlayer.seekTo(resumePos)
            exoPlayer.prepare()
            exoPlayer.play()
        }
    }

    // Automatic backup stream failover on mirror error
    LaunchedEffect(playbackError, cartoon.id) {
        if (playbackError != null && !hasAutoRetried) {
            hasAutoRetried = true
            delay(1200)
            onRetryStream()
        }
    }

    // Player events listener
    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(state: Int) {
                val activeMediaId = exoPlayer.currentMediaItem?.mediaId
                if (activeMediaId != null && activeMediaId != latestCartoon.id) return
                isBuffering = state == Player.STATE_BUFFERING
                if (state == Player.STATE_READY) {
                    durationMs = exoPlayer.duration.coerceAtLeast(0L)
                    playbackError = null
                    isEnded = false
                    audioBooster.update(
                        audioSessionId = exoPlayer.audioSessionId,
                        enableBoost = latestAudioMode == PlayerAudioMode.BOOST && !isSilentFilmAutoPiano
                    )
                    if (durationMs > 0L && !latestIsLiveTvMode) {
                        latestOnSaveProgress(latestCartoon.id, exoPlayer.currentPosition.coerceAtLeast(0L), durationMs)
                    }
                } else if (state == Player.STATE_ENDED) {
                    if (latestSleepTimerMode == SleepTimerMode.END_OF_SHORT) {
                        latestOnSleepTimerExpired()
                    } else if (latestIsLiveTvMode) {
                        // In 24/7 Live TV mode, seamlessly roll into the next scheduled short
                        latestOnPlayNext()
                    } else {
                        isEnded = true
                        marathonCountdown = 5
                        latestOnSaveProgress(latestCartoon.id, 0L, durationMs)
                    }
                }
            }

            override fun onTracksChanged(tracks: Tracks) {
                if (tracks.isEmpty) return
                val hasSelectedAudio = tracks.isTypeSelected(C.TRACK_TYPE_AUDIO)
                if (!hasSelectedAudio) {
                    if (tracks.isTypeSupported(C.TRACK_TYPE_AUDIO)) {
                        exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters
                            .buildUpon()
                            .setTrackTypeDisabled(C.TRACK_TYPE_AUDIO, false)
                            .build()
                    } else {
                        // Video container has no supported audio track: try alternate Archive file once if available, and enable silent-era piano
                        isSilentFilmAutoPiano = true
                        if (!hasTriedAudioFallback && latestHasAlternativeStream) {
                            hasTriedAudioFallback = true
                            latestOnRetryStream()
                        }
                    }
                } else if (silenceDetector.hasDetectedAudibleAudio()) {
                    isSilentFilmAutoPiano = false
                }
            }

            override fun onAudioSessionIdChanged(audioSessionId: Int) {
                audioBooster.update(
                    audioSessionId = audioSessionId,
                    enableBoost = latestAudioMode == PlayerAudioMode.BOOST && !isSilentFilmAutoPiano
                )
            }

            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
            }

            override fun onPlayerError(error: PlaybackException) {
                isBuffering = false
                playbackError = context.getString(R.string.mirror_busy_error)
            }
        }
        exoPlayer.addListener(listener)
        val controllerFuture = RetroPlaybackService.attachPlayerAndBindSession(context, exoPlayer)

        onDispose {
            ragtimePiano.release()
            audioBooster.release()
            exoPlayer.removeListener(listener)
            RetroPlaybackService.detachPlayerAndReleaseController(exoPlayer, controllerFuture)
            val currentPos = exoPlayer.currentPosition
            val totalDur = exoPlayer.duration.coerceAtLeast(durationMs)
            val activeMediaId = exoPlayer.currentMediaItem?.mediaId
            if (currentPos > 0 && !isEnded && !latestIsLiveTvMode &&
                (activeMediaId == null || activeMediaId == latestCartoon.id)
            ) {
                latestOnSaveProgress(latestCartoon.id, currentPos, totalDur)
            }
            exoPlayer.release()
        }
    }

    // Position tracking & silent-era 0-amplitude PCM track detection
    LaunchedEffect(exoPlayer, isPlaying, cartoon.id) {
        while (true) {
            val matchesCurrentMedia = exoPlayer.currentMediaItem?.mediaId == latestCartoon.id
            if (isPlaying && !isUserSeeking && !latestIsResolving && !latestStreamUrl.isNullOrBlank() && matchesCurrentMedia) {
                currentPositionMs = exoPlayer.currentPosition.coerceAtLeast(0L)
                durationMs = exoPlayer.duration.coerceAtLeast(durationMs)
                if (silenceDetector.hasDetectedAudibleAudio()) {
                    if (isSilentFilmAutoPiano) isSilentFilmAutoPiano = false
                } else if (silenceDetector.isConfirmedZeroAmplitudeTrack()) {
                    if (!isSilentFilmAutoPiano) isSilentFilmAutoPiano = true
                }
                if (!latestIsLiveTvMode && currentPositionMs > 0 && currentPositionMs % 5000L < 1000L) {
                    latestOnSaveProgress(latestCartoon.id, currentPositionMs, durationMs)
                }
            }
            delay(500)
        }
    }

    // Daily watch time tracker (ticks every 15s while actively playing for Kids Safe Mode limit)
    LaunchedEffect(isPlaying, isBuffering, isEnded, playbackError, cartoon.id) {
        if (isPlaying && !isBuffering && !isEnded && playbackError == null) {
            while (true) {
                delay(15_000L)
                latestOnWatchTimeTickMs(15_000L)
            }
        }
    }

    // Marathon countdown timer, Bedtime End-of-Short sleep trigger, & auto-focus primary banner button on TV
    LaunchedEffect(isEnded, sleepTimerMode, autoPlayMarathon, isAutoplayCancelled) {
        if (isEnded) {
            if (sleepTimerMode == SleepTimerMode.END_OF_SHORT) {
                latestOnSleepTimerExpired()
                return@LaunchedEffect
            }
            try {
                playNextBannerFocusRequester.requestFocus()
            } catch (_: Exception) {}
            if (autoPlayMarathon && !isAutoplayCancelled) {
                while (marathonCountdown > 0 && isEnded && !isAutoplayCancelled) {
                    delay(1000)
                    marathonCountdown--
                }
                if (isEnded && !isAutoplayCancelled) {
                    onPlayNext()
                }
            }
        }
    }

    // Auto-hide gesture badges
    LaunchedEffect(showRewindGesture) {
        if (showRewindGesture) {
            delay(750)
            showRewindGesture = false
        }
    }
    LaunchedEffect(showForwardGesture) {
        if (showForwardGesture) {
            delay(750)
            showForwardGesture = false
        }
    }

    // Auto-hide OSD controls after idle (always auto-hide on touch devices; on TV pause auto-hide while navigating toolbar)
    LaunchedEffect(
        areControlsVisible,
        lastInteractionTime,
        isPlaying,
        isInPipMode,
        isEnded,
        isRootPlayerFocused,
        isUserSeeking,
        showSleepTimerPanel,
        showSpeedSubtitlePanel,
        showLiveMiniGuide,
        showQueueDrawer,
        isTelevision
    ) {
        val shouldAutoHide = !isTelevision || isRootPlayerFocused
        if (areControlsVisible &&
            isPlaying &&
            !isInPipMode &&
            !isEnded &&
            !isUserSeeking &&
            !showSleepTimerPanel &&
            !showSpeedSubtitlePanel &&
            !showLiveMiniGuide &&
            !showQueueDrawer &&
            shouldAutoHide
        ) {
            delay(4000)
            areControlsVisible = false
            restoreRootFocus()
        }
    }

    val resizeMode = when (aspectMode) {
        AspectMode.ORIGINAL -> AspectRatioFrameLayout.RESIZE_MODE_FIT
        AspectMode.FIT -> AspectRatioFrameLayout.RESIZE_MODE_FILL
        AspectMode.FILL -> AspectRatioFrameLayout.RESIZE_MODE_ZOOM
    }

    // Animated projector grain & flicker for vintage film effects
    val filmInfinite = rememberInfiniteTransition(label = "film_shader_transition")
    val grainPhase by filmInfinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(350, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "grain_phase"
    )
    val projectorFlicker by filmInfinite.animateFloat(
        initialValue = 0.90f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(95, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "projector_flicker"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(CinemaBlack)
            .focusRequester(focusRequester)
            .onFocusChanged { isRootPlayerFocused = it.isFocused }
            .focusable()
            .onKeyEvent { keyEvent ->
                if (keyEvent.nativeKeyEvent.action == KeyEvent.ACTION_DOWN) {
                    when (keyEvent.nativeKeyEvent.keyCode) {
                        KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE -> {
                            if (isPlaying) exoPlayer.pause() else exoPlayer.play()
                            areControlsVisible = true
                            lastInteractionTime = System.currentTimeMillis()
                            true
                        }
                        KeyEvent.KEYCODE_MEDIA_REWIND -> {
                            if (isLiveTvMode) {
                                areControlsVisible = true
                                lastInteractionTime = System.currentTimeMillis()
                                true
                            } else {
                                val newPos = (exoPlayer.currentPosition - 10000L).coerceAtLeast(0L)
                                exoPlayer.seekTo(newPos)
                                currentPositionMs = newPos
                                showRewindGesture = true
                                areControlsVisible = true
                                lastInteractionTime = System.currentTimeMillis()
                                true
                            }
                        }
                        KeyEvent.KEYCODE_MEDIA_FAST_FORWARD -> {
                            if (isLiveTvMode) {
                                areControlsVisible = true
                                lastInteractionTime = System.currentTimeMillis()
                                true
                            } else {
                                val target = exoPlayer.currentPosition + 10_000L
                                val newPos = if (durationMs > 0L) target.coerceAtMost(durationMs) else target
                                exoPlayer.seekTo(newPos)
                                currentPositionMs = newPos
                                showForwardGesture = true
                                areControlsVisible = true
                                lastInteractionTime = System.currentTimeMillis()
                                true
                            }
                        }
                        KeyEvent.KEYCODE_MEDIA_NEXT -> {
                            onPlayNext()
                            true
                        }
                        KeyEvent.KEYCODE_CHANNEL_UP -> {
                            if (isLiveTvMode) {
                                onChannelSurf(1)
                                areControlsVisible = true
                                lastInteractionTime = System.currentTimeMillis()
                                true
                            } else false
                        }
                        KeyEvent.KEYCODE_CHANNEL_DOWN -> {
                            if (isLiveTvMode) {
                                onChannelSurf(-1)
                                areControlsVisible = true
                                lastInteractionTime = System.currentTimeMillis()
                                true
                            } else false
                        }
                        KeyEvent.KEYCODE_VOLUME_MUTE -> {
                            audioMode = if (audioMode == PlayerAudioMode.MUTE) PlayerAudioMode.BOOST else PlayerAudioMode.MUTE
                            areControlsVisible = true
                            lastInteractionTime = System.currentTimeMillis()
                            true
                        }
                        KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER, KeyEvent.KEYCODE_NUMPAD_ENTER -> {
                            if (isRootPlayerFocused && !isEnded && playbackError == null) {
                                if (isPlaying) exoPlayer.pause() else exoPlayer.play()
                                areControlsVisible = true
                                lastInteractionTime = System.currentTimeMillis()
                                true
                            } else false
                        }
                        KeyEvent.KEYCODE_DPAD_LEFT -> {
                            if (isRootPlayerFocused && !isEnded && playbackError == null) {
                                if (isLiveTvMode) {
                                    onChannelSurf(-1)
                                } else {
                                    val newPos = (exoPlayer.currentPosition - 10000L).coerceAtLeast(0L)
                                    exoPlayer.seekTo(newPos)
                                    currentPositionMs = newPos
                                    showRewindGesture = true
                                }
                                areControlsVisible = true
                                lastInteractionTime = System.currentTimeMillis()
                                true
                            } else false
                        }
                        KeyEvent.KEYCODE_DPAD_RIGHT -> {
                            if (isRootPlayerFocused && !isEnded && playbackError == null) {
                                if (isLiveTvMode) {
                                    onChannelSurf(1)
                                } else {
                                    val target = exoPlayer.currentPosition + 10_000L
                                    val newPos = if (durationMs > 0L) target.coerceAtMost(durationMs) else target
                                    exoPlayer.seekTo(newPos)
                                    currentPositionMs = newPos
                                    showForwardGesture = true
                                }
                                areControlsVisible = true
                                lastInteractionTime = System.currentTimeMillis()
                                true
                            } else false
                        }
                        KeyEvent.KEYCODE_DPAD_UP -> {
                            if (isRootPlayerFocused && !isEnded && playbackError == null) {
                                val wasVisible = areControlsVisible
                                areControlsVisible = true
                                lastInteractionTime = System.currentTimeMillis()
                                if (wasVisible) {
                                    try {
                                        filmEffectFocusRequester.requestFocus()
                                    } catch (_: Exception) {}
                                }
                                true
                            } else false
                        }
                        KeyEvent.KEYCODE_DPAD_DOWN -> {
                            if (isRootPlayerFocused && !isEnded && playbackError == null) {
                                val wasVisible = areControlsVisible
                                areControlsVisible = true
                                lastInteractionTime = System.currentTimeMillis()
                                if (wasVisible) {
                                    try {
                                        nextShortFocusRequester.requestFocus()
                                    } catch (_: Exception) {}
                                }
                                true
                            } else false
                        }
                        KeyEvent.KEYCODE_GUIDE, KeyEvent.KEYCODE_INFO -> {
                            if (isLiveTvMode && liveChannels.isNotEmpty()) {
                                showLiveMiniGuide = !showLiveMiniGuide
                                if (showLiveMiniGuide) {
                                    showQueueDrawer = false
                                    showSleepTimerPanel = false
                                    showSpeedSubtitlePanel = false
                                }
                                areControlsVisible = true
                                lastInteractionTime = System.currentTimeMillis()
                                true
                            } else false
                        }
                        KeyEvent.KEYCODE_BACK -> {
                            when {
                                hasOpenOverlayPanel -> closeAllOverlayPanels()
                                isTelevision && areControlsVisible && !isRootPlayerFocused -> {
                                    areControlsVisible = false
                                    restoreRootFocus()
                                }
                                else -> onClose()
                            }
                            true
                        }
                        else -> false
                    }
                } else false
            }
            .pointerInput(isInPipMode) {
                if (!isInPipMode) {
                    detectTapGestures(
                        onDoubleTap = { offset ->
                            val width = size.width
                            if (offset.x < width * 0.4f) {
                                if (latestIsLiveTvMode) {
                                    latestOnChannelSurf(-1)
                                } else {
                                    val newPos = (exoPlayer.currentPosition - 10000L).coerceAtLeast(0L)
                                    exoPlayer.seekTo(newPos)
                                    currentPositionMs = newPos
                                    showRewindGesture = true
                                }
                            } else if (offset.x > width * 0.6f) {
                                if (latestIsLiveTvMode) {
                                    latestOnChannelSurf(1)
                                } else {
                                    val target = exoPlayer.currentPosition + 10_000L
                                    val newPos = if (durationMs > 0L) target.coerceAtMost(durationMs) else target
                                    exoPlayer.seekTo(newPos)
                                    currentPositionMs = newPos
                                    showForwardGesture = true
                                }
                            } else {
                                // Double tap center: Cycle aspect ratio
                                val nextMode = when (latestAspectMode) {
                                    AspectMode.ORIGINAL -> AspectMode.FIT
                                    AspectMode.FIT -> AspectMode.FILL
                                    AspectMode.FILL -> AspectMode.ORIGINAL
                                }
                                latestOnAspectChange(nextMode)
                            }
                            lastInteractionTime = System.currentTimeMillis()
                        },
                        onTap = {
                            if (showLiveMiniGuide || showQueueDrawer || showSpeedSubtitlePanel || showSleepTimerPanel) {
                                closeAllOverlayPanels()
                            } else {
                                areControlsVisible = !areControlsVisible
                            }
                            lastInteractionTime = System.currentTimeMillis()
                        }
                    )
                }
            }
            .testTag("player_screen_root")
    ) {
        // Embedded Android Video View with explicit keepScreenOn for Android TV / Google TV
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    player = exoPlayer
                    useController = false
                    keepScreenOn = shouldKeepScreenAwake
                    setKeepContentOnPlayerReset(true)
                    layoutParams = FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    this.resizeMode = resizeMode
                    applySubtitleAppearance(this, subtitleSize, subtitleStyle)
                    lastAppliedSubtitleConfig = subtitleSize to subtitleStyle
                }
            },
            update = { view ->
                view.resizeMode = resizeMode
                view.keepScreenOn = shouldKeepScreenAwake
                val config = subtitleSize to subtitleStyle
                if (lastAppliedSubtitleConfig != config) {
                    applySubtitleAppearance(view, subtitleSize, subtitleStyle)
                    lastAppliedSubtitleConfig = config
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        // Film Effect Shaders (1930s Sepia Reel, Silver-Screen B&W, Retro CRT)
        if (!isInPipMode) {
            when (filmEffect) {
                FilmEffect.CLEAN -> { /* Clean stream */ }
                FilmEffect.SEPIA_GRAIN -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0x338B5A2B).copy(alpha = 0.22f * projectorFlicker))
                            .drawBehind {
                                val gradient = Brush.radialGradient(
                                    colors = listOf(Color.Transparent, Color(0x701A0F05)),
                                    center = Offset(size.width / 2f, size.height / 2f),
                                    radius = size.maxDimension * 0.68f
                                )
                                drawRect(gradient)
                                // Animated 1930s vertical projector scratch lines
                                val scratchX1 = size.width * ((0.22f + grainPhase * 0.53f) % 0.88f + 0.06f)
                                val scratchX2 = size.width * ((0.78f - grainPhase * 0.37f + 1f) % 0.88f + 0.06f)
                                drawLine(
                                    color = RetroCream.copy(alpha = 0.14f * projectorFlicker),
                                    start = Offset(scratchX1, 0f),
                                    end = Offset(scratchX1, size.height),
                                    strokeWidth = 1.2f
                                )
                                drawLine(
                                    color = Color.Black.copy(alpha = 0.18f),
                                    start = Offset(scratchX2, 0f),
                                    end = Offset(scratchX2, size.height),
                                    strokeWidth = 1f
                                )
                            }
                    )
                }
                FilmEffect.BLACK_WHITE -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0x28181A20))
                            .drawBehind {
                                val vignette = Brush.radialGradient(
                                    colors = listOf(
                                        Color(0x10E0E5F0).copy(alpha = 0.08f * projectorFlicker),
                                        Color(0x88050608)
                                    ),
                                    center = Offset(size.width / 2f, size.height / 2f),
                                    radius = size.maxDimension * 0.66f
                                )
                                drawRect(vignette)
                                val scratchX = size.width * ((0.41f + grainPhase * 0.29f) % 0.85f + 0.07f)
                                drawLine(
                                    color = Color.White.copy(alpha = 0.12f * projectorFlicker),
                                    start = Offset(scratchX, 0f),
                                    end = Offset(scratchX, size.height),
                                    strokeWidth = 1f
                                )
                            }
                    )
                }
                FilmEffect.CRT_GLOW -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .drawBehind {
                                val scanlineColor = Color(0x22000000)
                                var y = (grainPhase * 4f) % 4f
                                while (y < size.height) {
                                    drawLine(
                                        color = scanlineColor,
                                        start = Offset(0f, y),
                                        end = Offset(size.width, y),
                                        strokeWidth = 1.8f
                                    )
                                    y += 4f
                                }
                                val crtVignette = Brush.radialGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Color(0x35000000),
                                        Color(0x88000000)
                                    ),
                                    center = Offset(size.width / 2f, size.height / 2f),
                                    radius = size.maxDimension * 0.64f
                                )
                                drawRect(crtVignette)
                            }
                            .border(8.dp, Color(0xAA08070C), RoundedCornerShape(16.dp))
                    )
                }
            }
        }

        // Mobile Gesture Visual Feedback Pills
        AnimatedVisibility(
            visible = showRewindGesture,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 48.dp)
        ) {
            Surface(
                color = Color.Black.copy(alpha = 0.75f),
                shape = RoundedCornerShape(24.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, RetroGold)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(imageVector = Icons.Default.FastRewind, contentDescription = null, tint = RetroGold)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.rewind_10s), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
        }

        AnimatedVisibility(
            visible = showForwardGesture,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 48.dp)
        ) {
            Surface(
                color = Color.Black.copy(alpha = 0.75f),
                shape = RoundedCornerShape(24.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, RetroGold)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(stringResource(R.string.forward_10s), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(imageVector = Icons.Default.FastForward, contentDescription = null, tint = RetroGold)
                }
            }
        }

        // Error Recovery Overlay
        if (playbackError != null && !isInPipMode) {
            Surface(
                color = CinemaDark.copy(alpha = 0.95f),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, RetroRuby),
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(24.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = null,
                        tint = RetroRuby,
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = stringResource(R.string.mirror_hiccup_title),
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.mirror_hiccup_desc),
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 12.sp
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = onRetryStream,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RetroGold,
                            contentColor = CinemaBlack
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(stringResource(R.string.switch_backup), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Compact floating Up Next peek pill during final 15 seconds of a VOD short
        val remainingMs = (durationMs - currentPositionMs).coerceAtLeast(0L)
        val showUpNextPeek = !isLiveTvMode &&
            !isEnded &&
            !isInPipMode &&
            !isUpNextPeekDismissed &&
            playbackError == null &&
            !showQueueDrawer &&
            !showSpeedSubtitlePanel &&
            !showLiveMiniGuide &&
            !showSleepTimerPanel &&
            upNextCartoon != null &&
            durationMs > 20_000L &&
            remainingMs in 1L..15_000L
        AnimatedVisibility(
            visible = showUpNextPeek,
            enter = fadeIn(tween(260)),
            exit = fadeOut(tween(200)),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(
                    end = 20.dp,
                    bottom = if (areControlsVisible) 98.dp else 24.dp
                )
        ) {
            upNextCartoon?.let { nextUp ->
                val remainingSec = ((remainingMs + 999L) / 1000L).toInt().coerceAtLeast(1)
                Surface(
                    color = CinemaDark.copy(alpha = 0.94f),
                    shape = RoundedCornerShape(14.dp),
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, RetroGold.copy(alpha = 0.8f)),
                    modifier = Modifier
                        .widthIn(max = 310.dp)
                        .testTag("player_up_next_peek_pill")
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AsyncImage(
                            model = nextUp.thumbnailUrl,
                            contentDescription = nextUp.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(width = 68.dp, height = 42.dp)
                                .clip(RoundedCornerShape(8.dp))
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.up_next_peek_label, remainingSec),
                                color = RetroGold,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1
                            )
                            Text(
                                text = nextUp.title,
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(
                            onClick = onPlayNext,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("player_peek_play_next_button")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(RetroGold),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PlayArrow,
                                    contentDescription = stringResource(R.string.play_next_now),
                                    tint = CinemaBlack,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        IconButton(
                            onClick = { isUpNextPeekDismissed = true },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("player_peek_dismiss_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = stringResource(R.string.up_next_cancel_autoplay),
                                tint = Color.White.copy(alpha = 0.7f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        // Rich Up Next Thumbnail Countdown Card when finished
        if (isEnded && !isInPipMode) {
            val canSkipExtra = playbackQueue.size > playbackQueueIndex + 2
            val countdownProgress = if (autoPlayMarathon && !isAutoplayCancelled) {
                ((5 - marathonCountdown).coerceIn(0, 5) / 5f)
            } else 0f
            val animatedProgress by animateFloatAsState(
                targetValue = countdownProgress,
                animationSpec = tween(durationMillis = 850, easing = LinearEasing),
                label = "up_next_countdown_progress"
            )

            Surface(
                color = CinemaDark.copy(alpha = 0.96f),
                shape = RoundedCornerShape(18.dp),
                border = androidx.compose.foundation.BorderStroke(2.dp, RetroGold),
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(24.dp)
                    .widthIn(max = 460.dp)
                    .fillMaxWidth()
                    .testTag("player_up_next_end_card")
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stringResource(R.string.short_concluded),
                        color = RetroGold,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = when {
                            !autoPlayMarathon || isAutoplayCancelled -> stringResource(R.string.up_next_autoplay_cancelled)
                            else -> stringResource(R.string.up_next_in_countdown, marathonCountdown)
                        },
                        color = Color.White,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold
                    )

                    upNextCartoon?.let { nextUp ->
                        Spacer(modifier = Modifier.height(12.dp))
                        Surface(
                            color = CinemaSurface,
                            shape = RoundedCornerShape(12.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, CinemaBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                AsyncImage(
                                    model = nextUp.thumbnailUrl,
                                    contentDescription = nextUp.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(width = 104.dp, height = 62.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .testTag("up_next_thumbnail_image")
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = stringResource(R.string.live_up_next_label),
                                        color = RetroGold,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Text(
                                        text = nextUp.title,
                                        color = Color.White,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${nextUp.year} • ${nextUp.runtime}",
                                        color = RetroCream.copy(alpha = 0.72f),
                                        fontSize = 11.sp,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    if (autoPlayMarathon && !isAutoplayCancelled) {
                        Spacer(modifier = Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { animatedProgress },
                            color = RetroGold,
                            trackColor = Color.White.copy(alpha = 0.16f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .testTag("up_next_countdown_bar")
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        var isNextBannerFocused by remember { mutableStateOf(false) }
                        Button(
                            onClick = onPlayNext,
                            colors = ButtonDefaults.buttonColors(containerColor = RetroGold, contentColor = CinemaBlack),
                            border = if (isNextBannerFocused) androidx.compose.foundation.BorderStroke(2.dp, Color.White) else null,
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .focusRequester(playNextBannerFocusRequester)
                                .onFocusChanged { isNextBannerFocused = it.isFocused }
                                .testTag("up_next_play_now_button")
                        ) {
                            Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.play_next_now),
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        var isReplayFocused by remember { mutableStateOf(false) }
                        OutlinedButton(
                            onClick = {
                                exoPlayer.seekTo(0)
                                exoPlayer.play()
                                isEnded = false
                                isAutoplayCancelled = false
                                marathonCountdown = 5
                                try {
                                    focusRequester.requestFocus()
                                } catch (_: Exception) {}
                            },
                            border = androidx.compose.foundation.BorderStroke(
                                if (isReplayFocused) 2.dp else 1.dp,
                                if (isReplayFocused) RetroGold else Color.White.copy(alpha = 0.45f)
                            ),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .onFocusChanged { isReplayFocused = it.isFocused }
                                .testTag("up_next_replay_button")
                        ) {
                            Icon(imageVector = Icons.Default.Replay, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(stringResource(R.string.replay), color = Color.White, maxLines = 1)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (canSkipExtra) {
                            var isSkipFocused by remember { mutableStateOf(false) }
                            OutlinedButton(
                                onClick = onSkipUpNext,
                                border = androidx.compose.foundation.BorderStroke(
                                    if (isSkipFocused) 2.dp else 1.dp,
                                    if (isSkipFocused) RetroGold else CinemaBorder
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 48.dp)
                                    .onFocusChanged { isSkipFocused = it.isFocused }
                                    .testTag("up_next_skip_button")
                            ) {
                                Icon(imageVector = Icons.Default.SkipNext, contentDescription = null, tint = RetroCream, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = stringResource(R.string.up_next_skip_action),
                                    color = RetroCream,
                                    fontSize = 12.sp,
                                    maxLines = 1
                                )
                            }
                        }

                        if (autoPlayMarathon) {
                            var isCancelFocused by remember { mutableStateOf(false) }
                            OutlinedButton(
                                onClick = {
                                    isAutoplayCancelled = !isAutoplayCancelled
                                    if (!isAutoplayCancelled) marathonCountdown = 5
                                },
                                border = androidx.compose.foundation.BorderStroke(
                                    if (isCancelFocused) 2.dp else 1.dp,
                                    if (isCancelFocused) RetroGold else CinemaBorder
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 48.dp)
                                    .onFocusChanged { isCancelFocused = it.isFocused }
                                    .testTag("up_next_cancel_autoplay_button")
                            ) {
                                Icon(
                                    imageVector = if (isAutoplayCancelled) Icons.Default.PlayArrow else Icons.Default.Close,
                                    contentDescription = null,
                                    tint = RetroCream,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = stringResource(
                                        if (isAutoplayCancelled) R.string.up_next_resume_autoplay
                                        else R.string.up_next_cancel_autoplay
                                    ),
                                    color = RetroCream,
                                    fontSize = 12.sp,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    if (!isKidsModeActive) {
                        Spacer(modifier = Modifier.height(12.dp))
                        var isCoffeeBannerFocused by remember { mutableStateOf(false) }
                        Surface(
                            color = if (isCoffeeBannerFocused) RetroGold.copy(alpha = 0.18f) else Color.White.copy(alpha = 0.08f),
                            shape = RoundedCornerShape(8.dp),
                            border = if (isCoffeeBannerFocused) androidx.compose.foundation.BorderStroke(1.5.dp, RetroGold) else null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                                .onFocusChanged { isCoffeeBannerFocused = it.isFocused }
                                .clickable { onOpenDonation() }
                                .testTag("player_coffee_banner")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Text(stringResource(R.string.buy_dev_coffee), color = Color.White.copy(alpha = 0.8f), fontSize = 11.5.sp)
                                Text(stringResource(R.string.buy_dev_coffee_action), color = RetroGold, fontWeight = FontWeight.Bold, fontSize = 11.5.sp)
                            }
                        }
                    }
                }
            }
        }

        // Animated 24/7 Live TV Retro Station Bumper Slate
        AnimatedVisibility(
            visible = showStationBumper && activeLiveChannel != null && !isInPipMode,
            enter = fadeIn(tween(260)),
            exit = fadeOut(tween(420)),
            modifier = Modifier
                .align(Alignment.TopStart)
                .statusBarsPadding()
                .padding(start = 24.dp, top = 74.dp)
        ) {
            activeLiveChannel?.let { liveCh ->
                val chAccent = Color(liveCh.accentHex)
                Surface(
                    color = CinemaDark.copy(alpha = 0.94f),
                    shape = RoundedCornerShape(14.dp),
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, chAccent),
                    modifier = Modifier.testTag("player_live_station_bumper")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            color = RetroRuby,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.live_ch_short, liveCh.number),
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = stringResource(R.string.live_badge),
                                    color = RetroGold,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                        Column {
                            Text(
                                text = stringResource(liveCh.nameRes),
                                color = chAccent,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = cartoon.title,
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            upNextCartoon?.let { next ->
                                Text(
                                    text = "${stringResource(R.string.live_up_next_label)}: ${next.title}",
                                    color = RetroCream.copy(alpha = 0.75f),
                                    fontSize = 10.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // Loading spinner
        if ((isResolving || isBuffering) && playbackError == null && !isInPipMode && !isEnded) {
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CircularProgressIndicator(
                    color = RetroGold,
                    strokeWidth = 3.dp,
                    modifier = Modifier.size(54.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Surface(
                    color = CinemaDark.copy(alpha = 0.85f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = if (isResolving) stringResource(R.string.connecting_archive) else stringResource(R.string.loading_film_reel),
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }
        }

        // Optional "Did You Know?" Historical Context Card during video playback
        AnimatedVisibility(
            visible = isDidYouKnowEnabled && !isInPipMode && !isEnded && playbackError == null && didYouKnowFacts.isNotEmpty(),
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(
                    start = 24.dp,
                    end = 24.dp,
                    bottom = if (areControlsVisible) 96.dp else 28.dp
                )
        ) {
            val currentFact = didYouKnowFacts[activeFactIndex % didYouKnowFacts.size]
            Surface(
                color = CinemaDark.copy(alpha = 0.90f),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, RetroGold.copy(alpha = 0.65f)),
                modifier = Modifier
                    .widthIn(max = 460.dp)
                    .fillMaxWidth()
                    .testTag("player_did_you_know_card")
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Lightbulb,
                                contentDescription = null,
                                tint = RetroGold,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.did_you_know_header, currentFact.categoryBadge),
                                color = RetroGold,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.5.sp
                            )
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.next_fact),
                                color = RetroCream,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .clickable {
                                        activeFactIndex = (activeFactIndex + 1) % didYouKnowFacts.size
                                    }
                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                                    .testTag("player_did_you_know_next")
                            )
                            Text(
                                text = "✕",
                                color = Color.White.copy(alpha = 0.65f),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .clickable { isDidYouKnowEnabled = false }
                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                                    .testTag("player_did_you_know_close")
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = currentFact.factText,
                        color = Color.White.copy(alpha = 0.92f),
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // OSD Controls Overlay
        AnimatedVisibility(
            visible = areControlsVisible && !isInPipMode && !isEnded,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.85f),
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.90f)
                            )
                        )
                    )
            ) {
                // Top Header Controls
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                        .statusBarsPadding()
                        .padding(horizontal = 18.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TvFocusableIconButton(
                        onClick = onClose,
                        tag = "player_back_button"
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.close_player),
                            tint = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            activeLiveChannel?.let { liveCh ->
                                Surface(
                                    color = RetroRuby,
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier.testTag("player_live_badge")
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(6.dp)
                                                .clip(CircleShape)
                                                .background(Color.White)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "${stringResource(R.string.live_ch_short, liveCh.number)} • ${stringResource(R.string.live_badge)}",
                                            color = Color.White,
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                            }
                            Text(
                                text = cartoon.title,
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = if (activeLiveChannel != null) {
                                    "${stringResource(activeLiveChannel.nameRes)} • ${cartoon.year}"
                                } else {
                                    "${cartoon.year} • ${cartoon.creator}"
                                },
                                color = Color.White.copy(alpha = 0.7f),
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                color = if (isOfflinePlayback) Color(0xFF2E7D32) else RetroRuby,
                                shape = RoundedCornerShape(4.dp)
                            ) {
                                Text(
                                    text = stringResource(
                                        if (isOfflinePlayback) R.string.offline_playing_badge else R.string.pd_archive_badge
                                    ),
                                    color = Color.White,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                )
                            }
                            if ((isSilentFilmAutoPiano || audioMode == PlayerAudioMode.PIANO) && audioMode != PlayerAudioMode.MUTE) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(
                                    color = RetroGold.copy(alpha = 0.22f),
                                    shape = RoundedCornerShape(4.dp),
                                    border = androidx.compose.foundation.BorderStroke(0.75.dp, RetroGold)
                                ) {
                                    Text(
                                        text = stringResource(R.string.piano_score_badge),
                                        color = RetroGold,
                                        fontSize = 8.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            if (sleepTimerMode != SleepTimerMode.OFF) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(
                                    color = RetroGold.copy(alpha = 0.22f),
                                    shape = RoundedCornerShape(4.dp),
                                    border = androidx.compose.foundation.BorderStroke(0.75.dp, RetroGold),
                                    modifier = Modifier.testTag("player_sleep_active_badge")
                                ) {
                                    Text(
                                        text = formatSleepTimerBadge(context, sleepTimerMode, sleepTimerRemainingMs),
                                        color = RetroGold,
                                        fontSize = 8.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Action Buttons (Audio, Sleep, Facts, PiP, Filter, Aspect, CC, Rotate) aligned to top-right
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Audio Remaster / Boost / Piano / Mute Toggle
                        TvFocusableIconButton(
                            onClick = {
                                audioMode = when (audioMode) {
                                    PlayerAudioMode.BOOST -> PlayerAudioMode.NORMAL
                                    PlayerAudioMode.NORMAL -> PlayerAudioMode.PIANO
                                    PlayerAudioMode.PIANO -> PlayerAudioMode.MUTE
                                    PlayerAudioMode.MUTE -> PlayerAudioMode.BOOST
                                }
                                lastInteractionTime = System.currentTimeMillis()
                            },
                            tag = "player_audio_mode_button"
                        ) {
                            val audioTint = when (audioMode) {
                                PlayerAudioMode.BOOST, PlayerAudioMode.PIANO -> RetroGold
                                PlayerAudioMode.NORMAL -> Color.White
                                PlayerAudioMode.MUTE -> RetroRuby
                            }
                            val audioIcon = when (audioMode) {
                                PlayerAudioMode.BOOST -> Icons.Default.GraphicEq
                                PlayerAudioMode.NORMAL -> Icons.AutoMirrored.Filled.VolumeUp
                                PlayerAudioMode.PIANO -> Icons.Default.MusicNote
                                PlayerAudioMode.MUTE -> Icons.AutoMirrored.Filled.VolumeOff
                            }
                            val audioLabel = stringResource(audioMode.labelRes)
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = audioIcon,
                                    contentDescription = stringResource(R.string.audio_mode_label, audioLabel),
                                    tint = audioTint,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(text = audioLabel, color = audioTint, fontSize = 8.sp)
                            }
                        }

                        // Interactive Up Next Queue Toggle
                        if (playbackQueue.isNotEmpty()) {
                            val upcomingCount = (playbackQueue.size - 1 - playbackQueueIndex).coerceAtLeast(0)
                            TvFocusableIconButton(
                                onClick = {
                                    val next = !showQueueDrawer
                                    showQueueDrawer = next
                                    if (next) {
                                        showSleepTimerPanel = false
                                        showSpeedSubtitlePanel = false
                                        showLiveMiniGuide = false
                                    }
                                    lastInteractionTime = System.currentTimeMillis()
                                },
                                tag = "player_queue_button"
                            ) {
                                val queueTint = if (showQueueDrawer) RetroGold else Color.White.copy(alpha = 0.9f)
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.QueueMusic,
                                        contentDescription = stringResource(R.string.queue_drawer_title),
                                        tint = queueTint,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = if (upcomingCount > 0) "${stringResource(R.string.queue_button_label)}($upcomingCount)" else stringResource(R.string.queue_button_label),
                                        color = queueTint,
                                        fontSize = 8.sp,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }

                        // Live TV Mini-Guide Button
                        if (isLiveTvMode && liveChannels.isNotEmpty()) {
                            TvFocusableIconButton(
                                onClick = {
                                    showLiveMiniGuide = !showLiveMiniGuide
                                    if (showLiveMiniGuide) {
                                        showQueueDrawer = false
                                        showSleepTimerPanel = false
                                        showSpeedSubtitlePanel = false
                                    }
                                    lastInteractionTime = System.currentTimeMillis()
                                },
                                tag = "player_live_guide_button"
                            ) {
                                val guideTint = if (showLiveMiniGuide) RetroGold else Color.White.copy(alpha = 0.9f)
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = Icons.Default.LiveTv,
                                        contentDescription = stringResource(R.string.live_mini_guide_title),
                                        tint = guideTint,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = stringResource(R.string.live_mini_guide_short),
                                        color = guideTint,
                                        fontSize = 8.sp,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }

                        // Playback Speed & Subtitle Styling Toggle
                        TvFocusableIconButton(
                            onClick = {
                                showSpeedSubtitlePanel = !showSpeedSubtitlePanel
                                if (showSpeedSubtitlePanel) {
                                    showSleepTimerPanel = false
                                    showQueueDrawer = false
                                    showLiveMiniGuide = false
                                }
                                lastInteractionTime = System.currentTimeMillis()
                            },
                            tag = "player_speed_subtitle_button"
                        ) {
                            val isCustomized = (!isLiveTvMode && playbackSpeed != PlaybackSpeedOption.SPEED_100) ||
                                subtitleSize != SubtitleSizeOption.NORMAL ||
                                subtitleStyle != SubtitleStyleOption.CLASSIC_YELLOW
                            val speedTint = if (showSpeedSubtitlePanel || isCustomized) RetroGold else Color.White.copy(alpha = 0.88f)
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Default.Speed,
                                    contentDescription = stringResource(R.string.speed_subtitle_title),
                                    tint = speedTint,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = if (!isLiveTvMode) stringResource(playbackSpeed.labelRes) else stringResource(R.string.speed_subtitle_short_label),
                                    color = speedTint,
                                    fontSize = 8.sp,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }

                        // Bedtime Sleep Timer Toggle
                        TvFocusableIconButton(
                            onClick = {
                                val next = !showSleepTimerPanel
                                showSleepTimerPanel = next
                                if (next) {
                                    showQueueDrawer = false
                                    showSpeedSubtitlePanel = false
                                    showLiveMiniGuide = false
                                }
                                lastInteractionTime = System.currentTimeMillis()
                            },
                            tag = "player_sleep_timer_button"
                        ) {
                            val isTimerActive = sleepTimerMode != SleepTimerMode.OFF
                            val sleepTint = if (isTimerActive || showSleepTimerPanel) RetroGold else Color.White.copy(alpha = 0.85f)
                            val sleepShortText = when {
                                sleepTimerMode == SleepTimerMode.OFF -> stringResource(R.string.sleep_timer_label)
                                sleepTimerMode == SleepTimerMode.END_OF_SHORT -> stringResource(R.string.sleep_timer_end_short_badge)
                                else -> formatSleepTimerCountdown(sleepTimerRemainingMs)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Default.Bedtime,
                                    contentDescription = stringResource(R.string.sleep_timer_title),
                                    tint = sleepTint,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(text = sleepShortText, color = sleepTint, fontSize = 8.sp)
                            }
                        }

                        // "Did You Know?" AI Historical Context Cards Toggle
                        TvFocusableIconButton(
                            onClick = {
                                isDidYouKnowEnabled = !isDidYouKnowEnabled
                                lastInteractionTime = System.currentTimeMillis()
                            },
                            tag = "player_did_you_know_toggle"
                        ) {
                            val factTint = if (isDidYouKnowEnabled) RetroGold else Color.White.copy(alpha = 0.85f)
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Default.Lightbulb,
                                    contentDescription = stringResource(R.string.did_you_know_toggle_desc),
                                    tint = factTint,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = if (isDidYouKnowEnabled) stringResource(R.string.facts_on) else stringResource(R.string.facts_off),
                                    color = factTint,
                                    fontSize = 8.sp
                                )
                            }
                        }

                        // PiP Button
                        TvFocusableIconButton(
                            onClick = onEnterPip,
                            tag = "player_pip_button"
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Default.PictureInPicture,
                                    contentDescription = stringResource(R.string.pip_desc),
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(text = stringResource(R.string.pip_label), color = Color.White.copy(alpha = 0.8f), fontSize = 8.sp)
                            }
                        }

                        // Film Effect Switcher
                        TvFocusableIconButton(
                            onClick = {
                                val nextEffect = when (filmEffect) {
                                    FilmEffect.CLEAN -> FilmEffect.SEPIA_GRAIN
                                    FilmEffect.SEPIA_GRAIN -> FilmEffect.BLACK_WHITE
                                    FilmEffect.BLACK_WHITE -> FilmEffect.CRT_GLOW
                                    FilmEffect.CRT_GLOW -> FilmEffect.CLEAN
                                }
                                onEffectChange(nextEffect)
                                lastInteractionTime = System.currentTimeMillis()
                            },
                            modifier = Modifier.focusRequester(filmEffectFocusRequester),
                            tag = "player_film_effect_button"
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Default.MovieFilter,
                                    contentDescription = stringResource(R.string.vintage_filter_desc),
                                    tint = RetroGold,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(text = stringResource(filmEffect.titleRes).take(5), color = RetroGold, fontSize = 8.sp)
                            }
                        }

                        // Aspect Ratio Toggle
                        TvFocusableIconButton(
                            onClick = {
                                val nextMode = when (aspectMode) {
                                    AspectMode.ORIGINAL -> AspectMode.FIT
                                    AspectMode.FIT -> AspectMode.FILL
                                    AspectMode.FILL -> AspectMode.ORIGINAL
                                }
                                onAspectChange(nextMode)
                                lastInteractionTime = System.currentTimeMillis()
                            },
                            tag = "player_aspect_ratio_button"
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Default.AspectRatio,
                                    contentDescription = stringResource(R.string.aspect_ratio_desc),
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(text = stringResource(aspectMode.titleRes).take(4), color = Color.White.copy(alpha = 0.8f), fontSize = 8.sp)
                            }
                        }

                        // Closed Captions Toggle (shown when sidecar subtitle is resolved)
                        if (!subtitleUrl.isNullOrBlank()) {
                            TvFocusableIconButton(
                                onClick = {
                                    areSubtitlesEnabled = !areSubtitlesEnabled
                                    exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters
                                        .buildUpon()
                                        .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, !areSubtitlesEnabled)
                                        .build()
                                    lastInteractionTime = System.currentTimeMillis()
                                },
                                tag = "player_cc_button"
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = Icons.Default.ClosedCaption,
                                        contentDescription = stringResource(R.string.closed_captions_desc),
                                        tint = if (areSubtitlesEnabled) RetroGold else Color.White.copy(alpha = 0.6f),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = if (areSubtitlesEnabled) stringResource(R.string.cc_on) else stringResource(R.string.cc_off),
                                        color = if (areSubtitlesEnabled) RetroGold else Color.White.copy(alpha = 0.7f),
                                        fontSize = 8.sp
                                    )
                                }
                            }
                        }

                        // Orientation Rotate Button (only on mobile/tablet touch devices, hidden on TV)
                        if (!isTelevision) {
                            TvFocusableIconButton(
                                onClick = {
                                    onToggleOrientation()
                                    lastInteractionTime = System.currentTimeMillis()
                                },
                                tag = "player_orientation_button"
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = Icons.Default.ScreenRotation,
                                        contentDescription = stringResource(R.string.rotate_label),
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(text = stringResource(R.string.rotate_label), color = Color.White.copy(alpha = 0.8f), fontSize = 8.sp)
                                }
                            }
                        }
                    }
                }

                // Center Controls (Rewind 10s, Play/Pause, Forward 10s) - hidden while spinner is active
                if (!isResolving && !isBuffering) {
                    Row(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalArrangement = Arrangement.spacedBy(28.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (!isLiveTvMode) {
                            TvFocusableIconButton(
                                onClick = {
                                    val newPos = (exoPlayer.currentPosition - 10000L).coerceAtLeast(0L)
                                    exoPlayer.seekTo(newPos)
                                    currentPositionMs = newPos
                                    showRewindGesture = true
                                    lastInteractionTime = System.currentTimeMillis()
                                },
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.5f)),
                                tag = "player_rewind_button"
                            ) {
                                Icon(
                                    imageVector = Icons.Default.FastRewind,
                                    contentDescription = stringResource(R.string.rewind_10s),
                                    tint = Color.White,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        }

                        TvFocusableIconButton(
                            onClick = {
                                if (isPlaying) exoPlayer.pause() else exoPlayer.play()
                                lastInteractionTime = System.currentTimeMillis()
                            },
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape)
                                .background(RetroGold),
                            tag = "player_play_pause_button"
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = if (isPlaying) stringResource(R.string.pause) else stringResource(R.string.play),
                                tint = CinemaBlack,
                                modifier = Modifier.size(40.dp)
                            )
                        }

                        if (!isLiveTvMode) {
                            TvFocusableIconButton(
                                onClick = {
                                    val target = exoPlayer.currentPosition + 10_000L
                                    val newPos = if (durationMs > 0L) target.coerceAtMost(durationMs) else target
                                    exoPlayer.seekTo(newPos)
                                    currentPositionMs = newPos
                                    showForwardGesture = true
                                    lastInteractionTime = System.currentTimeMillis()
                                },
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.5f)),
                                tag = "player_forward_button"
                            ) {
                                Icon(
                                    imageVector = Icons.Default.FastForward,
                                    contentDescription = stringResource(R.string.forward_10s),
                                    tint = Color.White,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        }
                    }
                }

                // Bottom Timeline Scrubber (VOD) or Live Broadcast Bar (24/7 Live TV)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(horizontal = 24.dp, vertical = 14.dp)
                ) {
                    val totalDuration = if (durationMs > 0) durationMs.toFloat() else 1f
                    val currentPosFloat = if (isUserSeeking) seekSliderPosition else currentPositionMs.toFloat()

                    if (isLiveTvMode) {
                        LinearProgressIndicator(
                            progress = { (currentPosFloat / totalDuration).coerceIn(0f, 1f) },
                            color = RetroRuby,
                            trackColor = Color.White.copy(alpha = 0.25f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .testTag("player_live_progress")
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                TvFocusableIconButton(
                                    onClick = {
                                        onChannelSurf(-1)
                                        lastInteractionTime = System.currentTimeMillis()
                                    },
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color.White.copy(alpha = 0.14f)),
                                    tag = "player_channel_down_button"
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.KeyboardArrowDown,
                                            contentDescription = stringResource(R.string.live_ch_prev),
                                            tint = RetroGold,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = stringResource(R.string.live_ch_prev),
                                            color = Color.White,
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                TvFocusableIconButton(
                                    onClick = {
                                        onChannelSurf(1)
                                        lastInteractionTime = System.currentTimeMillis()
                                    },
                                    modifier = Modifier
                                        .focusRequester(nextShortFocusRequester)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color.White.copy(alpha = 0.14f)),
                                    tag = "player_channel_up_button"
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = stringResource(R.string.live_ch_next),
                                            color = Color.White,
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Icon(
                                            imageVector = Icons.Default.KeyboardArrowUp,
                                            contentDescription = stringResource(R.string.live_ch_next),
                                            tint = RetroGold,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }

                            upNextCartoon?.let { next ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier
                                        .weight(1f, fill = false)
                                        .padding(start = 12.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.LiveTv,
                                        contentDescription = null,
                                        tint = RetroGold,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = "${stringResource(R.string.live_up_next_label)}: ${next.title}",
                                        color = RetroCream.copy(alpha = 0.9f),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    } else {
                        Slider(
                            value = (currentPosFloat / totalDuration).coerceIn(0f, 1f),
                            onValueChange = { ratio ->
                                isUserSeeking = true
                                seekSliderPosition = ratio * totalDuration
                                lastInteractionTime = System.currentTimeMillis()
                            },
                            onValueChangeFinished = {
                                exoPlayer.seekTo(seekSliderPosition.toLong())
                                currentPositionMs = seekSliderPosition.toLong()
                                isUserSeeking = false
                                lastInteractionTime = System.currentTimeMillis()
                            },
                            colors = SliderDefaults.colors(
                                thumbColor = RetroGold,
                                activeTrackColor = RetroGold,
                                inactiveTrackColor = Color.White.copy(alpha = 0.25f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("player_timeline_slider")
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = formatTimeMs(if (isUserSeeking) seekSliderPosition.toLong() else currentPositionMs),
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )

                            // Next short in marathon button
                            TvFocusableIconButton(
                                onClick = {
                                    onPlayNext()
                                    lastInteractionTime = System.currentTimeMillis()
                                },
                                modifier = Modifier.focusRequester(nextShortFocusRequester),
                                tag = "player_next_button"
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = stringResource(R.string.next_short),
                                        color = Color.White.copy(alpha = 0.9f),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(
                                        imageVector = Icons.Default.SkipNext,
                                        contentDescription = stringResource(R.string.next_short),
                                        tint = RetroGold,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }

                            Text(
                                text = formatTimeMs(durationMs),
                                color = Color.White.copy(alpha = 0.7f),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }

        // In-Player Bedtime Sleep Timer Picker Overlay (extracted)
        PlayerSleepTimerPanel(
            visible = showSleepTimerPanel && !isInPipMode && !isEnded,
            sleepTimerMode = sleepTimerMode,
            onSelectSleepTimer = { mode ->
                onSelectSleepTimer(mode)
                showSleepTimerPanel = false
                restoreRootFocus()
                lastInteractionTime = System.currentTimeMillis()
            },
            onClose = {
                showSleepTimerPanel = false
                restoreRootFocus()
            },
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(top = 74.dp, end = 20.dp, start = 20.dp)
        )

        // In-Player Playback Speed & Subtitle Styling Overlay (extracted)
        PlayerSpeedSubtitlePanel(
            visible = showSpeedSubtitlePanel && !isInPipMode && !isEnded,
            isLiveTvMode = isLiveTvMode,
            playbackSpeed = playbackSpeed,
            subtitleSize = subtitleSize,
            subtitleStyle = subtitleStyle,
            onSelectPlaybackSpeed = {
                onSelectPlaybackSpeed(it)
                lastInteractionTime = System.currentTimeMillis()
            },
            onSelectSubtitleSize = {
                onSelectSubtitleSize(it)
                lastInteractionTime = System.currentTimeMillis()
            },
            onSelectSubtitleStyle = {
                onSelectSubtitleStyle(it)
                lastInteractionTime = System.currentTimeMillis()
            },
            onClose = {
                showSpeedSubtitlePanel = false
                restoreRootFocus()
            },
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(top = 74.dp, end = 20.dp, start = 20.dp)
        )

        // In-Player Live TV Mini-Guide Channel Overlay
        LiveMiniGuideOverlay(
            visible = showLiveMiniGuide && isLiveTvMode && !isInPipMode && !isEnded,
            channels = liveChannels,
            activeChannelId = activeLiveChannel?.id,
            onSelectChannel = { channel ->
                showLiveMiniGuide = false
                lastInteractionTime = System.currentTimeMillis()
                onTuneLiveChannel(channel)
            },
            onDismiss = {
                showLiveMiniGuide = false
                restoreRootFocus()
            },
            modifier = Modifier.align(Alignment.CenterEnd)
        )

        // Interactive Up Next Queue Side Drawer Overlay
        AnimatedVisibility(
            visible = showQueueDrawer && !isInPipMode && !isEnded,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(180)),
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .fillMaxHeight()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(top = 12.dp, bottom = 12.dp, end = 12.dp, start = 12.dp)
        ) {
            val upcomingCount = (playbackQueue.size - 1 - playbackQueueIndex).coerceAtLeast(0)
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = CinemaDark.copy(alpha = 0.96f),
                border = androidx.compose.foundation.BorderStroke(1.5.dp, RetroGold.copy(alpha = 0.55f)),
                shadowElevation = 20.dp,
                modifier = Modifier
                    .widthIn(max = 380.dp)
                    .fillMaxWidth(0.92f)
                    .fillMaxHeight()
                    .testTag("player_queue_drawer")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Drawer Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.QueueMusic,
                                    contentDescription = null,
                                    tint = RetroGold,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = stringResource(R.string.queue_drawer_title),
                                    color = Color.White,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            val subtitleText = if (!playbackQueueLabel.isNullOrBlank()) {
                                "$playbackQueueLabel • ${stringResource(R.string.queue_up_next_count, upcomingCount)}"
                            } else {
                                stringResource(R.string.queue_up_next_count, upcomingCount)
                            }
                            Text(
                                text = subtitleText,
                                color = RetroGold,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        var closeQueueFocused by remember { mutableStateOf(false) }
                        IconButton(
                            onClick = {
                                showQueueDrawer = false
                                restoreRootFocus()
                                lastInteractionTime = System.currentTimeMillis()
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .focusRequester(queueDrawerFocusRequester)
                                .onFocusChanged { closeQueueFocused = it.isFocused }
                                .background(
                                    if (closeQueueFocused) RetroGold else CinemaSurfaceVariant,
                                    CircleShape
                                )
                                .testTag("player_queue_close_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = stringResource(R.string.close),
                                tint = if (closeQueueFocused) CinemaBlack else Color.White
                            )
                        }
                    }

                    if (isLiveTvMode) {
                        Surface(
                            color = RetroRuby.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(10.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, RetroRuby.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = stringResource(R.string.queue_live_schedule_note),
                                color = RetroCream,
                                fontSize = 11.5.sp,
                                lineHeight = 16.sp,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }

                    if (playbackQueue.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(R.string.queue_empty_label),
                                color = Color.White.copy(alpha = 0.7f),
                                fontSize = 13.sp
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            itemsIndexed(
                                items = playbackQueue,
                                key = { idx, item -> "${idx}_${item.id}" }
                            ) { idx, item ->
                                val isCurrent = idx == playbackQueueIndex
                                val isUpcoming = idx > playbackQueueIndex
                                var rowFocused by remember { mutableStateOf(false) }

                                Surface(
                                    color = when {
                                        isCurrent -> RetroGold.copy(alpha = 0.18f)
                                        rowFocused -> CinemaSurfaceVariant
                                        else -> CinemaSurface
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    border = androidx.compose.foundation.BorderStroke(
                                        width = if (isCurrent || rowFocused) 1.5.dp else 1.dp,
                                        color = when {
                                            rowFocused -> Color.White
                                            isCurrent -> RetroGold
                                            else -> CinemaBorder
                                        }
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .onFocusChanged { rowFocused = it.isFocused }
                                        .testTag("player_queue_item_$idx")
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable(enabled = !isLiveTvMode && !isCurrent) {
                                                onJumpToQueueIndex(idx)
                                                lastInteractionTime = System.currentTimeMillis()
                                            }
                                            .padding(start = 10.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        AsyncImage(
                                            model = item.thumbnailUrl,
                                            contentDescription = item.title,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .size(width = 56.dp, height = 36.dp)
                                                .clip(RoundedCornerShape(6.dp))
                                        )

                                        Spacer(modifier = Modifier.width(10.dp))

                                        Column(modifier = Modifier.weight(1f)) {
                                            if (isCurrent) {
                                                Text(
                                                    text = stringResource(R.string.queue_now_playing_badge),
                                                    color = RetroGold,
                                                    fontSize = 9.5.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    letterSpacing = 0.6.sp
                                                )
                                            }
                                            Text(
                                                text = item.title,
                                                color = if (idx < playbackQueueIndex) Color.White.copy(alpha = 0.6f) else Color.White,
                                                fontSize = 12.5.sp,
                                                fontWeight = if (isCurrent) FontWeight.ExtraBold else FontWeight.SemiBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "${item.year} • ${item.runtime}",
                                                color = RetroCream.copy(alpha = 0.65f),
                                                fontSize = 10.5.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }

                                        if (!isLiveTvMode && isUpcoming) {
                                            if (idx > playbackQueueIndex + 1) {
                                                IconButton(
                                                    onClick = {
                                                        onMoveQueueItem(idx, idx - 1)
                                                        lastInteractionTime = System.currentTimeMillis()
                                                    },
                                                    modifier = Modifier
                                                        .size(48.dp)
                                                        .testTag("player_queue_up_$idx")
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.ArrowUpward,
                                                        contentDescription = stringResource(R.string.playlist_move_up_desc),
                                                        tint = RetroCream,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            }
                                            if (idx < playbackQueue.lastIndex) {
                                                IconButton(
                                                    onClick = {
                                                        onMoveQueueItem(idx, idx + 1)
                                                        lastInteractionTime = System.currentTimeMillis()
                                                    },
                                                    modifier = Modifier
                                                        .size(48.dp)
                                                        .testTag("player_queue_down_$idx")
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.ArrowDownward,
                                                        contentDescription = stringResource(R.string.playlist_move_down_desc),
                                                        tint = RetroCream,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            }
                                            IconButton(
                                                onClick = {
                                                    onRemoveQueueItem(idx)
                                                    lastInteractionTime = System.currentTimeMillis()
                                                },
                                                modifier = Modifier
                                                    .size(48.dp)
                                                    .testTag("player_queue_remove_$idx")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.DeleteOutline,
                                                    contentDescription = stringResource(R.string.queue_remove_item_desc),
                                                    tint = RetroRuby,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TvFocusableIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tag: String = "",
    content: @Composable () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.15f else 1.0f,
        animationSpec = spring(),
        label = "tv_focus_scale"
    )

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .onFocusChanged { isFocused = it.isFocused }
            .then(
                if (isFocused) Modifier.border(2.dp, RetroGold, RoundedCornerShape(8.dp))
                else Modifier
            )
            .clickable(onClick = onClick)
            .padding(4.dp)
            .testTag(tag),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

private fun formatTimeMs(timeMs: Long): String {
    if (timeMs <= 0) return "00:00"
    val totalSeconds = timeMs / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return String.format(java.util.Locale.US, "%02d:%02d", minutes, seconds)
}

internal tailrec fun Context.findHostActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findHostActivity()
    else -> null
}

