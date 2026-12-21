package com.kukurodev.mykukuroaquarium

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.kukurodev.mykukuroaquarium.managers.AudioManager
import com.kukurodev.mykukuroaquarium.managers.LanguageManager
import com.kukurodev.mykukuroaquarium.notifications.NotificationHelper
import com.kukurodev.mykukuroaquarium.ui.navigation.Navigation
import com.kukurodev.mykukuroaquarium.ui.theme.AquaVilleTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        LanguageManager.init(this)
        NotificationHelper.createNotificationChannel(this)
        requestNotificationPermission()
        setContent {
            AquaVilleTheme {
                Navigation()
            }
        }
    }

    // Music follows the app: it stops when the game leaves the screen and comes back with it.
    override fun onStart() {
        super.onStart()
        AudioManager.onAppForeground()
    }

    override fun onStop() {
        AudioManager.onAppBackground()
        super.onStop()
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                    101
                )
            }
        }
    }
}
