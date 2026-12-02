package com.example.engine

import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.service.wallpaper.WallpaperService
import android.view.MotionEvent
import android.view.SurfaceHolder
import com.example.data.SknCatalog
import com.example.data.SknPreferences

class SknLiveWallpaperService : WallpaperService() {

    override fun onCreateEngine(): Engine = SknEngine()

    inner class SknEngine : Engine() {
        private val handler = Handler(Looper.getMainLooper())
        private var visible = false
        private var startTimeMs = SystemClock.uptimeMillis()
        private var xOffset = 0.5f
        private var touchX = -1f
        private var touchY = -1f

        private val drawRunnable = Runnable { drawFrame() }

        override fun onVisibilityChanged(visible: Boolean) {
            this.visible = visible
            if (visible) {
                handler.removeCallbacks(drawRunnable)
                handler.post(drawRunnable)
            } else {
                handler.removeCallbacks(drawRunnable)
            }
        }

        override fun onOffsetsChanged(
            xOffset: Float,
            yOffset: Float,
            xOffsetStep: Float,
            yOffsetStep: Float,
            xPixelOffset: Int,
            yPixelOffset: Int
        ) {
            this.xOffset = xOffset
        }

        override fun onTouchEvent(event: MotionEvent?) {
            if (event != null) {
                touchX = event.x
                touchY = event.y
            }
            super.onTouchEvent(event)
        }

        override fun onSurfaceDestroyed(holder: SurfaceHolder) {
            super.onSurfaceDestroyed(holder)
            visible = false
            handler.removeCallbacks(drawRunnable)
        }

        private fun drawFrame() {
            val holder = surfaceHolder
            var canvas: android.graphics.Canvas? = null
            try {
                canvas = holder.lockCanvas()
                if (canvas != null) {
                    val liveId = SknPreferences.getActiveLiveIdSync(this@SknLiveWallpaperService)
                    val variant = SknPreferences.getActiveLiveVariantSync(this@SknLiveWallpaperService)
                    val item = SknCatalog.findLiveById(liveId)
                    val elapsedSec = (SystemClock.uptimeMillis() - startTimeMs) / 1000f
                    LiveShaderRenderer.drawLiveShaderFrame(
                        canvas = canvas,
                        width = canvas.width.toFloat(),
                        height = canvas.height.toFloat(),
                        item = item,
                        variant = variant,
                        timeSeconds = elapsedSec,
                        xOffset = xOffset,
                        touchX = touchX,
                        touchY = touchY
                    )
                }
            } finally {
                if (canvas != null) {
                    runCatching { holder.unlockCanvasAndPost(canvas) }
                }
            }

            handler.removeCallbacks(drawRunnable)
            if (visible) {
                handler.postDelayed(drawRunnable, 16L)
            }
        }
    }
}
