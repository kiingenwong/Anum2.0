package com.example.anum2

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.app.ActivityCompat
import com.example.anum2.core.ar.UnityPlayerManager
import com.example.anum2.ui.navigation.MainScaffold
import com.example.anum2.ui.theme.Anum2Theme
import com.example.anum2.ui.theme.ThemeMode
import com.google.firebase.database.FirebaseDatabase

// The app's only Activity. It sets up Unity, permissions and the notification channel,
// then hands the whole UI over to MainScaffold (which owns navigation).
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Pre-warm Unity so the first WaterMeter / WaterScanner open is fast.
        // getOrCreate() constructs the player but does NOT call resume(), so no
        // camera / Vuforia access happens until the AndroidView is attached.
        UnityPlayerManager.getOrCreate(this)

        // Camera is needed for both the AR meter and the ML scanner.
        ActivityCompat.requestPermissions(
            this,
            arrayOf(android.Manifest.permission.CAMERA),
            0
        )

        // Android 13+ also makes us ask before posting notifications.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(android.Manifest.permission.POST_NOTIFICATIONS),
                1
            )
        }

        // Notification channel for the water abnormality alerts (required on Android 8+).
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "anum_alerts",
                "Water Alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Abnormality alerts from water monitoring devices"
            }
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }

        // Theme choice and notification toggle are remembered here between launches.
        val prefs = getSharedPreferences("app_settings", MODE_PRIVATE)

        enableEdgeToEdge()
        setContent {
            val systemIsDark = isSystemInDarkTheme()
            var themeMode by remember {
                mutableStateOf(ThemeMode.valueOf(prefs.getString("theme_mode", "SYSTEM") ?: "SYSTEM"))
            }
            var notificationsEnabled by remember {
                mutableStateOf(prefs.getBoolean("notifications_enabled", true))
            }
            val isDark = when (themeMode) {
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
                ThemeMode.SYSTEM -> systemIsDark
            }

            Anum2Theme(darkTheme = isDark) {
                MainScaffold(
                    themeMode = themeMode,
                    onThemeModeChange = { mode ->
                        themeMode = mode
                        prefs.edit().putString("theme_mode", mode.name).apply()
                    },
                    notificationsEnabled = notificationsEnabled,
                    onNotificationsEnabledChange = { enabled ->
                        notificationsEnabled = enabled
                        prefs.edit().putBoolean("notifications_enabled", enabled).apply()
                    }
                )
            }
        }
    }

    // Unity needs to know about focus and rotation changes to keep AR tracking happy,
    // so we forward both events to the player manager.
    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        UnityPlayerManager.windowFocusChanged(hasFocus)
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        UnityPlayerManager.configurationChanged(newConfig)
    }
}
