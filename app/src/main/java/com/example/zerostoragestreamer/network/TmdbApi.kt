package com.example.zerostoragestreamer.network

import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface TmdbApi {
    @GET("search/multi")
    suspend fun searchMulti(@Query("query") query: String): SearchResponse

    @GET("movie/{id}")
    suspend fun getMovie(@Path("id") id: Int): MovieDetails

    @GET("tv/{id}")
    suspend fun getTvShow(@Path("id") id: Int): TvShowDetails
}

data class SearchResponse(
    @SerializedName("results") val results: List<SearchResult>
)

data class SearchResult(
    @SerializedName("id") val id: Int,
    @SerializedName("media_type") val mediaType: String,
    @SerializedName("title") val title: String,
    @SerializedName("release_date") val releaseDate: String?,
    @SerializedName("poster_path") val posterPath: String?,
    @SerializedName("backdrop_path") val backdropPath: String?,
    @SerializedName("first_air_date") val firstAirDate: String?,
    @SerializedName("episode_count") val episodeCount: Int?,
    @SerializedName("total_episodes") val totalEpisodes: Int?,
    @SerializedName("number") val seasonNumber: Int?
)

data class MovieDetails(
    @SerializedName("poster_path") val posterPath: String?,
    @SerializedName("backdrop_path") val backdropPath: String?,
    @SerializedName("overview") val overview: String
)

data class TvShowDetails(
    @SerializedName("poster_path") val posterPath: String?,
    @SerializedName("backdrop_path") val backdropPath: String?,
    @SerializedName("overview") val overview: String,
    @SerializedName("first_air_date") val firstAirDate: String?,
    @SerializedName("episode_count") val episodeCount: Int?,
    @SerializedName("total_episodes") val totalEpisodes: Int?
)

object TmdbUtils {
    fun posterUrl(path: String?): String = path?.let { "https://image.tmdb.org/t/p/w500$it" } ?: ""
    fun backdropUrl(path: String?): String = path?.let { "https://image.tmdb.org/t/p/w500$it" } ?: ""
}