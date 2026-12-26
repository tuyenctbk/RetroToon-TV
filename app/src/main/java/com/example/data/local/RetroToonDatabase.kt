package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        RecentlyWatchedEntity::class,
        WatchlistEntity::class,
        FavoriteSeriesEntity::class,
        DownloadedCartoonEntity::class,
        CustomPlaylistEntity::class,
        PlaylistItemEntity::class
    ],
    version = 5,
    exportSchema = false
)
abstract class RetroToonDatabase : RoomDatabase() {
    abstract fun recentlyWatchedDao(): RecentlyWatchedDao
    abstract fun watchlistDao(): WatchlistDao
    abstract fun favoriteSeriesDao(): FavoriteSeriesDao
    abstract fun downloadedCartoonDao(): DownloadedCartoonDao
    abstract fun customPlaylistDao(): CustomPlaylistDao

    companion object {
        @Volatile
        private var INSTANCE: RetroToonDatabase? = null

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `favorite_series` (
                        `seriesId` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `era` TEXT NOT NULL,
                        `studio` TEXT NOT NULL,
                        `categoryKey` TEXT NOT NULL,
                        `description` TEXT NOT NULL,
                        `thumbnailUrl` TEXT NOT NULL,
                        `episodeCount` INTEGER NOT NULL,
                        `accentHex` INTEGER NOT NULL,
                        `addedTimestamp` INTEGER NOT NULL,
                        PRIMARY KEY(`seriesId`)
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `downloaded_cartoons` (
                        `id` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `year` TEXT NOT NULL,
                        `category` TEXT NOT NULL,
                        `creator` TEXT NOT NULL,
                        `description` TEXT NOT NULL,
                        `runtime` TEXT NOT NULL,
                        `thumbnailUrl` TEXT NOT NULL,
                        `localFilePath` TEXT NOT NULL,
                        `sourceUrl` TEXT NOT NULL,
                        `status` TEXT NOT NULL,
                        `progressPercent` INTEGER NOT NULL,
                        `downloadedBytes` INTEGER NOT NULL,
                        `totalBytes` INTEGER NOT NULL,
                        `watchProgressMs` INTEGER NOT NULL,
                        `durationMs` INTEGER NOT NULL,
                        `downloadedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `custom_playlists` (
                        `id` TEXT NOT NULL,
                        `name` TEXT NOT NULL,
                        `iconKey` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `playlist_items` (
                        `playlistId` TEXT NOT NULL,
                        `cartoonId` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `year` TEXT NOT NULL,
                        `category` TEXT NOT NULL,
                        `creator` TEXT NOT NULL,
                        `description` TEXT NOT NULL,
                        `runtime` TEXT NOT NULL,
                        `thumbnailUrl` TEXT NOT NULL,
                        `mp4Filename` TEXT NOT NULL,
                        `collectionTag` TEXT NOT NULL,
                        `position` INTEGER NOT NULL,
                        `addedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`playlistId`, `cartoonId`),
                        FOREIGN KEY(`playlistId`) REFERENCES `custom_playlists`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE INDEX IF NOT EXISTS `index_playlist_items_playlistId_position`
                    ON `playlist_items` (`playlistId`, `position`)
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): RetroToonDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    RetroToonDatabase::class.java,
                    "retrotoon_database.db"
                )
                    .addMigrations(MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5)
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
