package com.example.anum2.ui.screens.scanner.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.anum2.ui.screens.scanner.ScannerMode

@Composable
fun ScannerModeControls(
    mode: ScannerMode,
    onModeChange: (ScannerMode) -> Unit,
    onCreateClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (mode == ScannerMode.RECOGNITION) {
            Button(
                onClick = onCreateClick,
                modifier =  Modifier.width(120.dp),
                elevation = ButtonDefaults.buttonElevation(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Text(
                    "Create",
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
        }

        if (mode == ScannerMode.DETECTION) {
            Spacer(modifier = Modifier.height(12.dp))

            val objectId = "obj_test" //Testing

//            repository.getRecognitionModel(objectId) { model ->
//                detectionResult = model
//            }
        }

        Spacer(modifier = Modifier.height(36.dp))

        Row(
            modifier = Modifier
                .height(48.dp)
                .clip(RoundedCornerShape(32.dp))
                .background(color = MaterialTheme.colorScheme.surface)
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .height(40.dp)
                    .clip(RoundedCornerShape(32.dp))
                    .background(
                        if (mode == ScannerMode.RECOGNITION)
                            MaterialTheme.colorScheme.primary
                        else
                            MaterialTheme.colorScheme.surface
                    )
            ) {
                TextButton(onClick = { onModeChange(ScannerMode.RECOGNITION) },) {
                    Text(
                        text = "Recognition",
                        color = if (mode == ScannerMode.RECOGNITION)
                            MaterialTheme.colorScheme.surface
                        else MaterialTheme.colorScheme.onSecondary
                    )
                }
            }

            Box(
                modifier = Modifier
                    .height(40.dp)
                    .clip(RoundedCornerShape(32.dp))
                    .background(
                        if (mode == ScannerMode.DETECTION)
                            MaterialTheme.colorScheme.primary
                        else
                            MaterialTheme.colorScheme.surface
                    )
            ) {
                TextButton(onClick = { onModeChange(ScannerMode.DETECTION) }) {
                    Text(
                        text = "Detection",
                        color = if (mode == ScannerMode.DETECTION)
                            MaterialTheme.colorScheme.surface
                        else MaterialTheme.colorScheme.onSecondary
                    )
                }
            }
        }
    }
}