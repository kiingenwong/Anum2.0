package com.example.anum2.ui.navigation

import android.content.Intent
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.*
import com.example.anum2.ui.screens.feature.map.WaterMap
import com.example.anum2.ui.screens.home.HomeScreen
import com.example.anum2.ui.screens.feature.scanner.domain.WaterScanner
import com.example.anum2.ui.screens.home.feature.meter.WaterMeter
import com.example.anum2.ui.screens.home.feature.scanner.domain.ScannerGuide
import com.example.anum2.ui.screens.home.feature.scanner.domain.WaterFPRanking
import com.example.anum2.ui.utils.BottomNavigationBar
import com.unity3d.player.UnityPlayerGameActivity

@Composable
fun MainScaffold() {

    val navController = rememberNavController()
    val context = LocalContext.current

    val bottomRoutes = listOf(
        "home",
        "map",
        "scan",
        "water_meter",
        "message"
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val selectedIndex = bottomRoutes.indexOf(currentRoute).let {
        if (it == -1) 0 else it
    }

    Scaffold(
        bottomBar = {
            BottomNavigationBar(
                selectedIndex = selectedIndex,
                onItemSelected = { index ->
                    if (index == 3) { // Water Meter Icon clicked
                        val intent = Intent(context, UnityPlayerGameActivity::class.java).apply {
                            addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        intent.putExtra("sceneName", "ARWaterMeterScene")
                        context.startActivity(intent)
                    } else {
                        navController.navigate(bottomRoutes[index]) {
                            launchSingleTop = true
                            restoreState = true
                            popUpTo(bottomRoutes[0]) {
                                saveState = true
                            }
                        }
                    }
                }
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->

        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier
                .padding(
                    top = innerPadding.calculateTopPadding() * 0,
                    bottom = innerPadding.calculateBottomPadding() * 0
                )
        ) {

            composable("home") {
                HomeScreen()
            }

            composable("scanner") {
                WaterScanner(
                    onBackHomeClick = {
                        navController.navigate("home")
                    },
                    onGuideClick = {
                        navController.navigate("scanner_guide")
                    },
                    onRankingClick = {
                        navController.navigate("water_fp_ranking")
                    }
                )
            }

            composable("map") {
                WaterMap(
                    onBackHomeClick = {
                        navController.navigate("home")
                    }
                )
            }

            composable("water_meter") {
                WaterMeter(navController)
            }

            // Non-bottom navigation bar
            composable("scanner_guide") {
                ScannerGuide(navController)
            }

            composable("water_fp_ranking") {
                WaterFPRanking(navController)
            }
        }
    }
}
