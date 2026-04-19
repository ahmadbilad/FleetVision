package com.ahmadbilad.fleetvision.presentation.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.ahmadbilad.core.ui.theme.SplashGradientEnd
import com.ahmadbilad.core.ui.theme.SplashGradientStart
import com.ahmadbilad.fleetvision.core.ui.theme.Typography
import com.ahmadbilad.fleetvision.navigation.Screen
import kotlinx.coroutines.delay
import androidx.compose.ui.platform.LocalContext
import com.ahmadbilad.fleetvision.data.local.OnboardingPreferences
import kotlinx.coroutines.flow.first

@Composable
fun SplashScreen(navController: NavController) {
    val scale = remember { Animatable(0f) }
    val alpha = remember { Animatable(0f) }

    // Get the context and initialize our preferences
    val context = LocalContext.current
    val onboardingPreferences = remember { OnboardingPreferences(context) }

    LaunchedEffect(key1 = true) {
        scale.animateTo(targetValue = 1.2f, animationSpec = tween(durationMillis = 600))
        scale.animateTo(targetValue = 1f, animationSpec = tween(durationMillis = 300))
        alpha.animateTo(targetValue = 1f, animationSpec = tween(durationMillis = 500))
        delay(800L)

        // READ FROM DATASTORE: Has the user seen onboarding?
        val hasSeenOnboarding = onboardingPreferences.hasSeenOnboarding.first()

        // DECIDE THE DESTINATION
        val destination = if (hasSeenOnboarding) Screen.Login.route else Screen.Onboarding.route

        // Navigate and clear Splash from backstack
        navController.navigate(destination) {
            popUpTo(Screen.Splash.route) { inclusive = true }
        }
    }

    // 3. UI Layout
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        SplashGradientStart,
                        SplashGradientEnd
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Rounded.DirectionsCar,
                contentDescription = "App Logo",
                tint = Color.White,
                modifier = Modifier
                    .size(100.dp)
                    .scale(scale.value) // Apply the animated scale float here
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "FleetVision",
                style = Typography.headlineLarge,
                color = Color.White,
                modifier = Modifier.alpha(alpha.value) // Apply the animated alpha float here
            )
        }
    }
}