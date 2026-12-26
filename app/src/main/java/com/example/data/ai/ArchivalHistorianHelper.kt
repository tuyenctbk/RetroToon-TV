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
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

data class ArchivalNote(
    val headline: String,
    val studioTechnique: String,
    val historicalContext: String,
    val preservationFact: String,
    val spokenSummary: String
)

/**
 * Smart Zero-Cost + Optional BYOK ("Bring Your Own Key") AI Film Historian & Mood Curator.
 * All local notes and Q&A templates resolve from Android string resources across all supported locales.
 */
object ArchivalHistorianHelper {

    private const val PREFS_NAME = "retrotoon_byok_ai_prefs"
    private const val KEY_USER_GEMINI_API_KEY = "user_personal_gemini_api_key"

    private val httpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(35, TimeUnit.SECONDS)
            .build()
    }

    fun getUserApiKey(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_USER_GEMINI_API_KEY, "")?.trim().orEmpty()
    }

    fun setUserApiKey(context: Context, apiKey: String) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_USER_GEMINI_API_KEY, apiKey.trim()).apply()
    }

    fun hasUserApiKey(context: Context): Boolean = getUserApiKey(context).isNotBlank()

    fun buildArchivalNote(context: Context, cartoon: CartoonItem): ArchivalNote {
        val titleLower = cartoon.title.lowercase()
        val creatorLower = cartoon.creator.lowercase()
        val yearNum = cartoon.year.filter { it.isDigit() }.toIntOrNull() ?: 1940
        val displayYear = cartoon.year.ifBlank { context.getString(R.string.fallback_year_era) }
        val displayCreator = cartoon.creator.ifBlank { context.getString(R.string.fallback_creator_classic_animation) }
        val displayRuntime = cartoon.runtime.ifBlank { context.getString(R.string.fallback_runtime_short) }

        val studioTechniqueRes = when {
            titleLower.contains("superman") || (creatorLower.contains("fleischer") && yearNum in 1941..1943) ->
                R.string.historian_tech_superman
            titleLower.contains("popeye") && yearNum <= 1942 ->
                R.string.historian_tech_popeye_early
            titleLower.contains("popeye") ->
                R.string.historian_tech_popeye_famous
            titleLower.contains("betty boop") || titleLower.contains("bimbo") || titleLower.contains("koko") ->
                R.string.historian_tech_betty
            titleLower.contains("stone age") || titleLower.contains("granite hotel") ->
                R.string.historian_tech_stone_age
            titleLower.contains("bleep") || creatorLower.contains("soundac") ->
                R.string.historian_tech_bleep
            titleLower.contains("casper") || titleLower.contains("herman") || titleLower.contains("katnip") ->
                R.string.historian_tech_casper
            titleLower.contains("kitties") || titleLower.contains("hare") || titleLower.contains("wabbit") || titleLower.contains("daffy") || creatorLower.contains("schlesinger") ->
                R.string.historian_tech_schlesinger
            titleLower.contains("woody") || creatorLower.contains("lantz") ->
                R.string.historian_tech_woody
            titleLower.contains("felix") ->
                R.string.historian_tech_felix
            titleLower.contains("keaton") || titleLower.contains("stooges") || creatorLower.contains("keaton") ->
                R.string.historian_tech_keaton
            else ->
                R.string.historian_tech_default
        }
        val studioTechnique = context.getString(studioTechniqueRes)

        val historicalContextRes = when {
            yearNum < 1930 -> R.string.historian_era_pre1930
            yearNum in 1930..1939 -> R.string.historian_era_1930s
            yearNum in 1940..1945 -> R.string.historian_era_1940s
            else -> R.string.historian_era_postwar
        }
        val historicalContext = context.getString(historicalContextRes, displayYear)

        val preservationFact = context.getString(R.string.historian_preservation_fact, displayRuntime)
        val headline = context.getString(R.string.historian_headline, displayYear, displayCreator)
        val spokenSummary = context.getString(
            R.string.historian_spoken_summary,
            cartoon.title,
            displayYear,
            displayCreator,
            studioTechnique,
            historicalContext
        )

        return ArchivalNote(
            headline = headline,
            studioTechnique = studioTechnique,
            historicalContext = historicalContext,
            preservationFact = preservationFact,
            spokenSummary = spokenSummary
        )
    }

    suspend fun askHistorian(
        context: Context,
        cartoon: CartoonItem,
        question: String,
        topicKey: String? = null
    ): Result<String> = withContext(Dispatchers.IO) {
        val note = buildArchivalNote(context, cartoon)
        val rawUserKey = getUserApiKey(context).trim()
        val userKey = rawUserKey.takeIf { it.isNotEmpty() && it.none { ch -> ch.isWhitespace() || ch.isISOControl() } }.orEmpty()

        if (userKey.isNotBlank()) {
            try {
                val targetLanguage = Locale.getDefault().displayLanguage.ifBlank { "English" }
                val prompt = """
                    You are the RetroToon TV Archival Film Historian specializing in 1920s-1950s public domain animation and classic cinema.
                    Short Title: ${cartoon.title} (${cartoon.year})
                    Studio/Creator: ${cartoon.creator}
                    Synopsis: ${cartoon.description}
                    Archival Notes: ${note.studioTechnique} ${note.historicalContext}
                    
                    User Question: $question
                    Answer concisely in 2 to 4 engaging sentences suitable for a classic movie theater program.
                    Respond in $targetLanguage.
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
                }

                val request = Request.Builder()
                    .url("https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent")
                    .header("x-goog-api-key", userKey)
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
                    if (res.isSuccessful && bodyStr.isNotBlank()) {
                        val json = JSONObject(bodyStr)
                        val parts = json.optJSONArray("candidates")
                            ?.optJSONObject(0)
                            ?.optJSONObject("content")
                            ?.optJSONArray("parts")
                        val replyText = buildString {
                            if (parts != null) {
                                for (i in 0 until parts.length()) {
                                    val part = parts.optJSONObject(i) ?: continue
                                    if (part.optBoolean("thought", false)) continue
                                    val t = part.optString("text", "")
                                    if (t.isNotBlank()) {
                                        if (isNotEmpty()) append("\n")
                                        append(t.trim())
                                    }
                                }
                            }
                        }.trim()
                        if (replyText.isNotBlank()) {
                            return@withContext Result.success(replyText)
                        }
                    } else {
                        val fallbackNote = context.getString(R.string.historian_byok_fallback_note, res.code)
                        return@withContext Result.success(
                            answerLocally(context, cartoon, note, question, topicKey) + "\n\n" + fallbackNote
                        )
                    }
                }
            } catch (ce: CancellationException) {
                throw ce
            } catch (_: Exception) {
                return@withContext Result.success(
                    answerLocally(context, cartoon, note, question, topicKey)
                )
            }
        }

        Result.success(answerLocally(context, cartoon, note, question, topicKey))
    }

    private fun answerLocally(
        context: Context,
        cartoon: CartoonItem,
        note: ArchivalNote,
        question: String,
        topicKey: String? = null
    ): String {
        val q = question.lowercase()
        val displayYear = cartoon.year.ifBlank { context.getString(R.string.fallback_year_era) }
        val displayCreator = cartoon.creator.ifBlank { context.getString(R.string.fallback_creator_classic_animation) }
        return when {
            topicKey == "technique" || q.contains("how") || q.contains("animat") || q.contains("tech") || q.contains("style") || q.contains("3d") ->
                context.getString(R.string.historian_qa_technique, note.studioTechnique)
            topicKey == "music" || q.contains("music") || q.contains("sound") || q.contains("voice") || q.contains("audio") ->
                context.getString(R.string.historian_qa_music, cartoon.title, displayYear, displayCreator)
            topicKey == "public_domain" || q.contains("public domain") || q.contains("legal") || q.contains("copyright") || q.contains("archive") ->
                context.getString(R.string.historian_qa_public_domain, cartoon.title, displayYear)
            else ->
                context.getString(
                    R.string.historian_qa_general,
                    cartoon.title,
                    displayYear,
                    displayCreator,
                    cartoon.description,
                    note.historicalContext,
                    note.studioTechnique
                )
        }
    }

    fun extractSearchKeywordsFromVoice(spokenText: String): String {
        val raw = spokenText.trim()
        if (raw.isEmpty()) return ""
        val lower = raw.lowercase()
        return when {
            lower.contains("superman") -> "Superman"
            lower.contains("popeye") -> "Popeye"
            lower.contains("betty") || lower.contains("boop") -> "Betty Boop"
            lower.contains("felix") -> "Felix the Cat"
            lower.contains("keaton") || lower.contains("buster") -> "Buster Keaton"
            lower.contains("casper") -> "Casper"
            lower.contains("herman") || lower.contains("katnip") -> "Herman and Katnip"
            lower.contains("stone age") || lower.contains("granite") -> "Stone Age"
            lower.contains("bleep") || lower.contains("space") -> "Colonel Bleep"
            lower.contains("looney") || lower.contains("daffy") || lower.contains("hare") || lower.contains("wabbit") -> "Looney Tunes"
            lower.contains("woody") -> "Woody Woodpecker"
            lower.contains("audrey") -> "Little Audrey"
            lower.contains("stooges") -> "Three Stooges"
            else -> raw
                .replace(Regex("(?i)\\b(play|show|me|find|search|for|some|watch|cartoons|cartoon|shorts|short|please)\\b"), " ")
                .replace(Regex("\\s+"), " ")
                .trim()
                .ifEmpty { raw }
        }
    }
}
