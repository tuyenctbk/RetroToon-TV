package com.example.data.engagement

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.net.Uri
import com.example.BuildConfig
import com.example.R

enum class SuggestionType {
    RATE_APP,
    SHARE_APP,
    CHECK_UPDATE
}

data class AppSuggestion(
    val type: SuggestionType,
    val title: String,
    val subtitle: String,
    val primaryButtonText: String,
    val secondaryButtonText: String
)

class EngagementManager(private val context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("retrotoon_engagement_prefs", Context.MODE_PRIVATE)

    private var hasShownPromptThisSession: Boolean = false

    companion object {
        private const val KEY_SESSION_COUNT = "session_count"
        private const val KEY_SHORTS_WATCHED = "shorts_watched_count"
        private const val KEY_WATCHLIST_ADDS = "watchlist_adds_count"
        private const val KEY_LAST_PROMPT_TIME = "last_prompt_time"
        private const val KEY_RATE_DISMISSED = "rate_dismissed_forever"
        private const val KEY_RATE_COMPLETED = "rate_completed"
        private const val KEY_SHARE_DISMISSED = "share_dismissed"
        private const val KEY_UPDATE_DISMISSED = "update_dismissed_forever"

        // Long cooldowns and high milestones so suggestion pop-ups are rare and unobtrusive
        private const val COOLDOWN_MS = 30L * 24 * 60 * 60 * 1000L
        private const val UPDATE_COOLDOWN_MS = 60L * 24 * 60 * 60 * 1000L
        private const val RATE_SNOOZE_EXTRA_MS = 15L * 24 * 60 * 60 * 1000L
        private const val UPDATE_SNOOZE_EXTRA_MS = 30L * 24 * 60 * 60 * 1000L
        private const val MIN_SHORTS_FOR_RATE = 10
        private const val MIN_WATCHLIST_FOR_SHARE = 8
        private const val MIN_SESSIONS_FOR_UPDATE = 20
    }

    fun recordAppLaunch() {
        val count = prefs.getInt(KEY_SESSION_COUNT, 0) + 1
        prefs.edit().putInt(KEY_SESSION_COUNT, count).apply()
    }

    fun recordShortCompleted() {
        val count = prefs.getInt(KEY_SHORTS_WATCHED, 0) + 1
        prefs.edit().putInt(KEY_SHORTS_WATCHED, count).apply()
    }

    fun recordWatchlistAdd() {
        val count = prefs.getInt(KEY_WATCHLIST_ADDS, 0) + 1
        prefs.edit().putInt(KEY_WATCHLIST_ADDS, count).apply()
    }

    fun evaluatePendingSuggestion(isCurrentlyPlaying: Boolean): AppSuggestion? {
        // Rule 1: Never interrupt user while watching a movie/short or show more than once per session
        if (isCurrentlyPlaying || hasShownPromptThisSession) return null

        val now = System.currentTimeMillis()
        val lastPrompt = prefs.getLong(KEY_LAST_PROMPT_TIME, 0L)

        // Rule 2: Minimum 30-day cooldown between any suggestion
        if (now - lastPrompt < COOLDOWN_MS) return null

        val sessions = prefs.getInt(KEY_SESSION_COUNT, 0)
        val shortsWatched = prefs.getInt(KEY_SHORTS_WATCHED, 0)
        val watchlistAdds = prefs.getInt(KEY_WATCHLIST_ADDS, 0)
        val rateDismissed = prefs.getBoolean(KEY_RATE_DISMISSED, false)
        val rateCompleted = prefs.getBoolean(KEY_RATE_COMPLETED, false)
        val shareDismissed = prefs.getBoolean(KEY_SHARE_DISMISSED, false)
        val updateDismissed = prefs.getBoolean(KEY_UPDATE_DISMISSED, false)

        // Rule 3: Positive milestone 1 - User completed watching at least 10 classic shorts
        if (shortsWatched >= MIN_SHORTS_FOR_RATE && !rateCompleted && !rateDismissed) {
            hasShownPromptThisSession = true
            return AppSuggestion(
                type = SuggestionType.RATE_APP,
                title = context.getString(R.string.rate_title),
                subtitle = context.getString(R.string.rate_subtitle),
                primaryButtonText = context.getString(R.string.rate_primary),
                secondaryButtonText = context.getString(R.string.rate_secondary)
            )
        }

        // Rule 4: Positive milestone 2 - User curated their watchlist (at least 8 items)
        if (watchlistAdds >= MIN_WATCHLIST_FOR_SHARE && !shareDismissed) {
            hasShownPromptThisSession = true
            return AppSuggestion(
                type = SuggestionType.SHARE_APP,
                title = context.getString(R.string.share_title),
                subtitle = context.getString(R.string.share_subtitle),
                primaryButtonText = context.getString(R.string.share_primary),
                secondaryButtonText = context.getString(R.string.share_secondary)
            )
        }

        // Rule 5: Loyal user update confirmation after 20+ sessions and 60+ days since last prompt
        if (sessions >= MIN_SESSIONS_FOR_UPDATE && !updateDismissed && (now - lastPrompt >= UPDATE_COOLDOWN_MS)) {
            hasShownPromptThisSession = true
            return AppSuggestion(
                type = SuggestionType.CHECK_UPDATE,
                title = context.getString(R.string.update_title),
                subtitle = context.getString(R.string.update_subtitle, BuildConfig.VERSION_NAME),
                primaryButtonText = context.getString(R.string.update_primary),
                secondaryButtonText = context.getString(R.string.update_secondary)
            )
        }

        return null
    }

    fun onSuggestionActionTaken(type: SuggestionType, isPositiveAction: Boolean) {
        val now = System.currentTimeMillis()
        hasShownPromptThisSession = true
        val editor = prefs.edit().putLong(KEY_LAST_PROMPT_TIME, now)

        when (type) {
            SuggestionType.RATE_APP -> {
                if (isPositiveAction) {
                    editor.putBoolean(KEY_RATE_COMPLETED, true)
                    openPlayStore()
                } else {
                    // 45-day quiet period when postponed
                    editor.putLong(KEY_LAST_PROMPT_TIME, now + RATE_SNOOZE_EXTRA_MS)
                }
            }
            SuggestionType.SHARE_APP -> {
                editor.putBoolean(KEY_SHARE_DISMISSED, true)
                if (isPositiveAction) {
                    launchShareSheet()
                }
            }
            SuggestionType.CHECK_UPDATE -> {
                if (isPositiveAction) {
                    openPlayStore()
                } else {
                    // 60-day quiet period when postponed
                    editor.putLong(KEY_LAST_PROMPT_TIME, now + UPDATE_SNOOZE_EXTRA_MS)
                }
            }
        }
        editor.apply()
    }

    fun recordDismissed(type: SuggestionType? = null) {
        hasShownPromptThisSession = true
        val editor = prefs.edit().putLong(KEY_LAST_PROMPT_TIME, System.currentTimeMillis())
        if (type == SuggestionType.SHARE_APP) {
            editor.putBoolean(KEY_SHARE_DISMISSED, true)
        }
        editor.apply()
    }

    fun dismissForever(type: SuggestionType) {
        hasShownPromptThisSession = true
        val editor = prefs.edit().putLong(KEY_LAST_PROMPT_TIME, System.currentTimeMillis())
        when (type) {
            SuggestionType.RATE_APP -> editor.putBoolean(KEY_RATE_DISMISSED, true)
            SuggestionType.SHARE_APP -> editor.putBoolean(KEY_SHARE_DISMISSED, true)
            SuggestionType.CHECK_UPDATE -> editor.putBoolean(KEY_UPDATE_DISMISSED, true)
        }
        editor.apply()
    }

    private fun openPlayStore() {
        val packageName = context.packageName
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$packageName")).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            try {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=$packageName")).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
            } catch (_: Exception) {}
        }
    }

    private fun launchShareSheet() {
        try {
            val playStoreUrl = "https://play.google.com/store/apps/details?id=${context.packageName}"
            val sendIntent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(
                    Intent.EXTRA_TEXT,
                    context.getString(R.string.share_message, playStoreUrl)
                )
                type = "text/plain"
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            val shareIntent = Intent.createChooser(sendIntent, context.getString(R.string.share_chooser_title)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(shareIntent)
        } catch (_: Exception) {}
    }
}
