package dev.ajithgoveas.khatape

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
import dev.ajithgoveas.khatape.data.local.PreferenceManager
import dev.ajithgoveas.khatape.ui.components.NotificationPermissionBanner
import dev.ajithgoveas.khatape.ui.theme.KhataPeTheme
import dev.ajithgoveas.khatape.ui.theme.model.AppTheme
import dev.ajithgoveas.khatape.domain.usecase.auth.CheckAuthStatusUseCase
import dev.ajithgoveas.khatape.domain.repository.AuthState
import org.koin.android.ext.android.inject

class MainActivity : ComponentActivity() {

    private val preferenceManager: PreferenceManager by inject()
    private val checkAuthStatusUseCase: CheckAuthStatusUseCase by inject()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(
                lightScrim = Color.TRANSPARENT,
                darkScrim = Color.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.auto(
                lightScrim = Color.TRANSPARENT,
                darkScrim = Color.TRANSPARENT
            )
        )

        // Read possible navigation extras from the notification tap
        val navigateToViewExpense =
            intent?.getBooleanExtra("navigate_to_view_expense", false) ?: false
        val expenseIdExtra = intent?.getLongExtra("expense_id", -1L)?.takeIf { it > 0L }

        setContent {
            val authState by checkAuthStatusUseCase().collectAsStateWithLifecycle(initialValue = null)
            val currentTheme by preferenceManager.themeFlow.collectAsStateWithLifecycle(initialValue = AppTheme.SYSTEM)
            val useDarkTheme = when (currentTheme) {
                AppTheme.LIGHT -> false
                AppTheme.DARK -> true
                else -> isSystemInDarkTheme()
            }

            var notifGranted by remember { mutableStateOf(isNotificationPermissionGranted()) }

            // Launcher for POST_NOTIFICATIONS
            val launcher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestPermission(),
                onResult = { granted ->
                    notifGranted = granted
                    // Log for debugging in dev
                    android.util.Log.d(
                        "MainActivity",
                        "POST_NOTIFICATIONS ${if (granted) "granted" else "denied"}"
                    )
                }
            )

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
                    // Show banner at top-level so user can request permission
                    NotificationPermissionBanner(
                        isGranted = notifGranted,
                        onRequestPermission = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                        }
                    )

                    // Pass the expense id (if any) to KhataPe so it can navigate
                    KhataPe(
                        isLoggedIn = isLoggedIn,
                        initialViewExpenseId = if (navigateToViewExpense) expenseIdExtra else null
                    )
                }
            }
        }
    }

    private fun isNotificationPermissionGranted(): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else true
}
