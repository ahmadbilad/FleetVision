package com.ahmadbilad.fleetvision.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable

// All your UI screen imports
import com.ahmadbilad.fleetvision.presentation.splash.SplashScreen
import com.ahmadbilad.fleetvision.presentation.onboarding.OnboardingScreen
import com.ahmadbilad.fleetvision.presentation.auth.LoginScreen
import com.ahmadbilad.fleetvision.presentation.auth.RegisterScreen
import com.ahmadbilad.fleetvision.presentation.dashboard.ManagerDashboardScreen
import com.ahmadbilad.fleetvision.presentation.dashboard.DriverDashboardScreen

@Composable
fun FleetVisionNavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route, // Starts at Splash
        modifier = modifier
    ) {
        composable(route = Screen.Splash.route) {
            SplashScreen(navController = navController)
        }
        composable(route = Screen.Onboarding.route) {
            OnboardingScreen(navController = navController)
        }
        composable(route = Screen.Login.route) {
            LoginScreen(navController = navController)
        }
        composable(route = Screen.Register.route) {
            // This is what was missing! It now points to your real UI.
            RegisterScreen(navController = navController)
        }
        composable(route = Screen.ManagerDashboard.route) {
            ManagerDashboardScreen(navController = navController)
        }
        composable(route = Screen.DriverDashboard.route) {
            DriverDashboardScreen(navController = navController)
        }
    }
}