package com.example.usbdebugshortcut

import android.os.Bundle
import androidx.activity.ComponentActivity

class UsbDebugShortcutActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        MainActivity.openDeveloperOptions(this)
        finish()
    }
}