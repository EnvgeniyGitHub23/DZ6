package ru.homework.dz6

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import ru.homework.dz6.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Достаём NavController из NavHostFragment
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController

        // Связываем BottomNavigationView с NavController
        binding.bottomNav.setupWithNavController(navController)

        // Явная обработка тапов по вкладкам
        binding.bottomNav.setOnItemSelectedListener { item ->
            val destId = item.itemId
            if (navController.currentDestination?.id == destId) {
                navController.popBackStack(destId, true)
                navController.navigate(destId)
            } else {
                navController.navigate(destId)
            }
            true
        }
    }
}