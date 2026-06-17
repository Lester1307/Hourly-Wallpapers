package com.example.viewmodel

import android.app.Application
import android.app.WallpaperManager
import android.content.ContentValues
import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import coil.Coil
import coil.request.ImageRequest
import coil.request.SuccessResult
import com.example.data.CollectionEntity
import com.example.data.CollectionWallpaperCrossRef
import com.example.data.WallpaperDatabase
import com.example.data.WallpaperDataset
import com.example.data.WallpaperEntity
import com.example.data.WallpaperRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.OutputStream
import java.util.UUID

class WallpaperViewModel(application: Application) : AndroidViewModel(application) {
    private val db = WallpaperDatabase.getDatabase(application)
    private val repository = WallpaperRepository(db.wallpaperDao())

    // Tracks simulated current hour, starts at 0
    private val _simulatedHour = MutableStateFlow(0)
    val simulatedHour: StateFlow<Int> = _simulatedHour.asStateFlow()

    // Active Category/Filter Tab
    private val _activeTab = MutableStateFlow("ALL") // ALL, NATURE, ABSTRACT, ANIMALS, MINIMALIST, COSMIC, NEON CITY, ARCHITECTURE, FAVORITES, DOWNLOADS, COLLECTIONS
    val activeTab: StateFlow<String> = _activeTab.asStateFlow()

    // Wallpaper selected for full-screen view/preview
    private val _selectedWallpaper = MutableStateFlow<WallpaperEntity?>(null)
    val selectedWallpaper: StateFlow<WallpaperEntity?> = _selectedWallpaper.asStateFlow()

    // Active Custom Collection ID selected in library
    private val _selectedCollectionId = MutableStateFlow<String?>(null)
    val selectedCollectionId: StateFlow<String?> = _selectedCollectionId.asStateFlow()

    // Overlay action feedback messages (e.g., loading, success, error)
    private val _actionState = MutableStateFlow<ActionState>(ActionState.Idle)
    val actionState: StateFlow<ActionState> = _actionState.asStateFlow()

    // --- Wallpaper of the Day (WOTD) Cycle Flow ---
    private val _currentDaySeed = MutableStateFlow(0) // Cycles 0 to 4
    val currentDaySeed: StateFlow<Int> = _currentDaySeed.asStateFlow()

    // Seed preset database and some starter Collections on startup
    init {
        viewModelScope.launch(Dispatchers.IO) {
            repository.insertWallpapers(WallpaperDataset.wallpapers)
            
            // Insert initial collections
            repository.createCollection(CollectionEntity("col_1", "Minimal Vibes"))
            repository.createCollection(CollectionEntity("col_2", "Aesthetic Fumes"))
            
            // Map a few presets
            repository.addWallpaperToCollection("col_1", "minimal_1")
            repository.addWallpaperToCollection("col_1", "minimal_2")
            repository.addWallpaperToCollection("col_2", "abstract_1")
        }
    }

    // List of custom named collections
    val collections: StateFlow<List<CollectionEntity>> = repository.getAllCollectionsFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // List of wallpaper cross references to custom collections
    val crossRefs: StateFlow<List<CollectionWallpaperCrossRef>> = repository.getAllCrossRefsFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Map linking wallpaperId -> List of collectionIds it resides in
    val wallpaperCollectionsMap: StateFlow<Map<String, List<String>>> = crossRefs.map { list ->
        list.groupBy({ it.wallpaperId }, { it.collectionId })
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    // Wallpapers that have arrived/unlocked at or before standard hourly indexes
    val availableWallpapers: StateFlow<List<WallpaperEntity>> = combine(
        repository.getAllWallpapersFlow(),
        _simulatedHour,
        _activeTab,
        _selectedCollectionId,
        crossRefs
    ) { allWallpapers, currentHour, activeTab, selectedColId, refs ->
        // Direct filters based on arriveHour (Hourly unlock sequence)
        // Note: WOTD wallpaper ID is always accessible, bypasses hour
        val unlocked = allWallpapers.filter { it.arriveHour <= currentHour || it.id == "wotd_premium_1" }
        
        when {
            activeTab == "ALL" -> unlocked
            activeTab == "FAVORITES" -> unlocked.filter { it.isFavorite }
            activeTab == "DOWNLOADS" -> unlocked.filter { it.isDownloaded }
            activeTab == "COLLECTIONS" && selectedColId != null -> {
                // Return wallpapers in selectedCollectionId
                val allowedIds = refs.filter { it.collectionId == selectedColId }.map { it.wallpaperId }
                unlocked.filter { it.id in allowedIds }
            }
            else -> unlocked.filter { it.category == activeTab }
        }
    }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // List of interactive preset items for the "Wallpaper of the Day"
    private val wotdPresets = listOf(
        WallpaperEntity(
            id = "wotd_premium_1",
            title = "Aurora Zenith Drift",
            photographer = "Cosmic Sky Curator",
            category = "COSMIC",
            imageUrl = "https://images.unsplash.com/photo-1419242902214-272b3f66ee7a?auto=format&fit=crop&w=1080&h=1920&q=85",
            arriveHour = 0,
            timestamp = System.currentTimeMillis()
        ),
        WallpaperEntity(
            id = "wotd_premium_1",
            title = "Sublime Golden Oasis",
            photographer = "Desert Rose Safaris",
            category = "NATURE",
            imageUrl = "https://images.unsplash.com/photo-1509316975850-ff9c5edd0cd9?auto=format&fit=crop&w=1080&h=1920&q=85",
            arriveHour = 0,
            timestamp = System.currentTimeMillis()
        ),
        WallpaperEntity(
            id = "wotd_premium_1",
            title = "Polychromatic Silk Splash",
            photographer = "Studio Neon Fluid",
            category = "ABSTRACT",
            imageUrl = "https://images.unsplash.com/photo-1541701494587-cb58502866ab?auto=format&fit=crop&w=1080&h=1920&q=85",
            arriveHour = 0,
            timestamp = System.currentTimeMillis()
        ),
        WallpaperEntity(
            id = "wotd_premium_1",
            title = "Primal Wolf Shadow",
            photographer = "Fauna Chronicles",
            category = "ANIMALS",
            imageUrl = "https://images.unsplash.com/photo-1470240731273-7821a6eeb6bd?auto=format&fit=crop&w=1080&h=1920&q=85",
            arriveHour = 0,
            timestamp = System.currentTimeMillis()
        ),
        WallpaperEntity(
            id = "wotd_premium_1",
            title = "Prism Lattice Slabs",
            photographer = "Modern Bauhaus",
            category = "ARCHITECTURE",
            imageUrl = "https://images.unsplash.com/photo-1486406146926-c627a92ad1ab?auto=format&fit=crop&w=1080&h=1920&q=85",
            arriveHour = 0,
            timestamp = System.currentTimeMillis()
        )
    )

    // Current Live Wallpaper of the Day reactive state
    val wallpaperOfTheDay: StateFlow<WallpaperEntity> = _currentDaySeed.map { index ->
        val safeIndex = index.coerceIn(0, wotdPresets.size - 1)
        wotdPresets[safeIndex]
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), wotdPresets[0])

    // Highlight featured wallpaper of the hour (highest arrive hour among unlocked items, ignoring special static categories)
    val featuredWallpaper: StateFlow<WallpaperEntity?> = availableWallpapers.map { list ->
        list.filter { it.id != "wotd_premium_1" }.maxByOrNull { it.arriveHour }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // --- Interactive Wallpaper Preset Custom Preview State parameters ---
    private val _previewScale = MutableStateFlow(1.0f) // 1.0 -> 3.0
    val previewScale: StateFlow<Float> = _previewScale.asStateFlow()

    private val _previewOffsetX = MutableStateFlow(0f) // fine tuning X panning
    val previewOffsetX: StateFlow<Float> = _previewOffsetX.asStateFlow()

    private val _previewOffsetY = MutableStateFlow(0f) // fine tuning Y panning
    val previewOffsetY: StateFlow<Float> = _previewOffsetY.asStateFlow()

    private val _previewBrightness = MutableStateFlow(1.0f) // Dim/Brightness filter exposure slider (0.3 -> 1.5f)
    val previewBrightness: StateFlow<Float> = _previewBrightness.asStateFlow()

    private val _previewRotation = MutableStateFlow(0f) // Rotate values: 0f, 90f, 180f, 270f
    val previewRotation: StateFlow<Float> = _previewRotation.asStateFlow()

    private val _previewLayoutOverlay = MutableStateFlow("LOCK") // "LOCK" or "HOME" simulation mode
    val previewLayoutOverlay: StateFlow<String> = _previewLayoutOverlay.asStateFlow()

    fun selectWallpaper(wallpaper: WallpaperEntity?) {
        _selectedWallpaper.value = wallpaper
        _actionState.value = ActionState.Idle
        // Reset preview state for every item selection
        resetPreviewAdjustments()
    }

    fun setTab(tab: String) {
        _activeTab.value = tab
        if (tab != "COLLECTIONS") {
            _selectedCollectionId.value = null
        }
    }

    fun selectCollection(colId: String?) {
        _selectedCollectionId.value = colId
        _activeTab.value = "COLLECTIONS"
    }

    fun advanceHour() {
        if (_simulatedHour.value < 8) {
            _simulatedHour.value += 1
            _actionState.value = ActionState.ToastMessage("Time shifts! New wallpapers arrived for Hour ${_simulatedHour.value}!")
        } else {
            _actionState.value = ActionState.ToastMessage("You've unlocked all premium wallpapers in the cycle!")
        }
    }

    fun resetSimulation() {
        _simulatedHour.value = 0
        _actionState.value = ActionState.ToastMessage("Simulation reset to starting Hour 0.")
    }

    // Simulates cycling days of the week, displaying fresh "Wallpaper of the Day"
    fun advanceDaySeed() {
        val next = (_currentDaySeed.value + 1) % wotdPresets.size
        _currentDaySeed.value = next
        
        // Also inject this new WOTD option into the DB so it is ready for queries
        val currentWOTD = wotdPresets[next]
        viewModelScope.launch(Dispatchers.IO) {
            repository.insertWallpapers(listOf(currentWOTD))
        }
        _actionState.value = ActionState.ToastMessage("A new Premium Day has arrived! Check out the Wallpaper of the Day.")
    }

    fun toggleFavorite(wallpaper: WallpaperEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.toggleFavorite(wallpaper.id, !wallpaper.isFavorite)
            _selectedWallpaper.update { current ->
                if (current?.id == wallpaper.id) {
                    current.copy(isFavorite = !wallpaper.isFavorite)
                } else {
                    current
                }
            }
        }
    }

    // --- Custom Collections managers ---
    fun createCollection(name: String) {
        if (name.isBlank()) return
        viewModelScope.launch(Dispatchers.IO) {
            val randomId = "col_" + UUID.randomUUID().toString().take(6)
            repository.createCollection(CollectionEntity(randomId, name))
            _actionState.value = ActionState.ToastMessage("Collection '$name' created successfully!")
        }
    }

    fun deleteCollection(colId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteCollection(colId)
            if (_selectedCollectionId.value == colId) {
                _selectedCollectionId.value = null
                _activeTab.value = "ALL"
            }
            _actionState.value = ActionState.ToastMessage("Collection removed.")
        }
    }

    fun toggleWallpaperInCollection(collectionId: String, wallpaperId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val map = wallpaperCollectionsMap.value
            val isAssigned = map[wallpaperId]?.contains(collectionId) == true
            if (isAssigned) {
                repository.removeWallpaperFromCollection(collectionId, wallpaperId)
                _actionState.value = ActionState.ToastMessage("Removed from collection")
            } else {
                repository.addWallpaperToCollection(collectionId, wallpaperId)
                _actionState.value = ActionState.ToastMessage("Added to collection")
            }
        }
    }

    // --- Cropping / Fine tuning preset manipulators ---
    fun setPreviewScale(scale: Float) {
        _previewScale.value = scale
    }

    fun setPreviewOffsetX(offsetX: Float) {
        _previewOffsetX.value = offsetX
    }

    fun setPreviewOffsetY(offsetY: Float) {
        _previewOffsetY.value = offsetY
    }

    fun setPreviewBrightness(brightness: Float) {
        _previewBrightness.value = brightness
    }

    fun rotatePreview() {
        val nextRotation = (_previewRotation.value + 90f) % 360f
        _previewRotation.value = nextRotation
    }

    fun setPreviewLayoutOverlay(mode: String) {
        _previewLayoutOverlay.value = mode
    }

    fun resetPreviewAdjustments() {
        _previewScale.value = 1.0f
        _previewOffsetX.value = 0f
        _previewOffsetY.value = 0f
        _previewBrightness.value = 1.0f
        _previewRotation.value = 0f
        _previewLayoutOverlay.value = "LOCK"
    }

    fun clearActionState() {
        _actionState.value = ActionState.Idle
    }

    // Direct Apply Wallpaper set action
    fun applyWallpaper(context: android.content.Context, wallpaper: WallpaperEntity, locationFlag: Int) {
        viewModelScope.launch {
            _actionState.value = ActionState.Loading("Decoding and setting adjusted wallpaper...")
            try {
                // Load original image bitmap and prepare customized software decoding if needed
                val bitmap = withContext(Dispatchers.IO) {
                    val loader = Coil.imageLoader(context)
                    val request = ImageRequest.Builder(context)
                        .data(wallpaper.imageUrl)
                        .allowHardware(false)
                        .build()
                    val result = loader.execute(request)
                    if (result is SuccessResult) {
                        (result.drawable as BitmapDrawable).bitmap
                    } else {
                        null
                    }
                }

                if (bitmap != null) {
                    val appliedBitmap = withContext(Dispatchers.Default) {
                        // We can apply simulated crop & rotation on the raw bitmap to preserve users precise selections!
                        applyAdjustmentsToBitmap(
                            bitmap, 
                            _previewScale.value, 
                            _previewOffsetX.value, 
                            _previewOffsetY.value, 
                            _previewBrightness.value, 
                            _previewRotation.value
                        )
                    }

                    withContext(Dispatchers.IO) {
                        val wallpaperManager = WallpaperManager.getInstance(context)
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                            wallpaperManager.setBitmap(appliedBitmap, null, true, locationFlag)
                        } else {
                            wallpaperManager.setBitmap(appliedBitmap)
                        }
                    }
                    _actionState.value = ActionState.Success("Adjusted wallpaper set successfully!")
                } else {
                    _actionState.value = ActionState.Error("Failed to decode high-resolution source image.")
                }
            } catch (e: Exception) {
                _actionState.value = ActionState.Error("Failed to apply: ${e.localizedMessage}")
            }
        }
    }

    // Render precise bitmap matching users interactive croppings and rotation for saving/setting
    private fun applyAdjustmentsToBitmap(
        src: Bitmap, 
        scale: Float, 
        offsetX: Float, 
        offsetY: Float, 
        brightness: Float, 
        rotationDegrees: Float
    ): Bitmap {
        try {
            var width = src.width
            var height = src.height
            val matrix = android.graphics.Matrix()

            // Handle scale (zoom)
            if (scale != 1.0f) {
                matrix.postScale(scale, scale)
            }

            // Handle rotation
            if (rotationDegrees != 0f) {
                matrix.postRotate(rotationDegrees)
            }

            // Apply X/Y offsets by shifting translation in local coordinate space
            // Offset scales proportionally with the image boundaries
            val translateX = offsetX * (width * 0.1f)
            val translateY = offsetY * (height * 0.1f)
            matrix.postTranslate(translateX, translateY)

            // Reconstruct bitmap
            val adjusted = Bitmap.createBitmap(src, 0, 0, width, height, matrix, true)

            // Apply fine brightness adjustment on intermediate canvas if modified
            if (brightness != 1.0f) {
                val config: Bitmap.Config = adjusted.config ?: Bitmap.Config.ARGB_8888
                val dest = Bitmap.createBitmap(adjusted.width, adjusted.height, config)
                val canvas = android.graphics.Canvas(dest)
                val paint = android.graphics.Paint()
                val colorMatrix = android.graphics.ColorMatrix(floatArrayOf(
                    brightness, 0f, 0f, 0f, 0f,
                    0f, brightness, 0f, 0f, 0f,
                    0f, 0f, brightness, 0f, 0f,
                    0f, 0f, 0f, 1f, 0f
                ))
                paint.colorFilter = android.graphics.ColorMatrixColorFilter(colorMatrix)
                canvas.drawBitmap(adjusted, 0f, 0f, paint)
                return dest
            }

            return adjusted
        } catch (e: Exception) {
            e.printStackTrace()
            return src
        }
    }

    // Direct Download action to device
    fun downloadWallpaper(context: android.content.Context, wallpaper: WallpaperEntity) {
        viewModelScope.launch {
            _actionState.value = ActionState.Loading("Applying adjustments and saving HD image to device...")
            try {
                val success = withContext(Dispatchers.IO) {
                    val loader = Coil.imageLoader(context)
                    val request = ImageRequest.Builder(context)
                        .data(wallpaper.imageUrl)
                        .allowHardware(false)
                        .build()
                    val result = loader.execute(request)
                    if (result is SuccessResult) {
                        val rawBitmap = (result.drawable as BitmapDrawable).bitmap
                        val finalBitmap = applyAdjustmentsToBitmap(
                            rawBitmap,
                            _previewScale.value,
                            _previewOffsetX.value,
                            _previewOffsetY.value,
                            _previewBrightness.value,
                            _previewRotation.value
                        )
                        saveToGallery(context, finalBitmap, "${wallpaper.title.replace(" ", "_")}_HD")
                    } else {
                        false
                    }
                }

                if (success) {
                    repository.setDownloaded(wallpaper.id, true)
                    _selectedWallpaper.update { current ->
                        if (current?.id == wallpaper.id) {
                            current.copy(isDownloaded = true)
                        } else {
                            current
                        }
                    }
                    _actionState.value = ActionState.Success("Adjusted HD image saved to device gallery!")
                } else {
                    _actionState.value = ActionState.Error("Download failed. Image decoding error.")
                }
            } catch (e: Exception) {
                _actionState.value = ActionState.Error("Download failed: ${e.localizedMessage}")
            }
        }
    }

    private fun saveToGallery(context: android.content.Context, bitmap: Bitmap, name: String): Boolean {
        var outputStream: OutputStream? = null
        var isSuccess = false
        try {
            val filename = "${name}_${System.currentTimeMillis()}.jpg"
            val resolver = context.contentResolver

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val contentValues = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, filename)
                    put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg")
                    put(MediaStore.MediaColumns.RELATIVE_PATH, "Pictures/HourlyWallpapers")
                }
                val imageUri: Uri? = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
                if (imageUri != null) {
                    outputStream = resolver.openOutputStream(imageUri)
                }
            } else {
                val imagesDir = android.os.Environment.getExternalStoragePublicDirectory(android.os.Environment.DIRECTORY_PICTURES).toString()
                val wallpaperFolder = java.io.File(imagesDir, "HourlyWallpapers")
                if (!wallpaperFolder.exists()) {
                    wallpaperFolder.mkdirs()
                }
                val imageFile = java.io.File(wallpaperFolder, filename)
                outputStream = java.io.FileOutputStream(imageFile)
                
                val mediaScanIntent = android.content.Intent(android.content.Intent.ACTION_MEDIA_SCANNER_SCAN_FILE)
                val contentUri = Uri.fromFile(imageFile)
                mediaScanIntent.data = contentUri
                context.sendBroadcast(mediaScanIntent)
            }

            if (outputStream != null) {
                bitmap.compress(Bitmap.CompressFormat.JPEG, 100, outputStream)
                outputStream.flush()
                isSuccess = true
            }
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            outputStream?.close()
        }
        return isSuccess
    }
}
