package com.example.data

import kotlinx.coroutines.flow.Flow

class WallpaperRepository(private val wallpaperDao: WallpaperDao) {

    fun getAllWallpapersFlow(): Flow<List<WallpaperEntity>> =
        wallpaperDao.getAllWallpapersFlow()

    fun getWallpapersByCategory(category: String): Flow<List<WallpaperEntity>> =
        wallpaperDao.getWallpapersByCategoryFlow(category)

    fun getFavoriteWallpapers(): Flow<List<WallpaperEntity>> =
        wallpaperDao.getFavoriteWallpapersFlow()

    fun getDownloadedWallpapers(): Flow<List<WallpaperEntity>> =
        wallpaperDao.getDownloadedWallpapersFlow()

    suspend fun getWallpaperById(id: String): WallpaperEntity? =
        wallpaperDao.getWallpaperById(id)

    suspend fun insertWallpapers(wallpapers: List<WallpaperEntity>) {
        wallpaperDao.insertWallpapers(wallpapers)
    }

    suspend fun toggleFavorite(id: String, isFavorite: Boolean) {
        wallpaperDao.updateFavoriteStatus(id, isFavorite)
    }

    suspend fun setDownloaded(id: String, isDownloaded: Boolean) {
        wallpaperDao.updateDownloadedStatus(id, isDownloaded)
    }

    fun getAllCollectionsFlow(): Flow<List<CollectionEntity>> =
        wallpaperDao.getAllCollectionsFlow()

    suspend fun createCollection(collection: CollectionEntity) {
        wallpaperDao.insertCollection(collection)
    }

    suspend fun deleteCollection(id: String) {
        wallpaperDao.deleteCollection(id)
    }

    suspend fun addWallpaperToCollection(collectionId: String, wallpaperId: String) {
        wallpaperDao.insertCrossRef(CollectionWallpaperCrossRef(collectionId, wallpaperId))
    }

    suspend fun removeWallpaperFromCollection(collectionId: String, wallpaperId: String) {
        wallpaperDao.deleteCrossRef(collectionId, wallpaperId)
    }

    fun getAllCrossRefsFlow(): Flow<List<CollectionWallpaperCrossRef>> =
        wallpaperDao.getAllCrossRefsFlow()

    fun getWallpapersForCollection(collectionId: String): Flow<List<WallpaperEntity>> =
        wallpaperDao.getWallpapersForCollectionFlow(collectionId)
}
