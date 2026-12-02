package com.example.ui.screens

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.DownloadDone
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.AudioCategory
import com.example.model.AudioToneItem
import com.example.model.LiveWallpaperItem
import com.example.model.StoreTab
import com.example.model.WallpaperItem
import com.example.ui.components.AudioToneCard
import com.example.ui.components.LiveWallpaperGridCard
import com.example.ui.components.SectionHeaderRow
import com.example.ui.components.WallpaperGridCard
import com.example.ui.components.WallpaperVisual
import com.example.ui.theme.SknThemePreset
import com.example.viewmodel.SknUiState

@Composable
fun DiscoverScreen(
    uiState: SknUiState,
    wallpapers: List<WallpaperItem>,
    liveWallpapers: List<LiveWallpaperItem>,
    audioTones: List<AudioToneItem>,
    onSelectTheme: (SknThemePreset) -> Unit,
    onOpenWallpaper: (WallpaperItem) -> Unit,
    onOpenLive: (LiveWallpaperItem) -> Unit,
    onNavigateTab: (StoreTab) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onPlayAudio: (AudioToneItem) -> Unit,
    onApplyAudio: (AudioToneItem) -> Unit,
    onDownloadAudio: (AudioToneItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val heroWallpaper = wallpapers.firstOrNull { it.themeTag == uiState.themePreset && it.featured }
        ?: wallpapers.first()
    val query = uiState.searchQuery.trim()
    val filteredWalls = if (query.isEmpty()) wallpapers else wallpapers.filter {
        it.title.contains(query, ignoreCase = true) || it.category.contains(query, ignoreCase = true)
    }
    val filteredLive = if (query.isEmpty()) liveWallpapers else liveWallpapers.filter {
        it.title.contains(query, ignoreCase = true) || it.subtitle.contains(query, ignoreCase = true)
    }
    val filteredAudio = if (query.isEmpty()) audioTones.filter { it.featured } else audioTones.filter {
        it.title.contains(query, ignoreCase = true) || it.subtitle.contains(query, ignoreCase = true)
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        if (query.isEmpty()) {
            // Hero Drop Card
            item {
                HeroFeaturedCard(
                    wallpaper = heroWallpaper,
                    onPreviewClick = { onOpenWallpaper(heroWallpaper) },
                    onExploreLiveClick = { onNavigateTab(StoreTab.LIVE) },
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }

            // Quick Cyber Theme Switcher Strip
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeaderRow(
                        title = "SL8 Ecosystem Themes",
                        tag = "LIVE SKIN ENGINE"
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(SknThemePreset.entries) { preset ->
                            val selected = preset == uiState.themePreset
                            Surface(
                                onClick = { onSelectTheme(preset) },
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.surfaceContainer,
                                border = BorderStroke(
                                    width = if (selected) 1.5.dp else 1.dp,
                                    color = if (selected) preset.accentHex else MaterialTheme.colorScheme.outlineVariant
                                ),
                                modifier = Modifier.testTag("quick_theme_${preset.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(14.dp)
                                            .clip(CircleShape)
                                            .background(preset.accentHex)
                                            .border(1.dp, Color.White.copy(alpha = 0.45f), CircleShape)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = preset.displayName,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                                        else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Featured Wallpapers Carousel
        if (filteredWalls.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionHeaderRow(
                        title = "HD Wallpapers",
                        tag = "25 WALLS · COLOR VARIANTS",
                        actionLabel = "View All 25",
                        onActionClick = { onNavigateTab(StoreTab.WALLPAPERS) }
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(filteredWalls.take(8), key = { it.id }) { wall ->
                            WallpaperGridCard(
                                item = wall,
                                variant = uiState.variantFor(wall.id),
                                isFavorite = wall.id in uiState.favoriteIds,
                                isDownloaded = wall.id in uiState.downloadedIds,
                                onClick = { onOpenWallpaper(wall) },
                                onToggleFavorite = { onToggleFavorite(wall.id) },
                                modifier = Modifier.width(164.dp)
                            )
                        }
                    }
                }
            }
        }

        // Live Wallpapers Carousel
        if (filteredLive.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionHeaderRow(
                        title = "Live Shaders",
                        tag = "15 LIVE · 60 FPS ENGINE",
                        actionLabel = "View All 15",
                        onActionClick = { onNavigateTab(StoreTab.LIVE) }
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(filteredLive.take(8), key = { it.id }) { live ->
                            LiveWallpaperGridCard(
                                item = live,
                                variant = uiState.variantFor(live.id),
                                isActive = uiState.activeLiveId == live.id,
                                isFavorite = live.id in uiState.favoriteIds,
                                onClick = { onOpenLive(live) },
                                onToggleFavorite = { onToggleFavorite(live.id) },
                                modifier = Modifier.width(172.dp)
                            )
                        }
                    }
                }
            }
        }

        // Featured Audio Section
        if (filteredAudio.isNotEmpty()) {
            item {
                SectionHeaderRow(
                    title = "Signature Cyber Audio",
                    tag = "30 RINGTONES · 30 NOTIFICATIONS",
                    actionLabel = "All 60 Tones",
                    onActionClick = { onNavigateTab(StoreTab.AUDIO) }
                )
            }
            items(filteredAudio, key = { it.id }) { tone ->
                AudioToneCard(
                    item = tone,
                    isPlaying = uiState.playingAudioId == tone.id,
                    playProgress = if (uiState.playingAudioId == tone.id) uiState.audioProgress else 0f,
                    isFavorite = tone.id in uiState.favoriteIds,
                    isDownloaded = tone.id in uiState.downloadedIds,
                    onPlayToggle = { onPlayAudio(tone) },
                    onApply = { onApplyAudio(tone) },
                    onDownload = { onDownloadAudio(tone) },
                    onToggleFavorite = { onToggleFavorite(tone.id) },
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }
        }
    }
}

@Composable
private fun HeroFeaturedCard(
    wallpaper: WallpaperItem,
    onPreviewClick: () -> Unit,
    onExploreLiveClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onPreviewClick,
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)),
        modifier = modifier
            .fillMaxWidth()
            .height(228.dp)
            .testTag("hero_featured_card")
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            WallpaperVisual(
                item = wallpaper,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                Color(0xEC06090D),
                                Color(0xB306090D),
                                Color(0x2606090D)
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.7f))
                ) {
                    Text(
                        text = "SL8 OS // FEATURED DROP",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                Column {
                    Text(
                        text = wallpaper.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = wallpaper.subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFC8D4E0)
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = onPreviewClick,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier.testTag("hero_apply_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Wallpaper,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Preview & Set")
                        }
                        OutlinedButton(
                            onClick = onExploreLiveClick,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.4f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                            modifier = Modifier.testTag("hero_live_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Live Engine")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WallpapersStoreScreen(
    uiState: SknUiState,
    wallpapers: List<WallpaperItem>,
    columns: Int,
    onSelectCategory: (String) -> Unit,
    onOpenWallpaper: (WallpaperItem) -> Unit,
    onToggleFavorite: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val categories = listOf("All", "SL8 Signature", "3D Cyber", "Minimal HUD", "Light OS", "Monochrome", "Themed")
    val query = uiState.searchQuery.trim()
    val filtered = wallpapers.filter { item ->
        val catMatch = uiState.selectedWallCategory == "All" || item.category == uiState.selectedWallCategory
        val queryMatch = query.isEmpty() ||
            item.title.contains(query, ignoreCase = true) ||
            item.subtitle.contains(query, ignoreCase = true) ||
            item.category.contains(query, ignoreCase = true)
        catMatch && queryMatch
    }

    LazyVerticalGrid(
        columns = GridCells.Fixed(columns),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier.fillMaxSize()
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "${filtered.size} WALLPAPERS · TAP ANY TO CUSTOMIZE COLORS",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(categories) { cat ->
                        FilterChip(
                            selected = uiState.selectedWallCategory == cat,
                            onClick = { onSelectCategory(cat) },
                            label = { Text(cat, style = MaterialTheme.typography.labelLarge) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier.testTag("wall_cat_$cat")
                        )
                    }
                }
            }
        }

        items(filtered, key = { it.id }) { wall ->
            WallpaperGridCard(
                item = wall,
                variant = uiState.variantFor(wall.id),
                isFavorite = wall.id in uiState.favoriteIds,
                isDownloaded = wall.id in uiState.downloadedIds,
                onClick = { onOpenWallpaper(wall) },
                onToggleFavorite = { onToggleFavorite(wall.id) }
            )
        }
    }
}

@Composable
fun LiveWallpapersStoreScreen(
    uiState: SknUiState,
    liveWallpapers: List<LiveWallpaperItem>,
    columns: Int,
    onOpenLive: (LiveWallpaperItem) -> Unit,
    onToggleFavorite: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val query = uiState.searchQuery.trim()
    val filtered = liveWallpapers.filter { item ->
        query.isEmpty() ||
            item.title.contains(query, ignoreCase = true) ||
            item.subtitle.contains(query, ignoreCase = true)
    }

    LazyVerticalGrid(
        columns = GridCells.Fixed(columns),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier.fillMaxSize()
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "SKN Real-Time Live Engine (${filtered.size})",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Tap any live shader to preview full screen, switch between 8 color variations, apply live, or save an HD still.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        items(filtered, key = { it.id }) { live ->
            LiveWallpaperGridCard(
                item = live,
                variant = uiState.variantFor(live.id),
                isActive = uiState.activeLiveId == live.id,
                isFavorite = live.id in uiState.favoriteIds,
                onClick = { onOpenLive(live) },
                onToggleFavorite = { onToggleFavorite(live.id) }
            )
        }
    }
}

@Composable
fun AudioStoreScreen(
    uiState: SknUiState,
    audioTones: List<AudioToneItem>,
    onSelectCategory: (AudioCategory) -> Unit,
    onPlayToggle: (AudioToneItem) -> Unit,
    onApply: (AudioToneItem) -> Unit,
    onDownload: (AudioToneItem) -> Unit,
    onToggleFavorite: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val query = uiState.searchQuery.trim()
    val filtered = audioTones.filter { tone ->
        val catOk = uiState.selectedAudioCategory == AudioCategory.ALL || tone.category == uiState.selectedAudioCategory
        val qOk = query.isEmpty() ||
            tone.title.contains(query, ignoreCase = true) ||
            tone.subtitle.contains(query, ignoreCase = true)
        catOk && qOk
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "SYNTH // RINGTONES & NOTIFICATION TONES",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AudioCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = uiState.selectedAudioCategory == cat,
                            onClick = { onSelectCategory(cat) },
                            label = { Text(cat.label, style = MaterialTheme.typography.labelLarge) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier.testTag("audio_cat_${cat.name}")
                        )
                    }
                }
            }
        }

        items(filtered, key = { it.id }) { tone ->
            AudioToneCard(
                item = tone,
                isPlaying = uiState.playingAudioId == tone.id,
                playProgress = if (uiState.playingAudioId == tone.id) uiState.audioProgress else 0f,
                isFavorite = tone.id in uiState.favoriteIds,
                isDownloaded = tone.id in uiState.downloadedIds,
                onPlayToggle = { onPlayToggle(tone) },
                onApply = { onApply(tone) },
                onDownload = { onDownload(tone) },
                onToggleFavorite = { onToggleFavorite(tone.id) }
            )
        }
    }
}

@Composable
fun VaultScreen(
    uiState: SknUiState,
    wallpapers: List<WallpaperItem>,
    liveWallpapers: List<LiveWallpaperItem>,
    audioTones: List<AudioToneItem>,
    onToggleVaultMode: (Boolean) -> Unit,
    onOpenThemeSheet: () -> Unit,
    onOpenWallpaper: (WallpaperItem) -> Unit,
    onOpenLive: (LiveWallpaperItem) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onPlayAudio: (AudioToneItem) -> Unit,
    onApplyAudio: (AudioToneItem) -> Unit,
    onDownloadAudio: (AudioToneItem) -> Unit,
    onBrowseDiscover: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeIds = if (uiState.vaultShowDownloadsOnly) uiState.downloadedIds else uiState.favoriteIds
    val savedWalls = wallpapers.filter { it.id in activeIds }
    val savedLive = liveWallpapers.filter { it.id in activeIds }
    val savedAudio = audioTones.filter { it.id in activeIds }
    val isEmpty = savedWalls.isEmpty() && savedLive.isEmpty() && savedAudio.isEmpty()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Active Theme Banner Card
        item {
            Surface(
                onClick = onOpenThemeSheet,
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("vault_theme_card")
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(uiState.themePreset.accentHex.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Palette,
                                contentDescription = null,
                                tint = uiState.themePreset.accentHex
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "ACTIVE THEME · ${uiState.themePreset.displayName.uppercase()}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Tap to switch SL8 OS skin",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(uiState.themePreset.accentHex)
                    )
                }
            }
        }

        // Toggle Bookmarks vs Downloads
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FilterChip(
                    selected = !uiState.vaultShowDownloadsOnly,
                    onClick = { onToggleVaultMode(false) },
                    label = { Text("Favorites (${uiState.favoriteIds.size})") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier.testTag("vault_tab_favorites")
                )
                FilterChip(
                    selected = uiState.vaultShowDownloadsOnly,
                    onClick = { onToggleVaultMode(true) },
                    label = { Text("Downloads (${uiState.downloadedIds.size})") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier.testTag("vault_tab_downloads")
                )
            }
        }

        if (isEmpty) {
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = if (uiState.vaultShowDownloadsOnly) {
                                Icons.Filled.DownloadDone
                            } else {
                                Icons.Filled.BookmarkBorder
                            },
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(44.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = if (uiState.vaultShowDownloadsOnly) "No Downloads Yet" else "Your Vault Is Empty",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (uiState.vaultShowDownloadsOnly) {
                                "Downloaded wallpapers and cyber tones appear here for quick access."
                            } else {
                                "Heart your favorite wallpapers, live shaders, and tones to build your SL8 loadout."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        Button(
                            onClick = onBrowseDiscover,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("vault_explore_button")
                        ) {
                            Text("Explore Store")
                        }
                    }
                }
            }
        } else {
            if (savedWalls.isNotEmpty()) {
                item {
                    Text(
                        text = "WALLPAPERS",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(savedWalls, key = { it.id }) { wall ->
                            WallpaperGridCard(
                                item = wall,
                                variant = uiState.variantFor(wall.id),
                                isFavorite = wall.id in uiState.favoriteIds,
                                isDownloaded = wall.id in uiState.downloadedIds,
                                onClick = { onOpenWallpaper(wall) },
                                onToggleFavorite = { onToggleFavorite(wall.id) },
                                modifier = Modifier.width(160.dp)
                            )
                        }
                    }
                }
            }

            if (savedLive.isNotEmpty()) {
                item {
                    Text(
                        text = "LIVE SHADERS",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(savedLive, key = { it.id }) { live ->
                            LiveWallpaperGridCard(
                                item = live,
                                variant = uiState.variantFor(live.id),
                                isActive = uiState.activeLiveId == live.id,
                                isFavorite = live.id in uiState.favoriteIds,
                                onClick = { onOpenLive(live) },
                                onToggleFavorite = { onToggleFavorite(live.id) },
                                modifier = Modifier.width(166.dp)
                            )
                        }
                    }
                }
            }

            if (savedAudio.isNotEmpty()) {
                item {
                    Text(
                        text = "CYBER AUDIO",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                items(savedAudio, key = { it.id }) { tone ->
                    AudioToneCard(
                        item = tone,
                        isPlaying = uiState.playingAudioId == tone.id,
                        playProgress = if (uiState.playingAudioId == tone.id) uiState.audioProgress else 0f,
                        isFavorite = tone.id in uiState.favoriteIds,
                        isDownloaded = tone.id in uiState.downloadedIds,
                        onPlayToggle = { onPlayAudio(tone) },
                        onApply = { onApplyAudio(tone) },
                        onDownload = { onDownloadAudio(tone) },
                        onToggleFavorite = { onToggleFavorite(tone.id) }
                    )
                }
            }
        }
    }
}
