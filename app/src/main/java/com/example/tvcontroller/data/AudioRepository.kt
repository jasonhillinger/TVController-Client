package com.example.tvcontroller.data

object AudioRepository : BaseRepository() {
    private const val AUDIO_ENDPOINT = "/audio"

    suspend fun switchAudioDevice() {
        super.getWithoutBody(super.getBaseUrl() + AUDIO_ENDPOINT, "Audio")
    }
}
