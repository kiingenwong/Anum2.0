package com.example.anum2.ui.screens.home.feature.scanner.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp

@Composable
fun ScanFrameOverlay() {
    val infiniteTransition = rememberInfiniteTransition(label = "")

    val animatedOffset by infiniteTransition.animateFloat(
        initialValue = -190f,
        targetValue = 190f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 1800,
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = ""
    )

    BoxWithConstraints(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        val frameWidth = 320.dp
        val frameHeight = 380.dp

        val dynamicOffset = maxHeight * 0.12f

        Box(
            modifier = Modifier
                .width(frameWidth)
                .height(frameHeight)
                .offset(y = dynamicOffset)
        ) {

            // Glow layer
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(24.dp)
                    .offset(y = animatedOffset.dp)
                    .graphicsLayer {
                        scaleY = 1.15f
                    }
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color(0x2200E5FF),
                                Color(0x6600E5FF),
                                Color(0x9100E5FF),
                                Color(0xAA00E5FF)
                            )
                        ),
                        shape = RoundedCornerShape(
                            topStart = 24.dp,
                            topEnd = 24.dp
                        )
                    )
            )

            // Sharp center line
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .offset(y = animatedOffset.dp + 24.dp)
                    .background(Color(0xFF00E5FF))
            )
        }
    }
}