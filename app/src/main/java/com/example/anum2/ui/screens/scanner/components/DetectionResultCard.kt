package com.example.anum2.ui.screens.scanner.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Date

@Composable
fun DetectionResultCard(
    objectName: String,
    waterUsage: Double,
    createdAt: Long
) {

    val formattedTime = SimpleDateFormat(
        "yyyy-MM-dd HH:mm",
        java.util.Locale.getDefault()
    ).format(Date(createdAt))

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Detected Object: $objectName",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text("Water Usage: $waterUsage L", color = MaterialTheme.colorScheme.onSurface)
        Text("Time per Use: 30 min", color = MaterialTheme.colorScheme.onSurface)
        Text("Cost: RM 0.71", color = MaterialTheme.colorScheme.onSurface)
        Text("Created At: $formattedTime", color = MaterialTheme.colorScheme.onSurface)
    }
}