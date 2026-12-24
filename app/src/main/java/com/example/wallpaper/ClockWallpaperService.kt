package com.example.wallpaper

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.os.Handler
import android.os.Looper
import android.service.wallpaper.WallpaperService
import android.view.SurfaceHolder
import com.example.data.ClockPreferencesRepository
import com.example.model.ClockSettings
import com.example.renderer.ClockBitmapRenderer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.util.Calendar
import kotlin.math.min

class ClockWallpaperService : WallpaperService() {

    override fun onCreateEngine(): Engine = ClockWallpaperEngine()

    inner class ClockWallpaperEngine : Engine() {

        private val handler = Handler(Looper.getMainLooper())
        private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        private var visible = false
        private var settings = ClockSettings()
        private var cachedPhoto: Bitmap? = null
        private var cachedPhotoKey: String = ""
        private var marqueeStartMillis = System.currentTimeMillis()

        private val drawRunnable = object : Runnable {
            override fun run() {
                drawFrame()
                if (visible) {
                    val delayMs = if (settings.smoothSecondHand || settings.marqueeIsMoving) 40L else 1000L
                    handler.postDelayed(this, delayMs)
                }
            }
        }

        override fun onCreate(surfaceHolder: SurfaceHolder?) {
            super.onCreate(surfaceHolder)
            val repo = ClockPreferencesRepository(applicationContext)
            scope.launch {
                repo.settingsFlow.collectLatest { updated ->
                    settings = updated
                    reloadPhotoIfNeeded(updated)
                    if (visible) {
                        handler.removeCallbacks(drawRunnable)
                        handler.post(drawRunnable)
                    }
                }
            }
        }

        private fun reloadPhotoIfNeeded(s: ClockSettings) {
            val key = "${s.photoSource.name}_${s.customPhotoPath}_${s.photoBrightness}_${s.photoBlurDp}_${s.photoAlpha}"
            if (key == cachedPhotoKey) return
            cachedPhotoKey = key
            val old = cachedPhoto
            cachedPhoto = ClockBitmapRenderer.prepareDialBitmap(applicationContext, s, maxSize = 900)
            old?.recycle()
        }

        override fun onVisibilityChanged(visible: Boolean) {
            this.visible = visible
            if (visible) {
                handler.removeCallbacks(drawRunnable)
                handler.post(drawRunnable)
            } else {
                handler.removeCallbacks(drawRunnable)
            }
        }

        override fun onSurfaceChanged(holder: SurfaceHolder?, format: Int, width: Int, height: Int) {
            super.onSurfaceChanged(holder, format, width, height)
            if (visible) drawFrame()
        }

        override fun onSurfaceDestroyed(holder: SurfaceHolder?) {
            super.onSurfaceDestroyed(holder)
            visible = false
            handler.removeCallbacks(drawRunnable)
        }

        override fun onDestroy() {
            super.onDestroy()
            visible = false
            handler.removeCallbacks(drawRunnable)
            scope.cancel()
            cachedPhoto?.recycle()
            cachedPhoto = null
        }

        private fun drawFrame() {
            val holder = surfaceHolder ?: return
            var canvas: Canvas? = null
            try {
                canvas = holder.lockCanvas() ?: return
                val w = canvas.width
                val h = canvas.height
                val currentSettings = settings

                // Background gradient
                val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = LinearGradient(
                        0f, 0f, w.toFloat(), h.toFloat(),
                        currentSettings.bgStartColor.toInt(),
                        currentSettings.bgEndColor.toInt(),
                        Shader.TileMode.CLAMP
                    )
                }
                canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), bgPaint)

                // Soft atmospheric photo backdrop
                cachedPhoto?.let { bmp ->
                    val scale = maxOf(w.toFloat() / bmp.width, h.toFloat() / bmp.height)
                    val dw = bmp.width * scale
                    val dh = bmp.height * scale
                    val p = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply { alpha = 85 }
                    canvas.drawBitmap(
                        bmp, null,
                        RectF((w - dw) / 2f, (h - dh) / 2f, (w + dw) / 2f, (h + dh) / 2f),
                        p
                    )
                }

                val nowCal = Calendar.getInstance()
                val radius = min(w, h) * 0.37f * currentSettings.clockSizeScale.coerceIn(0.65f, 1.05f)
                val cx = w / 2f + currentSettings.clockOffsetX * (w / 360f)
                val cy = h * 0.43f + currentSettings.clockOffsetY * (h / 760f)
                val elapsedSec = (System.currentTimeMillis() - marqueeStartMillis) / 1000f
                val marqueePx = elapsedSec * 65f * currentSettings.marqueeSpeed

                ClockBitmapRenderer.drawClockOnCanvas(
                    context = applicationContext,
                    canvas = canvas,
                    centerX = cx,
                    centerY = cy,
                    radius = radius,
                    settings = currentSettings,
                    calendar = nowCal,
                    dialPhotoBitmap = cachedPhoto,
                    marqueePhasePx = marqueePx,
                    marqueeFraction = null,
                    showSecondHandOverride = currentSettings.showSecondHand,
                    smoothSeconds = currentSettings.smoothSecondHand
                )

                if (currentSettings.showDate && currentSettings.datePosition != com.example.model.DatePosition.INSIDE_DIAL) {
                    val dateY = if (currentSettings.datePosition == com.example.model.DatePosition.ABOVE_CLOCK) {
                        (cy - radius - radius * 0.45f).coerceAtLeast(h * 0.08f)
                    } else {
                        cy + radius + radius * 0.28f
                    }
                    ClockBitmapRenderer.drawDateBlock(
                        context = applicationContext,
                        canvas = canvas,
                        cx = cx,
                        startY = dateY,
                        maxWidth = w * 0.86f,
                        settings = currentSettings,
                        calendar = nowCal
                    )
                }
            } catch (_: Exception) {
            } finally {
                if (canvas != null) {
                    try {
                        holder.unlockCanvasAndPost(canvas)
                    } catch (_: Exception) { }
                }
            }
        }
    }
}
