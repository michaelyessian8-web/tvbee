package com.example.zerostoragestreamer.repository

import android.content.Context
import android.util.Log
import okhttp3.*
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import kotlinx.coroutines.*
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.IOException
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

private const val BASE_URL = "http://127.0.0.1:8090"
private val client = OkHttpClient.Builder()
    .readTimeout(0, TimeUnit.MILLISECONDS)
    .connectTimeout(0, TimeUnit.MILLISECONDS)
    .build()
private val json = Json { ignoreUnknownKeys = true; prettyPrint = false }

data class SettingsRequest(
    val action: String = "set",
    val sets: String = """{"CacheSize":67108864,"ReaderReadAHead":95,"PreloadCache":20,"UseDisk":false,"RemoveCacheOnDrop":true}"""
)

data class AddTorrentRequest(
    val action: String = "add",
    val link: String,
    val save_to_db: Boolean = false
)

data class GetTorrentRequest(
    val action: String = "get",
    val hash: String
)

data class TorrentFile(
    val path: String,
    val size: Long,
    val piece_length: Int,
    val pieces: String,
    val index: Int
)

@Serializable
data class AddTorrentResponse(
    val status: String,
    val hash: String
)

@Serializable
data class GetTorrentResponse(
    val status: String,
    val hash: String,
    val file_stats: List<TorrentFile>
)

class TorrServerRepository(private val context: Context) {

    private val scope = CoroutineScope(Dispatchers.IO)

    suspend fun isServerAlive(): Boolean {
        val request = Request.Builder()
            .url("$BASE_URL/echo")
            .build()
        return try {
            client.newCall(request).execute().use { it.isSuccessful }
        } catch (e: IOException) {
            false
        }
    }

    suspend fun enforceRamOnlyMode() {
        val settings = SettingsRequest()
        val body = settings.toRequestBody(MediaType.get("application/json".toMediaTypeOrNull()))
        val request = Request.Builder()
            .url("$BASE_URL/settings")
            .post(body)
            .build()
        client.newCall(request).execute().use { resp ->
            if (!resp.isSuccessful) {
                Log.e("TorrServerRepo", "Failed to set RAM-only mode: ${resp.code}")
                throw IOException("TorrServer settings failed")
            }
        }
    }

    suspend fun resolveStreamUrl(magnetUri: String, season: Int?, episode: Int?): String? = withContext(Dispatchers.IO) {
        val addReq = AddTorrentRequest(link = magnetUri)
        val addBody = addReq.toRequestBody(MediaType.get("application/json".toMediaTypeOrNull()))
        val addReqObj = Request.Builder()
            .url("$BASE_URL/torrents")
            .post(addBody)
            .build()
        val addResp = client.newCall(addReqObj).execute()
        if (!addResp.isSuccessful) {
            Log.e("TorrServerRepo", "Failed to add torrent: ${addResp.code}")
            return@withContext null
        }
        val addJson = json.decodeFromString<String>(addResp.body?.string() ?: "")
        val hash = json.decodeFromString<AddTorrentResponse>(addJson).hash

        var fileStats: List<TorrentFile> = emptyList()
        var attempts = 0
        while (attempts < 15 && fileStats.isEmpty()) {
            Thread.sleep(1000)
            val getReq = GetTorrentRequest(hash = hash)
            val getBody = getReq.toRequestBody(MediaType.get("application/json".toMediaTypeOrNull()))
            val getReqObj = Request.Builder()
                .url("$BASE_URL/torrents")
                .post(getBody)
                .build()
            val getResp = client.newCall(getReqObj).execute()
            if (getResp.isSuccessful) {
                val respJson = json.decodeFromString<String>(getResp.body?.string() ?: "")
                fileStats = json.decodeFromString<List<TorrentFile>>(json.decodeFromString<GetTorrentResponse>(respJson).file_stats)
            } else {
                Log.w("TorrServerRepo", "Polling getTorrent failed (${getResp.code})")
            }
            attempts++
        }

        if (fileStats.isEmpty()) return@withContext null

        val videoFiles = fileStats.filter {
            listOf("mkv", "mp4", "avi", "mov", "webm", "ts", "m4v").contains(
                it.path.split(".").lastOrNull()?.lowercase()
            )
        }
        val chosenFile = if (season != null && episode != null) {
            videoFiles.firstOrNull { it.path.matches(Regex("(?i)s${season}?x${episode}|s${season}e${episode}")) }
                ?: videoFiles.maxByOrNull { it.size } ?: videoFiles.first()
        } else {
            videoFiles.maxByOrNull { it.size } ?: videoFiles.first()
        } ?: videoFiles.first()

        val encodedFile = URLEncoder.encode(chosenFile.path, "UTF-8")
        val url = "http://127.0.0/$encodedFile?link=$hash&index=${chosenFile.index}&play"
        url
    }

    suspend fun releaseStream(hash: String) {
        val remReq = GetTorrentRequest(hash = hash).toRequestBody(MediaType.get("application/json".toMediaTypeOrNull()))
        val request = Request.Builder()
            .url("$BASE_URL/torrents")
            .post(remReq)
            .build()
        client.newCall(request).execute().use { resp ->
            if (!resp.isSuccessful) {
                Log.e("TorrServerRepo", "Failed to release torrent $hash: ${resp.code}")
            }
        }
    }
}