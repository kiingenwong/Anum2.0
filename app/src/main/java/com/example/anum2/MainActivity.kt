package com.example.anum2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.app.ActivityCompat
import com.example.anum2.ui.navigation.MainScaffold
import com.example.anum2.ui.theme.Anum2Theme
import com.google.firebase.database.FirebaseDatabase

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        ActivityCompat.requestPermissions(
            this,
            arrayOf(android.Manifest.permission.CAMERA),
            0
        )

        enableEdgeToEdge()
        setContent {
            Anum2Theme {
                MainScaffold()
            }
        }
    }
}