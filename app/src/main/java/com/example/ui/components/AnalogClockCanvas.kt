package com.example.ui.components

import android.graphics.Bitmap
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import com.example.model.ClockSettings
import com.example.renderer.ClockBitmapRenderer
import kotlinx.coroutines.delay
import java.util.Calendar
import kotlin.math.min

/**
 * Live interactive Jetpack Compose Analog Clock powered by the exact same
 * high-precision ClockBitmapRenderer used in the Live Wallpaper and App Widgets,
 * ensuring 100% WYSIWYG parity across app, widgets, and wallpaper!
 */
@Composable
fun LiveAnalogClock(
    settings: ClockSettings,
    dialBitmap: Bitmap?,
    modifier: Modifier = Modifier,
    overrideCalendar: Calendar? = null,
    showSecondHand: Boolean = settings.showSecondHand,
    animateLive: Boolean = true,
) {
    val context = LocalContext.current
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(animateLive, settings.smoothSecondHand, overrideCalendar) {
        if (!animateLive || overrideCalendar != null) return@LaunchedEffect
        if (settings.smoothSecondHand) {
            while (true) {
                withFrameMillis {
                    nowMillis = System.currentTimeMillis()
                }
            }
        } else {
            while (true) {
                nowMillis = System.currentTimeMillis()
                val rem = 1000L - (nowMillis % 1000L)
                delay(rem.coerceAtLeast(100L))
            }
        }
    }

    // Smooth marquee animation clock (0f..1f looping at user speed)
    val speedDurationMs = (9500f / settings.marqueeSpeed.coerceIn(0.3f, 2.8f)).toInt().coerceIn(2500, 26000)
    val infinite = rememberInfiniteTransition(label = "marquee_loop")
    val marqueeFraction by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = speedDurationMs, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "marquee_fraction"
    )

    val cal = remember(nowMillis, overrideCalendar) {
        overrideCalendar ?: Calendar.getInstance().apply { timeInMillis = nowMillis }
    }

    Box(modifier = modifier.aspectRatio(1f)) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val radius = (min(size.width, size.height) / 2f) * 0.90f * settings.clockSizeScale.coerceIn(0.62f, 1.04f)
            val cx = size.width / 2f + settings.clockOffsetX * density
            val cy = size.height / 2f + settings.clockOffsetY * density

            drawIntoCanvas { composeCanvas ->
                ClockBitmapRenderer.drawClockOnCanvas(
                    context = context,
                    canvas = composeCanvas.nativeCanvas,
                    centerX = cx,
                    centerY = cy,
                    radius = radius,
                    settings = settings,
                    calendar = cal,
                    dialPhotoBitmap = dialBitmap,
                    marqueePhasePx = 0f,
                    marqueeFraction = if (settings.marqueeEnabled && settings.marqueeIsMoving) marqueeFraction else null,
                    showSecondHandOverride = showSecondHand,
                    smoothSeconds = settings.smoothSecondHand && animateLive && overrideCalendar == null
                )
            }
        }
    }
}
