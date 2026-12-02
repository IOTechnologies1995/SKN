package com.example.engine

import android.graphics.ColorMatrix as AndroidColorMatrix
import android.graphics.ColorMatrixColorFilter as AndroidColorMatrixColorFilter
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.toArgb
import com.example.model.LiveWallpaperItem
import com.example.model.WallpaperColorVariant
import com.example.model.WallpaperSource
import kotlin.math.cos
import kotlin.math.sin

object ColorVariantFilter {

    data class ResolvedPalette(
        val primary: Int,
        val secondary: Int,
        val background: Int,
        val accentCompose: Color
    )

    fun resolveProceduralPalette(
        source: WallpaperSource.Procedural,
        variant: WallpaperColorVariant
    ): ResolvedPalette {
        return if (variant == WallpaperColorVariant.ORIGINAL) {
            ResolvedPalette(
                primary = source.primaryColor.toArgb(),
                secondary = source.secondaryColor.toArgb(),
                background = source.backgroundColor.toArgb(),
                accentCompose = source.primaryColor
            )
        } else {
            ResolvedPalette(
                primary = variant.primaryColor.toArgb(),
                secondary = variant.secondaryColor.toArgb(),
                background = variant.backgroundColor.toArgb(),
                accentCompose = variant.primaryColor
            )
        }
    }

    fun resolveLivePalette(
        item: LiveWallpaperItem,
        variant: WallpaperColorVariant
    ): ResolvedPalette {
        return if (variant == WallpaperColorVariant.ORIGINAL) {
            ResolvedPalette(
                primary = item.primaryColor.toArgb(),
                secondary = item.secondaryColor.toArgb(),
                background = item.backgroundColor.toArgb(),
                accentCompose = item.primaryColor
            )
        } else {
            ResolvedPalette(
                primary = variant.primaryColor.toArgb(),
                secondary = variant.secondaryColor.toArgb(),
                background = variant.backgroundColor.toArgb(),
                accentCompose = variant.primaryColor
            )
        }
    }

    fun composeColorFilterFor(variant: WallpaperColorVariant): ColorFilter? {
        if (variant == WallpaperColorVariant.ORIGINAL) return null
        return ColorFilter.colorMatrix(ColorMatrix(buildMatrixArray(variant)))
    }

    fun androidColorFilterFor(variant: WallpaperColorVariant): AndroidColorMatrixColorFilter? {
        if (variant == WallpaperColorVariant.ORIGINAL) return null
        return AndroidColorMatrixColorFilter(AndroidColorMatrix(buildMatrixArray(variant)))
    }

    private fun buildMatrixArray(variant: WallpaperColorVariant): FloatArray {
        val result = AndroidColorMatrix()

        if (variant.invertLight) {
            // Smooth luminance inversion with preserved cyan bias for Frost light-mode look
            val invert = AndroidColorMatrix(
                floatArrayOf(
                    -0.88f, 0f, 0f, 0f, 240f,
                    0f, -0.84f, 0f, 0f, 246f,
                    0f, 0f, -0.78f, 0f, 250f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
            result.postConcat(invert)
        }

        if (variant.hueShiftDegrees != 0f) {
            result.postConcat(hueRotationMatrix(variant.hueShiftDegrees))
        }

        if (variant.saturationScale != 1.0f) {
            val sat = AndroidColorMatrix().apply { setSaturation(variant.saturationScale) }
            result.postConcat(sat)
        }

        return result.array
    }

    private fun hueRotationMatrix(degrees: Float): AndroidColorMatrix {
        val rad = Math.toRadians(degrees.toDouble())
        val cosA = cos(rad).toFloat()
        val sinA = sin(rad).toFloat()
        val lumR = 0.213f
        val lumG = 0.715f
        val lumB = 0.072f
        val matrix = floatArrayOf(
            lumR + cosA * (1 - lumR) + sinA * (-lumR),
            lumG + cosA * (-lumG) + sinA * (-lumG),
            lumB + cosA * (-lumB) + sinA * (1 - lumB),
            0f, 0f,

            lumR + cosA * (-lumR) + sinA * 0.143f,
            lumG + cosA * (1 - lumG) + sinA * 0.140f,
            lumB + cosA * (-lumB) + sinA * (-0.283f),
            0f, 0f,

            lumR + cosA * (-lumR) + sinA * (-(1 - lumR)),
            lumG + cosA * (-lumG) + sinA * lumG,
            lumB + cosA * (1 - lumB) + sinA * lumB,
            0f, 0f,

            0f, 0f, 0f, 1f, 0f
        )
        return AndroidColorMatrix(matrix)
    }
}
