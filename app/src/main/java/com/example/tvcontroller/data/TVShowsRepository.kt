package com.example.tvcontroller.data

import android.net.Uri
import org.json.JSONObject

private val EPISODE_NUMBER_PATTERN = Regex("""S\d+E(\d+)""", RegexOption.IGNORE_CASE)

object TVShowsRepository : BaseRepository() {
    private const val ENDPOINT_LIST = "/list/tv"
    private const val ENDPOINT_LIST_SEASONS = "/tv/seasons"
    private const val ENDPOINT_PLAY = "/tv"

    suspend fun getTVShowsList(): List<String> {
        val tvShowsListUrl = this.getBaseUrl() + ENDPOINT_LIST
        val response = super.getList(tvShowsListUrl, "TV shows")
        val items = JSONObject(response).getJSONArray("items")
        return List(items.length()) { index -> items.getString(index) }
    }

    suspend fun getSeasonsList(name: String): List<String> {
        val seasonsListUrl = super.getBaseUrl() + ENDPOINT_LIST_SEASONS + "/$name"
        val response = super.getList(seasonsListUrl, "TV Seasons")
        val items = JSONObject(response).getJSONArray("seasons")
        return List(items.length()) { index -> items.getString(index) }
    }

    suspend fun getVideosForSeason(name: String, season: Int): List<String> {
        val videosListUrl = super.getBaseUrl() + ENDPOINT_LIST_SEASONS + "/$name/$season"
        val response = super.getList(videosListUrl, "TV Videos")
        val items = JSONObject(response).getJSONArray("episodes")
        return List(items.length()) { index -> items.getString(index) }
    }

    suspend fun playTVShow(name: String, season: Int, episodeName: String): Unit {
        val episode = extractEpisodeNumber(episodeName)
        val encodedName = Uri.encode(name)
        val playUrl = "${super.getBaseUrl()}$ENDPOINT_PLAY/$encodedName/$season/$episode"
        super.postWithoutBody(playUrl, "TV show")
    }
}

internal fun extractEpisodeNumber(episodeName: String): Int =
    EPISODE_NUMBER_PATTERN.find(episodeName)?.groupValues?.get(1)?.toIntOrNull()
        ?: throw IllegalArgumentException(
            "Episode name must contain a season and episode pattern like S03E04"
        )
