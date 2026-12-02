package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.SknCatalog
import com.example.data.SknPreferences
import com.example.engine.SknAudioPreviewPlayer
import com.example.engine.SknSystemActions
import com.example.engine.SystemActionResult
import com.example.model.AudioCategory
import com.example.model.AudioToneItem
import com.example.model.LiveWallpaperItem
import com.example.model.StoreTab
import com.example.model.WallpaperColorVariant
import com.example.model.WallpaperItem
import com.example.model.WallpaperTarget
import com.example.ui.theme.SknThemePreset
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SknUiState(
    val selectedTab: StoreTab = StoreTab.DISCOVER,
    val searchQuery: String = "",
    val isSearchActive: Boolean = false,
    val selectedWallCategory: String = "All",
    val selectedAudioCategory: AudioCategory = AudioCategory.ALL,
    val vaultShowDownloadsOnly: Boolean = false,
    val themePreset: SknThemePreset = SknThemePreset.SL8_CYAN,
    val favoriteIds: Set<String> = emptySet(),
    val downloadedIds: Set<String> = emptySet(),
    val activeLiveId: String = SknCatalog.liveWallpapers.first().id,
    val activeLiveVariant: WallpaperColorVariant = WallpaperColorVariant.ORIGINAL,
    val itemColorVariants: Map<String, WallpaperColorVariant> = emptyMap(),
    val playingAudioId: String? = null,
    val audioProgress: Float = 0f,
    val previewWallpaper: WallpaperItem? = null,
    val previewLive: LiveWallpaperItem? = null,
    val showThemeSheet: Boolean = false,
    val pendingWriteSettingsAudio: AudioToneItem? = null,
    val busyActionLabel: String? = null,
    val snackbarMessage: String? = null
) {
    fun variantFor(itemId: String): WallpaperColorVariant =
        itemColorVariants[itemId] ?: if (itemId == activeLiveId) activeLiveVariant else WallpaperColorVariant.ORIGINAL
}

class SknViewModel(application: Application) : AndroidViewModel(application) {

    private val preferences = SknPreferences(application)
    private val audioPlayer = SknAudioPreviewPlayer(application)

    private val _uiState = MutableStateFlow(SknUiState())
    val uiState: StateFlow<SknUiState> = _uiState.asStateFlow()

    val wallpapers: List<WallpaperItem> = SknCatalog.wallpapers
    val liveWallpapers: List<LiveWallpaperItem> = SknCatalog.liveWallpapers
    val audioTones: List<AudioToneItem> = SknCatalog.audioTones

    init {
        viewModelScope.launch {
            combine(
                preferences.themePresetFlow,
                preferences.favoriteIdsFlow,
                preferences.downloadedIdsFlow,
                preferences.activeLiveWallpaperIdFlow,
                preferences.activeLiveVariantFlow
            ) { preset, favs, downloads, activeLive, liveVariant ->
                SavedState(preset, favs, downloads, activeLive, liveVariant)
            }.collect { saved ->
                _uiState.update { state ->
                    state.copy(
                        themePreset = saved.preset,
                        favoriteIds = saved.favorites,
                        downloadedIds = saved.downloads,
                        activeLiveId = saved.activeLive,
                        activeLiveVariant = saved.liveVariant
                    )
                }
            }
        }
    }

    private data class SavedState(
        val preset: SknThemePreset,
        val favorites: Set<String>,
        val downloads: Set<String>,
        val activeLive: String,
        val liveVariant: WallpaperColorVariant
    )

    fun selectTab(tab: StoreTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun toggleSearch(active: Boolean) {
        _uiState.update {
            it.copy(
                isSearchActive = active,
                searchQuery = if (!active) "" else it.searchQuery
            )
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun selectWallCategory(category: String) {
        _uiState.update { it.copy(selectedWallCategory = category) }
    }

    fun selectAudioCategory(category: AudioCategory) {
        _uiState.update { it.copy(selectedAudioCategory = category) }
    }

    fun setVaultMode(showDownloads: Boolean) {
        _uiState.update { it.copy(vaultShowDownloadsOnly = showDownloads) }
    }

    fun setThemeSheetVisible(visible: Boolean) {
        _uiState.update { it.copy(showThemeSheet = visible) }
    }

    fun selectTheme(preset: SknThemePreset) {
        viewModelScope.launch {
            preferences.setThemePreset(preset)
        }
    }

    fun selectItemColorVariant(itemId: String, variant: WallpaperColorVariant) {
        _uiState.update { state ->
            state.copy(itemColorVariants = state.itemColorVariants + (itemId to variant))
        }
    }

    fun toggleFavorite(itemId: String) {
        viewModelScope.launch {
            preferences.toggleFavorite(itemId)
        }
    }

    fun openWallpaperPreview(item: WallpaperItem) {
        _uiState.update { it.copy(previewWallpaper = item) }
    }

    fun closeWallpaperPreview() {
        _uiState.update { it.copy(previewWallpaper = null) }
    }

    fun openLivePreview(item: LiveWallpaperItem) {
        _uiState.update { it.copy(previewLive = item) }
    }

    fun closeLivePreview() {
        _uiState.update { it.copy(previewLive = null) }
    }

    fun dismissWriteSettingsDialog() {
        _uiState.update { it.copy(pendingWriteSettingsAudio = null) }
    }

    fun consumeSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    fun toggleAudioPreview(item: AudioToneItem) {
        if (_uiState.value.playingAudioId == item.id) {
            audioPlayer.stop()
            _uiState.update { it.copy(playingAudioId = null, audioProgress = 0f) }
        } else {
            _uiState.update { it.copy(playingAudioId = item.id, audioProgress = 0f) }
            audioPlayer.play(
                scope = viewModelScope,
                item = item,
                onProgress = { progress ->
                    _uiState.update { current ->
                        if (current.playingAudioId == item.id) {
                            current.copy(audioProgress = progress)
                        } else current
                    }
                },
                onComplete = {
                    _uiState.update { current ->
                        if (current.playingAudioId == item.id) {
                            current.copy(playingAudioId = null, audioProgress = 0f)
                        } else current
                    }
                }
            )
        }
    }

    fun applyStaticWallpaper(item: WallpaperItem, target: WallpaperTarget, variant: WallpaperColorVariant) {
        viewModelScope.launch {
            _uiState.update { it.copy(busyActionLabel = "Applying ${item.title}…") }
            val result = SknSystemActions.applyStaticWallpaper(getApplication(), item, target, variant)
            handleActionResult(result)
        }
    }

    fun downloadWallpaper(item: WallpaperItem, variant: WallpaperColorVariant) {
        viewModelScope.launch {
            _uiState.update { it.copy(busyActionLabel = "Saving ${item.title}…") }
            val result = SknSystemActions.downloadWallpaper(getApplication(), item, variant)
            if (result is SystemActionResult.Success) {
                preferences.markDownloaded(item.id)
            }
            handleActionResult(result)
        }
    }

    fun applyLiveWallpaper(item: LiveWallpaperItem, variant: WallpaperColorVariant) {
        viewModelScope.launch {
            preferences.setActiveLiveWallpaper(item.id, variant)
            val result = SknSystemActions.launchLiveWallpaperPicker(getApplication())
            handleActionResult(result)
        }
    }

    fun downloadLiveSnapshot(item: LiveWallpaperItem, variant: WallpaperColorVariant) {
        viewModelScope.launch {
            _uiState.update { it.copy(busyActionLabel = "Rendering HD snapshot…") }
            val result = SknSystemActions.downloadLiveSnapshot(getApplication(), item, variant)
            if (result is SystemActionResult.Success) {
                preferences.markDownloaded(item.id)
            }
            handleActionResult(result)
        }
    }

    fun downloadAudioTone(item: AudioToneItem) {
        viewModelScope.launch {
            _uiState.update { it.copy(busyActionLabel = "Exporting ${item.title}.wav…") }
            val result = SknSystemActions.downloadAudioTone(getApplication(), item)
            if (result is SystemActionResult.Success) {
                preferences.markDownloaded(item.id)
            }
            handleActionResult(result)
        }
    }

    fun applyAppTone(item: AudioToneItem, link: Boolean) {
        viewModelScope.launch {
            handleActionResult(SknSystemActions.shareAppTone(getApplication(), item, link))
        }
    }

    fun applyAudioTone(item: AudioToneItem) {
        viewModelScope.launch {
            _uiState.update { it.copy(busyActionLabel = "Applying ${item.title}…") }
            val result = SknSystemActions.applyAudioTone(getApplication(), item)
            if (result is SystemActionResult.NeedsWriteSettingsPermission) {
                _uiState.update {
                    it.copy(
                        busyActionLabel = null,
                        pendingWriteSettingsAudio = item
                    )
                }
            } else {
                if (result is SystemActionResult.Success) {
                    preferences.markDownloaded(item.id)
                }
                handleActionResult(result)
            }
        }
    }

    fun openWriteSettingsPermission() {
        SknSystemActions.openWriteSettingsScreen(getApplication())
        _uiState.update { it.copy(pendingWriteSettingsAudio = null) }
    }

    private fun handleActionResult(result: SystemActionResult) {
        val message = when (result) {
            is SystemActionResult.Success -> result.message
            is SystemActionResult.Error -> result.message
            SystemActionResult.NeedsWriteSettingsPermission -> null
        }
        _uiState.update {
            it.copy(
                busyActionLabel = null,
                snackbarMessage = message
            )
        }
    }

    override fun onCleared() {
        audioPlayer.stop()
        super.onCleared()
    }
}
