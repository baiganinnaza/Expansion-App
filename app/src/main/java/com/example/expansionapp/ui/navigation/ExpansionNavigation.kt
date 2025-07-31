package com.example.expansionapp.ui.navigation

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController

sealed class NavigationRoute(val route: String) {
    object Main : NavigationRoute("main")
    object Creation : NavigationRoute("creation?appType={appType}") {
        fun createRoute(appType: String? = null): String {
            return if (appType != null) {
                "creation?appType=$appType"
            } else {
                "creation"
            }
        }
    }
    object Library : NavigationRoute("library")
    object Templates : NavigationRoute("templates?category={category}") {
        fun createRoute(category: String? = null): String {
            return if (category != null) {
                "templates?category=$category"
            } else {
                "templates"
            }
        }
    }
    object MiniApp : NavigationRoute("miniapp/{appId}") {
        fun createRoute(appId: String): String = "miniapp/$appId"
    }
    object Settings : NavigationRoute("settings")
}

@Composable
fun ExpansionNavigation(
    navController: NavHostController = rememberNavController(),
    snackbarHostState: SnackbarHostState
) {
    NavigationGraph(
        navController = navController,
        startDestination = NavigationRoute.Main.route
    )
}

// Navigation extensions
fun NavHostController.navigateToCreation(appType: String? = null) {
    navigate(NavigationRoute.Creation.createRoute(appType))
}

fun NavHostController.navigateToLibrary() {
    navigate(NavigationRoute.Library.route)
}

fun NavHostController.navigateToTemplates(category: String? = null) {
    navigate(NavigationRoute.Templates.createRoute(category))
}

fun NavHostController.navigateToMiniApp(appId: String) {
    navigate(NavigationRoute.MiniApp.createRoute(appId))
}

fun NavHostController.navigateToSettings() {
    navigate(NavigationRoute.Settings.route)
}

fun NavHostController.navigateBack() {
    popBackStack()
}