package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface WallpaperDao {
    @Query("SELECT * FROM wallpapers ORDER BY timestamp DESC, arriveHour DESC")
    fun getAllWallpapersFlow(): Flow<List<WallpaperEntity>>

    @Query("SELECT * FROM wallpapers WHERE category = :category ORDER BY timestamp DESC, arriveHour DESC")
    fun getWallpapersByCategoryFlow(category: String): Flow<List<WallpaperEntity>>

    @Query("SELECT * FROM wallpapers WHERE isFavorite = 1 ORDER BY timestamp DESC")
    fun getFavoriteWallpapersFlow(): Flow<List<WallpaperEntity>>

    @Query("SELECT * FROM wallpapers WHERE isDownloaded = 1 ORDER BY timestamp DESC")
    fun getDownloadedWallpapersFlow(): Flow<List<WallpaperEntity>>

    @Query("SELECT * FROM wallpapers WHERE id = :id LIMIT 1")
    suspend fun getWallpaperById(id: String): WallpaperEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWallpapers(wallpapers: List<WallpaperEntity>)

    @Query("UPDATE wallpapers SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun updateFavoriteStatus(id: String, isFavorite: Boolean)

    @Query("UPDATE wallpapers SET isDownloaded = :isDownloaded WHERE id = :id")
    suspend fun updateDownloadedStatus(id: String, isDownloaded: Boolean)

    @Query("SELECT * FROM collections ORDER BY name ASC")
    fun getAllCollectionsFlow(): Flow<List<CollectionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCollection(collection: CollectionEntity)

    @Query("DELETE FROM collections WHERE id = :id")
    suspend fun deleteCollection(id: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCrossRef(ref: CollectionWallpaperCrossRef)

    @Query("DELETE FROM collection_wallpaper_cross_ref WHERE collectionId = :colId AND wallpaperId = :wallId")
    suspend fun deleteCrossRef(colId: String, wallId: String)

    @Query("SELECT * FROM collection_wallpaper_cross_ref")
    fun getAllCrossRefsFlow(): Flow<List<CollectionWallpaperCrossRef>>

    @Query("""
        SELECT * FROM wallpapers 
        INNER JOIN collection_wallpaper_cross_ref ON wallpapers.id = collection_wallpaper_cross_ref.wallpaperId 
        WHERE collection_wallpaper_cross_ref.collectionId = :collectionId 
        ORDER BY wallpapers.timestamp DESC
    """)
    fun getWallpapersForCollectionFlow(collectionId: String): Flow<List<WallpaperEntity>>
}
