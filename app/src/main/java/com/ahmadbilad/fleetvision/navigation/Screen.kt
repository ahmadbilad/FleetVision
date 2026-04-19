package com.ahmadbilad.fleetvision.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Onboarding : Screen("onboarding")
    object Login : Screen("login")
    object Register : Screen("register")
    object ManagerDashboard : Screen("manager_dashboard") // NEW
    object DriverDashboard : Screen("driver_dashboard")   // NEW
}