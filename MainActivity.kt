package com.pocket.launcher

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    private val bedrockPackage = "com.mojang.minecraftpe"
    private lateinit var zoomSwitch: Switch
    private var ignoreZoomChange = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        try {
            val prefs = getSharedPreferences("pocket_client_prefs", MODE_PRIVATE)

            val root = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(48, 80, 48, 48)
                setBackgroundColor(0xFF101318.toInt())
            }

            val title = TextView(this).apply {
                text = "POCKET CLIENT"
                textSize = 26f
                setTextColor(0xFFFFFFFF.toInt())
                setPadding(0, 0, 0, 12)
            }

            val subtitle = TextView(this).apply {
                text = "Bedrock Edition Utility Launcher (v1.0)"
                textSize = 14f
                setTextColor(0xFF9AA4B2.toInt())
                setPadding(0, 0, 0, 36)
            }

            val fullbrightSwitch = Switch(this).apply {
                text = "  Fullbright Toggle"
                textSize = 18f
                setTextColor(0xFFFFFFFF.toInt())
                isChecked = prefs.getBoolean("fullbright_enabled", false)
                setPadding(0, 16, 0, 24)
                setOnCheckedChangeListener { _, isChecked ->
                    prefs.edit().putBoolean("fullbright_enabled", isChecked).apply()
                    val msg = if (isChecked) {
                        "Fullbright ON — Apply your Fullbright pack in Bedrock Global Resources"
                    } else {
                        "Fullbright OFF"
                    }
                    Toast.makeText(this@MainActivity, msg, Toast.LENGTH_SHORT).show()
                }
            }

            zoomSwitch = Switch(this).apply {
                text = "  Zoom Floating Button"
                textSize = 18f
                setTextColor(0xFFFFFFFF.toInt())
                isChecked = prefs.getBoolean("zoom_enabled", false)
                setPadding(0, 16, 0, 40)
                setOnCheckedChangeListener { _, isChecked ->
                    if (ignoreZoomChange) return@setOnCheckedChangeListener

                    if (isChecked && !Settings.canDrawOverlays(this@MainActivity)) {
                        ignoreZoomChange = true
                        this.isChecked = false
                        ignoreZoomChange = false
                        requestOverlayPermission()
                        return@setOnCheckedChangeListener
                    }
                    prefs.edit().putBoolean("zoom_enabled", isChecked).apply()
                    if (isChecked) {
                        startService(Intent(this@MainActivity, ZoomOverlayService::class.java))
                    } else {
                        stopService(Intent(this@MainActivity, ZoomOverlayService::class.java))
                    }
                }
            }

            val launchBtn = Button(this).apply {
                text = "LAUNCH MINECRAFT POCKET"
                textSize = 16f
                setPadding(24, 32, 24, 32)
                setOnClickListener {
                    if (zoomSwitch.isChecked && Settings.canDrawOverlays(this@MainActivity)) {
                        startService(Intent(this@MainActivity, ZoomOverlayService::class.java))
                    }
                    launchBedrock()
                }
            }

            root.addView(title)
            root.addView(subtitle)
            root.addView(fullbrightSwitch)
            root.addView(zoomSwitch)
            root.addView(launchBtn)
            setContentView(root)
        } catch (e: Exception) {
            val errView = TextView(this).apply {
                text = "Crash Error:\n${e.javaClass.simpleName}: ${e.message}"
                textSize = 16f
                setTextColor(0xFFFF5555.toInt())
                setBackgroundColor(0xFF101318.toInt())
                setPadding(36, 80, 36, 36)
            }
            setContentView(errView)
        }
    }

    private fun requestOverlayPermission() {
        Toast.makeText(
            this,
            "Pehle 'Display over other apps' permission ON karo",
            Toast.LENGTH_LONG
        ).show()
        val intent = Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:$packageName")
        )
        startActivity(intent)
    }

    private fun launchBedrock() {
        val launchIntent = packageManager.getLaunchIntentForPackage(bedrockPackage)
        if (launchIntent != null) {
            startActivity(launchIntent)
        } else {
            Toast.makeText(
                this,
                "Minecraft Pocket Edition ($bedrockPackage) install nahi mila!",
                Toast.LENGTH_LONG
            ).show()
        }
    }
}

