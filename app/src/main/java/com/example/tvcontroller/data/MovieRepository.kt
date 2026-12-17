package com.example.tvcontroller.data

import org.json.JSONObject

object MovieRepository : BaseRepository() {
    private const val MOVIE_LIST_ENDPOINT = "/list/movies"
    private const val MOVIE_PLAY_ENDPOINT = "/movies"

    suspend fun getMovieList(): List<String> {
        val movieListUrl = super.getBaseUrl() + MOVIE_LIST_ENDPOINT
        val response = super.getList(movieListUrl, "Movie")
        val items = JSONObject(response).getJSONArray("items")
        return List(items.length()) { index -> items.getString(index) }
    }

    suspend fun playMovie(name: String) {
        val playMovieUrl = super.getBaseUrl() + MOVIE_PLAY_ENDPOINT + "/$name"
        super.sendName(playMovieUrl, name)
    }
}
