package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.net.Uri
import com.example.R
import com.example.model.ClockSettings
import com.example.model.DialPhotoSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

object PhotoStorage {

    private const val CUSTOM_PHOTO_FILENAME = "custom_clock_bg.jpg"
    private const val MAX_DIMENSION = 1280

    suspend fun savePickedPhoto(context: Context, uri: Uri): String? = withContext(Dispatchers.IO) {
        try {
            // Decode bounds first for memory-safe downsampling
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, bounds)
            }
            var sampleSize = 1
            while (bounds.outWidth / sampleSize > MAX_DIMENSION || bounds.outHeight / sampleSize > MAX_DIMENSION) {
                sampleSize *= 2
            }
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val decoded = context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            } ?: return@withContext null

            val outFile = File(context.filesDir, CUSTOM_PHOTO_FILENAME)
            FileOutputStream(outFile).use { fos ->
                decoded.compress(Bitmap.CompressFormat.JPEG, 90, fos)
            }
            decoded.recycle()
            outFile.absolutePath
        } catch (_: Exception) {
            null
        }
    }

    fun deleteCustomPhoto(context: Context) {
        try {
            val file = File(context.filesDir, CUSTOM_PHOTO_FILENAME)
            if (file.exists()) file.delete()
        } catch (_: Exception) { }
    }

    fun loadDialBitmap(context: Context, settings: ClockSettings, maxSize: Int = 960): Bitmap? {
        return try {
            val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            when (settings.photoSource) {
                DialPhotoSource.NONE -> null
                DialPhotoSource.PRESET_AURORA -> {
                    BitmapFactory.decodeResource(context.resources, R.drawable.img_dial_aurora, opts)
                    opts.inSampleSize = calculateSampleSize(opts, maxSize)
                    opts.inJustDecodeBounds = false
                    BitmapFactory.decodeResource(context.resources, R.drawable.img_dial_aurora, opts)
                }
                DialPhotoSource.PRESET_BENGAL -> {
                    BitmapFactory.decodeResource(context.resources, R.drawable.img_wallpaper_bengal, opts)
                    opts.inSampleSize = calculateSampleSize(opts, maxSize)
                    opts.inJustDecodeBounds = false
                    BitmapFactory.decodeResource(context.resources, R.drawable.img_wallpaper_bengal, opts)
                }
                DialPhotoSource.CUSTOM_GALLERY -> {
                    val path = settings.customPhotoPath ?: return null
                    val file = File(path)
                    if (!file.exists()) return null
                    BitmapFactory.decodeFile(path, opts)
                    opts.inSampleSize = calculateSampleSize(opts, maxSize)
                    opts.inJustDecodeBounds = false
                    BitmapFactory.decodeFile(path, opts)
                }
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun calculateSampleSize(opts: BitmapFactory.Options, maxSize: Int): Int {
        var sample = 1
        while (opts.outWidth / sample > maxSize || opts.outHeight / sample > maxSize) {
            sample *= 2
        }
        return sample
    }

    /**
     * Lightweight, fast stack-free box blur fallback compatible with Android 7+ (API 24+).
     * Downscales and upscales smoothly for very low RAM/CPU usage.
     */
    fun applySoftBlur(src: Bitmap, radiusDp: Float): Bitmap {
        if (radiusDp <= 0.5f) return src
        return try {
            val factor = (radiusDp / 2.2f).coerceIn(1.5f, 10f)
            val w = (src.width / factor).toInt().coerceAtLeast(16)
            val h = (src.height / factor).toInt().coerceAtLeast(16)
            val small = Bitmap.createScaledBitmap(src, w, h, true)
            Bitmap.createScaledBitmap(small, src.width, src.height, true)
        } catch (_: Exception) {
            src
        }
    }

    fun applyBrightnessAndAlpha(src: Bitmap, brightness: Float, alpha: Float): Bitmap {
        return try {
            val out = Bitmap.createBitmap(src.width, src.height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(out)
            val cm = ColorMatrix(
                floatArrayOf(
                    brightness, 0f, 0f, 0f, 0f,
                    0f, brightness, 0f, 0f, 0f,
                    0f, 0f, brightness, 0f, 0f,
                    0f, 0f, 0f, alpha.coerceIn(0f, 1f), 0f
                )
            )
            val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
                colorFilter = ColorMatrixColorFilter(cm)
            }
            canvas.drawBitmap(src, 0f, 0f, paint)
            out
        } catch (_: Exception) {
            src
        }
    }
}
