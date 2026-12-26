package com.example.data.repository

import android.content.Context
import android.content.SharedPreferences
import android.net.Uri
import com.example.data.api.ArchiveApiClient
import com.example.data.local.CustomPlaylistDao
import com.example.data.local.CustomPlaylistEntity
import com.example.data.local.CustomPlaylistWithItems
import com.example.data.local.DownloadStatus
import com.example.data.local.DownloadedCartoonDao
import com.example.data.local.DownloadedCartoonEntity
import com.example.data.local.FavoriteSeriesDao
import com.example.data.local.FavoriteSeriesEntity
import com.example.data.local.PlaylistItemEntity
import com.example.data.local.RecentlyWatchedDao
import com.example.data.local.RecentlyWatchedEntity
import com.example.data.local.RetroToonDatabase
import com.example.data.local.WatchlistDao
import com.example.data.local.WatchlistEntity
import com.example.data.model.CartoonItem
import com.example.data.model.CartoonSeries
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.URLEncoder
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger

class CartoonRepository(
    context: Context,
    private val apiClient: ArchiveApiClient = ArchiveApiClient(context.applicationContext),
    private val recentlyWatchedDao: RecentlyWatchedDao = RetroToonDatabase.getInstance(context).recentlyWatchedDao(),
    private val watchlistDao: WatchlistDao = RetroToonDatabase.getInstance(context).watchlistDao(),
    private val favoriteSeriesDao: FavoriteSeriesDao = RetroToonDatabase.getInstance(context).favoriteSeriesDao(),
    private val downloadedCartoonDao: DownloadedCartoonDao = RetroToonDatabase.getInstance(context).downloadedCartoonDao(),
    private val customPlaylistDao: CustomPlaylistDao = RetroToonDatabase.getInstance(context).customPlaylistDao()
) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("retrotoon_prefs", Context.MODE_PRIVATE)

    private val catalogCachePrefs: SharedPreferences =
        context.getSharedPreferences("retrotoon_catalog_cache", Context.MODE_PRIVATE)

    private val repositoryScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _watchlist = MutableStateFlow<Set<String>>(emptySet())
    val watchlist: StateFlow<Set<String>> = _watchlist.asStateFlow()

    private val _watchProgress = MutableStateFlow<Map<String, Long>>(emptyMap())
    val watchProgress: StateFlow<Map<String, Long>> = _watchProgress.asStateFlow()

    private val _watchDuration = MutableStateFlow<Map<String, Long>>(emptyMap())
    val watchDuration: StateFlow<Map<String, Long>> = _watchDuration.asStateFlow()

    // Reactive Watchlist flow directly from Room database
    val roomWatchlist: Flow<List<CartoonItem>> = combine(
        watchlistDao.getAllWatchlist(),
        _watchProgress,
        _watchDuration
    ) { entities, progress, durations ->
        entities.map { entity ->
            entity.toCartoonItem().copy(
                watchProgressMs = progress[entity.id] ?: entity.watchProgressMs,
                durationMs = durations[entity.id] ?: entity.durationMs
            )
        }
    }

    // Reactive stream of recently watched items from Room DB enriched with favorite & progress state
    val recentlyWatched: Flow<List<CartoonItem>> =
        combine(recentlyWatchedDao.getRecentlyWatched(), _watchlist, _watchProgress, _watchDuration) { entities, favs, progress, durations ->
            entities.map { entity ->
                entity.toCartoonItem(isFavorite = favs.contains(entity.id)).copy(
                    watchProgressMs = progress[entity.id] ?: entity.watchProgressMs,
                    durationMs = durations[entity.id] ?: entity.durationMs
                )
            }
        }

    // Reactive Favorite Cartoon Series flows directly from local Room database
    val favoriteSeries: Flow<List<CartoonSeries>> = favoriteSeriesDao
        .getAllFavoriteSeries()
        .map { entities -> entities.map { it.toCartoonSeries() } }

    val favoriteSeriesIds: Flow<Set<String>> = favoriteSeriesDao
        .getAllFavoriteSeriesIds()
        .map { it.toSet() }

    // Reactive Offline Downloads flow directly from local Room database
    val downloadedCartoons: Flow<List<DownloadedCartoonEntity>> =
        combine(downloadedCartoonDao.getAllDownloads(), _watchProgress, _watchDuration) { downloads, progress, durations ->
            downloads.map { dl ->
                dl.copy(
                    watchProgressMs = progress[dl.id] ?: dl.watchProgressMs,
                    durationMs = durations[dl.id] ?: dl.durationMs
                )
            }
        }

    // Reactive Custom Playlists flow (100% local Room database)
    val customPlaylists: Flow<List<CustomPlaylistWithItems>> = combine(
        customPlaylistDao.getAllPlaylists(),
        customPlaylistDao.getAllPlaylistItems(),
        _watchlist,
        _watchProgress,
        _watchDuration
    ) { playlists, allItems, favs, progress, durations ->
        val itemsByPlaylist = allItems.groupBy { it.playlistId }
        playlists.map { pl ->
            val mappedItems = (itemsByPlaylist[pl.id] ?: emptyList())
                .sortedWith(compareBy<PlaylistItemEntity> { it.position }.thenBy { it.addedAt })
                .map { entity ->
                    entity.toCartoonItem(
                        isFavorite = favs.contains(entity.cartoonId),
                        watchProgressMs = progress[entity.cartoonId] ?: 0L,
                        durationMs = durations[entity.cartoonId] ?: 0L
                    )
                }
            CustomPlaylistWithItems(playlist = pl, items = mappedItems)
        }
    }

    // Resolved stream URL cache (id -> direct mp4 url)
    private val streamUrlCache = ConcurrentHashMap<String, String>()

    // Guards optimistic watchlist toggles against stale in-flight Room Flow emissions
    private val watchlistMutex = Mutex()
    @OptIn(ExperimentalCoroutinesApi::class)
    private val watchlistWriteDispatcher = Dispatchers.IO.limitedParallelism(1)
    private val pendingWatchlistWrites = AtomicInteger(0)

    init {
        loadPreferences()
        syncWatchlistFromRoom()
    }

    private fun syncWatchlistFromRoom() {
        repositoryScope.launch {
            watchlistDao.getAllWatchlistIds().collect { roomIds ->
                val roomSet = roomIds.toSet()
                if (pendingWatchlistWrites.get() == 0) {
                    _watchlist.value = roomSet
                    prefs.edit().putStringSet("favorites_set", roomSet).apply()
                }
            }
        }
    }

    private fun loadPreferences() {
        val savedFavorites = prefs.getStringSet("favorites_set", emptySet()) ?: emptySet()
        _watchlist.value = savedFavorites

        val progressJson = prefs.getString("watch_progress_json", "{}") ?: "{}"
        try {
            val obj = JSONObject(progressJson)
            val map = mutableMapOf<String, Long>()
            val keys = obj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                map[k] = obj.optLong(k, 0L)
            }
            _watchProgress.value = map
        } catch (_: Exception) {
            _watchProgress.value = emptyMap()
        }

        val durationJson = prefs.getString("watch_duration_json", "{}") ?: "{}"
        try {
            val obj = JSONObject(durationJson)
            val map = mutableMapOf<String, Long>()
            val keys = obj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                map[k] = obj.optLong(k, 0L)
            }
            _watchDuration.value = map
        } catch (_: Exception) {
            _watchDuration.value = emptyMap()
        }

        val streamCacheJson = prefs.getString("stream_url_cache_json", "{}") ?: "{}"
        try {
            val obj = JSONObject(streamCacheJson)
            val keys = obj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                val v = obj.optString(k, "")
                if (v.isNotBlank()) {
                    streamUrlCache[k] = v
                }
            }
        } catch (_: Exception) {}
    }

    fun toggleWatchlist(item: CartoonItem) {
        val current = _watchlist.value.toMutableSet()
        val willRemove = current.contains(item.id)
        if (willRemove) {
            current.remove(item.id)
        } else {
            current.add(item.id)
        }
        pendingWatchlistWrites.incrementAndGet()
        _watchlist.value = current
        prefs.edit().putStringSet("favorites_set", current).apply()

        repositoryScope.launch(watchlistWriteDispatcher) {
            try {
                watchlistMutex.withLock {
                    if (willRemove) {
                        watchlistDao.removeFromWatchlist(item.id)
                    } else {
                        watchlistDao.insertToWatchlist(WatchlistEntity.fromCartoonItem(item))
                    }
                }
            } catch (_: Exception) {
            } finally {
                pendingWatchlistWrites.decrementAndGet()
            }
        }
    }

    suspend fun clearWatchlist() {
        pendingWatchlistWrites.incrementAndGet()
        _watchlist.value = emptySet()
        prefs.edit().putStringSet("favorites_set", emptySet()).apply()
        try {
            watchlistMutex.withLock {
                watchlistDao.clearWatchlist()
            }
        } finally {
            pendingWatchlistWrites.decrementAndGet()
        }
    }

    suspend fun toggleFavoriteSeries(series: CartoonSeries): Boolean {
        val existing = favoriteSeriesDao.getFavoriteSeriesById(series.id)
        return if (existing != null) {
            favoriteSeriesDao.deleteFavoriteSeries(series.id)
            false
        } else {
            favoriteSeriesDao.insertFavoriteSeries(FavoriteSeriesEntity.fromCartoonSeries(series))
            true
        }
    }

    suspend fun saveFavoriteSeries(series: CartoonSeries) {
        favoriteSeriesDao.insertFavoriteSeries(FavoriteSeriesEntity.fromCartoonSeries(series))
    }

    suspend fun removeFavoriteSeries(seriesId: String) {
        favoriteSeriesDao.deleteFavoriteSeries(seriesId)
    }

    suspend fun clearFavoriteSeries() {
        favoriteSeriesDao.clearAllFavoriteSeries()
    }

    // Custom Playlists (Local Room CRUD & Reordering)
    suspend fun createPlaylist(name: String, iconKey: String = CustomPlaylistEntity.ICON_MORNING): CustomPlaylistEntity {
        val cleanName = name.trim().take(48)
        val entity = CustomPlaylistEntity(
            id = "pl_${java.util.UUID.randomUUID().toString().take(12)}",
            name = cleanName,
            iconKey = iconKey,
            createdAt = System.currentTimeMillis()
        )
        customPlaylistDao.upsertPlaylist(entity)
        return entity
    }

    suspend fun renamePlaylist(playlistId: String, newName: String) {
        val clean = newName.trim().take(48)
        if (clean.isNotBlank()) {
            customPlaylistDao.renamePlaylist(playlistId, clean)
        }
    }

    suspend fun deletePlaylist(playlistId: String) {
        customPlaylistDao.deletePlaylist(playlistId)
    }

    suspend fun addCartoonToPlaylist(playlistId: String, item: CartoonItem) {
        val nextPosition = customPlaylistDao.getMaxPosition(playlistId) + 1
        customPlaylistDao.upsertPlaylistItem(
            PlaylistItemEntity.fromCartoonItem(
                playlistId = playlistId,
                item = item,
                position = nextPosition
            )
        )
    }

    suspend fun removeCartoonFromPlaylist(playlistId: String, cartoonId: String) {
        customPlaylistDao.removePlaylistItem(playlistId, cartoonId)
    }

    suspend fun moveCartoonInPlaylist(playlistId: String, cartoonId: String, moveUp: Boolean) {
        val items = customPlaylistDao.getItemsForPlaylistOnce(playlistId).toMutableList()
        val idx = items.indexOfFirst { it.cartoonId == cartoonId }
        if (idx < 0) return
        val targetIdx = if (moveUp) idx - 1 else idx + 1
        if (targetIdx !in items.indices) return
        val moved = items.removeAt(idx)
        items.add(targetIdx, moved)
        customPlaylistDao.reorderPlaylistItems(playlistId, items.map { it.cartoonId })
    }

    suspend fun clearAllPlaylists() {
        customPlaylistDao.clearAllPlaylists()
    }

    /**
     * Inserts a watchlist favorite from a local JSON backup if it is not already saved.
     * Returns true when a new favorite was added.
     */
    suspend fun addWatchlistItemIfMissing(item: CartoonItem): Boolean {
        if (_watchlist.value.contains(item.id)) return false
        pendingWatchlistWrites.incrementAndGet()
        val updated = _watchlist.value.toMutableSet().apply { add(item.id) }
        _watchlist.value = updated
        prefs.edit().putStringSet("favorites_set", updated).apply()
        return try {
            watchlistMutex.withLock {
                watchlistDao.insertToWatchlist(WatchlistEntity.fromCartoonItem(item))
            }
            true
        } catch (_: Exception) {
            false
        } finally {
            pendingWatchlistWrites.decrementAndGet()
        }
    }

    /**
     * Upserts a custom playlist and its ordered items from a local JSON backup.
     */
    suspend fun upsertPlaylistFromBackup(
        playlist: CustomPlaylistEntity,
        items: List<CartoonItem>
    ) {
        customPlaylistDao.upsertPlaylist(playlist)
        items.forEachIndexed { index, item ->
            customPlaylistDao.upsertPlaylistItem(
                PlaylistItemEntity.fromCartoonItem(
                    playlistId = playlist.id,
                    item = item,
                    position = index
                )
            )
        }
    }

    /**
     * Checks if [itemId] has a completed, existing local MP4 download and returns its `file://` URI.
     */
    suspend fun getOfflineFileUri(itemId: String): String? {
        val dl = downloadedCartoonDao.getDownloadById(itemId) ?: return null
        if (dl.status == DownloadStatus.COMPLETED && dl.localFilePath.isNotBlank()) {
            val file = File(dl.localFilePath)
            if (file.exists() && file.length() > 0L) {
                return Uri.fromFile(file).toString()
            }
        }
        return null
    }

    suspend fun getDownloadRecord(itemId: String): DownloadedCartoonEntity? {
        return downloadedCartoonDao.getDownloadById(itemId)
    }

    suspend fun upsertDownloadRecord(entity: DownloadedCartoonEntity) {
        downloadedCartoonDao.upsertDownload(entity)
    }

    suspend fun deleteDownloadRecord(itemId: String) {
        downloadedCartoonDao.deleteDownload(itemId)
    }

    suspend fun clearAllDownloadRecords() {
        downloadedCartoonDao.clearAllDownloads()
    }

    fun saveWatchProgress(itemId: String, positionMs: Long, durationMs: Long = 0L) {
        val effectivePos = if (durationMs > 5000L && positionMs >= durationMs - 2500L) 0L else positionMs.coerceAtLeast(0L)
        val current = _watchProgress.value.toMutableMap()
        current[itemId] = effectivePos
        _watchProgress.value = current

        if (durationMs > 0L) {
            val durMap = _watchDuration.value.toMutableMap()
            durMap[itemId] = durationMs
            _watchDuration.value = durMap
            try {
                val durObj = JSONObject()
                durMap.forEach { (k, v) -> durObj.put(k, v) }
                prefs.edit().putString("watch_duration_json", durObj.toString()).apply()
            } catch (_: Exception) {}
        }

        try {
            val obj = JSONObject()
            current.forEach { (k, v) -> obj.put(k, v) }
            prefs.edit().putString("watch_progress_json", obj.toString()).apply()
        } catch (_: Exception) {}

        repositoryScope.launch {
            try {
                if (durationMs > 0L) {
                    recentlyWatchedDao.updateProgressAndDuration(itemId, effectivePos, durationMs)
                } else {
                    recentlyWatchedDao.updateProgress(itemId, effectivePos)
                }
            } catch (_: Exception) {}
        }
    }

    suspend fun recordRecentlyWatched(
        item: CartoonItem,
        progressMs: Long = item.watchProgressMs,
        durationMs: Long = item.durationMs
    ) {
        val currentProgress = _watchProgress.value[item.id] ?: progressMs
        val currentDuration = _watchDuration.value[item.id] ?: durationMs
        val entity = RecentlyWatchedEntity.fromCartoonItem(
            item = item,
            progressMs = currentProgress,
            durationMs = currentDuration
        )
        recentlyWatchedDao.upsertRecent(entity)
    }

    suspend fun clearRecentlyWatched() {
        recentlyWatchedDao.clearAllRecent()
        _watchProgress.value = emptyMap()
        _watchDuration.value = emptyMap()
        prefs.edit()
            .remove("watch_progress_json")
            .remove("watch_duration_json")
            .apply()
    }

    suspend fun removeRecentlyWatched(id: String) {
        recentlyWatchedDao.deleteRecent(id)
        val progMap = _watchProgress.value.toMutableMap().apply { remove(id) }
        val durMap = _watchDuration.value.toMutableMap().apply { remove(id) }
        _watchProgress.value = progMap
        _watchDuration.value = durMap
        try {
            val progObj = JSONObject()
            progMap.forEach { (k, v) -> progObj.put(k, v) }
            val durObj = JSONObject()
            durMap.forEach { (k, v) -> durObj.put(k, v) }
            prefs.edit()
                .putString("watch_progress_json", progObj.toString())
                .putString("watch_duration_json", durObj.toString())
                .apply()
        } catch (_: Exception) {}
    }

    suspend fun resolveStreamUrl(item: CartoonItem): String {
        return resolveAllStreamUrls(item).firstOrNull()
            ?: "https://archive.org/download/${item.id}/${item.id}_512kb.mp4"
    }

    private fun encodeArchivePath(fileName: String): String {
        return URLEncoder.encode(fileName, "UTF-8")
            .replace("+", "%20")
            .replace("%2F", "/")
    }

    private fun isLocalUri(url: String?): Boolean {
        if (url.isNullOrBlank()) return false
        return url.startsWith("file://", ignoreCase = true) ||
            url.startsWith("content://", ignoreCase = true)
    }

    private fun isValidLocalFileUri(url: String): Boolean {
        if (url.startsWith("content://", ignoreCase = true)) return true
        if (!url.startsWith("file://", ignoreCase = true)) return false
        val path = Uri.parse(url).path ?: return false
        val file = File(path)
        return file.exists() && file.length() > 0L
    }

    /**
     * Resolves playable video URIs, prioritizing any completed local Offline Download file first
     * so playback works instantaneously with zero network traffic when offline.
     */
    suspend fun resolveAllStreamUrls(item: CartoonItem, preferOffline: Boolean = true): List<String> {
        val candidates = mutableListOf<String>()

        if (preferOffline) {
            getOfflineFileUri(item.id)?.let { localUri ->
                candidates.add(localUri)
                return candidates
            }
        }

        if (preferOffline && !item.videoStreamUrl.isNullOrBlank() && isValidLocalFileUri(item.videoStreamUrl)) {
            candidates.add(item.videoStreamUrl)
            return candidates
        }

        val remoteFiles = apiClient.resolveMp4Files(item.id)
        val verifiedRemoteUrls = remoteFiles.map { f ->
            "https://archive.org/download/${item.id}/${encodeArchivePath(f)}"
        }

        for (u in verifiedRemoteUrls) {
            if (!candidates.contains(u)) {
                candidates.add(u)
            }
        }

        val cachedUrl = streamUrlCache[item.id]?.takeIf { it.isNotBlank() && !it.contains(" ") && !isLocalUri(it) }
        if (cachedUrl != null && !candidates.contains(cachedUrl)) {
            candidates.add(cachedUrl)
        }
        if (!item.videoStreamUrl.isNullOrBlank() &&
            !isLocalUri(item.videoStreamUrl) &&
            !candidates.contains(item.videoStreamUrl)
        ) {
            candidates.add(item.videoStreamUrl)
        }
        if (!item.mp4Filename.isNullOrBlank()) {
            val mp4Url = "https://archive.org/download/${item.id}/${encodeArchivePath(item.mp4Filename)}"
            if (!candidates.contains(mp4Url)) {
                candidates.add(mp4Url)
            }
        }

        val verifiedToCache = verifiedRemoteUrls.firstOrNull()
        if (verifiedToCache != null) {
            streamUrlCache[item.id] = verifiedToCache
            if (streamUrlCache.size > 60) {
                streamUrlCache.keys.take(streamUrlCache.size - 60).forEach { streamUrlCache.remove(it) }
            }
            try {
                val cacheObj = JSONObject()
                streamUrlCache.forEach { (k, v) -> cacheObj.put(k, v) }
                prefs.edit().putString("stream_url_cache_json", cacheObj.toString()).apply()
            } catch (_: Exception) {}
        }

        if (candidates.isEmpty()) {
            candidates.add("https://archive.org/download/${item.id}/${encodeArchivePath("${item.id}_512kb.mp4")}")
            candidates.add("https://archive.org/download/${item.id}/${encodeArchivePath("${item.id}.mp4")}")
        }
        return candidates
    }

    fun getSubtitleUrl(itemId: String): String? = apiClient.getCachedSubtitleUrl(itemId)

    suspend fun searchCartoons(query: String): List<CartoonItem> {
        val searchResults = apiClient.searchCartoons(query)
        return enrichWithUserData(searchResults)
    }

    /**
     * Fetches a live category from the Internet Archive API and caches real results locally.
     * Falls back to previously cached real Archive data when offline (zero hardcoded sample lists).
     */
    suspend fun fetchCategory(
        sectionKey: String,
        query: String,
        categoryLabel: String = "",
        rows: Int = 25,
        page: Int = 1
    ): List<CartoonItem> {
        val remoteItems = apiClient.searchCartoons(
            query = query,
            rows = rows,
            categoryLabel = categoryLabel,
            page = page
        ).distinctBy { it.id }

        if (page > 1) {
            if (remoteItems.isNotEmpty()) {
                val merged = (loadCachedCategory(sectionKey) + remoteItems).distinctBy { it.id }
                saveCachedCategory(sectionKey, merged)
            }
            return enrichWithUserData(remoteItems)
        }

        if (remoteItems.isNotEmpty()) {
            saveCachedCategory(sectionKey, remoteItems)
            return enrichWithUserData(remoteItems)
        }
        return enrichWithUserData(loadCachedCategory(sectionKey))
    }

    suspend fun clearAllDownloadedRecords() {
        downloadedCartoonDao.clearAllDownloads()
    }

    fun saveCachedCategory(sectionKey: String, items: List<CartoonItem>) {
        try {
            val arr = JSONArray()
            items.forEach { item ->
                arr.put(
                    JSONObject().apply {
                        put("id", item.id)
                        put("title", item.title)
                        put("year", item.year)
                        put("category", item.category)
                        put("creator", item.creator)
                        put("description", item.description)
                        put("runtime", item.runtime)
                        put("downloads", item.downloads)
                        put("thumbnailUrl", item.thumbnailUrl)
                        put("mp4Filename", item.mp4Filename ?: "")
                        put("collectionTag", item.collectionTag)
                    }
                )
            }
            catalogCachePrefs.edit().putString("section_$sectionKey", arr.toString()).apply()
        } catch (_: Exception) {}
    }

    fun loadCachedCategory(sectionKey: String): List<CartoonItem> {
        val raw = catalogCachePrefs.getString("section_$sectionKey", null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            val list = mutableListOf<CartoonItem>()
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val id = obj.optString("id", "")
                val title = obj.optString("title", "")
                if (id.isBlank() || title.isBlank()) continue
                list.add(
                    CartoonItem(
                        id = id,
                        title = title,
                        year = obj.optString("year", ""),
                        category = obj.optString("category", ""),
                        creator = obj.optString("creator", ""),
                        description = obj.optString("description", ""),
                        runtime = obj.optString("runtime", ""),
                        downloads = obj.optLong("downloads", 0L),
                        thumbnailUrl = obj.optString("thumbnailUrl", "https://archive.org/services/img/$id"),
                        mp4Filename = obj.optString("mp4Filename", "").takeIf { it.isNotBlank() },
                        collectionTag = obj.optString("collectionTag", "classic_cartoons")
                    )
                )
            }
            enrichWithUserData(list)
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun clearCatalogCache() {
        catalogCachePrefs.edit().clear().apply()
        streamUrlCache.clear()
        prefs.edit().remove("stream_url_cache_json").apply()
    }

    fun enrichWithUserData(items: List<CartoonItem>): List<CartoonItem> {
        val favs = _watchlist.value
        val progress = _watchProgress.value
        val durations = _watchDuration.value
        return items.map { item ->
            item.copy(
                isFavorite = favs.contains(item.id),
                watchProgressMs = progress[item.id] ?: item.watchProgressMs,
                durationMs = durations[item.id] ?: item.durationMs
            )
        }
    }

    companion object {
        const val SECTION_FEATURED = "featured"
        const val SECTION_SUPERMAN = "superman"
        const val SECTION_POPEYE = "popeye"
        const val SECTION_BETTY = "betty"
        const val SECTION_CLASSICS_SCIFI = "classics_scifi"
        const val SECTION_SERIALS = "serials"
    }
}
