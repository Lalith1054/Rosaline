package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppDatabase
import com.example.data.CloudBackupRepository
import com.example.data.ProductRepository
import com.example.data.SettingsPreferences
import com.example.ui.LocalFlatButtonsEnabled
import com.example.ui.LocalIconStyle
import com.example.ui.ProductTrackerScreen
import com.example.ui.ProductTrackerViewModel
import com.example.ui.theme.LastDropTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                Color.TRANSPARENT,
                Color.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.light(
                Color.TRANSPARENT,
                Color.TRANSPARENT
            )
        )

        val database = AppDatabase.getInstance(applicationContext)
        val repository = ProductRepository(database.productDao())
        val settingsPreferences = SettingsPreferences(applicationContext)
        val cloudBackupRepository = CloudBackupRepository(applicationContext)

        setContent {
            val trackerViewModel: ProductTrackerViewModel = viewModel(
                factory = ProductTrackerViewModel.provideFactory(
                    repository = repository,
                    settingsPreferences = settingsPreferences,
                    cloudBackupRepository = cloudBackupRepository
                )
            )
            val uiState by trackerViewModel.uiState.collectAsStateWithLifecycle()
            val isDark = uiState.userSettings.darkModeEnabled

            LaunchedEffect(isDark) {
                val insetsController = WindowCompat.getInsetsController(window, window.decorView)
                insetsController.isAppearanceLightStatusBars = !isDark
                insetsController.isAppearanceLightNavigationBars = !isDark
            }

            LastDropTheme(
                appTheme = uiState.userSettings.selectedTheme,
                darkMode = isDark,
                fontScale = uiState.userSettings.fontScale
            ) {
                CompositionLocalProvider(
                    LocalFlatButtonsEnabled provides uiState.flatButtonsEnabled,
                    LocalIconStyle provides uiState.userSettings.selectedIconStyle
                ) {
                    ProductTrackerScreen(viewModel = trackerViewModel)
                }
            }
        }
    }
}
