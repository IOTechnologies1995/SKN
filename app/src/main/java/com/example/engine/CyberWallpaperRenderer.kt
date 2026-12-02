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
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.math.sqrt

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
            height * 0.54f,
            width * 0.95f,
            intArrayOf(withAlpha(primary, 52), withAlpha(primary, 12), AndroidColor.TRANSPARENT),
            floatArrayOf(0f, 0.55f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, width, height, paint)
        paint.shader = null

        when (style) {
            ProceduralWallStyle.SL8_BLUEPRINT_GRID -> drawBlueprintGrid(canvas, width, height, primary, secondary)
            ProceduralWallStyle.CARBON_ISO_WAVE -> drawCarbonIsoWave(canvas, width, height, primary, secondary)
            ProceduralWallStyle.HEX_ARMOR_CORE -> drawHexArmorCore(canvas, width, height, primary, secondary)
            ProceduralWallStyle.MONOLITH_STEALTH -> drawMonolithStealth(canvas, width, height, primary, secondary, background)
            ProceduralWallStyle.AMBER_REACTOR -> drawReactorRings(canvas, width, height, primary, secondary)
            ProceduralWallStyle.CRIMSON_BLADE -> drawStealthBlades(canvas, width, height, primary, secondary, background)
            ProceduralWallStyle.PHOSPHOR_MATRIX -> drawPhosphorBlocks(canvas, width, height, primary, secondary)
            ProceduralWallStyle.ULTRAVIOLET_PRISM -> drawPrismWaves(canvas, width, height, primary, secondary)
            ProceduralWallStyle.ORBITAL_RADAR -> drawOrbitalRadar(canvas, width, height, primary, secondary)
            ProceduralWallStyle.CIRCUIT_CONDUIT -> drawCircuitConduit(canvas, width, height, primary, secondary)
            ProceduralWallStyle.NEON_CANYON -> drawNeonCanyon(canvas, width, height, primary, secondary)
            ProceduralWallStyle.CYBER_SOLAR_DISC -> drawCyberSolarDisc(canvas, width, height, primary, secondary, background)
            ProceduralWallStyle.SHATTER_POLY -> drawShatterPoly(canvas, width, height, primary, secondary)
            ProceduralWallStyle.VECTOR_TUNNEL -> drawVectorTunnel(canvas, width, height, primary, secondary)
            ProceduralWallStyle.SONAR_CONCENTRIC -> drawSonarConcentric(canvas, width, height, primary, secondary)
            ProceduralWallStyle.DATA_PILLARS -> drawDataPillars(canvas, width, height, primary, secondary)
            ProceduralWallStyle.CRYSTAL_LATTICE -> drawCrystalLattice(canvas, width, height, primary, secondary)
            ProceduralWallStyle.HORIZON_LASER -> drawHorizonLaser(canvas, width, height, primary, secondary)
            ProceduralWallStyle.CHEVRON_ARMOR -> drawChevronArmor(canvas, width, height, primary, secondary)
            ProceduralWallStyle.QUANTUM_GYRO -> drawQuantumGyro(canvas, width, height, primary, secondary)
            ProceduralWallStyle.TITANIUM_WEAVE -> drawTitaniumWeave(canvas, width, height, primary, secondary)
        }
    }

    private fun drawBlueprintGrid(canvas: Canvas, w: Float, h: Float, primary: Int, secondary: Int) {
        val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = withAlpha(primary, 30)
            strokeWidth = (w * 0.0022f).coerceAtLeast(1f)
        }
        val step = w / 10f
        var x = 0f
        while (x <= w) { canvas.drawLine(x, 0f, x, h, gridPaint); x += step }
        var y = 0f
        while (y <= h) { canvas.drawLine(0f, y, w, y, gridPaint); y += step }

        val cx = w * 0.5f; val cy = h * 0.54f
        val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE; color = withAlpha(primary, 155); strokeWidth = w * 0.0045f
        }
        canvas.drawCircle(cx, cy, w * 0.34f, ringPaint)
        ringPaint.color = withAlpha(secondary, 115); ringPaint.strokeWidth = w * 0.0025f
        canvas.drawCircle(cx, cy, w * 0.44f, ringPaint)

        val r = w * 0.38f
        val path = Path().apply {
            moveTo(cx, cy - r); lineTo(cx + r, cy); lineTo(cx, cy + r); lineTo(cx - r, cy); close()
        }
        canvas.drawPath(path, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE; color = primary; strokeWidth = w * 0.006f
        })
        val accent = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = secondary; strokeWidth = w * 0.004f }
        canvas.drawLine(cx - w * 0.48f, cy, cx - w * 0.14f, cy, accent)
        canvas.drawLine(cx + w * 0.14f, cy, cx + w * 0.48f, cy, accent)
        canvas.drawLine(cx, cy - h * 0.25f, cx, cy - w * 0.14f, accent)
        canvas.drawLine(cx, cy + w * 0.14f, cx, cy + h * 0.25f, accent)
        canvas.drawCircle(cx, cy, w * 0.024f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = primary })
    }

    private fun drawCarbonIsoWave(canvas: Canvas, w: Float, h: Float, primary: Int, secondary: Int) {
        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND }
        val layers = 26
        for (i in 0 until layers) {
            val frac = i / (layers - 1f)
            val baseY = h * (0.34f + frac * 0.56f)
            val path = Path()
            for (s in 0..64) {
                val t = s / 64f
                val x = t * w
                val wave = sin(t * PI * 3.0 + i * 0.35) * h * 0.032f + cos(t * PI * 5.0 - i * 0.2) * h * 0.015f
                val y = baseY + wave.toFloat()
                if (s == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            val isHero = i == 9 || i == 10 || i == 17
            linePaint.color = if (isHero) withAlpha(primary, if (i == 10) 245 else 145) else withAlpha(secondary, (30 + frac * 80).toInt())
            linePaint.strokeWidth = if (isHero) w * 0.007f else w * 0.0026f
            canvas.drawPath(path, linePaint)
        }
    }

    private fun drawHexArmorCore(canvas: Canvas, w: Float, h: Float, primary: Int, secondary: Int) {
        val hexRadius = w * 0.092f
        val hexHeight = (sqrt(3.0) * hexRadius).toFloat()
        val dx = hexRadius * 1.5f
        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = w * 0.004f }
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        val cx = w * 0.5f; val cy = h * 0.52f; val maxDist = hypot(w * 0.65f, h * 0.45f)

        var col = -1
        while (col * dx < w + hexRadius * 2) {
            var row = -1
            while (row * hexHeight < h + hexHeight * 2) {
                val x = col * dx
                val y = row * hexHeight + if (col % 2 == 0) 0f else hexHeight * 0.5f
                val proximity = (1f - (hypot(x - cx, y - cy) / maxDist)).coerceIn(0f, 1f)
                val path = createHexPath(x, y, hexRadius * 0.91f)
                if (proximity > 0.62f) {
                    fillPaint.color = withAlpha(primary, ((proximity - 0.6f) * 140).toInt())
                    canvas.drawPath(path, fillPaint)
                }
                strokePaint.color = if (proximity > 0.72f) withAlpha(primary, (110 + proximity * 145).toInt()) else withAlpha(secondary, (18 + proximity * 55).toInt())
                canvas.drawPath(path, strokePaint)
                row++
            }
            col++
        }
    }

    private fun drawMonolithStealth(canvas: Canvas, w: Float, h: Float, primary: Int, secondary: Int, bg: Int) {
        val blockPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        val slabs = listOf(
            RectF(w * 0.08f, h * 0.36f, w * 0.48f, h * 0.88f) to withAlpha(secondary, 45),
            RectF(w * 0.36f, h * 0.28f, w * 0.84f, h * 0.82f) to withAlpha(primary, 38),
            RectF(w * 0.54f, h * 0.44f, w * 0.94f, h * 0.96f) to withAlpha(secondary, 30)
        )
        slabs.forEach { (rect, color) ->
            blockPaint.shader = LinearGradient(rect.left, rect.top, rect.right, rect.bottom, color, bg, Shader.TileMode.CLAMP)
            canvas.drawRect(rect, blockPaint)
        }
        blockPaint.shader = null
        val edgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; color = withAlpha(primary, 210); strokeWidth = w * 0.0045f }
        canvas.drawLine(w * 0.36f, h * 0.28f, w * 0.84f, h * 0.28f, edgePaint)
        canvas.drawLine(w * 0.36f, h * 0.28f, w * 0.36f, h * 0.82f, edgePaint)
        canvas.drawLine(w * 0.08f, h * 0.58f, w * 0.92f, h * 0.58f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = secondary; strokeWidth = w * 0.009f })
    }

    private fun drawReactorRings(canvas: Canvas, w: Float, h: Float, primary: Int, secondary: Int) {
        val cx = w * 0.5f; val cy = h * 0.54f
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeCap = Paint.Cap.BUTT }
        for (i in 1..10) {
            val r = w * (0.07f + i * 0.044f)
            stroke.strokeWidth = if (i % 3 == 0) w * 0.012f else w * 0.004f
            stroke.color = if (i % 2 == 0) withAlpha(primary, 225 - i * 14) else withAlpha(secondary, 105)
            canvas.drawArc(RectF(cx - r, cy - r, cx + r, cy + r), i * 28f, 220f + (i % 3) * 35f, false, stroke)
        }
        canvas.drawCircle(cx, cy, w * 0.036f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = primary })
    }

    private fun drawStealthBlades(canvas: Canvas, w: Float, h: Float, primary: Int, secondary: Int, bg: Int) {
        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = w * 0.0065f }
        for (i in 0..5) {
            val offset = i * h * 0.13f
            val path = Path().apply {
                moveTo(-w * 0.1f, h * 0.25f + offset); lineTo(w * 1.1f, h * 0.05f + offset)
                lineTo(w * 1.1f, h * 0.12f + offset); lineTo(-w * 0.1f, h * 0.32f + offset); close()
            }
            fill.color = if (i % 2 == 0) withAlpha(primary, 26) else withAlpha(secondary, 22)
            canvas.drawPath(path, fill)
            stroke.color = if (i == 2 || i == 3) primary else withAlpha(secondary, 75)
            canvas.drawLine(-w * 0.1f, h * 0.25f + offset, w * 1.1f, h * 0.05f + offset, stroke)
        }
    }

    private fun drawPhosphorBlocks(canvas: Canvas, w: Float, h: Float, primary: Int, secondary: Int) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val cols = 9; val cellW = w / cols; val rows = (h / cellW).toInt() + 1
        for (c in 0 until cols) {
            for (r in 0 until rows) {
                val hash = ((c * 73 + r * 31) xor (c * r * 17)) and 0xFF
                if (hash < 48) {
                    val rect = RectF(c * cellW + cellW * 0.14f, r * cellW + cellW * 0.14f, (c + 1) * cellW - cellW * 0.14f, (r + 1) * cellW - cellW * 0.14f)
                    paint.style = if (hash < 16) Paint.Style.FILL else Paint.Style.STROKE
                    paint.strokeWidth = w * 0.0035f
                    paint.color = when {
                        hash < 10 -> withAlpha(primary, 210)
                        hash < 24 -> withAlpha(primary, 95)
                        else -> withAlpha(secondary, 50)
                    }
                    canvas.drawRoundRect(rect, cellW * 0.12f, cellW * 0.12f, paint)
                }
            }
        }
    }

    private fun drawPrismWaves(canvas: Canvas, w: Float, h: Float, primary: Int, secondary: Int) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
        for (i in 0 until 20) {
            val frac = i / 19f; val path = Path(); val yCenter = h * (0.30f + frac * 0.50f)
            for (step in 0..48) {
                val t = step / 48f
                val x = t * w; val y = yCenter + (sin(t * PI * 2.5 + frac * 4.5) * h * 0.075f).toFloat()
                if (step == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            paint.strokeWidth = w * (0.003f + (1f - abs(frac - 0.5f) * 2f) * 0.007f)
            paint.shader = LinearGradient(0f, yCenter, w, yCenter, withAlpha(primary, 225), withAlpha(secondary, 225), Shader.TileMode.CLAMP)
            canvas.drawPath(path, paint)
        }
        paint.shader = null
    }

    private fun drawOrbitalRadar(canvas: Canvas, w: Float, h: Float, primary: Int, secondary: Int) {
        val cx = w * 0.5f; val cy = h * 0.54f
        val ring = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = w * 0.0035f }
        for (i in 1..6) {
            ring.color = withAlpha(if (i % 2 == 0) primary else secondary, 55 + i * 22)
            canvas.drawCircle(cx, cy, w * (0.08f * i), ring)
        }
        val sweep = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(cx, cy, cx + w * 0.45f, cy - w * 0.25f, withAlpha(primary, 130), AndroidColor.TRANSPARENT, Shader.TileMode.CLAMP)
        }
        canvas.drawArc(RectF(cx - w * 0.48f, cy - w * 0.48f, cx + w * 0.48f, cy + w * 0.48f), -58f, 52f, true, sweep)
        val tick = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = secondary; strokeWidth = w * 0.004f }
        for (deg in 0 until 360 step 15) {
            val rad = Math.toRadians(deg.toDouble())
            val r1 = w * 0.44f; val r2 = w * (if (deg % 45 == 0) 0.48f else 0.46f)
            canvas.drawLine(cx + (cos(rad) * r1).toFloat(), cy + (sin(rad) * r1).toFloat(), cx + (cos(rad) * r2).toFloat(), cy + (sin(rad) * r2).toFloat(), tick)
        }
        canvas.drawCircle(cx + w * 0.18f, cy - w * 0.14f, w * 0.016f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = primary })
        canvas.drawCircle(cx - w * 0.22f, cy + w * 0.10f, w * 0.012f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = secondary })
    }

    private fun drawCircuitConduit(canvas: Canvas, w: Float, h: Float, primary: Int, secondary: Int) {
        val trace = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND }
        val node = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        for (i in 0 until 12) {
            val startX = w * (0.08f + (i % 6) * 0.17f)
            val startY = h * (0.28f + (i / 6) * 0.34f)
            val midY = startY + h * (0.08f + (i % 3) * 0.05f)
            val endX = startX + w * (if (i % 2 == 0) 0.14f else -0.14f)
            val endY = midY + h * 0.16f
            val path = Path().apply {
                moveTo(startX, startY); lineTo(startX, midY); lineTo(endX, midY + w * 0.06f); lineTo(endX, endY)
            }
            val isHero = i % 3 == 0
            trace.color = if (isHero) primary else withAlpha(secondary, 110)
            trace.strokeWidth = if (isHero) w * 0.007f else w * 0.0035f
            canvas.drawPath(path, trace)
            node.color = if (isHero) secondary else primary
            canvas.drawCircle(startX, startY, w * 0.013f, node)
            canvas.drawCircle(endX, endY, w * 0.013f, node)
        }
    }

    private fun drawNeonCanyon(canvas: Canvas, w: Float, h: Float, primary: Int, secondary: Int) {
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = w * 0.005f }
        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        for (layer in 0 until 8) {
            val baseY = h * (0.44f + layer * 0.065f)
            val path = Path().apply { moveTo(0f, h); lineTo(0f, baseY) }
            val linePath = Path().apply { moveTo(0f, baseY) }
            val peaks = 10
            for (p in 1..peaks) {
                val px = (p.toFloat() / peaks) * w
                val crest = sin(p * 1.45 + layer * 1.1) * h * 0.055f + cos(p * 2.3 - layer) * h * 0.025f
                val py = baseY - abs(crest).toFloat()
                path.lineTo(px, py); linePath.lineTo(px, py)
            }
            path.lineTo(w, h); path.close()
            fill.color = withAlpha(if (layer % 2 == 0) primary else secondary, 18 + layer * 6)
            canvas.drawPath(path, fill)
            stroke.color = if (layer == 2 || layer == 5) primary else withAlpha(secondary, 110 + layer * 12)
            canvas.drawPath(linePath, stroke)
        }
    }

    private fun drawCyberSolarDisc(canvas: Canvas, w: Float, h: Float, primary: Int, secondary: Int, bg: Int) {
        val cx = w * 0.5f; val cy = h * 0.48f; val radius = w * 0.36f
        val discPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(cx, cy - radius, cx, cy + radius, primary, secondary, Shader.TileMode.CLAMP)
        }
        canvas.drawCircle(cx, cy, radius, discPaint)
        val cutPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = bg }
        for (i in 0 until 7) {
            val sliceY = cy + i * radius * 0.135f
            val sliceH = radius * (0.022f + i * 0.011f)
            canvas.drawRect(cx - radius * 1.1f, sliceY, cx + radius * 1.1f, sliceY + sliceH, cutPaint)
        }
        val grid = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = withAlpha(primary, 95); strokeWidth = w * 0.003f }
        val horizon = cy + radius * 0.92f
        canvas.drawLine(0f, horizon, w, horizon, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = primary; strokeWidth = w * 0.007f })
        for (r in 1..8) {
            val gy = horizon + (r * r) * h * 0.0045f
            canvas.drawLine(0f, gy, w, gy, grid)
        }
    }

    private fun drawShatterPoly(canvas: Canvas, w: Float, h: Float, primary: Int, secondary: Int) {
        val pts = listOf(
            0.12f to 0.30f, 0.52f to 0.26f, 0.88f to 0.34f,
            0.22f to 0.48f, 0.56f to 0.50f, 0.82f to 0.55f,
            0.10f to 0.72f, 0.48f to 0.74f, 0.90f to 0.76f, 0.50f to 0.90f
        ).map { (x, y) -> x * w to y * h }
        val tris = listOf(
            Triple(0, 1, 3), Triple(1, 4, 3), Triple(1, 2, 4), Triple(2, 5, 4),
            Triple(3, 4, 6), Triple(4, 7, 6), Triple(4, 5, 7), Triple(5, 8, 7), Triple(6, 7, 9), Triple(7, 8, 9)
        )
        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = w * 0.0045f }
        tris.forEachIndexed { idx, (a, b, c) ->
            val path = Path().apply {
                moveTo(pts[a].first, pts[a].second); lineTo(pts[b].first, pts[b].second); lineTo(pts[c].first, pts[c].second); close()
            }
            fill.color = withAlpha(if (idx % 3 == 0) primary else secondary, 20 + (idx % 4) * 14)
            canvas.drawPath(path, fill)
            stroke.color = if (idx == 1 || idx == 6) primary else withAlpha(secondary, 90)
            canvas.drawPath(path, stroke)
        }
    }

    private fun drawVectorTunnel(canvas: Canvas, w: Float, h: Float, primary: Int, secondary: Int) {
        val cx = w * 0.5f; val cy = h * 0.52f
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
        for (i in 1..14) {
            val frac = i / 14f
            val scale = frac * frac
            val rx = w * 0.52f * scale
            val ry = h * 0.42f * scale
            stroke.color = if (i % 3 == 0) withAlpha(primary, (60 + frac * 195).toInt()) else withAlpha(secondary, (35 + frac * 130).toInt())
            stroke.strokeWidth = w * (0.002f + frac * 0.0055f)
            canvas.drawRoundRect(RectF(cx - rx, cy - ry, cx + rx, cy + ry), rx * 0.14f, rx * 0.14f, stroke)
        }
    }

    private fun drawSonarConcentric(canvas: Canvas, w: Float, h: Float, primary: Int, secondary: Int) {
        val cx = w * 0.5f; val cy = h * 0.55f
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
        for (i in 1..18) {
            val r = w * 0.055f * i
            paint.strokeWidth = if (i % 4 == 0) w * 0.008f else w * 0.003f
            paint.color = if (i % 3 == 0) withAlpha(primary, 220 - i * 8) else withAlpha(secondary, 130 - i * 5)
            canvas.drawCircle(cx, cy, r, paint)
        }
        canvas.drawCircle(cx, cy, w * 0.025f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = primary })
    }

    private fun drawDataPillars(canvas: Canvas, w: Float, h: Float, primary: Int, secondary: Int) {
        val cols = 14; val gap = w * 0.018f; val barW = (w - gap * (cols + 1)) / cols
        val fill = Paint(Paint.ANTI_ALIAS_FLAG)
        for (c in 0 until cols) {
            val left = gap + c * (barW + gap)
            val heightFrac = 0.22f + abs(sin(c * 0.75 + 0.5)).toFloat() * 0.52f
            val top = h * (0.90f - heightFrac)
            val bottom = h * 0.90f
            fill.shader = LinearGradient(left, top, left, bottom, if (c % 3 == 0) secondary else primary, AndroidColor.TRANSPARENT, Shader.TileMode.CLAMP)
            canvas.drawRoundRect(RectF(left, top, left + barW, bottom), barW * 0.35f, barW * 0.35f, fill)
        }
        fill.shader = null
    }

    private fun drawCrystalLattice(canvas: Canvas, w: Float, h: Float, primary: Int, secondary: Int) {
        val step = w * 0.16f
        val line = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = withAlpha(secondary, 55); strokeWidth = w * 0.003f }
        val node = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = primary }
        var y = 0f
        while (y < h + step) {
            canvas.drawLine(0f, y, w, y + w * 0.5f, line)
            canvas.drawLine(w, y, 0f, y + w * 0.5f, line)
            y += step
        }
        var row = 0
        while (row * step < h) {
            for (col in 1..5) {
                val px = col * (w / 6f)
                val py = row * step + (if (col % 2 == 0) step * 0.5f else 0f)
                if (py > h * 0.28f) {
                    canvas.drawCircle(px, py, w * 0.011f, node)
                }
            }
            row++
        }
    }

    private fun drawHorizonLaser(canvas: Canvas, w: Float, h: Float, primary: Int, secondary: Int) {
        val midY = h * 0.54f
        val glow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, midY - h * 0.18f, 0f, midY + h * 0.18f,
                intArrayOf(AndroidColor.TRANSPARENT, withAlpha(primary, 130), AndroidColor.TRANSPARENT),
                floatArrayOf(0f, 0.5f, 1f), Shader.TileMode.CLAMP)
        }
        canvas.drawRect(0f, midY - h * 0.18f, w, midY + h * 0.18f, glow)
        canvas.drawLine(0f, midY, w, midY, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = secondary; strokeWidth = w * 0.008f })
        canvas.drawCircle(w * 0.5f, midY, w * 0.14f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE; color = primary; strokeWidth = w * 0.005f
        })
    }

    private fun drawChevronArmor(canvas: Canvas, w: Float, h: Float, primary: Int, secondary: Int) {
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeJoin = Paint.Join.MITER }
        for (i in 0 until 10) {
            val y = h * (0.28f + i * 0.068f)
            val path = Path().apply {
                moveTo(w * 0.06f, y + w * 0.18f)
                lineTo(w * 0.5f, y)
                lineTo(w * 0.94f, y + w * 0.18f)
            }
            val hero = i == 3 || i == 4 || i == 7
            stroke.color = if (hero) primary else withAlpha(secondary, 70 + i * 10)
            stroke.strokeWidth = if (hero) w * 0.012f else w * 0.005f
            canvas.drawPath(path, stroke)
        }
    }

    private fun drawQuantumGyro(canvas: Canvas, w: Float, h: Float, primary: Int, secondary: Int) {
        val cx = w * 0.5f; val cy = h * 0.52f
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
        for (i in 0 until 6) {
            canvas.save()
            canvas.rotate(i * 30f, cx, cy)
            paint.color = if (i % 2 == 0) withAlpha(primary, 210) else withAlpha(secondary, 130)
            paint.strokeWidth = w * 0.0055f
            canvas.drawOval(RectF(cx - w * 0.40f, cy - w * 0.14f, cx + w * 0.40f, cy + w * 0.14f), paint)
            canvas.restore()
        }
        canvas.drawCircle(cx, cy, w * 0.042f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = primary })
        canvas.drawCircle(cx, cy, w * 0.018f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = secondary })
    }

    private fun drawTitaniumWeave(canvas: Canvas, w: Float, h: Float, primary: Int, secondary: Int) {
        val step = w * 0.065f
        val p1 = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = withAlpha(primary, 48); strokeWidth = step * 0.34f }
        val p2 = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = withAlpha(secondary, 65); strokeWidth = step * 0.12f }
        var offset = -h
        var idx = 0
        while (offset < w + h) {
            canvas.drawLine(offset, 0f, offset + h * 0.65f, h, p1)
            if (idx % 4 == 0) {
                canvas.drawLine(offset, 0f, offset + h * 0.65f, h, p2)
            }
            offset += step
            idx++
        }
    }

    private fun createHexPath(cx: Float, cy: Float, radius: Float): Path {
        val path = Path()
        for (i in 0 until 6) {
            val angle = (PI / 3.0) * i
            val px = cx + (radius * cos(angle)).toFloat()
            val py = cy + (radius * sin(angle)).toFloat()
            if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
        }
        path.close()
        return path
    }

    private fun withAlpha(color: Int, alpha: Int): Int =
        (color and 0x00FFFFFF) or (alpha.coerceIn(0, 255) shl 24)
}
