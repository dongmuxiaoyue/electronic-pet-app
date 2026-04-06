package com.yourcompany.petapp.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.yourcompany.petapp.ui.screens.AdoptionScreen
import com.yourcompany.petapp.ui.screens.HomeScreen
import com.yourcompany.petapp.ui.screens.ShopScreen

@Composable
fun PetAppNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "adoption"
    ) {
        composable("adoption") {
            AdoptionScreen(
                onNavigateToHome = { petId ->
                    navController.navigate("home/$petId") {
                        popUpTo("adoption") { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = "home/{petId}",
            arguments = listOf(navArgument("petId") { type = NavType.StringType })
        ) {
            HomeScreen(
                onNavigateToShop = {
                    navController.navigate("shop")
                }
            )
        }

        composable("shop") {
            ShopScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
