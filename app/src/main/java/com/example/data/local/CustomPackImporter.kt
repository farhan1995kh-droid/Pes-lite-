package com.example.data.local

import android.content.Context
import android.net.Uri
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

@JsonClass(generateAdapter = true)
data class CustomKitPackJson(
    val packName: String = "Custom Pack",
    val teams: List<CustomTeamOverrideJson> = emptyList()
)

@JsonClass(generateAdapter = true)
data class CustomTeamOverrideJson(
    val teamId: String,
    val primaryHex: String? = null,
    val secondaryHex: String? = null
)

class CustomPackImporter(private val context: Context) {

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val packAdapter = moshi.adapter(CustomKitPackJson::class.java)

    /**
     * Copies a user-selected PNG image from Android's zero-permission Photo Picker / SAF
     * into app-internal storage so it remains persistently available offline.
     */
    suspend fun copyImageAssetLocally(uri: Uri, filePrefix: String): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val dir = File(context.filesDir, "custom_packs").apply { mkdirs() }
            val outFile = File(dir, "${filePrefix}_${System.currentTimeMillis()}.png")
            context.contentResolver.openInputStream(uri)?.use { input ->
                outFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            } ?: error("Unable to open selected image")
            outFile.absolutePath
        }
    }

    suspend fun parseKitPackJsonFromUri(uri: Uri): Result<CustomKitPackJson> = withContext(Dispatchers.IO) {
        runCatching {
            val raw = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                ?: error("Unable to read JSON pack")
            packAdapter.fromJson(raw) ?: error("Invalid JSON pack schema")
        }
    }

    fun parseHexColorOrNull(hex: String?): Long? {
        if (hex.isNullOrBlank()) return null
        val cleaned = hex.trim().removePrefix("#")
        val full = when (cleaned.length) {
            6 -> "FF$cleaned"
            8 -> cleaned
            else -> return null
        }
        return full.toLongOrNull(16)
    }
}
