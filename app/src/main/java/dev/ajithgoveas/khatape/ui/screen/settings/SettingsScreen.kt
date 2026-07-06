package dev.ajithgoveas.khatape.ui.screen.settings

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.SettingsSystemDaydream
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import dev.ajithgoveas.khatape.domain.repository.AuthState
import dev.ajithgoveas.khatape.ui.components.AvatarIcon
import dev.ajithgoveas.khatape.ui.components.AvatarSize
import dev.ajithgoveas.khatape.ui.components.NotificationRationaleDialog
import dev.ajithgoveas.khatape.ui.navigation.BottomNavigationBar
import dev.ajithgoveas.khatape.ui.navigation.AdaptiveNavigationRail
import dev.ajithgoveas.khatape.ui.theme.LocalKhataColors
import dev.ajithgoveas.khatape.ui.theme.LocalWindowSizeClass
import dev.ajithgoveas.khatape.ui.theme.WindowWidthSizeClass
import dev.ajithgoveas.khatape.ui.theme.model.AppTheme
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    navController: NavController,
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = koinViewModel()
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackBarHostState = remember { SnackbarHostState() }

    val currentTheme by viewModel.themeState.collectAsStateWithLifecycle()
    val budgetLimit by viewModel.budgetLimit.collectAsStateWithLifecycle()
    val notificationsEnabled by viewModel.notificationsEnabled.collectAsStateWithLifecycle()
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()

    val visibleState = remember { MutableTransitionState(false).apply { targetState = true } }

    var showThemeDialog by remember { mutableStateOf(false) }
    var showBudgetDialog by remember { mutableStateOf(false) }
    var showClearDataDialog by remember { mutableStateOf(false) }
    var showNotificationRationale by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { granted ->
            viewModel.onEvent(SettingsEvent.NotificationPermissionResult(granted))
            if (!granted) scope.launch { snackBarHostState.showSnackbar("Notifications restricted in system.") }
        }
    )

    LaunchedEffect(Unit) {
        viewModel.sideEffects.collect { effect ->
            when (effect) {
                is SettingsSideEffect.ShowSnackbar -> snackBarHostState.showSnackbar(effect.message)
                is SettingsSideEffect.ShowNotificationRationale -> showNotificationRationale = true
                is SettingsSideEffect.OpenNotificationSettings -> openNotificationSettings(context)
            }
        }
    }

    val windowSize = LocalWindowSizeClass.current
    val isCompact = windowSize.widthSizeClass == WindowWidthSizeClass.COMPACT

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.surface,
        bottomBar = { BottomNavigationBar(navController) },
        snackbarHost = { SnackbarHost(snackBarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            SettingsContent(
                userProfile = userProfile,
                currentTheme = currentTheme,
                budgetLimit = budgetLimit,
                notificationsEnabled = notificationsEnabled,
                appVersion = getAppVersion(context),
                visibleState = visibleState,
                innerPadding = innerPadding,
                onThemeClick = { showThemeDialog = true },
                onBudgetClick = { showBudgetDialog = true },
                onNotificationToggle = { enabled ->
                    handleNotificationToggle(
                        context,
                        enabled,
                        viewModel
                    )
                },
                onBackupClick = { scope.launch { snackBarHostState.showSnackbar("Backup feature coming soon!") } },
                onClearDataClick = { showClearDataDialog = true },
                onLogoutClick = { viewModel.logout() }
            )
        }
    }

    // --- Dialogs ---
    if (showThemeDialog) ThemeSelectionDialog(
        currentTheme,
        { viewModel.setTheme(it) },
        { showThemeDialog = false })
    if (showBudgetDialog) BudgetLimitBottomSheet(
        budgetLimit,
        { viewModel.updateBudgetLimit(it) },
        { showBudgetDialog = false })
    if (showClearDataDialog) ClearDataConfirmationDialog({
        viewModel.clearAllData {
            if (it) scope.launch {
                snackBarHostState.showSnackbar(
                    "Data cleared."
                )
            }
        }; showClearDataDialog = false
    }, { showClearDataDialog = false })
    if (showNotificationRationale) NotificationRationaleDialog({
        showNotificationRationale =
            false; if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) permissionLauncher.launch(
        android.Manifest.permission.POST_NOTIFICATIONS
    )
    }, { showNotificationRationale = false })
}

@Composable
private fun SettingsContent(
    userProfile: AuthState.Authenticated?,
    currentTheme: AppTheme,
    budgetLimit: Double,
    notificationsEnabled: Boolean,
    appVersion: String,
    visibleState: MutableTransitionState<Boolean>,
    innerPadding: PaddingValues,
    onThemeClick: () -> Unit,
    onBudgetClick: () -> Unit,
    onNotificationToggle: (Boolean) -> Unit,
    onBackupClick: () -> Unit,
    onClearDataClick: () -> Unit,
    onLogoutClick: () -> Unit
) {
    val khataColors = LocalKhataColors.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = innerPadding.calculateBottomPadding() + 40.dp)
    ) {
        item {
            SettingsHeader(innerPadding)
        }

        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(khataColors.headerSurface),
                contentAlignment = Alignment.TopCenter
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 80.dp),
                    shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
                    color = MaterialTheme.colorScheme.surface
                ) {
                    Spacer(modifier = Modifier.height(110.dp))
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 840.dp)
                        .padding(horizontal = 24.dp)
                        .padding(top = 32.dp)
                ) {
                    ProfileCard(
                        name = userProfile?.name ?: "User Account",
                        email = userProfile?.email ?: "khatape@offline.dev",
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 840.dp)
                        .padding(horizontal = 24.dp)
                ) {
                    Spacer(modifier = Modifier.height(12.dp))

                    SettingsGroup(title = "PREFERENCES") {
                        SettingsRow(
                            Icons.Rounded.Palette,
                            "App Theme",
                            "Customize your look",
                            currentTheme.name.lowercase().capitalizeWord(),
                            onThemeClick
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                        SettingsRow(
                            Icons.Rounded.AccountBalanceWallet,
                            "Monthly Budget",
                            "Track spend limits",
                            "₹${"%,.0f".format(budgetLimit)}",
                            onBudgetClick
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                        NotificationToggleRow(notificationsEnabled, onNotificationToggle)
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    SettingsGroup(title = "DATA & PRIVACY") {
                        SettingsRow(
                            Icons.Rounded.CloudUpload,
                            "Cloud Backup",
                            "Secure your records",
                            onClick = onBackupClick
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                        SettingsRow(
                            Icons.Rounded.DeleteForever,
                            "Wipe Data",
                            "Clear all transactions",
                            isDestructive = true,
                            onClick = onClearDataClick
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                        SettingsRow(
                            Icons.AutoMirrored.Rounded.Logout,
                            "Logout",
                            "Sign out safely",
                            onClick = onLogoutClick
                        )
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    SettingsGroup(title = "ABOUT") {
                        SettingsRow(Icons.Rounded.Info, "Version", appVersion)
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsHeader(innerPadding: PaddingValues) {
    val khataColors = LocalKhataColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(khataColors.headerSurface)
            .padding(
                top = innerPadding.calculateTopPadding() + 24.dp,
                bottom = 24.dp
            ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 840.dp)
                .padding(horizontal = 24.dp)
        ) {
            Text(
                text = "Settings",
                style = MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.Black,
                color = khataColors.onHeaderSurface,
                letterSpacing = (-1).sp
            )
            Text(
                text = "Manage your preferences & data",
                style = MaterialTheme.typography.labelLarge,
                color = khataColors.onHeaderSurface.copy(alpha = 0.6f),
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun ProfileCard(name: String, email: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
        shadowElevation = 12.dp
    ) {
        Row(modifier = Modifier.padding(24.dp), verticalAlignment = Alignment.CenterVertically) {
            AvatarIcon(name = name, size = AvatarSize.L)
            Spacer(modifier = Modifier.width(20.dp))
            Column {
                Text(
                    text = name,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Black
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = email,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun SettingsGroup(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Black,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(bottom = 12.dp, start = 8.dp)
        )
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.8f))
        ) {
            Column { content() }
        }
    }
}

@Composable
private fun SettingsRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    currentValue: String? = null,
    onClick: (() -> Unit)? = null,
    isDestructive: Boolean = false
) {
    val khataColors = LocalKhataColors.current
    val accentColor = if (isDestructive) khataColors.expense else MaterialTheme.colorScheme.primary

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(vertical = 16.dp, horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(accentColor.copy(alpha = 0.08f)), contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = accentColor, modifier = Modifier.size(24.dp))
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Black,
                color = if (isDestructive) khataColors.expense else MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.SemiBold
            )
        }
        if (currentValue != null) Text(
            text = currentValue,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Black,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(end = 8.dp)
        )
        if (onClick != null) Icon(
            Icons.Rounded.ChevronRight,
            null,
            tint = MaterialTheme.colorScheme.outlineVariant
        )
    }
}

@Composable
private fun NotificationToggleRow(enabled: Boolean, onToggle: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggle(!enabled) }
            .padding(vertical = 16.dp, horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Rounded.NotificationsActive,
                null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Notifications",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Black
            )
            Text(
                text = if (enabled) "Enabled" else "Disabled",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.SemiBold
            )
        }
        Switch(
            checked = enabled,
            onCheckedChange = onToggle,
            colors = SwitchDefaults.colors(
                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                checkedTrackColor = MaterialTheme.colorScheme.primary
            )
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ThemeSelectionDialog(
    current: AppTheme,
    onSelect: (AppTheme) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 24.dp, end = 24.dp, bottom = 48.dp)
        ) {
            Text(
                "Select Theme",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Black,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
            Spacer(modifier = Modifier.height(32.dp))
            AppTheme.entries.forEach { theme ->
                val selected = current == theme
                Surface(
                    onClick = { onSelect(theme); onDismiss() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    shape = RoundedCornerShape(20.dp),
                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(
                        alpha = 0.3f
                    ),
                    border = BorderStroke(
                        1.dp,
                        if (selected) Color.Transparent else MaterialTheme.colorScheme.outlineVariant
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            when (theme) {
                                AppTheme.LIGHT -> Icons.Rounded.LightMode; AppTheme.DARK -> Icons.Rounded.DarkMode; else -> Icons.Rounded.SettingsSystemDaydream
                            },
                            null,
                            tint = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Text(
                            theme.name.lowercase().capitalizeWord(),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = if (selected) FontWeight.Black else FontWeight.Bold,
                            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BudgetLimitBottomSheet(
    current: Double,
    onSave: (Double) -> Unit,
    onDismiss: () -> Unit
) {
    var value by remember { mutableStateOf(current.toInt().toString()) }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 24.dp, end = 24.dp, bottom = 48.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "Monthly Budget",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Black
            )
            Spacer(modifier = Modifier.height(32.dp))
            OutlinedTextField(
                value = value,
                onValueChange = { if (it.all { c -> c.isDigit() }) value = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Limit Amount", fontWeight = FontWeight.Bold) },
                prefix = {
                    Text(
                        "₹ ",
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.primary
                    )
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                textStyle = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black)
            )
            Spacer(modifier = Modifier.height(32.dp))
            Button(
                onClick = { onSave(value.toDoubleOrNull() ?: current); onDismiss() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                shape = RoundedCornerShape(20.dp)
            ) { Text("SAVE BUDGET LIMIT", fontWeight = FontWeight.Black) }
        }
    }
}

@Composable
private fun ClearDataConfirmationDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    val khataColors = LocalKhataColors.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(28.dp),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Rounded.Warning,
                    null,
                    tint = khataColors.expense
                ); Spacer(Modifier.width(16.dp)); Text(
                "Clear All Data",
                fontWeight = FontWeight.Black
            )
            }
        },
        text = {
            Text(
                "This action is permanent and will wipe all transactions.",
                style = MaterialTheme.typography.bodyMedium
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = khataColors.expense),
                shape = RoundedCornerShape(12.dp)
            ) { Text("Delete Everything") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } })
}

private fun getAppVersion(c: Context) = try {
    c.packageManager.getPackageInfo(c.packageName, 0).versionName ?: "Unknown"
} catch (_: Exception) {
    "Unknown"
}

private fun handleNotificationToggle(c: Context, enabled: Boolean, vm: SettingsViewModel) {
    if (enabled) {
        if (hasNotificationPermission(c)) vm.onEvent(SettingsEvent.ToggleNotifications(true)) else vm.onEvent(
            SettingsEvent.RequestNotificationPermission(shouldShowNotificationRationale(c))
        )
    } else vm.onEvent(SettingsEvent.ToggleNotifications(false))
}

private fun hasNotificationPermission(c: Context) =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) ContextCompat.checkSelfPermission(
        c,
        android.Manifest.permission.POST_NOTIFICATIONS
    ) == android.content.pm.PackageManager.PERMISSION_GRANTED else true

private fun shouldShowNotificationRationale(c: Context) = (c as? Activity)?.let {
    androidx.core.app.ActivityCompat.shouldShowRequestPermissionRationale(
        it,
        android.Manifest.permission.POST_NOTIFICATIONS
    )
} ?: false

private fun openNotificationSettings(c: Context) {
    val i = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
        putExtra(
            Settings.EXTRA_APP_PACKAGE,
            c.packageName
        ); addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }; runCatching { c.startActivity(i) }.onFailure {
        c.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = android.net.Uri.fromParts(
                "package",
                c.packageName,
                null
            ); addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        })
    }
}

fun String.capitalizeWord() =
    replaceFirstChar { if (it.isLowerCase()) it.titlecase(java.util.Locale.getDefault()) else it.toString() }
