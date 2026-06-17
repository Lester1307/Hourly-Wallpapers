package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "wallpapers")
data class WallpaperEntity(
    @PrimaryKey val id: String,
    val title: String,
    val photographer: String,
    val category: String,
    val imageUrl: String,
    val arriveHour: Int, // Hour index (0, 1, 2, ...) indicating when it unlocks
    val timestamp: Long, // Saved time
    val isFavorite: Boolean = false,
    val isDownloaded: Boolean = false
)
