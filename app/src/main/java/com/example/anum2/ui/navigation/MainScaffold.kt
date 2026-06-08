package com.example.anum2.ui.navigation

import android.app.NotificationManager
import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import kotlinx.coroutines.delay
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.*
import com.example.anum2.R
import com.example.anum2.core.model.NotificationModel
import com.example.anum2.core.repository.NotificationRepo
import com.example.anum2.core.repository.UserProfileRepo
import com.google.firebase.auth.FirebaseAuth
import com.example.anum2.ui.general.design.WifiWarningBanner
import com.example.anum2.ui.general.utils.BottomNavigationBar
import com.example.anum2.ui.screens.auth.CreateProfileScreen
import com.example.anum2.ui.screens.auth.ForgotPasswordScreen
import com.example.anum2.ui.screens.auth.LoginScreen
import com.example.anum2.ui.screens.auth.SignUpScreen
import com.example.anum2.ui.screens.feature.chat.AIChatScreen
import com.example.anum2.ui.screens.feature.map.WaterMap
import com.example.anum2.ui.screens.feature.meter.CostResultScreen
import com.example.anum2.ui.screens.feature.meter.HistoryScreen
import com.example.anum2.ui.screens.feature.meter.TariffInfoScreen
import com.example.anum2.ui.screens.feature.meter.UnityPlayerView
import com.example.anum2.ui.screens.feature.meter.WaterMeter
import com.example.anum2.ui.screens.feature.scanner.domain.WaterScanner
import com.example.anum2.ui.screens.home.HomeScreen
import com.example.anum2.ui.screens.home.NotificationsScreen
import com.example.anum2.ui.screens.home.feature.scanner.domain.RankingScreen
import com.example.anum2.ui.screens.settings.EditProfileScreen
import com.example.anum2.ui.screens.settings.ResetPasswordScreen
import com.example.anum2.ui.screens.settings.SettingsScreen
import com.example.anum2.ui.screens.splash.SplashScreen
import com.example.anum2.ui.theme.ThemeMode

// The heart of the app's UI. Owns the single NavController, every route, the bottom bar,
// the wifi banner, and the "new alert -> system notification" plumbing. MainActivity just
// drops this in and passes the theme/notification settings through.

// Watches the network and emits true while wifi or mobile data is connected.
// Used to show the "no connection" banner at the top of the screen.
@Composable
private fun rememberIsWifiConnected(): State<Boolean> {
    val context = LocalContext.current
    return produceState(initialValue = true) {
        val cm = context.getSystemService(ConnectivityManager::class.java)

        fun checkConnection(): Boolean {
            val caps = cm.getNetworkCapabilities(cm.activeNetwork) ?: return false
            return caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                    caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)
        }

        value = checkConnection()

        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) { value = checkConnection() }
            override fun onLost(network: Network) { value = checkConnection() }
            override fun onCapabilitiesChanged(network: Network, caps: NetworkCapabilities) {
                value = checkConnection()
            }
        }

        val request = NetworkRequest.Builder().build()
        cm.registerNetworkCallback(request, callback)
        awaitDispose { cm.unregisterNetworkCallback(callback) }
    }
}

@Composable
fun MainScaffold(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    onThemeModeChange: (ThemeMode) -> Unit = {},
    notificationsEnabled: Boolean = true,
    onNotificationsEnabledChange: (Boolean) -> Unit = {}
) {

    val navController = rememberNavController()
    val isWifiConnected by rememberIsWifiConnected()

    // System notification on new alert
    val context = LocalContext.current
    var companyCode by remember { mutableStateOf("") }
    LaunchedEffect(Unit) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return@LaunchedEffect
        UserProfileRepo().loadProfile(uid).onSuccess { companyCode = it?.companyCode ?: "" }
    }
    val notifRepo = remember(companyCode) {
        if (companyCode.isNotEmpty()) NotificationRepo(companyCode) else null
    }
    // Track which notification ids we've already seen so only genuinely new, unread alerts
    // pop a system notification. The first snapshot just seeds the set (no notifications).
    var knownIds by remember { mutableStateOf<Set<String>?>(null) }
    DisposableEffect(notifRepo) {
        val cancel = notifRepo?.listenAll { list ->
            val currentIds = list.map { it.id }.toSet()
            val prev = knownIds
            if (prev == null) {
                knownIds = currentIds
            } else {
                val newAlerts = list.filter { it.id !in prev && !it.read }
                if (notificationsEnabled && newAlerts.isNotEmpty()) {
                    newAlerts.forEach { alert -> showSystemNotif(context, alert) }
                }
                knownIds = currentIds
            }
        }
        onDispose { cancel?.invoke() }
    }

    var bannerVisible    by remember { mutableStateOf(false) }
    var bannerConnected  by remember { mutableStateOf(false) }
    var wasDisconnected  by remember { mutableStateOf(false) }

    // Show the banner the moment we drop offline, and once we reconnect flash a brief
    // "connected" state for 1.5s before hiding it again.
    LaunchedEffect(isWifiConnected) {
        if (!isWifiConnected) {
            wasDisconnected = true
            bannerConnected = false
            bannerVisible = true
        } else if (wasDisconnected) {
            bannerConnected = true
            delay(1500)
            bannerVisible = false
        }
    }

    var pendingEmail    by remember { mutableStateOf("") }
    var pendingPassword by remember { mutableStateOf("") }

    val bottomRoutes = listOf(
        "home",
        "map",
        "scanner",
        "water_meter",
        "message"
    )

    val arRoutes = setOf("scanner", "water_meter")

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Figure out which bottom-bar item to highlight from the current route.
    val isArRoute = currentRoute in arRoutes
    val isMapWithDevice = currentRoute == "map/{deviceId}"
    val selectedIndex = when {
        currentRoute == "home" -> 0
        currentRoute == "map" || isMapWithDevice -> 1
        currentRoute == "scanner" -> 2
        currentRoute == "water_meter" -> 3
        currentRoute == "message" -> 4
        else -> 0
    }

    val showBottomBar = currentRoute in bottomRoutes || isMapWithDevice

    Column(Modifier.fillMaxSize()) {

        AnimatedVisibility(
            visible = bannerVisible,
            enter = expandVertically(),
            exit = shrinkVertically()
        ) {
            WifiWarningBanner(connected = bannerConnected)
        }

        Scaffold(
            modifier = Modifier.weight(1f),
            bottomBar = {
                if (showBottomBar) {
                    BottomNavigationBar(
                        selectedIndex = selectedIndex,
                        onItemSelected = { index ->
                            navController.navigate(bottomRoutes[index]) {
                                launchSingleTop = true
                                restoreState = true
                                popUpTo(bottomRoutes[0]) {
                                    saveState = true
                                }
                            }
                        }
                    )
                }
            },
            containerColor = MaterialTheme.colorScheme.background
        ) { innerPadding ->

            Box(modifier = Modifier.fillMaxSize()) {

                // Persistent Unity/Vuforia host. Attached only while the user is on an AR
                // route (scanner / water_meter); the same composition slot is reused when
                // switching between AR routes, so the SurfaceView is not destroyed and
                // Vuforia keeps rendering — eliminating the ~1.5–2s camera/VIO cold restart
                // observed when each AR screen used to own its own UnityPlayerView.
                if (isArRoute) {
                    UnityPlayerView(modifier = Modifier.fillMaxSize())
                }

                NavHost(
                    navController = navController,
                    startDestination = "splash",
                    modifier = Modifier
                        .padding(
                            top = innerPadding.calculateTopPadding() * 0,
                            bottom = innerPadding.calculateBottomPadding() * 0
                        )
                ) {

                composable("splash") {
                    SplashScreen { isLoggedIn ->
                        navController.navigate(if (isLoggedIn) "home" else "login") {
                            popUpTo("splash") { inclusive = true }
                        }
                    }
                }

                composable("home") {
                    HomeScreen(
                        onSettingsClick = {
                            navController.navigate("settings")
                        },
                        onTariffClick = {
                            navController.navigate("tariff_info")
                        },
                        onHistoryClick = {
                            navController.navigate("history")
                        },
                        onDevicesClick = {
                            navController.navigate("water_fp_ranking")
                        }
                    )
                }

                composable("tariff_info") {
                    TariffInfoScreen(onBackClick = { navController.popBackStack() })
                }

                composable("scanner") {
                    WaterScanner()
                }

                composable("map") {
                    WaterMap(
                        onRankingClick = {
                            navController.navigate("water_fp_ranking")
                        }
                    )
                }

                composable("map/{deviceId}") { backStackEntry ->
                    val deviceId = backStackEntry.arguments?.getString("deviceId") ?: ""
                    WaterMap(
                        initialDeviceId = deviceId,
                        onRankingClick = {
                            navController.navigate("water_fp_ranking")
                        }
                    )
                }

                composable("water_meter") {
                    WaterMeter(
                        onNavigateToResult = { prevDigits, currDigits ->
                            navController.navigate("calculator/$prevDigits/$currDigits")
                        },
                        onHistoryClick = { navController.navigate("history") }
                    )
                }

                composable("water_fp_ranking") {
                    RankingScreen( onBackClick = { navController.popBackStack() } )
                }

                composable("message") {
                    NotificationsScreen(
                        onNotifClick = { deviceId ->
                            val target = if (deviceId.isNotEmpty()) "map/$deviceId" else "map"
                            navController.navigate(target) {
                                popUpTo(bottomRoutes[0]) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }

                composable("settings") {
                    SettingsScreen(
                        onLogoutClick = {
                            navController.navigate("login") {
                                popUpTo(0) { inclusive = true }
                            }
                        },
                        onBackClick = { navController.popBackStack() },
                        onResetClick = { navController.navigate("reset_password") },
                        onEditProfileClick = { navController.navigate("edit_profile") },
                        onChatClick = { navController.navigate("chat") },
                        themeMode = themeMode,
                        onThemeModeChange = onThemeModeChange,
                        notificationsEnabled = notificationsEnabled,
                        onNotificationsEnabledChange = onNotificationsEnabledChange
                    )
                }

                composable("chat") {
                    AIChatScreen(onBackClick = { navController.popBackStack() })
                }

                composable("reset_password") {
                    ResetPasswordScreen(onBackClick = { navController.popBackStack() })
                }

                composable("edit_profile") {
                    EditProfileScreen(onBackClick = { navController.popBackStack() })
                }

                composable("history") {
                    HistoryScreen(onBackClick = { navController.popBackStack() })
                }

                composable("calculator/{prevDigits}/{currDigits}") { backStackEntry ->
                    val prev = backStackEntry.arguments?.getString("prevDigits") ?: ""
                    val curr = backStackEntry.arguments?.getString("currDigits") ?: ""
                    CostResultScreen(
                        prevDigits = prev,
                        currDigits = curr,
                        onBackClick = { navController.popBackStack() }
                    )
                }

                composable("login") {
                    LoginScreen(
                        onSignupClick = { navController.navigate("signup") },
                        onForgotClick = { navController.navigate("forgot_password") },
                        onLoginClick = {
                            navController.navigate("home") {
                                popUpTo("login") { inclusive = true }
                            }
                        }
                    )
                }

                composable("signup") {
                    SignUpScreen(
                        onLoginClick = { navController.navigate("login") },
                        onSignupSuccess = { email, password ->
                            pendingEmail = email
                            pendingPassword = password
                            navController.navigate("create_profile")
                        }
                    )
                }

                composable("create_profile") {
                    CreateProfileScreen(
                        pendingEmail = pendingEmail,
                        pendingPassword = pendingPassword,
                        onDoneClick = {
                            pendingEmail = ""
                            pendingPassword = ""
                            navController.navigate("login") {
                                popUpTo("login") { inclusive = true }
                            }
                        }
                    )
                }

                composable("forgot_password") {
                    ForgotPasswordScreen(onBackClick = { navController.popBackStack() })
                }
                }
            }
        }
    }
}

// Builds and posts an Android system notification for a single water alert.
private fun showSystemNotif(context: Context, alert: NotificationModel) {
    val title = when (alert.type) {
        "high_flow" -> "High Flow Alert"
        "no_flow"   -> "No Flow Detected"
        else        -> "Water Alert"
    }
    val notif = NotificationCompat.Builder(context, "anum_alerts")
        .setSmallIcon(R.drawable.ic_check_circle)
        .setContentTitle(title)
        .setContentText(alert.message)
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setAutoCancel(true)
        .build()

    if (NotificationManagerCompat.from(context)
            .areNotificationsEnabled()) {
        context.getSystemService(NotificationManager::class.java)
            .notify(alert.id.hashCode(), notif)
    }
}
