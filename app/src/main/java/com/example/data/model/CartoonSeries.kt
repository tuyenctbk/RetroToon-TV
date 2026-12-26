package com.example.data.model

import android.content.Context
import com.example.R

data class CartoonSeries(
    val id: String,
    val title: String,
    val era: String,
    val studio: String,
    val categoryKey: String,
    val description: String,
    val thumbnailUrl: String,
    val episodeCount: Int,
    val accentHex: Long,
    val isFavorite: Boolean = false,
    val addedTimestamp: Long = 0L
)

/**
 * Dynamic Public Domain cartoon series builder powered by live/cached Archive episodes
 * and localized Android string resources (zero hardcoded episode counts or fallback image IDs).
 */
object CartoonSeriesCatalog {

    const val SERIES_SUPERMAN = "series_superman"
    const val SERIES_POPEYE = "series_popeye"
    const val SERIES_BETTY_BOOP = "series_betty_boop"
    const val SERIES_LOONEY_PD = "series_looney_pd"
    const val SERIES_CASPER_FRIENDS = "series_casper_friends"
    const val SERIES_STONE_AGE_SCIFI = "series_stone_age_scifi"
    const val SERIES_FELIX_CAT = "series_felix_cat"
    const val SERIES_CLASSIC_SLAPSTICK = "series_classic_slapstick"

    fun buildAllSeries(
        supermanList: List<CartoonItem>,
        popeyeList: List<CartoonItem>,
        bettyList: List<CartoonItem>,
        classicsSciFiList: List<CartoonItem>,
        serialsList: List<CartoonItem>,
        favoriteSeriesIds: Set<String> = emptySet(),
        context: Context,
        featuredList: List<CartoonItem> = emptyList()
    ): List<CartoonSeries> {
        val allPool = (featuredList + supermanList + popeyeList + bettyList + classicsSciFiList + serialsList).distinctBy { it.id }

        val supermanEpisodes = filterEpisodesForSeries(SERIES_SUPERMAN, allPool).ifEmpty { supermanList }
        val popeyeEpisodes = filterEpisodesForSeries(SERIES_POPEYE, allPool).ifEmpty { popeyeList }
        val bettyEpisodes = filterEpisodesForSeries(SERIES_BETTY_BOOP, allPool).ifEmpty { bettyList }
        val looneyEpisodes = filterEpisodesForSeries(SERIES_LOONEY_PD, allPool)
        val casperEpisodes = filterEpisodesForSeries(SERIES_CASPER_FRIENDS, allPool)
        val stoneAgeSciFiEpisodes = filterEpisodesForSeries(SERIES_STONE_AGE_SCIFI, allPool)
        val felixEpisodes = filterEpisodesForSeries(SERIES_FELIX_CAT, allPool)
        val slapstickEpisodes = filterEpisodesForSeries(SERIES_CLASSIC_SLAPSTICK, allPool)

        val definitions = listOf(
            CartoonSeries(
                id = SERIES_SUPERMAN,
                title = context.getString(R.string.series_superman_title),
                era = "1941–1943",
                studio = context.getString(R.string.series_studio_fleischer),
                categoryKey = "SUPERMAN",
                description = context.getString(R.string.series_superman_desc),
                thumbnailUrl = supermanEpisodes.firstOrNull()?.thumbnailUrl.orEmpty(),
                episodeCount = supermanEpisodes.size,
                accentHex = 0xFFE63946,
                isFavorite = favoriteSeriesIds.contains(SERIES_SUPERMAN)
            ),
            CartoonSeries(
                id = SERIES_POPEYE,
                title = context.getString(R.string.series_popeye_title),
                era = "1933–1957",
                studio = context.getString(R.string.series_studio_fleischer_famous),
                categoryKey = "POPEYE",
                description = context.getString(R.string.series_popeye_desc),
                thumbnailUrl = popeyeEpisodes.firstOrNull()?.thumbnailUrl.orEmpty(),
                episodeCount = popeyeEpisodes.size,
                accentHex = 0xFFFFC857,
                isFavorite = favoriteSeriesIds.contains(SERIES_POPEYE)
            ),
            CartoonSeries(
                id = SERIES_BETTY_BOOP,
                title = context.getString(R.string.series_betty_title),
                era = "1932–1939",
                studio = context.getString(R.string.series_studio_fleischer),
                categoryKey = "BETTY",
                description = context.getString(R.string.series_betty_desc),
                thumbnailUrl = bettyEpisodes.firstOrNull()?.thumbnailUrl.orEmpty(),
                episodeCount = bettyEpisodes.size,
                accentHex = 0xFFC084FC,
                isFavorite = favoriteSeriesIds.contains(SERIES_BETTY_BOOP)
            ),
            CartoonSeries(
                id = SERIES_LOONEY_PD,
                title = context.getString(R.string.series_looney_title),
                era = "1941–1945",
                studio = context.getString(R.string.series_studio_schlesinger),
                categoryKey = "SLAPSTICK",
                description = context.getString(R.string.series_looney_desc),
                thumbnailUrl = looneyEpisodes.firstOrNull()?.thumbnailUrl.orEmpty(),
                episodeCount = looneyEpisodes.size,
                accentHex = 0xFF38BDF8,
                isFavorite = favoriteSeriesIds.contains(SERIES_LOONEY_PD)
            ),
            CartoonSeries(
                id = SERIES_CASPER_FRIENDS,
                title = context.getString(R.string.series_casper_title),
                era = "1945–1955",
                studio = context.getString(R.string.series_studio_famous),
                categoryKey = "SLAPSTICK",
                description = context.getString(R.string.series_casper_desc),
                thumbnailUrl = casperEpisodes.firstOrNull()?.thumbnailUrl.orEmpty(),
                episodeCount = casperEpisodes.size,
                accentHex = 0xFF2A9D8F,
                isFavorite = favoriteSeriesIds.contains(SERIES_CASPER_FRIENDS)
            ),
            CartoonSeries(
                id = SERIES_STONE_AGE_SCIFI,
                title = context.getString(R.string.series_stone_age_title),
                era = "1940–1957",
                studio = context.getString(R.string.series_studio_fleischer_soundac),
                categoryKey = "SLAPSTICK",
                description = context.getString(R.string.series_stone_age_desc),
                thumbnailUrl = stoneAgeSciFiEpisodes.firstOrNull()?.thumbnailUrl.orEmpty(),
                episodeCount = stoneAgeSciFiEpisodes.size,
                accentHex = 0xFFF59E0B,
                isFavorite = favoriteSeriesIds.contains(SERIES_STONE_AGE_SCIFI)
            ),
            CartoonSeries(
                id = SERIES_FELIX_CAT,
                title = context.getString(R.string.series_felix_title),
                era = "1936",
                studio = context.getString(R.string.series_studio_van_beuren),
                categoryKey = "SERIALS",
                description = context.getString(R.string.series_felix_desc),
                thumbnailUrl = felixEpisodes.firstOrNull()?.thumbnailUrl.orEmpty(),
                episodeCount = felixEpisodes.size,
                accentHex = 0xFFFB7185,
                isFavorite = favoriteSeriesIds.contains(SERIES_FELIX_CAT)
            ),
            CartoonSeries(
                id = SERIES_CLASSIC_SLAPSTICK,
                title = context.getString(R.string.series_keaton_title),
                era = "1922–1936",
                studio = context.getString(R.string.series_studio_comedy_serials),
                categoryKey = "SERIALS",
                description = context.getString(R.string.series_keaton_desc),
                thumbnailUrl = slapstickEpisodes.firstOrNull()?.thumbnailUrl.orEmpty(),
                episodeCount = slapstickEpisodes.size,
                accentHex = 0xFF60A5FA,
                isFavorite = favoriteSeriesIds.contains(SERIES_CLASSIC_SLAPSTICK)
            )
        )
        return definitions.filter { it.episodeCount > 0 || it.isFavorite }
    }

    fun filterEpisodesForSeries(seriesId: String, allItems: List<CartoonItem>): List<CartoonItem> {
        val distinct = allItems.distinctBy { it.id }
        return when (seriesId) {
            SERIES_SUPERMAN -> distinct.filter {
                it.title.contains("superman", ignoreCase = true) ||
                    it.category.equals("Superman", ignoreCase = true) ||
                    it.id.contains("superman", ignoreCase = true)
            }
            SERIES_POPEYE -> distinct.filter {
                it.title.contains("popeye", ignoreCase = true) ||
                    it.category.equals("Popeye", ignoreCase = true) ||
                    it.id.contains("popeye", ignoreCase = true)
            }
            SERIES_BETTY_BOOP -> distinct.filter {
                it.title.contains("betty", ignoreCase = true) ||
                    it.category.equals("Betty Boop", ignoreCase = true) ||
                    it.id.startsWith("bb_", ignoreCase = true)
            }
            SERIES_LOONEY_PD -> distinct.filter {
                val combined = "${it.title} ${it.creator} ${it.id}".lowercase()
                combined.contains("kitties") || combined.contains("hare") ||
                    combined.contains("wabbit") || combined.contains("daffy") ||
                    combined.contains("porky") || combined.contains("looney") ||
                    combined.contains("merrie") || combined.contains("woody")
            }
            SERIES_CASPER_FRIENDS -> distinct.filter {
                val combined = "${it.title} ${it.id}".lowercase()
                combined.contains("casper") || combined.contains("herman") || combined.contains("katnip")
            }
            SERIES_STONE_AGE_SCIFI -> distinct.filter {
                val combined = "${it.title} ${it.id}".lowercase()
                combined.contains("stone age") || combined.contains("granite") ||
                    combined.contains("colonel bleep") || combined.contains("bleep")
            }
            SERIES_FELIX_CAT -> distinct.filter {
                val combined = "${it.title} ${it.id}".lowercase()
                combined.contains("felix")
            }
            SERIES_CLASSIC_SLAPSTICK -> distinct.filter {
                val combined = "${it.title} ${it.creator} ${it.id}".lowercase()
                combined.contains("keaton") || combined.contains("stooges") || combined.contains("disorder")
            }
            else -> emptyList()
        }
    }

    fun resolveSeriesForItem(item: CartoonItem, allSeries: List<CartoonSeries>): CartoonSeries? {
        val text = "${item.id} ${item.title} ${item.category} ${item.creator}".lowercase()
        val targetId = when {
            text.contains("superman") -> SERIES_SUPERMAN
            text.contains("popeye") -> SERIES_POPEYE
            text.contains("betty") || item.id.startsWith("bb_", ignoreCase = true) -> SERIES_BETTY_BOOP
            text.contains("casper") || text.contains("herman") || text.contains("katnip") -> SERIES_CASPER_FRIENDS
            text.contains("stone age") || text.contains("granite") || text.contains("bleep") -> SERIES_STONE_AGE_SCIFI
            text.contains("felix") -> SERIES_FELIX_CAT
            text.contains("keaton") || text.contains("stooges") || text.contains("disorder") -> SERIES_CLASSIC_SLAPSTICK
            text.contains("looney") || text.contains("merrie") || text.contains("daffy") ||
                text.contains("porky") || text.contains("wabbit") || text.contains("hare") ||
                text.contains("kitties") || text.contains("woody") -> SERIES_LOONEY_PD
            else -> null
        } ?: return null

        return allSeries.firstOrNull { it.id == targetId }
    }
}
