package com.example.tvcontroller.data

import org.json.JSONObject

object ControllerRepository : BaseRepository() {
    private const val VOLUME_ENDPOINT = "/volume"
    private const val PLAYER_TOGGLE_ENDPOINT = "/player/toggle"
    private const val PLAYER_CLOSE_ENDPOINT = "/player/close"

    suspend fun getVolume(): Int {
        val response = super.getList(super.getBaseUrl() + VOLUME_ENDPOINT, "Volume")
        return JSONObject(response).getInt("volume")
    }

    suspend fun setVolume(volume: Int) {
        super.postIntField(
            super.getBaseUrl() + VOLUME_ENDPOINT,
            "volume",
            volume,
            "Volume"
        )
    }

    suspend fun togglePlayback() {
        super.postWithoutBody(
            super.getBaseUrl() + PLAYER_TOGGLE_ENDPOINT,
            "Player"
        )
    }

    suspend fun closePlayer() {
        super.postWithoutBody(
            super.getBaseUrl() + PLAYER_CLOSE_ENDPOINT,
            "Player"
        )
    }
}
