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
import kotlin.math.min
import kotlin.math.sin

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
        val bg = palette.background
        canvas.drawColor(bg)

        when (item.shader) {
            LiveWallpaperShader.DIGITAL_AURORA -> drawLiveDigitalAurora(canvas, width, height, primary, secondary, timeSeconds)
            LiveWallpaperShader.LIQUID_MERCURY_BLOB -> drawLiveMercuryBlob(canvas, width, height, primary, secondary, bg, timeSeconds, touchX, touchY)
            LiveWallpaperShader.HYPER_STARFIELD -> drawLiveHyperStarfield(canvas, width, height, primary, secondary, timeSeconds, xOffset)
            LiveWallpaperShader.BIOLUM_JELLY_TENDRILS -> drawLiveBiolumTendrils(canvas, width, height, primary, secondary, timeSeconds)
            LiveWallpaperShader.GRAVITY_ORBIT_SWARM -> drawLiveGravitySwarm(canvas, width, height, primary, secondary, timeSeconds, touchX, touchY)
            LiveWallpaperShader.KALEIDO_PRISM_SPIN -> drawLiveKaleidoPrism(canvas, width, height, primary, secondary, timeSeconds)
            LiveWallpaperShader.CYBER_RAIN_RIPPLES -> drawLiveRainRipples(canvas, width, height, primary, secondary, timeSeconds, touchX, touchY)
            LiveWallpaperShader.DNA_DOUBLE_HELIX -> drawLiveDnaHelix(canvas, width, height, primary, secondary, timeSeconds, xOffset)
            LiveWallpaperShader.PLASMA_ELECTRIC_ARCS -> drawLivePlasmaArcs(canvas, width, height, primary, secondary, timeSeconds)
            LiveWallpaperShader.SOLAR_CORONA_ECLIPSE -> drawLiveSolarCorona(canvas, width, height, primary, secondary, bg, timeSeconds)
            LiveWallpaperShader.HOLO_TOPO_TERRAIN -> drawLiveHoloTerrain(canvas, width, height, primary, secondary, timeSeconds, xOffset)
            LiveWallpaperShader.PENDULUM_WAVE_SYNC -> drawLivePendulumWave(canvas, width, height, primary, secondary, timeSeconds)
            LiveWallpaperShader.FIREFLY_NEURAL_DRIFT -> drawLiveFireflyDrift(canvas, width, height, primary, secondary, timeSeconds)
            LiveWallpaperShader.KINETIC_RING_PORTAL -> drawLiveKineticPortal(canvas, width, height, primary, secondary, timeSeconds, xOffset)
            LiveWallpaperShader.FROST_CRYSTAL_SNOW -> drawLiveFrostCrystalSnow(canvas, width, height, primary, secondary, timeSeconds, xOffset)
        }
    }

    // Preserved user favorite: "Cyber Aurora Ribbon"
    private fun drawLiveDigitalAurora(canvas: Canvas, w: Float, h: Float, primary: Int, secondary: Int, t: Float) {
        val bands = 12
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        for (i in 0 until bands) {
            val x = w * (i.toFloat() / (bands - 1))
            val sway = sin(t * 0.9f + i * 0.7f) * w * 0.08f
            val topY = h * (0.16f + 0.10f * sin(t * 0.7f + i))
            val botY = h * (0.74f + 0.10f * cos(t * 0.6f - i))
            val bw = w * 0.16f
            paint.shader = LinearGradient(
                x + sway, topY, x + sway, botY,
                intArrayOf(AndroidColor.TRANSPARENT, withAlpha(if (i % 2 == 0) primary else secondary, 75), AndroidColor.TRANSPARENT),
                floatArrayOf(0f, 0.45f, 1f), Shader.TileMode.CLAMP
            )
            canvas.drawRect(x + sway - bw * 0.5f, topY, x + sway + bw * 0.5f, botY, paint)
        }
    }

    private fun drawLiveMercuryBlob(canvas: Canvas, w: Float, h: Float, primary: Int, secondary: Int, bg: Int, t: Float, touchX: Float, touchY: Float) {
        val cx = if (touchX >= 0f) w * 0.35f + touchX * 0.3f else w * 0.5f
        val cy = if (touchY >= 0f) h * 0.35f + touchY * 0.3f else h * 0.50f
        val baseR = min(w, h) * 0.27f

        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        val rim = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }

        for (layer in 2 downTo 0) {
            val path = Path()
            val scale = 1.0f + layer * 0.16f
            for (s in 0..72) {
                val theta = (s / 72.0) * 2.0 * PI
                val deform = 1.0 +
                    0.15 * sin(theta * 3.0 + t * (1.3 + layer * 0.25)) +
                    0.10 * cos(theta * 5.0 - t * 1.1 + layer) +
                    0.06 * sin(theta * 7.0 + t * 1.9)
                val r = baseR * scale * deform.toFloat()
                val px = cx + (cos(theta) * r).toFloat()
                val py = cy + (sin(theta) * r * 1.15f).toFloat()
                if (s == 0) path.moveTo(px, py) else path.lineTo(px, py)
            }
            path.close()
            if (layer == 0) {
                fill.shader = RadialGradient(cx - baseR * 0.3f, cy - baseR * 0.35f, baseR * 1.3f,
                    intArrayOf(secondary, withAlpha(primary, 195), bg), floatArrayOf(0f, 0.52f, 1f), Shader.TileMode.CLAMP)
                canvas.drawPath(path, fill)
                fill.shader = null
            } else {
                rim.color = withAlpha(if (layer == 1) primary else secondary, 180 - layer * 50)
                rim.strokeWidth = (w * (0.006f - layer * 0.0015f)).coerceAtLeast(1.5f)
                canvas.drawPath(path, rim)
            }
        }
    }

    private fun drawLiveHyperStarfield(canvas: Canvas, w: Float, h: Float, primary: Int, secondary: Int, t: Float, xOffset: Float) {
        val cx = w * (0.5f + (xOffset - 0.5f) * 0.18f)
        val cy = h * 0.48f
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { strokeCap = Paint.Cap.ROUND }
        val count = 64
        for (i in 0 until count) {
            val angle = ((i * 137.508) % 360.0) * PI / 180.0
            val speed = 0.28f + (i % 5) * 0.09f
            val z = ((t * speed + i * 0.137f) % 1f)
            val depth = z * z * z
            val r1 = depth * min(w, h) * 0.72f
            val r2 = (depth + 0.06f * z) * min(w, h) * 0.85f
            val x1 = cx + (cos(angle) * r1).toFloat(); val y1 = cy + (sin(angle) * r1 * 1.35f).toFloat()
            val x2 = cx + (cos(angle) * r2).toFloat(); val y2 = cy + (sin(angle) * r2 * 1.35f).toFloat()
            val alpha = (depth * 250).toInt().coerceIn(20, 255)
            paint.color = withAlpha(if (i % 3 == 0) primary else secondary, alpha)
            paint.strokeWidth = (w * (0.002f + depth * 0.007f)).coerceAtLeast(1.2f)
            canvas.drawLine(x1, y1, x2, y2, paint)
        }
    }

    private fun drawLiveBiolumTendrils(canvas: Canvas, w: Float, h: Float, primary: Int, secondary: Int, t: Float) {
        val glow = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND }
        val dot = Paint(Paint.ANTI_ALIAS_FLAG)
        val strands = 11
        for (i in 0 until strands) {
            val baseX = w * (0.10f + (i / (strands - 1f)) * 0.80f)
            val path = Path()
            var headX = baseX
            val headY = h * (0.24f + 0.09f * sin(t * 0.9f + i * 0.8f))
            for (s in 0..36) {
                val u = s / 36f
                val y = headY + u * (h * 0.68f)
                val sway = sin(u * 6.5 - t * 2.1 + i * 0.9) * w * (0.03f + u * 0.06f)
                val x = baseX + sway.toFloat()
                if (s == 0) {
                    headX = x; path.moveTo(x, y)
                } else {
                    path.lineTo(x, y)
                }
            }
            val color = if (i % 2 == 0) primary else secondary
            glow.shader = LinearGradient(baseX, headY, baseX, h * 0.92f, withAlpha(color, 210), AndroidColor.TRANSPARENT, Shader.TileMode.CLAMP)
            glow.strokeWidth = (w * (0.004f + (i % 3) * 0.003f)).coerceAtLeast(1.6f)
            canvas.drawPath(path, glow)
            dot.color = withAlpha(color, 235)
            canvas.drawCircle(headX, headY, (w * 0.013f).coerceAtLeast(3.5f), dot)
        }
    }

    private fun drawLiveGravitySwarm(canvas: Canvas, w: Float, h: Float, primary: Int, secondary: Int, t: Float, touchX: Float, touchY: Float) {
        val cx = if (touchX >= 0f) touchX else w * 0.5f
        val cy = if (touchY >= 0f) touchY else h * 0.50f
        val minDim = min(w, h)
        canvas.drawCircle(cx, cy, minDim * 0.22f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(cx, cy, minDim * 0.22f, intArrayOf(withAlpha(primary, 130), AndroidColor.TRANSPARENT), floatArrayOf(0f, 1f), Shader.TileMode.CLAMP)
        })
        val trail = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND }
        val node = Paint(Paint.ANTI_ALIAS_FLAG)
        for (i in 0 until 20) {
            val rx = minDim * (0.14f + (i % 5) * 0.075f)
            val ry = rx * (0.45f + (i % 3) * 0.22f)
            val tilt = (i * 23f) % 180f
            val speed = (0.7f + (i % 4) * 0.35f) * if (i % 2 == 0) 1f else -1f
            val a = t * speed + i * 1.1f
            canvas.save()
            canvas.rotate(tilt, cx, cy)
            trail.color = withAlpha(if (i % 2 == 0) primary else secondary, 75)
            trail.strokeWidth = (w * 0.003f).coerceAtLeast(1.2f)
            canvas.drawArc(RectF(cx - rx, cy - ry, cx + rx, cy + ry), Math.toDegrees(a.toDouble()).toFloat() - 55f, 55f, false, trail)
            val px = cx + cos(a) * rx; val py = cy + sin(a) * ry
            node.color = if (i % 3 == 0) secondary else primary
            canvas.drawCircle(px, py, (w * 0.011f).coerceAtLeast(3f), node)
            canvas.restore()
        }
        node.color = secondary; canvas.drawCircle(cx, cy, minDim * 0.024f, node)
    }

    private fun drawLiveKaleidoPrism(canvas: Canvas, w: Float, h: Float, primary: Int, secondary: Int, t: Float) {
        val cx = w * 0.5f; val cy = h * 0.50f; val maxR = min(w, h) * 0.44f
        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = (w * 0.0045f).coerceAtLeast(1.5f) }
        val sym = 8
        for (ring in 1..3) {
            val r = maxR * (0.35f + ring * 0.22f) * (0.92f + 0.08f * sin(t * 1.4f + ring))
            val rot = t * (0.35f * if (ring % 2 == 0) -1f else 1f)
            for (i in 0 until sym) {
                val a1 = rot + (i.toDouble() / sym) * 2.0 * PI
                val a2 = rot + ((i + 0.5) / sym) * 2.0 * PI
                val a3 = rot + ((i + 1.0) / sym) * 2.0 * PI
                val path = Path().apply {
                    moveTo(cx + (cos(a1) * r * 0.48).toFloat(), cy + (sin(a1) * r * 0.48).toFloat())
                    lineTo(cx + (cos(a2) * r).toFloat(), cy + (sin(a2) * r).toFloat())
                    lineTo(cx + (cos(a3) * r * 0.48).toFloat(), cy + (sin(a3) * r * 0.48).toFloat())
                    close()
                }
                fill.color = withAlpha(if ((i + ring) % 2 == 0) primary else secondary, 34)
                canvas.drawPath(path, fill)
                stroke.color = withAlpha(if (ring == 2) primary else secondary, 175)
                canvas.drawPath(path, stroke)
            }
        }
    }

    private fun drawLiveRainRipples(canvas: Canvas, w: Float, h: Float, primary: Int, secondary: Int, t: Float, touchX: Float, touchY: Float) {
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
        val drops = 9
        for (i in 0 until drops) {
            val period = 2.2f + (i % 4) * 0.45f
            val cycle = ((t + i * 0.67f) % period) / period
            val step = ((t + i * 0.67f) / period).toInt()
            val rx = if (i == 0 && touchX >= 0f) touchX else w * (0.12f + (((step * 37 + i * 53) % 76) / 100f))
            val ry = if (i == 0 && touchY >= 0f) touchY else h * (0.14f + (((step * 29 + i * 41) % 72) / 100f))
            val maxR = w * (0.20f + (i % 3) * 0.08f)
            for (k in 0..2) {
                val p = (cycle - k * 0.14f).coerceIn(0f, 1f)
                if (p > 0.01f && p < 0.99f) {
                    val alpha = ((1f - p) * (1f - p) * 235).toInt()
                    stroke.color = withAlpha(if (k == 0) primary else secondary, alpha)
                    stroke.strokeWidth = (w * (0.006f * (1f - p * 0.5f))).coerceAtLeast(1.2f)
                    canvas.drawCircle(rx, ry, p * maxR, stroke)
                }
            }
        }
    }

    private fun drawLiveDnaHelix(canvas: Canvas, w: Float, h: Float, primary: Int, secondary: Int, t: Float, xOffset: Float) {
        val cx = w * (0.5f + (xOffset - 0.5f) * 0.12f)
        val amp = w * 0.28f
        val rung = Paint(Paint.ANTI_ALIAS_FLAG).apply { strokeWidth = (w * 0.0045f).coerceAtLeast(1.5f) }
        val node = Paint(Paint.ANTI_ALIAS_FLAG)
        val steps = 22
        for (i in 0 until steps) {
            val frac = i / (steps - 1f)
            val y = h * (0.14f + frac * 0.72f)
            val phase = frac * 7.5f - t * 2.1f
            val x1 = cx + sin(phase) * amp
            val x2 = cx - sin(phase) * amp
            val z1 = (cos(phase) + 1f) * 0.5f
            val z2 = (cos(phase + PI.toFloat()) + 1f) * 0.5f
            rung.shader = LinearGradient(x1, y, x2, y, withAlpha(primary, 160), withAlpha(secondary, 160), Shader.TileMode.CLAMP)
            canvas.drawLine(x1, y, x2, y, rung)
            node.color = withAlpha(primary, (100 + z1 * 155).toInt())
            canvas.drawCircle(x1, y, w * (0.010f + z1 * 0.012f), node)
            node.color = withAlpha(secondary, (100 + z2 * 155).toInt())
            canvas.drawCircle(x2, y, w * (0.010f + z2 * 0.012f), node)
        }
    }

    private fun drawLivePlasmaArcs(canvas: Canvas, w: Float, h: Float, primary: Int, secondary: Int, t: Float) {
        val glow = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = (w * 0.022f).coerceAtLeast(5f); strokeCap = Paint.Cap.ROUND }
        val core = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = (w * 0.0055f).coerceAtLeast(1.8f); strokeCap = Paint.Cap.ROUND }
        val arcs = 5
        for (a in 0 until arcs) {
            val yFrac = ((t * (0.22f + a * 0.04f) + a * 0.21f) % 1f)
            val yBase = h * (0.86f - yFrac * 0.72f)
            val path = Path()
            val segs = 18
            for (s in 0..segs) {
                val u = s / segs.toFloat()
                val x = w * (0.12f + u * 0.76f)
                val envelope = sin(u * PI).toFloat()
                val jitter = (sin(u * 24.0 + t * 14.0 + a * 3.1) * 0.6 + cos(u * 41.0 - t * 19.0 + a) * 0.4).toFloat() * h * 0.055f * envelope
                val y = yBase + jitter
                if (s == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            val fade = sin(yFrac * PI).toFloat().coerceIn(0.1f, 1f)
            glow.color = withAlpha(primary, (fade * 125).toInt())
            canvas.drawPath(path, glow)
            core.color = withAlpha(secondary, (fade * 245).toInt())
            canvas.drawPath(path, core)
        }
        val rail = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = withAlpha(primary, 90); strokeWidth = (w * 0.005f).coerceAtLeast(1.5f) }
        canvas.drawLine(w * 0.12f, h * 0.14f, w * 0.12f, h * 0.86f, rail)
        canvas.drawLine(w * 0.88f, h * 0.14f, w * 0.88f, h * 0.86f, rail)
    }

    private fun drawLiveSolarCorona(canvas: Canvas, w: Float, h: Float, primary: Int, secondary: Int, bg: Int, t: Float) {
        val cx = w * 0.5f; val cy = h * 0.48f; val r = min(w, h) * 0.25f
        canvas.drawCircle(cx, cy, r * 2.15f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(cx, cy, r * 2.15f,
                intArrayOf(withAlpha(primary, 200), withAlpha(primary, 55), AndroidColor.TRANSPARENT),
                floatArrayOf(0.45f, 0.70f, 1f), Shader.TileMode.CLAMP)
        })
        val ray = Paint(Paint.ANTI_ALIAS_FLAG).apply { strokeCap = Paint.Cap.ROUND }
        for (i in 0 until 40) {
            val a = (i / 40.0) * 2.0 * PI + t * 0.25
            val flare = 1.18f + 0.45f * abs(sin(a * 4.0 - t * 1.4)).toFloat()
            ray.color = withAlpha(if (i % 3 == 0) secondary else primary, 155)
            ray.strokeWidth = (w * 0.006f).coerceAtLeast(1.8f)
            canvas.drawLine(cx + (cos(a) * r).toFloat(), cy + (sin(a) * r).toFloat(), cx + (cos(a) * r * flare).toFloat(), cy + (sin(a) * r * flare).toFloat(), ray)
        }
        canvas.drawCircle(cx, cy, r, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = bg })
        canvas.drawCircle(cx, cy, r, Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; color = secondary; strokeWidth = (w * 0.0065f).coerceAtLeast(2f) })
    }

    private fun drawLiveHoloTerrain(canvas: Canvas, w: Float, h: Float, primary: Int, secondary: Int, t: Float, xOffset: Float) {
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
        val shift = (xOffset - 0.5f) * 1.8f
        val rows = 15
        for (r in 0 until rows) {
            val frac = r / (rows - 1f)
            val yBase = h * (0.28f + frac * frac * 0.62f)
            val path = Path()
            for (s in 0..32) {
                val u = s / 32f
                val x = u * w
                val ridge = sin(u * 6.5 + shift + r * 0.4 - t * 1.2) * cos(u * 3.8 - r * 0.5 + t * 0.8)
                val y = yBase - (ridge * h * (0.04f + frac * 0.045f)).toFloat()
                if (s == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            stroke.color = withAlpha(if (r % 3 == 0) secondary else primary, (55 + frac * 195).toInt())
            stroke.strokeWidth = (w * (0.0025f + frac * 0.0045f)).coerceAtLeast(1.2f)
            canvas.drawPath(path, stroke)
        }
    }

    private fun drawLivePendulumWave(canvas: Canvas, w: Float, h: Float, primary: Int, secondary: Int, t: Float) {
        val count = 16
        val line = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = withAlpha(secondary, 48); strokeWidth = (w * 0.0025f).coerceAtLeast(1f) }
        val dot = Paint(Paint.ANTI_ALIAS_FLAG)
        val path = Path()
        for (i in 0 until count) {
            val frac = i / (count - 1f)
            val y = h * (0.16f + frac * 0.68f)
            val freq = 1.0f + i * 0.085f
            val x = w * 0.5f + sin(t * freq * 1.9f) * w * 0.38f
            canvas.drawLine(w * 0.12f, y, w * 0.88f, y, line)
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            dot.color = if (i % 2 == 0) primary else secondary
            canvas.drawCircle(x, y, (w * 0.017f).coerceAtLeast(4.5f), dot)
        }
        canvas.drawPath(path, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE; color = withAlpha(primary, 155); strokeWidth = (w * 0.005f).coerceAtLeast(1.8f)
        })
    }

    private fun drawLiveFireflyDrift(canvas: Canvas, w: Float, h: Float, primary: Int, secondary: Int, t: Float) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        for (i in 0 until 28) {
            val speed = 0.06f + (i % 5) * 0.025f
            val y = h * (1.1f - ((t * speed + i * 0.19f) % 1.2f))
            val x = w * (0.08f + ((i * 29) % 84) / 100f) + sin(t * (0.9f + (i % 4) * 0.25f) + i) * w * 0.07f
            val pulse = 0.55f + 0.45f * sin(t * 2.5f + i * 1.7f)
            val r = w * (0.018f + (i % 4) * 0.012f) * pulse
            val col = if (i % 3 == 0) secondary else primary
            paint.shader = RadialGradient(x, y, r * 2.4f, intArrayOf(withAlpha(col, (pulse * 220).toInt()), AndroidColor.TRANSPARENT), floatArrayOf(0f, 1f), Shader.TileMode.CLAMP)
            canvas.drawCircle(x, y, r * 2.4f, paint)
            paint.shader = null
            paint.color = withAlpha(secondary, (pulse * 240).toInt())
            canvas.drawCircle(x, y, r * 0.35f, paint)
        }
    }

    private fun drawLiveKineticPortal(canvas: Canvas, w: Float, h: Float, primary: Int, secondary: Int, t: Float, xOffset: Float) {
        val cx = w * (0.5f + (xOffset - 0.5f) * 0.12f); val cy = h * 0.50f; val maxR = min(w, h) * 0.42f
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND }
        for (i in 0 until 8) {
            val rx = maxR * (0.30f + i * 0.095f)
            val ry = rx * (0.38f + 0.22f * abs(sin(t * 0.8f + i * 0.5f)))
            canvas.save()
            canvas.rotate(t * (18f + i * 6f) * if (i % 2 == 0) 1f else -1f, cx, cy)
            stroke.color = withAlpha(if (i % 2 == 0) primary else secondary, 220 - i * 16)
            stroke.strokeWidth = (w * (0.007f - i * 0.0005f)).coerceAtLeast(1.8f)
            canvas.drawOval(RectF(cx - rx, cy - ry, cx + rx, cy + ry), stroke)
            canvas.restore()
        }
        canvas.drawCircle(cx, cy, maxR * (0.10f + 0.03f * sin(t * 3.2f)), Paint(Paint.ANTI_ALIAS_FLAG).apply { color = primary })
    }

    private fun drawLiveFrostCrystalSnow(canvas: Canvas, w: Float, h: Float, primary: Int, secondary: Int, t: Float, xOffset: Float) {
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND }
        val parallax = (xOffset - 0.5f) * w * 0.14f
        for (i in 0 until 18) {
            val speed = 0.055f + (i % 4) * 0.022f
            val y = ((t * speed + i * 0.17f) % 1.2f - 0.1f) * h
            val x = w * (0.08f + ((i * 31) % 86) / 100f) + sin(t * 0.8f + i) * w * 0.04f + parallax * (0.4f + (i % 3) * 0.3f)
            val r = w * (0.028f + (i % 4) * 0.014f)
            val rot = t * (0.5f + (i % 3) * 0.2f) * if (i % 2 == 0) 1f else -1f
            stroke.color = withAlpha(if (i % 2 == 0) primary else secondary, 130 + (i % 3) * 35)
            stroke.strokeWidth = (w * 0.004f).coerceAtLeast(1.4f)
            for (arm in 0 until 6) {
                val a = rot + arm * (PI / 3.0)
                canvas.drawLine(x, y, x + (cos(a) * r).toFloat(), y + (sin(a) * r).toFloat(), stroke)
            }
            canvas.drawCircle(x, y, r * 0.25f, stroke)
        }
    }

    private fun withAlpha(color: Int, alpha: Int): Int =
        (color and 0x00FFFFFF) or (alpha.coerceIn(0, 255) shl 24)
}
