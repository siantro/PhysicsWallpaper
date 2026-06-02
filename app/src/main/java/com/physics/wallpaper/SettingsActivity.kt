package com.physics.wallpaper

import android.app.WallpaperManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

// ─────────────────────────────────────────────
//  شاشة الإعدادات
//  تتيح للمستخدم ضبط عدد الجسيمات
//  وتفعيل الخلفية مباشرة
// ─────────────────────────────────────────────
class SettingsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        val prefs = getSharedPreferences("wallpaper_prefs", Context.MODE_PRIVATE)

        // ── شريط عدد الجسيمات ──
        val seekBar = findViewById<SeekBar>(R.id.seekbar_particles)
        val labelCount = findViewById<TextView>(R.id.label_particle_count)
        val savedCount = prefs.getInt("particle_count", 18)

        seekBar.max = 35
        seekBar.progress = savedCount - 5
        labelCount.text = savedCount.toString()

        seekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar, progress: Int, fromUser: Boolean) {
                val count = progress + 5
                labelCount.text = count.toString()
                prefs.edit().putInt("particle_count", count).apply()
            }
            override fun onStartTrackingTouch(sb: SeekBar) {}
            override fun onStopTrackingTouch(sb: SeekBar) {}
        })

        // ── زر تفعيل الخلفية ──
        val btnActivate = findViewById<Button>(R.id.btn_activate)
        btnActivate.setOnClickListener {
            val intent = Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER).apply {
                putExtra(
                    WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT,
                    ComponentName(this@SettingsActivity, PhysicsWallpaperService::class.java)
                )
            }
            startActivity(intent)
        }
    }
}
