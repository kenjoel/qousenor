package com.kenjoel.qousernor.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.kenjoel.qousernor.ui.navigation.Route
import com.kenjoel.qousernor.ui.screens.auth.AuthScreen
import com.kenjoel.qousernor.ui.screens.home.HomeScreen
import com.kenjoel.qousernor.ui.screens.onboarding.OnboardingScreen

@Composable
fun QousernorAppRoot() {
    // We need to determine start destination before showing anything.
    // For simplicity, always start with a loading check then navigate.
    val navController = rememberNavController()

    Surface(modifier = Modifier.fillMaxSize()) {
        NavHost(
            navController = navController,
            startDestination = Route.ONBOARDING.route,
        ) {
            composable(Route.ONBOARDING.route) {
                OnboardingScreen(
                    onFinished = {
                        navController.navigate(Route.AUTH.route) {
                            popUpTo(Route.ONBOARDING.route) { inclusive = true }
                        }
                    },
                )
            }

            composable(Route.AUTH.route) {
                AuthScreen(
                    onAuthenticated = {
                        navController.navigate(Route.HOME.route) {
                            popUpTo(Route.AUTH.route) { inclusive = true }
                        }
                    },
                )
            }

            composable(Route.HOME.route) {
                HomeScreen()
            }
        }
    }
}

