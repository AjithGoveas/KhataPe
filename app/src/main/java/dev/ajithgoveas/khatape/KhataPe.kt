package dev.ajithgoveas.khatape

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navigation
import androidx.navigation.toRoute
import dev.ajithgoveas.khatape.ui.navigation.Route
import dev.ajithgoveas.khatape.ui.screen.addExpense.AddExpenseScreen
import dev.ajithgoveas.khatape.ui.screen.analytics.AnalyticsScreen
import dev.ajithgoveas.khatape.ui.screen.dashboard.DashboardScreen
import dev.ajithgoveas.khatape.ui.screen.editExpense.EditExpenseScreen
import dev.ajithgoveas.khatape.ui.screen.friendDetail.FriendDetailScreen
import dev.ajithgoveas.khatape.ui.screen.friends.FriendsScreen
import dev.ajithgoveas.khatape.ui.screen.settings.SettingsScreen
import dev.ajithgoveas.khatape.ui.screen.viewExpense.ViewExpenseScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.ajithgoveas.khatape.ui.screen.auth.OnboardingScreen
import dev.ajithgoveas.khatape.ui.screen.auth.SignUpScreen
import dev.ajithgoveas.khatape.ui.screen.auth.LoginScreen
import dev.ajithgoveas.khatape.ui.screen.auth.AuthViewModel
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
            // Check if we are on an auth screen before navigating to avoid loop
            val currentRoute = navController.currentDestination?.route
            if (currentRoute == null || currentRoute.contains("auth") || currentRoute.contains("onboarding") || currentRoute.contains("login") || currentRoute.contains("signup")) {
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

    NavHost(
        navController = navController,
        startDestination = if (isLoggedIn) Route.DashboardGraph else Route.AuthGraph,
        enterTransition = { fadeIn(animationSpec = tween(400)) },
        exitTransition = { fadeOut(animationSpec = tween(400)) }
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