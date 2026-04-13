package com.example.anum2.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.*
import com.example.anum2.ui.screens.feature.map.WaterMap
import com.example.anum2.ui.screens.home.HomeScreen
import com.example.anum2.ui.screens.feature.scanner.domain.WaterScanner
import com.example.anum2.ui.screens.home.feature.meter.WaterMeter
import com.example.anum2.ui.screens.home.feature.scanner.domain.ScannerGuide
import com.example.anum2.ui.screens.home.feature.scanner.domain.WaterFPRanking
import com.example.anum2.ui.utils.BottomNavigationBar

@Composable
fun MainScaffold() {

    val navController = rememberNavController()

    val bottomRoutes = listOf(
        "home",
        "scanner",
        "map",
        "water_meter"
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
                    navController.navigate(bottomRoutes[index]) {
                        launchSingleTop = true
                        restoreState = true
                        popUpTo(bottomRoutes[0]) {
                            saveState = true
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
                WaterMap()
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
