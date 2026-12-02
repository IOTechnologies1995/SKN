package com.example.engine

import android.app.WallpaperManager
import android.content.ComponentName
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.provider.Settings
import com.example.model.AudioCategory
import com.example.model.AudioToneItem
import com.example.model.LiveWallpaperItem
import com.example.model.WallpaperColorVariant
import com.example.model.WallpaperItem
import com.example.model.WallpaperTarget
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

sealed class SystemActionResult {
    data class Success(val message: String) : SystemActionResult()
    data object NeedsWriteSettingsPermission : SystemActionResult()
    data class Error(val message: String) : SystemActionResult()
}

object SknSystemActions {

    suspend fun applyStaticWallpaper(
        context: Context,
        item: WallpaperItem,
        target: WallpaperTarget,
        variant: WallpaperColorVariant = WallpaperColorVariant.ORIGINAL
    ): SystemActionResult = withContext(Dispatchers.IO) {
        runCatching {
            val bitmap = CyberWallpaperRenderer.renderWallpaperBitmap(context, item, variant)
            val manager = WallpaperManager.getInstance(context)
            val flags = when (target) {
                WallpaperTarget.HOME -> WallpaperManager.FLAG_SYSTEM
                WallpaperTarget.LOCK -> WallpaperManager.FLAG_LOCK
                WallpaperTarget.BOTH -> WallpaperManager.FLAG_SYSTEM or WallpaperManager.FLAG_LOCK
            }
            manager.setBitmap(bitmap, null, true, flags)
            val suffix = if (variant == WallpaperColorVariant.ORIGINAL) "" else " (${variant.label})"
            SystemActionResult.Success("${item.title}$suffix applied to ${target.label}")
        }.getOrElse { e ->
            SystemActionResult.Error("Could not apply wallpaper: ${e.localizedMessage ?: "unknown error"}")
        }
    }

    suspend fun downloadWallpaper(
        context: Context,
        item: WallpaperItem,
        variant: WallpaperColorVariant = WallpaperColorVariant.ORIGINAL
    ): SystemActionResult = withContext(Dispatchers.IO) {
        val bitmap = CyberWallpaperRenderer.renderWallpaperBitmap(context, item, variant)
        val suffix = if (variant == WallpaperColorVariant.ORIGINAL) "" else "_${sanitizeFileName(variant.label)}"
        saveBitmapToPictures(context, bitmap, "SKN_${sanitizeFileName(item.title)}$suffix.png")
    }

    suspend fun downloadLiveSnapshot(
        context: Context,
        item: LiveWallpaperItem,
        variant: WallpaperColorVariant = WallpaperColorVariant.ORIGINAL
    ): SystemActionResult = withContext(Dispatchers.IO) {
        val bitmap = CyberWallpaperRenderer.renderLiveSnapshotBitmap(item, variant)
        val suffix = if (variant == WallpaperColorVariant.ORIGINAL) "" else "_${sanitizeFileName(variant.label)}"
        saveBitmapToPictures(context, bitmap, "SKN_Live_${sanitizeFileName(item.title)}$suffix.png")
    }

    fun launchLiveWallpaperPicker(context: Context): SystemActionResult {
        val component = ComponentName(context, SknLiveWallpaperService::class.java)
        val directIntent = Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER).apply {
            putExtra(WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT, component)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            context.startActivity(directIntent)
            SystemActionResult.Success("Opening Android Live Wallpaper preview…")
        }.recoverCatching {
            val fallback = Intent(WallpaperManager.ACTION_LIVE_WALLPAPER_CHOOSER).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(fallback)
            SystemActionResult.Success("Select 'SKN Live Engine' to apply")
        }.getOrElse {
            SystemActionResult.Error("Live wallpaper picker is unavailable on this device")
        }
    }

    suspend fun downloadAudioTone(
        context: Context,
        item: AudioToneItem
    ): SystemActionResult = withContext(Dispatchers.IO) {
        runCatching {
            val wavBytes = CyberAudioSynthesizer.synthesizeWavBytes(item)
            val saved = saveAudioToMediaStore(context, item, wavBytes)
            if (saved != null) {
                val folder = if (item.category == AudioCategory.RINGTONE) "Ringtones/SKN" else "Notifications/SKN"
                SystemActionResult.Success("${item.title} saved to $folder")
            } else {
                SystemActionResult.Error("Could not save audio file")
            }
        }.getOrElse { e ->
            SystemActionResult.Error("Download failed: ${e.localizedMessage ?: "storage error"}")
        }
    }

    suspend fun applyAudioTone(
        context: Context,
        item: AudioToneItem
    ): SystemActionResult = withContext(Dispatchers.IO) {
        if (!Settings.System.canWrite(context)) {
            return@withContext SystemActionResult.NeedsWriteSettingsPermission
        }
        runCatching {
            val wavBytes = CyberAudioSynthesizer.synthesizeWavBytes(item)
            val uri = saveAudioToMediaStore(context, item, wavBytes)
                ?: return@withContext SystemActionResult.Error("Unable to register tone in MediaStore")

            val ringtoneType = if (item.category == AudioCategory.RINGTONE) {
                RingtoneManager.TYPE_RINGTONE
            } else {
                RingtoneManager.TYPE_NOTIFICATION
            }
            RingtoneManager.setActualDefaultRingtoneUri(context, ringtoneType, uri)
            val label = if (item.category == AudioCategory.RINGTONE) "default Ringtone" else "default Notification"
            SystemActionResult.Success("${item.title} set as $label")
        }.getOrElse { e ->
            SystemActionResult.Error("Could not set tone: ${e.localizedMessage ?: "system error"}")
        }
    }

    suspend fun shareAppTone(context: Context, item: AudioToneItem, link: Boolean): SystemActionResult {
        return runCatching {
            val uri = withContext(Dispatchers.IO) {
                val dir = File(context.cacheDir, "shared_tones").apply { mkdirs() }
                val file = File(dir, java.util.UUID.randomUUID().toString() + ".wav")
                file.writeBytes(CyberAudioSynthesizer.synthesizeWavBytes(item))
                androidx.core.content.FileProvider.getUriForFile(context, context.packageName + ".tones", file)
            }
            val pkg = if (link) "com.aistudio.linkdialer.qvkmpx" else "com.aistudio.beam.rxqmtv"
            val action = if (link) "com.link.action.SET_RINGTONE" else "com.beam.action.SET_NOTIFICATION_TONE"
            val intent = Intent(action).apply {
                setPackage(pkg)
                setDataAndType(uri, "audio/wav")
                clipData = android.content.ClipData.newRawUri(item.title, uri)
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra("tone_title", item.title)
                putExtra("source_app", "SKN")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            SystemActionResult.Success("Opening " + if (link) "LINK" else "BEAM")
        }.getOrElse {
            SystemActionResult.Error("Install or update " + if (link) "LINK" else "BEAM")
        }
    }

    fun openWriteSettingsScreen(context: Context) {
        val intent = Intent(
            Settings.ACTION_MANAGE_WRITE_SETTINGS,
            Uri.parse("package:${context.packageName}")
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    private fun saveBitmapToPictures(
        context: Context,
        bitmap: Bitmap,
        fileName: String
    ): SystemActionResult {
        return runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                    put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/SKN")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
                val resolver = context.contentResolver
                val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                    ?: return SystemActionResult.Error("MediaStore insert failed")
                resolver.openOutputStream(uri)?.use { stream ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
                }
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
                SystemActionResult.Success("Saved to Pictures/SKN")
            } else {
                val dir = File(context.getExternalFilesDir(Environment.DIRECTORY_PICTURES), "SKN")
                dir.mkdirs()
                val file = File(dir, fileName)
                FileOutputStream(file).use { stream ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
                }
                SystemActionResult.Success("Saved to SKN Pictures folder")
            }
        }.getOrElse { e ->
            SystemActionResult.Error("Could not save image: ${e.localizedMessage ?: "IO error"}")
        }
    }

    private fun saveAudioToMediaStore(
        context: Context,
        item: AudioToneItem,
        wavBytes: ByteArray
    ): Uri? {
        val isRingtone = item.category == AudioCategory.RINGTONE
        val fileName = "SKN_${sanitizeFileName(item.title)}.wav"
        val relativeDir = if (isRingtone) {
            "${Environment.DIRECTORY_RINGTONES}/SKN"
        } else {
            "${Environment.DIRECTORY_NOTIFICATIONS}/SKN"
        }

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val resolver = context.contentResolver
            val values = ContentValues().apply {
                put(MediaStore.Audio.Media.DISPLAY_NAME, fileName)
                put(MediaStore.Audio.Media.TITLE, "SKN ${item.title}")
                put(MediaStore.Audio.Media.ARTIST, "SKN · SL8 OS")
                put(MediaStore.Audio.Media.MIME_TYPE, "audio/wav")
                put(MediaStore.Audio.Media.RELATIVE_PATH, relativeDir)
                put(MediaStore.Audio.Media.IS_RINGTONE, isRingtone)
                put(MediaStore.Audio.Media.IS_NOTIFICATION, !isRingtone)
                put(MediaStore.Audio.Media.IS_ALARM, false)
                put(MediaStore.Audio.Media.IS_MUSIC, false)
                put(MediaStore.Audio.Media.IS_PENDING, 1)
            }
            val uri = resolver.insert(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, values) ?: return null
            resolver.openOutputStream(uri)?.use { it.write(wavBytes) }
            values.clear()
            values.put(MediaStore.Audio.Media.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
            uri
        } else {
            val baseDir = context.getExternalFilesDir(
                if (isRingtone) Environment.DIRECTORY_RINGTONES else Environment.DIRECTORY_NOTIFICATIONS
            )
            val dir = File(baseDir, "SKN").apply { mkdirs() }
            val file = File(dir, fileName)
            FileOutputStream(file).use { it.write(wavBytes) }
            Uri.fromFile(file)
        }
    }

    private fun sanitizeFileName(raw: String): String =
        raw.replace(Regex("[^A-Za-z0-9_-]"), "_")
}
