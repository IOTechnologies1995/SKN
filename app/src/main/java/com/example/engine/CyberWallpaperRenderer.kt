package com.example.engine

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import com.example.model.LiveWallpaperItem
import com.example.model.ProceduralWallStyle
import com.example.model.WallpaperColorVariant
import com.example.model.WallpaperItem
import com.example.model.WallpaperSource
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin

object CyberWallpaperRenderer {

    fun renderWallpaperBitmap(
        context: Context,
        item: WallpaperItem,
        variant: WallpaperColorVariant = WallpaperColorVariant.ORIGINAL,
        width: Int = 1080,
        height: Int = 2400
    ): Bitmap {
        return when (val src = item.source) {
            is WallpaperSource.DrawableAsset -> {
                val decoded = BitmapFactory.decodeResource(context.resources, src.resId)
                    ?: return Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
                val filter = ColorVariantFilter.androidColorFilterFor(variant)
                if (filter == null) {
                    decoded
                } else {
                    val tinted = Bitmap.createBitmap(decoded.width, decoded.height, Bitmap.Config.ARGB_8888)
                    val canvas = Canvas(tinted)
                    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { colorFilter = filter }
                    canvas.drawBitmap(decoded, 0f, 0f, paint)
                    tinted
                }
            }
            is WallpaperSource.Procedural -> {
                val palette = ColorVariantFilter.resolveProceduralPalette(src, variant)
                val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
                val canvas = Canvas(bmp)
                drawProceduralWallpaper(
                    canvas = canvas,
                    width = width.toFloat(),
                    height = height.toFloat(),
                    style = src.style,
                    primary = palette.primary,
                    secondary = palette.secondary,
                    background = palette.background
                )
                bmp
            }
        }
    }

    fun renderLiveSnapshotBitmap(
        item: LiveWallpaperItem,
        variant: WallpaperColorVariant = WallpaperColorVariant.ORIGINAL,
        timeSeconds: Float = 2.4f,
        width: Int = 1080,
        height: Int = 2400
    ): Bitmap {
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        LiveShaderRenderer.drawLiveShaderFrame(
            canvas = canvas,
            width = width.toFloat(),
            height = height.toFloat(),
            item = item,
            variant = variant,
            timeSeconds = timeSeconds,
            xOffset = 0.5f,
            touchX = -1f,
            touchY = -1f
        )
        return bmp
    }

    fun drawProceduralWallpaper(
        canvas: Canvas,
        width: Float,
        height: Float,
        style: ProceduralWallStyle,
        primary: Int,
        secondary: Int,
        background: Int
    ) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        canvas.drawColor(background)

        paint.shader = RadialGradient(
            width * 0.5f,
            height * 0.52f,
            width * 0.95f,
            intArrayOf(withAlpha(primary, 48), withAlpha(primary, 10), AndroidColor.TRANSPARENT),
            floatArrayOf(0f, 0.52f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, width, height, paint)
        paint.shader = null

        when (style) {
            ProceduralWallStyle.KINETIC_MOIRE -> drawKineticMoire(canvas, width, height, primary, secondary)
            ProceduralWallStyle.GRAVITY_WELL -> drawGravityWell(canvas, width, height, primary, secondary, background)
            ProceduralWallStyle.HOLO_TOPOGRAPHY -> drawHoloTopography(canvas, width, height, primary, secondary)
            ProceduralWallStyle.PLASMA_FILAMENT -> drawPlasmaFilament(canvas, width, height, primary, secondary)
            ProceduralWallStyle.ZERO_G_SPHERES -> drawZeroGSpheres(canvas, width, height, primary, secondary, background)
            ProceduralWallStyle.CHROME_KALEIDOSCOPE -> drawChromeKaleidoscope(canvas, width, height, primary, secondary)
            ProceduralWallStyle.PULSE_WAVEGUIDE -> drawPulseWaveguide(canvas, width, height, primary, secondary)
            ProceduralWallStyle.CYBER_KINTSUGI -> drawCyberKintsugi(canvas, width, height, primary, secondary)
            ProceduralWallStyle.AETHER_PORTAL -> drawAetherPortal(canvas, width, height, primary, secondary)
            ProceduralWallStyle.FRACTAL_PYLON -> drawFractalPylon(canvas, width, height, primary, secondary, background)
            ProceduralWallStyle.STELLAR_DRIFT -> drawStellarDrift(canvas, width, height, primary, secondary)
            ProceduralWallStyle.LIQUID_RIBBONS -> drawLiquidRibbons(canvas, width, height, primary, secondary)
            ProceduralWallStyle.TACTICAL_COMPASS -> drawTacticalCompass(canvas, width, height, primary, secondary)
            ProceduralWallStyle.PRISM_CAUSTICS -> drawPrismCaustics(canvas, width, height, primary, secondary)
            ProceduralWallStyle.ISOMETRIC_CITY -> drawIsometricCity(canvas, width, height, primary, secondary, background)
            ProceduralWallStyle.WARP_HORIZON -> drawWarpHorizon(canvas, width, height, primary, secondary)
            ProceduralWallStyle.AUDIO_MANDALA -> drawAudioMandala(canvas, width, height, primary, secondary)
            ProceduralWallStyle.FROST_ORIGAMI -> drawFrostOrigami(canvas, width, height, primary, secondary)
            ProceduralWallStyle.OBSIDIAN_ECLIPSE -> drawObsidianEclipse(canvas, width, height, primary, secondary, background)
            ProceduralWallStyle.LASER_LATTICE -> drawLaserLattice(canvas, width, height, primary, secondary)
            ProceduralWallStyle.SOLAR_FLARE_RING -> drawSolarFlareRing(canvas, width, height, primary, secondary, background)
        }
    }

    private fun drawKineticMoire(canvas: Canvas, w: Float, h: Float, primary: Int, secondary: Int) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = (w * 0.0028f).coerceAtLeast(1f) }
        val c1x = w * 0.36f; val c1y = h * 0.44f
        val c2x = w * 0.64f; val c2y = h * 0.58f
        for (i in 1..28) {
            val r = w * 0.042f * i
            p.color = withAlpha(primary, (185 - i * 4).coerceAtLeast(28))
            canvas.drawCircle(c1x, c1y, r, p)
            p.color = withAlpha(secondary, (140 - i * 3).coerceAtLeast(22))
            canvas.drawCircle(c2x, c2y, r, p)
        }
        val dot = Paint(Paint.ANTI_ALIAS_FLAG)
        dot.color = primary; canvas.drawCircle(c1x, c1y, w * 0.022f, dot)
        dot.color = secondary; canvas.drawCircle(c2x, c2y, w * 0.018f, dot)
    }

    private fun drawGravityWell(canvas: Canvas, w: Float, h: Float, primary: Int, secondary: Int, bg: Int) {
        val cx = w * 0.5f; val cy = h * 0.52f
        val line = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = (w * 0.0032f).coerceAtLeast(1.2f) }
        val grid = 14
        for (row in 0..grid) {
            val path = Path()
            val y0 = h * (0.20f + (row.toFloat() / grid) * 0.68f)
            for (s in 0..48) {
                val x = (s / 48f) * w
                val d = hypot(x - cx, y0 - cy) / (w * 0.42f)
                val pull = exp((-d * d * 1.4).toDouble()).toFloat() * h * 0.16f
                val y = y0 + pull
                if (s == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            line.color = if (row % 3 == 0) withAlpha(primary, 200) else withAlpha(secondary, 80)
            canvas.drawPath(path, line)
        }
        for (col in 0..10) {
            val path = Path()
            val x0 = (col / 10f) * w
            for (s in 0..48) {
                val y = h * (0.20f + (s / 48f) * 0.68f)
                val d = hypot(x0 - cx, y - cy) / (w * 0.42f)
                val pull = exp((-d * d * 1.4).toDouble()).toFloat()
                val x = x0 + (cx - x0) * pull * 0.48f
                val yy = y + pull * h * 0.16f
                if (s == 0) path.moveTo(x, yy) else path.lineTo(x, yy)
            }
            line.color = withAlpha(primary, 95)
            canvas.drawPath(path, line)
        }
        canvas.drawCircle(cx, cy + h * 0.12f, w * 0.09f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = bg })
        canvas.drawCircle(cx, cy + h * 0.12f, w * 0.092f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE; color = primary; strokeWidth = w * 0.008f
        })
    }

    private fun drawHoloTopography(canvas: Canvas, w: Float, h: Float, primary: Int, secondary: Int) {
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
        for (level in 1..15) {
            val path = Path()
            val rad = w * (0.06f + level * 0.045f)
            val cx = w * (0.5f + 0.06f * sin(level * 0.5f))
            val cy = h * (0.52f + 0.03f * cos(level * 0.4f))
            for (a in 0..72) {
                val theta = (a / 72.0) * 2.0 * PI
                val warp = 1.0 + 0.22 * sin(theta * 3.0 + level * 0.22) + 0.14 * cos(theta * 5.0 - level * 0.15)
                val px = cx + (cos(theta) * rad * warp).toFloat()
                val py = cy + (sin(theta) * rad * 1.45 * warp).toFloat()
                if (a == 0) path.moveTo(px, py) else path.lineTo(px, py)
            }
            path.close()
            val hero = level == 4 || level == 8 || level == 12
            stroke.color = if (hero) primary else withAlpha(secondary, 48 + level * 7)
            stroke.strokeWidth = if (hero) w * 0.007f else w * 0.003f
            canvas.drawPath(path, stroke)
        }
    }

    private fun drawPlasmaFilament(canvas: Canvas, w: Float, h: Float, primary: Int, secondary: Int) {
        val glow = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND }
        val core = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND; color = secondary }
        for (strand in 0 until 7) {
            val path = Path()
            val baseX = w * (0.14f + strand * 0.12f)
            for (s in 0..36) {
                val frac = s / 36f
                val y = h * (0.12f + frac * 0.80f)
                val jitter = sin(frac * 18.0 + strand * 2.1) * w * 0.055 + cos(frac * 31.0 - strand) * w * 0.025
                val x = baseX + jitter.toFloat()
                if (s == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            glow.color = withAlpha(primary, if (strand == 3) 140 else 65)
            glow.strokeWidth = w * (if (strand == 3) 0.028f else 0.014f)
            canvas.drawPath(path, glow)
            core.strokeWidth = w * (if (strand == 3) 0.006f else 0.003f)
            core.color = if (strand % 2 == 0) primary else secondary
            canvas.drawPath(path, core)
        }
    }

    private fun drawZeroGSpheres(canvas: Canvas, w: Float, h: Float, primary: Int, secondary: Int, bg: Int) {
        val spheres = listOf(
            Triple(w * 0.30f, h * 0.34f, w * 0.16f),
            Triple(w * 0.68f, h * 0.44f, w * 0.24f),
            Triple(w * 0.36f, h * 0.62f, w * 0.20f),
            Triple(w * 0.72f, h * 0.76f, w * 0.13f),
            Triple(w * 0.22f, h * 0.80f, w * 0.09f)
        )
        val fill = Paint(Paint.ANTI_ALIAS_FLAG)
        val rim = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
        spheres.forEachIndexed { idx, (cx, cy, r) ->
            fill.shader = RadialGradient(
                cx - r * 0.32f, cy - r * 0.32f, r * 1.25f,
                intArrayOf(withAlpha(if (idx % 2 == 0) secondary else primary, 220), withAlpha(primary, 65), bg),
                floatArrayOf(0f, 0.45f, 1f), Shader.TileMode.CLAMP
            )
            canvas.drawCircle(cx, cy, r, fill)
            rim.color = withAlpha(primary, 185)
            rim.strokeWidth = w * 0.0045f
            canvas.drawCircle(cx, cy, r, rim)
        }
    }

    private fun drawChromeKaleidoscope(canvas: Canvas, w: Float, h: Float, primary: Int, secondary: Int) {
        val cx = w * 0.5f; val cy = h * 0.52f; val rMax = min(w, h) * 0.48f
        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = w * 0.0038f }
        val petals = 12
        for (i in 0 until petals) {
            val a1 = (i.toDouble() / petals) * 2.0 * PI
            val a2 = ((i + 0.5) / petals) * 2.0 * PI
            val a3 = ((i + 1.0) / petals) * 2.0 * PI
            val path = Path().apply {
                moveTo(cx, cy)
                lineTo(cx + (cos(a1) * rMax * 0.62).toFloat(), cy + (sin(a1) * rMax * 0.62).toFloat())
                lineTo(cx + (cos(a2) * rMax).toFloat(), cy + (sin(a2) * rMax).toFloat())
                lineTo(cx + (cos(a3) * rMax * 0.62).toFloat(), cy + (sin(a3) * rMax * 0.62).toFloat())
                close()
            }
            fill.color = withAlpha(if (i % 2 == 0) primary else secondary, 28 + (i % 3) * 18)
            canvas.drawPath(path, fill)
            stroke.color = if (i % 2 == 0) withAlpha(primary, 200) else withAlpha(secondary, 120)
            canvas.drawPath(path, stroke)
        }
        canvas.drawCircle(cx, cy, rMax * 0.14f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = primary })
        canvas.drawCircle(cx, cy, rMax * 0.07f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = secondary })
    }

    private fun drawPulseWaveguide(canvas: Canvas, w: Float, h: Float, primary: Int, secondary: Int) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND }
        for (layer in 0 until 9) {
            val yBase = h * (0.30f + layer * 0.055f)
            val path = Path()
            for (s in 0..80) {
                val u = s / 80f
                val env = exp(-((u - 0.5) * 4.2).pow(2.0)).toFloat()
                val osc = sin(u * PI * 14.0 + layer * 0.7).toFloat() * h * 0.095f * env
                val x = u * w; val y = yBase + osc
                if (s == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            val hero = layer == 4
            paint.strokeWidth = if (hero) w * 0.009f else w * 0.0038f
            paint.color = if (hero) secondary else withAlpha(primary, 85 + (4 - abs(layer - 4)) * 38)
            canvas.drawPath(path, paint)
        }
    }

    private fun drawCyberKintsugi(canvas: Canvas, w: Float, h: Float, primary: Int, secondary: Int) {
        val glow = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = w * 0.018f; strokeJoin = Paint.Join.BEVEL; color = withAlpha(primary, 65) }
        val vein = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = w * 0.0055f; strokeJoin = Paint.Join.BEVEL; color = primary }
        val fine = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = w * 0.0025f; color = secondary }
        val cracks = listOf(
            listOf(0.0f to 0.24f, 0.28f to 0.36f, 0.44f to 0.49f, 0.72f to 0.56f, 1.0f to 0.48f),
            listOf(0.44f to 0.49f, 0.36f to 0.68f, 0.52f to 0.82f, 0.46f to 1.0f),
            listOf(0.28f to 0.36f, 0.54f to 0.22f, 0.82f to 0.14f, 1.0f to 0.20f),
            listOf(0.72f to 0.56f, 0.84f to 0.74f, 1.0f to 0.86f),
            listOf(0.0f to 0.62f, 0.22f to 0.66f, 0.36f to 0.68f)
        )
        cracks.forEach { pts ->
            val path = Path()
            pts.forEachIndexed { idx, (fx, fy) ->
                if (idx == 0) path.moveTo(fx * w, fy * h) else path.lineTo(fx * w, fy * h)
            }
            canvas.drawPath(path, glow)
            canvas.drawPath(path, vein)
            canvas.drawPath(path, fine)
        }
    }

    private fun drawAetherPortal(canvas: Canvas, w: Float, h: Float, primary: Int, secondary: Int) {
        val cx = w * 0.5f; val cy = h * 0.50f
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
        for (i in 0 until 22) {
            val frac = i / 21f
            val rx = w * (0.06f + frac * 0.48f)
            val ry = rx * 1.32f
            canvas.save()
            canvas.rotate(i * 11f, cx, cy)
            stroke.color = if (i % 3 == 0) withAlpha(primary, (65 + frac * 185).toInt()) else withAlpha(secondary, (35 + frac * 125).toInt())
            stroke.strokeWidth = w * (0.0025f + frac * 0.005f)
            val path = Path()
            for (v in 0 until 6) {
                val a = (PI / 3.0) * v
                val px = cx + (cos(a) * rx).toFloat(); val py = cy + (sin(a) * ry).toFloat()
                if (v == 0) path.moveTo(px, py) else path.lineTo(px, py)
            }
            path.close()
            canvas.drawPath(path, stroke)
            canvas.restore()
        }
    }

    private fun drawFractalPylon(canvas: Canvas, w: Float, h: Float, primary: Int, secondary: Int, bg: Int) {
        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        val edge = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = w * 0.0045f }
        for (tier in 0 until 9) {
            val frac = tier / 8f
            val halfW = w * (0.44f - frac * 0.34f)
            val topY = h * (0.86f - frac * 0.56f)
            val botY = topY + h * 0.10f
            val rect = RectF(w * 0.5f - halfW, topY, w * 0.5f + halfW, botY)
            fill.shader = LinearGradient(rect.left, topY, rect.right, botY, withAlpha(primary, 32 + tier * 10), bg, Shader.TileMode.CLAMP)
            canvas.drawRect(rect, fill)
            edge.color = if (tier % 2 == 0) primary else withAlpha(secondary, 150)
            canvas.drawLine(rect.left, topY, rect.right, topY, edge)
        }
        canvas.drawLine(w * 0.5f, h * 0.14f, w * 0.5f, h * 0.92f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = withAlpha(secondary, 140); strokeWidth = w * 0.004f })
    }

    private fun drawStellarDrift(canvas: Canvas, w: Float, h: Float, primary: Int, secondary: Int) {
        val dot = Paint(Paint.ANTI_ALIAS_FLAG)
        for (i in 0 until 95) {
            val sx = ((i * 73 + 19) % 97) / 97f * w
            val sy = ((i * 41 + 29) % 89) / 89f * h
            val r = w * (0.003f + (i % 4) * 0.002f)
            dot.color = withAlpha(if (i % 5 == 0) primary else secondary, 75 + (i % 4) * 45)
            canvas.drawCircle(sx, sy, r, dot)
        }
        val cx = w * 0.55f; val cy = h * 0.50f
        val orbit = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = w * 0.004f }
        canvas.save()
        canvas.rotate(-22f, cx, cy)
        for (r in 1..4) {
            orbit.color = withAlpha(if (r == 2) primary else secondary, 90 + r * 32)
            canvas.drawOval(RectF(cx - w * (0.14f * r), cy - w * (0.045f * r), cx + w * (0.14f * r), cy + w * (0.045f * r)), orbit)
        }
        canvas.restore()
        canvas.drawCircle(cx, cy, w * 0.085f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(cx - w * 0.03f, cy - w * 0.03f, w * 0.11f, secondary, primary, Shader.TileMode.CLAMP)
        })
    }

    private fun drawLiquidRibbons(canvas: Canvas, w: Float, h: Float, primary: Int, secondary: Int) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND }
        for (i in 0 until 12) {
            val path = Path()
            val xBase = w * (0.18f + (i / 11f) * 0.64f)
            for (s in 0..64) {
                val u = s / 64f
                val y = u * h
                val x = xBase + (sin(u * PI * 3.0 + i * 0.42) * w * 0.16f).toFloat()
                if (s == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            paint.shader = LinearGradient(0f, 0f, 0f, h, withAlpha(primary, 210), withAlpha(secondary, 190), Shader.TileMode.CLAMP)
            paint.strokeWidth = w * (0.004f + (i % 3) * 0.005f)
            canvas.drawPath(path, paint)
        }
        paint.shader = null
    }

    private fun drawTacticalCompass(canvas: Canvas, w: Float, h: Float, primary: Int, secondary: Int) {
        val cx = w * 0.5f; val cy = h * 0.52f; val r = w * 0.39f
        val ring = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = w * 0.005f; color = primary }
        canvas.drawCircle(cx, cy, r, ring)
        ring.color = withAlpha(secondary, 95); ring.strokeWidth = w * 0.0025f
        canvas.drawCircle(cx, cy, r * 0.72f, ring)
        val tick = Paint(Paint.ANTI_ALIAS_FLAG).apply { strokeWidth = w * 0.0035f }
        for (deg in 0 until 360 step 6) {
            val rad = Math.toRadians(deg.toDouble())
            val major = deg % 30 == 0
            tick.color = if (major) primary else withAlpha(secondary, 90)
            val rIn = r * (if (major) 0.86f else 0.93f)
            canvas.drawLine(
                cx + (cos(rad) * rIn).toFloat(), cy + (sin(rad) * rIn).toFloat(),
                cx + (cos(rad) * r).toFloat(), cy + (sin(rad) * r).toFloat(), tick
            )
        }
        val pitch = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = withAlpha(secondary, 165); strokeWidth = w * 0.004f }
        for (k in -3..3) {
            val py = cy + k * r * 0.16f
            val hw = if (k == 0) r * 0.55f else r * (0.28f - abs(k) * 0.04f)
            canvas.drawLine(cx - hw, py, cx + hw, py, pitch)
        }
    }

    private fun drawPrismCaustics(canvas: Canvas, w: Float, h: Float, primary: Int, secondary: Int) {
        val beam = Paint(Paint.ANTI_ALIAS_FLAG)
        for (i in 0 until 7) {
            val topX = w * 0.48f; val topY = h * 0.44f
            val spread = (i - 3) * w * 0.16f
            val path = Path().apply {
                moveTo(topX, topY)
                lineTo(w * 0.5f + spread - w * 0.06f, h)
                lineTo(w * 0.5f + spread + w * 0.06f, h)
                close()
            }
            beam.shader = LinearGradient(topX, topY, w * 0.5f + spread, h, withAlpha(if (i % 2 == 0) primary else secondary, 130), AndroidColor.TRANSPARENT, Shader.TileMode.CLAMP)
            canvas.drawPath(path, beam)
        }
        beam.shader = null
        val tri = Path().apply {
            moveTo(w * 0.50f, h * 0.28f)
            lineTo(w * 0.78f, h * 0.54f)
            lineTo(w * 0.22f, h * 0.54f)
            close()
        }
        canvas.drawPath(tri, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = withAlpha(secondary, 26) })
        canvas.drawPath(tri, Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; color = primary; strokeWidth = w * 0.007f })
    }

    private fun drawIsometricCity(canvas: Canvas, w: Float, h: Float, primary: Int, secondary: Int, bg: Int) {
        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = w * 0.0038f }
        val towers = listOf(
            Triple(0.22f, 0.54f, 0.18f), Triple(0.50f, 0.36f, 0.22f), Triple(0.78f, 0.50f, 0.18f),
            Triple(0.35f, 0.64f, 0.20f), Triple(0.65f, 0.62f, 0.20f), Triple(0.50f, 0.74f, 0.24f)
        )
        towers.forEachIndexed { idx, (fx, fy, fw) ->
            val cx = w * fx; val topY = h * fy; val hw = w * fw * 0.5f; val dh = hw * 0.55f
            val topFace = Path().apply {
                moveTo(cx, topY - dh); lineTo(cx + hw, topY); lineTo(cx, topY + dh); lineTo(cx - hw, topY); close()
            }
            val leftFace = Path().apply {
                moveTo(cx - hw, topY); lineTo(cx, topY + dh); lineTo(cx, h); lineTo(cx - hw, h); close()
            }
            val rightFace = Path().apply {
                moveTo(cx + hw, topY); lineTo(cx, topY + dh); lineTo(cx, h); lineTo(cx + hw, h); close()
            }
            fill.color = withAlpha(primary, if (idx == 1) 130 else 55)
            canvas.drawPath(topFace, fill)
            fill.shader = LinearGradient(cx - hw, topY, cx, h, withAlpha(secondary, 42), bg, Shader.TileMode.CLAMP)
            canvas.drawPath(leftFace, fill)
            fill.shader = LinearGradient(cx + hw, topY, cx, h, withAlpha(primary, 36), bg, Shader.TileMode.CLAMP)
            canvas.drawPath(rightFace, fill)
            fill.shader = null
            stroke.color = if (idx == 1) primary else withAlpha(secondary, 130)
            canvas.drawPath(topFace, stroke)
        }
    }

    private fun drawWarpHorizon(canvas: Canvas, w: Float, h: Float, primary: Int, secondary: Int) {
        val cx = w * 0.5f; val cy = h * 0.46f
        val streak = Paint(Paint.ANTI_ALIAS_FLAG).apply { strokeCap = Paint.Cap.ROUND }
        for (i in 0 until 72) {
            val angle = (i / 72.0) * 2.0 * PI + 0.13
            val r1 = w * (0.10f + ((i * 17) % 10) * 0.025f)
            val r2 = r1 + w * (0.22f + ((i * 23) % 9) * 0.055f)
            val x1 = cx + (cos(angle) * r1).toFloat(); val y1 = cy + (sin(angle) * r1 * 1.4f).toFloat()
            val x2 = cx + (cos(angle) * r2).toFloat(); val y2 = cy + (sin(angle) * r2 * 1.4f).toFloat()
            streak.shader = LinearGradient(x1, y1, x2, y2, AndroidColor.TRANSPARENT, if (i % 3 == 0) primary else secondary, Shader.TileMode.CLAMP)
            streak.strokeWidth = w * (0.0025f + (i % 3) * 0.0022f)
            canvas.drawLine(x1, y1, x2, y2, streak)
        }
        streak.shader = null
    }

    private fun drawAudioMandala(canvas: Canvas, w: Float, h: Float, primary: Int, secondary: Int) {
        val cx = w * 0.5f; val cy = h * 0.52f; val baseR = w * 0.18f
        val bar = Paint(Paint.ANTI_ALIAS_FLAG).apply { strokeCap = Paint.Cap.ROUND; strokeWidth = w * 0.009f }
        val rays = 48
        for (i in 0 until rays) {
            val a = (i.toDouble() / rays) * 2.0 * PI
            val len = w * (0.06f + 0.18f * abs(sin(a * 4.0)).toFloat() + 0.07f * abs(cos(a * 7.0)).toFloat())
            val x1 = cx + (cos(a) * baseR).toFloat(); val y1 = cy + (sin(a) * baseR).toFloat()
            val x2 = cx + (cos(a) * (baseR + len)).toFloat(); val y2 = cy + (sin(a) * (baseR + len)).toFloat()
            bar.shader = LinearGradient(x1, y1, x2, y2, primary, secondary, Shader.TileMode.CLAMP)
            canvas.drawLine(x1, y1, x2, y2, bar)
        }
        bar.shader = null
        canvas.drawCircle(cx, cy, baseR * 0.78f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE; color = primary; strokeWidth = w * 0.005f
        })
    }

    private fun drawFrostOrigami(canvas: Canvas, w: Float, h: Float, primary: Int, secondary: Int) {
        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        val edge = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = w * 0.004f }
        val folds = listOf(
            listOf(0.0f to 0.20f, 0.56f to 0.34f, 0.24f to 0.58f),
            listOf(0.56f to 0.34f, 1.0f to 0.24f, 0.78f to 0.60f),
            listOf(0.56f to 0.34f, 0.78f to 0.60f, 0.24f to 0.58f),
            listOf(0.24f to 0.58f, 0.78f to 0.60f, 0.48f to 0.88f),
            listOf(0.0f to 0.72f, 0.24f to 0.58f, 0.48f to 0.88f),
            listOf(0.78f to 0.60f, 1.0f to 0.82f, 0.48f to 0.88f)
        )
        folds.forEachIndexed { idx, pts ->
            val path = Path().apply {
                moveTo(pts[0].first * w, pts[0].second * h)
                lineTo(pts[1].first * w, pts[1].second * h)
                lineTo(pts[2].first * w, pts[2].second * h)
                close()
            }
            fill.color = withAlpha(if (idx % 2 == 0) primary else secondary, 24 + (idx % 3) * 18)
            canvas.drawPath(path, fill)
            edge.color = if (idx == 2) primary else withAlpha(secondary, 100)
            canvas.drawPath(path, edge)
        }
    }

    private fun drawObsidianEclipse(canvas: Canvas, w: Float, h: Float, primary: Int, secondary: Int, bg: Int) {
        val cx = w * 0.5f; val cy = h * 0.48f; val r = w * 0.27f
        canvas.drawCircle(cx, cy, r * 2.1f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(cx, cy, r * 2.1f,
                intArrayOf(withAlpha(primary, 220), withAlpha(primary, 65), AndroidColor.TRANSPARENT),
                floatArrayOf(0.45f, 0.68f, 1f), Shader.TileMode.CLAMP)
        })
        val flare = Paint(Paint.ANTI_ALIAS_FLAG).apply { strokeCap = Paint.Cap.ROUND }
        for (i in 0 until 36) {
            val a = (i / 36.0) * 2.0 * PI
            val len = r * (1.22f + 0.48f * abs(sin(a * 3.0 + 0.6)).toFloat())
            flare.color = withAlpha(if (i % 2 == 0) primary else secondary, 130)
            flare.strokeWidth = w * 0.005f
            canvas.drawLine(cx + (cos(a) * r).toFloat(), cy + (sin(a) * r).toFloat(), cx + (cos(a) * len).toFloat(), cy + (sin(a) * len).toFloat(), flare)
        }
        canvas.drawCircle(cx, cy, r, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = bg })
        canvas.drawCircle(cx, cy, r, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE; color = secondary; strokeWidth = w * 0.006f
        })
    }

    private fun drawLaserLattice(canvas: Canvas, w: Float, h: Float, primary: Int, secondary: Int) {
        val glow = Paint(Paint.ANTI_ALIAS_FLAG).apply { strokeWidth = w * 0.014f; color = withAlpha(primary, 55) }
        val beam = Paint(Paint.ANTI_ALIAS_FLAG).apply { strokeWidth = w * 0.0038f }
        val lines = listOf(
            listOf(0f, h * 0.22f, w, h * 0.64f),
            listOf(0f, h * 0.56f, w, h * 0.26f),
            listOf(0f, h * 0.78f, w, h * 0.44f),
            listOf(w * 0.18f, 0f, w * 0.84f, h),
            listOf(w * 0.82f, 0f, w * 0.16f, h)
        )
        lines.forEachIndexed { idx, c ->
            canvas.drawLine(c[0], c[1], c[2], c[3], glow)
            beam.color = if (idx % 2 == 0) primary else secondary
            canvas.drawLine(c[0], c[1], c[2], c[3], beam)
        }
        canvas.drawCircle(w * 0.50f, h * 0.50f, w * 0.025f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = secondary })
    }

    private fun drawSolarFlareRing(canvas: Canvas, w: Float, h: Float, primary: Int, secondary: Int, bg: Int) {
        val cx = w * 0.50f; val cy = h * 0.50f
        canvas.save()
        canvas.rotate(-28f, cx, cy)
        val backArc = RectF(cx - w * 0.46f, cy - w * 0.16f, cx + w * 0.46f, cy + w * 0.16f)
        val ring = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = w * 0.024f; color = withAlpha(primary, 130) }
        canvas.drawArc(backArc, 180f, 180f, false, ring)
        canvas.restore()

        val orbR = w * 0.22f
        canvas.drawCircle(cx, cy, orbR, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(cx - orbR * 0.35f, cy - orbR * 0.35f, orbR * 1.4f, secondary, bg, Shader.TileMode.CLAMP)
        })

        canvas.save()
        canvas.rotate(-28f, cx, cy)
        val frontArc = RectF(cx - w * 0.46f, cy - w * 0.16f, cx + w * 0.46f, cy + w * 0.16f)
        ring.color = primary; ring.strokeWidth = w * 0.018f
        canvas.drawArc(frontArc, 0f, 180f, false, ring)
        ring.color = secondary; ring.strokeWidth = w * 0.005f
        canvas.drawArc(frontArc, 0f, 180f, false, ring)
        canvas.restore()
    }

    private fun withAlpha(color: Int, alpha: Int): Int =
        (color and 0x00FFFFFF) or (alpha.coerceIn(0, 255) shl 24)
}
