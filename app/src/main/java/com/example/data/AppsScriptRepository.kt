package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object AppsScriptRepository {
    private const val WEB_APP_URL = "https://script.google.com/macros/s/AKfycbwU9R1mYVn3ohIHGxwVFOH7ehbugtmJZOp1-iaXfW_iloWbC1E6zqGKb62gKVBUPi0h4Q/exec"

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()

    private val JSON = "application/json; charset=utf-8".toMediaType()

    suspend fun postAction(action: String, payload: Map<String, Any?> = emptyMap()): JSONObject = withContext(Dispatchers.IO) {
        val jsonMap = mutableMapOf<String, Any?>("action" to action)
        jsonMap.putAll(payload)
        val jsonBody = JSONObject(jsonMap).toString()

        val request = Request.Builder()
            .url(WEB_APP_URL)
            .post(jsonBody.toRequestBody(JSON))
            .build()

        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw Exception("Gagal terhubung ke server (HTTP ${response.code})")
            }
            val responseBody = response.body?.string() ?: throw EmptyStackException() // or empty body
            val jsonRes = JSONObject(responseBody)
            if (jsonRes.optBoolean("ok", false)) {
                return@withContext jsonRes.optJSONObject("data") ?: JSONObject()
            } else {
                throw Exception(jsonRes.optString("error", "Terjadi kesalahan pada server Apps Script."))
            }
        }
    }

    suspend fun fetchQuota(): QuotaConfig = try {
        val data = postAction("getQuota")
        QuotaConfig(
            totalQuota = data.optInt("totalQuota", 500),
            usedQuota = data.optInt("usedQuota", 0)
        )
    } catch (e: Exception) {
        QuotaConfig(500, 0)
    }
}

class EmptyStackException : Exception("Response body kosong")
