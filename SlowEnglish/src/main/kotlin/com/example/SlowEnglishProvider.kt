package com.example

import com.lagradost.cloudstream3.HomePageResponse
import com.lagradost.cloudstream3.LoadResponse
import com.lagradost.cloudstream3.MainAPI
import com.lagradost.cloudstream3.MainPageRequest
import com.lagradost.cloudstream3.SearchResponse
import com.lagradost.cloudstream3.SubtitleFile
import com.lagradost.cloudstream3.TvType
import com.lagradost.cloudstream3.mainPageOf
import com.lagradost.cloudstream3.newHomePageResponse
import com.lagradost.cloudstream3.newMovieLoadResponse
import com.lagradost.cloudstream3.newMovieSearchResponse
import com.lagradost.cloudstream3.utils.ExtractorLink
import com.lagradost.cloudstream3.utils.loadExtractor

/*
 * Slow English provider (personal learning test).
 *
 * This provider does NOT scrape the channel. The episodes are listed by hand
 * in `episodes` below (video id to title). Add a line, push, and GitHub
 * Actions rebuilds the .cs3 file.
 */
class SlowEnglishProvider : MainAPI() {
    override var name = "Slow English"
    override var mainUrl = "https://www.youtube.com/@Slow_English_Podcast"
    override var lang = "en"
    override val hasMainPage = true
    override val supportedTypes = setOf(TvType.Others)

    // YouTube video id to title.
    private val episodes: List<Pair<String, String>> = listOf(
        "7sv0yj6ddag" to "How to Speak English Without Fear | Slow English Podcast Ep. 12",
        "C_bygkBeaYc" to "Learn English while MAKING MISTAKES | Slow English Podcast",
        "KYzvJOgu23U" to "Slow English Podcast #48 (Learn English with Stories)",
        "TnZrQthIWAQ" to "Learn English While I Chat With You | BEGINNER English Listening",
        "27lk7lw8eek" to "Learn English While You Chat with ME",
        "4eNlLwkwhaY" to "Learn English While Cooking With Me! (Real Daily English)",
        "5ON9PSQPE-c" to "Learn English Vlog #9 (slow English comprehensible input)",
        "E5NkX-qAmMQ" to "Learn English Vlog - My Real Daily Routine",
        "F5xVDGW_Jx4" to "English Speaking Practice | Real-Life Role Play (B2 Listening)",
        "Pv_oW7wbgOU" to "5 English Words With Multiple Meanings | Learn English in Context",
        "LSNSH8aZKYo" to "Live Session: A2/B2 Local Foods / English Accents",
        "KXhrJGYw6Yo" to "Welcome to the Slow English Community",
    )

    override val mainPage = mainPageOf(
        "list" to "Slow English episodes",
    )

    private fun urlFor(id: String) = "https://www.youtube.com/watch?v=$id"

    private fun titleOf(url: String): String =
        episodes.firstOrNull { urlFor(it.first) == url }?.second ?: "Slow English"

    private fun toSearchResponse(item: Pair<String, String>): SearchResponse =
        newMovieSearchResponse(item.second, urlFor(item.first), TvType.Others, false) {
            this.posterUrl = "https://img.youtube.com/vi/${item.first}/hqdefault.jpg"
        }

    override suspend fun getMainPage(page: Int, request: MainPageRequest): HomePageResponse {
        return newHomePageResponse(request.name, episodes.map { toSearchResponse(it) })
    }

    override suspend fun search(query: String): List<SearchResponse> {
        return episodes
            .filter { it.second.contains(query, ignoreCase = true) }
            .map { toSearchResponse(it) }
    }

    override suspend fun load(url: String): LoadResponse {
        val id = url.substringAfter("v=").substringBefore("&")
        return newMovieLoadResponse(titleOf(url), url, TvType.Others, url) {
            this.posterUrl = "https://img.youtube.com/vi/$id/hqdefault.jpg"
            this.plot = "Slow English podcast episode for English learners."
        }
    }

    override suspend fun loadLinks(
        data: String,
        isCasting: Boolean,
        subtitleCallback: (SubtitleFile) -> Unit,
        callback: (ExtractorLink) -> Unit
    ): Boolean {
        // Hands the YouTube URL to CloudStream's built-in extractors.
        return loadExtractor(data, mainUrl, subtitleCallback, callback)
    }
}
