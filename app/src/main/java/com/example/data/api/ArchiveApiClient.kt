package com.example.data.api

import android.content.Context
import android.util.Log
import com.example.BuildConfig
import com.example.R
import com.example.data.model.CartoonItem
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import okhttp3.Call
import okhttp3.Callback
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.URLEncoder
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class ArchiveApiClient(private val context: Context? = null) {

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()

    private fun extractJsonText(raw: Any?, joiner: String = ", "): String? {
        if (raw == null || raw === JSONObject.NULL) return null
        return when (raw) {
            is JSONArray -> {
                val parts = mutableListOf<String>()
                for (i in 0 until raw.length()) {
                    val v = raw.optString(i, "").trim()
                    if (v.isNotEmpty() && !v.equals("null", ignoreCase = true)) {
                        parts.add(v)
                    }
                }
                parts.joinToString(joiner).ifBlank { null }
            }
            else -> raw.toString().trim().takeIf { it.isNotEmpty() && !it.equals("null", ignoreCase = true) }
        }
    }

    private fun extractCleanYear(raw: Any?): String {
        val fallbackYear = context?.getString(R.string.fallback_year_era) ?: "1940s"
        val text = extractJsonText(raw, " ") ?: return fallbackYear
        val match = Regex("\\b(19\\d{2}|20\\d{2})\\b").find(text)
        return match?.value ?: text.filter { it.isDigit() }.take(4).ifBlank { fallbackYear }
    }

    private suspend fun OkHttpClient.executeCancellable(request: Request): Response =
        suspendCancellableCoroutine { cont ->
            val call = newCall(request)
            cont.invokeOnCancellation { call.cancel() }
            call.enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {
                    if (cont.isActive) cont.resumeWithException(e)
                }

                override fun onResponse(call: Call, response: Response) {
                    if (cont.isActive) {
                        cont.resume(response)
                    } else {
                        response.close()
                    }
                }
            })
        }

    suspend fun searchCartoons(
        query: String,
        rows: Int = 30,
        categoryLabel: String = "",
        page: Int = 1
    ): List<CartoonItem> = withContext(Dispatchers.IO) {
        val results = mutableListOf<CartoonItem>()
        try {
            val safePage = page.coerceAtLeast(1)
            val encodedQuery = URLEncoder.encode(query, "UTF-8")
            val url = "https://archive.org/advancedsearch.php?q=$encodedQuery" +
                "&fl[]=identifier,title,description,year,creator,downloads,runtime,mediatype" +
                "&sort[]=downloads+desc&rows=$rows&page=$safePage&output=json"

            val request = Request.Builder()
                .url(url)
                .header("User-Agent", "RetroToonTV-Leanback/${BuildConfig.VERSION_NAME} (Android Leanback)")
                .build()

            client.executeCancellable(request).use { response ->
                if (!response.isSuccessful) {
                    Log.w(TAG, "Search request failed with HTTP ${response.code}")
                    return@withContext emptyList()
                }

                val bodyString = response.body?.string() ?: return@withContext emptyList()
                val jsonRoot = JSONObject(bodyString)
                val respObj = jsonRoot.optJSONObject("response") ?: return@withContext emptyList()
                val docsArray = respObj.optJSONArray("docs") ?: return@withContext emptyList()

                val fallbackCreator = context?.getString(R.string.fallback_creator_classic_animation) ?: ""
                val fallbackDesc = context?.getString(R.string.fallback_desc_vintage_classic) ?: ""
                val fallbackRuntime = context?.getString(R.string.fallback_runtime_short) ?: "8m"

                for (i in 0 until docsArray.length()) {
                    val docObj = docsArray.optJSONObject(i) ?: continue
                    val identifier = docObj.optString("identifier", "")
                    if (identifier.isBlank()) continue

                    val rawTitle = extractJsonText(docObj.opt("title"), " ") ?: identifier.replace("_", " ")
                    val cleanTitle = rawTitle.replace(Regex("(?i)\\.mp4$"), "").trim()
                    if (cleanTitle.isBlank()) continue
                    val yearStr = extractCleanYear(docObj.opt("year"))
                    val creatorStr = extractJsonText(docObj.opt("creator"), ", ") ?: fallbackCreator
                    val descStr = extractJsonText(docObj.opt("description"), " ")
                        ?.replace(Regex("<[^>]*>"), " ")
                        ?.replace(Regex("\\s+"), " ")
                        ?.trim()
                        ?: fallbackDesc
                    val downloadsCount = docObj.optLong("downloads", 0L)
                    val runtimeStr = extractJsonText(docObj.opt("runtime"), " ") ?: fallbackRuntime

                    results.add(
                        CartoonItem(
                            id = identifier,
                            title = cleanTitle,
                            year = yearStr,
                            category = categoryLabel,
                            creator = creatorStr,
                            description = descStr,
                            runtime = runtimeStr,
                            downloads = downloadsCount,
                            thumbnailUrl = "https://archive.org/services/img/$identifier",
                            collectionTag = query
                        )
                    )
                }
            }
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            Log.e(TAG, "Error executing search: ${e.message}", e)
        }
        return@withContext results
    }

    private val subtitleCache = ConcurrentHashMap<String, String>()

    fun getCachedSubtitleUrl(identifier: String): String? = subtitleCache[identifier]

    suspend fun resolveMp4Files(identifier: String): List<String> = withContext(Dispatchers.IO) {
        try {
            val url = "https://archive.org/metadata/$identifier/files"
            val request = Request.Builder()
                .url(url)
                .header("User-Agent", "RetroToonTV-Leanback/${BuildConfig.VERSION_NAME} (Android Leanback)")
                .build()

            client.executeCancellable(request).use { response ->
                if (!response.isSuccessful) return@withContext emptyList()
                val body = response.body?.string() ?: return@withContext emptyList()
                val root = JSONObject(body)
                val filesArr = root.optJSONArray("result") ?: return@withContext emptyList()

                val mp4List = mutableListOf<String>()
                val fallbackVideoList = mutableListOf<String>()
                for (i in 0 until filesArr.length()) {
                    val fileObj = filesArr.optJSONObject(i) ?: continue
                    val name = fileObj.optString("name", "")
                    if (name.endsWith(".mp4", ignoreCase = true) || name.endsWith(".m4v", ignoreCase = true)) {
                        mp4List.add(name)
                    } else if (name.endsWith(".ogv", ignoreCase = true) || name.endsWith(".mkv", ignoreCase = true)) {
                        fallbackVideoList.add(name)
                    } else if (name.endsWith(".vtt", ignoreCase = true) || name.endsWith(".srt", ignoreCase = true)) {
                        if (!subtitleCache.containsKey(identifier)) {
                            val encodedSub = URLEncoder.encode(name, "UTF-8")
                                .replace("+", "%20")
                                .replace("%2F", "/")
                            subtitleCache[identifier] = "https://archive.org/download/$identifier/$encodedSub"
                        }
                    }
                }

                val combined = mp4List + fallbackVideoList
                if (combined.isEmpty()) return@withContext emptyList()

                return@withContext combined.sortedWith(
                    compareByDescending<String> { it.endsWith(".mp4", ignoreCase = true) || it.endsWith(".m4v", ignoreCase = true) }
                        .thenByDescending { !it.contains("silent", ignoreCase = true) }
                        .thenByDescending { it.contains("512kb", ignoreCase = true) }
                        .thenByDescending { !it.contains("ia.mp4", ignoreCase = true) }
                )
            }
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            Log.e(TAG, "Failed to resolve files for $identifier: ${e.message}")
            return@withContext emptyList()
        }
    }

    suspend fun resolveBestMp4File(identifier: String): String? {
        return resolveMp4Files(identifier).firstOrNull()
    }

    companion object {
        private const val TAG = "ArchiveApiClient"
    }
}
