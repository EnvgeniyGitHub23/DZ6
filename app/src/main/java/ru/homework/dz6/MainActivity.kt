package ru.homework.dz6

import android.os.Bundle
import android.os.SystemClock
import androidx.appcompat.app.AppCompatActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen

class MainActivity : AppCompatActivity() {


    private var startTime = 0L
    private val splashDurationMs = 2000L  // 2 секунды

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        startTime = SystemClock.uptimeMillis()


        splashScreen.setKeepOnScreenCondition {
            SystemClock.uptimeMillis() - startTime < splashDurationMs
        }

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, FormFragment())
                .commit()
        }
    }
}