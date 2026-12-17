package com.example.tvcontroller.data

object MediaSelectionRepository : BaseRepository() {
    private const val SELECTION_ENDPOINT = "/select"

    suspend fun sendName(name: String) {
        super.postName(super.getBaseUrl() + SELECTION_ENDPOINT, name)
    }
}
