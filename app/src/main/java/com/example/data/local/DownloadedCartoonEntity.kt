package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.model.CartoonItem
import java.io.File

object DownloadStatus {
    const val DOWNLOADING = "DOWNLOADING"
    const val COMPLETED = "COMPLETED"
    const val FAILED = "FAILED"
}

@Entity(tableName = "downloaded_cartoons")
data class DownloadedCartoonEntity(
    @PrimaryKey
    val id: String,
    val title: String,
    val year: String = "",
    val category: String = "",
    val creator: String = "",
    val description: String = "",
    val runtime: String = "",
    val thumbnailUrl: String = "",
    val localFilePath: String = "",
    val sourceUrl: String = "",
    val status: String = DownloadStatus.DOWNLOADING,
    val progressPercent: Int = 0,
    val downloadedBytes: Long = 0L,
    val totalBytes: Long = 0L,
    val watchProgressMs: Long = 0L,
    val durationMs: Long = 0L,
    val downloadedAt: Long = System.currentTimeMillis()
) {
    fun hasValidLocalFile(): Boolean {
        if (status != DownloadStatus.COMPLETED || localFilePath.isBlank()) return false
        val f = File(localFilePath)
        return f.exists() && f.length() > 0L
    }

    fun toCartoonItem(isFavorite: Boolean = false): CartoonItem {
        val localUri = if (hasValidLocalFile()) {
            android.net.Uri.fromFile(File(localFilePath)).toString()
        } else {
            sourceUrl.takeIf { it.isNotBlank() }
        }
        return CartoonItem(
            id = id,
            title = title,
            year = year,
            category = category,
            creator = creator,
            description = description,
            runtime = runtime,
            thumbnailUrl = thumbnailUrl.ifBlank { "https://archive.org/services/img/$id" },
            videoStreamUrl = localUri,
            isFavorite = isFavorite,
            watchProgressMs = watchProgressMs,
            durationMs = durationMs
        )
    }

    companion object {
        fun fromCartoonItem(
            item: CartoonItem,
            localFilePath: String,
            sourceUrl: String,
            status: String = DownloadStatus.DOWNLOADING,
            timestamp: Long = System.currentTimeMillis()
        ): DownloadedCartoonEntity {
            return DownloadedCartoonEntity(
                id = item.id,
                title = item.title,
                year = item.year,
                category = item.category,
                creator = item.creator,
                description = item.description,
                runtime = item.runtime,
                thumbnailUrl = item.thumbnailUrl,
                localFilePath = localFilePath,
                sourceUrl = sourceUrl,
                status = status,
                progressPercent = if (status == DownloadStatus.COMPLETED) 100 else 0,
                downloadedBytes = 0L,
                totalBytes = 0L,
                watchProgressMs = item.watchProgressMs,
                durationMs = item.durationMs,
                downloadedAt = timestamp
            )
        }
    }
}
