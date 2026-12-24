package com.example.renderer

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.model.ClockDesignStyle
import com.example.model.ClockFontStyle
import com.example.model.ClockSettings
import com.example.model.DatePosition
import com.example.model.HandStyle
import com.example.model.MarqueePosition
import com.example.model.NumeralStyle
import com.example.model.WidgetClockMode
import com.example.util.BengaliCalendar
import com.example.util.PhotoStorage
import java.util.Calendar
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Shared high-precision Android Canvas renderer used by:
 * 1. Live Wallpaper (ClockWallpaperService)
 * 2. Home Screen Widgets (2x2, 4x2, 4x4)
 * 3. Static Wallpaper Exporter (Home / Lock / Both via WallpaperManager)
 */
object ClockBitmapRenderer {

    private fun resolveTypeface(context: Context, fontStyle: ClockFontStyle): Typeface {
        val resId = when (fontStyle) {
            ClockFontStyle.HIND_SILIGURI -> R.font.hind_siliguri
            ClockFontStyle.NOTO_SERIF -> R.font.noto_serif_bengali
            ClockFontStyle.CINZEL -> R.font.cinzel
            ClockFontStyle.JETBRAINS_MONO -> R.font.jetbrains_mono
            ClockFontStyle.PLUS_JAKARTA -> R.font.plus_jakarta_sans
        }
        return try {
            ResourcesCompat.getFont(context, resId) ?: Typeface.DEFAULT
        } catch (_: Exception) {
            Typeface.DEFAULT
        }
    }

    fun prepareDialBitmap(context: Context, settings: ClockSettings, maxSize: Int = 720): Bitmap? {
        val raw = PhotoStorage.loadDialBitmap(context, settings, maxSize) ?: return null
        val blurred = if (settings.photoBlurDp > 0.5f) PhotoStorage.applySoftBlur(raw, settings.photoBlurDp) else raw
        val adjusted = PhotoStorage.applyBrightnessAndAlpha(blurred, settings.photoBrightness, settings.photoAlpha)
        if (blurred !== raw) raw.recycle()
        return adjusted
    }

    fun drawClockOnCanvas(
        context: Context,
        canvas: Canvas,
        centerX: Float,
        centerY: Float,
        radius: Float,
        settings: ClockSettings,
        calendar: Calendar,
        dialPhotoBitmap: Bitmap?,
        marqueePhasePx: Float = 0f,
        marqueeFraction: Float? = null,
        showSecondHandOverride: Boolean = settings.showSecondHand,
        smoothSeconds: Boolean = settings.smoothSecondHand,
    ) {
        val dialColor = settings.dialColor.toInt()
        val bezelColor = settings.bezelColor.toInt()
        val numeralColor = settings.numeralColor.toInt()
        val hourColor = settings.hourHandColor.toInt()
        val minuteColor = settings.minuteHandColor.toInt()
        val secondColor = settings.secondHandColor.toInt()

        val bezelStroke = (settings.borderWidthDp / 160f) * radius
        val innerRadius = (radius - bezelStroke * 0.9f).coerceAtLeast(10f)

        // Outer ambient shadow
        if (settings.showShadow) {
            val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(
                    centerX, centerY + radius * 0.04f, radius * 1.18f,
                    intArrayOf(Color.argb(150, 0, 0, 0), Color.argb(40, 0, 0, 0), Color.TRANSPARENT),
                    floatArrayOf(0.75f, 0.9f, 1f),
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawCircle(centerX, centerY + radius * 0.04f, radius * 1.18f, shadowPaint)
        }

        // Glow ring for GLASS_AURORA
        if (settings.clockDesign == ClockDesignStyle.GLASS_AURORA) {
            val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = radius * 0.08f
                color = adjustAlpha(bezelColor, 0.25f)
            }
            canvas.drawCircle(centerX, centerY, radius + radius * 0.02f, glowPaint)
        }

        // Dial base circle clipped
        canvas.save()
        val clipPath = Path().apply { addCircle(centerX, centerY, innerRadius, Path.Direction.CW) }
        canvas.clipPath(clipPath)

        // Dial fill gradient
        val baseAlpha = (settings.dialTransparency.coerceIn(0.15f, 1f) * 255).toInt()
        val baseColor = adjustAlpha(dialColor, settings.dialTransparency.coerceIn(0.15f, 1f))
        val dialPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                centerX - innerRadius * 0.2f,
                centerY - innerRadius * 0.22f,
                innerRadius * 1.25f,
                intArrayOf(lighten(baseColor, 0.14f, baseAlpha), baseColor, darken(baseColor, 0.28f, baseAlpha)),
                floatArrayOf(0f, 0.58f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(centerX, centerY, innerRadius, dialPaint)

        // User photo / preset photo inside dial
        if (dialPhotoBitmap != null && settings.photoAlpha > 0.01f) {
            drawTransformedPhoto(canvas, dialPhotoBitmap, centerX, centerY, innerRadius, settings)
            // Subtle readability vignette over photo
            val vignette = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(
                    centerX, centerY, innerRadius,
                    intArrayOf(Color.argb(40, 0, 0, 0), Color.argb(120, 0, 0, 0)),
                    floatArrayOf(0.4f, 1f),
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawCircle(centerX, centerY, innerRadius, vignette)
        }

        // Design-specific inner ornaments
        when (settings.clockDesign) {
            ClockDesignStyle.BENGAL_LOTUS -> drawLotusOrnament(canvas, centerX, centerY, innerRadius, bezelColor)
            ClockDesignStyle.HERITAGE_RING -> {
                val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    strokeWidth = radius * 0.012f
                    color = adjustAlpha(bezelColor, 0.45f)
                }
                canvas.drawCircle(centerX, centerY, innerRadius * 0.67f, ringPaint)
                canvas.drawCircle(centerX, centerY, innerRadius * 0.64f, ringPaint)
            }
            ClockDesignStyle.ROYAL_CLASSIC -> {
                val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    strokeWidth = radius * 0.009f
                    color = adjustAlpha(bezelColor, 0.35f)
                }
                canvas.drawCircle(centerX, centerY, innerRadius * 0.90f, ringPaint)
                canvas.drawCircle(centerX, centerY, innerRadius * 0.87f, ringPaint)
            }
            ClockDesignStyle.CHRONO_SPORT -> {
                val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    strokeWidth = radius * 0.008f
                    color = adjustAlpha(bezelColor, 0.28f)
                }
                canvas.drawCircle(centerX, centerY, innerRadius * 0.32f, subPaint)
            }
            else -> Unit
        }

        // Inside-dial Bengali date (if selected)
        if (settings.showDate && settings.datePosition == DatePosition.INSIDE_DIAL) {
            val fullDate = BengaliCalendar.getFullDate(calendar, settings.banglaCalendarMode)
            val datePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = adjustAlpha(numeralColor, 0.85f)
                textSize = innerRadius * 0.088f
                textAlign = Paint.Align.CENTER
                typeface = resolveTypeface(context, ClockFontStyle.HIND_SILIGURI)
            }
            val yPos = if (settings.marqueePosition == MarqueePosition.TOP) centerY + innerRadius * 0.38f else centerY - innerRadius * 0.34f
            if (settings.showWeekday) {
                canvas.drawText(fullDate.weekdayBn, centerX, yPos - innerRadius * 0.095f, datePaint)
            }
            if (settings.showBanglaDate) {
                canvas.drawText(fullDate.banglaShortLine(), centerX, yPos, datePaint)
            }
        }

        // Moving Bengali/English text inside dial (drawn BEHIND hands so hands are never obscured)
        if (settings.marqueeEnabled && settings.marqueeText.isNotBlank()) {
            drawMarqueeInsideDial(
                context = context,
                canvas = canvas,
                centerX = centerX,
                centerY = centerY,
                innerRadius = innerRadius,
                settings = settings,
                marqueePhasePx = marqueePhasePx,
                marqueeFraction = marqueeFraction
            )
        }

        // Hour/minute tick marks
        drawTicks(canvas, centerX, centerY, innerRadius, settings, numeralColor, bezelColor)

        // Numerals (Bengali, English, Roman, or Minimal dots)
        drawNumerals(context, canvas, centerX, centerY, innerRadius, settings, numeralColor)

        canvas.restore()

        // Outer metallic bezel
        val bezelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = bezelStroke.coerceAtLeast(2f)
            shader = LinearGradient(
                centerX - radius, centerY - radius, centerX + radius, centerY + radius,
                intArrayOf(lighten(bezelColor, 0.25f, 255), bezelColor, darken(bezelColor, 0.32f, 255), bezelColor),
                floatArrayOf(0f, 0.35f, 0.72f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(centerX, centerY, radius - bezelStroke / 2f, bezelPaint)

        // Hands
        val hour24 = calendar.get(Calendar.HOUR_OF_DAY)
        val minute = calendar.get(Calendar.MINUTE)
        val second = calendar.get(Calendar.SECOND)
        val millis = calendar.get(Calendar.MILLISECOND)
        val secVal = if (smoothSeconds) second + millis / 1000f else second.toFloat()
        val minVal = minute + secVal / 60f
        val hourVal = if (settings.is24Hour) {
            (hour24 + minVal / 60f) / 24f * 360f
        } else {
            ((hour24 % 12) + minVal / 60f) / 12f * 360f
        }
        val minAngle = (minVal / 60f) * 360f
        val secAngle = (secVal / 60f) * 360f

        drawHand(canvas, centerX, centerY, innerRadius * 0.50f, hourVal, settings.handStyle, hourColor, radius * 0.046f)
        drawHand(canvas, centerX, centerY, innerRadius * 0.72f, minAngle, settings.handStyle, minuteColor, radius * 0.032f)

        if (showSecondHandOverride) {
            drawSecondHand(canvas, centerX, centerY, innerRadius * 0.80f, secAngle, secondColor, radius)
        }

        // Center pivot jewel cap
        val capPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = bezelColor }
        canvas.drawCircle(centerX, centerY, radius * 0.05f, capPaint)
        val innerCapPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = dialColor }
        canvas.drawCircle(centerX, centerY, radius * 0.022f, innerCapPaint)
    }

    private fun drawTransformedPhoto(
        canvas: Canvas,
        bitmap: Bitmap,
        centerX: Float,
        centerY: Float,
        innerRadius: Float,
        settings: ClockSettings,
    ) {
        val diameter = innerRadius * 2f
        val bw = bitmap.width.toFloat()
        val bh = bitmap.height.toFloat()
        if (bw <= 0f || bh <= 0f) return

        val baseScale = if (settings.photoCenterCrop) {
            maxOf(diameter / bw, diameter / bh)
        } else {
            minOf(diameter / bw, diameter / bh)
        }
        val scale = baseScale * settings.photoZoom.coerceIn(1f, 2.5f)
        val drawW = bw * scale
        val drawH = bh * scale
        val dx = centerX - drawW / 2f + settings.photoOffsetX * innerRadius * 0.4f
        val dy = centerY - drawH / 2f + settings.photoOffsetY * innerRadius * 0.4f
        val dst = RectF(dx, dy, dx + drawW, dy + drawH)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        canvas.drawBitmap(bitmap, null, dst, paint)
    }

    private fun drawLotusOrnament(canvas: Canvas, cx: Float, cy: Float, r: Float, color: Int) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = r * 0.012f
            this.color = adjustAlpha(color, 0.22f)
        }
        for (i in 0 until 12) {
            val angle = Math.toRadians(i * 30.0)
            val x1 = cx + (cos(angle) * r * 0.22f).toFloat()
            val y1 = cy + (sin(angle) * r * 0.22f).toFloat()
            val x2 = cx + (cos(angle) * r * 0.52f).toFloat()
            val y2 = cy + (sin(angle) * r * 0.52f).toFloat()
            val ctrlDist = r * 0.42f
            val path = Path().apply {
                moveTo(x1, y1)
                quadTo(
                    cx + (cos(angle + 0.16) * ctrlDist).toFloat(),
                    cy + (sin(angle + 0.16) * ctrlDist).toFloat(),
                    x2, y2
                )
                quadTo(
                    cx + (cos(angle - 0.16) * ctrlDist).toFloat(),
                    cy + (sin(angle - 0.16) * ctrlDist).toFloat(),
                    x1, y1
                )
            }
            canvas.drawPath(path, p)
        }
    }

    private fun drawTicks(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        innerRadius: Float,
        settings: ClockSettings,
        numeralColor: Int,
        bezelColor: Int,
    ) {
        val totalTicks = 60
        for (i in 0 until totalTicks) {
            val isHour = i % 5 == 0
            val angle = Math.toRadians(i * 6.0 - 90.0)
            val outer = innerRadius * 0.96f
            val inner = when {
                isHour && settings.clockDesign == ClockDesignStyle.SWISS_MINIMAL -> innerRadius * 0.84f
                isHour -> innerRadius * 0.88f
                else -> innerRadius * 0.925f
            }
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                strokeCap = Paint.Cap.ROUND
                strokeWidth = if (isHour) innerRadius * 0.022f else innerRadius * 0.009f
                color = if (isHour) bezelColor else adjustAlpha(numeralColor, 0.42f)
            }
            canvas.drawLine(
                cx + (cos(angle) * inner).toFloat(),
                cy + (sin(angle) * inner).toFloat(),
                cx + (cos(angle) * outer).toFloat(),
                cy + (sin(angle) * outer).toFloat(),
                paint
            )
        }
    }

    private fun drawNumerals(
        context: Context,
        canvas: Canvas,
        cx: Float,
        cy: Float,
        innerRadius: Float,
        settings: ClockSettings,
        numeralColor: Int,
    ) {
        if (settings.numeralStyle == NumeralStyle.MINIMAL_DOTS) return

        val count = if (settings.is24Hour) 24 else 12
        val numRadius = if (settings.is24Hour) innerRadius * 0.78f else innerRadius * 0.74f
        val font = when (settings.numeralStyle) {
            NumeralStyle.ROMAN -> resolveTypeface(context, ClockFontStyle.CINZEL)
            NumeralStyle.BENGALI -> resolveTypeface(context, settings.marqueeFontStyle)
            else -> resolveTypeface(context, ClockFontStyle.PLUS_JAKARTA)
        }
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = numeralColor
            textAlign = Paint.Align.CENTER
            typeface = font
            textSize = if (settings.is24Hour) innerRadius * 0.088f else innerRadius * 0.145f
            isFakeBoldText = true
        }
        val bounds = Rect()
        for (i in 0 until count) {
            if (settings.is24Hour && i % 2 != 0 && settings.clockDesign == ClockDesignStyle.SWISS_MINIMAL) continue
            val value = if (settings.is24Hour) i else if (i == 0) 12 else i
            val label = when (settings.numeralStyle) {
                NumeralStyle.BENGALI -> BengaliCalendar.toBengaliDigits(value)
                NumeralStyle.ENGLISH -> value.toString()
                NumeralStyle.ROMAN -> if (settings.is24Hour) value.toString() else BengaliCalendar.romanNumerals[i]
                NumeralStyle.MINIMAL_DOTS -> ""
            }
            val angle = Math.toRadians((i.toDouble() / count) * 360.0 - 90.0)
            val x = cx + (cos(angle) * numRadius).toFloat()
            val y = cy + (sin(angle) * numRadius).toFloat()
            paint.getTextBounds(label, 0, label.length, bounds)
            canvas.drawText(label, x, y + bounds.height() / 2f, paint)
        }
    }

    private fun drawMarqueeInsideDial(
        context: Context,
        canvas: Canvas,
        centerX: Float,
        centerY: Float,
        innerRadius: Float,
        settings: ClockSettings,
        marqueePhasePx: Float,
        marqueeFraction: Float? = null,
    ) {
        val lines = settings.marqueeText.lines().map { it.trim() }.filter { it.isNotEmpty() }
        if (lines.isEmpty()) return

        val fontScale = (settings.marqueeFontSizeSp / 13f).coerceIn(0.65f, 1.5f)
        val textSize = innerRadius * 0.115f * fontScale
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = settings.marqueeTextColor.toInt()
            this.textSize = textSize
            textAlign = Paint.Align.LEFT
            typeface = resolveTypeface(context, settings.marqueeFontStyle)
            isFakeBoldText = true
            setShadowLayer(4f, 0f, 1f, Color.argb(140, 0, 0, 0))
        }

        val lineHeight = textSize * 1.24f
        val blockHeight = lines.size * lineHeight
        val baseY = when (settings.marqueePosition) {
            MarqueePosition.TOP -> centerY - innerRadius * 0.34f - blockHeight / 2f
            MarqueePosition.CENTER -> centerY - blockHeight / 2f
            MarqueePosition.BOTTOM -> centerY + innerRadius * 0.34f - blockHeight / 2f
        }

        val maxLineW = lines.maxOf { paint.measureText(it) }
        val pillPadH = textSize * 0.6f
        val pillPadV = textSize * 0.25f

        val clipHalfW = innerRadius * 0.72f
        canvas.save()
        canvas.clipRect(
            centerX - clipHalfW,
            baseY - pillPadV - 4f,
            centerX + clipHalfW,
            baseY + blockHeight + pillPadV + 4f
        )

        if (!settings.marqueeTransparentBg) {
            val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.argb(128, 8, 12, 22)
            }
            val bgLeft = if (settings.marqueeIsMoving) centerX - clipHalfW else centerX - maxLineW / 2f - pillPadH
            val bgRight = if (settings.marqueeIsMoving) centerX + clipHalfW else centerX + maxLineW / 2f + pillPadH
            val rect = RectF(bgLeft, baseY - pillPadV, bgRight, baseY + blockHeight + pillPadV * 0.6f)
            canvas.drawRoundRect(rect, textSize * 0.6f, textSize * 0.6f, bgPaint)
        }

        val travelSpan = (clipHalfW * 2f) + maxLineW + textSize * 0.5f
        lines.forEachIndexed { idx, line ->
            val w = paint.measureText(line)
            val y = baseY + lineHeight * (idx + 0.78f)
            if (settings.marqueeIsMoving) {
                // Smooth Left -> Right movement with seamless zero-jump wrap
                val offset = if (marqueeFraction != null) {
                    marqueeFraction * travelSpan
                } else {
                    marqueePhasePx % travelSpan
                }
                val x = (centerX - clipHalfW - maxLineW) + offset + (maxLineW - w) / 2f
                canvas.drawText(line, x, y, paint)
            } else {
                paint.textAlign = Paint.Align.CENTER
                canvas.drawText(line, centerX, y, paint)
                paint.textAlign = Paint.Align.LEFT
            }
        }
        canvas.restore()
    }

    private fun drawHand(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        length: Float,
        angleDeg: Float,
        style: HandStyle,
        color: Int,
        baseWidth: Float,
    ) {
        canvas.save()
        canvas.translate(cx, cy)
        canvas.rotate(angleDeg)

        val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = Color.argb(90, 0, 0, 0)
        }
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }

        val path = Path()
        when (style) {
            HandStyle.DAUPHINE -> {
                path.moveTo(0f, baseWidth * 2.2f)
                path.lineTo(-baseWidth * 0.9f, 0f)
                path.lineTo(0f, -length)
                path.lineTo(baseWidth * 0.9f, 0f)
                path.close()
            }
            HandStyle.BATON -> {
                val r = RectF(-baseWidth * 0.55f, -length, baseWidth * 0.55f, baseWidth * 2.0f)
                path.addRoundRect(r, baseWidth * 0.55f, baseWidth * 0.55f, Path.Direction.CW)
            }
            HandStyle.CATHEDRAL -> {
                path.moveTo(0f, baseWidth * 1.8f)
                path.lineTo(-baseWidth * 0.55f, -length * 0.45f)
                path.lineTo(-baseWidth * 1.15f, -length * 0.65f)
                path.lineTo(0f, -length)
                path.lineTo(baseWidth * 1.15f, -length * 0.65f)
                path.lineTo(baseWidth * 0.55f, -length * 0.45f)
                path.close()
            }
            HandStyle.ARROW -> {
                val shaft = baseWidth * 0.35f
                path.moveTo(-shaft, baseWidth * 1.6f)
                path.lineTo(-shaft, -length * 0.72f)
                path.lineTo(-baseWidth * 1.1f, -length * 0.72f)
                path.lineTo(0f, -length)
                path.lineTo(baseWidth * 1.1f, -length * 0.72f)
                path.lineTo(shaft, -length * 0.72f)
                path.lineTo(shaft, baseWidth * 1.6f)
                path.close()
            }
            HandStyle.SLIM_MODERN -> {
                val w = baseWidth * 0.34f
                val r = RectF(-w, -length, w, baseWidth * 1.6f)
                path.addRoundRect(r, w, w, Path.Direction.CW)
            }
        }

        canvas.save()
        canvas.translate(2f, 3f)
        canvas.drawPath(path, shadowPaint)
        canvas.restore()
        canvas.drawPath(path, paint)
        canvas.restore()
    }

    private fun drawSecondHand(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        length: Float,
        angleDeg: Float,
        color: Int,
        radius: Float,
    ) {
        canvas.save()
        canvas.translate(cx, cy)
        canvas.rotate(angleDeg)
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            strokeWidth = (radius * 0.015f).coerceAtLeast(1.5f)
            strokeCap = Paint.Cap.ROUND
        }
        canvas.drawLine(0f, radius * 0.18f, 0f, -length, p)
        canvas.drawCircle(0f, -length * 0.72f, radius * 0.028f, p)
        canvas.restore()
    }

    /**
     * Renders a full phone-resolution static wallpaper with the user's analog clock,
     * Bengali date, moving text snapshot, and chosen photo/gradient background.
     */
    fun renderWallpaperBitmap(
        context: Context,
        width: Int,
        height: Int,
        settings: ClockSettings,
        calendar: Calendar = Calendar.getInstance(),
        marqueePhasePx: Float = 0f,
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Wallpaper backdrop gradient
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, width.toFloat(), height.toFloat(),
                settings.bgStartColor.toInt(),
                settings.bgEndColor.toInt(),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        // Subtle photo background behind clock
        val dialPhoto = prepareDialBitmap(context, settings, maxSize = 1080)
        if (dialPhoto != null) {
            val scale = maxOf(width.toFloat() / dialPhoto.width, height.toFloat() / dialPhoto.height)
            val dw = dialPhoto.width * scale
            val dh = dialPhoto.height * scale
            val bgImgPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply { alpha = 105 }
            canvas.drawBitmap(
                dialPhoto, null,
                RectF((width - dw) / 2f, (height - dh) / 2f, (width + dw) / 2f, (height + dh) / 2f),
                bgImgPaint
            )
        }

        val radius = min(width, height) * 0.37f * settings.clockSizeScale.coerceIn(0.65f, 1.05f)
        val cx = width / 2f + settings.clockOffsetX * (width / 360f)
        val cy = height * 0.44f + settings.clockOffsetY * (height / 760f)

        drawClockOnCanvas(
            context = context,
            canvas = canvas,
            centerX = cx,
            centerY = cy,
            radius = radius,
            settings = settings,
            calendar = calendar,
            dialPhotoBitmap = dialPhoto,
            marqueePhasePx = marqueePhasePx,
            showSecondHandOverride = false, // Static wallpaper looks cleanest without frozen second hand
            smoothSeconds = false,
        )

        if (settings.showDate) {
            drawDateBlock(context, canvas, cx, cy + radius + radius * 0.28f, width * 0.85f, settings, calendar)
        }
        dialPhoto?.recycle()
        return bitmap
    }

    /**
     * Renders home screen widgets (2x2, 4x2, 4x4) with transparent or themed glass cards.
     */
    fun renderWidgetBitmap(
        context: Context,
        widthPx: Int,
        heightPx: Int,
        settings: ClockSettings,
        gridType: String, // "2x2", "4x2", "4x4"
        calendar: Calendar = Calendar.getInstance(),
    ): Bitmap {
        val w = widthPx.coerceAtLeast(180)
        val h = heightPx.coerceAtLeast(180)
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Optional widget card backdrop
        if (!settings.widgetTransparentBg) {
            val rect = RectF(4f, 4f, w - 4f, h - 4f)
            val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    0f, 0f, w.toFloat(), h.toFloat(),
                    adjustAlpha(settings.bgStartColor.toInt(), 0.90f),
                    adjustAlpha(settings.bgEndColor.toInt(), 0.92f),
                    Shader.TileMode.CLAMP
                )
            }
            val corner = min(w, h) * 0.14f
            canvas.drawRoundRect(rect, corner, corner, cardPaint)
            val border = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 2.5f
                color = adjustAlpha(settings.bezelColor.toInt(), 0.42f)
            }
            canvas.drawRoundRect(rect, corner, corner, border)
        }

        val photo = if (settings.widgetUsePhoto) prepareDialBitmap(context, settings, maxSize = 512) else null
        val mode = settings.widgetClockMode
        val fullDate = BengaliCalendar.getFullDate(calendar, settings.banglaCalendarMode)
        val useBn = settings.numeralStyle != NumeralStyle.ENGLISH
        val digitalText = BengaliCalendar.formatDigitalTime(calendar, settings.is24Hour, useBn, includeSeconds = false)

        when (gridType) {
            "2x2" -> {
                if (mode == WidgetClockMode.DIGITAL) {
                    drawCenteredDigitalWidget(context, canvas, w.toFloat(), h.toFloat(), digitalText, fullDate, settings)
                } else {
                    val r = min(w, h) * (if (settings.widgetShowBanglaDate) 0.36f else 0.43f)
                    val cy = if (settings.widgetShowBanglaDate) h * 0.43f else h / 2f
                    drawClockOnCanvas(context, canvas, w / 2f, cy, r, settings, calendar, photo, 0f, null, false, false)
                    if (settings.widgetShowBanglaDate) {
                        val tp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            color = settings.numeralColor.toInt()
                            textAlign = Paint.Align.CENTER
                            textSize = min(w, h) * 0.088f
                            typeface = resolveTypeface(context, ClockFontStyle.HIND_SILIGURI)
                            isFakeBoldText = true
                        }
                        canvas.drawText(
                            "${fullDate.weekdayBn} • ${BengaliCalendar.toBengaliDigits(fullDate.banglaDay)} ${fullDate.banglaMonthBn}",
                            w / 2f, h * 0.90f, tp
                        )
                    }
                }
            }
            "4x2" -> {
                if (mode == WidgetClockMode.DIGITAL) {
                    drawCenteredDigitalWidget(context, canvas, w.toFloat(), h.toFloat(), digitalText, fullDate, settings)
                } else {
                    val r = min(h * 0.42f, w * 0.21f)
                    val clockCx = w * 0.24f
                    drawClockOnCanvas(context, canvas, clockCx, h / 2f, r, settings, calendar, photo, 0f, null, false, false)

                    val textLeft = w * 0.46f
                    val timePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = settings.bezelColor.toInt()
                        textSize = h * 0.24f
                        typeface = resolveTypeface(context, ClockFontStyle.HIND_SILIGURI)
                        isFakeBoldText = true
                    }
                    canvas.drawText(digitalText, textLeft, h * 0.42f, timePaint)

                    if (settings.widgetShowBanglaDate) {
                        val datePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            color = settings.numeralColor.toInt()
                            textSize = h * 0.115f
                            typeface = resolveTypeface(context, ClockFontStyle.HIND_SILIGURI)
                        }
                        canvas.drawText(fullDate.weekdayBn, textLeft, h * 0.59f, datePaint)
                        canvas.drawText(fullDate.banglaLine(), textLeft, h * 0.74f, datePaint)
                        canvas.drawText(fullDate.englishInBanglaLine(), textLeft, h * 0.87f, datePaint)
                    }
                }
            }
            else -> { // 4x4
                if (mode == WidgetClockMode.DIGITAL) {
                    drawCenteredDigitalWidget(context, canvas, w.toFloat(), h.toFloat(), digitalText, fullDate, settings)
                } else {
                    val r = min(w, h) * 0.34f
                    val cy = h * 0.39f
                    drawClockOnCanvas(context, canvas, w / 2f, cy, r, settings, calendar, photo, 0f, null, false, false)
                    var y = h * 0.80f
                    if (mode == WidgetClockMode.BOTH) {
                        val tp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            color = settings.bezelColor.toInt()
                            textAlign = Paint.Align.CENTER
                            textSize = min(w, h) * 0.085f
                            typeface = resolveTypeface(context, ClockFontStyle.HIND_SILIGURI)
                            isFakeBoldText = true
                        }
                        canvas.drawText(digitalText, w / 2f, y, tp)
                        y += min(w, h) * 0.068f
                    }
                    if (settings.widgetShowBanglaDate) {
                        drawDateBlock(context, canvas, w / 2f, y, w * 0.9f, settings, calendar)
                    }
                }
            }
        }
        photo?.recycle()
        return bitmap
    }

    private fun drawCenteredDigitalWidget(
        context: Context,
        canvas: Canvas,
        w: Float,
        h: Float,
        digitalText: String,
        fullDate: com.example.util.FullCalendarDate,
        settings: ClockSettings,
    ) {
        val timePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = settings.bezelColor.toInt()
            textAlign = Paint.Align.CENTER
            textSize = min(w * 0.16f, h * 0.30f)
            typeface = resolveTypeface(context, ClockFontStyle.HIND_SILIGURI)
            isFakeBoldText = true
        }
        canvas.drawText(digitalText, w / 2f, h * 0.48f, timePaint)
        if (settings.widgetShowBanglaDate) {
            val dp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = settings.numeralColor.toInt()
                textAlign = Paint.Align.CENTER
                textSize = min(w, h) * 0.088f
                typeface = resolveTypeface(context, ClockFontStyle.HIND_SILIGURI)
            }
            canvas.drawText("${fullDate.weekdayBn} • ${fullDate.banglaShortLine()}", w / 2f, h * 0.68f, dp)
            canvas.drawText(fullDate.englishInBanglaLine(), w / 2f, h * 0.82f, dp)
        }
    }

    internal fun drawDateBlock(
        context: Context,
        canvas: Canvas,
        cx: Float,
        startY: Float,
        maxWidth: Float,
        settings: ClockSettings,
        calendar: Calendar,
    ) {
        val date = BengaliCalendar.getFullDate(calendar, settings.banglaCalendarMode)
        val lines = date.formatCompact(
            useBengali = settings.numeralStyle != NumeralStyle.ENGLISH,
            showWeekday = settings.showWeekday,
            showBangla = settings.showBanglaDate,
            showEnglish = settings.showEnglishDate,
            showHijri = settings.showHijriDate,
            format = settings.dateFormat
        )
        val size = (maxWidth * 0.056f).coerceIn(18f, 44f)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = settings.numeralColor.toInt()
            textAlign = Paint.Align.CENTER
            textSize = size
            typeface = resolveTypeface(context, ClockFontStyle.HIND_SILIGURI)
            setShadowLayer(4f, 0f, 1f, Color.argb(140, 0, 0, 0))
        }
        lines.forEachIndexed { idx, line ->
            paint.isFakeBoldText = idx == 0
            paint.color = if (idx == 0) settings.bezelColor.toInt() else adjustAlpha(settings.numeralColor.toInt(), 0.90f)
            canvas.drawText(line, cx, startY + idx * (size * 1.38f), paint)
        }
    }

    private fun adjustAlpha(color: Int, factor: Float): Int {
        val alpha = (Color.alpha(color) * factor.coerceIn(0f, 1f)).toInt().coerceIn(0, 255)
        return Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color))
    }

    private fun lighten(color: Int, amount: Float, alpha: Int = Color.alpha(color)): Int {
        val r = (Color.red(color) + (255 - Color.red(color)) * amount).toInt().coerceIn(0, 255)
        val g = (Color.green(color) + (255 - Color.green(color)) * amount).toInt().coerceIn(0, 255)
        val b = (Color.blue(color) + (255 - Color.blue(color)) * amount).toInt().coerceIn(0, 255)
        return Color.argb(alpha, r, g, b)
    }

    private fun darken(color: Int, amount: Float, alpha: Int = Color.alpha(color)): Int {
        val r = (Color.red(color) * (1f - amount)).toInt().coerceIn(0, 255)
        val g = (Color.green(color) * (1f - amount)).toInt().coerceIn(0, 255)
        val b = (Color.blue(color) * (1f - amount)).toInt().coerceIn(0, 255)
        return Color.argb(alpha, r, g, b)
    }
}
