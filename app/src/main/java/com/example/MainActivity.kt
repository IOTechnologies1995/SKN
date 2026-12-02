package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Wallpaper
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.StoreTab
import com.example.ui.components.SknTopHeader
import com.example.ui.components.ThemeSwitcherSheet
import com.example.ui.screens.AudioStoreScreen
import com.example.ui.screens.DiscoverScreen
import com.example.ui.screens.FullScreenLivePreview
import com.example.ui.screens.FullScreenWallpaperPreview
import com.example.ui.screens.LiveWallpapersStoreScreen
import com.example.ui.screens.SknBootScreen
import com.example.ui.screens.VaultScreen
import com.example.ui.screens.WallpapersStoreScreen
import com.example.ui.screens.WriteSettingsPermissionDialog
import com.example.ui.theme.SknTheme
import com.example.viewmodel.SknViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: SknViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            SknTheme(preset = uiState.themePreset) {
                var showBootScreen by rememberSaveable { mutableStateOf(true) }
                Box(modifier = Modifier.fillMaxSize()) {
                    SknStoreRoot(viewModel = viewModel)
                    AnimatedVisibility(
                        visible = showBootScreen,
                        exit = fadeOut(tween(480)) + scaleOut(targetScale = 1.04f, animationSpec = tween(480))
                    ) {
                        SknBootScreen(onFinished = { showBootScreen = false })
                    }
                }
            }
        }
    }
}

@Composable
private fun SknStoreRoot(viewModel: SknViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var selectedTone by remember { mutableStateOf<com.example.model.AudioToneItem?>(null) }
    selectedTone?.let { tone ->
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { selectedTone = null },
            title = { Text("Apply " + tone.title) },
            text = {
                Column {
                    androidx.compose.material3.TextButton(onClick = { selectedTone = null; viewModel.applyAudioTone(tone) }) { Text("Android default sound") }
                    androidx.compose.material3.TextButton(onClick = { selectedTone = null; viewModel.applyAppTone(tone, true) }) { Text("LINK incoming ringtone") }
                    androidx.compose.material3.TextButton(onClick = { selectedTone = null; viewModel.applyAppTone(tone, false) }) { Text("BEAM notification tone") }
                }
            },
            confirmButton = {},
            dismissButton = { androidx.compose.material3.TextButton(onClick = { selectedTone = null }) { Text("Cancel") } }
        )
    }

    LaunchedEffect(uiState.snackbarMessage) {
        val msg = uiState.snackbarMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.consumeSnackbar()
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.surfaceContainerLowest
                    )
                )
            )
    ) {
        val isExpanded = maxWidth >= 680.dp
        val gridColumns = when {
            maxWidth >= 900.dp -> 4
            maxWidth >= 600.dp -> 3
            else -> 2
        }

        Scaffold(
            containerColor = androidx.compose.ui.graphics.Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        actionColor = MaterialTheme.colorScheme.primary,
                        shape = RoundedCornerShape(14.dp)
                    )
                }
            },
            bottomBar = {
                if (!isExpanded) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 0.dp,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        StoreTab.entries.forEach { tab ->
                            val selected = uiState.selectedTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = tabIcon(tab, selected),
                                        contentDescription = tab.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.label,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primary,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isExpanded) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        StoreTab.entries.forEach { tab ->
                            val selected = uiState.selectedTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = tabIcon(tab, selected),
                                        contentDescription = tab.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.label,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primary
                                ),
                                modifier = Modifier.testTag("rail_tab_${tab.name.lowercase()}")
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 1080.dp)
                ) {
                    SknTopHeader(
                        themePreset = uiState.themePreset,
                        onSearchClick = { viewModel.toggleSearch(!uiState.isSearchActive) },
                        onThemeClick = { viewModel.setThemeSheetVisible(true) }
                    )

                    AnimatedVisibility(visible = uiState.isSearchActive) {
                        OutlinedTextField(
                            value = uiState.searchQuery,
                            onValueChange = viewModel::updateSearchQuery,
                            placeholder = { Text("Search wallpapers, live, tones…") },
                            singleLine = true,
                            leadingIcon = {
                                Icon(Icons.Filled.Search, contentDescription = null)
                            },
                            trailingIcon = {
                                IconButton(
                                    onClick = { viewModel.toggleSearch(false) },
                                    modifier = Modifier.testTag("search_clear_button")
                                ) {
                                    Icon(Icons.Filled.Close, contentDescription = "Close Search")
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 6.dp)
                                .testTag("store_search_input")
                        )
                    }

                    Box(modifier = Modifier.weight(1f)) {
                        when (uiState.selectedTab) {
                            StoreTab.DISCOVER -> DiscoverScreen(
                                uiState = uiState,
                                wallpapers = viewModel.wallpapers,
                                liveWallpapers = viewModel.liveWallpapers,
                                audioTones = viewModel.audioTones,
                                onSelectTheme = viewModel::selectTheme,
                                onOpenWallpaper = viewModel::openWallpaperPreview,
                                onOpenLive = viewModel::openLivePreview,
                                onNavigateTab = viewModel::selectTab,
                                onToggleFavorite = viewModel::toggleFavorite,
                                onPlayAudio = viewModel::toggleAudioPreview,
                                onApplyAudio = { selectedTone = it },
                                onDownloadAudio = viewModel::downloadAudioTone
                            )

                            StoreTab.WALLPAPERS -> WallpapersStoreScreen(
                                uiState = uiState,
                                wallpapers = viewModel.wallpapers,
                                columns = gridColumns,
                                onSelectCategory = viewModel::selectWallCategory,
                                onOpenWallpaper = viewModel::openWallpaperPreview,
                                onToggleFavorite = viewModel::toggleFavorite
                            )

                            StoreTab.LIVE -> LiveWallpapersStoreScreen(
                                uiState = uiState,
                                liveWallpapers = viewModel.liveWallpapers,
                                columns = gridColumns,
                                onOpenLive = viewModel::openLivePreview,
                                onToggleFavorite = viewModel::toggleFavorite
                            )

                            StoreTab.AUDIO -> AudioStoreScreen(
                                uiState = uiState,
                                audioTones = viewModel.audioTones,
                                onSelectCategory = viewModel::selectAudioCategory,
                                onPlayToggle = viewModel::toggleAudioPreview,
                                onApply = { selectedTone = it },
                                onDownload = viewModel::downloadAudioTone,
                                onToggleFavorite = viewModel::toggleFavorite
                            )

                            StoreTab.VAULT -> VaultScreen(
                                uiState = uiState,
                                wallpapers = viewModel.wallpapers,
                                liveWallpapers = viewModel.liveWallpapers,
                                audioTones = viewModel.audioTones,
                                onToggleVaultMode = viewModel::setVaultMode,
                                onOpenThemeSheet = { viewModel.setThemeSheetVisible(true) },
                                onOpenWallpaper = viewModel::openWallpaperPreview,
                                onOpenLive = viewModel::openLivePreview,
                                onToggleFavorite = viewModel::toggleFavorite,
                                onPlayAudio = viewModel::toggleAudioPreview,
                                onApplyAudio = { selectedTone = it },
                                onDownloadAudio = viewModel::downloadAudioTone,
                                onBrowseDiscover = { viewModel.selectTab(StoreTab.DISCOVER) }
                            )
                        }
                    }
                }
            }
        }

        // Full-Screen Static Wallpaper Preview Overlay
        uiState.previewWallpaper?.let { wall ->
            val activeVariant = uiState.variantFor(wall.id)
            FullScreenWallpaperPreview(
                item = wall,
                selectedVariant = activeVariant,
                isFavorite = wall.id in uiState.favoriteIds,
                isDownloaded = wall.id in uiState.downloadedIds,
                onSelectVariant = { variant -> viewModel.selectItemColorVariant(wall.id, variant) },
                onClose = viewModel::closeWallpaperPreview,
                onToggleFavorite = { viewModel.toggleFavorite(wall.id) },
                onApply = { target -> viewModel.applyStaticWallpaper(wall, target, activeVariant) },
                onDownload = { viewModel.downloadWallpaper(wall, activeVariant) }
            )
        }

        // Full-Screen Live Wallpaper Preview Overlay
        uiState.previewLive?.let { live ->
            val activeVariant = uiState.variantFor(live.id)
            FullScreenLivePreview(
                item = live,
                selectedVariant = activeVariant,
                isActive = uiState.activeLiveId == live.id,
                isFavorite = live.id in uiState.favoriteIds,
                isDownloaded = live.id in uiState.downloadedIds,
                onSelectVariant = { variant -> viewModel.selectItemColorVariant(live.id, variant) },
                onClose = viewModel::closeLivePreview,
                onToggleFavorite = { viewModel.toggleFavorite(live.id) },
                onApplyLive = { viewModel.applyLiveWallpaper(live, activeVariant) },
                onDownloadSnapshot = { viewModel.downloadLiveSnapshot(live, activeVariant) }
            )
        }

        // Theme Switcher Modal Sheet
        if (uiState.showThemeSheet) {
            ThemeSwitcherSheet(
                currentPreset = uiState.themePreset,
                onSelectPreset = { preset ->
                    viewModel.selectTheme(preset)
                    viewModel.setThemeSheetVisible(false)
                },
                onDismiss = { viewModel.setThemeSheetVisible(false) }
            )
        }

        // System Write Settings Permission Dialog (for setting ringtones/notifications directly)
        uiState.pendingWriteSettingsAudio?.let { tone ->
            WriteSettingsPermissionDialog(
                tone = tone,
                onOpenSettings = viewModel::openWriteSettingsPermission,
                onDownloadInstead = {
                    viewModel.dismissWriteSettingsDialog()
                    viewModel.downloadAudioTone(tone)
                },
                onDismiss = viewModel::dismissWriteSettingsDialog
            )
        }

        // Busy indicator pill during export/apply
        uiState.busyActionLabel?.let { label ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(androidx.compose.ui.graphics.Color(0x88040608))
                    .statusBarsPadding(),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            strokeWidth = 2.5.dp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.size(14.dp))
                        Text(
                            text = label,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

private fun tabIcon(tab: StoreTab, selected: Boolean): ImageVector = when (tab) {
    StoreTab.DISCOVER -> if (selected) Icons.Filled.Explore else Icons.Outlined.Explore
    StoreTab.WALLPAPERS -> if (selected) Icons.Filled.Wallpaper else Icons.Outlined.Wallpaper
    StoreTab.LIVE -> if (selected) Icons.Filled.AutoAwesome else Icons.Outlined.AutoAwesome
    StoreTab.AUDIO -> if (selected) Icons.Filled.GraphicEq else Icons.Outlined.GraphicEq
    StoreTab.VAULT -> if (selected) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder
}
