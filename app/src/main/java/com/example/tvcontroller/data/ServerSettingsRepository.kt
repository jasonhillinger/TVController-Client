package com.example.tvcontroller.data

import android.content.Context
import android.content.SharedPreferences

object ServerSettingsRepository {
    private const val PREFERENCES_NAME = "server_settings"
    private const val KEY_HOST = "host"
    private const val KEY_PORT = "port"
    private const val KEY_SCREEN_NUMBER = "screen_number"
    private const val DEFAULT_HOST = "192.168.2.12"
    private const val DEFAULT_PORT = 8000

    private var preferences: SharedPreferences? = null

    fun initialize(context: Context) {
        preferences = context.applicationContext.getSharedPreferences(
            PREFERENCES_NAME,
            Context.MODE_PRIVATE
        )
    }

    fun getHost(): String =
        preferences?.getString(KEY_HOST, DEFAULT_HOST) ?: DEFAULT_HOST

    fun getPort(): Int =
        preferences?.getInt(KEY_PORT, DEFAULT_PORT) ?: DEFAULT_PORT

    fun getScreenNumber(): Int? =
        preferences?.takeIf { it.contains(KEY_SCREEN_NUMBER) }
            ?.getInt(KEY_SCREEN_NUMBER, 0)

    fun getBaseUrl(): String = "http://${getHost()}:${getPort()}"

    fun saveServerAddress(host: String, port: Int) {
        checkNotNull(preferences) {
            "ServerSettingsRepository must be initialized before saving settings"
        }.edit()
            .putString(KEY_HOST, host)
            .putInt(KEY_PORT, port)
            .apply()
    }

    fun saveScreenNumber(screenNumber: Int) {
        checkNotNull(preferences) {
            "ServerSettingsRepository must be initialized before saving settings"
        }.edit()
            .putInt(KEY_SCREEN_NUMBER, screenNumber)
            .apply()
    }
}
