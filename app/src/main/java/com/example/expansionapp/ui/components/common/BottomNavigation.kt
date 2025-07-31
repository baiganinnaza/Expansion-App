package com.example.expansionapp.ui.components.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.expansionapp.ui.navigation.NavigationRoute
import com.example.expansionapp.ui.theme.NavigationDark
import com.example.expansionapp.ui.theme.Orange

@Composable
fun BottomNavigation(
    navController: NavController,
    onCreateClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(NavigationDark)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp)
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Library button
            BottomNavItem(
                icon = if (currentRoute == NavigationRoute.Library.route) Icons.Filled.Apps else Icons.Outlined.Apps,
                selected = currentRoute == NavigationRoute.Library.route,
                onClick = {
                    if (currentRoute != NavigationRoute.Library.route) {
                        navController.navigate(NavigationRoute.Library.route) {
                            popUpTo(NavigationRoute.Main.route) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                }
            )

            // Space for center button
            Spacer(modifier = Modifier.width(80.dp))

            // Profile/Settings button
            BottomNavItem(
                icon = if (currentRoute == NavigationRoute.Settings.route) Icons.Filled.Person else Icons.Outlined.Person,
                selected = currentRoute == NavigationRoute.Settings.route,
                onClick = {
                    if (currentRoute != NavigationRoute.Settings.route) {
                        navController.navigate(NavigationRoute.Settings.route) {
                            popUpTo(NavigationRoute.Main.route) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                }
            )
        }

        // Center create button
        FloatingActionButton(
            onClick = onCreateClick,
            modifier = Modifier
                .align(Alignment.Center)
                .size(56.dp),
            containerColor = Orange,
            contentColor = Color.White,
            shape = CircleShape
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Create App",
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

@Composable
private fun BottomNavItem(
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    IconButton(
        onClick = onClick,
        modifier = modifier
            .size(48.dp)
            .clip(CircleShape)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (selected) Orange else Color.Gray,
            modifier = Modifier.size(24.dp)
        )
    }
}