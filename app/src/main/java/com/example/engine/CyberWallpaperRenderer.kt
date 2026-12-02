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
import androidx.compose.ui.graphics.toArgb
import com.example.model.LiveWallpaperItem
import com.example.model.LiveWallpaperShader
import com.example.model.ProceduralWallStyle
import com.example.model.WallpaperItem
import com.example.model.WallpaperSource
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.sin

object CyberWallpaperRenderer {

    fun renderWallpaperBitmap(
        context: Context,
        item: WallpaperItem,
        width: Int = 1080,
        height: Int = 2400
    ): Bitmap {
        return when (val src = item.source) {
            is WallpaperSource.DrawableAsset -> {
                BitmapFactory.decodeResource(context.resources, src.resId)
                    ?: Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            }
            is WallpaperSource.Procedural -> {
                val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
                val canvas = Canvas(bmp)
                drawProceduralWallpaper(
                    canvas = canvas,
                    width = width.toFloat(),
                    height = height.toFloat(),
                    style = src.style,
                    primary = src.primaryColor.toArgb(),
                    secondary = src.secondaryColor.toArgb(),
                    background = src.backgroundColor.toArgb()
                )
                bmp
            }
        }
    }

    fun renderLiveSnapshotBitmap(
        item: LiveWallpaperItem,
        timeSeconds: Float = 2.4f,
        width: Int = 1080,
        height: Int = 2400
    ): Bitmap {
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        drawLiveShaderFrame(
            canvas = canvas,
            width = width.toFloat(),
            height = height.toFloat(),
            item = item,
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

        // Subtle atmospheric radial backlight
        paint.shader = RadialGradient(
            width * 0.5f,
            height * 0.56f,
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
            ProceduralWallStyle.MONOLITH_STEALTH -> drawMonolithStealth(canvas, width, height, primary, secondary)
            ProceduralWallStyle.AMBER_REACTOR -> drawReactorRings(canvas, width, height, primary, secondary)
            ProceduralWallStyle.CRIMSON_BLADE -> drawStealthBlades(canvas, width, height, primary, secondary)
            ProceduralWallStyle.PHOSPHOR_MATRIX -> drawPhosphorBlocks(canvas, width, height, primary, secondary)
            ProceduralWallStyle.ULTRAVIOLET_PRISM -> drawPrismWaves(canvas, width, height, primary, secondary)
        }
    }

    private fun drawBlueprintGrid(canvas: Canvas, w: Float, h: Float, primary: Int, secondary: Int) {
        val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = withAlpha(primary, 28)
            strokeWidth = (w * 0.0022f).coerceAtLeast(1f)
        }
        val step = w / 10f
        var x = 0f
        while (x <= w) {
            canvas.drawLine(x, 0f, x, h, gridPaint)
            x += step
        }
        var y = 0f
        while (y <= h) {
            canvas.drawLine(0f, y, w, y, gridPaint)
            y += step
        }

        // Precision central architectural diamond & telemetry rings
        val cx = w * 0.5f
        val cy = h * 0.54f
        val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = withAlpha(primary, 145)
            strokeWidth = w * 0.0045f
        }
        canvas.drawCircle(cx, cy, w * 0.34f, ringPaint)
        ringPaint.color = withAlpha(secondary, 110)
        ringPaint.strokeWidth = w * 0.0025f
        canvas.drawCircle(cx, cy, w * 0.44f, ringPaint)

        // Rotated diamond frame
        val path = Path().apply {
            val r = w * 0.38f
            moveTo(cx, cy - r)
            lineTo(cx + r, cy)
            lineTo(cx, cy + r)
            lineTo(cx - r, cy)
            close()
        }
        val diamondPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = primary
            strokeWidth = w * 0.006f
        }
        canvas.drawPath(path, diamondPaint)

        // Glowing crosshairs & corner brackets
        val accentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = secondary
            strokeWidth = w * 0.004f
        }
        canvas.drawLine(cx - w * 0.48f, cy, cx - w * 0.14f, cy, accentPaint)
        canvas.drawLine(cx + w * 0.14f, cy, cx + w * 0.48f, cy, accentPaint)
        canvas.drawLine(cx, cy - h * 0.25f, cx, cy - w * 0.14f, accentPaint)
        canvas.drawLine(cx, cy + w * 0.14f, cx, cy + h * 0.25f, accentPaint)

        // Core node
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = primary
            style = Paint.Style.FILL
        }
        canvas.drawCircle(cx, cy, w * 0.022f, fillPaint)
    }

    private fun drawCarbonIsoWave(canvas: Canvas, w: Float, h: Float, primary: Int, secondary: Int) {
        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
        }
        val layers = 26
        for (i in 0 until layers) {
            val frac = i / (layers - 1f)
            val baseY = h * (0.34f + frac * 0.56f)
            val path = Path()
            val samples = 64
            for (s in 0..samples) {
                val t = s / samples.toFloat()
                val x = t * w
                val wave = sin(t * PI * 3.0 + i * 0.35) * h * 0.032f +
                    cos(t * PI * 5.0 - i * 0.2) * h * 0.015f
                val y = baseY + wave.toFloat()
                if (s == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            val isHero = i == 9 || i == 10 || i == 17
            linePaint.color = if (isHero) {
                withAlpha(primary, if (i == 10) 245 else 145)
            } else {
                withAlpha(secondary, (30 + frac * 80).toInt())
            }
            linePaint.strokeWidth = if (isHero) w * 0.007f else w * 0.0026f
            canvas.drawPath(path, linePaint)
        }
    }

    private fun drawHexArmorCore(canvas: Canvas, w: Float, h: Float, primary: Int, secondary: Int) {
        val hexRadius = w * 0.092f
        val hexHeight = (kotlin.math.sqrt(3.0) * hexRadius).toFloat()
        val dx = hexRadius * 1.5f
        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = w * 0.004f
        }
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        val cx = w * 0.5f
        val cy = h * 0.52f
        val maxDist = hypot(w * 0.65f, h * 0.45f)

        var col = -1
        while (col * dx < w + hexRadius * 2) {
            var row = -1
            while (row * hexHeight < h + hexHeight * 2) {
                val x = col * dx
                val y = row * hexHeight + if (col % 2 == 0) 0f else hexHeight * 0.5f
                val dist = hypot(x - cx, y - cy)
                val proximity = (1f - (dist / maxDist)).coerceIn(0f, 1f)
                val path = createHexPath(x, y, hexRadius * 0.91f)

                if (proximity > 0.62f) {
                    fillPaint.color = withAlpha(primary, ((proximity - 0.6f) * 140).toInt())
                    canvas.drawPath(path, fillPaint)
                }
                strokePaint.color = if (proximity > 0.72f) {
                    withAlpha(primary, (110 + proximity * 145).toInt())
                } else {
                    withAlpha(secondary, (18 + proximity * 55).toInt())
                }
                canvas.drawPath(path, strokePaint)
                row++
            }
            col++
        }
    }

    private fun drawMonolithStealth(canvas: Canvas, w: Float, h: Float, primary: Int, secondary: Int) {
        val blockPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        // Layered matte titanium slabs
        val slabs = listOf(
            RectF(w * 0.08f, h * 0.36f, w * 0.48f, h * 0.88f) to AndroidColor.rgb(18, 22, 28),
            RectF(w * 0.36f, h * 0.28f, w * 0.84f, h * 0.82f) to AndroidColor.rgb(24, 30, 38),
            RectF(w * 0.54f, h * 0.44f, w * 0.94f, h * 0.96f) to AndroidColor.rgb(14, 18, 24)
        )
        slabs.forEach { (rect, color) ->
            blockPaint.shader = LinearGradient(
                rect.left, rect.top, rect.right, rect.bottom,
                color, AndroidColor.rgb(7, 9, 12), Shader.TileMode.CLAMP
            )
            canvas.drawRect(rect, blockPaint)
        }
        blockPaint.shader = null

        val edgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = withAlpha(primary, 210)
            strokeWidth = w * 0.004f
        }
        canvas.drawLine(w * 0.36f, h * 0.28f, w * 0.84f, h * 0.28f, edgePaint)
        canvas.drawLine(w * 0.36f, h * 0.28f, w * 0.36f, h * 0.82f, edgePaint)

        // Piercing cyan accent slash
        val slashPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = secondary
            strokeWidth = w * 0.009f
        }
        canvas.drawLine(w * 0.08f, h * 0.58f, w * 0.92f, h * 0.58f, slashPaint)
    }

    private fun drawReactorRings(canvas: Canvas, w: Float, h: Float, primary: Int, secondary: Int) {
        val cx = w * 0.5f
        val cy = h * 0.54f
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.BUTT
        }
        for (i in 1..10) {
            val r = w * (0.07f + i * 0.044f)
            stroke.strokeWidth = if (i % 3 == 0) w * 0.012f else w * 0.004f
            stroke.color = if (i % 2 == 0) withAlpha(primary, 220 - i * 14) else withAlpha(secondary, 100)
            val rect = RectF(cx - r, cy - r, cx + r, cy + r)
            canvas.drawArc(rect, i * 28f, 220f + (i % 3) * 35f, false, stroke)
        }
        val glow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = primary
            style = Paint.Style.FILL
        }
        canvas.drawCircle(cx, cy, w * 0.036f, glow)
    }

    private fun drawStealthBlades(canvas: Canvas, w: Float, h: Float, primary: Int, secondary: Int) {
        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = w * 0.0065f
        }
        for (i in 0..5) {
            val offset = i * h * 0.13f
            val path = Path().apply {
                moveTo(-w * 0.1f, h * 0.25f + offset)
                lineTo(w * 1.1f, h * 0.05f + offset)
                lineTo(w * 1.1f, h * 0.12f + offset)
                lineTo(-w * 0.1f, h * 0.32f + offset)
                close()
            }
            fill.color = withAlpha(if (i % 2 == 0) AndroidColor.rgb(22, 16, 20) else AndroidColor.rgb(34, 24, 30), 230)
            canvas.drawPath(path, fill)
            stroke.color = if (i == 2 || i == 3) primary else withAlpha(secondary, 65)
            canvas.drawLine(-w * 0.1f, h * 0.25f + offset, w * 1.1f, h * 0.05f + offset, stroke)
        }
    }

    private fun drawPhosphorBlocks(canvas: Canvas, w: Float, h: Float, primary: Int, secondary: Int) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val cols = 9
        val cellW = w / cols
        val rows = (h / cellW).toInt() + 1
        for (c in 0 until cols) {
            for (r in 0 until rows) {
                val hash = ((c * 73 + r * 31) xor (c * r * 17)) and 0xFF
                if (hash < 48) {
                    val left = c * cellW + cellW * 0.14f
                    val top = r * cellW + cellW * 0.14f
                    val right = (c + 1) * cellW - cellW * 0.14f
                    val bottom = (r + 1) * cellW - cellW * 0.14f
                    paint.style = if (hash < 16) Paint.Style.FILL else Paint.Style.STROKE
                    paint.strokeWidth = w * 0.0035f
                    paint.color = when {
                        hash < 10 -> withAlpha(primary, 210)
                        hash < 24 -> withAlpha(primary, 95)
                        else -> withAlpha(secondary, 45)
                    }
                    canvas.drawRoundRect(RectF(left, top, right, bottom), cellW * 0.12f, cellW * 0.12f, paint)
                }
            }
        }
    }

    private fun drawPrismWaves(canvas: Canvas, w: Float, h: Float, primary: Int, secondary: Int) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
        for (i in 0 until 20) {
            val frac = i / 19f
            val path = Path()
            val yCenter = h * (0.30f + frac * 0.50f)
            for (step in 0..48) {
                val t = step / 48f
                val x = t * w
                val y = yCenter + (sin(t * PI * 2.5 + frac * 4.5) * h * 0.075f).toFloat()
                if (step == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            paint.strokeWidth = w * (0.003f + (1f - kotlin.math.abs(frac - 0.5f) * 2f) * 0.007f)
            paint.shader = LinearGradient(
                0f, yCenter, w, yCenter,
                withAlpha(primary, 220), withAlpha(secondary, 220), Shader.TileMode.CLAMP
            )
            canvas.drawPath(path, paint)
        }
        paint.shader = null
    }

    // ------------------------------------------------------------------------
    // REAL-TIME 60 FPS LIVE WALLPAPER SHADER ENGINE
    // Shared between Compose live previews AND SknLiveWallpaperService
    // ------------------------------------------------------------------------

    fun drawLiveShaderFrame(
        canvas: Canvas,
        width: Float,
        height: Float,
        item: LiveWallpaperItem,
        timeSeconds: Float,
        xOffset: Float = 0.5f,
        touchX: Float = -1f,
        touchY: Float = -1f
    ) {
        val primary = item.primaryColor.toArgb()
        val secondary = item.secondaryColor.toArgb()
        val bg = item.backgroundColor.toArgb()
        canvas.drawColor(bg)

        when (item.shader) {
            LiveWallpaperShader.CYBER_GRID_HORIZON ->
                drawLiveCyberGrid(canvas, width, height, primary, secondary, timeSeconds, xOffset)
            LiveWallpaperShader.ORBITAL_HUD_CORE ->
                drawLiveOrbitalHud(canvas, width, height, primary, secondary, timeSeconds, xOffset)
            LiveWallpaperShader.DATA_STREAM_SL8 ->
                drawLiveDataStream(canvas, width, height, primary, secondary, timeSeconds)
            LiveWallpaperShader.QUANTUM_WAVEFIELD ->
                drawLiveQuantumWave(canvas, width, height, primary, secondary, timeSeconds)
            LiveWallpaperShader.HEX_PULSE_LATTICE ->
                drawLiveHexPulse(canvas, width, height, primary, secondary, timeSeconds, touchX, touchY)
            LiveWallpaperShader.FROST_PRISM_DRIFT ->
                drawLiveFrostPrism(canvas, width, height, primary, secondary, timeSeconds, xOffset)
        }
    }

    private fun drawLiveCyberGrid(
        canvas: Canvas, w: Float, h: Float, primary: Int, secondary: Int, t: Float, xOffset: Float
    ) {
        val horizonY = h * 0.48f
        val vanishX = w * (0.5f + (xOffset - 0.5f) * 0.16f)

        // Upper atmospheric glow
        val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                vanishX, horizonY, w * 0.85f,
                intArrayOf(withAlpha(primary, 95), withAlpha(primary, 20), AndroidColor.TRANSPARENT),
                floatArrayOf(0f, 0.45f, 1f), Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, w, h, glowPaint)

        // Perspective vertical lines
        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            strokeWidth = (w * 0.003f).coerceAtLeast(1.2f)
        }
        val numCols = 14
        for (i in -numCols..numCols) {
            val bottomX = vanishX + i * (w * 0.24f)
            val distFade = (1f - kotlin.math.abs(i) / (numCols + 1f)).coerceIn(0.15f, 1f)
            linePaint.color = withAlpha(primary, (distFade * 155).toInt())
            canvas.drawLine(vanishX, horizonY, bottomX, h, linePaint)
        }

        // Moving horizontal scan depth lines
        val numRows = 16
        val speed = (t * 0.55f) % 1f
        for (r in 0 until numRows) {
            val linear = (r + speed) / numRows
            val depth = linear * linear * linear
            val y = horizonY + depth * (h - horizonY)
            linePaint.color = withAlpha(primary, (35 + depth * 210).toInt())
            linePaint.strokeWidth = (w * (0.002f + depth * 0.004f)).coerceAtLeast(1f)
            canvas.drawLine(0f, y, w, y, linePaint)
        }

        // Crisp razor horizon beam + pulsing energy wave
        val beamPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = secondary
            strokeWidth = (w * 0.006f).coerceAtLeast(2f)
        }
        canvas.drawLine(0f, horizonY, w, horizonY, beamPaint)

        val pulseRadius = w * (0.14f + 0.04f * sin(t * 2.2f))
        val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = withAlpha(primary, 180)
            strokeWidth = (w * 0.005f).coerceAtLeast(2f)
        }
        canvas.drawCircle(vanishX, horizonY - pulseRadius * 0.35f, pulseRadius, ringPaint)
    }

    private fun drawLiveOrbitalHud(
        canvas: Canvas, w: Float, h: Float, primary: Int, secondary: Int, t: Float, xOffset: Float
    ) {
        val cx = w * (0.5f + (xOffset - 0.5f) * 0.1f)
        val cy = h * 0.50f
        val minDim = min(w, h)

        val glow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                cx, cy, minDim * 0.55f,
                intArrayOf(withAlpha(primary, 85), withAlpha(primary, 14), AndroidColor.TRANSPARENT),
                floatArrayOf(0f, 0.5f, 1f), Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(cx, cy, minDim * 0.55f, glow)

        val arcPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
        }

        val rings = listOf(
            Triple(0.16f, 38f, 140f),
            Triple(0.24f, -26f, 210f),
            Triple(0.32f, 19f, 95f),
            Triple(0.40f, -14f, 165f),
            Triple(0.47f, 11f, 70f)
        )
        rings.forEachIndexed { idx, (radiusFrac, speedDeg, sweep) ->
            val r = minDim * radiusFrac
            val rect = RectF(cx - r, cy - r, cx + r, cy + r)
            val start = (t * speedDeg + idx * 55f) % 360f
            arcPaint.strokeWidth = minDim * if (idx % 2 == 0) 0.0085f else 0.0042f
            arcPaint.color = if (idx % 2 == 0) withAlpha(primary, 225) else withAlpha(secondary, 155)
            canvas.drawArc(rect, start, sweep, false, arcPaint)
            canvas.drawArc(rect, start + 180f, sweep * 0.45f, false, arcPaint)
        }

        // Pulsing center core
        val pulse = 0.04f + 0.012f * sin(t * 3.1f)
        val corePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = primary
            style = Paint.Style.FILL
        }
        canvas.drawCircle(cx, cy, minDim * pulse, corePaint)
        corePaint.color = secondary
        canvas.drawCircle(cx, cy, minDim * pulse * 0.45f, corePaint)
    }

    private fun drawLiveDataStream(
        canvas: Canvas, w: Float, h: Float, primary: Int, secondary: Int, t: Float
    ) {
        val cols = 16
        val colW = w / cols
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { strokeCap = Paint.Cap.ROUND }

        for (c in 0 until cols) {
            val seed = (c * 37 + 13) % 19
            val speed = 0.22f + (seed % 7) * 0.065f
            val phase = (t * speed + seed * 0.17f) % 1.4f
            val headY = (phase - 0.2f) * h
            val tailLen = h * (0.16f + (seed % 4) * 0.07f)
            val x = c * colW + colW * 0.5f

            paint.shader = LinearGradient(
                x, headY - tailLen, x, headY,
                intArrayOf(AndroidColor.TRANSPARENT, withAlpha(primary, 130), primary),
                floatArrayOf(0f, 0.72f, 1f), Shader.TileMode.CLAMP
            )
            paint.strokeWidth = colW * 0.24f
            canvas.drawLine(x, headY - tailLen, x, headY, paint)
            paint.shader = null

            // Crisp bright packet head
            paint.color = secondary
            canvas.drawCircle(x, headY, colW * 0.16f, paint)

            // Secondary micro tick bars
            val tickY = ((phase + 0.65f) % 1.3f - 0.15f) * h
            paint.color = withAlpha(primary, 85)
            paint.strokeWidth = colW * 0.12f
            canvas.drawLine(x, tickY - h * 0.05f, x, tickY, paint)
        }
    }

    private fun drawLiveQuantumWave(
        canvas: Canvas, w: Float, h: Float, primary: Int, secondary: Int, t: Float
    ) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
        val waves = 14
        for (i in 0 until waves) {
            val frac = i / (waves - 1f)
            val centerY = h * (0.28f + frac * 0.46f)
            val path = Path()
            val segments = 48
            for (s in 0..segments) {
                val u = s / segments.toFloat()
                val x = u * w
                val amp = h * (0.045f + 0.025f * sin(t * 0.9f + frac * 3f))
                val y = centerY +
                    (sin(u * PI * 3.0 + t * (1.2 + frac * 0.8) + i * 0.45) * amp).toFloat() +
                    (cos(u * PI * 5.0 - t * 0.9f + i * 0.25) * amp * 0.35f).toFloat()
                if (s == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            paint.strokeWidth = (w * (0.0035f + (1f - kotlin.math.abs(frac - 0.5f) * 2f) * 0.0055f)).coerceAtLeast(1.5f)
            paint.shader = LinearGradient(
                0f, centerY, w, centerY,
                withAlpha(primary, 210), withAlpha(secondary, 210), Shader.TileMode.CLAMP
            )
            canvas.drawPath(path, paint)
        }
        paint.shader = null
    }

    private fun drawLiveHexPulse(
        canvas: Canvas,
        w: Float,
        h: Float,
        primary: Int,
        secondary: Int,
        t: Float,
        touchX: Float,
        touchY: Float
    ) {
        val hexR = w * 0.105f
        val hexH = (kotlin.math.sqrt(3.0) * hexR).toFloat()
        val dx = hexR * 1.5f
        val cx = if (touchX >= 0f) touchX else w * 0.5f
        val cy = if (touchY >= 0f) touchY else h * 0.5f
        val rippleRadius = ((t * 0.42f) % 1.2f) * hypot(w, h) * 0.65f

        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = (w * 0.0045f).coerceAtLeast(1.5f)
        }
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }

        var col = -1
        while (col * dx < w + hexR * 2) {
            var row = -1
            while (row * hexH < h + hexH * 2) {
                val x = col * dx
                val y = row * hexH + if (col % 2 == 0) 0f else hexH * 0.5f
                val dist = hypot(x - cx, y - cy)
                val band = (1f - kotlin.math.abs(dist - rippleRadius) / (w * 0.28f)).coerceIn(0f, 1f)
                val path = createHexPath(x, y, hexR * 0.90f)
                if (band > 0.05f) {
                    fillPaint.color = withAlpha(primary, (band * 115).toInt())
                    canvas.drawPath(path, fillPaint)
                    strokePaint.color = withAlpha(primary, (70 + band * 185).toInt())
                } else {
                    strokePaint.color = withAlpha(secondary, 42)
                }
                canvas.drawPath(path, strokePaint)
                row++
            }
            col++
        }
    }

    private fun drawLiveFrostPrism(
        canvas: Canvas, w: Float, h: Float, primary: Int, secondary: Int, t: Float, xOffset: Float
    ) {
        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = (w * 0.0055f).coerceAtLeast(1.8f)
        }
        val parallax = (xOffset - 0.5f) * w * 0.12f
        for (i in 0 until 7) {
            val driftY = ((t * (18f + i * 7f) + i * h * 0.16f) % (h * 1.3f)) - h * 0.15f
            val baseX = w * (0.14f + (i * 0.15f) % 0.78f) + parallax * (if (i % 2 == 0) 1f else -0.7f)
            val size = w * (0.14f + (i % 3) * 0.06f)
            val angle = t * (0.28f + i * 0.06f) * if (i % 2 == 0) 1f else -1f

            val path = Path()
            for (v in 0..3) {
                val a = angle + v * (PI / 2.0)
                val px = baseX + (cos(a) * size).toFloat()
                val py = driftY + (sin(a) * size * 1.25f).toFloat()
                if (v == 0) path.moveTo(px, py) else path.lineTo(px, py)
            }
            path.close()
            fill.color = withAlpha(secondary, 16 + (i % 3) * 10)
            canvas.drawPath(path, fill)
            stroke.color = if (i % 2 == 0) withAlpha(primary, 200) else withAlpha(secondary, 100)
            canvas.drawPath(path, stroke)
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

    private fun withAlpha(color: Int, alpha: Int): Int {
        val clamped = alpha.coerceIn(0, 255)
        return (color and 0x00FFFFFF) or (clamped shl 24)
    }
}
