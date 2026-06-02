package com.physics.wallpaper

import kotlin.math.sqrt

// ─────────────────────────────────────────────
//  متجه ثنائي الأبعاد
// ─────────────────────────────────────────────
data class Vec2(var x: Float = 0f, var y: Float = 0f) {
    operator fun plus(other: Vec2) = Vec2(x + other.x, y + other.y)
    operator fun minus(other: Vec2) = Vec2(x - other.x, y - other.y)
    operator fun times(s: Float) = Vec2(x * s, y * s)
    fun dot(other: Vec2) = x * other.x + y * other.y
    fun length() = sqrt(x * x + y * y)
    fun normalized(): Vec2 {
        val len = length()
        return if (len > 0f) Vec2(x / len, y / len) else Vec2()
    }
    fun set(ox: Float, oy: Float) { x = ox; y = oy }
}

// ─────────────────────────────────────────────
//  نقطة Trail (ذيل الجسيم)
// ─────────────────────────────────────────────
data class TrailPoint(val x: Float, val y: Float, val alpha: Float)

// ─────────────────────────────────────────────
//  جسيم فيزيائي
// ─────────────────────────────────────────────
class Particle(
    var x: Float,
    var y: Float,
    val radius: Float,
    val color: Int,
    val mass: Float = radius * 0.5f,
    val restitution: Float = 0.65f + Math.random().toFloat() * 0.25f
) {
    val velocity = Vec2(
        (Math.random().toFloat() - 0.5f) * 2f,
        (Math.random().toFloat() - 0.5f) * 2f
    )

    val trail = ArrayDeque<TrailPoint>(TRAIL_MAX)

    companion object {
        const val TRAIL_MAX = 16
        const val MAX_SPEED = 14f
        const val DAMPING = 0.994f
    }

    // ─── تحديث الفيزياء لإطار واحد ───
    fun update(gravity: Vec2, screenW: Float, screenH: Float) {
        // تطبيق الجاذبية
        velocity.x += gravity.x * 0.6f
        velocity.y += gravity.y * 0.6f

        // تطبيق المقاومة (Drag)
        velocity.x *= DAMPING
        velocity.y *= DAMPING

        // تحديد السرعة القصوى
        val spd = velocity.length()
        if (spd > MAX_SPEED) {
            velocity.x = velocity.x / spd * MAX_SPEED
            velocity.y = velocity.y / spd * MAX_SPEED
        }

        // تحديث الموضع
        x += velocity.x
        y += velocity.y

        // إضافة نقطة Trail
        trail.addLast(TrailPoint(x, y, 1f))
        if (trail.size > TRAIL_MAX) trail.removeFirst()

        // ─── اكتشاف التصادم مع الحواف ───
        if (x - radius < 0f) {
            x = radius
            velocity.x = Math.abs(velocity.x) * restitution
        }
        if (x + radius > screenW) {
            x = screenW - radius
            velocity.x = -Math.abs(velocity.x) * restitution
        }
        if (y - radius < 0f) {
            y = radius
            velocity.y = Math.abs(velocity.y) * restitution
        }
        if (y + radius > screenH) {
            y = screenH - radius
            velocity.y = -Math.abs(velocity.y) * restitution
        }
    }
}
