package com.example.data.settings

import android.content.Context
import android.content.SharedPreferences
import com.example.R
import com.example.ui.AspectMode
import com.example.ui.FilmEffect
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Bedtime Sleep Timer modes for Android TV living-room and family viewing.
 */
enum class SleepTimerMode(val durationMinutes: Int, val labelRes: Int) {
    OFF(0, R.string.sleep_timer_off),
    END_OF_SHORT(-1, R.string.sleep_timer_end_of_short),
    MIN_15(15, R.string.sleep_timer_minutes),
    MIN_30(30, R.string.sleep_timer_minutes),
    MIN_45(45, R.string.sleep_timer_minutes),
    MIN_60(60, R.string.sleep_timer_minutes);

    fun formatLabel(context: Context): String {
        return if (durationMinutes > 0) {
            context.getString(labelRes, durationMinutes)
        } else {
            context.getString(labelRes)
        }
    }
}

/**
 * Daily watch-time limits available in Kids Safe Mode.
 */
enum class DailyWatchLimitOption(val minutes: Int, val labelRes: Int) {
    UNLIMITED(0, R.string.kids_limit_unlimited),
    MIN_30(30, R.string.kids_limit_minutes),
    MIN_60(60, R.string.kids_limit_minutes),
    MIN_90(90, R.string.kids_limit_minutes),
    MIN_120(120, R.string.kids_limit_minutes);

    fun formatLabel(context: Context): String {
        return if (minutes > 0) {
            context.getString(labelRes, minutes)
        } else {
            context.getString(labelRes)
        }
    }

    companion object {
        fun fromMinutes(minutes: Int): DailyWatchLimitOption =
            entries.firstOrNull { it.minutes == minutes } ?: UNLIMITED
    }
}

data class KidsSafeSettings(
    val isEnabled: Boolean = false,
    val hasPinSet: Boolean = false,
    val dailyLimitMinutes: Int = 0,
    val dailyWatchedMs: Long = 0L,
    val bonusMinutesGranted: Int = 0
) {
    val effectiveLimitMs: Long
        get() = if (dailyLimitMinutes <= 0) 0L else (dailyLimitMinutes + bonusMinutesGranted) * 60_000L

    val remainingMs: Long
        get() = if (effectiveLimitMs <= 0L) Long.MAX_VALUE else (effectiveLimitMs - dailyWatchedMs).coerceAtLeast(0L)

    val isDailyLimitReached: Boolean
        get() = isEnabled && effectiveLimitMs > 0L && dailyWatchedMs >= effectiveLimitMs

    val watchedMinutesToday: Int
        get() = (dailyWatchedMs / 60_000L).toInt()
}

/**
 * Playback speed presets for living-room VOD playback.
 */
enum class PlaybackSpeedOption(val speed: Float, val labelRes: Int) {
    SPEED_075(0.75f, R.string.playback_speed_075),
    SPEED_100(1.0f, R.string.playback_speed_100),
    SPEED_125(1.25f, R.string.playback_speed_125),
    SPEED_150(1.5f, R.string.playback_speed_150),
    SPEED_200(2.0f, R.string.playback_speed_200);

    companion object {
        fun fromSpeed(speed: Float): PlaybackSpeedOption =
            entries.minByOrNull { kotlin.math.abs(it.speed - speed) } ?: SPEED_100
    }
}

/**
 * Subtitle text size presets applied to Media3 PlayerView.
 */
enum class SubtitleSizeOption(val fractionalSize: Float, val labelRes: Int) {
    SMALL(0.042f, R.string.subtitle_size_small),
    NORMAL(0.0533f, R.string.subtitle_size_normal),
    LARGE(0.070f, R.string.subtitle_size_large)
}

/**
 * Subtitle appearance presets applied to Media3 CaptionStyleCompat.
 */
enum class SubtitleStyleOption(val labelRes: Int) {
    CLASSIC_YELLOW(R.string.subtitle_style_yellow),
    CRISP_WHITE(R.string.subtitle_style_white),
    HIGH_CONTRAST(R.string.subtitle_style_contrast)
}

/**
 * Storage cap presets for Offline Downloads library.
 */
enum class DownloadStorageCapOption(val megabytes: Int, val labelRes: Int) {
    UNLIMITED(0, R.string.download_cap_unlimited),
    MB_500(500, R.string.download_cap_mb),
    MB_1000(1000, R.string.download_cap_gb),
    MB_2000(2000, R.string.download_cap_gb),
    MB_5000(5000, R.string.download_cap_gb);

    val capBytes: Long
        get() = if (megabytes <= 0) 0L else megabytes.toLong() * 1024L * 1024L

    fun formatLabel(context: Context): String = when {
        megabytes <= 0 -> context.getString(labelRes)
        megabytes >= 1000 -> context.getString(labelRes, megabytes / 1000)
        else -> context.getString(labelRes, megabytes)
    }

    companion object {
        fun fromMegabytes(mb: Int): DownloadStorageCapOption =
            entries.firstOrNull { it.megabytes == mb } ?: UNLIMITED
    }
}

/**
 * Sorting options for Archive search results.
 */
enum class SearchSortOption(val labelRes: Int) {
    RELEVANCE(R.string.search_sort_relevance),
    POPULAR(R.string.search_sort_popular),
    OLDEST(R.string.search_sort_oldest),
    NEWEST(R.string.search_sort_newest)
}

data class UserPlaybackPreferences(
    val defaultFilmEffect: FilmEffect = FilmEffect.CLEAN,
    val defaultAspectMode: AspectMode = AspectMode.ORIGINAL,
    val autoPlayMarathon: Boolean = true,
    val defaultCaptionsEnabled: Boolean = true,
    val playbackSpeed: PlaybackSpeedOption = PlaybackSpeedOption.SPEED_100,
    val subtitleSize: SubtitleSizeOption = SubtitleSizeOption.NORMAL,
    val subtitleStyle: SubtitleStyleOption = SubtitleStyleOption.CLASSIC_YELLOW,
    val hasSeenWelcomeGuide: Boolean = false,
    val wifiOnlyDownloads: Boolean = false,
    val downloadStorageCapMb: Int = 0
)

/**
 * Persists lightweight device-local living-room and Kids Safe Mode preferences in SharedPreferences.
 */
class UserPreferencesManager(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadPreferences(): UserPlaybackPreferences {
        val effectName = prefs.getString(KEY_FILM_EFFECT, FilmEffect.CLEAN.name)
        val aspectName = prefs.getString(KEY_ASPECT_MODE, AspectMode.ORIGINAL.name)
        val filmEffect = FilmEffect.entries.firstOrNull { it.name == effectName } ?: FilmEffect.CLEAN
        val aspectMode = AspectMode.entries.firstOrNull { it.name == aspectName } ?: AspectMode.ORIGINAL
        val autoPlay = prefs.getBoolean(KEY_AUTOPLAY_MARATHON, true)
        val captions = prefs.getBoolean(KEY_CAPTIONS_DEFAULT, true)
        val speedName = prefs.getString(KEY_PLAYBACK_SPEED, PlaybackSpeedOption.SPEED_100.name)
        val subSizeName = prefs.getString(KEY_SUBTITLE_SIZE, SubtitleSizeOption.NORMAL.name)
        val subStyleName = prefs.getString(KEY_SUBTITLE_STYLE, SubtitleStyleOption.CLASSIC_YELLOW.name)
        val playbackSpeed = PlaybackSpeedOption.entries.firstOrNull { it.name == speedName } ?: PlaybackSpeedOption.SPEED_100
        val subtitleSize = SubtitleSizeOption.entries.firstOrNull { it.name == subSizeName } ?: SubtitleSizeOption.NORMAL
        val subtitleStyle = SubtitleStyleOption.entries.firstOrNull { it.name == subStyleName } ?: SubtitleStyleOption.CLASSIC_YELLOW
        val hasSeenWelcome = prefs.getBoolean(KEY_WELCOME_GUIDE_SEEN, false)
        val wifiOnly = prefs.getBoolean(KEY_WIFI_ONLY_DOWNLOADS, false)
        val storageCapMb = prefs.getInt(KEY_DOWNLOAD_STORAGE_CAP_MB, 0)
        return UserPlaybackPreferences(
            defaultFilmEffect = filmEffect,
            defaultAspectMode = aspectMode,
            autoPlayMarathon = autoPlay,
            defaultCaptionsEnabled = captions,
            playbackSpeed = playbackSpeed,
            subtitleSize = subtitleSize,
            subtitleStyle = subtitleStyle,
            hasSeenWelcomeGuide = hasSeenWelcome,
            wifiOnlyDownloads = wifiOnly,
            downloadStorageCapMb = storageCapMb
        )
    }

    fun setDefaultFilmEffect(effect: FilmEffect) {
        prefs.edit().putString(KEY_FILM_EFFECT, effect.name).apply()
    }

    fun setDefaultAspectMode(mode: AspectMode) {
        prefs.edit().putString(KEY_ASPECT_MODE, mode.name).apply()
    }

    fun setAutoPlayMarathon(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_AUTOPLAY_MARATHON, enabled).apply()
    }

    fun setDefaultCaptionsEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_CAPTIONS_DEFAULT, enabled).apply()
    }

    fun setPlaybackSpeed(speed: PlaybackSpeedOption) {
        prefs.edit().putString(KEY_PLAYBACK_SPEED, speed.name).apply()
    }

    fun setSubtitleSize(size: SubtitleSizeOption) {
        prefs.edit().putString(KEY_SUBTITLE_SIZE, size.name).apply()
    }

    fun setSubtitleStyle(style: SubtitleStyleOption) {
        prefs.edit().putString(KEY_SUBTITLE_STYLE, style.name).apply()
    }

    fun setHasSeenWelcomeGuide(seen: Boolean) {
        prefs.edit().putBoolean(KEY_WELCOME_GUIDE_SEEN, seen).apply()
    }

    fun setWifiOnlyDownloads(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_WIFI_ONLY_DOWNLOADS, enabled).apply()
    }

    fun setDownloadStorageCapMb(megabytes: Int) {
        prefs.edit().putInt(KEY_DOWNLOAD_STORAGE_CAP_MB, megabytes.coerceAtLeast(0)).apply()
    }

    // --- Recent Search History (max 8 local entries) ---

    fun loadRecentSearches(): List<String> {
        val raw = prefs.getString(KEY_RECENT_SEARCHES, null) ?: return emptyList()
        return try {
            val arr = org.json.JSONArray(raw)
            buildList<String> {
                for (i in 0 until arr.length()) {
                    val value = arr.optString(i).trim()
                    if (value.isNotEmpty() && none { it.equals(value, ignoreCase = true) }) {
                        add(value)
                    }
                }
            }.take(MAX_RECENT_SEARCHES)
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun addRecentSearch(query: String): List<String> {
        val clean = query.trim().take(60)
        if (clean.length < 2 || clean.contains(":")) return loadRecentSearches()
        val updated = buildList {
            add(clean)
            addAll(loadRecentSearches().filterNot { it.equals(clean, ignoreCase = true) })
        }.take(MAX_RECENT_SEARCHES)
        saveRecentSearches(updated)
        return updated
    }

    fun removeRecentSearch(query: String): List<String> {
        val updated = loadRecentSearches().filterNot { it.equals(query.trim(), ignoreCase = true) }
        saveRecentSearches(updated)
        return updated
    }

    fun clearRecentSearches() {
        prefs.edit().remove(KEY_RECENT_SEARCHES).apply()
    }

    private fun saveRecentSearches(items: List<String>) {
        val arr = org.json.JSONArray()
        items.forEach { arr.put(it) }
        prefs.edit().putString(KEY_RECENT_SEARCHES, arr.toString()).apply()
    }

    // --- Kids Safe Mode, Bedtime PIN Lock & Daily Watch Limit ---

    private fun todayDateKey(nowMs: Long = System.currentTimeMillis()): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return sdf.format(Date(nowMs))
    }

    private fun ensureCurrentDayStats(nowMs: Long = System.currentTimeMillis()) {
        val today = todayDateKey(nowMs)
        val storedDate = prefs.getString(KEY_KIDS_DATE_KEY, null)
        if (storedDate != today) {
            prefs.edit()
                .putString(KEY_KIDS_DATE_KEY, today)
                .putLong(KEY_KIDS_DAILY_WATCHED_MS, 0L)
                .putInt(KEY_KIDS_BONUS_MINUTES, 0)
                .apply()
        }
    }

    fun loadKidsSafeSettings(nowMs: Long = System.currentTimeMillis()): KidsSafeSettings {
        ensureCurrentDayStats(nowMs)
        return KidsSafeSettings(
            isEnabled = prefs.getBoolean(KEY_KIDS_ENABLED, false),
            hasPinSet = !prefs.getString(KEY_KIDS_PIN_HASH, null).isNullOrBlank(),
            dailyLimitMinutes = prefs.getInt(KEY_KIDS_DAILY_LIMIT_MIN, 0),
            dailyWatchedMs = prefs.getLong(KEY_KIDS_DAILY_WATCHED_MS, 0L),
            bonusMinutesGranted = prefs.getInt(KEY_KIDS_BONUS_MINUTES, 0)
        )
    }

    fun setKidsModeEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_KIDS_ENABLED, enabled).apply()
    }

    fun setParentalPin(pin: String) {
        val clean = pin.trim()
        require(clean.length == 4 && clean.all { it.isDigit() }) { "PIN must be 4 digits" }
        prefs.edit().putString(KEY_KIDS_PIN_HASH, hashPinPbkdf2(clean)).apply()
    }

    fun verifyParentalPin(pin: String): Boolean {
        val storedHash = prefs.getString(KEY_KIDS_PIN_HASH, null) ?: return false
        val clean = pin.trim()
        if (storedHash.startsWith(PBKDF2_PREFIX)) {
            val parts = storedHash.split(":")
            if (parts.size != 3) return false
            val salt = hexToBytes(parts[1]) ?: return false
            val expected = hexToBytes(parts[2]) ?: return false
            val actual = pbkdf2Bytes(clean, salt)
            return MessageDigest.isEqual(expected, actual)
        }
        // Legacy SHA-256 verification with automatic upgrade on match
        val legacyExpected = storedHash.toByteArray(Charsets.UTF_8)
        val legacyActual = hashPin(clean).toByteArray(Charsets.UTF_8)
        val matched = MessageDigest.isEqual(legacyExpected, legacyActual)
        if (matched) {
            prefs.edit().putString(KEY_KIDS_PIN_HASH, hashPinPbkdf2(clean)).apply()
        }
        return matched
    }

    fun setDailyWatchLimitMinutes(minutes: Int) {
        prefs.edit().putInt(KEY_KIDS_DAILY_LIMIT_MIN, minutes.coerceAtLeast(0)).apply()
    }

    fun addWatchedTimeMs(deltaMs: Long, nowMs: Long = System.currentTimeMillis()): KidsSafeSettings {
        if (deltaMs <= 0L) return loadKidsSafeSettings(nowMs)
        ensureCurrentDayStats(nowMs)
        val updated = (prefs.getLong(KEY_KIDS_DAILY_WATCHED_MS, 0L) + deltaMs).coerceAtLeast(0L)
        prefs.edit().putLong(KEY_KIDS_DAILY_WATCHED_MS, updated).apply()
        return loadKidsSafeSettings(nowMs)
    }

    fun grantBonusMinutes(minutes: Int = 15, nowMs: Long = System.currentTimeMillis()): KidsSafeSettings {
        ensureCurrentDayStats(nowMs)
        val state = loadKidsSafeSettings(nowMs)
        val requested = minutes.coerceAtLeast(0)
        val overshootMin = if (state.effectiveLimitMs > 0L && state.dailyWatchedMs > state.effectiveLimitMs) {
            kotlin.math.ceil((state.dailyWatchedMs - state.effectiveLimitMs) / 60_000.0).toInt()
        } else {
            0
        }
        val currentBonus = prefs.getInt(KEY_KIDS_BONUS_MINUTES, 0)
        prefs.edit().putInt(KEY_KIDS_BONUS_MINUTES, currentBonus + overshootMin + requested).apply()
        return loadKidsSafeSettings(nowMs)
    }

    fun resetDailyWatchTime(nowMs: Long = System.currentTimeMillis()): KidsSafeSettings {
        prefs.edit()
            .putString(KEY_KIDS_DATE_KEY, todayDateKey(nowMs))
            .putLong(KEY_KIDS_DAILY_WATCHED_MS, 0L)
            .putInt(KEY_KIDS_BONUS_MINUTES, 0)
            .apply()
        return loadKidsSafeSettings(nowMs)
    }

    fun resetToDefaults() {
        prefs.edit().clear().apply()
    }

    companion object {
        private const val PREFS_NAME = "retrotoon_user_settings"
        private const val KEY_FILM_EFFECT = "default_film_effect"
        private const val KEY_ASPECT_MODE = "default_aspect_mode"
        private const val KEY_AUTOPLAY_MARATHON = "autoplay_marathon"
        private const val KEY_CAPTIONS_DEFAULT = "captions_default"
        private const val KEY_PLAYBACK_SPEED = "playback_speed_option"
        private const val KEY_SUBTITLE_SIZE = "subtitle_size_option"
        private const val KEY_SUBTITLE_STYLE = "subtitle_style_option"
        private const val KEY_WELCOME_GUIDE_SEEN = "welcome_guide_seen"
        private const val KEY_WIFI_ONLY_DOWNLOADS = "wifi_only_downloads"
        private const val KEY_DOWNLOAD_STORAGE_CAP_MB = "download_storage_cap_mb"
        private const val KEY_RECENT_SEARCHES = "recent_search_history_json"
        private const val MAX_RECENT_SEARCHES = 8

        private const val KEY_KIDS_ENABLED = "kids_safe_enabled"
        private const val KEY_KIDS_PIN_HASH = "kids_safe_pin_hash"
        private const val KEY_KIDS_DAILY_LIMIT_MIN = "kids_safe_daily_limit_min"
        private const val KEY_KIDS_DAILY_WATCHED_MS = "kids_safe_daily_watched_ms"
        private const val KEY_KIDS_BONUS_MINUTES = "kids_safe_bonus_minutes"
        private const val KEY_KIDS_DATE_KEY = "kids_safe_date_key"
        private const val PIN_SALT = "retrotoon_tv_family_pin_v1:"
        private const val PBKDF2_PREFIX = "pbkdf2_v2:"
        private const val PBKDF2_ITERATIONS = 120_000
        private const val PBKDF2_KEY_BITS = 256

        private fun hashPinPbkdf2(pin: String): String {
            val salt = ByteArray(16)
            java.security.SecureRandom().nextBytes(salt)
            val hash = pbkdf2Bytes(pin, salt)
            return "$PBKDF2_PREFIX${bytesToHex(salt)}:${bytesToHex(hash)}"
        }

        private fun pbkdf2Bytes(pin: String, salt: ByteArray): ByteArray {
            val spec = javax.crypto.spec.PBEKeySpec(
                pin.toCharArray(),
                salt,
                PBKDF2_ITERATIONS,
                PBKDF2_KEY_BITS
            )
            val factory = javax.crypto.SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
            return factory.generateSecret(spec).encoded
        }

        private fun bytesToHex(bytes: ByteArray): String =
            bytes.joinToString("") { "%02x".format(Locale.US, it) }

        private fun hexToBytes(hex: String): ByteArray? {
            if (hex.length % 2 != 0) return null
            return try {
                ByteArray(hex.length / 2) { i ->
                    hex.substring(i * 2, i * 2 + 2).toInt(16).toByte()
                }
            } catch (_: NumberFormatException) {
                null
            }
        }

        internal fun hashPin(pin: String): String {
            val digest = MessageDigest.getInstance("SHA-256")
            val bytes = digest.digest((PIN_SALT + pin).toByteArray(Charsets.UTF_8))
            return bytesToHex(bytes)
        }
    }
}
