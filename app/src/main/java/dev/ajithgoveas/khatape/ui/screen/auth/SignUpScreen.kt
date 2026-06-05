package dev.ajithgoveas.khatape.ui.screen.auth

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.ajithgoveas.khatape.ui.theme.LocalKhataColors
import dev.ajithgoveas.khatape.ui.components.PillTextField

@Composable
fun SignUpScreen(
    uiState: AuthUiState,
    onEvent: (AuthEvent) -> Unit,
    sideEffect: kotlinx.coroutines.flow.SharedFlow<AuthSideEffect>,
    onNavigateToLogin: () -> Unit,
    onNavigateToHome: () -> Unit,
) {
    val context = LocalContext.current
    val khataColors = LocalKhataColors.current

    // Animation States
    val visibleState = remember {
        MutableTransitionState(initialState = false).apply { targetState = true }
    }

    LaunchedEffect(sideEffect) {
        sideEffect.collect { effect ->
            when (effect) {
                is AuthSideEffect.MapsToHome -> onNavigateToHome()
                is AuthSideEffect.ShowToast -> {
                    Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = innerPadding.calculateBottomPadding())
        ) {
            // --- 1. DARK IMMERSIVE HEADER ---
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(khataColors.headerSurface)
                        .statusBarsPadding()
                        .padding(horizontal = 32.dp)
                        .padding(top = 32.dp, bottom = 12.dp)
                ) {
                    Column(verticalArrangement = Arrangement.Center) {
                        // Branding Logo
                        AnimatedVisibility(
                            visibleState = visibleState,
                            enter = fadeIn(tween(1000)) + slideInVertically(
                                initialOffsetY = { -30 },
                                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
                            )
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .background(
                                            color = khataColors.onHeaderSurface,
                                            shape = RoundedCornerShape(12.dp)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "K",
                                        color = khataColors.headerSurface,
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontWeight = FontWeight.Black,
                                            fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                                        )
                                    )
                                }
                                Text(
                                    text = "KhataPe",
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = 0.5.sp
                                    ),
                                    color = khataColors.onHeaderSurface
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // Headlines
                        AnimatedVisibility(
                            visibleState = visibleState,
                            enter = fadeIn(tween(1000, 200)) + slideInVertically { 20 }
                        ) {
                            Column {
                                Text(
                                    text = "Create Account",
                                    style = MaterialTheme.typography.headlineLarge.copy(
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = (-1.2).sp
                                    ),
                                    color = khataColors.onHeaderSurface
                                )
                                Text(
                                    text = "Join the community and start tracking your split flows.",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = khataColors.onHeaderSurface.copy(alpha = 0.75f),
                                    lineHeight = 24.sp
                                )
                            }
                        }
                    }
                }
            }

            // --- 2. INTERACTIVE BRIDGE PANEL ---
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface)
                ) {
                    // Background Color Bridge
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp)
                            .background(khataColors.headerSurface)
                    )

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 30.dp),
                        shape = RoundedCornerShape(topStart = 40.dp, topEnd = 40.dp),
                        color = MaterialTheme.colorScheme.surface
                    ) {
                        Column(
                            modifier = Modifier
                                .padding(top = 32.dp)
                                .navigationBarsPadding()
                                .padding(horizontal = 32.dp),
                            verticalArrangement = Arrangement.spacedBy(18.dp)
                        ) {
                            // Error Feedback Interaction
                            AnimatedVisibility(
                                visible = uiState.isError,
                                enter = fadeIn() + slideInVertically(),
                                exit = fadeOut()
                            ) {
                                uiState.errorMessage?.let { msg ->
                                    Surface(
                                        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.4f),
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = msg,
                                            color = MaterialTheme.colorScheme.error,
                                            style = MaterialTheme.typography.bodyMedium,
                                            modifier = Modifier.padding(14.dp)
                                        )
                                    }
                                }
                            }

                            PillTextField(
                                value = uiState.name,
                                onValueChange = { onEvent(AuthEvent.OnNameChanged(it)) },
                                placeholder = "Full Name",
                                leadingIcon = Icons.Rounded.Person
                            )

                            PillTextField(
                                value = uiState.email,
                                onValueChange = { onEvent(AuthEvent.OnEmailChanged(it)) },
                                placeholder = "Email Address",
                                leadingIcon = Icons.Rounded.Email,
                                keyboardType = KeyboardType.Email
                            )

                            PillTextField(
                                value = uiState.mobile,
                                onValueChange = { onEvent(AuthEvent.OnMobileChanged(it)) },
                                placeholder = "Mobile Number",
                                leadingIcon = Icons.Rounded.Phone,
                                keyboardType = KeyboardType.Phone
                            )

                            PillTextField(
                                value = uiState.password,
                                onValueChange = { onEvent(AuthEvent.OnPasswordChanged(it)) },
                                placeholder = "Password",
                                leadingIcon = Icons.Rounded.Lock,
                                isPassword = true
                            )

                            PillTextField(
                                value = uiState.confirmPassword,
                                onValueChange = { onEvent(AuthEvent.OnConfirmPasswordChanged(it)) },
                                placeholder = "Confirm Password",
                                leadingIcon = Icons.Rounded.Lock,
                                isPassword = true
                            )

                            // Refined Terms Section
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                            ) {
                                Checkbox(
                                    checked = uiState.termsAccepted,
                                    onCheckedChange = { onEvent(AuthEvent.OnTermsAcceptedChanged(it)) },
                                    colors = CheckboxDefaults.colors(
                                        checkedColor = MaterialTheme.colorScheme.primary,
                                        uncheckedColor = MaterialTheme.colorScheme.outline.copy(
                                            alpha = 0.5f
                                        ),
                                        checkmarkColor = MaterialTheme.colorScheme.onPrimary
                                    )
                                )
                                Text(
                                    text = "I agree to the Terms & Privacy Policy",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.clickable { onEvent(AuthEvent.OnTermsAcceptedChanged(!uiState.termsAccepted)) }
                                )
                            }

                            Button(
                                onClick = { onEvent(AuthEvent.OnRegisterClicked) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(64.dp)
                                    .clip(RoundedCornerShape(20.dp)),
                                shape = RoundedCornerShape(20.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                enabled = !uiState.isLoading,
                                elevation = ButtonDefaults.buttonElevation(
                                    defaultElevation = 0.dp,
                                    pressedElevation = 4.dp
                                )
                            ) {
                                if (uiState.isLoading) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(24.dp),
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        strokeWidth = 3.dp
                                    )
                                } else {
                                    Text(
                                        text = "Create Account",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Black,
                                            letterSpacing = 0.5.sp
                                        )
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 12.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Already have an account? ",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "Login",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    ),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { onNavigateToLogin() }
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(32.dp))
                        }
                    }
                }
            }
        }
    }
}
