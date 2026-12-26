package com.example.data.backup

import com.example.data.local.CustomPlaylistEntity
import com.example.data.local.CustomPlaylistWithItems
import com.example.data.model.CartoonItem
import com.example.data.model.CartoonSeries
import com.example.data.repository.CartoonRepository
import com.example.data.settings.DailyWatchLimitOption
import com.example.data.settings.PlaybackSpeedOption
import com.example.data.settings.SubtitleSizeOption
import com.example.data.settings.SubtitleStyleOption
import com.example.data.settings.UserPlaybackPreferences
import com.example.data.settings.UserPreferencesManager
import com.example.ui.AspectMode
import com.example.ui.FilmEffect
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

/**
 * Summary counts returned after restoring a local JSON library backup.
 */
data class BackupImportSummary(
    val playlistsImported: Int,
    val itemsImported: Int,
    val favoritesImported: Int,
    val seriesImported: Int
)

/**
 * Zero-dependency local JSON exporter/importer for custom playlists, favorites, favorite series,
 * and non-sensitive playback preferences. Never exports or imports parental PIN hashes.
 */
object LibraryBackupManager {
    const val SCHEMA_VERSION = 1
    const val DEFAULT_BACKUP_FILENAME = "retrotoon_backup.json"

    fun exportToJson(
        playlists: List<CustomPlaylistWithItems>,
        watchlist: List<CartoonItem>,
        favoriteSeries: List<CartoonSeries>,
        preferences: UserPlaybackPreferences,
        dailyLimitMinutes: Int,
        exportedAtMs: Long = System.currentTimeMillis()
    ): String {
        val root = JSONObject()
        root.put("version", SCHEMA_VERSION)
        root.put("app", "RetroToon TV")
        root.put("exportedAt", exportedAtMs)

        val playlistsArr = JSONArray()
        for (p in playlists) {
            val pObj = JSONObject()
            pObj.put("id", p.playlist.id)
            pObj.put("name", p.playlist.name)
            pObj.put("iconKey", p.playlist.iconKey)
            pObj.put("createdAt", p.playlist.createdAt)
            val itemsArr = JSONArray()
            for (item in p.items) {
                itemsArr.put(encodeCartoonItem(item))
            }
            pObj.put("items", itemsArr)
            playlistsArr.put(pObj)
        }
        root.put("customPlaylists", playlistsArr)

        val watchlistArr = JSONArray()
        for (item in watchlist) {
            watchlistArr.put(encodeCartoonItem(item))
        }
        root.put("watchlist", watchlistArr)

        val seriesArr = JSONArray()
        for (series in favoriteSeries) {
            seriesArr.put(encodeSeries(series))
        }
        root.put("favoriteSeries", seriesArr)

        val prefsObj = JSONObject().apply {
            put("filmEffect", preferences.defaultFilmEffect.name)
            put("aspectMode", preferences.defaultAspectMode.name)
            put("autoPlayMarathon", preferences.autoPlayMarathon)
            put("defaultCaptionsEnabled", preferences.defaultCaptionsEnabled)
            put("playbackSpeed", preferences.playbackSpeed.name)
            put("subtitleSize", preferences.subtitleSize.name)
            put("subtitleStyle", preferences.subtitleStyle.name)
            put("dailyLimitMinutes", dailyLimitMinutes.coerceAtLeast(0))
            put("wifiOnlyDownloads", preferences.wifiOnlyDownloads)
            put("downloadStorageCapMb", preferences.downloadStorageCapMb.coerceAtLeast(0))
        }
        root.put("preferences", prefsObj)

        return root.toString(2)
    }

    /**
     * Validates and merges a JSON backup into local Room storage and SharedPreferences.
     * Throws [IllegalArgumentException] or [JSONException] when input is malformed.
     */
    suspend fun importFromJson(
        rawJson: String,
        repository: CartoonRepository,
        userPreferences: UserPreferencesManager
    ): BackupImportSummary {
        if (rawJson.isBlank()) throw IllegalArgumentException("Backup file is empty")
        val root = JSONObject(rawJson)
        val version = root.optInt("version", -1)
        if (version !in 1..SCHEMA_VERSION) {
            throw IllegalArgumentException("Unsupported backup schema version: $version")
        }

        var playlistsCount = 0
        var playlistItemsCount = 0
        val playlistsArr = root.optJSONArray("customPlaylists") ?: JSONArray()
        for (i in 0 until playlistsArr.length()) {
            val pObj = playlistsArr.optJSONObject(i) ?: continue
            val id = pObj.optString("id").trim()
            val name = pObj.optString("name").trim()
            if (id.isEmpty() || name.isEmpty()) continue
            val iconKey = pObj.optString("iconKey", CustomPlaylistEntity.ICON_STAR)
                .ifBlank { CustomPlaylistEntity.ICON_STAR }
            val createdAt = pObj.optLong("createdAt", System.currentTimeMillis())
            val itemsArr = pObj.optJSONArray("items") ?: JSONArray()
            val items = mutableListOf<CartoonItem>()
            for (j in 0 until itemsArr.length()) {
                val itemObj = itemsArr.optJSONObject(j) ?: continue
                decodeCartoonItem(itemObj)?.let { items.add(it) }
            }
            repository.upsertPlaylistFromBackup(
                playlist = CustomPlaylistEntity(
                    id = id,
                    name = name.take(40),
                    iconKey = iconKey,
                    createdAt = createdAt
                ),
                items = items
            )
            playlistsCount++
            playlistItemsCount += items.size
        }

        var favoritesCount = 0
        val watchlistArr = root.optJSONArray("watchlist") ?: JSONArray()
        for (i in 0 until watchlistArr.length()) {
            val itemObj = watchlistArr.optJSONObject(i) ?: continue
            val item = decodeCartoonItem(itemObj) ?: continue
            if (repository.addWatchlistItemIfMissing(item)) {
                favoritesCount++
            }
        }

        var seriesCount = 0
        val seriesArr = root.optJSONArray("favoriteSeries") ?: JSONArray()
        for (i in 0 until seriesArr.length()) {
            val sObj = seriesArr.optJSONObject(i) ?: continue
            val series = decodeSeries(sObj) ?: continue
            repository.saveFavoriteSeries(series)
            seriesCount++
        }

        root.optJSONObject("preferences")?.let { prefsObj ->
            prefsObj.optString("filmEffect").takeIf { it.isNotBlank() }?.let { name ->
                FilmEffect.entries.firstOrNull { it.name == name }?.let(userPreferences::setDefaultFilmEffect)
            }
            prefsObj.optString("aspectMode").takeIf { it.isNotBlank() }?.let { name ->
                AspectMode.entries.firstOrNull { it.name == name }?.let(userPreferences::setDefaultAspectMode)
            }
            if (prefsObj.has("autoPlayMarathon")) {
                userPreferences.setAutoPlayMarathon(prefsObj.optBoolean("autoPlayMarathon", true))
            }
            if (prefsObj.has("defaultCaptionsEnabled")) {
                userPreferences.setDefaultCaptionsEnabled(prefsObj.optBoolean("defaultCaptionsEnabled", true))
            }
            prefsObj.optString("playbackSpeed").takeIf { it.isNotBlank() }?.let { name ->
                PlaybackSpeedOption.entries.firstOrNull { it.name == name }?.let(userPreferences::setPlaybackSpeed)
            }
            prefsObj.optString("subtitleSize").takeIf { it.isNotBlank() }?.let { name ->
                SubtitleSizeOption.entries.firstOrNull { it.name == name }?.let(userPreferences::setSubtitleSize)
            }
            prefsObj.optString("subtitleStyle").takeIf { it.isNotBlank() }?.let { name ->
                SubtitleStyleOption.entries.firstOrNull { it.name == name }?.let(userPreferences::setSubtitleStyle)
            }
            if (prefsObj.has("dailyLimitMinutes")) {
                val limit = DailyWatchLimitOption.fromMinutes(prefsObj.optInt("dailyLimitMinutes", 0))
                userPreferences.setDailyWatchLimitMinutes(limit.minutes)
            }
            if (prefsObj.has("wifiOnlyDownloads")) {
                userPreferences.setWifiOnlyDownloads(prefsObj.optBoolean("wifiOnlyDownloads", false))
            }
            if (prefsObj.has("downloadStorageCapMb")) {
                val cap = com.example.data.settings.DownloadStorageCapOption.fromMegabytes(
                    prefsObj.optInt("downloadStorageCapMb", 0)
                )
                userPreferences.setDownloadStorageCapMb(cap.megabytes)
            }
        }

        return BackupImportSummary(
            playlistsImported = playlistsCount,
            itemsImported = playlistItemsCount,
            favoritesImported = favoritesCount,
            seriesImported = seriesCount
        )
    }

    private fun encodeCartoonItem(item: CartoonItem): JSONObject = JSONObject().apply {
        put("id", item.id)
        put("title", item.title)
        put("year", item.year)
        put("category", item.category)
        put("creator", item.creator)
        put("description", item.description)
        put("runtime", item.runtime)
        put("downloads", item.downloads)
        put("thumbnailUrl", item.thumbnailUrl)
        put("videoStreamUrl", item.videoStreamUrl ?: JSONObject.NULL)
        put("mp4Filename", item.mp4Filename ?: JSONObject.NULL)
        put("watchProgressMs", item.watchProgressMs)
        put("durationMs", item.durationMs)
        put("collectionTag", item.collectionTag)
    }

    private fun decodeCartoonItem(obj: JSONObject): CartoonItem? {
        val id = obj.optString("id").trim()
        val title = obj.optString("title").trim()
        if (id.isEmpty() || title.isEmpty()) return null
        val thumb = obj.optString("thumbnailUrl")
            .ifBlank { "https://archive.org/services/img/$id" }
        val videoUrl = obj.optString("videoStreamUrl").takeIf { it.isNotBlank() && it != "null" }
        val mp4Name = obj.optString("mp4Filename").takeIf { it.isNotBlank() && it != "null" }
        return CartoonItem(
            id = id,
            title = title,
            year = obj.optString("year"),
            category = obj.optString("category"),
            creator = obj.optString("creator"),
            description = obj.optString("description"),
            runtime = obj.optString("runtime"),
            downloads = obj.optLong("downloads", 0L),
            thumbnailUrl = thumb,
            videoStreamUrl = videoUrl,
            mp4Filename = mp4Name,
            isFavorite = false,
            watchProgressMs = obj.optLong("watchProgressMs", 0L).coerceAtLeast(0L),
            durationMs = obj.optLong("durationMs", 0L).coerceAtLeast(0L),
            collectionTag = obj.optString("collectionTag", "classic_cartoons").ifBlank { "classic_cartoons" }
        )
    }

    private fun encodeSeries(series: CartoonSeries): JSONObject = JSONObject().apply {
        put("id", series.id)
        put("title", series.title)
        put("era", series.era)
        put("studio", series.studio)
        put("categoryKey", series.categoryKey)
        put("description", series.description)
        put("thumbnailUrl", series.thumbnailUrl)
        put("episodeCount", series.episodeCount)
        put("accentHex", series.accentHex)
        put("addedTimestamp", series.addedTimestamp)
    }

    private fun decodeSeries(obj: JSONObject): CartoonSeries? {
        val id = obj.optString("id").trim()
        val title = obj.optString("title").trim()
        if (id.isEmpty() || title.isEmpty()) return null
        return CartoonSeries(
            id = id,
            title = title,
            era = obj.optString("era"),
            studio = obj.optString("studio"),
            categoryKey = obj.optString("categoryKey"),
            description = obj.optString("description"),
            thumbnailUrl = obj.optString("thumbnailUrl"),
            episodeCount = obj.optInt("episodeCount", 0),
            accentHex = obj.optLong("accentHex", 0xFFFFB300),
            isFavorite = true,
            addedTimestamp = obj.optLong("addedTimestamp", System.currentTimeMillis())
        )
    }
}
