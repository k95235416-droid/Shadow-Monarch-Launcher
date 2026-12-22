package com.shadowmonarch.launcher

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.shadowmonarch.launcher.ui.LauncherViewModel
import com.shadowmonarch.launcher.ui.screens.HomeScreen
import com.shadowmonarch.launcher.ui.screens.SettingsScreen
import com.shadowmonarch.launcher.ui.theme.ShadowMonarchTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            ShadowMonarchTheme {
                val app = application as ShadowMonarchApplication
                val launcherViewModel: LauncherViewModel = viewModel(
                    factory = LauncherViewModel.Factory(app.settingsStore, app.profileDatabase.profileDao())
                )
                val state by launcherViewModel.uiState.collectAsState()
                val navController = rememberNavController()

                NavHost(navController = navController, startDestination = "home") {
                    composable("home") {
                        HomeScreen(
                            state = state,
                            onPlay = { launcherViewModel.markPlayUnavailable() },
                            onOpenSettings = { navController.navigate("settings") },
                            onNicknameChange = launcherViewModel::updateNickname,
                            onVersionChange = launcherViewModel::updateVersion,
                            onRefreshVersions = launcherViewModel::refreshVersions,
                            onNoticeDismiss = launcherViewModel::clearNotice,
                            onSelectProfile = launcherViewModel::selectProfile,
                            onAddProfile = launcherViewModel::addProfile
                        )
                    }
                    composable("settings") {
                        SettingsScreen(
                            state = state,
                            onBack = { navController.popBackStack() },
                            onNicknameChange = launcherViewModel::updateNickname,
                            onRamChange = launcherViewModel::updateRam,
                            onPresetChange = launcherViewModel::updatePreset,
                            onResolutionChange = launcherViewModel::updateResolution
                        )
                    }
                }
            }
        }
    }
}
