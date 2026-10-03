package org.cssnr.remotewallpaper.ui

import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navigation
import org.cssnr.remotewallpaper.ui.navigation.About
import org.cssnr.remotewallpaper.ui.navigation.Home
import org.cssnr.remotewallpaper.ui.navigation.HomeSection
import org.cssnr.remotewallpaper.ui.navigation.Settings
import org.cssnr.remotewallpaper.ui.screens.AboutRoute
import org.cssnr.remotewallpaper.ui.screens.HomeScreen
import org.cssnr.remotewallpaper.ui.screens.SettingsRoute

enum class Destination(
    val route: Any,
    val label: String,
    val icon: ImageVector,
) {
    HOME(HomeSection, "Home", Icons.Filled.Home),
    SETTINGS(Settings, "Settings", Icons.Filled.Settings),
}

@Composable
fun RemoteWallpaperApp() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    val isFullPageTool = currentDestination?.hasRoute<About>() == true

    Scaffold(
        contentWindowInsets = ScaffoldDefaults.contentWindowInsets
            .only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom),
        bottomBar = {
            if (!isFullPageTool) {
                NavigationBar {
                    Destination.entries.forEach { destination ->
                        val selected = currentDestination?.hierarchy
                            ?.any { it.hasRoute(destination.route::class) } == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                when (destination) {
                                    Destination.HOME -> {
                                        if (currentDestination?.hasRoute<Home>() != true) {
                                            val poppedSettings = navController
                                                .popBackStack<Settings>(inclusive = true)
                                            if (!poppedSettings) {
                                                navController.navigate(Home) {
                                                    popUpTo(navController.graph.findStartDestination().id)
                                                    launchSingleTop = true
                                                }
                                            }
                                        }
                                    }

                                    Destination.SETTINGS -> {
                                        if (currentDestination?.hasRoute<Settings>() != true) {
                                            navController.navigate(destination.route) {
                                                launchSingleTop = true
                                            }
                                        }
                                    }
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = destination.icon,
                                    contentDescription = destination.label,
                                )
                            },
                            label = { Text(destination.label) },
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = HomeSection,
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding),
        ) {
            navigation<HomeSection>(startDestination = Home) {
                composable<Home> {
                    HomeScreen()
                }
            }
            composable<Settings> {
                SettingsRoute(
                    onNavigateToAbout = { navController.navigate(About) }
                )
            }
            composable<About> {
                AboutRoute(
                    onBack = { navController.navigateUp() },
                )
            }
        }
    }
}
