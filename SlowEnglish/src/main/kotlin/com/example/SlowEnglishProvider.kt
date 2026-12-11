package com.example

import com.lagradost.cloudstream3.HomePageResponse
import com.lagradost.cloudstream3.LoadResponse
import com.lagradost.cloudstream3.MainAPI
import com.lagradost.cloudstream3.MainPageRequest
import com.lagradost.cloudstream3.SearchResponse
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
 * This provider does NOT scrape the channel. You list the episode links
 * yourself in `episodes` below, so it only shows videos you chose.
 * Edit the list, push, and GitHub Actions rebuilds the .cs3 file.
 */
class SlowEnglishProvider : MainAPI() {
    override var name = "Slow English"
    override var mainUrl = "https://www.youtube.com/@Slow_English_Podcast"
    override var lang = "en"
    override val hasMainPage = true
    override val supportedTypes = setOf(TvType.Others)

    // Add your own video URLs here, one per line.
    private val episodes: List<String> = listOf(
        // "https://www.youtube.com/watch?v=VIDEO_ID_1",
        // "https://www.youtube.com/watch?v=VIDEO_ID_2",
    )

    override val mainPage = mainPageOf(
        "list" to "Slow English episodes",
    )

    private fun titleFor(url: String): String =
        "Slow English - " + url.substringAfter("v=").substringBefore("&")

    override suspend fun getMainPage(page: Int, request: MainPageRequest): HomePageResponse {
        // Only one page of items: the list you typed above.
        val items = episodes.map { url ->
            newMovieSearchResponse(titleFor(url), url, TvType.Others, false)
        }
        return newHomePageResponse(request.name, items)
    }

    override suspend fun search(query: String): List<SearchResponse> {
        return episodes
            .filter { titleFor(it).contains(query, ignoreCase = true) }
            .map { newMovieSearchResponse(titleFor(it), it, TvType.Others, false) }
    }

    override suspend fun load(url: String): LoadResponse {
        return newMovieLoadResponse(titleFor(url), url, TvType.Others, url) {
            this.plot = "Slow English podcast episode, listed by the developer."
        }
    }

    override suspend fun loadLinks(
        data: String,
        isCasting: Boolean,
        subtitleCallback: (com.lagradost.cloudstream3.SubtitleFile) -> Unit,
        callback: (ExtractorLink) -> Unit
    ): Boolean {
        // Hands the YouTube URL to CloudStream's built-in extractors, if any exist.
        return loadExtractor(data, mainUrl, subtitleCallback, callback)
    }
}
