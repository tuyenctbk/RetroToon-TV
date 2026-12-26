package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DownloadedCartoonDao {
    @Query("SELECT * FROM downloaded_cartoons ORDER BY downloadedAt DESC")
    fun getAllDownloads(): Flow<List<DownloadedCartoonEntity>>

    @Query("SELECT * FROM downloaded_cartoons ORDER BY downloadedAt DESC")
    suspend fun getAllDownloadsOnce(): List<DownloadedCartoonEntity>

    @Query("SELECT * FROM downloaded_cartoons WHERE status = 'COMPLETED' ORDER BY downloadedAt DESC")
    fun getCompletedDownloads(): Flow<List<DownloadedCartoonEntity>>

    @Query("SELECT * FROM downloaded_cartoons WHERE id = :id LIMIT 1")
    suspend fun getDownloadById(id: String): DownloadedCartoonEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDownload(entity: DownloadedCartoonEntity)

    @Query(
        "UPDATE downloaded_cartoons SET status = :status, progressPercent = :progressPercent, downloadedBytes = :downloadedBytes, totalBytes = :totalBytes WHERE id = :id"
    )
    suspend fun updateProgress(
        id: String,
        status: String,
        progressPercent: Int,
        downloadedBytes: Long,
        totalBytes: Long
    )

    @Query(
        "UPDATE downloaded_cartoons SET status = 'COMPLETED', localFilePath = :localFilePath, progressPercent = 100, downloadedBytes = :totalBytes, totalBytes = :totalBytes, downloadedAt = :timestamp WHERE id = :id"
    )
    suspend fun markCompleted(
        id: String,
        localFilePath: String,
        totalBytes: Long,
        timestamp: Long = System.currentTimeMillis()
    )

    @Query("UPDATE downloaded_cartoons SET status = 'FAILED' WHERE id = :id")
    suspend fun markFailed(id: String)

    @Query("DELETE FROM downloaded_cartoons WHERE id = :id")
    suspend fun deleteDownload(id: String)

    @Query("DELETE FROM downloaded_cartoons")
    suspend fun clearAllDownloads()
}
