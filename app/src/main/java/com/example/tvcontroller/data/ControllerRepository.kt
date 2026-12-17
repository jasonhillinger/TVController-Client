package com.example.tvcontroller.data

object ControllerRepository : BaseRepository() {
    private const val INCREASE_VOLUME_ENDPOINT = "/audio/increase-volume"
    private const val DECREASE_VOLUME_ENDPOINT = "/audio/decrease-volume"
    private const val MUTE_VOLUME_ENDPOINT = "/audio/mute-volume"
    private const val PLAYER_TOGGLE_ENDPOINT = "/player/toggle"
    private const val PLAYER_CLOSE_ENDPOINT = "/player/close"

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
            super.getBaseUrl() + PLAYER_CLOSE_ENDPOINT,
            "Player"
        )
    }
}
