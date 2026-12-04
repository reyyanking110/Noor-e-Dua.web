package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.localization.LocalAppLanguage
import com.example.core.localization.LocalStrings
import com.example.core.localization.stringsFor
import com.example.ui.navigation.NoorAppShell
import com.example.ui.screens.OnboardingScreen
import com.example.ui.theme.NoorEDuaTheme
import com.example.ui.viewmodel.MainViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val mainViewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val preferences by mainViewModel.preferences.collectAsStateWithLifecycle()
            val strings = stringsFor(preferences.appLanguage)

            CompositionLocalProvider(
                LocalStrings provides strings,
                LocalAppLanguage provides preferences.appLanguage,
                LocalLayoutDirection provides preferences.appLanguage.layoutDirection
            ) {
                NoorEDuaTheme(themeMode = preferences.themeMode) {
                    if (!preferences.onboardingCompleted) {
                        OnboardingScreen(
                            initialLanguage = preferences.appLanguage,
                            initialTheme = preferences.themeMode,
                            onComplete = mainViewModel::completeOnboarding
                        )
                    } else {
                        NoorAppShell(
                            mainViewModel = mainViewModel,
                            preferences = preferences
                        )
                    }
                }
            }
        }
    }
}
