package com.physics.wallpaper

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager

// ─────────────────────────────────────────────
//  مدير المستشعرات
//  يقرأ بيانات Accelerometer + Gyroscope
//  ويحوّلها إلى متجه جاذبية
// ─────────────────────────────────────────────
class SensorHandler(
    private val context: Context,
    private val onGravityChanged: (gx: Float, gy: Float) -> Unit
) : SensorEventListener {

    private val sensorManager =
        context.getSystemService(Context.SENSOR_SERVICE) as SensorManager

    private val accelerometer: Sensor? =
        sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    private val gyroscope: Sensor? =
        sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE)

    // قيم مُرشَّحة (Low-pass filter لتنعيم الحركة)
    private var filteredX = 0f
    private var filteredY = 0f
    private val ALPHA = 0.15f   // معامل الترشيح (منخفض = أبطأ وأسلس)

    // ─── تسجيل الاستماع للمستشعرات ───
    fun register() {
        accelerometer?.let {
            sensorManager.registerListener(
                this, it,
                SensorManager.SENSOR_DELAY_GAME   // 50 تحديث/ثانية
            )
        }
        gyroscope?.let {
            sensorManager.registerListener(
                this, it,
                SensorManager.SENSOR_DELAY_GAME
            )
        }
    }

    // ─── إلغاء الاستماع (عند Pause) ───
    fun unregister() {
        sensorManager.unregisterListener(this)
    }

    // ─── استقبال بيانات المستشعر ───
    override fun onSensorChanged(event: SensorEvent) {
        when (event.sensor.type) {
            Sensor.TYPE_ACCELEROMETER -> {
                // محور X = الجاذبية الأفقية (ميلان يمين/يسار)
                // محور Y = الجاذبية العمودية (ميلان أمام/خلف)
                // SensorManager.GRAVITY_EARTH = 9.81 m/s²
                // نُطبّع القيم بتقسيمها على 9.81
                val rawX = -event.values[0] / SensorManager.GRAVITY_EARTH
                val rawY = event.values[1] / SensorManager.GRAVITY_EARTH - 1f

                // Low-pass filter لتنعيم الاهتزازات
                filteredX = ALPHA * rawX + (1f - ALPHA) * filteredX
                filteredY = ALPHA * rawY + (1f - ALPHA) * filteredY

                // إرسال متجه الجاذبية للمحرك
                onGravityChanged(
                    filteredX.coerceIn(-1.5f, 1.5f),
                    filteredY.coerceIn(-1.5f, 1.5f)
                )
            }
            // Gyroscope بيانات إضافية (يمكن توسيعها مستقبلاً)
            Sensor.TYPE_GYROSCOPE -> { /* محجوز للاستخدام المستقبلي */ }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor, accuracy: Int) { /* لا يلزم */ }
}
