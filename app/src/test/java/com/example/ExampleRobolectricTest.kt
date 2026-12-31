package com.example

import android.content.Context
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.test.core.app.ApplicationProvider
import com.example.data.ai.ArchivalHistorianHelper
import com.example.data.ai.CartoonTriviaAiService
import com.example.data.backup.LibraryBackupManager
import com.example.data.engagement.AppSuggestion
import com.example.data.engagement.EngagementManager
import com.example.data.engagement.SuggestionType
import com.example.data.live.LiveTvChannelEngine
import com.example.data.local.CustomPlaylistEntity
import com.example.data.local.CustomPlaylistWithItems
import com.example.data.local.DownloadStatus
import com.example.data.local.DownloadedCartoonEntity
import com.example.data.local.RetroToonDatabase
import com.example.data.local.SmartPlaylistsEngine
import com.example.data.model.CartoonItem
import com.example.data.model.CartoonSeriesCatalog
import com.example.data.repository.CartoonRepository
import com.example.data.download.DownloadHelper
import com.example.data.settings.DownloadStorageCapOption
import com.example.data.settings.KidsSafeSettings
import com.example.data.settings.PlaybackSpeedOption
import com.example.data.settings.SearchSortOption
import com.example.data.settings.SleepTimerMode
import com.example.data.settings.SubtitleSizeOption
import com.example.data.settings.SubtitleStyleOption
import com.example.data.settings.UserPreferencesManager
import com.example.data.tv.AndroidTvWatchNextHelper
import com.example.ui.AspectMode
import com.example.ui.FilmEffect
import com.example.ui.RetroToonViewModel
import com.example.ui.UiState
import com.example.ui.detail.CartoonDetailDialog
import com.example.ui.downloads.DownloadsScreen
import com.example.ui.engagement.SuggestionDialog
import com.example.ui.family.BedtimeLockDialog
import com.example.ui.family.ParentalPinDialog
import com.example.ui.family.PinDialogPurpose
import com.example.ui.home.HomeScreen
import com.example.ui.home.SearchView
import com.example.ui.home.matchesDecadeFilter
import com.example.ui.home.matchesStudioFilter
import com.example.ui.live.LiveTvGuideScreen
import com.example.ui.onboarding.WelcomeGuideDialog
import com.example.ui.player.LiveMiniGuideOverlay
import com.example.ui.player.PlayerSleepTimerPanel
import com.example.ui.player.PlayerSpeedSubtitlePanel
import com.example.ui.playlists.AddToPlaylistDialog
import com.example.ui.playlists.CreatePlaylistDialog
import com.example.ui.playlists.PlaylistDetailDialog
import com.example.ui.playlists.SmartPlaylistsSection
import com.example.ui.settings.SettingsDialog
import com.example.ui.settings.formatSleepTimerBadge
import com.example.ui.settings.formatSleepTimerCountdown
import com.example.ui.splash.RetroSplashScreen
import com.example.ui.theme.RetroToonTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExampleRobolectricTest {

  // Local test-only fixtures (production CartoonRepository contains zero hardcoded sample lists)
  private fun fixtureItem(
    id: String,
    title: String,
    creator: String,
    year: String,
    runtime: String = "8m",
    category: String = "Classics",
    description: String = "Public domain archival test fixture."
  ) = CartoonItem(
    id = id,
    title = title,
    description = description,
    creator = creator,
    year = year,
    runtime = runtime,
    thumbnailUrl = "https://archive.org/services/img/$id",
    videoStreamUrl = "https://archive.org/download/$id/$id.mp4",
    category = category
  )

  private fun sampleSupermanItems(): List<CartoonItem> = listOf(
    fixtureItem("superman_the_mechanical_monsters", "Superman: The Mechanical Monsters", "Fleischer Studios", "1941", "10m", "Superman"),
    fixtureItem("superman_mad_scientist", "Superman: The Mad Scientist", "Fleischer Studios", "1941", "10m", "Superman"),
    fixtureItem("superman_billion_dollar_limited", "Superman: Billion Dollar Limited", "Fleischer Studios", "1942", "9m", "Superman")
  )

  private fun samplePopeyeItems(): List<CartoonItem> = listOf(
    fixtureItem("popeye_sinbad", "Popeye the Sailor Meets Sindbad the Sailor", "Fleischer Studios", "1936", "16m", "Popeye"),
    fixtureItem("popeye_ali_baba", "Popeye the Sailor Meets Ali Baba's Forty Thieves", "Fleischer Studios", "1937", "17m", "Popeye")
  )

  private fun sampleBettyItems(): List<CartoonItem> = listOf(
    fixtureItem("betty_boop_minnie_the_moocher", "Betty Boop: Minnie the Moocher", "Fleischer Studios", "1932", "8m", "Betty Boop"),
    fixtureItem("betty_boop_snow_white", "Betty Boop: Snow-White", "Fleischer Studios", "1933", "7m", "Betty Boop")
  )

  private fun sampleClassicsSciFiItems(): List<CartoonItem> = listOf(
    fixtureItem("a_tale_of_two_kitties_1942", "Merrie Melodies: A Tale of Two Kitties", "Leon Schlesinger Productions", "1942", "7m", "Slapstick & Sci-Fi"),
    fixtureItem("casper_the_friendly_ghost_1945", "Casper: The Friendly Ghost", "Famous Studios", "1945", "8m", "Slapstick & Sci-Fi"),
    fixtureItem("way_back_when_a_nag_was_only_a_horse", "Stone Age: Way Back When a Nag Was Only a Horse", "Fleischer Studios", "1940", "7m", "Slapstick & Sci-Fi"),
    fixtureItem("colonel_bleep_space_age", "Colonel Bleep: Space Age Adventure", "Soundac Productions", "1957", "6m", "Slapstick & Sci-Fi"),
    fixtureItem("felix_the_cat_bold_king_cole", "Felix the Cat: Bold King Cole", "Van Beuren Studios", "1936", "7m", "Slapstick & Sci-Fi")
  )

  private fun sampleSerialsItems(): List<CartoonItem> = listOf(
    fixtureItem("buster_keaton_cops", "Buster Keaton: Cops", "Buster Keaton Productions", "1922", "18m", "Classics"),
    fixtureItem("three_stooges_disorder_in_the_court", "The Three Stooges: Disorder in the Court", "Columbia Pictures", "1936", "17m", "Classics")
  )

  private fun sampleFeaturedItems(): List<CartoonItem> =
    listOf(
      sampleSupermanItems().first(),
      samplePopeyeItems().first(),
      sampleBettyItems().first(),
      sampleClassicsSciFiItems().first(),
      sampleSerialsItems().first()
    )

  @Test
  fun `read app_name from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("RetroToon TV", appName)
  }

  @Test
  fun `catalog cache persists and restores items cleanly with zero hardcoded fallback`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repository = CartoonRepository(context)
    repository.clearCatalogCache()

    // Fresh cache contains zero hardcoded sample items
    assertTrue(repository.loadCachedCategory("featured").isEmpty())
    assertTrue(repository.loadCachedCategory("superman").isEmpty())

    // Persist and restore live-fetched items via local cache
    val featured = sampleFeaturedItems()
    repository.saveCachedCategory("featured", featured)
    val restored = repository.loadCachedCategory("featured")
    assertEquals(featured.size, restored.size)
    assertEquals("superman_the_mechanical_monsters", restored.first().id)
    assertTrue(restored.first().getResolvedStreamUrl().contains("archive.org"))

    repository.clearCatalogCache()
    assertTrue(repository.loadCachedCategory("featured").isEmpty())
  }

  @Test
  fun `stream candidates resolution prefers local offline download before network`() = runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repository = CartoonRepository(context)
    val featured = sampleFeaturedItems().first()

    // Create a local downloaded MP4 file and record it as COMPLETED in Room v4
    val offlineFile = File(context.cacheDir, "offline_test_${featured.id}.mp4")
    offlineFile.writeBytes(byteArrayOf(0x00, 0x00, 0x00, 0x20, 0x66, 0x74, 0x79, 0x70))
    val db = RetroToonDatabase.getInstance(context)
    db.downloadedCartoonDao().upsertDownload(
      DownloadedCartoonEntity.fromCartoonItem(
        item = featured,
        localFilePath = offlineFile.absolutePath,
        sourceUrl = featured.getResolvedStreamUrl(),
        status = DownloadStatus.COMPLETED
      ).copy(progressPercent = 100, downloadedBytes = offlineFile.length(), totalBytes = offlineFile.length())
    )

    try {
      val localUri = repository.getOfflineFileUri(featured.id)
      assertNotNull(localUri)
      assertTrue(localUri!!.startsWith("file://"))

      // Offline-first stream resolution immediately returns the local file URI
      val offlineCandidates = repository.resolveAllStreamUrls(featured, preferOffline = true)
      assertTrue(offlineCandidates.isNotEmpty())
      assertEquals(localUri, offlineCandidates.first())

      // Observed Flow emits the saved download
      val savedDownloads = repository.downloadedCartoons.first()
      assertTrue(savedDownloads.any { it.id == featured.id && it.status == DownloadStatus.COMPLETED })
    } finally {
      db.downloadedCartoonDao().deleteDownload(featured.id)
      offlineFile.delete()
    }
  }

  @Test
  fun `watchlist toggle persists correctly`() = runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repository = CartoonRepository(context)
    val featured = sampleFeaturedItems().first()
    repository.clearWatchlist()

    assertFalse(repository.watchlist.value.contains(featured.id))
    repository.toggleWatchlist(featured)
    assertTrue(repository.watchlist.value.contains(featured.id))
    repository.toggleWatchlist(featured)
    assertFalse(repository.watchlist.value.contains(featured.id))
  }

  @Test
  fun `engagement manager does not prompt during playback`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val engagement = EngagementManager(context)

    // Below threshold (3 shorts) must stay quiet
    repeat(3) { engagement.recordShortCompleted() }
    assertNull(engagement.evaluatePendingSuggestion(isCurrentlyPlaying = false))

    repeat(7) { engagement.recordShortCompleted() }
    val promptWhilePlaying = engagement.evaluatePendingSuggestion(isCurrentlyPlaying = true)
    assertNull(promptWhilePlaying)

    val promptWhenIdle = engagement.evaluatePendingSuggestion(isCurrentlyPlaying = false)
    assertNotNull(promptWhenIdle)
    assertEquals(SuggestionType.RATE_APP, promptWhenIdle?.type)

    // Per-session cap prevents showing again in the same session
    assertNull(engagement.evaluatePendingSuggestion(isCurrentlyPlaying = false))
  }

  @Test
  fun `engagement manager dismisses forever and records cooldown on close`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val engagement = EngagementManager(context)

    repeat(10) { engagement.recordShortCompleted() }
    engagement.recordDismissed(SuggestionType.RATE_APP)
    assertNull(engagement.evaluatePendingSuggestion(isCurrentlyPlaying = false))

    val freshInstance = EngagementManager(context)
    assertNull(freshInstance.evaluatePendingSuggestion(isCurrentlyPlaying = false))

    freshInstance.dismissForever(SuggestionType.RATE_APP)
    val prompt = freshInstance.evaluatePendingSuggestion(isCurrentlyPlaying = false)
    assertNull(prompt)
  }

  @Test
  fun `verify splash screen composes successfully`() {
    val controller = Robolectric.buildActivity(ComponentActivity::class.java).setup()
    val activity = controller.get()
    activity.setContent {
      RetroToonTheme {
        RetroSplashScreen(onFinished = {})
      }
    }
    assertNotNull(activity.window.decorView)
  }

  @Test
  fun `verify home screen and detail dialog compose successfully`() {
    val featured = sampleFeaturedItems()
    val controller = Robolectric.buildActivity(ComponentActivity::class.java).setup()
    val activity = controller.get()
    activity.setContent {
      RetroToonTheme {
        HomeScreen(
          uiState = UiState(
            isLoading = false,
            heroItem = featured.firstOrNull(),
            featuredList = featured,
            supermanList = sampleSupermanItems(),
            popeyeList = samplePopeyeItems(),
            bettyList = sampleBettyItems(),
            classicsSciFiList = sampleClassicsSciFiItems(),
            serialsList = sampleSerialsItems()
          ),
          onTabSelected = {},
          onCategoryFilterSelected = {},
          onPlay = {},
          onSelectDetail = {},
          onToggleWatchlist = {},
          onSetHero = {},
          onSearchQueryChanged = {}
        )

        featured.firstOrNull()?.let { cartoon ->
          CartoonDetailDialog(
            cartoon = cartoon,
            onDismiss = {},
            onPlay = {},
            onToggleWatchlist = {}
          )
        }
      }
    }
    assertNotNull(activity.window.decorView)
  }

  @Test
  fun `verify home screen renders loading and offline empty states cleanly`() {
    val controller = Robolectric.buildActivity(ComponentActivity::class.java).setup()
    val activity = controller.get()

    activity.setContent {
      RetroToonTheme {
        HomeScreen(
          uiState = UiState(isLoading = true, isCatalogOfflineEmpty = false),
          onTabSelected = {},
          onCategoryFilterSelected = {},
          onPlay = {},
          onSelectDetail = {},
          onToggleWatchlist = {},
          onSetHero = {},
          onSearchQueryChanged = {}
        )
      }
    }
    assertNotNull(activity.window.decorView)

    activity.setContent {
      RetroToonTheme {
        HomeScreen(
          uiState = UiState(isLoading = false, isCatalogOfflineEmpty = true),
          onTabSelected = {},
          onCategoryFilterSelected = {},
          onPlay = {},
          onSelectDetail = {},
          onToggleWatchlist = {},
          onSetHero = {},
          onSearchQueryChanged = {},
          onRetryLoadCatalog = {}
        )
      }
    }
    assertNotNull(activity.window.decorView)
  }

  @Test
  fun `verify DownloadsScreen composes cleanly in empty and populated states`() {
    val item = sampleSupermanItems().first()
    val sampleRecord = DownloadedCartoonEntity.fromCartoonItem(
      item = item,
      localFilePath = "/tmp/retrotoon_test.mp4",
      sourceUrl = item.getResolvedStreamUrl(),
      status = DownloadStatus.COMPLETED
    ).copy(progressPercent = 100, downloadedBytes = 12_500_000L, totalBytes = 12_500_000L)

    val controller = Robolectric.buildActivity(ComponentActivity::class.java).setup()
    val activity = controller.get()
    activity.setContent {
      RetroToonTheme {
        DownloadsScreen(
          downloads = emptyList(),
          isWideScreen = true,
          onPlayOffline = {},
          onPlayOfflineMarathon = {},
          onRetryDownload = {},
          onCancelDownload = {},
          onDeleteDownload = {},
          onBrowseClick = {}
        )
      }
    }
    assertNotNull(activity.window.decorView)

    activity.setContent {
      RetroToonTheme {
        DownloadsScreen(
          downloads = listOf(sampleRecord),
          isWideScreen = false,
          onPlayOffline = {},
          onPlayOfflineMarathon = {},
          onRetryDownload = {},
          onCancelDownload = {},
          onDeleteDownload = {},
          onBrowseClick = {}
        )
      }
    }
    assertNotNull(activity.window.decorView)
  }

  @Test
  fun `verify MainActivity keep-screen-awake toggles FLAG_KEEP_SCREEN_ON cleanly`() {
    val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
    val activity = controller.get()

    activity.updateKeepScreenAwake(true)
    val flagsWhenAwake = activity.window.attributes.flags
    assertTrue((flagsWhenAwake and WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) != 0)
    assertTrue(activity.window.decorView.keepScreenOn)

    activity.updateKeepScreenAwake(false)
    val flagsWhenIdle = activity.window.attributes.flags
    assertEquals(0, flagsWhenIdle and WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    assertFalse(activity.window.decorView.keepScreenOn)
  }

  @Test
  fun `verify suggestion dialog composes successfully`() {
    val controller = Robolectric.buildActivity(ComponentActivity::class.java).setup()
    val activity = controller.get()
    activity.setContent {
      RetroToonTheme {
        SuggestionDialog(
          suggestion = AppSuggestion(
            type = SuggestionType.RATE_APP,
            title = "Enjoying Vintage Cartoons?",
            subtitle = "Help us keep public domain animation free and accessible by rating RetroToon TV on Google Play!",
            primaryButtonText = "Rate 5 Stars ★",
            secondaryButtonText = "Remind Later"
          ),
          onPrimaryAction = {},
          onSecondaryAction = {},
          onNeverShowAgain = {},
          onDismiss = {}
        )
      }
    }
    assertNotNull(activity.window.decorView)
  }

  @Test
  fun `verify category filter renders all categories cleanly`() {
    val featured = sampleFeaturedItems()
    val controller = Robolectric.buildActivity(ComponentActivity::class.java).setup()
    val activity = controller.get()

    listOf("ALL", "CARTOONS", "SERIALS", "VINTAGE", "SUPERMAN", "POPEYE", "BETTY").forEach { category ->
      var selectedCategory = category
      activity.setContent {
        RetroToonTheme {
          HomeScreen(
            uiState = UiState(
              categoryFilter = selectedCategory,
              heroItem = featured.firstOrNull(),
              featuredList = featured,
              supermanList = sampleSupermanItems(),
              popeyeList = samplePopeyeItems(),
              bettyList = sampleBettyItems(),
              classicsSciFiList = sampleClassicsSciFiItems(),
              serialsList = sampleSerialsItems()
            ),
            onTabSelected = {},
            onCategoryFilterSelected = { selectedCategory = it },
            onPlay = {},
            onSelectDetail = {},
            onToggleWatchlist = {},
            onSetHero = {},
            onSearchQueryChanged = {}
          )
        }
      }
      assertNotNull(activity.window.decorView)
    }
  }

  @Test
  fun `verify category and offline download strings are present in resources`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    assertEquals("All Classics", context.getString(R.string.category_all))
    assertEquals("Cartoons", context.getString(R.string.category_cartoons))
    assertEquals("Serials", context.getString(R.string.category_serials))
    assertEquals("Vintage", context.getString(R.string.category_vintage))
    assertEquals("Superman (1941)", context.getString(R.string.category_superman))
    assertEquals("Popeye the Sailor", context.getString(R.string.category_popeye))
    assertEquals("Betty Boop", context.getString(R.string.category_betty))
    assertEquals("Show All", context.getString(R.string.category_clear_filter))
    assertEquals("Browsing Collection", context.getString(R.string.category_filter_label))
    assertEquals("Offline Downloads", context.getString(R.string.offline_downloads_title))
    assertEquals("Play Offline", context.getString(R.string.play_offline_action))
  }

  @Test
  fun `verify Room record recently watched and clear recently watched`() = runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repository = CartoonRepository(context)
    val item = sampleFeaturedItems().first()

    repository.recordRecentlyWatched(item, progressMs = 30000L, durationMs = 600000L)
    val recents = repository.recentlyWatched.first()
    assertTrue(recents.any { it.id == item.id })

    repository.clearRecentlyWatched()
    val cleared = repository.recentlyWatched.first()
    assertTrue(cleared.none { it.id == item.id })
  }

  @Test
  fun `verify watch progress and duration enrichment and completion reset`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repository = CartoonRepository(context)
    val item = sampleFeaturedItems().first()

    repository.saveWatchProgress(item.id, positionMs = 45000L, durationMs = 600000L)
    val enriched = repository.enrichWithUserData(listOf(item)).first()
    assertEquals(45000L, enriched.watchProgressMs)
    assertEquals(600000L, enriched.durationMs)

    // When position reaches near the end of duration, progress resets to 0L
    repository.saveWatchProgress(item.id, positionMs = 599000L, durationMs = 600000L)
    val completed = repository.enrichWithUserData(listOf(item)).first()
    assertEquals(0L, completed.watchProgressMs)
    assertEquals(600000L, completed.durationMs)
  }

  @Test
  fun `verify ArchivalHistorianHelper builds localized dossier and answers locally at zero cost`() = runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val superman = sampleSupermanItems().first()

    val note = ArchivalHistorianHelper.buildArchivalNote(context, superman)
    assertTrue(note.studioTechnique.contains("Fleischer"))
    assertTrue(note.spokenSummary.contains(superman.title))

    val answer = ArchivalHistorianHelper.askHistorian(
      context = context,
      cartoon = superman,
      question = "How was this animated?"
    ).getOrNull()
    assertNotNull(answer)
    assertTrue(answer!!.contains("Fleischer"))
  }

  @Test
  fun `verify RetroPlaybackService foreground MediaSessionService initializes cleanly`() {
    val serviceController = Robolectric.buildService(com.example.playback.RetroPlaybackService::class.java).create()
    val service = serviceController.get()
    assertNotNull(service)
    serviceController.destroy()
  }

  @Test
  fun `verify CartoonTriviaAiService generates localized Did You Know historical context facts`() = runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val popeye = samplePopeyeItems().first()

    val facts = CartoonTriviaAiService.getDidYouKnowFacts(context, popeye)
    assertTrue(facts.size >= 3)
    assertTrue(facts.all { it.categoryBadge.isNotBlank() && it.factText.isNotBlank() })
  }

  @Test
  fun `verify versionCode and versionName updated to 14 and 2_3`() {
    assertEquals(14, BuildConfig.VERSION_CODE)
    assertEquals("2.3", BuildConfig.VERSION_NAME)
  }

  @Test
  fun `verify DonationManager tiers resolve from string resources`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val manager = com.example.data.donation.DonationManager(context)
    val tiers = manager.playTiers
    assertEquals(4, tiers.size)
    assertEquals(context.getString(R.string.tier_1_title), tiers[0].title)
    assertEquals(context.getString(R.string.tier_4_desc), tiers[3].description)
  }

  @Test
  fun `verify ArchivalHistorianHelper topicKey routes accurately regardless of question language`() = runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val superman = sampleSupermanItems().first()

    val techAnswer = ArchivalHistorianHelper.askHistorian(
      context = context,
      cartoon = superman,
      question = "これはどのようにアニメーション化されましたか？",
      topicKey = "technique"
    ).getOrNull()
    assertNotNull(techAnswer)
    assertTrue(techAnswer!!.contains("Fleischer"))

    val pdAnswer = ArchivalHistorianHelper.askHistorian(
      context = context,
      cartoon = superman,
      question = "¿Por qué es de dominio público?",
      topicKey = "public_domain"
    ).getOrNull()
    assertNotNull(pdAnswer)
    assertTrue(pdAnswer!!.contains(superman.title))
  }

  @Test
  fun `verify RetroPlaybackService attaches and detaches player cleanly`() {
    val app = ApplicationProvider.getApplicationContext<android.app.Application>()
    val serviceController = Robolectric.buildService(com.example.playback.RetroPlaybackService::class.java).create()
    val service = serviceController.get()
    val binder = service.onBind(android.content.Intent(androidx.media3.session.MediaSessionService.SERVICE_INTERFACE))
    org.robolectric.Shadows.shadowOf(app).setComponentNameAndServiceForBindService(
      android.content.ComponentName(app, com.example.playback.RetroPlaybackService::class.java),
      binder
    )
    val player = androidx.media3.exoplayer.ExoPlayer.Builder(app).build()
    try {
      val future = com.example.playback.RetroPlaybackService.attachPlayerAndBindSession(app, player)
      assertNotNull(future)
      org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle()
      com.example.playback.RetroPlaybackService.detachPlayerAndReleaseController(player, future)
      org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle()
    } finally {
      player.release()
      serviceController.destroy()
      org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle()
    }
  }

  @Test
  fun `verify 24_7 LiveTvChannelEngine deterministic schedule and channel lineup`() {
    val channels = LiveTvChannelEngine.buildChannels(
      featured = sampleFeaturedItems(),
      superman = sampleSupermanItems(),
      popeye = samplePopeyeItems(),
      betty = sampleBettyItems(),
      classicsAndSciFi = sampleClassicsSciFiItems(),
      serials = sampleSerialsItems()
    )
    assertEquals(4, channels.size)

    val fixedNow = 1_760_000_000_000L
    val programA = LiveTvChannelEngine.getCurrentProgram(channels.first(), fixedNow)
    val programB = LiveTvChannelEngine.getCurrentProgram(channels.first(), fixedNow)
    assertNotNull(programA)
    assertEquals(programA?.currentItem?.id, programB?.currentItem?.id)
    assertEquals(programA?.offsetMs, programB?.offsetMs)
    assertTrue((programA?.durationMs ?: 0L) > 0L)

    val nextItem = LiveTvChannelEngine.getNextItemInChannel(
      channels.first(),
      programA!!.currentItem.id
    )
    assertNotNull(nextItem)
    assertEquals(programA.upNextItem.id, nextItem?.id)
  }

  @Test
  fun `verify Public Domain fallback suggestions trigger for copyrighted franchise queries`() {
    val tomJerry = LiveTvChannelEngine.detectCopyrightedFranchiseQuery("Tom and Jerry")
    assertNotNull(tomJerry)
    assertTrue(tomJerry!!.recommendedQueries.contains("Herman and Katnip"))

    val flintstones = LiveTvChannelEngine.detectCopyrightedFranchiseQuery("fling stone")
    assertNotNull(flintstones)
    assertTrue(flintstones!!.recommendedQueries.contains("Stone Age"))

    val jetsons = LiveTvChannelEngine.detectCopyrightedFranchiseQuery("jetson")
    assertNotNull(jetsons)
    assertTrue(jetsons!!.recommendedQueries.contains("Colonel Bleep"))

    val batman = LiveTvChannelEngine.detectCopyrightedFranchiseQuery("bat man and Robbin")
    assertNotNull(batman)
    assertTrue(batman!!.recommendedQueries.contains("Superman"))

    assertNull(LiveTvChannelEngine.detectCopyrightedFranchiseQuery("Popeye"))
  }

  @Test
  fun `verify LiveTvGuideScreen composes cleanly in populated and empty states`() {
    val channels = LiveTvChannelEngine.buildChannels(
      featured = sampleFeaturedItems(),
      superman = sampleSupermanItems(),
      popeye = samplePopeyeItems(),
      betty = sampleBettyItems(),
      classicsAndSciFi = sampleClassicsSciFiItems(),
      serials = sampleSerialsItems()
    )
    val controller = Robolectric.buildActivity(ComponentActivity::class.java).setup()
    val activity = controller.get()
    activity.setContent {
      RetroToonTheme {
        LiveTvGuideScreen(
          channels = channels,
          isWideScreen = true,
          onTuneChannel = {}
        )
      }
    }
    assertNotNull(activity.window.decorView)

    activity.setContent {
      RetroToonTheme {
        LiveTvGuideScreen(
          channels = emptyList(),
          isWideScreen = true,
          isLoading = false,
          onTuneChannel = {},
          onRetry = {}
        )
      }
    }
    assertNotNull(activity.window.decorView)
  }

  @Test
  fun `verify Room FavoriteSeriesDao and CartoonRepository save observe and remove favorite cartoon series`() = runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repository = CartoonRepository(context)
    val allSeries = CartoonSeriesCatalog.buildAllSeries(
      context = context,
      supermanList = sampleSupermanItems(),
      popeyeList = samplePopeyeItems(),
      bettyList = sampleBettyItems(),
      classicsSciFiList = sampleClassicsSciFiItems(),
      serialsList = sampleSerialsItems()
    )
    assertEquals(8, allSeries.size)

    val supermanSeries = allSeries.first { it.id == "series_superman" }
    assertEquals(context.getString(R.string.series_superman_title), supermanSeries.title)
    repository.clearFavoriteSeries()
    assertTrue(repository.favoriteSeries.first().isEmpty())

    // Save favorite series to local Room database
    val saved = repository.toggleFavoriteSeries(supermanSeries)
    assertTrue(saved)
    val favoritesAfterSave = repository.favoriteSeries.first()
    assertEquals(1, favoritesAfterSave.size)
    assertEquals("series_superman", favoritesAfterSave.first().id)
    assertTrue(favoritesAfterSave.first().isFavorite)

    // Toggle again to remove from local Room database
    val stillSaved = repository.toggleFavoriteSeries(supermanSeries)
    assertFalse(stillSaved)
    val favoritesAfterRemove = repository.favoriteSeries.first()
    assertTrue(favoritesAfterRemove.isEmpty())
  }

  @Test
  fun `verify Room watchlist removes last item cleanly without stale repopulation`() = runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repository = CartoonRepository(context)
    repository.clearWatchlist()
    val item = sampleFeaturedItems().first()

    repository.toggleWatchlist(item)
    assertTrue(repository.watchlist.value.contains(item.id))

    val db = RetroToonDatabase.getInstance(context)
    kotlinx.coroutines.withTimeout(3000L) {
      db.watchlistDao().getAllWatchlistIds().first { it.contains(item.id) }
    }

    repository.toggleWatchlist(item)
    assertFalse(repository.watchlist.value.contains(item.id))

    // Confirm Room table is truly empty after removing the last item
    val roomIds = kotlinx.coroutines.withTimeout(3000L) {
      db.watchlistDao().getAllWatchlistIds().first { it.none { id -> id == item.id } }
    }
    assertTrue(roomIds.none { it == item.id })
  }

  @Test
  fun `verify CartoonSeriesCatalog resolves parent series and filters episodes`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val superman = sampleSupermanItems()
    val popeye = samplePopeyeItems()
    val betty = sampleBettyItems()
    val sciFi = sampleClassicsSciFiItems()
    val serials = sampleSerialsItems()
    val allItems = (sampleFeaturedItems() + superman + popeye + betty + sciFi + serials).distinctBy { it.id }

    val allSeries = CartoonSeriesCatalog.buildAllSeries(
      context = context,
      supermanList = superman,
      popeyeList = popeye,
      bettyList = betty,
      classicsSciFiList = sciFi,
      serialsList = serials,
      favoriteSeriesIds = setOf("series_popeye")
    )
    val popeyeSeries = allSeries.first { it.id == "series_popeye" }
    assertTrue(popeyeSeries.isFavorite)

    val popeyeEpisodes = CartoonSeriesCatalog.filterEpisodesForSeries(popeyeSeries.id, allItems)
    assertTrue(popeyeEpisodes.isNotEmpty())

    val resolved = CartoonSeriesCatalog.resolveSeriesForItem(
      superman.first(),
      allSeries
    )
    assertEquals("series_superman", resolved?.id)
  }

  @Test
  fun `verify MyFavoritesScreen and SeriesCollectionDialog compose cleanly`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val allSeries = CartoonSeriesCatalog.buildAllSeries(
      context = context,
      supermanList = sampleSupermanItems(),
      popeyeList = samplePopeyeItems(),
      bettyList = sampleBettyItems(),
      classicsSciFiList = sampleClassicsSciFiItems(),
      serialsList = sampleSerialsItems(),
      favoriteSeriesIds = setOf("series_superman")
    )
    val favoriteSeries = allSeries.filter { it.isFavorite }
    val recommended = allSeries.filter { !it.isFavorite }

    val controller = Robolectric.buildActivity(ComponentActivity::class.java).setup()
    val activity = controller.get()
    activity.setContent {
      RetroToonTheme {
        com.example.ui.favorites.MyFavoritesScreen(
          favoriteSeries = favoriteSeries,
          recommendedSeries = recommended,
          savedEpisodes = sampleFeaturedItems().take(2),
          isWideScreen = true,
          onOpenSeries = {},
          onPlaySeriesMarathon = {},
          onToggleFavoriteSeries = {},
          onPlayEpisode = {},
          onSelectDetail = {},
          onToggleWatchlist = {},
          onPlayFavoritesMarathon = {},
          onExploreClick = {}
        )
        com.example.ui.favorites.SeriesCollectionDialog(
          series = favoriteSeries.first(),
          episodes = sampleSupermanItems(),
          onDismiss = {},
          onPlayEpisode = {},
          onPlayMarathon = {},
          onToggleFavoriteSeries = {},
          onToggleWatchlist = {}
        )
      }
    }
    assertNotNull(activity.window.decorView)
  }

  @Test
  fun `verify UserPreferencesManager persists playback defaults cleanly`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val prefs = UserPreferencesManager(context)
    prefs.resetToDefaults()

    val defaults = prefs.loadPreferences()
    assertEquals(FilmEffect.CLEAN, defaults.defaultFilmEffect)
    assertEquals(AspectMode.ORIGINAL, defaults.defaultAspectMode)
    assertTrue(defaults.autoPlayMarathon)
    assertTrue(defaults.defaultCaptionsEnabled)

    prefs.setDefaultFilmEffect(FilmEffect.SEPIA_GRAIN)
    prefs.setDefaultAspectMode(AspectMode.FILL)
    prefs.setAutoPlayMarathon(false)
    prefs.setDefaultCaptionsEnabled(false)

    val reloaded = UserPreferencesManager(context).loadPreferences()
    assertEquals(FilmEffect.SEPIA_GRAIN, reloaded.defaultFilmEffect)
    assertEquals(AspectMode.FILL, reloaded.defaultAspectMode)
    assertFalse(reloaded.autoPlayMarathon)
    assertFalse(reloaded.defaultCaptionsEnabled)

    prefs.resetToDefaults()
  }

  @Test
  fun `verify SleepTimerMode formatting and ViewModel bedtime expiry closes playback cleanly`() {
    val app = ApplicationProvider.getApplicationContext<android.app.Application>()
    assertEquals("Off", SleepTimerMode.OFF.formatLabel(app))
    assertEquals("End of Short", SleepTimerMode.END_OF_SHORT.formatLabel(app))
    assertEquals("30 min", SleepTimerMode.MIN_30.formatLabel(app))
    assertEquals("14:59", formatSleepTimerCountdown(899_000L))
    assertTrue(formatSleepTimerBadge(app, SleepTimerMode.END_OF_SHORT, 0L).contains("End"))

    val vm = RetroToonViewModel(app)
    vm.playItem(sampleSupermanItems().first())
    assertNotNull(vm.uiState.value.playingItem)

    vm.setSleepTimer(SleepTimerMode.END_OF_SHORT)
    assertEquals(SleepTimerMode.END_OF_SHORT, vm.uiState.value.sleepTimerMode)

    vm.onSleepTimerExpired()
    assertEquals(SleepTimerMode.OFF, vm.uiState.value.sleepTimerMode)
    assertEquals(0L, vm.uiState.value.sleepTimerRemainingMs)
    assertNull(vm.uiState.value.playingItem)
  }

  @Test
  fun `verify Decade and Studio Explorer filters match archival eras and studios accurately`() {
    val allItems = (sampleFeaturedItems() +
      sampleSupermanItems() +
      samplePopeyeItems() +
      sampleBettyItems() +
      sampleClassicsSciFiItems() +
      sampleSerialsItems()).distinctBy { it.id }

    val twenties = allItems.filter { matchesDecadeFilter(it, "1920s") }
    assertTrue(twenties.any { it.id == "buster_keaton_cops" })
    assertTrue(twenties.none { it.year == "1941" })

    val thirties = allItems.filter { matchesDecadeFilter(it, "1930s") }
    assertTrue(thirties.any { it.id == "betty_boop_minnie_the_moocher" })

    val forties = allItems.filter { matchesDecadeFilter(it, "1940s") }
    assertTrue(forties.any { it.id == "superman_the_mechanical_monsters" })

    val fifties = allItems.filter { matchesDecadeFilter(it, "1950s") }
    assertTrue(fifties.any { it.id == "colonel_bleep_space_age" })

    val fleischer = allItems.filter { matchesStudioFilter(it, "FLEISCHER") }
    assertTrue(fleischer.any { it.id == "superman_the_mechanical_monsters" })
    assertTrue(fleischer.any { it.id == "betty_boop_minnie_the_moocher" })

    val famous = allItems.filter { matchesStudioFilter(it, "FAMOUS") }
    assertTrue(famous.any { it.id == "casper_the_friendly_ghost_1945" })

    val schlesinger = allItems.filter { matchesStudioFilter(it, "SCHLESINGER") }
    assertTrue(schlesinger.any { it.id == "a_tale_of_two_kitties_1942" })

    val vanBeuren = allItems.filter { matchesStudioFilter(it, "VAN_BEUREN") }
    assertTrue(vanBeuren.any { it.id == "felix_the_cat_bold_king_cole" })
  }

  @Test
  fun `verify SettingsDialog and HomeScreen discovery filters compose cleanly`() {
    val featured = sampleFeaturedItems()
    val controller = Robolectric.buildActivity(ComponentActivity::class.java).setup()
    val activity = controller.get()
    activity.setContent {
      RetroToonTheme {
        HomeScreen(
          uiState = UiState(
            isLoading = false,
            heroItem = featured.firstOrNull(),
            featuredList = featured,
            supermanList = sampleSupermanItems(),
            popeyeList = samplePopeyeItems(),
            bettyList = sampleBettyItems(),
            classicsSciFiList = sampleClassicsSciFiItems(),
            serialsList = sampleSerialsItems(),
            decadeFilter = "1940s",
            studioFilter = "FLEISCHER",
            sleepTimerMode = SleepTimerMode.MIN_30,
            sleepTimerRemainingMs = 1_500_000L
          ),
          onTabSelected = {},
          onCategoryFilterSelected = {},
          onPlay = {},
          onSelectDetail = {},
          onToggleWatchlist = {},
          onSetHero = {},
          onSearchQueryChanged = {},
          onOpenSettings = {},
          onDecadeFilterSelected = {},
          onStudioFilterSelected = {},
          onClearDiscoveryFilters = {},
          onLoadMoreSection = {}
        )
        SettingsDialog(
          filmEffect = FilmEffect.CRT_GLOW,
          aspectMode = AspectMode.ORIGINAL,
          autoPlayMarathon = true,
          defaultCaptionsEnabled = true,
          sleepTimerMode = SleepTimerMode.MIN_30,
          sleepTimerRemainingMs = 1_500_000L,
          completedDownloadsCount = 2,
          completedDownloadsBytes = 24_500_000L,
          recentlyWatchedCount = 3,
          isSupporter = false,
          onSelectFilmEffect = {},
          onSelectAspectMode = {},
          onToggleAutoPlayMarathon = {},
          onToggleDefaultCaptions = {},
          onSelectSleepTimer = {},
          onClearAllDownloads = {},
          onRefreshCatalog = {},
          onClearWatchHistory = {},
          onOpenDonation = {},
          onDismiss = {}
        )
      }
    }
    assertNotNull(activity.window.decorView)
  }

  @Test
  fun `verify Room v5 CustomPlaylists CRUD ordering and cascade delete work locally`() = runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repository = CartoonRepository(context)
    repository.clearAllPlaylists()
    assertTrue(repository.customPlaylists.first().isEmpty())

    val created = repository.createPlaylist("Saturday Morning", CustomPlaylistEntity.ICON_MORNING)
    assertNotNull(created)
    val playlistId = created!!.id

    val shorts = sampleFeaturedItems().take(3)
    shorts.forEach { repository.addCartoonToPlaylist(playlistId, it) }

    val loaded = repository.customPlaylists.first()
    assertEquals(1, loaded.size)
    assertEquals("Saturday Morning", loaded.first().name)
    assertEquals(shorts.map { it.id }, loaded.first().items.map { it.id })

    // Move 2nd item up to 1st position
    repository.moveCartoonInPlaylist(playlistId, shorts[1].id, moveUp = true)
    val reordered = repository.customPlaylists.first().first()
    assertEquals(listOf(shorts[1].id, shorts[0].id, shorts[2].id), reordered.items.map { it.id })

    // Remove an item
    repository.removeCartoonFromPlaylist(playlistId, shorts[0].id)
    val afterRemove = repository.customPlaylists.first().first()
    assertEquals(listOf(shorts[1].id, shorts[2].id), afterRemove.items.map { it.id })

    // Delete playlist cascades to items
    repository.deletePlaylist(playlistId)
    assertTrue(repository.customPlaylists.first().isEmpty())
  }

  @Test
  fun `verify ViewModel interactive Up Next queue supports playPlaylist jump reorder remove and queuePlayNext`() {
    val app = ApplicationProvider.getApplicationContext<android.app.Application>()
    val vm = RetroToonViewModel(app)
    val shorts = sampleFeaturedItems().take(4)
    val playlist = CustomPlaylistWithItems(
      playlist = CustomPlaylistEntity(
        id = "pl_test_queue",
        name = "Bedtime Cartoons",
        iconKey = CustomPlaylistEntity.ICON_BEDTIME
      ),
      items = shorts.take(3)
    )

    // Start playlist playback
    vm.playPlaylist(playlist, startIndex = 0, shuffle = false)
    assertEquals(shorts[0].id, vm.uiState.value.playingItem?.id)
    assertEquals(shorts[1].id, vm.uiState.value.upNextItem?.id)
    assertEquals(3, vm.uiState.value.playbackQueue.size)
    assertEquals("Bedtime Cartoons", vm.uiState.value.playbackQueueLabel)

    // Queue 4th item to play next right after index 0
    vm.queuePlayNext(shorts[3])
    assertEquals(4, vm.uiState.value.playbackQueue.size)
    assertEquals(shorts[3].id, vm.uiState.value.upNextItem?.id)
    assertEquals(listOf(shorts[0].id, shorts[3].id, shorts[1].id, shorts[2].id), vm.uiState.value.playbackQueue.map { it.id })

    // Move index 2 up to index 1
    vm.moveQueueItem(fromIndex = 2, toIndex = 1)
    assertEquals(shorts[1].id, vm.uiState.value.upNextItem?.id)

    // Remove index 2 (shorts[3]) from queue
    vm.removeFromQueue(2)
    assertEquals(3, vm.uiState.value.playbackQueue.size)
    assertTrue(vm.uiState.value.playbackQueue.none { it.id == shorts[3].id })

    // Jump directly to index 2
    vm.jumpToQueueIndex(2)
    assertEquals(2, vm.uiState.value.playbackQueueIndex)
    assertEquals(shorts[2].id, vm.uiState.value.playingItem?.id)
    assertNull(vm.uiState.value.upNextItem)

    // Close player resets queue cleanly
    vm.closePlayer(suppressPrompts = true)
    assertTrue(vm.uiState.value.playbackQueue.isEmpty())
    assertNull(vm.uiState.value.playbackQueueLabel)
  }

  @Test
  fun `verify Custom Playlist dialogs and MyFavoritesScreen with playlists compose cleanly`() {
    val shorts = sampleFeaturedItems().take(3)
    val samplePlaylist = CustomPlaylistWithItems(
      playlist = CustomPlaylistEntity(
        id = "pl_compose_1",
        name = "Saturday Morning",
        iconKey = CustomPlaylistEntity.ICON_MORNING
      ),
      items = shorts
    )
    val controller = Robolectric.buildActivity(ComponentActivity::class.java).setup()
    val activity = controller.get()
    activity.setContent {
      RetroToonTheme {
        com.example.ui.favorites.MyFavoritesScreen(
          favoriteSeries = emptyList(),
          recommendedSeries = emptyList(),
          savedEpisodes = shorts.take(1),
          customPlaylists = listOf(samplePlaylist),
          isWideScreen = true,
          onOpenSeries = {},
          onPlaySeriesMarathon = {},
          onToggleFavoriteSeries = {},
          onPlayEpisode = {},
          onSelectDetail = {},
          onToggleWatchlist = {},
          onPlayFavoritesMarathon = {},
          onOpenPlaylist = {},
          onPlayPlaylist = {},
          onCreatePlaylist = {},
          onExploreClick = {}
        )
        CreatePlaylistDialog(
          onCreate = { _, _ -> },
          onDismiss = {}
        )
        AddToPlaylistDialog(
          cartoon = shorts.first(),
          playlists = listOf(samplePlaylist),
          onTogglePlaylist = {},
          onCreateNewAndAdd = { _, _ -> },
          onDismiss = {}
        )
        PlaylistDetailDialog(
          playlist = samplePlaylist,
          onPlayAll = {},
          onShufflePlay = {},
          onPlayFromIndex = {},
          onMoveItem = { _, _ -> },
          onRemoveItem = {},
          onDeletePlaylist = {},
          onDismiss = {}
        )
      }
    }
    assertNotNull(activity.window.decorView)
  }

  @Test
  fun `verify Kids Safe Mode PIN hashing daily watch limit bonus minutes and midnight reset`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val prefs = UserPreferencesManager(context)
    prefs.resetToDefaults()

    val day1 = 1_735_689_600_000L // 2025-01-01 00:00 UTC
    val day2 = day1 + 86_400_000L * 2

    val initial = prefs.loadKidsSafeSettings(day1)
    assertFalse(initial.isEnabled)
    assertFalse(initial.hasPinSet)
    assertFalse(initial.isDailyLimitReached)

    prefs.setParentalPin("2468")
    assertTrue(prefs.verifyParentalPin("2468"))
    assertFalse(prefs.verifyParentalPin("0000"))

    prefs.setKidsModeEnabled(true)
    prefs.setDailyWatchLimitMinutes(30)
    val afterWatch = prefs.addWatchedTimeMs(30L * 60_000L, day1)
    assertTrue(afterWatch.isEnabled)
    assertTrue(afterWatch.hasPinSet)
    assertTrue(afterWatch.isDailyLimitReached)
    assertEquals(30, afterWatch.watchedMinutesToday)

    val afterBonus = prefs.grantBonusMinutes(15, day1)
    assertFalse(afterBonus.isDailyLimitReached)
    assertEquals(15, afterBonus.bonusMinutesGranted)

    val nextDay = prefs.loadKidsSafeSettings(day2)
    assertEquals(0L, nextDay.dailyWatchedMs)
    assertEquals(0, nextDay.bonusMinutesGranted)
    assertFalse(nextDay.isDailyLimitReached)
  }

  @Test
  fun `verify SmartPlaylistsEngine derives Continue Unwatched Offline Ready and Golden 1930s dynamically`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val betty1932 = sampleBettyItems().first()
    val popeye1936 = samplePopeyeItems().first()
    val superman1941 = sampleSupermanItems().first()
    val inProgress = superman1941.copy(watchProgressMs = 120_000L)

    val tempFile = File.createTempFile("offline_smart_test", ".mp4")
    tempFile.writeText("mp4")
    try {
      val downloaded = DownloadedCartoonEntity(
        id = popeye1936.id,
        title = popeye1936.title,
        creator = popeye1936.creator,
        year = popeye1936.year,
        runtime = popeye1936.runtime,
        category = popeye1936.category,
        description = popeye1936.description,
        thumbnailUrl = popeye1936.thumbnailUrl,
        sourceUrl = popeye1936.videoStreamUrl ?: "",
        localFilePath = tempFile.absolutePath,
        downloadedBytes = 3L,
        totalBytes = 3L,
        status = DownloadStatus.COMPLETED
      )

      val smart = SmartPlaylistsEngine.buildSmartPlaylists(
        context = context,
        allCatalogItems = listOf(betty1932, popeye1936, inProgress),
        recentlyWatched = listOf(betty1932),
        downloadedItems = listOf(downloaded),
        watchlistIds = setOf(popeye1936.id)
      )

      assertTrue(SmartPlaylistsEngine.isSmartPlaylistId(SmartPlaylistsEngine.ID_UNWATCHED))
      assertFalse(SmartPlaylistsEngine.isSmartPlaylistId("pl_user_123"))

      val byId = smart.associateBy { it.id }
      assertEquals(setOf(inProgress.id, betty1932.id), byId.getValue(SmartPlaylistsEngine.ID_CONTINUE_WATCHING).items.map { it.id }.toSet())
      assertEquals(listOf(popeye1936.id), byId.getValue(SmartPlaylistsEngine.ID_UNWATCHED).items.map { it.id })
      assertEquals(listOf(popeye1936.id), byId.getValue(SmartPlaylistsEngine.ID_OFFLINE_READY).items.map { it.id })
      assertEquals(setOf(betty1932.id, popeye1936.id), byId.getValue(SmartPlaylistsEngine.ID_GOLDEN_1930S).items.map { it.id }.toSet())
    } finally {
      tempFile.delete()
    }
  }

  @Test
  fun `verify Kids Safe Mode ViewModel enforces PIN bedtime lock and skipUpNextAndPlayAfter`() {
    val app = ApplicationProvider.getApplicationContext<android.app.Application>()
    UserPreferencesManager(app).resetToDefaults()
    val vm = RetroToonViewModel(app)

    val items = sampleSupermanItems()
    vm.playItem(items[0])
    assertNotNull(vm.uiState.value.playingItem)

    // Toggle Kids Mode without PIN -> prompts SETUP_PIN
    vm.requestToggleKidsMode()
    assertEquals(PinDialogPurpose.SETUP_PIN, vm.uiState.value.activePinPurpose)
    assertTrue(vm.onPinEntered("1357"))
    assertTrue(vm.uiState.value.kidsSafeSettings.isEnabled)
    assertTrue(vm.uiState.value.kidsSafeSettings.hasPinSet)
    assertNull(vm.uiState.value.activePinPurpose)

    // Wrong PIN fails to open Settings
    vm.requestOpenSettings()
    assertEquals(PinDialogPurpose.OPEN_SETTINGS, vm.uiState.value.activePinPurpose)
    assertFalse(vm.onPinEntered("9999"))
    assertFalse(vm.uiState.value.showSettingsDialog)
    assertTrue(vm.onPinEntered("1357"))
    assertTrue(vm.uiState.value.showSettingsDialog)
    vm.closeSettingsDialog()

    // Daily limit enforcement stops playback and opens BedtimeLockDialog
    vm.setDailyWatchLimit(30)
    vm.recordPlaybackTimeTick(30L * 60_000L)
    assertTrue(vm.uiState.value.kidsSafeSettings.isDailyLimitReached)
    assertTrue(vm.uiState.value.showBedtimeLockDialog)
    assertNull(vm.uiState.value.playingItem)

    // Attempting to play while locked keeps player closed
    vm.playItem(items[1])
    assertNull(vm.uiState.value.playingItem)
    assertTrue(vm.uiState.value.showBedtimeLockDialog)

    // Parent unlock grants +15 min and clears bedtime lock
    vm.requestParentUnlockFromBedtime()
    assertEquals(PinDialogPurpose.UNLOCK_BEDTIME, vm.uiState.value.activePinPurpose)
    assertTrue(vm.onPinEntered("1357"))
    assertFalse(vm.uiState.value.showBedtimeLockDialog)
    assertFalse(vm.uiState.value.kidsSafeSettings.isDailyLimitReached)

    // Verify skipUpNextAndPlayAfter jumps over immediate next queued short
    val playlist = CustomPlaylistWithItems(
      playlist = CustomPlaylistEntity(id = "pl_skip_test", name = "Skip Test"),
      items = items
    )
    vm.playPlaylist(playlist, startIndex = 0, shuffle = false)
    assertEquals(items[0].id, vm.uiState.value.playingItem?.id)
    vm.skipUpNextAndPlayAfter()
    assertEquals(items[2].id, vm.uiState.value.playingItem?.id)
    vm.closePlayer(suppressPrompts = true)
  }

  @Test
  fun `verify KidsSafeUi SmartPlaylistsSection and SettingsDialog Kids Mode compose cleanly`() {
    val shorts = sampleFeaturedItems().take(3)
    val smartPlaylist = CustomPlaylistWithItems(
      playlist = CustomPlaylistEntity(
        id = SmartPlaylistsEngine.ID_GOLDEN_1930S,
        name = "Golden Age 1930s",
        iconKey = CustomPlaylistEntity.ICON_BEDTIME
      ),
      items = shorts
    )
    val kidsSettings = KidsSafeSettings(
      isEnabled = true,
      hasPinSet = true,
      dailyLimitMinutes = 60,
      dailyWatchedMs = 15L * 60_000L
    )
    val controller = Robolectric.buildActivity(ComponentActivity::class.java).setup()
    val activity = controller.get()
    activity.setContent {
      RetroToonTheme {
        SmartPlaylistsSection(
          playlists = listOf(smartPlaylist),
          isWideScreen = true,
          onOpenPlaylist = {},
          onPlayPlaylist = {}
        )
        PlaylistDetailDialog(
          playlist = smartPlaylist,
          isReadOnly = true,
          onPlayAll = {},
          onShufflePlay = {},
          onPlayFromIndex = {},
          onMoveItem = { _, _ -> },
          onRemoveItem = {},
          onDeletePlaylist = {},
          onDismiss = {}
        )
        ParentalPinDialog(
          purpose = PinDialogPurpose.UNLOCK_BEDTIME,
          onPinSubmitted = { true },
          onDismiss = {}
        )
        BedtimeLockDialog(
          settings = kidsSettings,
          onRequestBonusMinutes = {},
          onRequestDisableKidsMode = {},
          onDismiss = {}
        )
        SettingsDialog(
          filmEffect = FilmEffect.CLEAN,
          aspectMode = AspectMode.ORIGINAL,
          autoPlayMarathon = true,
          defaultCaptionsEnabled = true,
          sleepTimerMode = SleepTimerMode.OFF,
          sleepTimerRemainingMs = 0L,
          completedDownloadsCount = 0,
          completedDownloadsBytes = 0L,
          recentlyWatchedCount = 0,
          isSupporter = false,
          kidsSafeSettings = kidsSettings,
          onSelectFilmEffect = {},
          onSelectAspectMode = {},
          onToggleAutoPlayMarathon = {},
          onToggleDefaultCaptions = {},
          onSelectSleepTimer = {},
          onClearAllDownloads = {},
          onRefreshCatalog = {},
          onClearWatchHistory = {},
          onOpenDonation = {},
          onDismiss = {}
        )
      }
    }
    assertNotNull(activity.window.decorView)
  }

  @Test
  fun `verify v1_7 UserPreferencesManager persists speed subtitle styling and welcome guide state`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val prefs = UserPreferencesManager(context)
    prefs.resetToDefaults()

    val defaults = prefs.loadPreferences()
    assertEquals(PlaybackSpeedOption.SPEED_100, defaults.playbackSpeed)
    assertEquals(SubtitleSizeOption.NORMAL, defaults.subtitleSize)
    assertEquals(SubtitleStyleOption.CLASSIC_YELLOW, defaults.subtitleStyle)
    assertFalse(defaults.hasSeenWelcomeGuide)

    prefs.setPlaybackSpeed(PlaybackSpeedOption.SPEED_150)
    prefs.setSubtitleSize(SubtitleSizeOption.LARGE)
    prefs.setSubtitleStyle(SubtitleStyleOption.HIGH_CONTRAST)
    prefs.setHasSeenWelcomeGuide(true)

    val reloaded = UserPreferencesManager(context).loadPreferences()
    assertEquals(PlaybackSpeedOption.SPEED_150, reloaded.playbackSpeed)
    assertEquals(SubtitleSizeOption.LARGE, reloaded.subtitleSize)
    assertEquals(SubtitleStyleOption.HIGH_CONTRAST, reloaded.subtitleStyle)
    assertTrue(reloaded.hasSeenWelcomeGuide)
    assertEquals(PlaybackSpeedOption.SPEED_125, PlaybackSpeedOption.fromSpeed(1.24f))

    prefs.resetToDefaults()
  }

  @Test
  fun `verify LibraryBackupManager JSON round trip restores playlists favorites and excludes PIN hash`() = runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repository = CartoonRepository(context)
    val prefs = UserPreferencesManager(context)
    prefs.resetToDefaults()
    prefs.setParentalPin("2468")
    repository.clearAllPlaylists()
    repository.clearWatchlist()
    repository.clearFavoriteSeries()

    val shorts = sampleFeaturedItems().take(2)
    val playlist = CustomPlaylistWithItems(
      playlist = CustomPlaylistEntity(
        id = "pl_backup_roundtrip",
        name = "Sunday Reels",
        iconKey = CustomPlaylistEntity.ICON_MORNING
      ),
      items = shorts
    )
    val favSeries = CartoonSeriesCatalog.buildAllSeries(
      context = context,
      supermanList = sampleSupermanItems(),
      popeyeList = samplePopeyeItems(),
      bettyList = sampleBettyItems(),
      classicsSciFiList = sampleClassicsSciFiItems(),
      serialsList = sampleSerialsItems()
    ).first()

    val exportPrefs = prefs.loadPreferences().copy(
      defaultFilmEffect = FilmEffect.SEPIA_GRAIN,
      playbackSpeed = PlaybackSpeedOption.SPEED_125,
      subtitleSize = SubtitleSizeOption.LARGE,
      subtitleStyle = SubtitleStyleOption.CRISP_WHITE
    )

    val json = LibraryBackupManager.exportToJson(
      playlists = listOf(playlist),
      watchlist = shorts.take(1),
      favoriteSeries = listOf(favSeries),
      preferences = exportPrefs,
      dailyLimitMinutes = 60
    )

    // Security invariant: never export PIN or PIN hash
    assertFalse(json.contains("pinHash", ignoreCase = true))
    assertFalse(json.contains("2468"))
    assertFalse(json.contains(UserPreferencesManager.hashPin("2468")))

    // Reset preferences and import back
    prefs.resetToDefaults()
    val summary = LibraryBackupManager.importFromJson(json, repository, prefs)
    assertEquals(1, summary.playlistsImported)
    assertEquals(2, summary.itemsImported)
    assertEquals(1, summary.favoritesImported)
    assertEquals(1, summary.seriesImported)

    val restoredPlaylists = repository.customPlaylists.first()
    assertEquals(1, restoredPlaylists.size)
    assertEquals("Sunday Reels", restoredPlaylists.first().name)
    assertEquals(shorts.map { it.id }, restoredPlaylists.first().items.map { it.id })
    assertTrue(repository.watchlist.value.contains(shorts.first().id))
    assertTrue(repository.favoriteSeries.first().any { it.id == favSeries.id })

    val restoredPrefs = prefs.loadPreferences()
    assertEquals(FilmEffect.SEPIA_GRAIN, restoredPrefs.defaultFilmEffect)
    assertEquals(PlaybackSpeedOption.SPEED_125, restoredPrefs.playbackSpeed)
    assertEquals(SubtitleSizeOption.LARGE, restoredPrefs.subtitleSize)
    assertEquals(SubtitleStyleOption.CRISP_WHITE, restoredPrefs.subtitleStyle)
    assertEquals(60, prefs.loadKidsSafeSettings().dailyLimitMinutes)

    // Corrupt JSON fails safely with exception
    var threw = false
    try {
      LibraryBackupManager.importFromJson("{not valid json", repository, prefs)
    } catch (_: Exception) {
      threw = true
    }
    assertTrue(threw)

    repository.clearAllPlaylists()
    repository.clearWatchlist()
    repository.clearFavoriteSeries()
    prefs.resetToDefaults()
  }

  @Test
  fun `verify AndroidTvWatchNextHelper deep link URI and graceful phone fallback`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val item = sampleSupermanItems().first()
    val deepLink = AndroidTvWatchNextHelper.buildPlayDeepLinkUri(item.id)
    assertEquals("retrotoon://play?id=${item.id}", deepLink)

    // Safe no-op on non-Leanback test runner
    assertFalse(AndroidTvWatchNextHelper.updateWatchNext(context, item, 60_000L, 480_000L))
    assertFalse(AndroidTvWatchNextHelper.removeFromWatchNext(context, item.id))
    assertFalse(AndroidTvWatchNextHelper.clearAllWatchNext(context))
  }

  @Test
  fun `verify ViewModel welcome guide flow speed setters and WelcomeGuideDialog compose cleanly`() {
    val app = ApplicationProvider.getApplicationContext<android.app.Application>()
    UserPreferencesManager(app).resetToDefaults()
    val vm = RetroToonViewModel(app)

    assertTrue(vm.uiState.value.isSplashVisible)
    vm.dismissSplash()
    assertFalse(vm.uiState.value.isSplashVisible)
    assertTrue(vm.uiState.value.showWelcomeGuide)

    vm.dismissWelcomeGuide(markSeen = true)
    assertFalse(vm.uiState.value.showWelcomeGuide)
    assertTrue(UserPreferencesManager(app).loadPreferences().hasSeenWelcomeGuide)

    // Subsequent splash dismisses skip the guide
    vm.dismissSplash()
    assertFalse(vm.uiState.value.showWelcomeGuide)

    // Manual replay from Settings opens guide
    vm.openWelcomeGuide()
    assertTrue(vm.uiState.value.showWelcomeGuide)

    vm.setPlaybackSpeed(PlaybackSpeedOption.SPEED_150)
    vm.setSubtitleSize(SubtitleSizeOption.LARGE)
    vm.setSubtitleStyle(SubtitleStyleOption.HIGH_CONTRAST)
    assertEquals(PlaybackSpeedOption.SPEED_150, vm.uiState.value.playbackSpeed)
    assertEquals(SubtitleSizeOption.LARGE, vm.uiState.value.subtitleSize)
    assertEquals(SubtitleStyleOption.HIGH_CONTRAST, vm.uiState.value.subtitleStyle)

    val controller = Robolectric.buildActivity(ComponentActivity::class.java).setup()
    val activity = controller.get()
    activity.setContent {
      RetroToonTheme {
        WelcomeGuideDialog(onDismiss = {})
        SettingsDialog(
          filmEffect = FilmEffect.CLEAN,
          aspectMode = AspectMode.ORIGINAL,
          autoPlayMarathon = true,
          defaultCaptionsEnabled = true,
          sleepTimerMode = SleepTimerMode.OFF,
          sleepTimerRemainingMs = 0L,
          completedDownloadsCount = 0,
          completedDownloadsBytes = 0L,
          recentlyWatchedCount = 0,
          isSupporter = false,
          playbackSpeed = PlaybackSpeedOption.SPEED_150,
          subtitleSize = SubtitleSizeOption.LARGE,
          subtitleStyle = SubtitleStyleOption.HIGH_CONTRAST,
          onSelectFilmEffect = {},
          onSelectAspectMode = {},
          onToggleAutoPlayMarathon = {},
          onToggleDefaultCaptions = {},
          onSelectSleepTimer = {},
          onClearAllDownloads = {},
          onRefreshCatalog = {},
          onClearWatchHistory = {},
          onExportBackup = {},
          onImportBackup = {},
          onShowWelcomeGuide = {},
          onOpenDonation = {},
          onDismiss = {}
        )
      }
    }
    assertNotNull(activity.window.decorView)
    UserPreferencesManager(app).resetToDefaults()
  }

  @Test
  fun `verify v1_8 wifi only toggle, storage cap logic, and backup round trip`() = runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val prefs = UserPreferencesManager(context)
    prefs.resetToDefaults()

    val defaults = prefs.loadPreferences()
    assertFalse(defaults.wifiOnlyDownloads)
    assertEquals(0, defaults.downloadStorageCapMb)
    assertEquals(DownloadStorageCapOption.UNLIMITED, DownloadStorageCapOption.fromMegabytes(0))
    assertEquals(DownloadStorageCapOption.MB_1000, DownloadStorageCapOption.fromMegabytes(1000))
    assertFalse(DownloadHelper.isStorageCapReached(usedBytes = 500_000_000L, capMb = 0))
    assertFalse(DownloadHelper.isStorageCapReached(usedBytes = 400L * 1024L * 1024L, capMb = 500))
    assertTrue(DownloadHelper.isStorageCapReached(usedBytes = 500L * 1024L * 1024L, capMb = 500))

    prefs.setWifiOnlyDownloads(true)
    prefs.setDownloadStorageCapMb(1000)
    val updated = prefs.loadPreferences()
    assertTrue(updated.wifiOnlyDownloads)
    assertEquals(1000, updated.downloadStorageCapMb)

    val json = LibraryBackupManager.exportToJson(
      playlists = emptyList(),
      watchlist = emptyList(),
      favoriteSeries = emptyList(),
      preferences = updated,
      dailyLimitMinutes = 0
    )
    val prefsJson = org.json.JSONObject(json).getJSONObject("preferences")
    assertTrue(prefsJson.getBoolean("wifiOnlyDownloads"))
    assertEquals(1000, prefsJson.getInt("downloadStorageCapMb"))

    prefs.resetToDefaults()
    assertFalse(prefs.loadPreferences().wifiOnlyDownloads)
    assertEquals(0, prefs.loadPreferences().downloadStorageCapMb)

    val repo = CartoonRepository(context)
    LibraryBackupManager.importFromJson(json, repo, prefs)
    val restored = prefs.loadPreferences()
    assertTrue(restored.wifiOnlyDownloads)
    assertEquals(1000, restored.downloadStorageCapMb)
    prefs.resetToDefaults()
  }

  @Test
  fun `verify v1_8 recent search history CRUD with dedupe and max 8 limit`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val prefs = UserPreferencesManager(context)
    prefs.resetToDefaults()
    prefs.clearRecentSearches()

    assertTrue(prefs.loadRecentSearches().isEmpty())
    val queries = listOf("Superman", "Popeye", "Betty Boop", "Casper", "Felix", "Daffy", "Porky", "Herman", "Woody", "popeye")
    queries.forEach { prefs.addRecentSearch(it) }

    val history = prefs.loadRecentSearches()
    assertEquals(8, history.size)
    assertEquals("popeye", history.first())
    assertEquals(1, history.count { it.equals("popeye", ignoreCase = true) })

    val afterRemove = prefs.removeRecentSearch("Woody")
    assertFalse(afterRemove.contains("Woody"))
    assertEquals(7, afterRemove.size)

    prefs.clearRecentSearches()
    assertTrue(prefs.loadRecentSearches().isEmpty())
    prefs.resetToDefaults()
  }

  @Test
  fun `verify v1_8 Compose overlays, Downloads cap bar, and SearchView filters render`() {
    val channels = LiveTvChannelEngine.buildChannels(
      featured = sampleSupermanItems(),
      superman = sampleSupermanItems(),
      popeye = samplePopeyeItems(),
      betty = samplePopeyeItems(),
      classicsAndSciFi = sampleSupermanItems(),
      serials = samplePopeyeItems()
    )
    val downloads = listOf(
      DownloadedCartoonEntity(
        id = "superman_the_mechanical_monsters",
        title = "Superman: The Mechanical Monsters",
        description = "Test",
        creator = "Fleischer Studios",
        year = "1941",
        runtime = "10m",
        thumbnailUrl = "https://archive.org/services/img/superman_the_mechanical_monsters",
        sourceUrl = "https://archive.org/download/superman_the_mechanical_monsters/superman_the_mechanical_monsters.mp4",
        category = "Superman",
        localFilePath = "/tmp/test.mp4",
        downloadedBytes = 120L * 1024L * 1024L,
        totalBytes = 120L * 1024L * 1024L,
        status = DownloadStatus.COMPLETED
      )
    )

    val controller = Robolectric.buildActivity(ComponentActivity::class.java).setup()
    val activity = controller.get()
    activity.setContent {
      RetroToonTheme {
        LiveMiniGuideOverlay(
          visible = true,
          channels = channels,
          activeChannelId = channels.firstOrNull()?.id,
          onSelectChannel = {},
          onDismiss = {}
        )
        PlayerSleepTimerPanel(
          visible = true,
          sleepTimerMode = SleepTimerMode.MIN_30,
          onSelectSleepTimer = {}
        )
        PlayerSpeedSubtitlePanel(
          visible = true,
          isLiveTvMode = true,
          playbackSpeed = PlaybackSpeedOption.SPEED_125,
          subtitleSize = SubtitleSizeOption.NORMAL,
          subtitleStyle = SubtitleStyleOption.CLASSIC_YELLOW,
          onSelectPlaybackSpeed = {},
          onSelectSubtitleSize = {},
          onSelectSubtitleStyle = {},
          onClose = {}
        )
        DownloadsScreen(
          downloads = downloads,
          isWideScreen = true,
          wifiOnlyDownloads = true,
          downloadStorageCapMb = 500,
          onPlayOffline = {},
          onPlayOfflineMarathon = {},
          onRetryDownload = {},
          onCancelDownload = {},
          onDeleteDownload = {},
          onBrowseClick = {}
        )
        SearchView(
          searchQuery = "Superman",
          searchResults = sampleSupermanItems(),
          searchFallbackSuggestion = null,
          recentSearches = listOf("Superman", "Popeye"),
          searchSortOption = SearchSortOption.OLDEST,
          searchDecadeFilter = "1940s",
          searchStudioFilter = "FLEISCHER",
          isSearching = false,
          isWideScreen = false,
          onQueryChange = {},
          onSubmitHistory = {},
          onRemoveHistory = {},
          onClearHistory = {},
          onSortChange = {},
          onDecadeFilterChange = {},
          onStudioFilterChange = {},
          onPlay = {},
          onSelectDetail = {},
          onToggleWatchlist = {}
        )
      }
    }
    assertNotNull(activity.window.decorView)
  }

  @Test
  fun `verify CustomPlaylistDao upsertPlaylist preserves existing playlist items without cascade wipe`() = runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val dao = RetroToonDatabase.getInstance(context).customPlaylistDao()
    dao.clearAllPlaylists()

    val playlist = CustomPlaylistEntity(id = "pl_upsert_safe", name = "Original", iconKey = CustomPlaylistEntity.ICON_STAR)
    dao.upsertPlaylist(playlist)
    val item = sampleSupermanItems().first()
    dao.upsertPlaylistItem(com.example.data.local.PlaylistItemEntity.fromCartoonItem(playlist.id, item, position = 0))

    // Upsert updated playlist metadata with same primary key
    dao.upsertPlaylist(playlist.copy(name = "Renamed"))

    val itemsAfter = dao.getItemsForPlaylistOnce(playlist.id)
    assertEquals(1, itemsAfter.size)
    assertEquals(item.id, itemsAfter.first().cartoonId)
    dao.clearAllPlaylists()
  }

  @Test
  fun `verify LiveTvChannelEngine parseRuntimeMs handles fractional seconds decimals and duplicates`() {
    assertEquals(503_000L, LiveTvChannelEngine.parseRuntimeMs("00:08:23.45"))
    assertEquals(450_000L, LiveTvChannelEngine.parseRuntimeMs("7.5 min"))
    assertEquals(432_000L, LiveTvChannelEngine.parseRuntimeMs("07:12 07:12"))
    assertEquals(4_500_000L, LiveTvChannelEngine.parseRuntimeMs("1h 15m"))
  }

  @Test
  fun `verify LibraryBackupManager handles JSON nulls strips local URIs and remaps smart playlist IDs`() = runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repository = CartoonRepository(context)
    val prefs = UserPreferencesManager(context)
    repository.clearAllPlaylists()
    repository.clearWatchlist()

    val raw = """
      {
        "version": 1,
        "customPlaylists": [
          {
            "id": "smart_unwatched",
            "name": "Imported Smart",
            "iconKey": null,
            "items": [
              {
                "id": "test_null_item",
                "title": "Null Fields Test",
                "year": null,
                "creator": null,
                "description": null,
                "thumbnailUrl": null,
                "videoStreamUrl": "file:///data/user/0/secret.mp4",
                "mp4Filename": null
              }
            ]
          }
        ],
        "watchlist": [],
        "favoriteSeries": []
      }
    """.trimIndent()

    val summary = LibraryBackupManager.importFromJson(raw, repository, prefs)
    assertEquals(1, summary.playlistsImported)
    val playlists = repository.customPlaylists.first()
    assertEquals(1, playlists.size)
    val restored = playlists.first()
    assertFalse(SmartPlaylistsEngine.isSmartPlaylistId(restored.id))
    val restoredItem = restored.items.first()
    assertEquals("", restoredItem.year)
    assertEquals("", restoredItem.creator)
    assertEquals("https://archive.org/services/img/test_null_item", restoredItem.thumbnailUrl)
    assertNull(restoredItem.videoStreamUrl)
    repository.clearAllPlaylists()
  }

  @Test
  fun `verify CartoonRepository clearRecentlyWatched clears watch progress state`() = runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repository = CartoonRepository(context)
    val item = sampleSupermanItems().first()
    repository.recordRecentlyWatched(item, progressMs = 45_000L, durationMs = 420_000L)
    repository.saveWatchProgress(item.id, 45_000L, 420_000L)
    assertEquals(45_000L, repository.watchProgress.value[item.id])

    repository.clearRecentlyWatched()
    assertTrue(repository.watchProgress.value.isEmpty())
    assertTrue(repository.watchDuration.value.isEmpty())
  }

  @Test
  fun `verify RetroToonViewModel ignores watch time ticks while Kids Safe Mode is disabled`() {
    val app = ApplicationProvider.getApplicationContext<android.app.Application>()
    UserPreferencesManager(app).resetToDefaults()
    val vm = RetroToonViewModel(app)
    assertFalse(vm.uiState.value.kidsSafeSettings.isEnabled)
    vm.recordPlaybackTimeTick(30L * 60_000L)
    assertEquals(0L, vm.uiState.value.kidsSafeSettings.dailyWatchedMs)
  }
}
