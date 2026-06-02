package com.physics.wallpaper

import android.graphics.*
import kotlin.math.min

// ─────────────────────────────────────────────
//  محرك الرسم (Renderer)
//  يحوّل بيانات الفيزياء إلى رسوميات على Canvas
// ─────────────────────────────────────────────
class WallpaperRenderer {

    // ── أدوات الرسم ──
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val trailPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val bgPaint = Paint()

    // ── خلفية متدرجة ──
    private var bgGradient: LinearGradient? = null
    private var lastW = 0f
    private var lastH = 0f

    // ── نجوم الخلفية (ثابتة) ──
    private val stars = Array(80) {
        floatArrayOf(
            (Math.random() * 2000).toFloat(),
            (Math.random() * 4000).toFloat(),
            (0.4f + Math.random() * 1.4f).toFloat()
        )
    }

    // ─── إعداد التدرج عند تغيير الحجم ───
    private fun buildGradientIfNeeded(w: Float, h: Float) {
        if (w == lastW && h == lastH) return
        lastW = w
        lastH = h
        bgGradient = LinearGradient(
            0f, 0f, 0f, h,
            intArrayOf(0xFF0D1321.toInt(), 0xFF0F2035.toInt(), 0xFF0A0A22.toInt()),
            floatArrayOf(0f, 0.5f, 1f),
            Shader.TileMode.CLAMP
        )
    }

    // ─── رسم الإطار الكامل ───
    fun draw(canvas: Canvas, engine: PhysicsEngine, screenW: Float, screenH: Float) {
        buildGradientIfNeeded(screenW, screenH)

        // 1. رسم الخلفية
        drawBackground(canvas, screenW, screenH)

        // 2. رسم النجوم
        drawStars(canvas, screenW, screenH)

        // 3. رسم كل جسيم (Trail + الجسيم نفسه)
        for (particle in engine.particles) {
            drawTrail(canvas, particle)
            drawParticle(canvas, particle)
        }
    }

    // ─── رسم الخلفية المتدرجة ───
    private fun drawBackground(canvas: Canvas, w: Float, h: Float) {
        bgPaint.shader = bgGradient
        canvas.drawRect(0f, 0f, w, h, bgPaint)
    }

    // ─── رسم النجوم ───
    private fun drawStars(canvas: Canvas, w: Float, h: Float) {
        paint.style = Paint.Style.FILL
        for (star in stars) {
            val sx = star[0] % w
            val sy = star[1] % h
            val sr = star[2]
            paint.color = Color.argb(100, 255, 255, 255)
            canvas.drawCircle(sx, sy, sr, paint)
        }
    }

    // ─── رسم ذيل الجسيم (Trail) ───
    private fun drawTrail(canvas: Canvas, p: Particle) {
        val trail = p.trail
        if (trail.size < 2) return

        val baseColor = p.color
        val r = Color.red(baseColor)
        val g = Color.green(baseColor)
        val b = Color.blue(baseColor)

        for (i in 1 until trail.size) {
            val t = trail[i]
            val prev = trail[i - 1]
            val fraction = i.toFloat() / trail.size
            val alpha = (fraction * fraction * 160f).toInt().coerceIn(0, 255)
            val width = p.radius * 0.35f * fraction

            trailPaint.apply {
                style = Paint.Style.STROKE
                strokeWidth = width
                strokeCap = Paint.Cap.ROUND
                color = Color.argb(alpha, r, g, b)
            }
            canvas.drawLine(prev.x, prev.y, t.x, t.y, trailPaint)
        }
    }

    // ─── رسم الجسيم بتدرج شعاعي ───
    private fun drawParticle(canvas: Canvas, p: Particle) {
        val r = p.radius
        val baseColor = p.color

        // تدرج شعاعي من المركز
        val radialGrad = RadialGradient(
            p.x - r * 0.3f, p.y - r * 0.3f,  // مصدر الضوء (علوي يسار)
            r,
            intArrayOf(
                lighten(baseColor, 0.6f),
                baseColor,
                darken(baseColor, 0.5f)
            ),
            floatArrayOf(0f, 0.5f, 1f),
            Shader.TileMode.CLAMP
        )

        paint.apply {
            style = Paint.Style.FILL
            shader = radialGrad
        }
        canvas.drawCircle(p.x, p.y, r, paint)

        // حافة خارجية خفيفة
        paint.apply {
            shader = null
            style = Paint.Style.STROKE
            strokeWidth = 1.2f
            color = Color.argb(120, Color.red(baseColor), Color.green(baseColor), Color.blue(baseColor))
        }
        canvas.drawCircle(p.x, p.y, r, paint)

        // بريق صغير (Specular highlight)
        paint.apply {
            style = Paint.Style.FILL
            color = Color.argb(180, 255, 255, 255)
        }
        canvas.drawCircle(p.x - r * 0.32f, p.y - r * 0.32f, r * 0.18f, paint)
    }

    // ─── مساعدات الألوان ───
    private fun lighten(color: Int, factor: Float): Int {
        val r = (Color.red(color) + (255 - Color.red(color)) * factor).toInt().coerceIn(0, 255)
        val g = (Color.green(color) + (255 - Color.green(color)) * factor).toInt().coerceIn(0, 255)
        val b = (Color.blue(color) + (255 - Color.blue(color)) * factor).toInt().coerceIn(0, 255)
        return Color.argb(255, r, g, b)
    }

    private fun darken(color: Int, factor: Float): Int {
        val r = (Color.red(color) * (1f - factor)).toInt().coerceIn(0, 255)
        val g = (Color.green(color) * (1f - factor)).toInt().coerceIn(0, 255)
        val b = (Color.blue(color) * (1f - factor)).toInt().coerceIn(0, 255)
        return Color.argb(200, r, g, b)
    }
}
