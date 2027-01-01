package org.cssnr.remotewallpaper.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.toRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import org.cssnr.remotewallpaper.BuildConfig
import org.cssnr.remotewallpaper.chat.SupportChatConfig
import org.cssnr.remotewallpaper.chat.SupportChatRoute
import org.cssnr.remotewallpaper.push.PushNotificationPermission
import org.cssnr.remotewallpaper.push.SupportChatRequest
import org.cssnr.remotewallpaper.ui.screens.AboutRoute
import org.cssnr.remotewallpaper.ui.screens.AddRemoteRoute
import org.cssnr.remotewallpaper.ui.screens.EditRemoteRoute
import org.cssnr.remotewallpaper.ui.screens.HomeRoute
import org.cssnr.remotewallpaper.ui.screens.RemotesRoute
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
            HomeRoute()
        }
        composable<Route.Remotes> {
            RemotesRoute(
                onAddRemote = { navController.navigate(Route.AddRemote) },
                onEditRemote = { id -> navController.navigate(Route.EditRemote(id)) },
            )
        }
        composable<Route.Settings> {
            SettingsRoute(
                onNavigateToAbout = { navController.navigate(Route.About) },
                onNavigateToChat = { navController.navigate(Route.SupportChat) },
            )
        }
        composable<Route.AddRemote>(
            enterTransition = {
                slideIntoContainer(
                    AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = tween(300),
                )
            },
            popExitTransition = {
                slideOutOfContainer(
                    AnimatedContentTransitionScope.SlideDirection.Right,
                    animationSpec = tween(300),
                )
            },
        ) {
            AddRemoteRoute(onBack = { navController.navigateUp() })
        }
        composable<Route.EditRemote>(
            enterTransition = {
                slideIntoContainer(
                    AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = tween(300),
                )
            },
            popExitTransition = {
                slideOutOfContainer(
                    AnimatedContentTransitionScope.SlideDirection.Right,
                    animationSpec = tween(300),
                )
            },
        ) { backStackEntry ->
            EditRemoteRoute(
                remoteId = backStackEntry.toRoute<Route.EditRemote>().remoteId,
                onBack = { navController.navigateUp() },
            )
        }
        composable<Route.About>(
            enterTransition = {
                slideIntoContainer(
                    AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = tween(300),
                )
            },
            popExitTransition = {
                slideOutOfContainer(
                    AnimatedContentTransitionScope.SlideDirection.Right,
                    animationSpec = tween(300),
                )
            },
        ) {
            AboutRoute(
                onBack = { navController.navigateUp() },
            )
        }
        composable<Route.SupportChat>(
            enterTransition = {
                slideIntoContainer(
                    AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = tween(300),
                )
            },
            popExitTransition = {
                slideOutOfContainer(
                    AnimatedContentTransitionScope.SlideDirection.Right,
                    animationSpec = tween(300),
                )
            },
        ) {
            val context = LocalContext.current
            val permissionRequester = PushNotificationPermission.rememberRequester()
            SupportChatRoute(
                config = SupportChatConfig(
                    endpoint = BuildConfig.CHAT_URL,
                    authorization = BuildConfig.CHAT_AUTH.ifBlank { null },
                    instructions = "You are responding to a support chat in the Remote Wallpaper android application. " +
                        "ONLY provide assistance for the Remote Wallpaper android application or tasks related to using the application! " +
                        "Please also use the following knowledge:",
                ),
                onBack = { navController.navigateUp() },
                onChatWithSupport = { SupportChatRequest.start(context, permissionRequester) },
            )
        }
    }
}
