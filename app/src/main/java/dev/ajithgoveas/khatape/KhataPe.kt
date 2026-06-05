package dev.ajithgoveas.khatape

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.VisibilityThreshold
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.unit.IntOffset
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navigation
import androidx.navigation.toRoute
import dev.ajithgoveas.khatape.ui.navigation.Route
import dev.ajithgoveas.khatape.ui.screen.addExpense.AddExpenseScreen
import dev.ajithgoveas.khatape.ui.screen.analytics.AnalyticsScreen
import dev.ajithgoveas.khatape.ui.screen.auth.AuthViewModel
import dev.ajithgoveas.khatape.ui.screen.auth.LoginScreen
import dev.ajithgoveas.khatape.ui.screen.auth.OnboardingScreen
import dev.ajithgoveas.khatape.ui.screen.auth.SignUpScreen
import dev.ajithgoveas.khatape.ui.screen.dashboard.DashboardScreen
import dev.ajithgoveas.khatape.ui.screen.editExpense.EditExpenseScreen
import dev.ajithgoveas.khatape.ui.screen.friendDetail.FriendDetailScreen
import dev.ajithgoveas.khatape.ui.screen.friends.FriendsScreen
import dev.ajithgoveas.khatape.ui.screen.settings.SettingsScreen
import dev.ajithgoveas.khatape.ui.screen.viewExpense.ViewExpenseScreen
import org.koin.androidx.compose.koinViewModel

@Composable
fun KhataPe(
    isLoggedIn: Boolean,
    isOnboardingCompleted: Boolean,
    onCompleteOnboarding: () -> Unit,
    navController: NavHostController = rememberNavController(),
    initialViewExpenseId: Long? = null,
    initialFriendDetailId: Long? = null
) {
    LaunchedEffect(isLoggedIn) {
        if (isLoggedIn) {
            val currentRoute = navController.currentDestination?.route
            if (currentRoute == null || currentRoute.contains("auth") || currentRoute.contains("onboarding") || currentRoute.contains(
                    "login"
                ) || currentRoute.contains("signup")
            ) {
                navController.navigate(Route.DashboardGraph) {
                    popUpTo(0) { inclusive = true }
                }
            }
        } else {
            navController.navigate(Route.AuthGraph) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    // --- Premium Cross-Page Animation Specs ---
    val animDuration = 350
    val slideTween = tween<IntOffset>(durationMillis = animDuration)
    val fadeTween = tween<Float>(durationMillis = animDuration)

    NavHost(
        navController = navController,
        startDestination = if (isLoggedIn) Route.DashboardGraph else Route.AuthGraph,
        enterTransition = {
            slideInHorizontally(initialOffsetX = { it / 3 }, animationSpec = slideTween) + fadeIn(
                fadeTween
            )
        },
        exitTransition = {
            slideOutHorizontally(targetOffsetX = { -it / 3 }, animationSpec = slideTween) + fadeOut(
                fadeTween
            )
        },
        popEnterTransition = {
            slideInHorizontally(initialOffsetX = { -it / 3 }, animationSpec = slideTween) + fadeIn(
                fadeTween
            )
        },
        popExitTransition = {
            slideOutHorizontally(targetOffsetX = { it / 3 }, animationSpec = slideTween) + fadeOut(
                fadeTween
            )
        }
    ) {
        // Auth Graph
        navigation<Route.AuthGraph>(
            startDestination = if (isOnboardingCompleted) Route.Login else Route.Onboarding
        ) {
            composable<Route.Onboarding> {
                OnboardingScreen(
                    onCompleteOnboarding = {
                        onCompleteOnboarding()
                        navController.navigate(Route.Login) {
                            popUpTo(Route.Onboarding) { inclusive = true }
                        }
                    }
                )
            }
            composable<Route.SignUp> {
                val viewModel: AuthViewModel = koinViewModel()
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                SignUpScreen(
                    uiState = uiState,
                    onEvent = viewModel::onEvent,
                    sideEffect = viewModel.sideEffect,
                    onNavigateToLogin = {
                        navController.navigate(Route.Login)
                    },
                    onNavigateToHome = {
                        navController.navigate(Route.DashboardGraph) {
                            popUpTo(Route.AuthGraph) { inclusive = true }
                        }
                    }
                )
            }
            composable<Route.Login> {
                val viewModel: AuthViewModel = koinViewModel()
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                LoginScreen(
                    uiState = uiState,
                    onEvent = viewModel::onEvent,
                    sideEffect = viewModel.sideEffect,
                    onNavigateToSignUp = {
                        navController.navigate(Route.SignUp)
                    },
                    onNavigateToHome = {
                        navController.navigate(Route.DashboardGraph) {
                            popUpTo(Route.AuthGraph) { inclusive = true }
                        }
                    }
                )
            }
        }

        // Dashboard Graph
        navigation<Route.DashboardGraph>(startDestination = Route.Dashboard) {
            composable<Route.Dashboard> {
                DashboardScreen(
                    navController = navController,
                    onCustomerClick = { friendId ->
                        navController.navigate(Route.FriendDetail(friendId))
                    },
                    onRecentsClick = {
                        navController.navigate(Route.FriendsGraph) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }

        // Analytics Graph
        navigation<Route.AnalyticsGraph>(startDestination = Route.Analytics) {
            composable<Route.Analytics> {
                AnalyticsScreen(navController = navController)
            }
        }

        // Friends Graph
        navigation<Route.FriendsGraph>(startDestination = Route.FriendsList) {
            composable<Route.FriendsList> {
                FriendsScreen(navController = navController)
            }
            composable<Route.FriendDetail> { backStackEntry ->
                val args = backStackEntry.toRoute<Route.FriendDetail>()
                FriendDetailScreen(
                    friendId = args.friendId,
                    navController = navController
                )
            }
            composable<Route.AddExpense> { backStackEntry ->
                val args = backStackEntry.toRoute<Route.AddExpense>()
                AddExpenseScreen(
                    friendId = args.friendId,
                    navController = navController
                )
            }
            composable<Route.ViewExpense> { backStackEntry ->
                val args = backStackEntry.toRoute<Route.ViewExpense>()
                ViewExpenseScreen(
                    expenseId = args.expenseId,
                    navController = navController
                )
            }
            composable<Route.EditExpense> { backStackEntry ->
                val args = backStackEntry.toRoute<Route.EditExpense>()
                EditExpenseScreen(
                    transactionId = args.expenseId,
                    navController = navController
                )
            }
        }

        // Settings Graph
        navigation<Route.SettingsGraph>(startDestination = Route.Settings) {
            composable<Route.Settings> {
                SettingsScreen(navController = navController)
            }
        }
    }

    LaunchedEffect(initialViewExpenseId) {
        initialViewExpenseId?.let { id ->
            navController.navigate(Route.ViewExpense(id))
        }
    }

    LaunchedEffect(initialFriendDetailId) {
        initialFriendDetailId?.let { id ->
            navController.navigate(Route.FriendDetail(id))
        }
    }
}
