package com.example.data.tv

import android.content.ContentValues
import android.content.Context
import android.content.pm.PackageManager
import android.media.tv.TvContract
import android.net.Uri
import android.os.Build
import android.util.Log
import com.example.data.model.CartoonItem

/**
 * Publishes "Continue Watching" rows directly to the Android TV / Google TV Watch Next channel
 * using the platform TvContract provider (zero extra dependencies).
 *
 * Safely no-ops on phones, tablets, emulators without TV provider, or Robolectric tests.
 */
object AndroidTvWatchNextHelper {
    private const val TAG = "WatchNextHelper"
    private const val DEEP_LINK_SCHEME = "retrotoon"
    private const val DEEP_LINK_HOST = "play"
    private const val MIN_PROGRESS_MS = 10_000L
    private const val COMPLETION_RATIO = 0.90f

    internal fun buildPlayDeepLinkUri(itemId: String): String {
        return Uri.Builder()
            .scheme(DEEP_LINK_SCHEME)
            .authority(DEEP_LINK_HOST)
            .appendQueryParameter("id", itemId)
            .build()
            .toString()
    }

    internal fun isSupportedDevice(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
        return try {
            context.packageManager.hasSystemFeature(PackageManager.FEATURE_LEANBACK)
        } catch (_: Throwable) {
            false
        }
    }

    /**
     * Inserts or updates a Watch Next card for [item] when the viewer has meaningful progress.
     * Removes the card automatically if the short is nearly finished (>= 90%).
     */
    fun updateWatchNext(
        context: Context,
        item: CartoonItem,
        positionMs: Long,
        durationMs: Long
    ): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
        if (!isSupportedDevice(context)) return false
        if (positionMs <= 0L || (durationMs > 0L && positionMs.toFloat() / durationMs.toFloat() >= COMPLETION_RATIO)) {
            return removeFromWatchNext(context, item.id)
        }
        if (positionMs < MIN_PROGRESS_MS) return false

        return try {
            val resolver = context.contentResolver
            val watchNextUri = TvContract.WatchNextPrograms.CONTENT_URI
            val existingId = findProgramIdByInternalId(context, item.id)

            val values = ContentValues().apply {
                put(TvContract.WatchNextPrograms.COLUMN_TYPE, TvContract.WatchNextPrograms.TYPE_MOVIE)
                put(TvContract.WatchNextPrograms.COLUMN_TITLE, item.title)
                put(
                    TvContract.WatchNextPrograms.COLUMN_SHORT_DESCRIPTION,
                    item.description.ifBlank { item.creator }.take(200)
                )
                put(TvContract.WatchNextPrograms.COLUMN_POSTER_ART_URI, item.thumbnailUrl)
                put(TvContract.WatchNextPrograms.COLUMN_INTERNAL_PROVIDER_ID, item.id)
                put(TvContract.WatchNextPrograms.COLUMN_INTENT_URI, buildPlayDeepLinkUri(item.id))
                put(
                    TvContract.WatchNextPrograms.COLUMN_WATCH_NEXT_TYPE,
                    TvContract.WatchNextPrograms.WATCH_NEXT_TYPE_CONTINUE
                )
                put(
                    TvContract.WatchNextPrograms.COLUMN_LAST_ENGAGEMENT_TIME_UTC_MILLIS,
                    System.currentTimeMillis()
                )
                put(
                    TvContract.WatchNextPrograms.COLUMN_LAST_PLAYBACK_POSITION_MILLIS,
                    positionMs.toInt()
                )
                if (durationMs > 0L) {
                    put(TvContract.WatchNextPrograms.COLUMN_DURATION_MILLIS, durationMs.toInt())
                }
            }

            if (existingId != null) {
                resolver.update(
                    TvContract.buildWatchNextProgramUri(existingId),
                    values,
                    null,
                    null
                ) > 0
            } else {
                resolver.insert(watchNextUri, values) != null
            }
        } catch (t: Throwable) {
            Log.d(TAG, "Watch Next update skipped: ${t.message}")
            false
        }
    }

    /**
     * Removes a single cartoon from Android TV Watch Next.
     */
    fun removeFromWatchNext(context: Context, itemId: String): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
        if (!isSupportedDevice(context)) return false
        return try {
            val existingId = findProgramIdByInternalId(context, itemId) ?: return false
            context.contentResolver.delete(
                TvContract.buildWatchNextProgramUri(existingId),
                null,
                null
            ) > 0
        } catch (t: Throwable) {
            Log.d(TAG, "Watch Next removal skipped: ${t.message}")
            false
        }
    }

    /**
     * Removes all Watch Next cards published by this app.
     */
    fun clearAllWatchNext(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
        if (!isSupportedDevice(context)) return false
        return try {
            context.contentResolver.delete(
                TvContract.WatchNextPrograms.CONTENT_URI,
                null,
                null
            )
            true
        } catch (t: Throwable) {
            Log.d(TAG, "Watch Next clear skipped: ${t.message}")
            false
        }
    }

    private fun findProgramIdByInternalId(context: Context, itemId: String): Long? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return null
        val projection = arrayOf(
            TvContract.WatchNextPrograms._ID,
            TvContract.WatchNextPrograms.COLUMN_INTERNAL_PROVIDER_ID
        )
        return context.contentResolver.query(
            TvContract.WatchNextPrograms.CONTENT_URI,
            projection,
            null,
            null,
            null
        )?.use { cursor ->
            val idIdx = cursor.getColumnIndex(TvContract.WatchNextPrograms._ID)
            val internalIdx = cursor.getColumnIndex(TvContract.WatchNextPrograms.COLUMN_INTERNAL_PROVIDER_ID)
            while (cursor.moveToNext()) {
                if (internalIdx >= 0 && cursor.getString(internalIdx) == itemId && idIdx >= 0) {
                    return cursor.getLong(idIdx)
                }
            }
            null
        }
    }
}
