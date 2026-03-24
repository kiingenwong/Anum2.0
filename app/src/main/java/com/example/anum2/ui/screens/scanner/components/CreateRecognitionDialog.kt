package com.example.anum2.ui.screens.scanner.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun CreateRecognitionDialog(
    suggestedLabel: String,
    onDismiss: () -> Unit,
    onSave: (String, Double) -> Unit
) {

    var objectName by remember { mutableStateOf("") }
    var waterUsage by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,

        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        objectName,
                        waterUsage.toDoubleOrNull() ?: 0.0
                    )
                }
            ) {
                Text(
                    text = "Save",
                    color = MaterialTheme.colorScheme.surface)
            }
        },

        dismissButton = {
            Button(onClick = onDismiss) {
                Text(
                    text = "Cancel",
                    color = MaterialTheme.colorScheme.surface)
            }
        },

        title = {
            Text(
                text = "Create Recognition Model",
                color = MaterialTheme.colorScheme.onSecondary
            )
        },

        text = {
            Column {

                Text("Suggested Label: $suggestedLabel")

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = objectName,
                    onValueChange = { objectName = it },
                    label = { Text("Object Name") },
                    textStyle = LocalTextStyle.current.copy(
                        color = MaterialTheme.colorScheme.onSecondary
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = waterUsage,
                    onValueChange = { waterUsage = it },
                    label = { Text("Water Usage (L)") },
                    textStyle = LocalTextStyle.current.copy(
                        color = MaterialTheme.colorScheme.onSecondary
                    )
                )
            }
        }
    )
}