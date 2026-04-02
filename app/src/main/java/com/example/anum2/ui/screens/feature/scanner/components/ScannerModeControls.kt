package com.example.anum2.ui.screens.home.feature.scanner.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.anum2.ui.screens.home.feature.scanner.domain.ScannerMode

@Composable
fun ScannerModeControls(
    mode: ScannerMode,
    onModeChange: (ScannerMode) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Spacer(modifier = Modifier.height(36.dp))

        Row(
            modifier = Modifier
                .height(48.dp)
                .clip(RoundedCornerShape(32.dp))
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            // Recognition tab
            Box(
                modifier = Modifier
                    .height(40.dp)
                    .clip(RoundedCornerShape(32.dp))
                    .background(
                        if (mode == ScannerMode.RECOGNITION)
                            MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.surface
                    )
            ) {
                TextButton(onClick = { onModeChange(ScannerMode.RECOGNITION) }) {
                    Text(
                        "Recognition",
                        color = if (mode == ScannerMode.RECOGNITION)
                            MaterialTheme.colorScheme.surface
                        else MaterialTheme.colorScheme.onSecondary
                    )
                }
            }

            // Detection tab
            Box(
                modifier = Modifier
                    .height(40.dp)
                    .clip(RoundedCornerShape(32.dp))
                    .background(
                        if (mode == ScannerMode.DETECTION)
                            MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.surface
                    )
            ) {
                TextButton(onClick = { onModeChange(ScannerMode.DETECTION) }) {
                    Text(
                        "Detection",
                        color = if (mode == ScannerMode.DETECTION)
                            MaterialTheme.colorScheme.surface
                        else MaterialTheme.colorScheme.onSecondary
                    )
                }
            }
        }
    }
}