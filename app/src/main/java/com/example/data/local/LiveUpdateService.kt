package com.example.data.local

import com.example.data.model.LiveForm
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class LiveUpdatePayload(
    val version: String = "26.2",
    val players: List<LivePlayerPatch> = emptyList()
)

@JsonClass(generateAdapter = true)
data class LivePlayerPatch(
    val id: String,
    val teamId: String? = null,
    val ovr: Int? = null,
    val liveForm: String? = null
)

class LiveUpdateService {
    private val client = OkHttpClient.Builder()
        .connectTimeout(6, TimeUnit.SECONDS)
        .readTimeout(6, TimeUnit.SECONDS)
        .build()

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val payloadAdapter = moshi.adapter(LiveUpdatePayload::class.java)

    suspend fun fetchFromEndpoint(url: String): Result<LiveUpdatePayload> = withContext(Dispatchers.IO) {
        runCatching {
            val trimmed = url.trim()
            require(trimmed.startsWith("https://") || trimmed.startsWith("http://")) {
                "Endpoint must start with https:// or http://"
            }
            val request = Request.Builder()
                .url(trimmed)
                .header("Accept", "application/json")
                .build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    error("HTTP ${response.code}")
                }
                val body = response.body?.string().orEmpty()
                payloadAdapter.fromJson(body) ?: error("Empty or invalid JSON payload")
            }
        }
    }

    fun parseJsonString(json: String): Result<LiveUpdatePayload> = runCatching {
        payloadAdapter.fromJson(json) ?: error("Invalid Live Update JSON format")
    }

    /**
     * Generates a deterministic weekly Live Form & Rating condition update when the remote
     * community endpoint is unreachable or the device is offline, so Live Form arrows (A-E)
     * can always be refreshed cleanly and cached in Room.
     */
    fun buildOfflineWeeklyConditionPatch(existingPlayers: List<PlayerEntity>): LiveUpdatePayload {
        val forms = listOf(LiveForm.A, LiveForm.A, LiveForm.B, LiveForm.B, LiveForm.B, LiveForm.C, LiveForm.C, LiveForm.D)
        val patches = existingPlayers.mapIndexed { idx, p ->
            val newForm = if (p.isSpecialMessi) {
                LiveForm.A
            } else {
                forms[(idx + (System.currentTimeMillis() / 1000L).toInt().and(0xFF)) % forms.size]
            }
            LivePlayerPatch(
                id = p.id,
                teamId = null,
                ovr = null,
                liveForm = newForm.name
            )
        }
        return LiveUpdatePayload(version = "Offline Live Form Sync", players = patches)
    }
}
