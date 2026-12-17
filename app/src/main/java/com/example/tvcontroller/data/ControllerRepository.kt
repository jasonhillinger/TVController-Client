package com.example.tvcontroller.data

import org.json.JSONObject

object ControllerRepository : BaseRepository() {
    private const val INCREASE_VOLUME_ENDPOINT = "/audio/increase-volume"
    private const val DECREASE_VOLUME_ENDPOINT = "/audio/decrease-volume"
    private const val MUTE_VOLUME_ENDPOINT = "/audio/mute-volume"
    private const val CURRENT_VOLUME_ENDPOINT = "/audio/current-volume"
    private const val PLAYER_TOGGLE_ENDPOINT = "/player/toggle"
    private const val KILL_PLAYER_ENDPOINT = "/kill-video-player"

    suspend fun getCurrentVolume(): Int {
        val response = super.getList(
            super.getBaseUrl() + CURRENT_VOLUME_ENDPOINT,
            "Current volume"
        )
        return JSONObject(response).getInt("current_volume")
    }

    suspend fun increaseVolume() {
        super.postWithoutBody(
            super.getBaseUrl() + INCREASE_VOLUME_ENDPOINT,
            "Increase volume"
        )
    }

    suspend fun decreaseVolume() {
        super.postWithoutBody(
            super.getBaseUrl() + DECREASE_VOLUME_ENDPOINT,
            "Decrease volume"
        )
    }

    suspend fun muteVolume() {
        super.postWithoutBody(
            super.getBaseUrl() + MUTE_VOLUME_ENDPOINT,
            "Mute volume"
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
            super.getBaseUrl() + KILL_PLAYER_ENDPOINT,
            "Player"
        )
    }
}
