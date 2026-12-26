package com.example.data.ai

import android.content.Context
import com.example.R
import com.example.data.model.CartoonItem
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import okhttp3.Call
import okhttp3.Callback
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

data class DidYouKnowFact(
    val categoryBadge: String,
    val factText: String,
    val isCloudAiGenerated: Boolean = false
)

/**
 * Generates short localized historical context summaries ("Did You Know?" cards)
 * for classic cartoons during video playback, using BYOK Gemini API when configured
 * or localized on-device archival trivia at $0 developer cost.
 */
object CartoonTriviaAiService {

    private val factCache = ConcurrentHashMap<String, List<DidYouKnowFact>>()

    private val httpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(25, TimeUnit.SECONDS)
            .build()
    }

    suspend fun getDidYouKnowFacts(
        context: Context,
        cartoon: CartoonItem
    ): List<DidYouKnowFact> = withContext(Dispatchers.IO) {
        val rawKey = ArchivalHistorianHelper.getUserApiKey(context).trim()
        val userKey = rawKey.takeIf { it.isNotEmpty() && it.none { ch -> ch.isWhitespace() || ch.isISOControl() } }.orEmpty()
        val localeTag = Locale.getDefault().toLanguageTag()
        val cacheKey = "${cartoon.id}_${localeTag}_${userKey.hashCode()}"
        factCache[cacheKey]?.let { cached ->
            if (cached.isNotEmpty()) return@withContext cached
        }

        if (userKey.isNotBlank()) {
            val geminiFacts = fetchFactsFromGeminiApi(context, userKey, cartoon)
            if (geminiFacts.isNotEmpty()) {
                factCache[cacheKey] = geminiFacts
                return@withContext geminiFacts
            }
        }

        val curatedFacts = buildCuratedHistoricalFacts(context, cartoon)
        if (userKey.isBlank()) {
            factCache[cacheKey] = curatedFacts
        }
        curatedFacts
    }

    private suspend fun fetchFactsFromGeminiApi(
        context: Context,
        apiKey: String,
        cartoon: CartoonItem
    ): List<DidYouKnowFact> {
        return try {
            val targetLanguage = Locale.getDefault().displayLanguage.ifBlank { "English" }
            val defaultBadge = context.getString(R.string.trivia_badge_default)
            val prompt = """
                Generate 3 short, fascinating "Did You Know?" historical context facts about this classic public domain film:
                Title: ${cartoon.title}
                Year: ${cartoon.year}
                Studio/Creator: ${cartoon.creator}
                Synopsis: ${cartoon.description}
                
                Return a JSON array of objects where each object has:
                - "categoryBadge": short uppercase label (e.g., "STUDIO HISTORY", "ANIMATION TECH", "CULTURAL IMPACT")
                - "factText": 1 to 2 concise sentences (max 180 characters) suitable for an on-screen "Did You Know?" overlay card during video playback.
                Write both categoryBadge and factText in $targetLanguage.
            """.trimIndent()

            val payload = JSONObject().apply {
                put(
                    "contents",
                    JSONArray().put(
                        JSONObject().put(
                            "parts",
                            JSONArray().put(JSONObject().put("text", prompt))
                        )
                    )
                )
                put(
                    "generationConfig",
                    JSONObject().apply {
                        put("responseMimeType", "application/json")
                        put("temperature", 0.4)
                    }
                )
            }

            val request = Request.Builder()
                .url("https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent")
                .header("x-goog-api-key", apiKey)
                .post(payload.toString().toRequestBody("application/json; charset=utf-8".toMediaType()))
                .build()

            val response = suspendCancellableCoroutine<Response> { cont ->
                val call = httpClient.newCall(request)
                cont.invokeOnCancellation { call.cancel() }
                call.enqueue(object : Callback {
                    override fun onFailure(call: Call, e: IOException) {
                        if (cont.isActive) cont.resumeWithException(e)
                    }

                    override fun onResponse(call: Call, response: Response) {
                        if (cont.isActive) cont.resume(response) else response.close()
                    }
                })
            }

            response.use { res ->
                val bodyStr = res.body?.string().orEmpty()
                if (!res.isSuccessful || bodyStr.isBlank()) return emptyList()

                val root = JSONObject(bodyStr)
                val parts = root.optJSONArray("candidates")
                    ?.optJSONObject(0)
                    ?.optJSONObject("content")
                    ?.optJSONArray("parts")
                val rawJoined = buildString {
                    if (parts != null) {
                        for (i in 0 until parts.length()) {
                            val part = parts.optJSONObject(i) ?: continue
                            if (part.optBoolean("thought", false)) continue
                            val t = part.optString("text", "")
                            if (t.isNotBlank()) append(t)
                        }
                    }
                }.trim()
                val rawJsonText = rawJoined
                    .removePrefix("```json")
                    .removePrefix("```")
                    .removeSuffix("```")
                    .trim()

                if (rawJsonText.isBlank()) return emptyList()

                val array = if (rawJsonText.startsWith("[")) {
                    JSONArray(rawJsonText)
                } else {
                    val obj = JSONObject(rawJsonText)
                    obj.optJSONArray("facts") ?: obj.optJSONArray("items") ?: JSONArray()
                }
                val list = mutableListOf<DidYouKnowFact>()
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    val badge = obj.optString("categoryBadge", defaultBadge).trim().ifBlank { defaultBadge }
                    val text = obj.optString("factText", "").trim()
                    if (text.isNotBlank()) {
                        list.add(
                            DidYouKnowFact(
                                categoryBadge = badge,
                                factText = text,
                                isCloudAiGenerated = true
                            )
                        )
                    }
                }
                list
            }
        } catch (ce: CancellationException) {
            throw ce
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun buildCuratedHistoricalFacts(context: Context, cartoon: CartoonItem): List<DidYouKnowFact> {
        val note = ArchivalHistorianHelper.buildArchivalNote(context, cartoon)
        val titleLower = cartoon.title.lowercase()
        val yearNum = cartoon.year.filter { it.isDigit() }.toIntOrNull() ?: 1940
        val displayYear = cartoon.year.ifBlank { context.getString(R.string.fallback_year_era) }
        val displayCreator = cartoon.creator.ifBlank { context.getString(R.string.fallback_creator_classic_animation) }

        val triviaExtra = when {
            titleLower.contains("superman") -> context.getString(R.string.trivia_superman)
            titleLower.contains("popeye") -> context.getString(R.string.trivia_popeye)
            titleLower.contains("betty boop") -> context.getString(R.string.trivia_betty)
            titleLower.contains("kitties") -> context.getString(R.string.trivia_kitties)
            titleLower.contains("hare") || titleLower.contains("wabbit") || titleLower.contains("daffy") ->
                context.getString(R.string.trivia_looney)
            titleLower.contains("casper") -> context.getString(R.string.trivia_casper)
            titleLower.contains("herman") || titleLower.contains("katnip") -> context.getString(R.string.trivia_herman)
            titleLower.contains("stone age") || titleLower.contains("granite") -> context.getString(R.string.trivia_stone_age)
            titleLower.contains("bleep") -> context.getString(R.string.trivia_bleep)
            titleLower.contains("woody") -> context.getString(R.string.trivia_woody)
            titleLower.contains("felix") -> context.getString(R.string.trivia_felix)
            titleLower.contains("keaton") -> context.getString(R.string.trivia_keaton)
            yearNum < 1935 -> context.getString(R.string.trivia_pre1935)
            else -> context.getString(R.string.trivia_default, cartoon.title, displayYear)
        }

        return listOf(
            DidYouKnowFact(
                categoryBadge = context.getString(R.string.trivia_badge_studio, displayYear),
                factText = note.studioTechnique,
                isCloudAiGenerated = false
            ),
            DidYouKnowFact(
                categoryBadge = context.getString(R.string.trivia_badge_context, displayCreator.uppercase(Locale.getDefault())),
                factText = note.historicalContext,
                isCloudAiGenerated = false
            ),
            DidYouKnowFact(
                categoryBadge = context.getString(R.string.trivia_badge_behind_reel),
                factText = triviaExtra,
                isCloudAiGenerated = false
            )
        )
    }
}
