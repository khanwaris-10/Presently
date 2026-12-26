package com.example.presently

import android.animation.ObjectAnimator
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import android.provider.Settings
import android.view.View
import android.view.animation.AccelerateInterpolator
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.animation.doOnEnd
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.example.presently.ui.components.LaunchSplashOverlay
import com.example.presently.ui.navigation.PresentlyApp
import com.example.presently.ui.theme.PresentlyTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()

        val animationsEnabled = try {
            Settings.Global.getFloat(
                contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            ) > 0f
        } catch (_: Throwable) {
            true
        }

        val shouldPlaySplash = savedInstanceState == null &&
            !hasPlayedLaunchSplash &&
            animationsEnabled

        if (shouldPlaySplash) {
            hasPlayedLaunchSplash = true
        }

        val useNativeAvd = shouldPlaySplash && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
        if (useNativeAvd) {
            val startTime = SystemClock.uptimeMillis()
            splashScreen.setKeepOnScreenCondition {
                (SystemClock.uptimeMillis() - startTime) < NATIVE_SPLASH_HOLD_MS
            }
            splashScreen.setOnExitAnimationListener { provider ->
                val fadeOut = ObjectAnimator.ofFloat(provider.view, View.ALPHA, 1f, 0f).apply {
                    duration = EXIT_FADE_MS
                    interpolator = AccelerateInterpolator()
                    doOnEnd { provider.remove() }
                }
                fadeOut.start()
            }
        }

        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )

        val container = (application as PresentlyApplication).container
        val showComposeSplash = shouldPlaySplash && Build.VERSION.SDK_INT < Build.VERSION_CODES.S

        setContent {
            PresentlyTheme {
                var splashVisible by remember { mutableStateOf(showComposeSplash) }
                Box(modifier = Modifier.fillMaxSize()) {
                    PresentlyApp(container = container)
                    if (splashVisible) {
                        LaunchSplashOverlay(onFinished = { splashVisible = false })
                    }
                }
            }
        }
    }

    companion object {
        private const val NATIVE_SPLASH_HOLD_MS = 740L
        private const val EXIT_FADE_MS = 160L
        private var hasPlayedLaunchSplash = false
    }
}
