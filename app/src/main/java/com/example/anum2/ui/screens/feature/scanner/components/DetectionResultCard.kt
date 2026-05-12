package com.example.anum2.ui.screens.home.feature.scanner.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun DetectionResultCard(
    objectName: String,
    flowRate: Float,
    totalLitres: Float
) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outline
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Detected Object: $objectName",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Flow Rate: %.2f L/min".format(flowRate),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = "Total Water Used: %.2f L".format(totalLitres),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
