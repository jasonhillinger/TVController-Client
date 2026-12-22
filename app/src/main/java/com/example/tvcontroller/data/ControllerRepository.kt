package com.example.tvcontroller.data

import org.json.JSONObject
import java.io.IOException

object ControllerRepository : BaseRepository() {
    private const val INCREASE_VOLUME_ENDPOINT = "/audio/increase-volume"
    private const val DECREASE_VOLUME_ENDPOINT = "/audio/decrease-volume"
    private const val MUTE_VOLUME_ENDPOINT = "/audio/mute-volume"
    private const val CURRENT_VOLUME_ENDPOINT = "/audio/current-volume"
    private const val MUTED_STATUS_ENDPOINT = "/audio/muted-status"
    private const val HEALTH_ENDPOINT = "/health"
    private const val VIDEO_STATUS_ENDPOINT = "/video/status"
    private const val VIDEO_PLAY_ENDPOINT = "/video/play"
    private const val VIDEO_PAUSE_ENDPOINT = "/video/pause"
    private const val VIDEO_SKIP_FORWARD_ENDPOINT = "/video/skip-forward"
    private const val VIDEO_SKIP_BACKWARD_ENDPOINT = "/video/skip-backward"
    private const val KILL_PLAYER_ENDPOINT = "/kill-video-player"

    suspend fun getCurrentVolume(): Int {
        val response = super.getList(
            super.getBaseUrl() + CURRENT_VOLUME_ENDPOINT,
            "Current volume"
        )
        return JSONObject(response).getInt("current_volume")
    }

    suspend fun getMutedStatus(): Boolean {
        val response = super.getList(
            super.getBaseUrl() + MUTED_STATUS_ENDPOINT,
            "Mute status"
        )
        return JSONObject(response).getBoolean("muted")
    }

    suspend fun isServerHealthy(): Boolean {
        val response = super.getList(
            super.getBaseUrl() + HEALTH_ENDPOINT,
            "Server health"
        )
        return JSONObject(response).optString("status").equals("healthy", ignoreCase = true)
    }

    suspend fun getVideoStatus(): String {
        val response = super.getList(
            super.getBaseUrl() + VIDEO_STATUS_ENDPOINT,
            "Video status"
        )
        return JSONObject(response).getString("status").uppercase()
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

    suspend fun skipForward(seconds: Int) {
        super.postIntField(
            super.getBaseUrl() + VIDEO_SKIP_FORWARD_ENDPOINT,
            "seconds",
            seconds,
            "Skip forward"
        )
    }

    suspend fun skipBackward(seconds: Int) {
        super.postIntField(
            super.getBaseUrl() + VIDEO_SKIP_BACKWARD_ENDPOINT,
            "seconds",
            seconds,
            "Skip backward"
        )
    }

    suspend fun togglePlayback() {
        val status = getVideoStatus()
        when (status) {
            "PLAYING" -> pauseVideo()
            "PAUSED" -> playVideo()
            "CLOSED" -> throw IOException("Please open the video player first.")
            else -> throw IOException("Unexpected video status '$status'.")
        }
    }

    private suspend fun playVideo() {
        super.postWithoutBody(
            super.getBaseUrl() + VIDEO_PLAY_ENDPOINT,
            "Play video"
        )
    }

    private suspend fun pauseVideo() {
        super.postWithoutBody(
            super.getBaseUrl() + VIDEO_PAUSE_ENDPOINT,
            "Pause video"
        )
    }

    suspend fun closePlayer(): Boolean {
        return when (val status = getVideoStatus()) {
            "PLAYING", "PAUSED" -> {
                super.postWithoutBody(
                    super.getBaseUrl() + KILL_PLAYER_ENDPOINT,
                    "Player"
                )
                true
            }
            "CLOSED" -> false
            else -> throw IOException("Unexpected video status '$status'.")
        }
    }
}
