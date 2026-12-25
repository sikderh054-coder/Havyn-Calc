package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppDatabase
import com.example.data.HistoryRepository
import com.example.data.PreferencesRepository
import com.example.ui.CalculatorViewModel
import com.example.ui.GlassCalcApp
import com.example.ui.theme.GlassCalcTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = AppDatabase.getInstance(applicationContext)
        val historyRepository = HistoryRepository(database.historyDao())
        val preferencesRepository = PreferencesRepository(applicationContext)
        val factory = CalculatorViewModel.Factory(historyRepository, preferencesRepository)

        setContent {
            val viewModel: CalculatorViewModel = viewModel(factory = factory)
            val prefs by viewModel.preferences.collectAsStateWithLifecycle()

            LaunchedEffect(prefs.isDarkMode) {
                enableEdgeToEdge(
                    statusBarStyle = if (prefs.isDarkMode) {
                        SystemBarStyle.dark(Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    },
                    navigationBarStyle = if (prefs.isDarkMode) {
                        SystemBarStyle.dark(Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    }
                )
            }

            GlassCalcTheme(darkTheme = prefs.isDarkMode) {
                GlassCalcApp(viewModel = viewModel)
            }
        }
    }
}
