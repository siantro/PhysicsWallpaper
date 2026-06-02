package com.physics.wallpaper

import kotlin.math.sqrt

// ─────────────────────────────────────────────
//  محرك الفيزياء الرئيسي
//  يدير كل الجسيمات ويحسب التصادمات بينها
// ─────────────────────────────────────────────
class PhysicsEngine(
    private var screenW: Float = 1080f,
    private var screenH: Float = 1920f
) {
    val particles = mutableListOf<Particle>()
    val gravity = Vec2(0f, 0.4f)

    // ─── تهيئة الجسيمات ───
    fun init(count: Int) {
        particles.clear()
        val colors = intArrayOf(
            0xFF63B3ED.toInt(),  // أزرق فاتح
            0xFF9B59B6.toInt(),  // بنفسجي
            0xFF1ABC9C.toInt(),  // فيروزي
            0xFFF39C12.toInt(),  // برتقالي ذهبي
            0xFFE74C3C.toInt(),  // أحمر
            0xFF2ECC71.toInt(),  // أخضر
            0xFFE91E8C.toInt(),  // وردي
            0xFF00BCD4.toInt(),  // سماوي
        )
        repeat(count) { i ->
            val r = 14f + (Math.random() * 22f).toFloat()
            val color = colors[i % colors.size]
            particles.add(
                Particle(
                    x = r + (Math.random() * (screenW - 2 * r)).toFloat(),
                    y = r + (Math.random() * (screenH * 0.6f - 2 * r)).toFloat(),
                    radius = r,
                    color = color
                )
            )
        }
    }

    // ─── خطوة الفيزياء الكاملة لإطار واحد ───
    fun step() {
        // تحديث كل جسيم منفرداً
        for (p in particles) {
            p.update(gravity, screenW, screenH)
        }
        // اكتشاف وحل التصادمات بين الجسيمات
        resolveCollisions()
    }

    // ─── اكتشاف التصادم بين الجسيمات (Broad + Narrow Phase) ───
    private fun resolveCollisions() {
        val n = particles.size
        for (i in 0 until n - 1) {
            for (j in i + 1 until n) {
                val a = particles[i]
                val b = particles[j]

                val dx = b.x - a.x
                val dy = b.y - a.y
                val distSq = dx * dx + dy * dy
                val minDist = a.radius + b.radius

                // Broad phase: تحقق سريع بدون sqrt
                if (distSq >= minDist * minDist) continue

                // Narrow phase: حساب دقيق
                val dist = sqrt(distSq)
                if (dist == 0f) continue

                // متجه الاتجاه الطبيعي بين الجسيمين
                val nx = dx / dist
                val ny = dy / dist

                // فصل الجسيمين لمنع التداخل
                val overlap = (minDist - dist) * 0.5f
                val totalMass = a.mass + b.mass
                val aRatio = b.mass / totalMass
                val bRatio = a.mass / totalMass

                a.x -= nx * overlap * aRatio
                a.y -= ny * overlap * aRatio
                b.x += nx * overlap * bRatio
                b.y += ny * overlap * bRatio

                // حساب نقل الزخم (Impulse Resolution)
                val dvx = b.velocity.x - a.velocity.x
                val dvy = b.velocity.y - a.velocity.y
                val dotProduct = dvx * nx + dvy * ny

                // لا نعالج إذا كانا يتباعدان
                if (dotProduct > 0f) continue

                val e = minOf(a.restitution, b.restitution)
                val impulse = (-(1f + e) * dotProduct) / (1f / a.mass + 1f / b.mass)

                a.velocity.x -= (impulse / a.mass) * nx
                a.velocity.y -= (impulse / a.mass) * ny
                b.velocity.x += (impulse / b.mass) * nx
                b.velocity.y += (impulse / b.mass) * ny
            }
        }
    }

    // ─── تحديث حجم الشاشة عند الدوران ───
    fun resize(w: Float, h: Float) {
        screenW = w
        screenH = h
        // إعادة تقييد مواضع الجسيمات داخل الشاشة الجديدة
        for (p in particles) {
            p.x = p.x.coerceIn(p.radius, w - p.radius)
            p.y = p.y.coerceIn(p.radius, h - p.radius)
        }
    }

    // ─── تطبيق متجه الجاذبية من المستشعرات ───
    fun setGravity(gx: Float, gy: Float) {
        gravity.set(gx.coerceIn(-2f, 2f), gy.coerceIn(-2f, 2f))
    }
}
