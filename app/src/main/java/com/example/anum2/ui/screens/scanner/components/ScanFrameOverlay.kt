package com.example.anum2.ui.screens.scanner.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.anum2.R

@Composable
fun ScanFrameOverlay() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(R.drawable.qr_scan),
            contentDescription = "Scan Frame",
            modifier = Modifier
                .size(380.dp)
                .offset(y = (-40).dp),
            contentScale = ContentScale.Fit
        )
    }
}