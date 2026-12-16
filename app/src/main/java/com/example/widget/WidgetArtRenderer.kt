package com.example.widget

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import com.example.model.GlassTintPreset
import com.example.model.WeatherConditionType
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

object WidgetArtRenderer {

    fun renderDynamicLiquidGlassBackdrop(
        condition: WeatherConditionType?,
        tint: GlassTintPreset,
        isDark: Boolean,
        dynamicWeather: Boolean,
        opacity: Float,
        isWindy: Boolean = false,
        widthPx: Int = 720,
        heightPx: Int = 460,
        cornerRadiusPx: Float = 52f
    ): Bitmap {
        val safeW = widthPx.coerceIn(260, 1024)
        val safeH = heightPx.coerceIn(180, 1024)
        val bmp = Bitmap.createBitmap(safeW, safeH, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val w = safeW.toFloat()
        val h = safeH.toFloat()
        val inset = 2.5f
        val maxCorner = (minOf(w, h) * 0.22f).coerceAtLeast(24f)
        val corner = cornerRadiusPx.coerceIn(24f, maxCorner)
        val rect = RectF(inset, inset, w - inset, h - inset)

        val alphaScale = if (isDark) {
            (0.86f + opacity * 0.25f).coerceIn(0.86f, 0.98f)
        } else {
            (0.78f + opacity * 0.42f).coerceIn(0.80f, 0.96f)
        }
        val aTop = (255 * alphaScale).toInt()
        val aBot = (255 * (alphaScale * 0.97f)).toInt()

        val (cTop, cBot, cAccent) = if (dynamicWeather && condition != null) {
            if (isDark) {
                when {
                    condition == WeatherConditionType.THUNDERSTORM -> Triple(
                        Color.argb(aTop, 8, 42, 68),
                        Color.argb(aBot, 4, 21, 36),
                        Color.argb(95, 134, 156, 255)
                    )
                    condition == WeatherConditionType.RAIN || condition == WeatherConditionType.DRIZZLE -> Triple(
                        Color.argb(aTop, 7, 56, 86),
                        Color.argb(aBot, 4, 28, 45),
                        Color.argb(96, 107, 212, 255)
                    )
                    condition == WeatherConditionType.SNOW -> Triple(
                        Color.argb(aTop, 12, 68, 102),
                        Color.argb(aBot, 5, 34, 54),
                        Color.argb(96, 206, 236, 255)
                    )
                    isWindy -> Triple(
                        Color.argb(aTop, 7, 66, 98),
                        Color.argb(aBot, 4, 30, 48),
                        Color.argb(96, 107, 212, 255)
                    )
                    condition == WeatherConditionType.CLEAR_DAY -> Triple(
                        Color.argb(aTop, 8, 72, 110),
                        Color.argb(aBot, 4, 32, 52),
                        Color.argb(92, 255, 212, 40)
                    )
                    condition == WeatherConditionType.CLEAR_NIGHT -> Triple(
                        Color.argb(aTop, 5, 39, 64),
                        Color.argb(aBot, 3, 20, 34),
                        Color.argb(88, 126, 214, 255)
                    )
                    else -> Triple(
                        Color.argb(aTop, 7, 62, 95),
                        Color.argb(aBot, 4, 29, 47),
                        Color.argb(88, 107, 212, 255)
                    )
                }
            } else {
                when {
                    condition == WeatherConditionType.CLEAR_DAY -> Triple(
                        Color.argb(aTop, 236, 248, 255),
                        Color.argb(aBot, 198, 230, 250),
                        Color.argb(96, 255, 206, 36)
                    )
                    condition == WeatherConditionType.RAIN || condition == WeatherConditionType.DRIZZLE -> Triple(
                        Color.argb(aTop, 224, 241, 254),
                        Color.argb(aBot, 184, 216, 242),
                        Color.argb(90, 20, 122, 186)
                    )
                    condition == WeatherConditionType.THUNDERSTORM -> Triple(
                        Color.argb(aTop, 228, 234, 250),
                        Color.argb(aBot, 192, 205, 236),
                        Color.argb(90, 82, 102, 202)
                    )
                    isWindy -> Triple(
                        Color.argb(aTop, 228, 246, 255),
                        Color.argb(aBot, 192, 224, 244),
                        Color.argb(90, 26, 142, 204)
                    )
                    else -> Triple(
                        Color.argb(aTop, 236, 247, 255),
                        Color.argb(aBot, 202, 228, 246),
                        Color.argb(110, 107, 212, 255)
                    )
                }
            }
        } else {
            if (isDark) {
                when (tint) {
                    GlassTintPreset.LIQUID_CRYSTAL -> Triple(
                        Color.argb(aTop, 7, 64, 98),
                        Color.argb(aBot, 4, 28, 46),
                        Color.argb(88, 107, 212, 255)
                    )
                    GlassTintPreset.WARM_DAWN -> Triple(
                        Color.argb(aTop, 9, 68, 104),
                        Color.argb(aBot, 4, 30, 49),
                        Color.argb(88, 255, 212, 40)
                    )
                    GlassTintPreset.DEEP_SLATE -> Triple(
                        Color.argb(aTop, 5, 44, 70),
                        Color.argb(aBot, 3, 21, 35),
                        Color.argb(82, 107, 212, 255)
                    )
                    GlassTintPreset.CRISP_MIST -> Triple(
                        Color.argb(aTop, 8, 68, 102),
                        Color.argb(aBot, 4, 32, 51),
                        Color.argb(88, 166, 226, 255)
                    )
                }
            } else {
                Triple(
                    Color.argb(aTop, 236, 247, 255),
                    Color.argb(aBot, 200, 228, 246),
                    Color.argb(115, 107, 212, 255)
                )
            }
        }

        val clipPath = Path().apply { addRoundRect(rect, corner, corner, Path.Direction.CW) }
        canvas.save()
        canvas.clipPath(clipPath)

        // Base liquid frosted gradient
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, 0f, w * 0.22f, h, cTop, cBot, Shader.TileMode.CLAMP)
        }
        canvas.drawRect(rect, bgPaint)

        // Subtle diagonal liquid specular sheen (restrained in dark mode so obsidian stays pitch-dark)
        val causticPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                w * 0.18f, h * 0.10f, w * 0.58f,
                intArrayOf(Color.argb(if (isDark) 26 else 120, 255, 255, 255), Color.TRANSPARENT),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(rect, causticPaint)

        // Ambient weather accent bloom in upper-right
        val accentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                w * 0.80f, h * 0.22f, w * 0.45f,
                intArrayOf(cAccent, Color.TRANSPARENT),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(rect, accentPaint)

        // Weather-specific ambient texture inside the glass (Wind, Rain, Snow, Night)
        if (dynamicWeather && condition != null) {
            if (isWindy) {
                val windP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    color = if (isDark) Color.argb(78, 165, 224, 255) else Color.argb(72, 29, 116, 197)
                    strokeWidth = 3.2f
                    strokeCap = Paint.Cap.ROUND
                }
                for (i in 0..5) {
                    val yBase = h * (0.14f + i * 0.15f)
                    val xStart = w * (0.04f + (i % 3) * 0.12f)
                    val span = w * (0.36f + (i % 2) * 0.14f)
                    val wave = Path().apply {
                        moveTo(xStart, yBase)
                        cubicTo(
                            xStart + span * 0.35f, yBase - 14f,
                            xStart + span * 0.65f, yBase + 14f,
                            xStart + span, yBase - 4f
                        )
                    }
                    canvas.drawPath(wave, windP)
                }
            }
            when (condition) {
                WeatherConditionType.RAIN, WeatherConditionType.DRIZZLE, WeatherConditionType.SHOWERS_SUN, WeatherConditionType.THUNDERSTORM -> {
                    val streakP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = if (isDark) Color.argb(85, 130, 204, 255) else Color.argb(65, 29, 116, 197)
                        strokeWidth = 3f
                        strokeCap = Paint.Cap.ROUND
                    }
                    for (i in 0..18) {
                        val sx = w * (((i * 73 + 17) % 95) / 100f + 0.02f)
                        val sy = h * (((i * 41 + 11) % 85) / 100f)
                        canvas.drawLine(sx, sy, sx - 16f, sy + 44f, streakP)
                    }
                }
                WeatherConditionType.SNOW -> {
                    val flakeP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = if (isDark) Color.argb(150, 240, 248, 255) else Color.argb(170, 255, 255, 255)
                    }
                    for (i in 0..20) {
                        val sx = w * (((i * 61 + 13) % 94) / 100f + 0.03f)
                        val sy = h * (((i * 37 + 19) % 90) / 100f + 0.04f)
                        canvas.drawCircle(sx, sy, 3.2f + (i % 3) * 1.5f, flakeP)
                    }
                }
                WeatherConditionType.CLEAR_NIGHT, WeatherConditionType.PARTLY_CLOUDY_NIGHT -> {
                    val starP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = if (isDark) Color.argb(160, 255, 255, 255) else Color.argb(110, 62, 104, 184)
                    }
                    for (i in 0..16) {
                        val sx = w * (((i * 83 + 9) % 94) / 100f + 0.03f)
                        val sy = h * (((i * 29 + 11) % 68) / 100f + 0.04f)
                        canvas.drawCircle(sx, sy, 2.0f + (i % 2) * 1.4f, starP)
                    }
                }
                else -> Unit
            }
        }

        canvas.restore()

        // Smooth circular prismatic glass border stroke (no sharp turns!)
        val rimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 3.0f
            shader = LinearGradient(
                0f, 0f, w, h,
                intArrayOf(
                    Color.argb(if (isDark) 115 else 245, 255, 255, 255),
                    Color.argb(if (isDark) 36 else 115, 255, 255, 255),
                    cAccent
                ),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(rect, corner, corner, rimPaint)
        return bmp
    }

    fun renderWeatherIcon(condition: WeatherConditionType, sizePx: Int): Bitmap {
        val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val w = sizePx.toFloat()
        val h = sizePx.toFloat()

        when (condition) {
            WeatherConditionType.CLEAR_DAY -> {
                drawSun(canvas, w * 0.50f, h * 0.50f, w * 0.30f)
            }
            WeatherConditionType.CLEAR_NIGHT -> {
                drawMoon(canvas, w * 0.50f, h * 0.50f, w * 0.27f)
            }
            WeatherConditionType.PARTLY_CLOUDY_DAY -> {
                drawSun(canvas, w * 0.36f, h * 0.34f, w * 0.24f)
                drawCloud(canvas, w * 0.56f, h * 0.72f, w * 0.48f)
            }
            WeatherConditionType.PARTLY_CLOUDY_NIGHT -> {
                drawMoon(canvas, w * 0.35f, h * 0.33f, w * 0.21f)
                drawCloud(canvas, w * 0.56f, h * 0.73f, w * 0.48f)
            }
            WeatherConditionType.SHOWERS_SUN -> {
                drawSun(canvas, w * 0.35f, h * 0.31f, w * 0.24f)
                drawRain(canvas, w * 0.35f, h * 0.67f, w * 0.42f, h * 0.22f, Color.argb(190, 226, 241, 255))
                drawCloud(canvas, w * 0.56f, h * 0.67f, w * 0.48f)
            }
            WeatherConditionType.OVERCAST, WeatherConditionType.FOG -> {
                drawCloud(canvas, w * 0.42f, h * 0.56f, w * 0.36f)
                drawCloud(canvas, w * 0.56f, h * 0.74f, w * 0.48f)
            }
            WeatherConditionType.DRIZZLE, WeatherConditionType.RAIN -> {
                drawRain(canvas, w * 0.26f, h * 0.65f, w * 0.48f, h * 0.23f, Color.argb(220, 100, 181, 246))
                drawCloud(canvas, w * 0.50f, h * 0.64f, w * 0.52f)
            }
            WeatherConditionType.SNOW -> {
                drawCloud(canvas, w * 0.50f, h * 0.62f, w * 0.50f)
                val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
                canvas.drawCircle(w * 0.35f, h * 0.77f, w * 0.04f, p)
                canvas.drawCircle(w * 0.50f, h * 0.83f, w * 0.04f, p)
                canvas.drawCircle(w * 0.65f, h * 0.77f, w * 0.04f, p)
            }
            WeatherConditionType.THUNDERSTORM -> {
                drawCloud(canvas, w * 0.50f, h * 0.62f, w * 0.52f)
                val bolt = Path().apply {
                    moveTo(w * 0.53f, h * 0.55f)
                    lineTo(w * 0.42f, h * 0.74f)
                    lineTo(w * 0.51f, h * 0.74f)
                    lineTo(w * 0.46f, h * 0.92f)
                    lineTo(w * 0.61f, h * 0.70f)
                    lineTo(w * 0.53f, h * 0.70f)
                    close()
                }
                val boltPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(247, 185, 64) }
                canvas.drawPath(bolt, boltPaint)
            }
        }
        return bmp
    }

    fun renderUvGauge(uvIndex: Double, sizePx: Int): Bitmap {
        val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val normalized = (uvIndex / 11.0).toFloat().coerceIn(0.06f, 1f)
        val strokeW = sizePx * 0.12f
        val pad = strokeW * 1.15f
        val rect = RectF(pad, pad, sizePx - pad, sizePx - pad)

        val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = strokeW
            strokeCap = Paint.Cap.ROUND
            color = Color.argb(72, 255, 255, 255)
        }
        canvas.drawArc(rect, 150f, 240f, false, trackPaint)

        val activePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = strokeW
            strokeCap = Paint.Cap.ROUND
            shader = LinearGradient(
                pad, 0f, sizePx - pad, 0f,
                intArrayOf(Color.rgb(226, 241, 255), Color.rgb(255, 216, 115), Color.rgb(247, 185, 64)),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawArc(rect, 150f, 240f * normalized, false, activePaint)

        val cx = sizePx / 2f
        val cy = sizePx / 2f
        val angleRad = (150f + 240f * normalized) * (PI / 180.0)
        val len = rect.width() * 0.36f
        val needlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            strokeWidth = strokeW * 0.55f
            strokeCap = Paint.Cap.ROUND
        }
        canvas.drawLine(
            cx,
            cy,
            cx + (cos(angleRad) * len).toFloat(),
            cy + (sin(angleRad) * len).toFloat(),
            needlePaint
        )
        canvas.drawCircle(cx, cy, strokeW * 0.55f, needlePaint)
        return bmp
    }

    fun renderTempRangeBar(
        dayLow: Double,
        dayHigh: Double,
        weekLow: Double,
        weekHigh: Double,
        isRainy: Boolean,
        widthPx: Int,
        heightPx: Int
    ): Bitmap {
        val bmp = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val span = (weekHigh - weekLow).coerceAtLeast(1.0)
        val startFrac = ((dayLow - weekLow) / span).toFloat().coerceIn(0f, 0.84f)
        val endFrac = ((dayHigh - weekLow) / span).toFloat().coerceIn(startFrac + 0.14f, 1f)

        val trackH = heightPx * 0.65f
        val yTop = (heightPx - trackH) / 2f
        val radius = trackH / 2f

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(65, 255, 255, 255) }
        canvas.drawRoundRect(RectF(0f, yTop, widthPx.toFloat(), yTop + trackH), radius, radius, bgPaint)

        val left = widthPx * startFrac
        val right = (widthPx * endFrac).coerceAtLeast(left + trackH * 1.5f).coerceAtMost(widthPx.toFloat())
        val barPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                left, 0f, right, 0f,
                if (isRainy) Color.rgb(100, 181, 246) else Color.rgb(247, 185, 64),
                if (isRainy) Color.rgb(226, 241, 255) else Color.rgb(255, 224, 130),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(RectF(left, yTop, right, yTop + trackH), radius, radius, barPaint)

        val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (isRainy) Color.rgb(226, 241, 255) else Color.rgb(255, 224, 130)
        }
        val dotR = heightPx * 0.48f
        canvas.drawCircle(right.coerceAtMost(widthPx - dotR), heightPx / 2f, dotR, dotPaint)
        return bmp
    }

    private fun drawSun(canvas: Canvas, cx: Float, cy: Float, radius: Float) {
        val haloPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                cx, cy, radius * 1.6f,
                intArrayOf(Color.argb(145, 255, 216, 115), Color.argb(0, 247, 185, 64)),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(cx, cy, radius * 1.6f, haloPaint)

        val sunPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                cx - radius * 0.25f, cy - radius * 0.25f, radius * 1.3f,
                intArrayOf(Color.rgb(255, 242, 178), Color.rgb(247, 185, 64), Color.rgb(239, 140, 36)),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(cx, cy, radius, sunPaint)
    }

    private fun drawMoon(canvas: Canvas, cx: Float, cy: Float, radius: Float) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                cx - radius, cy - radius, cx + radius, cy + radius,
                Color.rgb(248, 250, 252), Color.rgb(180, 205, 228),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(cx, cy, radius, paint)
    }

    private fun drawCloud(canvas: Canvas, centerX: Float, bottomY: Float, scale: Float) {
        val cw = scale * 1.45f
        val ch = scale * 0.84f
        val left = centerX - cw / 2f
        val baseR = ch * 0.34f

        val path = Path().apply {
            moveTo(left + baseR, bottomY)
            lineTo(left + cw - baseR, bottomY)
            cubicTo(
                left + cw + baseR * 0.15f, bottomY,
                left + cw + baseR * 0.12f, bottomY - baseR * 1.95f,
                left + cw - baseR * 1.05f, bottomY - baseR * 1.85f
            )
            cubicTo(
                left + cw - baseR * 1.25f, bottomY - ch * 1.22f,
                left + baseR * 1.10f, bottomY - ch * 1.22f,
                left + baseR * 0.92f, bottomY - baseR * 1.70f
            )
            cubicTo(
                left - baseR * 0.18f, bottomY - baseR * 1.70f,
                left - baseR * 0.18f, bottomY,
                left + baseR, bottomY
            )
            close()
        }

        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, bottomY - ch, 0f, bottomY,
                intArrayOf(
                    Color.argb(228, 255, 255, 255),
                    Color.argb(185, 220, 232, 242),
                    Color.argb(165, 180, 198, 214)
                ),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawPath(path, fillPaint)

        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = (scale * 0.036f).coerceAtLeast(1.8f)
            color = Color.argb(230, 255, 255, 255)
        }
        canvas.drawPath(path, strokePaint)
    }

    private fun drawRain(
        canvas: Canvas,
        startX: Float,
        startY: Float,
        width: Float,
        streakLen: Float,
        color: Int
    ) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            strokeWidth = (width * 0.10f).coerceIn(2.2f, 5.5f)
            strokeCap = Paint.Cap.ROUND
        }
        val count = 4
        val step = width / (count - 1).coerceAtLeast(1)
        for (i in 0 until count) {
            val sx = startX + i * step
            val sy = startY + if (i % 2 == 1) streakLen * 0.14f else 0f
            canvas.drawLine(sx, sy, sx - streakLen * 0.34f, sy + streakLen, paint)
        }
    }
}
