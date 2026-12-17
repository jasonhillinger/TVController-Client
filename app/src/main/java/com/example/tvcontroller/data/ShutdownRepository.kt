package com.example.tvcontroller.data

object ShutdownRepository : BaseRepository() {
    private const val SHUTDOWN_ENDPOINT = "/shutdown"

    suspend fun requestShutdown() {
        super.postWithoutBody(
            super.getBaseUrl() + SHUTDOWN_ENDPOINT,
            "Shutdown"
        )
    }
}
