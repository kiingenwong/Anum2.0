package com.example.anum2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.anum2.ui.navigation.HomeScreen
import com.example.anum2.ui.navigation.WaterMap
import com.example.anum2.ui.navigation.WaterMeter
import com.example.anum2.ui.navigation.WaterScanner
import com.example.anum2.ui.screens.HomeScreen
import com.example.anum2.ui.screens.WaterMeterScreen
import com.example.anum2.ui.theme.Anum2Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Anum2Theme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    val navController = rememberNavController()
                    NavHost(
                        navController = navController,
                        startDestination = HomeScreen,
                        modifier = Modifier.padding(innerPadding)) {
                        composable<HomeScreen> {
                            HomeScreen(navController)
                        }
                        composable<WaterScanner> {

                        }
                        composable<WaterMap> {

                        }
                        composable<WaterMeter> {
                            WaterMeterScreen()
                        }
                    }
                }
            }
        }
    }
}