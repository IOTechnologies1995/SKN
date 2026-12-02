package com.example.engine

import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import com.example.model.LiveWallpaperItem
import com.example.model.LiveWallpaperShader
import com.example.model.WallpaperColorVariant
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

object LiveShaderRenderer {

    fun drawLiveShaderFrame(
        canvas: Canvas,
        width: Float,
        height: Float,
        item: LiveWallpaperItem,
        variant: WallpaperColorVariant = WallpaperColorVariant.ORIGINAL,
        timeSeconds: Float,
        xOffset: Float = 0.5f,
        touchX: Float = -1f,
        touchY: Float = -1f
    ) {
        val palette = ColorVariantFilter.resolveLivePalette(item, variant)
        val primary = palette.primary
        val secondary = palette.secondary
        canvas.drawColor(palette.background)

        when (item.shader) {
            LiveWallpaperShader.CYBER_GRID_HORIZON -> drawLiveCyberGrid(canvas, width, height, primary, secondary, timeSeconds, xOffset)
            LiveWallpaperShader.ORBITAL_HUD_CORE -> drawLiveOrbitalHud(canvas, width, height, primary, secondary, timeSeconds, xOffset)
            LiveWallpaperShader.DATA_STREAM_SL8 -> drawLiveDataStream(canvas, width, height, primary, secondary, timeSeconds)
            LiveWallpaperShader.QUANTUM_WAVEFIELD -> drawLiveQuantumWave(canvas, width, height, primary, secondary, timeSeconds)
            LiveWallpaperShader.HEX_PULSE_LATTICE -> drawLiveHexPulse(canvas, width, height, primary, secondary, timeSeconds, touchX, touchY)
            LiveWallpaperShader.FROST_PRISM_DRIFT -> drawLiveFrostPrism(canvas, width, height, primary, secondary, timeSeconds, xOffset)
            LiveWallpaperShader.CYBER_TUNNEL_WARP -> drawLiveTunnelWarp(canvas, width, height, primary, secondary, timeSeconds, xOffset)
            LiveWallpaperShader.NEURAL_CONSTELLATION -> drawLiveNeuralMesh(canvas, width, height, primary, secondary, timeSeconds)
            LiveWallpaperShader.SONAR_RADAR_SWEEP -> drawLiveRadarSweep(canvas, width, height, primary, secondary, timeSeconds)
            LiveWallpaperShader.AUDIO_SPECTRUM_BARS -> drawLiveSpectrumBars(canvas, width, height, primary, secondary, timeSeconds)
            LiveWallpaperShader.CIRCUIT_PULSE_TRACES -> drawLiveCircuitFlow(canvas, width, height, primary, secondary, timeSeconds)
            LiveWallpaperShader.PARTICLE_VORTEX -> drawLiveParticleVortex(canvas, width, height, primary, secondary, timeSeconds, touchX, touchY)
            LiveWallpaperShader.CHEVRON_VELOCITY -> drawLiveChevronVelocity(canvas, width, height, primary, secondary, timeSeconds)
            LiveWallpaperShader.DIGITAL_AURORA -> drawLiveDigitalAurora(canvas, width, height, primary, secondary, timeSeconds)
            LiveWallpaperShader.MATRIX_GLYPH_CELLS -> drawLiveMatrixCells(canvas, width, height, primary, secondary, timeSeconds)
        }
    }

    private fun drawLiveCyberGrid(canvas: Canvas, w: Float, h: Float, primary: Int, secondary: Int, t: Float, xOffset: Float) {
        val horizonY = h * 0.48f
        val vanishX = w * (0.5f + (xOffset - 0.5f) * 0.16f)
        val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(vanishX, horizonY, w * 0.85f, intArrayOf(withAlpha(primary, 95), withAlpha(primary, 20), AndroidColor.TRANSPARENT), floatArrayOf(0f, 0.45f, 1f), Shader.TileMode.CLAMP)
        }
        canvas.drawRect(0f, 0f, w, h, glowPaint)

        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { strokeWidth = (w * 0.003f).coerceAtLeast(1.2f) }
        val numCols = 14
        for (i in -numCols..numCols) {
            val distFade = (1f - abs(i) / (numCols + 1f)).coerceIn(0.15f, 1f)
            linePaint.color = withAlpha(primary, (distFade * 155).toInt())
            canvas.drawLine(vanishX, horizonY, vanishX + i * (w * 0.24f), h, linePaint)
        }
        val numRows = 16; val speed = (t * 0.55f) % 1f
        for (r in 0 until numRows) {
            val linear = (r + speed) / numRows; val depth = linear * linear * linear
            val y = horizonY + depth * (h - horizonY)
            linePaint.color = withAlpha(primary, (35 + depth * 210).toInt())
            linePaint.strokeWidth = (w * (0.002f + depth * 0.004f)).coerceAtLeast(1f)
            canvas.drawLine(0f, y, w, y, linePaint)
        }
        canvas.drawLine(0f, horizonY, w, horizonY, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = secondary; strokeWidth = (w * 0.006f).coerceAtLeast(2f) })
        val pulseR = w * (0.14f + 0.04f * sin(t * 2.2f))
        canvas.drawCircle(vanishX, horizonY - pulseR * 0.35f, pulseR, Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; color = withAlpha(primary, 180); strokeWidth = (w * 0.005f).coerceAtLeast(2f) })
    }

    private fun drawLiveOrbitalHud(canvas: Canvas, w: Float, h: Float, primary: Int, secondary: Int, t: Float, xOffset: Float) {
        val cx = w * (0.5f + (xOffset - 0.5f) * 0.1f); val cy = h * 0.50f; val minDim = min(w, h)
        canvas.drawCircle(cx, cy, minDim * 0.55f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(cx, cy, minDim * 0.55f, intArrayOf(withAlpha(primary, 85), withAlpha(primary, 14), AndroidColor.TRANSPARENT), floatArrayOf(0f, 0.5f, 1f), Shader.TileMode.CLAMP)
        })
        val arcPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND }
        listOf(Triple(0.16f, 38f, 140f), Triple(0.24f, -26f, 210f), Triple(0.32f, 19f, 95f), Triple(0.40f, -14f, 165f), Triple(0.47f, 11f, 70f)).forEachIndexed { idx, (rf, spd, swp) ->
            val r = minDim * rf; val rect = RectF(cx - r, cy - r, cx + r, cy + r)
            val start = (t * spd + idx * 55f) % 360f
            arcPaint.strokeWidth = minDim * if (idx % 2 == 0) 0.0085f else 0.0042f
            arcPaint.color = if (idx % 2 == 0) withAlpha(primary, 225) else withAlpha(secondary, 155)
            canvas.drawArc(rect, start, swp, false, arcPaint)
            canvas.drawArc(rect, start + 180f, swp * 0.45f, false, arcPaint)
        }
        val pulse = 0.04f + 0.012f * sin(t * 3.1f)
        canvas.drawCircle(cx, cy, minDim * pulse, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = primary })
        canvas.drawCircle(cx, cy, minDim * pulse * 0.45f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = secondary })
    }

    private fun drawLiveDataStream(canvas: Canvas, w: Float, h: Float, primary: Int, secondary: Int, t: Float) {
        val cols = 16; val colW = w / cols; val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { strokeCap = Paint.Cap.ROUND }
        for (c in 0 until cols) {
            val seed = (c * 37 + 13) % 19; val speed = 0.22f + (seed % 7) * 0.065f
            val phase = (t * speed + seed * 0.17f) % 1.4f; val headY = (phase - 0.2f) * h
            val tailLen = h * (0.16f + (seed % 4) * 0.07f); val x = c * colW + colW * 0.5f
            paint.shader = LinearGradient(x, headY - tailLen, x, headY, intArrayOf(AndroidColor.TRANSPARENT, withAlpha(primary, 130), primary), floatArrayOf(0f, 0.72f, 1f), Shader.TileMode.CLAMP)
            paint.strokeWidth = colW * 0.24f; canvas.drawLine(x, headY - tailLen, x, headY, paint)
            paint.shader = null; paint.color = secondary; canvas.drawCircle(x, headY, colW * 0.16f, paint)
        }
    }

    private fun drawLiveQuantumWave(canvas: Canvas, w: Float, h: Float, primary: Int, secondary: Int, t: Float) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
        for (i in 0 until 14) {
            val frac = i / 13f; val centerY = h * (0.28f + frac * 0.46f); val path = Path()
            for (s in 0..48) {
                val u = s / 48f; val x = u * w
                val amp = h * (0.045f + 0.025f * sin(t * 0.9f + frac * 3f))
                val y = centerY + (sin(u * PI * 3.0 + t * (1.2 + frac * 0.8) + i * 0.45) * amp).toFloat() + (cos(u * PI * 5.0 - t * 0.9f + i * 0.25) * amp * 0.35f).toFloat()
                if (s == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            paint.strokeWidth = (w * (0.0035f + (1f - abs(frac - 0.5f) * 2f) * 0.0055f)).coerceAtLeast(1.5f)
            paint.shader = LinearGradient(0f, centerY, w, centerY, withAlpha(primary, 210), withAlpha(secondary, 210), Shader.TileMode.CLAMP)
            canvas.drawPath(path, paint)
        }
    }

    private fun drawLiveHexPulse(canvas: Canvas, w: Float, h: Float, primary: Int, secondary: Int, t: Float, touchX: Float, touchY: Float) {
        val hexR = w * 0.105f; val hexH = (sqrt(3.0) * hexR).toFloat(); val dx = hexR * 1.5f
        val cx = if (touchX >= 0f) touchX else w * 0.5f; val cy = if (touchY >= 0f) touchY else h * 0.5f
        val rippleRadius = ((t * 0.42f) % 1.2f) * hypot(w, h) * 0.65f
        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = (w * 0.0045f).coerceAtLeast(1.5f) }
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        var col = -1
        while (col * dx < w + hexR * 2) {
            var row = -1
            while (row * hexH < h + hexH * 2) {
                val x = col * dx; val y = row * hexH + if (col % 2 == 0) 0f else hexH * 0.5f
                val band = (1f - abs(hypot(x - cx, y - cy) - rippleRadius) / (w * 0.28f)).coerceIn(0f, 1f)
                val path = createHexPath(x, y, hexR * 0.90f)
                if (band > 0.05f) {
                    fillPaint.color = withAlpha(primary, (band * 115).toInt()); canvas.drawPath(path, fillPaint)
                    strokePaint.color = withAlpha(primary, (70 + band * 185).toInt())
                } else {
                    strokePaint.color = withAlpha(secondary, 42)
                }
                canvas.drawPath(path, strokePaint); row++
            }
            col++
        }
    }

    private fun drawLiveFrostPrism(canvas: Canvas, w: Float, h: Float, primary: Int, secondary: Int, t: Float, xOffset: Float) {
        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = (w * 0.0055f).coerceAtLeast(1.8f) }
        val parallax = (xOffset - 0.5f) * w * 0.12f
        for (i in 0 until 7) {
            val driftY = ((t * (18f + i * 7f) + i * h * 0.16f) % (h * 1.3f)) - h * 0.15f
            val baseX = w * (0.14f + (i * 0.15f) % 0.78f) + parallax * (if (i % 2 == 0) 1f else -0.7f)
            val size = w * (0.14f + (i % 3) * 0.06f); val angle = t * (0.28f + i * 0.06f) * if (i % 2 == 0) 1f else -1f
            val path = Path()
            for (v in 0..3) {
                val a = angle + v * (PI / 2.0)
                val px = baseX + (cos(a) * size).toFloat(); val py = driftY + (sin(a) * size * 1.25f).toFloat()
                if (v == 0) path.moveTo(px, py) else path.lineTo(px, py)
            }
            path.close()
            fill.color = withAlpha(secondary, 18 + (i % 3) * 10); canvas.drawPath(path, fill)
            stroke.color = if (i % 2 == 0) withAlpha(primary, 200) else withAlpha(secondary, 100); canvas.drawPath(path, stroke)
        }
    }

    private fun drawLiveTunnelWarp(canvas: Canvas, w: Float, h: Float, primary: Int, secondary: Int, t: Float, xOffset: Float) {
        val cx = w * (0.5f + (xOffset - 0.5f) * 0.14f); val cy = h * 0.50f
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
        val count = 12
        for (i in 0 until count) {
            val prog = ((i.toFloat() / count) + (t * 0.35f)) % 1f
            val depth = prog * prog * prog
            val rx = w * 0.62f * depth; val ry = h * 0.52f * depth
            stroke.color = if (i % 2 == 0) withAlpha(primary, (depth * 245).toInt()) else withAlpha(secondary, (depth * 170).toInt())
            stroke.strokeWidth = (w * (0.002f + depth * 0.008f)).coerceAtLeast(1.2f)
            canvas.save()
            canvas.rotate(prog * 22f, cx, cy)
            canvas.drawRoundRect(RectF(cx - rx, cy - ry, cx + rx, cy + ry), rx * 0.18f, rx * 0.18f, stroke)
            canvas.restore()
        }
    }

    private fun drawLiveNeuralMesh(canvas: Canvas, w: Float, h: Float, primary: Int, secondary: Int, t: Float) {
        val count = 18
        val xs = FloatArray(count); val ys = FloatArray(count)
        for (i in 0 until count) {
            val seed = i * 1.37f
            xs[i] = w * (0.1f + 0.8f * (0.5f + 0.45f * sin(t * (0.35f + (i % 5) * 0.09f) + seed)))
            ys[i] = h * (0.12f + 0.76f * (0.5f + 0.45f * cos(t * (0.28f + (i % 4) * 0.11f) + seed * 1.4f)))
        }
        val linkDist = w * 0.36f
        val line = Paint(Paint.ANTI_ALIAS_FLAG).apply { strokeWidth = (w * 0.003f).coerceAtLeast(1.2f) }
        for (i in 0 until count) {
            for (j in i + 1 until count) {
                val d = hypot(xs[i] - xs[j], ys[i] - ys[j])
                if (d < linkDist) {
                    val alpha = ((1f - d / linkDist) * 180).toInt()
                    line.color = withAlpha(primary, alpha)
                    canvas.drawLine(xs[i], ys[i], xs[j], ys[j], line)
                }
            }
        }
        val dot = Paint(Paint.ANTI_ALIAS_FLAG)
        for (i in 0 until count) {
            dot.color = if (i % 3 == 0) secondary else primary
            canvas.drawCircle(xs[i], ys[i], (w * 0.011f).coerceAtLeast(3f), dot)
        }
    }

    private fun drawLiveRadarSweep(canvas: Canvas, w: Float, h: Float, primary: Int, secondary: Int, t: Float) {
        val cx = w * 0.5f; val cy = h * 0.50f; val maxR = min(w, h) * 0.46f
        val ring = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = (w * 0.0035f).coerceAtLeast(1.2f) }
        for (i in 1..5) {
            ring.color = withAlpha(if (i == 5) primary else secondary, 40 + i * 24)
            canvas.drawCircle(cx, cy, maxR * (i / 5f), ring)
        }
        val angleDeg = (t * 64f) % 360f
        val sweep = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = withAlpha(primary, 85) }
        canvas.drawArc(RectF(cx - maxR, cy - maxR, cx + maxR, cy + maxR), angleDeg - 48f, 48f, true, sweep)
        val rad = Math.toRadians(angleDeg.toDouble())
        canvas.drawLine(cx, cy, cx + (cos(rad) * maxR).toFloat(), cy + (sin(rad) * maxR).toFloat(), Paint(Paint.ANTI_ALIAS_FLAG).apply { color = primary; strokeWidth = (w * 0.006f).coerceAtLeast(2f) })
        // Echo blips
        val blipPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        listOf(0.45f to 42f, 0.72f to 168f, 0.60f to 275f, 0.30f to 320f).forEach { (rf, deg) ->
            val diff = ((angleDeg - deg) + 360f) % 360f
            val glow = (1f - diff / 180f).coerceIn(0f, 1f)
            if (glow > 0.05f) {
                val br = Math.toRadians(deg.toDouble())
                blipPaint.color = withAlpha(primary, (glow * 255).toInt())
                canvas.drawCircle(cx + (cos(br) * maxR * rf).toFloat(), cy + (sin(br) * maxR * rf).toFloat(), w * 0.015f, blipPaint)
            }
        }
    }

    private fun drawLiveSpectrumBars(canvas: Canvas, w: Float, h: Float, primary: Int, secondary: Int, t: Float) {
        val bars = 18; val gap = w * 0.014f; val barW = (w - gap * (bars + 1)) / bars
        val midY = h * 0.54f
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        for (i in 0 until bars) {
            val amp = (0.14f + 0.34f * abs(sin(t * 2.6f + i * 0.45f)) + 0.16f * abs(cos(t * 4.1f - i * 0.7f))) * h * 0.42f
            val left = gap + i * (barW + gap)
            paint.shader = LinearGradient(left, midY - amp, left, midY + amp, secondary, primary, Shader.TileMode.CLAMP)
            canvas.drawRoundRect(RectF(left, midY - amp, left + barW, midY + amp), barW * 0.4f, barW * 0.4f, paint)
        }
    }

    private fun drawLiveCircuitFlow(canvas: Canvas, w: Float, h: Float, primary: Int, secondary: Int, t: Float) {
        val line = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = (w * 0.004f).coerceAtLeast(1.5f); color = withAlpha(secondary, 55) }
        val pulse = Paint(Paint.ANTI_ALIAS_FLAG)
        val lanes = 9
        for (i in 0 until lanes) {
            val x = w * (0.10f + i * 0.10f)
            val bendY = h * (0.30f + (i % 3) * 0.18f)
            val x2 = x + (if (i % 2 == 0) w * 0.08f else -w * 0.08f)
            val path = Path().apply { moveTo(x, 0f); lineTo(x, bendY); lineTo(x2, bendY + w * 0.08f); lineTo(x2, h) }
            canvas.drawPath(path, line)
            val prog = (t * (0.35f + (i % 4) * 0.12f) + i * 0.21f) % 1f
            val py = prog * h
            val px = if (py < bendY) x else if (py > bendY + w * 0.08f) x2 else x + (x2 - x) * ((py - bendY) / (w * 0.08f))
            pulse.color = primary
            canvas.drawCircle(px, py, (w * 0.015f).coerceAtLeast(4f), pulse)
            pulse.color = secondary
            canvas.drawCircle(px, py, (w * 0.007f).coerceAtLeast(2f), pulse)
        }
    }

    private fun drawLiveParticleVortex(canvas: Canvas, w: Float, h: Float, primary: Int, secondary: Int, t: Float, touchX: Float, touchY: Float) {
        val cx = if (touchX >= 0f) touchX else w * 0.5f
        val cy = if (touchY >= 0f) touchY else h * 0.50f
        val maxR = min(w, h) * 0.48f
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        for (i in 0 until 44) {
            val arm = (i % 4) * (PI / 2.0)
            val prog = ((i / 44f) + t * 0.18f) % 1f
            val angle = arm + prog * PI * 3.5 + t * 0.7
            val r = prog * maxR
            val px = cx + (cos(angle) * r).toFloat()
            val py = cy + (sin(angle) * r).toFloat()
            paint.color = if (i % 2 == 0) withAlpha(primary, ((1f - prog * 0.6f) * 235).toInt()) else withAlpha(secondary, ((1f - prog * 0.6f) * 200).toInt())
            canvas.drawCircle(px, py, (w * (0.006f + (1f - prog) * 0.010f)).coerceAtLeast(2f), paint)
        }
    }

    private fun drawLiveChevronVelocity(canvas: Canvas, w: Float, h: Float, primary: Int, secondary: Int, t: Float) {
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeJoin = Paint.Join.MITER }
        val count = 11
        val shift = (t * 0.65f) % 1f
        for (i in 0 until count) {
            val frac = ((i + shift) / count)
            val y = h * (0.12f + frac * 0.86f)
            val alpha = (sin(frac * PI) * 245).toInt().coerceIn(0, 255)
            val path = Path().apply {
                moveTo(w * 0.06f, y + w * 0.16f)
                lineTo(w * 0.5f, y)
                lineTo(w * 0.94f, y + w * 0.16f)
            }
            stroke.color = if (i % 3 == 0) withAlpha(secondary, alpha) else withAlpha(primary, alpha)
            stroke.strokeWidth = (w * (0.004f + frac * 0.007f)).coerceAtLeast(1.8f)
            canvas.drawPath(path, stroke)
        }
    }

    private fun drawLiveDigitalAurora(canvas: Canvas, w: Float, h: Float, primary: Int, secondary: Int, t: Float) {
        val bands = 12
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        for (i in 0 until bands) {
            val x = w * (i.toFloat() / (bands - 1))
            val sway = sin(t * 0.9f + i * 0.7f) * w * 0.08f
            val topY = h * (0.16f + 0.10f * sin(t * 0.7f + i))
            val botY = h * (0.74f + 0.10f * cos(t * 0.6f - i))
            val bw = w * 0.16f
            paint.shader = LinearGradient(x + sway, topY, x + sway, botY,
                intArrayOf(AndroidColor.TRANSPARENT, withAlpha(if (i % 2 == 0) primary else secondary, 75), AndroidColor.TRANSPARENT),
                floatArrayOf(0f, 0.45f, 1f), Shader.TileMode.CLAMP)
            canvas.drawRect(x + sway - bw * 0.5f, topY, x + sway + bw * 0.5f, botY, paint)
        }
    }

    private fun drawLiveMatrixCells(canvas: Canvas, w: Float, h: Float, primary: Int, secondary: Int, t: Float) {
        val cols = 8; val cell = w / cols; val rows = (h / cell).toInt() + 1
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        for (c in 0 until cols) {
            for (r in 0 until rows) {
                val wave = sin(t * 2.1f + c * 0.7f + r * 0.5f) * cos(t * 1.3f - c * 0.4f + r * 0.8f)
                if (wave > 0.25f) {
                    val intensity = ((wave - 0.25f) / 0.75f).coerceIn(0f, 1f)
                    val rect = RectF(c * cell + cell * 0.14f, r * cell + cell * 0.14f, (c + 1) * cell - cell * 0.14f, (r + 1) * cell - cell * 0.14f)
                    paint.style = if (intensity > 0.65f) Paint.Style.FILL else Paint.Style.STROKE
                    paint.strokeWidth = (w * 0.004f).coerceAtLeast(1.2f)
                    paint.color = withAlpha(if (intensity > 0.82f) secondary else primary, (intensity * 210).toInt())
                    canvas.drawRoundRect(rect, cell * 0.16f, cell * 0.16f, paint)
                }
            }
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
