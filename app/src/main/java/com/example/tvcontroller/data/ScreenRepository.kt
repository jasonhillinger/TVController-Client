package com.example.tvcontroller.data

object ScreenRepository : BaseRepository() {
    private const val TEMP_SCREEN_NUMBER_ENDPOINT = "/screen"

    suspend fun saveScreenNumber(screenNumber: Int) {
        super.postScreenNumber(
            super.getBaseUrl() + TEMP_SCREEN_NUMBER_ENDPOINT,
            screenNumber
        )
    }
}
