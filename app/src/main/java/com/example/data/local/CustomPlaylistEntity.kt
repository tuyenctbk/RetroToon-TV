package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.data.model.CartoonItem

/**
 * Local Room entity representing a user-created cartoon playlist (e.g., "Saturday Morning", "Bedtime").
 */
@Entity(tableName = "custom_playlists")
data class CustomPlaylistEntity(
    @PrimaryKey val id: String,
    val name: String,
    val iconKey: String = ICON_MORNING,
    val createdAt: Long = System.currentTimeMillis()
) {
    companion object {
        const val ICON_MORNING = "morning"
        const val ICON_BEDTIME = "bedtime"
        const val ICON_SLAPSTICK = "slapstick"
        const val ICON_HERO = "hero"
        const val ICON_STAR = "star"
    }
}

/**
 * Local Room entity storing an ordered cartoon entry inside a user playlist.
 */
@Entity(
    tableName = "playlist_items",
    primaryKeys = ["playlistId", "cartoonId"],
    foreignKeys = [
        ForeignKey(
            entity = CustomPlaylistEntity::class,
            parentColumns = ["id"],
            childColumns = ["playlistId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["playlistId", "position"])]
)
data class PlaylistItemEntity(
    val playlistId: String,
    val cartoonId: String,
    val title: String,
    val year: String,
    val category: String,
    val creator: String,
    val description: String,
    val runtime: String,
    val thumbnailUrl: String,
    val mp4Filename: String,
    val collectionTag: String,
    val position: Int,
    val addedAt: Long = System.currentTimeMillis()
) {
    fun toCartoonItem(
        isFavorite: Boolean = false,
        watchProgressMs: Long = 0L,
        durationMs: Long = 0L
    ): CartoonItem {
        return CartoonItem(
            id = cartoonId,
            title = title,
            year = year,
            category = category,
            creator = creator,
            description = description,
            runtime = runtime,
            thumbnailUrl = thumbnailUrl,
            mp4Filename = mp4Filename.takeIf { it.isNotBlank() },
            collectionTag = collectionTag.ifBlank { "classic_cartoons" },
            isFavorite = isFavorite,
            watchProgressMs = watchProgressMs,
            durationMs = durationMs
        )
    }

    companion object {
        fun fromCartoonItem(
            playlistId: String,
            item: CartoonItem,
            position: Int
        ): PlaylistItemEntity {
            return PlaylistItemEntity(
                playlistId = playlistId,
                cartoonId = item.id,
                title = item.title,
                year = item.year,
                category = item.category,
                creator = item.creator,
                description = item.description,
                runtime = item.runtime,
                thumbnailUrl = item.thumbnailUrl,
                mp4Filename = item.mp4Filename.orEmpty(),
                collectionTag = item.collectionTag,
                position = position
            )
        }
    }
}

/**
 * Domain model pairing a CustomPlaylistEntity with its ordered, enriched CartoonItems.
 */
data class CustomPlaylistWithItems(
    val playlist: CustomPlaylistEntity,
    val items: List<CartoonItem>
) {
    val id: String get() = playlist.id
    val name: String get() = playlist.name
    val iconKey: String get() = playlist.iconKey
    val coverThumbnailUrl: String? get() = items.firstOrNull()?.thumbnailUrl
}
