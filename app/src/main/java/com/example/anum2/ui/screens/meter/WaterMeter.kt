package com.example.anum2.ui.screens.meter

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.unity3d.player.UnityPlayerGameActivity

@Composable
fun WaterMeter() {
    val context = LocalContext.current
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Button(onClick = {
            try {
                val intent = Intent(context, UnityPlayerGameActivity::class.java).apply {
                    // Standard flags for launching a Unity Activity
                    addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                // specify which Unity scene to load
                intent.putExtra("sceneName", "ARWaterMeterScene")
                context.startActivity(intent)
            } catch (e: Exception) {
                Toast.makeText(context, "Error launching AR: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }) {
            Text("Open AR Water Meter")
        }
    }
}
