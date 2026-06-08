package com.example.anum2.ui.screens.settings

import android.Manifest
import android.content.Intent
import com.google.firebase.auth.FirebaseAuth
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.anum2.R
import com.example.anum2.ui.general.design.FigmaTopBar
import com.example.anum2.ui.general.design.GlassCard
import com.example.anum2.ui.general.design.ScreenBackground
import com.example.anum2.ui.theme.DarkPrimaryBlue
import com.example.anum2.ui.theme.LocalDarkTheme
import com.example.anum2.ui.theme.ThemeMode

// Settings hub: profile shortcut, password / permissions / notifications toggles, the
// light/dark theme picker, About & FAQ dialogs, and logout. Theme and notification state are
// owned by MainActivity and passed in, so changes here persist app-wide.
@Composable
fun SettingsScreen(
    onLogoutClick: () -> Unit,
    onBackClick: () -> Unit,
    onResetClick: () -> Unit,
    onEditProfileClick: () -> Unit,
    onChatClick: () -> Unit = {},
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    onThemeModeChange: (ThemeMode) -> Unit = {},
    notificationsEnabled: Boolean = true,
    onNotificationsEnabledChange: (Boolean) -> Unit = {}
) {
    val context = LocalContext.current
    val textColor = MaterialTheme.colorScheme.onBackground
    var showAboutDialog by remember { mutableStateOf(false) }
    var showFaqDialog by remember { mutableStateOf(false) }

    val notificationsLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> onNotificationsEnabledChange(granted) }

    // Permissions can only be changed in Android's own settings, so we deep-link there.
    val openAppSettings = {
        context.startActivity(
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", context.packageName, null)
            }
        )
    }

    if (showAboutDialog) AboutDialog(onDismiss = { showAboutDialog = false })
    if (showFaqDialog) FaqDialog(
        onDismiss = { showFaqDialog = false },
        onChatClick = {
            showFaqDialog = false
            onChatClick()
        }
    )

    ScreenBackground {
        FigmaTopBar(title = "Settings", showBack = true, onBackClick = onBackClick)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 123.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp)
        ) {
            // Profile card
            GlassCard(modifier = Modifier.fillMaxWidth(), onClick = onEditProfileClick) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.avatar),
                            contentDescription = null,
                            modifier = Modifier.size(35.dp),
                            tint = Color.Unspecified
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text("User Name", color = textColor, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Text("App User", color = textColor.copy(alpha = 0.6f), fontSize = 12.sp)
                    }
                    Text("›", color = textColor, fontSize = 22.sp, fontWeight = FontWeight.Light)
                }
            }

            Spacer(Modifier.size(20.dp))
            Text(
                "Other settings",
                color = textColor.copy(alpha = 0.6f),
                fontSize = 13.sp,
                modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
            )

            // Group 1: account + permission settings
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    SettingsItem(R.drawable.forgot_pass, "Password", onClick = onResetClick)
                    SettingsDivider()
                    SettingsItem(R.drawable.permissions, "Permissions", onClick = openAppSettings)
                    SettingsDivider()
                    SettingsToggleItem(
                        icon = R.drawable.notification,
                        label = "Notifications",
                        checked = notificationsEnabled,
                        onCheckedChange = { enabled ->
                            // Turning notifications on for the first time on Android 13+ needs
                            // the runtime permission; older versions just flip the flag.
                            if (enabled) {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    notificationsLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    onNotificationsEnabledChange(true)
                                }
                            } else {
                                onNotificationsEnabledChange(false)
                            }
                        }
                    )
                    SettingsDivider()
                    AppearanceItem(themeMode = themeMode, onThemeModeChange = onThemeModeChange)
                }
            }

            Spacer(Modifier.size(16.dp))

            // Group 2: app info + destructive
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    SettingsItem(R.drawable.info, "About application", onClick = { showAboutDialog = true })
                    SettingsDivider()
                    SettingsItem(R.drawable.faq, "Help/FAQ", onClick = { showFaqDialog = true })
                    SettingsDivider()
                    SettingsItem(
                        icon = R.drawable.logout,
                        label = "Logout",
                        labelColor = Color(0xFFD32F2F),
                        iconTint = Color(0xFFD32F2F),
                        onClick = {
                            FirebaseAuth.getInstance().signOut()
                            onLogoutClick()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun AboutDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("About Anum 2.0", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
        },
        text = {
            Column {
                Text("Version 1.0.0", color = MaterialTheme.colorScheme.onBackground, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                Spacer(Modifier.size(8.dp))
                Text(
                    "Anum 2.0 is an industrial water monitoring application integrating IoT, Machine Learning, and Augmented Reality to help you track and manage water usage efficiently.",
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f),
                    fontSize = 13.sp
                )
                Spacer(Modifier.size(10.dp))
                Text("Features", color = MaterialTheme.colorScheme.onBackground, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.size(4.dp))
                listOf(
                    "Real-time water flow monitoring",
                    "AI-powered water system detection",
                    "AR-based water meter reading",
                    "Water usage history & cost tracking",
                    "Interactive water quality map"
                ).forEach { feature ->
                    Text("• $feature", color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f), fontSize = 12.sp)
                }
                Spacer(Modifier.size(10.dp))
                Text(
                    "Contact: anumapp0727@gmail.com",
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                    fontSize = 11.sp
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("OK", color = MaterialTheme.colorScheme.onBackground, fontWeight = FontWeight.Bold)
            }
        },
        containerColor = MaterialTheme.colorScheme.surface
    )
}

@Composable
private fun FaqDialog(
    onDismiss: () -> Unit,
    onChatClick: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Help / FAQ", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
        },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                FaqItem(
                    q = "How do I scan a water system?",
                    a = "Go to the Scanner tab, point your camera at the water system, and wait for the AI to detect it automatically."
                )
                FaqItem(
                    q = "How is the water usage cost calculated?",
                    a = "Enter your current and previous meter readings in the Water Meter tab. " +
                            "Cost is calculated using Sarawak's tiered industrial water tariff, which depends on your division. " +
                            "View the full table from Home → Tariff."
                )
                FaqItem(
                    q = "What is the Water Footprint Ranking?",
                    a = "It shows a ranked list of detected water devices with their flow rates, total water usage, and GPS coordinates."
                )
                FaqItem(
                    q = "How does the AR meter reading work?",
                    a = "Open the Water Meter tab and point your camera at the physical meter. AR overlays real-time readings on the screen."
                )
                FaqItem(
                    q = "My location is not showing on the map.",
                    a = "Enable Location access in Settings. Once granted, your position appears as a blue dot on the Water Map."
                )
                Spacer(Modifier.size(12.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.primary)
                        .clickable(onClick = onChatClick)
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "Chat with AI",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = MaterialTheme.colorScheme.onBackground, fontWeight = FontWeight.Bold)
            }
        },
        containerColor = MaterialTheme.colorScheme.surface
    )
}

@Composable
private fun FaqItem(q: String, a: String) {
    Column(Modifier.padding(bottom = 12.dp)) {
        Text(q, color = MaterialTheme.colorScheme.onBackground, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.size(3.dp))
        Text(a, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.75f), fontSize = 12.sp)
    }
}

@Composable
private fun SettingsItem(
    icon: Int,
    label: String,
    labelColor: Color = MaterialTheme.colorScheme.onBackground,
    iconTint: Color = if (LocalDarkTheme.current) DarkPrimaryBlue else Color(0xFF5DA9F7),
    onClick: () -> Unit = {}
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        Icon(painterResource(icon), null, tint = iconTint, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(16.dp))
        Text(label, color = labelColor, fontSize = 14.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
        Text("›", color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.45f), fontSize = 20.sp)
    }
}

@Composable
private fun SettingsToggleItem(
    icon: Int,
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp)
    ) {
        Icon(painterResource(icon), null, tint = if (LocalDarkTheme.current) DarkPrimaryBlue else Color(0xFF5DA9F7), modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(16.dp))
        Text(label, color = MaterialTheme.colorScheme.onBackground, fontSize = 14.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = MaterialTheme.colorScheme.primary,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = Color(0xFFCCCCCC)
            )
        )
    }
}

@Composable
private fun AppearanceItem(
    themeMode: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                painterResource(R.drawable.night_mode),
                null,
                tint = if (LocalDarkTheme.current) DarkPrimaryBlue else Color(0xFF5DA9F7),
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(16.dp))
            Text(
                "Appearance",
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
        }
        Spacer(Modifier.size(10.dp))
        ThemeModeSelector(selected = themeMode, onChange = onThemeModeChange)
    }
}

// The segmented Light / Default / Dark switch under the Appearance row.
@Composable
private fun ThemeModeSelector(
    selected: ThemeMode,
    onChange: (ThemeMode) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.5f))
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        listOf(ThemeMode.LIGHT to "Light", ThemeMode.SYSTEM to "Default", ThemeMode.DARK to "Dark")
            .forEach { (mode, label) ->
                val isSelected = selected == mode
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent)
                        .clickable { onChange(mode) }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.55f),
                        fontSize = 13.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }
    }
}

@Composable
private fun SettingsDivider() {
    HorizontalDivider(
        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
        modifier = Modifier.padding(horizontal = 16.dp)
    )
}
