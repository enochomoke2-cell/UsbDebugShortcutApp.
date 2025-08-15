package com.example.usbdebugshortcut

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat
import com.example.usbdebugshortcut.databinding.ActivityMainBinding

class MainActivity : ComponentActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnAddShortcut.setOnClickListener {
            addPinnedShortcut()
        }

        binding.btnOpenNow.setOnClickListener {
            openDeveloperOptions(this)
        }
    }

    private fun addPinnedShortcut() {
        val shortcutIntent = Intent(this, UsbDebugShortcutActivity::class.java).apply {
            action = Intent.ACTION_VIEW
        }

        val shortcut = ShortcutInfoCompat.Builder(this, "usb_debug_shortcut")
            .setShortLabel(getString(R.string.shortcut_label))
            .setLongLabel(getString(R.string.shortcut_long_label))
            .setIcon(IconCompat.createWithResource(this, R.mipmap.ic_launcher))
            .setIntent(shortcutIntent)
            .build()

        if (ShortcutManagerCompat.isRequestPinShortcutSupported(this)) {
            val pinned = ShortcutManagerCompat.requestPinShortcut(this, shortcut, null)
            if (!pinned) {
                Toast.makeText(this, "Your launcher does not support pinned shortcuts.", Toast.LENGTH_LONG).show()
            }
        } else {
            Toast.makeText(this, "Pinned shortcuts not supported on this device.", Toast.LENGTH_LONG).show()
        }
    }

    companion object {
        fun openDeveloperOptions(context: Context) {
            // Preferred official action
            val intents = mutableListOf<Intent>()
            intents += Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

            // Common OEM fallbacks
            intents += Intent().apply {
                component = ComponentName("com.android.settings", "com.android.settings.DevelopmentSettings")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            intents += Intent().apply {
                component = ComponentName("com.android.settings", "com.android.settings.Settings$DevelopmentSettingsActivity")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }

            // Try the intents in order
            var launched = false
            for (i in intents) {
                try {
                    context.startActivity(i)
                    launched = true
                    break
                } catch (e: Exception) {
                    // try next
                }
            }

            if (!launched) {
                // Last resort: open main Settings and point user to search
                try {
                    context.startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                    Toast.makeText(context, "Couldn't open Developer Options directly. Open Settings and search for 'Developer options'.", Toast.LENGTH_LONG).show()
                } catch (e: Exception) {
                    Toast.makeText(context, "Unable to open Settings on this device.", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}