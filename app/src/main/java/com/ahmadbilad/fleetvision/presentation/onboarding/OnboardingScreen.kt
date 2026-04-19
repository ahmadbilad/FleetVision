package com.ahmadbilad.fleetvision.presentation.onboarding

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.ahmadbilad.core.ui.theme.AccentBlue
import com.ahmadbilad.core.ui.theme.PrimaryBlue
import com.ahmadbilad.core.ui.theme.TextMuted
import com.ahmadbilad.fleetvision.core.ui.theme.Typography
import com.ahmadbilad.fleetvision.data.local.OnboardingPreferences
import com.ahmadbilad.fleetvision.navigation.Screen
import kotlinx.coroutines.launch

// 1. Data class to hold our page content
data class OnboardingPage(
    val title: String,
    val description: String,
    val icon: ImageVector
)

val pages = listOf(
    OnboardingPage(
        title = "Real-Time Tracking",
        description = "Monitor your entire fleet's location on a live map with second-by-second updates.",
        icon = Icons.Rounded.LocationOn
    ),
    OnboardingPage(
        title = "Geofence Alerts",
        description = "Set custom perimeters and get instant push notifications when a vehicle enters or exits a zone.",
        icon = Icons.Rounded.NotificationsActive
    ),
    OnboardingPage(
        title = "Fleet Management",
        description = "Track vehicle health, review trip histories, and manage your drivers all in one place.",
        icon = Icons.Rounded.DirectionsCar
    )
)

@Composable
fun OnboardingScreen(navController: NavController) {
    val pagerState = rememberPagerState(pageCount = { pages.size })
    val scope = rememberCoroutineScope()

    // Initialize DataStore preferences
    val context = LocalContext.current
    val onboardingPreferences = remember { OnboardingPreferences(context) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // Top Section: Skip Button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.End
        ) {
            if (pagerState.currentPage < pages.size - 1) {
                TextButton(onClick = {
                    // Save state and skip directly to login
                    scope.launch {
                        onboardingPreferences.saveOnboardingState(true)
                        navController.navigate(Screen.Login.route) {
                            popUpTo(Screen.Onboarding.route) { inclusive = true }
                        }
                    }
                }) {
                    Text("Skip", color = TextMuted)
                }
            } else {
                Spacer(modifier = Modifier.height(48.dp)) // Keep spacing when skip disappears
            }
        }

        // Middle Section: The Swipeable Pager
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) { position ->
            PagerScreen(page = pages[position])
        }

        // Bottom Section: Indicators and Next/Start Button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Animated Page Indicators
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                repeat(pages.size) { iteration ->
                    val color = if (pagerState.currentPage == iteration) AccentBlue else Color.LightGray
                    val width = animateDpAsState(targetValue = if (pagerState.currentPage == iteration) 24.dp else 12.dp, label = "")
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(color)
                            .height(12.dp)
                            .width(width.value)
                    )
                }
            }

            // Next / Get Started Button
            Button(
                onClick = {
                    if (pagerState.currentPage < pages.size - 1) {
                        scope.launch {
                            pagerState.animateScrollToPage(pagerState.currentPage + 1)
                        }
                    } else {
                        // Save state, finish Onboarding, go to Login
                        scope.launch {
                            onboardingPreferences.saveOnboardingState(true)
                            navController.navigate(Screen.Login.route) {
                                popUpTo(Screen.Onboarding.route) { inclusive = true }
                            }
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(if (pagerState.currentPage == pages.size - 1) "Get Started" else "Next")
            }
        }
    }
}

@Composable
fun PagerScreen(page: OnboardingPage) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = page.icon,
            contentDescription = page.title,
            tint = PrimaryBlue,
            modifier = Modifier.size(120.dp)
        )
        Spacer(modifier = Modifier.height(40.dp))
        Text(
            text = page.title,
            style = Typography.headlineLarge,
            color = PrimaryBlue,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = page.description,
            style = Typography.bodyLarge,
            color = TextMuted,
            textAlign = TextAlign.Center
        )
    }
}