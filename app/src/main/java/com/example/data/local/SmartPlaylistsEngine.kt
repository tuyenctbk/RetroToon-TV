package com.example.data.local

import android.content.Context
import com.example.R
import com.example.data.model.CartoonItem

/**
 * Generates dynamic, zero-storage Smart Auto-Playlists derived from the live catalog,
 * watch progress/history, and completed offline downloads.
 */
object SmartPlaylistsEngine {
    const val ID_UNWATCHED = "smart_unwatched"
    const val ID_CONTINUE_WATCHING = "smart_continue_watching"
    const val ID_OFFLINE_READY = "smart_offline_ready"
    const val ID_GOLDEN_1930S = "smart_golden_1930s"

    fun isSmartPlaylistId(id: String?): Boolean =
        id != null && id.startsWith("smart_")

    fun buildSmartPlaylists(
        context: Context,
        allCatalogItems: List<CartoonItem>,
        recentlyWatched: List<CartoonItem>,
        downloadedItems: List<DownloadedCartoonEntity>,
        watchlistIds: Set<String>
    ): List<CustomPlaylistWithItems> {
        val uniqueCatalog = allCatalogItems.distinctBy { it.id }
        val watchedIds = recentlyWatched.map { it.id }.toSet()
        val progressIds = uniqueCatalog.filter { it.watchProgressMs > 0L }.map { it.id }.toSet()

        val recentInProgress = recentlyWatched.filter { it.watchProgressMs > 0L }
        val catalogInProgress = uniqueCatalog.filter { it.watchProgressMs > 0L }
        val continueItems = (recentInProgress + catalogInProgress + recentlyWatched)
            .distinctBy { it.id }
            .take(25)

        val unwatchedItems = uniqueCatalog
            .filterNot { watchedIds.contains(it.id) || progressIds.contains(it.id) }
            .take(25)

        val offlineItems = downloadedItems
            .filter { it.status == DownloadStatus.COMPLETED && it.hasValidLocalFile() }
            .map { it.toCartoonItem(isFavorite = watchlistIds.contains(it.id)) }
            .distinctBy { it.id }

        val yearRegex = Regex("\\b(19\\d{2}|20\\d{2})\\b")
        val thirtiesItems = uniqueCatalog
            .filter { item ->
                val year = yearRegex.find(item.year)?.value?.toIntOrNull() ?: 0
                year in 1930..1939
            }
            .take(25)

        val result = mutableListOf<CustomPlaylistWithItems>()

        if (continueItems.isNotEmpty()) {
            result.add(
                CustomPlaylistWithItems(
                    playlist = CustomPlaylistEntity(
                        id = ID_CONTINUE_WATCHING,
                        name = context.getString(R.string.smart_playlist_continue),
                        iconKey = CustomPlaylistEntity.ICON_MORNING,
                        createdAt = 0L
                    ),
                    items = continueItems
                )
            )
        }

        if (unwatchedItems.isNotEmpty()) {
            result.add(
                CustomPlaylistWithItems(
                    playlist = CustomPlaylistEntity(
                        id = ID_UNWATCHED,
                        name = context.getString(R.string.smart_playlist_unwatched),
                        iconKey = CustomPlaylistEntity.ICON_SLAPSTICK,
                        createdAt = 0L
                    ),
                    items = unwatchedItems
                )
            )
        }

        if (offlineItems.isNotEmpty()) {
            result.add(
                CustomPlaylistWithItems(
                    playlist = CustomPlaylistEntity(
                        id = ID_OFFLINE_READY,
                        name = context.getString(R.string.smart_playlist_offline),
                        iconKey = CustomPlaylistEntity.ICON_HERO,
                        createdAt = 0L
                    ),
                    items = offlineItems
                )
            )
        }

        if (thirtiesItems.isNotEmpty()) {
            result.add(
                CustomPlaylistWithItems(
                    playlist = CustomPlaylistEntity(
                        id = ID_GOLDEN_1930S,
                        name = context.getString(R.string.smart_playlist_1930s),
                        iconKey = CustomPlaylistEntity.ICON_BEDTIME,
                        createdAt = 0L
                    ),
                    items = thirtiesItems
                )
            )
        }

        return result
    }
}
