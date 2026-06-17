package com.example

import android.app.WallpaperManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.data.CollectionEntity
import com.example.data.WallpaperEntity
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.ActionState
import com.example.viewmodel.WallpaperViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val viewModel: WallpaperViewModel = viewModel()
                WallpaperApp(viewModel)
            }
        }
    }
}

@Composable
fun WallpaperApp(viewModel: WallpaperViewModel) {
    val context = LocalContext.current
    val availableWallpapers by viewModel.availableWallpapers.collectAsState()
    val featuredWallpaper by viewModel.featuredWallpaper.collectAsState()
    val simulatedHour by viewModel.simulatedHour.collectAsState()
    val activeTab by viewModel.activeTab.collectAsState()
    val selectedWallpaper by viewModel.selectedWallpaper.collectAsState()
    val actionState by viewModel.actionState.collectAsState()
    
    // Collections
    val collections by viewModel.collections.collectAsState()
    val wallpaperMap by viewModel.wallpaperCollectionsMap.collectAsState()
    val currentDaySeed by viewModel.currentDaySeed.collectAsState()
    val wotd by viewModel.wallpaperOfTheDay.collectAsState()

    var showApplyDialog by remember { mutableStateOf(false) }
    var showCreateCollectionDialog by remember { mutableStateOf(false) }
    var showAddToCollectionDialog by remember { mutableStateOf(false) }
    
    // Side-effects mapping (Toasts)
    LaunchedEffect(actionState) {
        when (val state = actionState) {
            is ActionState.Success -> {
                Toast.makeText(context, state.successMsg, Toast.LENGTH_LONG).show()
                viewModel.clearActionState()
            }
            is ActionState.Error -> {
                Toast.makeText(context, state.errorMsg, Toast.LENGTH_LONG).show()
                viewModel.clearActionState()
            }
            is ActionState.ToastMessage -> {
                Toast.makeText(context, state.text, Toast.LENGTH_SHORT).show()
                viewModel.clearActionState()
            }
            else -> {}
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF07050A))
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF0A0710),
                            Color(0xFF050408),
                            Color(0xFF110B1E)
                        )
                    )
                )
        ) {
            // Main Grid Catalog
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(bottom = 120.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
            ) {
                // Header Titles, Daily Hero Drop & Custom Collections Row
                item(span = { GridItemSpan(2) }) {
                    Column {
                        Spacer(modifier = Modifier.height(20.dp))
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "CHROMA",
                                        fontSize = 30.sp,
                                        fontFamily = FontFamily.SansSerif,
                                        fontWeight = FontWeight.Light,
                                        color = Color(0xFFF5E6FF),
                                        letterSpacing = 6.sp
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(Color(0xFFD0BCFF).copy(alpha = 0.15f))
                                            .border(0.5.dp, Color(0xFFD0BCFF).copy(alpha = 0.4f), RoundedCornerShape(6.dp))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "PRO",
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFFD0BCFF),
                                            letterSpacing = 1.sp
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "HOURLY TIMELINE • PREMIUM ACCENT FEEDS",
                                    fontSize = 9.sp,
                                    color = Color(0xFFA5A0B2),
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.5.sp
                                )
                            }

                            // Simulation Control Indicator
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color(0xFF1E1A24))
                                    .clickable { viewModel.advanceHour() }
                                    .border(1.dp, Color(0xFFD0BCFF).copy(alpha = 0.25f), RoundedCornerShape(16.dp))
                                    .padding(horizontal = 14.dp, vertical = 10.dp)
                                    .testTag("simulation_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFF00FF88)) // Green pulsing status dot
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Hour $simulatedHour/8",
                                        color = Color(0xFFEADDFF),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.5.sp
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(
                                        imageVector = Icons.Default.Refresh,
                                        contentDescription = "Trigger refresh simulated hour",
                                        tint = Color(0xFFD0BCFF),
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Hourly drop simulator quick hub helper
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFD0BCFF).copy(alpha = 0.04f)),
                            border = BorderStroke(1.dp, Color(0xFFD0BCFF).copy(alpha = 0.15f)),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF49454F)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Info,
                                        contentDescription = "Info icon",
                                        tint = Color(0xFFD0BCFF),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Hourly Unlocks Sequencing",
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Tap the top-right button to simulate an hour passing and unlock fresh arrivals!",
                                        color = Color(0xFFCAC4D0),
                                        fontSize = 10.sp,
                                        lineHeight = 14.sp
                                    )
                                }
                                if (simulatedHour > 0) {
                                    IconButton(
                                        onClick = { viewModel.resetSimulation() },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Refresh,
                                            contentDescription = "Reset",
                                            tint = Color.Red.copy(alpha = 0.8f),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        // --- 🌟 WALLPAPER OF THE DAY (WOTD) SECTION 🌟 ---
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFD0BCFF))
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "WALLPAPER OF THE DAY",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFD0BCFF),
                                    letterSpacing = 1.5.sp
                                )
                            }

                            // Cycle day simulator helper
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF381E72))
                                    .clickable { viewModel.advanceDaySeed() }
                                    .padding(horizontal = 10.dp, vertical = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Refresh,
                                        contentDescription = "Next Day",
                                        tint = Color.White,
                                        modifier = Modifier.size(10.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Cycle Day",
                                        color = Color.White,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Card(
                            shape = RoundedCornerShape(24.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
                            border = BorderStroke(1.dp, Color(0xFFD0BCFF).copy(alpha = 0.3f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1.68f)
                                .clip(RoundedCornerShape(24.dp))
                                .clickable { viewModel.selectWallpaper(wotd) }
                                .testTag("wotd_hero_card")
                        ) {
                            Box(modifier = Modifier.fillMaxSize()) {
                                AsyncImage(
                                    model = wotd.imageUrl,
                                    contentDescription = "Wallpaper of the Day",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )

                                // Gorgeous soft overlay gradient
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                colors = listOf(
                                                    Color.Transparent,
                                                    Color.Black.copy(alpha = 0.9f)
                                                ),
                                                startY = 100f
                                            )
                                        )
                                )

                                // Banner indicator
                                Box(
                                    modifier = Modifier
                                        .padding(12.dp)
                                        .align(Alignment.TopEnd)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(0xFF21005D))
                                        .border(1.dp, Color(0xFFD0BCFF).copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.Star,
                                            contentDescription = null,
                                            tint = Color(0xFFD0BCFF),
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "PREMIUM DAY SPEC",
                                            color = Color(0xFFEADDFF),
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                }

                                // Details info
                                Column(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(16.dp)
                                ) {
                                    Text(
                                        text = wotd.title,
                                        color = Color.White,
                                        fontSize = 19.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = "By ${wotd.photographer}",
                                            color = Color(0xFFCAC4D0),
                                            fontSize = 11.sp
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Box(
                                            modifier = Modifier
                                                .size(3.dp)
                                                .clip(CircleShape)
                                                .background(Color.Gray)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = wotd.category,
                                            color = Color(0xFFD0BCFF),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        // Category Pill Selector
                        CategoryTabsRow(activeTab = activeTab, onTabSelected = { viewModel.setTab(it) })

                        Spacer(modifier = Modifier.height(14.dp))

                        // Custom Collection Browser Sub-view
                        if (activeTab == "COLLECTIONS") {
                            Text(
                                text = "CUSTOM NAME COLLECTIONS",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFD0BCFF),
                                letterSpacing = 1.2.sp,
                                modifier = Modifier.padding(bottom = 6.dp)
                            )

                            // Horizontally scrolls collections
                            LazyRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                item {
                                    // Add collection button
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(Color(0xFF381E72).copy(alpha = 0.4f))
                                            .border(1.dp, Color(0xFFD0BCFF).copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                                            .clickable { showCreateCollectionDialog = true }
                                            .padding(horizontal = 14.dp, vertical = 10.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Default.Add,
                                                contentDescription = "Add Collection",
                                                tint = Color(0xFFD0BCFF),
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "New Folder",
                                                color = Color(0xFFD0BCFF),
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }

                                items(collections) { folder ->
                                    val isSelected = viewModel.selectedCollectionId.collectAsState().value == folder.id
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(if (isSelected) Color(0xFFD0BCFF) else Color(0xFF2B2930))
                                            .clickable { 
                                                if (isSelected) {
                                                    viewModel.selectCollection(null)
                                                } else {
                                                    viewModel.selectCollection(folder.id)
                                                }
                                            }
                                            .padding(horizontal = 14.dp, vertical = 10.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Default.Folder,
                                                contentDescription = null,
                                                tint = if (isSelected) Color(0xFF381E72) else Color(0xFF938F99),
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = folder.name,
                                                color = if (isSelected) Color(0xFF21005D) else Color.White,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            if (!isSelected) {
                                                Spacer(modifier = Modifier.width(10.dp))
                                                Icon(
                                                    imageVector = Icons.Default.Delete,
                                                    contentDescription = "Delete",
                                                    tint = Color.Red.copy(alpha = 0.5f),
                                                    modifier = Modifier
                                                        .size(12.dp)
                                                        .clickable { viewModel.deleteCollection(folder.id) }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                        }

                        Text(
                            text = when (activeTab) {
                                "FAVORITES" -> "My Starred Collections"
                                "DOWNLOADS" -> "Saved Offline Gallery"
                                "COLLECTIONS" -> "Collection Items"
                                else -> "All HD Drops ($activeTab)"
                            },
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                    }
                }

                // Grid Catalog items
                if (availableWallpapers.isEmpty()) {
                    item(span = { GridItemSpan(2) }) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Folder,
                                contentDescription = "No images",
                                tint = Color(0xFF938F99),
                                modifier = Modifier.size(42.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Empty folder or category catalog.",
                                color = Color(0xFF938F99),
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    items(availableWallpapers, key = { it.id }) { item ->
                        WallpaperGridItem(
                            wallpaper = item,
                            onClick = { viewModel.selectWallpaper(item) }
                        )
                    }
                }
            }

            // Dialog for choosing/creating folder
            if (showCreateCollectionDialog) {
                var newFolderName by remember { mutableStateOf("") }
                Dialog(onDismissRequest = { showCreateCollectionDialog = false }) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1B1F)),
                        border = BorderStroke(1.dp, Color(0xFF49454F)),
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Create Collection",
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Gather and sort your favorite wallpapers into folders",
                                color = Color(0xFFCAC4D0),
                                fontSize = 11.sp,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(20.dp))

                            OutlinedTextField(
                                value = newFolderName,
                                onValueChange = { newFolderName = it },
                                label = { Text("Folder Name", color = Color(0xFFD0BCFF)) },
                                modifier = Modifier.fillMaxWidth().testTag("folder_input_field"),
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color(0xFFD0BCFF),
                                    unfocusedBorderColor = Color(0xFF49454F),
                                    focusedLabelColor = Color(0xFFD0BCFF),
                                    unfocusedLabelColor = Color(0xFF938F99),
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White
                                )
                            )

                            Spacer(modifier = Modifier.height(24.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                Button(
                                    onClick = { showCreateCollectionDialog = false },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent)
                                ) {
                                    Text("Cancel", color = Color(0xFFD0BCFF))
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Button(
                                    onClick = {
                                        if (newFolderName.isNotBlank()) {
                                            viewModel.createCollection(newFolderName)
                                            showCreateCollectionDialog = false
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF381E72))
                                ) {
                                    Text("Create", color = Color.White)
                                }
                            }
                        }
                    }
                }
            }

            // Dialog to Add a wallpaper to lists/collections
            if (showAddToCollectionDialog) {
                Dialog(onDismissRequest = { showAddToCollectionDialog = false }) {
                    selectedWallpaper?.let { wallpaper ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1B1F)),
                            shape = RoundedCornerShape(24.dp),
                            border = BorderStroke(1.dp, Color(0xFF49454F)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(380.dp)
                                .padding(16.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(20.dp)
                            ) {
                                Text(
                                    text = "Organize to Collections",
                                    color = Color.White,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Check folders you want ${wallpaper.title} to belong in:",
                                    color = Color(0xFFCAC4D0),
                                    fontSize = 11.sp
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                if (collections.isEmpty()) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .weight(1f),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Text(text = "No custom folders yet.", color = Color.Gray, fontSize = 12.sp)
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Button(
                                            onClick = {
                                                showAddToCollectionDialog = false
                                                showCreateCollectionDialog = true
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF381E72))
                                        ) {
                                            Text("Create Folder", fontSize = 11.sp)
                                        }
                                    }
                                } else {
                                    androidx.compose.foundation.lazy.LazyColumn(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        items(collections) { folder ->
                                            val belongs = wallpaperMap[wallpaper.id]?.contains(folder.id) == true
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(if (belongs) Color(0xFF2B2930) else Color.Transparent)
                                                    .clickable { viewModel.toggleWallpaperInCollection(folder.id, wallpaper.id) }
                                                    .padding(12.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Icon(
                                                        imageVector = Icons.Default.Folder,
                                                        contentDescription = null,
                                                        tint = if (belongs) Color(0xFFD0BCFF) else Color(0xFF938F99),
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(10.dp))
                                                    Text(text = folder.name, color = Color.White, fontSize = 13.sp)
                                                }
                                                if (belongs) {
                                                    Icon(
                                                        imageVector = Icons.Default.Check,
                                                        contentDescription = "Added",
                                                        tint = Color(0xFF00E676),
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                Button(
                                    onClick = { showAddToCollectionDialog = false },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF381E72)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Done", color = Color.White)
                                }
                            }
                        }
                    }
                }
            }

            // Loading / action status visual layout mask
            if (actionState is ActionState.Loading) {
                val state = actionState as ActionState.Loading
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.8f))
                        .clickable(enabled = false) {},
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1B1F)),
                        border = BorderStroke(1.dp, Color(0xFF49454F)),
                        modifier = Modifier.width(280.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(24.dp)
                        ) {
                            CircularProgressIndicator(
                                color = Color(0xFFD0BCFF),
                                modifier = Modifier.size(44.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = state.msg,
                                color = Color.White,
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // --- 📱 COLLAPSIBLE PREMIUM USER PREVIEW & CROPPING EDITOR VIEW ---
            AnimatedVisibility(
                visible = selectedWallpaper != null,
                enter = fadeIn() + expandVertically(expandFrom = Alignment.Bottom),
                exit = fadeOut() + shrinkVertically(shrinkTowards = Alignment.Bottom),
                modifier = Modifier.fillMaxSize()
            ) {
                selectedWallpaper?.let { wallpaper ->
                    // Interactive preview state selectors
                    val scale by viewModel.previewScale.collectAsState()
                    val oX by viewModel.previewOffsetX.collectAsState()
                    val oY by viewModel.previewOffsetY.collectAsState()
                    val brightness by viewModel.previewBrightness.collectAsState()
                    val rotation by viewModel.previewRotation.collectAsState()
                    val layoutOverlayMode by viewModel.previewLayoutOverlay.collectAsState()

                    var isCustomizerExpanded by remember { mutableStateOf(false) }

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xFF0F0F14))
                    ) {
                        // IMMERSIVE PREVIEW BOUNDS DISPLAY (Reacts in real-time to adjusters!)
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    // Scale transform
                                    scaleX = scale
                                    scaleY = scale
                                    // Translation
                                    translationX = oX * 100f
                                    translationY = oY * 100f
                                    // Rotation
                                    rotationZ = rotation
                                }
                        ) {
                            AsyncImage(
                                model = wallpaper.imageUrl,
                                contentDescription = "Simulated Wallpaper Live View",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )

                            // Brightness/Dim layer
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.Black.copy(alpha = (1f - brightness).coerceIn(0f, 0.95f)))
                            )
                        }

                        // --- INTERACTIVE SIMULATION SYSTEM OVERLAYS ---
                        if (layoutOverlayMode == "LOCK") {
                            // Lock screen overlays
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .statusBarsPadding()
                                    .padding(top = 80.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = "Lock indicator",
                                    tint = Color.White.copy(alpha = 0.85f),
                                    modifier = Modifier.size(28.dp)
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "09:41",
                                    fontSize = 72.sp,
                                    fontFamily = FontFamily.SansSerif,
                                    fontWeight = FontWeight.Light,
                                    color = Color.White.copy(alpha = 0.95f),
                                    letterSpacing = (-1).sp
                                )
                                Text(
                                    text = "Thursday, May 21",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color.White.copy(alpha = 0.85f)
                                )

                                Spacer(modifier = Modifier.height(40.dp))

                                // Realistic simulated luxury notification banner
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = Color.Black.copy(alpha = 0.55f)),
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)),
                                    shape = RoundedCornerShape(20.dp),
                                    modifier = Modifier
                                        .width(310.dp)
                                        .padding(horizontal = 16.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(32.dp)
                                                .clip(CircleShape)
                                                .background(Color(0xFFD0BCFF)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Notifications,
                                                contentDescription = null,
                                                tint = Color(0xFF381E72),
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column {
                                            Text(
                                                text = "AURA Drops",
                                                color = Color.White,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = "A new premium Hour drop arrived in Nature catalog!",
                                                color = Color.LightGray,
                                                fontSize = 11.sp,
                                                lineHeight = 14.sp
                                            )
                                        }
                                    }
                                }
                            }
                        } else {
                            // Home Screen overlays
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .statusBarsPadding()
                                    .padding(horizontal = 24.dp)
                            ) {
                                Spacer(modifier = Modifier.height(40.dp))

                                // Premium calendar info widget card
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = Color.Black.copy(alpha = 0.45f)),
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)),
                                    shape = RoundedCornerShape(24.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 12.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(16.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "May 21 • Thursday",
                                                color = Color(0xFFD0BCFF),
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = "Chroma Curator Feed",
                                                color = Color.White,
                                                fontSize = 16.sp,
                                                fontWeight = FontWeight.Light
                                            )
                                        }
                                        Icon(
                                            imageVector = Icons.Default.Star,
                                            contentDescription = null,
                                            tint = Color(0xFFD0BCFF)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(100.dp))

                                // Simulated high-contrast mock app logos
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceAround
                                ) {
                                    listOf("Phone", "Messages", "Safari", "Camera").forEach { name ->
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Box(
                                                modifier = Modifier
                                                    .size(52.dp)
                                                    .clip(RoundedCornerShape(14.dp))
                                                    .background(Color.White.copy(alpha = 0.15f))
                                                    .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(14.dp)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = when(name) {
                                                        "Phone" -> Icons.Default.Schedule
                                                        "Messages" -> Icons.Default.Notifications
                                                        "Safari" -> Icons.Default.Search
                                                        else -> Icons.Default.Star
                                                    },
                                                    contentDescription = null,
                                                    tint = Color.White,
                                                    modifier = Modifier.size(24.dp)
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(
                                                text = name,
                                                color = Color.White,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.weight(1f))

                                // Dynamic search bar mockup centered at bottom
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.15f)),
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
                                    shape = RoundedCornerShape(30.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .padding(bottom = 8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(horizontal = 16.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Search,
                                            contentDescription = null,
                                            tint = Color.White.copy(alpha = 0.7f),
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = "Search Google or type URL",
                                            color = Color.White.copy(alpha = 0.6f),
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(80.dp))
                            }
                        }

                        // Top bar for actions (Overlay menu buttons)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .statusBarsPadding()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = { viewModel.selectWallpaper(null) },
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.5f))
                                    .border(1.dp, Color.White.copy(alpha = 0.2f), CircleShape)
                                    .testTag("detail_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ArrowBack,
                                    contentDescription = "Back",
                                    tint = Color.White
                                )
                            }

                            // Simulation Display Mode Switch buttons
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.Black.copy(alpha = 0.5f))
                                    .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (layoutOverlayMode == "LOCK") Color(0xFFD0BCFF) else Color.Transparent)
                                        .clickable { viewModel.setPreviewLayoutOverlay("LOCK") }
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.Lock,
                                            contentDescription = "Lock overlay screen",
                                            tint = if (layoutOverlayMode == "LOCK") Color(0xFF381E72) else Color.White,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "Lock Simulation",
                                            color = if (layoutOverlayMode == "LOCK") Color(0xFF21005D) else Color.White,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (layoutOverlayMode == "HOME") Color(0xFFD0BCFF) else Color.Transparent)
                                        .clickable { viewModel.setPreviewLayoutOverlay("HOME") }
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.Home,
                                            contentDescription = "Home overlay screen",
                                            tint = if (layoutOverlayMode == "HOME") Color(0xFF381E72) else Color.White,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "Home Simulation",
                                            color = if (layoutOverlayMode == "HOME") Color(0xFF21005D) else Color.White,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }

                        // BOTTOM CONTROL PANEL (Dynamic drawer overlay layout)
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            Color.Black.copy(alpha = 0.95f)
                                        ),
                                        startY = 0f
                                    )
                                )
                                .navigationBarsPadding()
                                .padding(24.dp)
                        ) {
                            Text(
                                text = wallpaper.title,
                                color = Color.White,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "By ${wallpaper.photographer} • Full HD Resolution Quality",
                                color = Color(0xFFCAC4D0),
                                fontSize = 11.sp
                            )
                            
                            Spacer(modifier = Modifier.height(14.dp))

                            // Interactive Collapsible fine tuning Crop & Adjust box
                            AnimatedVisibility(
                                visible = isCustomizerExpanded,
                                enter = fadeIn() + expandVertically(),
                                exit = fadeOut() + shrinkVertically()
                            ) {
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFF2B2930)),
                                    border = BorderStroke(1.dp, Color(0xFF49454F)),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 16.dp)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Text(
                                            text = "PREVIEW ADJUSTMENT & CROP TOOLBOX",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFFD0BCFF),
                                            letterSpacing = 1.2.sp
                                        )
                                        Spacer(modifier = Modifier.height(12.dp))

                                        // Slider 1: Scale (Zoom)
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(text = "Zoom Scale", color = Color.White, fontSize = 11.sp, modifier = Modifier.width(80.dp))
                                            Slider(
                                                value = scale,
                                                onValueChange = { viewModel.setPreviewScale(it) },
                                                valueRange = 1.0f..3.0f,
                                                colors = SliderDefaults.colors(
                                                    thumbColor = Color(0xFFD0BCFF),
                                                    activeTrackColor = Color(0xFFD0BCFF),
                                                    inactiveTrackColor = Color(0xFF49454F)
                                                ),
                                                modifier = Modifier.weight(1f).testTag("slider_scale")
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(text = String.format("%.1fx", scale), color = Color(0xFFD0BCFF), fontSize = 11.sp)
                                        }

                                        // Slider 2: Panning Offset X
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(text = "OffsetX Panning", color = Color.White, fontSize = 11.sp, modifier = Modifier.width(80.dp))
                                            Slider(
                                                value = oX,
                                                onValueChange = { viewModel.setPreviewOffsetX(it) },
                                                valueRange = -3.0f..3.0f,
                                                colors = SliderDefaults.colors(
                                                    thumbColor = Color(0xFFD0BCFF),
                                                    activeTrackColor = Color(0xFFD0BCFF)
                                                ),
                                                modifier = Modifier.weight(1f)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(text = String.format("%.1f", oX), color = Color(0xFFD0BCFF), fontSize = 11.sp)
                                        }

                                        // Slider 3: Panning Offset Y
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(text = "OffsetY Panning", color = Color.White, fontSize = 11.sp, modifier = Modifier.width(80.dp))
                                            Slider(
                                                value = oY,
                                                onValueChange = { viewModel.setPreviewOffsetY(it) },
                                                valueRange = -3.0f..3.0f,
                                                colors = SliderDefaults.colors(
                                                    thumbColor = Color(0xFFD0BCFF),
                                                    activeTrackColor = Color(0xFFD0BCFF)
                                                ),
                                                modifier = Modifier.weight(1f)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(text = String.format("%.1f", oY), color = Color(0xFFD0BCFF), fontSize = 11.sp)
                                        }

                                        // Slider 4: Brightness/Tuning
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(text = "Brightness", color = Color.White, fontSize = 11.sp, modifier = Modifier.width(80.dp))
                                            Slider(
                                                value = brightness,
                                                onValueChange = { viewModel.setPreviewBrightness(it) },
                                                valueRange = 0.3f..1.5f,
                                                colors = SliderDefaults.colors(
                                                    thumbColor = Color(0xFFD0BCFF),
                                                    activeTrackColor = Color(0xFFD0BCFF)
                                                ),
                                                modifier = Modifier.weight(1f).testTag("slider_brightness")
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(text = String.format("%.1f", brightness), color = Color(0xFFD0BCFF), fontSize = 11.sp)
                                        }

                                        Spacer(modifier = Modifier.height(10.dp))

                                        // Rotation & Reset Actions Row
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Button(
                                                onClick = { viewModel.rotatePreview() },
                                                shape = RoundedCornerShape(8.dp),
                                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF49454F)),
                                                modifier = Modifier.testTag("rotate_button")
                                            ) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Icon(
                                                        imageVector = Icons.Default.Refresh,
                                                        contentDescription = null,
                                                        tint = Color.White,
                                                        modifier = Modifier.size(12.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text(text = "Rotate 90° (${rotation.toInt()}°)", fontSize = 11.sp)
                                                }
                                            }

                                            Button(
                                                onClick = { viewModel.resetPreviewAdjustments() },
                                                shape = RoundedCornerShape(8.dp),
                                                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent)
                                            ) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Icon(
                                                        imageVector = Icons.Default.Refresh,
                                                        contentDescription = null,
                                                        tint = Color.Red,
                                                        modifier = Modifier.size(12.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text(text = "Reset Crop", color = Color.Red, fontSize = 11.sp)
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // Operational Buttons
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                // Toggle adjustment suite
                                IconButton(
                                    onClick = { isCustomizerExpanded = !isCustomizerExpanded },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (isCustomizerExpanded) Color(0xFFD0BCFF) else Color.White.copy(alpha = 0.1f))
                                        .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                                        .testTag("tune_tool_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Tune,
                                        contentDescription = "Edit adjustments toolbox",
                                        tint = if (isCustomizerExpanded) Color(0xFF381E72) else Color.White
                                    )
                                }

                                // Favorite Star collection button
                                IconButton(
                                    onClick = { viewModel.toggleFavorite(wallpaper) },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color.White.copy(alpha = 0.1f))
                                        .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                                        .testTag("favorite_toggle_button")
                                ) {
                                    Icon(
                                        imageVector = if (wallpaper.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                        contentDescription = "Toggle stars favorites icon",
                                        tint = if (wallpaper.isFavorite) Color.Red else Color.White
                                    )
                                }

                                // Organize Collection add button
                                IconButton(
                                    onClick = { showAddToCollectionDialog = true },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color.White.copy(alpha = 0.1f))
                                        .border(1.9.dp, Color(0xFFD0BCFF).copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                                        .testTag("add_to_folder_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Folder,
                                        contentDescription = "Add folder mapping",
                                        tint = Color(0xFFD0BCFF)
                                    )
                                }

                                // Download adjusted HD file to gallery
                                Button(
                                    onClick = { viewModel.downloadWallpaper(context, wallpaper) },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (wallpaper.isDownloaded) Color(0xFF00E676).copy(alpha = 0.12f) else Color.White.copy(alpha = 0.1f)
                                    ),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .weight(1f)
                                        .border(
                                            1.dp,
                                            if (wallpaper.isDownloaded) Color(0xFF00E676).copy(alpha = 0.3f) else Color.White.copy(alpha = 0.15f),
                                            RoundedCornerShape(12.dp)
                                        )
                                        .testTag("download_button")
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.CloudDownload,
                                            contentDescription = "Download HD icon",
                                            tint = if (wallpaper.isDownloaded) Color(0xFF00E676) else Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = if (wallpaper.isDownloaded) "Saved" else "Save HD",
                                            color = if (wallpaper.isDownloaded) Color(0xFF00E676) else Color.White,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                // Apply to device direct
                                Button(
                                    onClick = { showApplyDialog = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD0BCFF)),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .weight(1.2f)
                                        .testTag("apply_wallpaper_button")
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.Wallpaper,
                                            contentDescription = "Apply now icon",
                                            tint = Color(0xFF381E72),
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Apply Now",
                                            color = Color(0xFF21005D),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Dialog to pick apply screen location
                    if (showApplyDialog) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.85f))
                                .clickable { showApplyDialog = false },
                            contentAlignment = Alignment.Center
                        ) {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1B1F)),
                                border = BorderStroke(1.dp, Color(0xFF49454F)),
                                shape = RoundedCornerShape(24.dp),
                                modifier = Modifier
                                    .width(310.dp)
                                    .clickable(enabled = false) {}
                            ) {
                                Column(
                                    modifier = Modifier.padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "Apply Wallpaper",
                                        color = Color.White,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Select screen where you want to set " + wallpaper.title,
                                        color = Color(0xFFCAC4D0),
                                        fontSize = 11.sp,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(20.dp))

                                    Button(
                                        onClick = {
                                            showApplyDialog = false
                                            viewModel.applyWallpaper(context, wallpaper, WallpaperManager.FLAG_SYSTEM)
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2B2930)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(46.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Home,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(text = "Home Screen Only", color = Color.White, fontSize = 12.sp)
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    Button(
                                        onClick = {
                                            showApplyDialog = false
                                            viewModel.applyWallpaper(context, wallpaper, WallpaperManager.FLAG_LOCK)
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2B2930)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(46.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Lock,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(text = "Lock Screen Only", color = Color.White, fontSize = 12.sp)
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    Button(
                                        onClick = {
                                            showApplyDialog = false
                                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                                                viewModel.applyWallpaper(context, wallpaper, WallpaperManager.FLAG_SYSTEM or WallpaperManager.FLAG_LOCK)
                                            } else {
                                                viewModel.applyWallpaper(context, wallpaper, 0)
                                            }
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD0BCFF)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(46.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Wallpaper,
                                            contentDescription = null,
                                            tint = Color(0xFF381E72),
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Apply on Both",
                                            color = Color(0xFF21005D),
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(14.dp))

                                    Text(
                                        text = "Cancel",
                                        color = Color(0xFFCAC4D0),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier
                                            .clickable { showApplyDialog = false }
                                            .padding(6.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CategoryTabsRow(activeTab: String, onTabSelected: (String) -> Unit) {
    val tabs = listOf(
        "ALL",
        "NATURE",
        "ABSTRACT",
        "ANIMALS",
        "MINIMALIST",
        "COSMIC",
        "NEON CITY",
        "ARCHITECTURE",
        "FAVORITES",
        "DOWNLOADS",
        "COLLECTIONS"
    )

    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(bottom = 6.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        items(tabs) { tab ->
            val isActive = tab == activeTab
            val backgroundColor = if (isActive) Color(0xFFD0BCFF) else Color(0xFF2B2930)
            val textColor = if (isActive) Color(0xFF381E72) else Color(0xFFCAC4D0)
            val borderColor = if (isActive) Color(0xFFD0BCFF) else Color(0xFF49454F).copy(alpha = 0.5f)

            val scale by animateFloatAsState(
                targetValue = if (isActive) 1.05f else 1f,
                animationSpec = spring(dampingRatio = 0.7f),
                label = "scale"
            )

            Box(
                modifier = Modifier
                    .scale(scale)
                    .clip(RoundedCornerShape(24.dp))
                    .background(backgroundColor)
                    .border(1.dp, borderColor, RoundedCornerShape(24.dp))
                    .clickable { onTabSelected(tab) }
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .testTag("tab_$tab")
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (tab == "FAVORITES") {
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = null,
                            tint = if (isActive) Color(0xFF381E72) else Color.Red,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                    } else if (tab == "DOWNLOADS") {
                        Icon(
                            imageVector = Icons.Default.CloudDownload,
                            contentDescription = null,
                            tint = if (isActive) Color(0xFF381E72) else Color(0xFF00E676),
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                    } else if (tab == "COLLECTIONS") {
                        Icon(
                            imageVector = Icons.Default.Folder,
                            contentDescription = null,
                            tint = if (isActive) Color(0xFF381E72) else Color(0xFFD0BCFF),
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                    }

                    Text(
                        text = tab,
                        color = textColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                }
            }
        }
    }
}

@Composable
fun WallpaperGridItem(wallpaper: WallpaperEntity, onClick: () -> Unit) {
    Card(
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF100E14)),
        border = BorderStroke(1.dp, Color(0xFFD0BCFF).copy(alpha = 0.18f)),
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(0.68f)
            .clip(RoundedCornerShape(24.dp))
            .clickable { onClick() }
            .testTag("wallpaper_item_${wallpaper.id}")
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AsyncImage(
                model = wallpaper.imageUrl,
                contentDescription = "${wallpaper.title} thumbnail",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // Blur Gradient overlay on the bottom portion
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.52f)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.4f),
                                Color.Black.copy(alpha = 0.95f)
                            )
                        )
                    )
            )

            // Top Status Indicators
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Hour tracker tag or WOTD badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.Black.copy(alpha = 0.7f))
                        .border(0.5.dp, Color(0xFFD0BCFF).copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (wallpaper.id.startsWith("wotd_")) "DAILY CHOICE" else "Hour ${wallpaper.arriveHour}",
                        color = Color(0xFFEADDFF),
                        fontSize = 8.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.5.sp
                    )
                }

                // Heart indicator if marked as favorite
                if (wallpaper.isFavorite) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.7f))
                            .border(0.5.dp, Color.Red.copy(alpha = 0.4f), CircleShape)
                            .padding(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = "Favorited",
                            tint = Color.Red,
                            modifier = Modifier.size(10.dp)
                        )
                    }
                }
            }

            // Bottom text credits
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(14.dp)
            ) {
                Text(
                    text = wallpaper.title,
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    letterSpacing = 0.2.sp
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "By ${wallpaper.photographer}",
                    color = Color(0xFFD0BCFF).copy(alpha = 0.85f),
                    fontSize = 10.sp,
                    maxLines = 1,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}
