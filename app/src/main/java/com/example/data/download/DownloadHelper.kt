package com.example.data.download

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Environment
import android.widget.Toast
import com.example.BuildConfig
import com.example.R
import com.example.data.local.DownloadStatus
import com.example.data.local.DownloadedCartoonDao
import com.example.data.local.DownloadedCartoonEntity
import com.example.data.local.RetroToonDatabase
import com.example.data.model.CartoonItem
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

/**
 * Zero-permission Offline Download Manager saving public-domain cartoon MP4s into
 * app-private external movies storage (`getExternalFilesDir(DIRECTORY_MOVIES)`) with
 * live progress persisted in Room (`downloaded_cartoons`) for instant in-app offline playback
 * on both Android TV and Mobile without requiring broad storage permissions.
 */
class DownloadHelper(
    private val context: Context,
    private val downloadedCartoonDao: DownloadedCartoonDao = RetroToonDatabase.getInstance(context).downloadedCartoonDao()
) {
    private val appContext = context.applicationContext

    fun getOfflineDirectory(): File {
        val baseDir = appContext.getExternalFilesDir(Environment.DIRECTORY_MOVIES) ?: appContext.filesDir
        val dir = File(baseDir, "retrotoon_offline")
        if (!dir.exists()) {
            dir.mkdirs()
        }
        return dir
    }

    fun buildTargetFile(cartoonId: String): File {
        val sanitized = cartoonId.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(80)
        val digest = MessageDigest.getInstance("SHA-256").digest(cartoonId.toByteArray(Charsets.UTF_8))
        val shortHash = digest.take(4).joinToString("") { "%02x".format(it) }
        val cleanName = "RetroToon_${sanitized}_${shortHash}.mp4"
        return File(getOfflineDirectory(), cleanName)
    }

    fun downloadCartoon(
        cartoon: CartoonItem,
        streamUrl: String,
        wifiOnly: Boolean = false,
        storageCapMb: Int = 0
    ) {
        if (activeJobs.containsKey(cartoon.id)) {
            downloadScope.launch {
                showToast(appContext.getString(R.string.download_started_toast, cartoon.title))
            }
            return
        }

        if (wifiOnly && !isUnmeteredNetworkConnected(appContext)) {
            downloadScope.launch {
                showToast(appContext.getString(R.string.download_blocked_wifi_only_toast), longDuration = true)
            }
            return
        }

        val targetFile = buildTargetFile(cartoon.id)
        val partFile = File(targetFile.parentFile, "${targetFile.name}.part")
        var registeredJob: Job? = null
        val job = downloadScope.launch(start = CoroutineStart.LAZY) {
            val currentJob = coroutineContext[Job]
            var activeCall: okhttp3.Call? = null
            var cancelHandle: kotlinx.coroutines.DisposableHandle? = null
            try {
                val existing = downloadedCartoonDao.getDownloadById(cartoon.id)
                if (existing != null && existing.hasValidLocalFile()) {
                    showToast(appContext.getString(R.string.download_already_saved_toast, cartoon.title))
                    return@launch
                }

                val capBytes = if (storageCapMb > 0) storageCapMb.toLong() * 1024L * 1024L else 0L
                val initialUsedBytes = if (capBytes > 0L) getCurrentOfflineUsageBytes() else 0L
                if (capBytes > 0L && initialUsedBytes >= capBytes) {
                    showToast(
                        appContext.getString(
                            R.string.download_blocked_storage_cap_toast,
                            formatStorageSize(appContext, capBytes)
                        ),
                        longDuration = true
                    )
                    return@launch
                }

                downloadedCartoonDao.upsertDownload(
                    DownloadedCartoonEntity.fromCartoonItem(
                        item = cartoon,
                        localFilePath = targetFile.absolutePath,
                        sourceUrl = streamUrl,
                        status = DownloadStatus.DOWNLOADING
                    )
                )
                showToast(appContext.getString(R.string.download_started_toast, cartoon.title))

                val request = Request.Builder()
                    .url(streamUrl)
                    .header("User-Agent", "RetroToonTV-Leanback/${BuildConfig.VERSION_NAME} (Android Leanback)")
                    .build()

                val call = client.newCall(request)
                activeCall = call
                cancelHandle = currentJob?.invokeOnCompletion { cause ->
                    if (cause != null) {
                        call.cancel()
                    }
                }

                call.execute().use { response ->
                    if (!response.isSuccessful) {
                        throw IllegalStateException("HTTP ${response.code}")
                    }
                    val body = response.body ?: throw IllegalStateException("Empty body")
                    val totalBytes = body.contentLength().coerceAtLeast(0L)
                    if (capBytes > 0L && totalBytes > 0L && initialUsedBytes + totalBytes > capBytes) {
                        throw StorageCapExceededException(capBytes)
                    }
                    var downloadedBytes = 0L
                    var lastReportedPercent = -1
                    var lastReportTimeMs = 0L

                    body.byteStream().use { input ->
                        FileOutputStream(partFile).use { output ->
                            val buffer = ByteArray(16 * 1024)
                            while (true) {
                                currentCoroutineContext().ensureActive()
                                val read = input.read(buffer)
                                if (read == -1) break
                                downloadedBytes += read
                                if (capBytes > 0L && initialUsedBytes + downloadedBytes > capBytes) {
                                    throw StorageCapExceededException(capBytes)
                                }
                                output.write(buffer, 0, read)

                                val now = System.currentTimeMillis()
                                val percent = if (totalBytes > 0L) {
                                    ((downloadedBytes * 100L) / totalBytes).toInt().coerceIn(0, 99)
                                } else {
                                    ((downloadedBytes / (1024L * 256L)).toInt() % 95).coerceAtLeast(5)
                                }
                                if (percent != lastReportedPercent && (now - lastReportTimeMs >= 300L || percent == 99)) {
                                    lastReportedPercent = percent
                                    lastReportTimeMs = now
                                    downloadedCartoonDao.updateProgress(
                                        id = cartoon.id,
                                        status = DownloadStatus.DOWNLOADING,
                                        progressPercent = percent,
                                        downloadedBytes = downloadedBytes,
                                        totalBytes = totalBytes.coerceAtLeast(downloadedBytes)
                                    )
                                }
                            }
                            output.flush()
                        }
                    }

                    if (downloadedBytes <= 0L || !partFile.exists() || partFile.length() <= 0L) {
                        throw IllegalStateException("Empty download")
                    }

                    if (targetFile.exists()) targetFile.delete()
                    val moved = partFile.renameTo(targetFile)
                    if (!moved) {
                        partFile.copyTo(targetFile, overwrite = true)
                        partFile.delete()
                    }
                    val finalSize = targetFile.length().coerceAtLeast(downloadedBytes)
                    downloadedCartoonDao.markCompleted(
                        id = cartoon.id,
                        localFilePath = targetFile.absolutePath,
                        totalBytes = finalSize,
                        timestamp = System.currentTimeMillis()
                    )
                    showToast(appContext.getString(R.string.download_completed_toast, cartoon.title))
                }
            } catch (ce: CancellationException) {
                withContext(NonCancellable) {
                    if (partFile.exists()) partFile.delete()
                    downloadedCartoonDao.deleteDownload(cartoon.id)
                }
                throw ce
            } catch (sce: StorageCapExceededException) {
                if (partFile.exists()) partFile.delete()
                downloadedCartoonDao.deleteDownload(cartoon.id)
                showToast(
                    appContext.getString(
                        R.string.download_blocked_storage_cap_toast,
                        formatStorageSize(appContext, sce.capBytes)
                    ),
                    longDuration = true
                )
            } catch (e: Exception) {
                if (partFile.exists()) partFile.delete()
                downloadedCartoonDao.markFailed(cartoon.id)
                showToast(
                    appContext.getString(
                        R.string.download_failed_toast,
                        e.localizedMessage ?: e.message.orEmpty()
                    ),
                    longDuration = true
                )
            } finally {
                cancelHandle?.dispose()
                activeCall = null
                if (currentJob != null) {
                    activeJobs.remove(cartoon.id, currentJob)
                } else {
                    activeJobs.remove(cartoon.id)
                }
            }
        }
        registeredJob = job
        val existingJob = activeJobs.putIfAbsent(cartoon.id, registeredJob)
        if (existingJob != null) {
            job.cancel()
            downloadScope.launch {
                showToast(appContext.getString(R.string.download_started_toast, cartoon.title))
            }
        } else {
            job.start()
        }
    }

    fun cancelDownload(cartoonId: String, title: String) {
        val job = activeJobs[cartoonId]
        job?.cancel()
        downloadScope.launch {
            try {
                job?.join()
            } catch (_: Exception) {}
            val existing = downloadedCartoonDao.getDownloadById(cartoonId)
            existing?.localFilePath?.takeIf { it.isNotBlank() }?.let { path ->
                val part = File("$path.part")
                if (part.exists()) part.delete()
            }
            val targetFile = buildTargetFile(cartoonId)
            val partFile = File(targetFile.parentFile, "${targetFile.name}.part")
            if (partFile.exists()) partFile.delete()
            downloadedCartoonDao.deleteDownload(cartoonId)
            showToast(appContext.getString(R.string.download_cancelled_toast, title))
        }
    }

    suspend fun deleteDownload(cartoonId: String, title: String? = null) = withContext(Dispatchers.IO) {
        val job = activeJobs[cartoonId]
        job?.cancel()
        try {
            job?.join()
        } catch (_: Exception) {}
        val existing = downloadedCartoonDao.getDownloadById(cartoonId)
        existing?.localFilePath?.takeIf { it.isNotBlank() }?.let { path ->
            val f = File(path)
            if (f.exists()) f.delete()
            val part = File("$path.part")
            if (part.exists()) part.delete()
        }
        val fallbackFile = buildTargetFile(cartoonId)
        if (fallbackFile.exists()) fallbackFile.delete()
        val fallbackPart = File(fallbackFile.parentFile, "${fallbackFile.name}.part")
        if (fallbackPart.exists()) fallbackPart.delete()
        downloadedCartoonDao.deleteDownload(cartoonId)
        if (!title.isNullOrBlank()) {
            showToast(appContext.getString(R.string.download_deleted_toast, title))
        }
    }

    suspend fun clearAllDownloads() = withContext(Dispatchers.IO) {
        val jobs = activeJobs.values.toList()
        jobs.forEach { it.cancel() }
        jobs.forEach {
            try {
                it.join()
            } catch (_: Exception) {}
        }
        activeJobs.clear()
        try {
            getOfflineDirectory().listFiles()?.forEach { file ->
                try {
                    file.delete()
                } catch (_: Exception) {}
            }
        } catch (_: Exception) {}
        downloadedCartoonDao.clearAllDownloads()
    }

    private suspend fun showToast(message: String, longDuration: Boolean = false) {
        withContext(Dispatchers.Main) {
            try {
                Toast.makeText(
                    appContext,
                    message,
                    if (longDuration) Toast.LENGTH_LONG else Toast.LENGTH_SHORT
                ).show()
            } catch (_: Exception) {}
        }
    }

    fun getCurrentOfflineUsageBytes(): Long {
        return try {
            getOfflineDirectory().listFiles()?.sumOf { file ->
                if (file.isFile) file.length().coerceAtLeast(0L) else 0L
            } ?: 0L
        } catch (_: Exception) {
            0L
        }
    }

    private class StorageCapExceededException(val capBytes: Long) : RuntimeException("Storage cap exceeded")

    companion object {
        private val activeJobs = ConcurrentHashMap<String, Job>()

        private val downloadScope: CoroutineScope by lazy {
            CoroutineScope(SupervisorJob() + Dispatchers.IO)
        }

        private val client: OkHttpClient by lazy {
            OkHttpClient.Builder()
                .connectTimeout(25, TimeUnit.SECONDS)
                .readTimeout(60, TimeUnit.SECONDS)
                .followRedirects(true)
                .followSslRedirects(true)
                .build()
        }

        /**
         * Cleans up orphaned DOWNLOADING rows and stray `.part` files left behind after a process kill/crash.
         */
        suspend fun reconcileOrphanedDownloads(
            context: Context,
            dao: DownloadedCartoonDao = RetroToonDatabase.getInstance(context).downloadedCartoonDao()
        ) = withContext(Dispatchers.IO) {
            try {
                val all = dao.getAllDownloadsOnce()
                val activePaths = mutableSetOf<String>()
                for (record in all) {
                    if (record.status == DownloadStatus.DOWNLOADING) {
                        val isRunning = activeJobs[record.id]?.isActive == true
                        if (isRunning) {
                            if (record.localFilePath.isNotBlank()) {
                                activePaths.add("${record.localFilePath}.part")
                            }
                        } else {
                            dao.markFailed(record.id)
                        }
                    }
                }
                val baseDir = context.applicationContext.getExternalFilesDir(Environment.DIRECTORY_MOVIES)
                    ?: context.applicationContext.filesDir
                val offlineDir = File(baseDir, "retrotoon_offline")
                offlineDir.listFiles()?.forEach { file ->
                    if (file.isFile && file.name.endsWith(".part") && !activePaths.contains(file.absolutePath)) {
                        try {
                            file.delete()
                        } catch (_: Exception) {}
                    }
                }
            } catch (_: Exception) {}
        }

        /**
         * Returns true when the active connection is unmetered (e.g., non-metered Wi-Fi or Ethernet).
         * Returns false when on metered cellular/hotspot connections or when connectivity cannot be verified.
         */
        fun isUnmeteredNetworkConnected(context: Context): Boolean {
            return try {
                val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                    ?: return false
                val activeNetwork = cm.activeNetwork ?: return false
                val caps = cm.getNetworkCapabilities(activeNetwork) ?: return false
                caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED) &&
                    !cm.isActiveNetworkMetered
            } catch (_: Exception) {
                false
            }
        }

        fun isStorageCapReached(usedBytes: Long, capMb: Int): Boolean {
            if (capMb <= 0) return false
            return usedBytes >= capMb.toLong() * 1024L * 1024L
        }

        fun formatStorageSize(context: Context, bytes: Long): String {
            val safeBytes = bytes.coerceAtLeast(0L)
            return if (safeBytes >= 1024L * 1024L) {
                val mb = safeBytes.toDouble() / (1024.0 * 1024.0)
                context.getString(R.string.storage_mb_format, mb)
            } else {
                val kb = if (safeBytes == 0L) 0L else (safeBytes / 1024L).coerceAtLeast(1L)
                context.getString(R.string.storage_kb_format, kb)
            }
        }
    }
}
