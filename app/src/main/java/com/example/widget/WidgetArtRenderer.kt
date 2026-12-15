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
        widthPx: Int = 720,
        heightPx: Int = 440
    ): Bitmap {
        val bmp = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val w = widthPx.toFloat()
        val h = heightPx.toFloat()
        val corner = 52f
        val rect = RectF(2f, 2f, w - 2f, h - 2f)

        val alphaScale = if (isDark) {
            (0.42f + opacity * 1.15f).coerceIn(0.45f, 0.92f)
        } else {
            (0.68f + opacity * 0.65f).coerceIn(0.72f, 0.95f)
        }
        val aTop = (255 * alphaScale).toInt()
        val aBot = (255 * (alphaScale * 0.88f)).toInt()

        val (cTop, cBot, cAccent) = if (dynamicWeather && condition != null) {
            if (isDark) {
                when (condition) {
                    WeatherConditionType.CLEAR_DAY -> Triple(
                        Color.argb(aTop, 232, 198, 152),
                        Color.argb(aBot, 54, 68, 82),
                        Color.argb(95, 255, 216, 115)
                    )
                    WeatherConditionType.CLEAR_NIGHT -> Triple(
                        Color.argb(aTop, 36, 56, 92),
                        Color.argb(aBot, 14, 22, 38),
                        Color.argb(85, 181, 212, 255)
                    )
                    WeatherConditionType.RAIN, WeatherConditionType.DRIZZLE -> Triple(
                        Color.argb(aTop, 96, 138, 170),
                        Color.argb(aBot, 22, 42, 62),
                        Color.argb(95, 100, 181, 246)
                    )
                    WeatherConditionType.THUNDERSTORM -> Triple(
                        Color.argb(aTop, 82, 72, 128),
                        Color.argb(aBot, 20, 20, 44),
                        Color.argb(110, 140, 158, 255)
                    )
                    WeatherConditionType.SNOW -> Triple(
                        Color.argb(aTop, 195, 218, 238),
                        Color.argb(aBot, 60, 82, 104),
                        Color.argb(110, 240, 248, 255)
                    )
                    else -> Triple(
                        Color.argb(aTop, 214, 204, 194),
                        Color.argb(aBot, 38, 52, 66),
                        Color.argb(85, 255, 236, 196)
                    )
                }
            } else {
                when (condition) {
                    WeatherConditionType.CLEAR_DAY -> Triple(
                        Color.argb(aTop, 255, 249, 238),
                        Color.argb(aBot, 246, 224, 192),
                        Color.argb(110, 247, 185, 64)
                    )
                    WeatherConditionType.RAIN, WeatherConditionType.DRIZZLE -> Triple(
                        Color.argb(aTop, 234, 245, 254),
                        Color.argb(aBot, 192, 218, 240),
                        Color.argb(90, 29, 116, 197)
                    )
                    WeatherConditionType.THUNDERSTORM -> Triple(
                        Color.argb(aTop, 236, 232, 248),
                        Color.argb(aBot, 202, 195, 234),
                        Color.argb(95, 93, 77, 196)
                    )
                    else -> Triple(
                        Color.argb(aTop, 252, 253, 255),
                        Color.argb(aBot, 218, 230, 242),
                        Color.argb(115, 255, 255, 255)
                    )
                }
            }
        } else {
            if (isDark) {
                when (tint) {
                    GlassTintPreset.LIQUID_CRYSTAL -> Triple(
                        Color.argb(aTop, 196, 218, 236),
                        Color.argb(aBot, 34, 52, 70),
                        Color.argb(95, 226, 241, 255)
                    )
                    GlassTintPreset.WARM_DAWN -> Triple(
                        Color.argb(aTop, 226, 212, 198),
                        Color.argb(aBot, 40, 52, 62),
                        Color.argb(90, 255, 226, 175)
                    )
                    GlassTintPreset.DEEP_SLATE -> Triple(
                        Color.argb(aTop, 36, 54, 70),
                        Color.argb(aBot, 14, 22, 30),
                        Color.argb(80, 100, 181, 246)
                    )
                    GlassTintPreset.CRISP_MIST -> Triple(
                        Color.argb(aTop, 190, 214, 234),
                        Color.argb(aBot, 36, 54, 72),
                        Color.argb(95, 226, 241, 255)
                    )
                }
            } else {
                Triple(
                    Color.argb(aTop, 252, 253, 255),
                    Color.argb(aBot, 218, 232, 244),
                    Color.argb(130, 255, 255, 255)
                )
            }
        }

        val clipPath = Path().apply { addRoundRect(rect, corner, corner, Path.Direction.CW) }
        canvas.save()
        canvas.clipPath(clipPath)

        // Base liquid frosted gradient
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, 0f, w * 0.25f, h, cTop, cBot, Shader.TileMode.CLAMP)
        }
        canvas.drawRect(rect, bgPaint)

        // Diagonal liquid caustic specular highlight
        val causticPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                w * 0.20f, h * 0.12f, w * 0.65f,
                intArrayOf(Color.argb(if (isDark) 62 else 130, 255, 255, 255), Color.TRANSPARENT),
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

        // Weather-specific ambient texture inside the glass
        if (dynamicWeather && condition != null) {
            when (condition) {
                WeatherConditionType.RAIN, WeatherConditionType.DRIZZLE, WeatherConditionType.SHOWERS_SUN, WeatherConditionType.THUNDERSTORM -> {
                    val streakP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = if (isDark) Color.argb(60, 160, 215, 255) else Color.argb(55, 29, 116, 197)
                        strokeWidth = 3f
                        strokeCap = Paint.Cap.ROUND
                    }
                    for (i in 0..14) {
                        val sx = w * (((i * 73 + 17) % 95) / 100f + 0.02f)
                        val sy = h * (((i * 41 + 11) % 85) / 100f)
                        canvas.drawLine(sx, sy, sx - 14f, sy + 42f, streakP)
                    }
                }
                WeatherConditionType.SNOW -> {
                    val flakeP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(135, 255, 255, 255) }
                    for (i in 0..16) {
                        val sx = w * (((i * 61 + 13) % 94) / 100f + 0.03f)
                        val sy = h * (((i * 37 + 19) % 90) / 100f + 0.04f)
                        canvas.drawCircle(sx, sy, 3.5f + (i % 3) * 1.5f, flakeP)
                    }
                }
                WeatherConditionType.CLEAR_NIGHT, WeatherConditionType.PARTLY_CLOUDY_NIGHT -> {
                    val starP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = if (isDark) Color.argb(145, 255, 255, 255) else Color.argb(110, 62, 104, 184)
                    }
                    for (i in 0..14) {
                        val sx = w * (((i * 83 + 9) % 94) / 100f + 0.03f)
                        val sy = h * (((i * 29 + 11) % 68) / 100f + 0.04f)
                        canvas.drawCircle(sx, sy, 2.2f + (i % 2) * 1.4f, starP)
                    }
                }
                else -> Unit
            }
        }

        canvas.restore()

        // Prismatic luminous glass border stroke
        val rimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 3.2f
            shader = LinearGradient(
                0f, 0f, w, h,
                intArrayOf(
                    Color.argb(if (isDark) 190 else 245, 255, 255, 255),
                    Color.argb(if (isDark) 55 else 115, 255, 255, 255),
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
