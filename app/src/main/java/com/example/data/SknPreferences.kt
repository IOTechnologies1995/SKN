package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.WallpaperColorVariant
import com.example.ui.theme.SknThemePreset
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.sknDataStore by preferencesDataStore(name = "skn_store_prefs")

class SknPreferences(private val context: Context) {

    private object Keys {
        val THEME_PRESET = stringPreferencesKey("theme_preset")
        val FAVORITE_IDS = stringSetPreferencesKey("favorite_ids")
        val DOWNLOADED_IDS = stringSetPreferencesKey("downloaded_ids")
        val ACTIVE_LIVE_ID = stringPreferencesKey("active_live_id")
        val ACTIVE_LIVE_VARIANT = stringPreferencesKey("active_live_variant")
    }

    val themePresetFlow: Flow<SknThemePreset> = context.sknDataStore.data.map { prefs ->
        SknThemePreset.fromId(prefs[Keys.THEME_PRESET])
    }

    val favoriteIdsFlow: Flow<Set<String>> = context.sknDataStore.data.map { prefs ->
        prefs[Keys.FAVORITE_IDS] ?: emptySet()
    }

    val downloadedIdsFlow: Flow<Set<String>> = context.sknDataStore.data.map { prefs ->
        prefs[Keys.DOWNLOADED_IDS] ?: emptySet()
    }

    val activeLiveWallpaperIdFlow: Flow<String> = context.sknDataStore.data.map { prefs ->
        prefs[Keys.ACTIVE_LIVE_ID] ?: SknCatalog.liveWallpapers.first().id
    }

    val activeLiveVariantFlow: Flow<WallpaperColorVariant> = context.sknDataStore.data.map { prefs ->
        WallpaperColorVariant.fromId(prefs[Keys.ACTIVE_LIVE_VARIANT])
    }

    suspend fun setThemePreset(preset: SknThemePreset) {
        context.sknDataStore.edit { prefs ->
            prefs[Keys.THEME_PRESET] = preset.id
        }
    }

    suspend fun toggleFavorite(itemId: String) {
        context.sknDataStore.edit { prefs ->
            val current = prefs[Keys.FAVORITE_IDS]?.toMutableSet() ?: mutableSetOf()
            if (!current.add(itemId)) {
                current.remove(itemId)
            }
            prefs[Keys.FAVORITE_IDS] = current
        }
    }

    suspend fun markDownloaded(itemId: String) {
        context.sknDataStore.edit { prefs ->
            val current = prefs[Keys.DOWNLOADED_IDS]?.toMutableSet() ?: mutableSetOf()
            current.add(itemId)
            prefs[Keys.DOWNLOADED_IDS] = current
        }
    }

    suspend fun setActiveLiveWallpaper(liveId: String, variant: WallpaperColorVariant) {
        context.sknDataStore.edit { prefs ->
            prefs[Keys.ACTIVE_LIVE_ID] = liveId
            prefs[Keys.ACTIVE_LIVE_VARIANT] = variant.id
        }
        context.getSharedPreferences(LIVE_SYNC_PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_LIVE_WALLPAPER_ID, liveId)
            .putString(KEY_LIVE_VARIANT_ID, variant.id)
            .apply()
    }

    companion object {
        const val LIVE_SYNC_PREFS = "skn_live_sync"
        const val KEY_LIVE_WALLPAPER_ID = "selected_live_id"
        const val KEY_LIVE_VARIANT_ID = "selected_live_variant_id"

        fun getActiveLiveIdSync(context: Context): String {
            return context.getSharedPreferences(LIVE_SYNC_PREFS, Context.MODE_PRIVATE)
                .getString(KEY_LIVE_WALLPAPER_ID, SknCatalog.liveWallpapers.first().id)
                ?: SknCatalog.liveWallpapers.first().id
        }

        fun getActiveLiveVariantSync(context: Context): WallpaperColorVariant {
            val id = context.getSharedPreferences(LIVE_SYNC_PREFS, Context.MODE_PRIVATE)
                .getString(KEY_LIVE_VARIANT_ID, WallpaperColorVariant.ORIGINAL.id)
            return WallpaperColorVariant.fromId(id)
        }
    }
}
