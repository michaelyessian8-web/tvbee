package com.example.zerostoragestreamer.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "media_items")
data class MediaItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val tmdbId: Int,
    val mediaType: String,
    val title: String,
    val overview: String,
    val posterUrl: String,
    val backdropUrl: String,
    val magnetUri: String,
    val seasonNumber: Int? = null,
    val episodeNumber: Int? = null,
    val addedAt: Long = System.currentTimeMillis()
)