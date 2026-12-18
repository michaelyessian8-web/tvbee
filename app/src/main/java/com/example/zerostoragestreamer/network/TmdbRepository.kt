package com.example.zerostoragestreamer.network

import com.example.zerostoragestreamer.BuildConfig
import com.example.zerostoragestreamer.data.model.MediaItem
import com.example.zerostoragestreamer.util.MagnetParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.io.IOException

class TmdbRepository(
    private val apiKey: String,
    private val context: android.content.Context
) {
    private val retrofit: Retrofit
    private val api: TmdbApi

    init {
        val client = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val request = chain.request().newBuilder()
                    .header("Authorization", "Bearer $apiKey")
                    .build()
                chain.proceed(request)
            }
            .build()

        retrofit = Retrofit.Builder()
            .baseUrl("https://api.themoviedb.org/3/")
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create())
            .build()

        api = retrofit.create(TmdbApi::class.java)
    }

    suspend fun searchAndCreateItem(magnetUri: String): MediaItem? = withContext(Dispatchers.IO) {
        val parsed = MagnetParser.parse(magnetUri) ?: return@withContext null
        val query = parsed.cleanTitle
        val search = api.searchMulti(query)
        val result = search.results.firstOrNull { it.title.lowercase() == parsed.cleanTitle.lowercase() ||
            it.title.contains(parsed.cleanTitle, ignoreCase = true) }

        return@withContext if (result != null) {
            val tmdbId = result.id
            val mediaType = if (result.mediaType == "movie") "movie" else "tv"
            val poster = TmdbUtils.posterUrl(result.posterPath)
            val backdrop = TmdbUtils.backdropUrl(result.backdropPath)
            val overview = result.overview ?: ""

            MediaItem(
                tmdbId = tmdbId,
                mediaType = mediaType,
                title = result.title,
                overview = overview,
                posterUrl = poster,
                backdropUrl = backdrop,
                magnetUri = magnetUri,
                seasonNumber = parsed.season,
                episodeNumber = parsed.episode,
                addedAt = System.currentTimeMillis()
            )
        } else null
    }
}