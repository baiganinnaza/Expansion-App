package com.example.expansionapp.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.expansionapp.ui.screens.creation.CreationScreen
import com.example.expansionapp.ui.screens.library.LibraryScreen
import com.example.expansionapp.ui.screens.main.MainScreen
import com.example.expansionapp.ui.screens.miniapp.MiniAppScreen

@Composable
fun NavigationGraph(
    navController: NavHostController,
    startDestination: String = NavigationRoute.Main.route
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        // Main Screen
        composable(route = NavigationRoute.Main.route) {
            MainScreen(navController = navController)
        }

        // Creation Screen
        composable(
            route = NavigationRoute.Creation.route,
            arguments = listOf(
                navArgument("appType") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) { backStackEntry ->
            val appType = backStackEntry.arguments?.getString("appType")
            CreationScreen(
                navController = navController,
                initialAppType = appType
            )
        }

        // Library Screen
        composable(route = NavigationRoute.Library.route) {
            LibraryScreen(navController = navController)
        }


        // MiniApp Screen
        composable(
            route = NavigationRoute.MiniApp.route,
            arguments = listOf(
                navArgument("appId") {
                    type = NavType.StringType
                }
            )
        ) { backStackEntry ->
            val appId = backStackEntry.arguments?.getString("appId") ?: return@composable
            MiniAppScreen(
                navController = navController,
                appId = appId
            )
        }

    }
}