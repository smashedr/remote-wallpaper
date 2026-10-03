package org.cssnr.remotewallpaper.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import org.cssnr.remotewallpaper.ui.screens.AboutRoute
import org.cssnr.remotewallpaper.ui.screens.HomeScreen
import org.cssnr.remotewallpaper.ui.screens.SettingsRoute

/**
 * The app's navigation graph.
 *
 * About stays a plain destination rather than a tab: it is pushed over the navigation bar and popped
 * back to, so it gets no entry in [AppDestination] and the bar hides itself while it is on top.
 */
@Composable
fun RemoteWallpaperNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
) {
    NavHost(
        navController = navController,
        startDestination = Route.Home,
        modifier = modifier,
    ) {
        composable<Route.Home> {
            HomeScreen()
        }
        composable<Route.Settings> {
            SettingsRoute(
                onNavigateToAbout = { navController.navigate(Route.About) },
            )
        }
        composable<Route.About> {
            AboutRoute(
                onBack = { navController.navigateUp() },
            )
        }
    }
}