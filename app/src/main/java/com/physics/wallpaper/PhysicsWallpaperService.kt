package com.physics.wallpaper

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Handler
import android.os.Looper
import android.service.wallpaper.WallpaperService
import android.view.SurfaceHolder

// ─────────────────────────────────────────────
//  WallpaperService الرئيسي
//  يحتوي على حلقة اللعبة الكاملة:
//  Input → Physics → Render
// ─────────────────────────────────────────────
class PhysicsWallpaperService : WallpaperService() {

    override fun onCreateEngine(): Engine = PhysicsEngine()

    // ═══════════════════════════════════════════
    //  محرك الخلفية الحية
    // ═══════════════════════════════════════════
    inner class PhysicsEngine : Engine() {

        private val physics = com.physics.wallpaper.PhysicsEngine()
        private val renderer = WallpaperRenderer()
        private val handler = Handler(Looper.getMainLooper())

        private var screenW = 0f
        private var screenH = 0f
        private var isRunning = false
        private var isVisible = false

        // FPS التكيّفي حسب البطارية
        private var targetFpsMs = 16L   // 60 FPS افتراضياً
        private var batteryLevel = 100

        // مستشعر الجاذبية
        private lateinit var sensorHandler: SensorHandler

        // ─── مراقب البطارية ───
        private val batteryReceiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context, intent: Intent) {
                val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, 100)
                val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100)
                batteryLevel = (level * 100 / scale)
                // تقليل FPS عند البطارية المنخفضة
                targetFpsMs = when {
                    batteryLevel < 15 -> 100L   // 10 FPS
                    batteryLevel < 30 -> 50L    // 20 FPS
                    batteryLevel < 50 -> 33L    // 30 FPS
                    else              -> 16L    // 60 FPS
                }
            }
        }

        // ─── حلقة اللعبة (Game Loop) ───
        private val gameLoop = object : Runnable {
            override fun run() {
                if (!isRunning || !isVisible) return

                // ── مرحلة 1: Physics Step ──
                physics.step()

                // ── مرحلة 2: Render ──
                val holder = surfaceHolder
                val canvas = holder.lockCanvas() ?: run {
                    handler.postDelayed(this, targetFpsMs)
                    return
                }
                try {
                    renderer.draw(canvas, physics, screenW, screenH)
                } finally {
                    holder.unlockCanvasAndPost(canvas)
                }

                // جدولة الإطار التالي
                handler.postDelayed(this, targetFpsMs)
            }
        }

        // ─── إنشاء المحرك ───
        override fun onCreate(holder: SurfaceHolder) {
            super.onCreate(holder)

            // تهيئة المستشعر (Input Phase)
            sensorHandler = SensorHandler(applicationContext) { gx, gy ->
                physics.setGravity(gx * 1.2f, gy * 1.2f)
            }

            // تسجيل مراقب البطارية
            val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
            registerReceiver(batteryReceiver, filter)
        }

        // ─── تغيير حجم السطح ───
        override fun onSurfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
            super.onSurfaceChanged(holder, format, width, height)
            screenW = width.toFloat()
            screenH = height.toFloat()
            physics.resize(screenW, screenH)

            // تهيئة الجسيمات إذا كانت فارغة
            if (physics.particles.isEmpty()) {
                val prefs = getSharedPreferences("wallpaper_prefs", Context.MODE_PRIVATE)
                val count = prefs.getInt("particle_count", 18)
                physics.init(count)
            }
        }

        // ─── الخلفية ظاهرة (Foreground) ───
        override fun onVisibilityChanged(visible: Boolean) {
            isVisible = visible
            if (visible) {
                // استئناف المستشعرات والحلقة
                sensorHandler.register()
                startLoop()
            } else {
                // إيقاف كامل عند فتح تطبيق آخر
                stopLoop()
                sensorHandler.unregister()
            }
        }

        // ─── تدمير المحرك ───
        override fun onDestroy() {
            stopLoop()
            sensorHandler.unregister()
            try { unregisterReceiver(batteryReceiver) } catch (_: Exception) {}
            super.onDestroy()
        }

        // ─── تشغيل الحلقة ───
        private fun startLoop() {
            if (isRunning) return
            isRunning = true
            handler.post(gameLoop)
        }

        // ─── إيقاف الحلقة ───
        private fun stopLoop() {
            isRunning = false
            handler.removeCallbacks(gameLoop)
        }
    }
}
