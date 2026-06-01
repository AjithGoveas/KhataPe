package dev.ajithgoveas.khatape

import android.animation.ObjectAnimator
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.core.animation.doOnEnd
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.rememberNavController
import dev.ajithgoveas.khatape.data.local.PreferenceManager
import dev.ajithgoveas.khatape.domain.repository.AuthState
import dev.ajithgoveas.khatape.domain.usecase.auth.CheckAuthStatusUseCase
import dev.ajithgoveas.khatape.ui.theme.KhataPeTheme
import dev.ajithgoveas.khatape.ui.theme.model.AppTheme
import org.koin.android.ext.android.inject

class MainActivity : ComponentActivity() {

    private val preferenceManager: PreferenceManager by inject()
    private val checkAuthStatusUseCase: CheckAuthStatusUseCase by inject()

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        splashScreen.setOnExitAnimationListener { splashScreenView ->
            val alphaAnimator = ObjectAnimator.ofFloat(
                splashScreenView.view,
                View.ALPHA,
                1f,
                0f
            )
            alphaAnimator.duration = 400L
            alphaAnimator.interpolator = AccelerateDecelerateInterpolator()
            alphaAnimator.doOnEnd { splashScreenView.remove() }
            alphaAnimator.start()
        }

        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(
                Color.TRANSPARENT,
                Color.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.auto(
                Color.TRANSPARENT,
                Color.TRANSPARENT
            )
        )

        // Read possible navigation extras from the notification tap
        val navigateToViewExpense =
            intent?.getBooleanExtra("navigate_to_view_expense", false) ?: false
        val expenseIdExtra = intent?.getLongExtra("expense_id", -1L)?.takeIf { it > 0L }
        val navigateToFriendDetail =
            intent?.getBooleanExtra("navigate_to_friend_detail", false) ?: false
        val friendIdExtra = intent?.getLongExtra("friend_id", -1L)?.takeIf { it > 0L }

        setContent {
            val authState by checkAuthStatusUseCase().collectAsStateWithLifecycle(initialValue = null)
            val currentTheme by preferenceManager.themeFlow.collectAsStateWithLifecycle(initialValue = AppTheme.SYSTEM)
            val onboardingCompleted by preferenceManager.onboardingCompletedFlow.collectAsStateWithLifecycle(
                initialValue = false
            )
            val useDarkTheme = when (currentTheme) {
                AppTheme.LIGHT -> false
                AppTheme.DARK -> true
                else -> isSystemInDarkTheme()
            }

            KhataPeTheme(
                darkTheme = useDarkTheme
            ) {
                if (authState == null) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background)
                    )
                } else {
                    val isLoggedIn = authState is AuthState.Authenticated
                    KhataPe(
                        isLoggedIn = isLoggedIn,
                        isOnboardingCompleted = onboardingCompleted,
                        onCompleteOnboarding = {
                            preferenceManager.completeOnboarding()
                        },
                        navController = rememberNavController(),
                        initialViewExpenseId = if (navigateToViewExpense) expenseIdExtra else null,
                        initialFriendDetailId = if (navigateToFriendDetail) friendIdExtra else null
                    )
                }
            }
        }
    }
}
