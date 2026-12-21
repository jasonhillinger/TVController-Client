package com.example.tvcontroller.data

import fuel.FuelBuilder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.io.readByteArray
import okhttp3.OkHttpClient
import org.json.JSONException
import org.json.JSONObject
import java.io.IOException
import kotlin.text.Charsets.UTF_8

abstract class BaseRepository {
    protected fun getBaseUrl(): String {
        return ServerSettingsRepository.getBaseUrl()
    }
    private val fuel = FuelBuilder()
        .config(OkHttpClient())
        .build()

    protected suspend fun getWithoutBody(requestUrl: String, resourceName: String) {
        withContext(Dispatchers.IO) {
            val response = fuel.get { url = requestUrl }
            if (response.statusCode !in 200..299) {
                throw IOException("$resourceName request failed with HTTP ${response.statusCode}")
            }
        }
    }

    protected suspend fun getList(requestUrl: String, resourceName: String): String =
        withContext(Dispatchers.IO) {
            val response = fuel.get { url = requestUrl }
            if (response.statusCode !in 200..299) {
                throw IOException("$resourceName request failed with HTTP ${response.statusCode}")
            }
            String(response.source.readByteArray(), UTF_8)
        }

    protected suspend fun postName(requestUrl: String, name: String) {
        withContext(Dispatchers.IO) {
            val requestBody = JSONObject().put("name", name).toString()
            val response = fuel.post {
                url = requestUrl
                headers = mapOf("Content-Type" to "application/json")
                body = requestBody
            }
            if (response.statusCode !in 200..299) {
                throw IOException("Name request failed with HTTP ${response.statusCode}")
            }
        }
    }

    protected suspend fun postScreenNumber(requestUrl: String, screenNumber: Int) {
        postIntField(requestUrl, "screen_number", screenNumber, "Screen number")
    }

    protected suspend fun postIntField(
        requestUrl: String,
        fieldName: String,
        value: Int,
        resourceName: String,
    ) {
        withContext(Dispatchers.IO) {
            val requestBody = JSONObject().put(fieldName, value).toString()
            val response = fuel.post {
                url = requestUrl
                headers = mapOf("Content-Type" to "application/json")
                body = requestBody
            }
            if (response.statusCode !in 200..299) {
                val responseBody = String(response.source.readByteArray(), UTF_8)
                val detail = try {
                    JSONObject(responseBody)
                        .optString("detail")
                        .takeIf { it.isNotBlank() }
                } catch (_: JSONException) {
                    null
                }
                throw IOException(
                    detail ?: "$resourceName request failed with HTTP ${response.statusCode}"
                )
            }
        }
    }

    protected suspend fun postWithoutBody(requestUrl: String, resourceName: String) {
        withContext(Dispatchers.IO) {
            val response = fuel.post {
                url = requestUrl
                body = ""
            }
            if (response.statusCode !in 200..299) {
                throw IOException("$resourceName request failed with HTTP ${response.statusCode}")
            }
        }
    }

    protected suspend fun sendName(requestUrl: String, name: String) {
        postName(requestUrl, name)
    }
}
