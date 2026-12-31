package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AppStrings
import com.example.data.UserSettings
import com.example.ui.theme.SirajulRed

@Composable
fun SettingsScreen(
    settings: UserSettings,
    strings: AppStrings,
    onBack: () -> Unit,
    onDarkModeChange: (Boolean) -> Unit,
    onLanguageChange: (String) -> Unit,
    onNotificationsChange: (Boolean) -> Unit,
    onPrivateModeChange: (Boolean) -> Unit,
    onClearHistory: () -> Unit,
    onUpdateAccount: (name: String, handle: String, email: String) -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showAccountDialog by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }

    BackHandler(onBack = onBack)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp)
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("settings_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            Text(
                text = strings.settings,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
        HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outline)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(vertical = 8.dp)
        ) {
            // Account
            SettingsRow(
                icon = Icons.Filled.AccountCircle,
                title = strings.account,
                subtitle = "${settings.userName} • ${settings.userEmail}",
                onClick = { showAccountDialog = true },
                modifier = Modifier.testTag("settings_account_row")
            )

            // Privacy
            SettingsSwitchRow(
                icon = Icons.Filled.Lock,
                title = strings.privacy,
                subtitle = strings.privateHistory,
                checked = settings.privateMode,
                onCheckedChange = onPrivateModeChange,
                modifier = Modifier.testTag("settings_privacy_switch")
            )

            SettingsRow(
                icon = Icons.Filled.DeleteSweep,
                title = strings.clearHistory,
                subtitle = if (strings.isBengali) "সব দেখা ভিডিওর তালিকা মুছে যাবে" else "Remove all watched videos from history",
                onClick = onClearHistory,
                modifier = Modifier.testTag("settings_clear_history_row")
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp), thickness = 0.5.dp)

            // Language
            SettingsRow(
                icon = Icons.Filled.Language,
                title = strings.language,
                subtitle = if (settings.isBengali) "বাংলা (Bengali)" else "English",
                onClick = { showLanguageDialog = true },
                modifier = Modifier.testTag("settings_language_row")
            )

            // Dark Mode
            SettingsSwitchRow(
                icon = Icons.Filled.DarkMode,
                title = strings.darkMode,
                subtitle = if (settings.darkMode) {
                    if (strings.isBengali) "চালু আছে" else "On"
                } else {
                    if (strings.isBengali) "বন্ধ আছে" else "Off"
                },
                checked = settings.darkMode,
                onCheckedChange = onDarkModeChange,
                modifier = Modifier.testTag("settings_dark_mode_switch")
            )

            // Notifications
            SettingsSwitchRow(
                icon = Icons.Filled.Notifications,
                title = strings.notifications,
                subtitle = if (strings.isBengali) "নতুন ভিডিওর খবর পাবেন" else "Get alerts for new uploads",
                checked = settings.notificationsEnabled,
                onCheckedChange = onNotificationsChange,
                modifier = Modifier.testTag("settings_notifications_switch")
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp), thickness = 0.5.dp)

            // Logout
            SettingsRow(
                icon = Icons.AutoMirrored.Filled.Logout,
                title = strings.logout,
                subtitle = if (strings.isBengali) "এই অ্যাকাউন্ট থেকে বের হন" else "Sign out of this account",
                iconTint = SirajulRed,
                titleColor = SirajulRed,
                onClick = { showLogoutDialog = true },
                modifier = Modifier.testTag("settings_logout_row")
            )

            Spacer(modifier = Modifier.height(24.dp))

            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Sirajul YouTube v1.0",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = strings.localDataNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }

    if (showAccountDialog) {
        var name by remember { mutableStateOf(settings.userName) }
        var handle by remember { mutableStateOf(settings.userHandle) }
        var email by remember { mutableStateOf(settings.userEmail) }
        AlertDialog(
            onDismissRequest = { showAccountDialog = false },
            title = { Text(strings.account) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text(if (strings.isBengali) "চ্যানেলের নাম" else "Channel name") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = handle,
                        onValueChange = { handle = it },
                        label = { Text(if (strings.isBengali) "হ্যান্ডেল" else "Handle") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text(if (strings.isBengali) "ইমেইল" else "Email") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onUpdateAccount(name, handle, email)
                        showAccountDialog = false
                    }
                ) { Text(strings.save, color = SirajulRed) }
            },
            dismissButton = {
                TextButton(onClick = { showAccountDialog = false }) {
                    Text(strings.cancel)
                }
            }
        )
    }

    if (showLanguageDialog) {
        AlertDialog(
            onDismissRequest = { showLanguageDialog = false },
            title = { Text(strings.language) },
            text = {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onLanguageChange("bn")
                                showLanguageDialog = false
                            }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = settings.isBengali,
                            onClick = {
                                onLanguageChange("bn")
                                showLanguageDialog = false
                            },
                            colors = RadioButtonDefaults.colors(selectedColor = SirajulRed)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("বাংলা (Bengali)", style = MaterialTheme.typography.bodyLarge)
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onLanguageChange("en")
                                showLanguageDialog = false
                            }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = !settings.isBengali,
                            onClick = {
                                onLanguageChange("en")
                                showLanguageDialog = false
                            },
                            colors = RadioButtonDefaults.colors(selectedColor = SirajulRed)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("English", style = MaterialTheme.typography.bodyLarge)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showLanguageDialog = false }) {
                    Text(strings.cancel)
                }
            }
        )
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text(strings.logout) },
            text = { Text(strings.logoutConfirm) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                        onLogout()
                    }
                ) { Text(strings.confirm, color = SirajulRed) }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text(strings.cancel)
                }
            }
        )
    }
}

@Composable
private fun SettingsRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconTint: Color = MaterialTheme.colorScheme.onSurface,
    titleColor: Color = MaterialTheme.colorScheme.onSurface
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = icon, contentDescription = title, tint = iconTint, modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium, color = titleColor)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Icon(
            imageVector = Icons.Filled.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SettingsSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = SirajulRed
            )
        )
    }
}
