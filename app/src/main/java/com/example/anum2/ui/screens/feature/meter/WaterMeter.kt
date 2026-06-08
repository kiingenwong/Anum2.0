package com.example.anum2.ui.screens.feature.meter

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.anum2.R
import com.example.anum2.core.ar.UnityReadyBridge
import com.example.anum2.core.ar.UnityScene
import com.example.anum2.core.repository.MeterHistoryRepo
import com.example.anum2.core.repository.UserProfileRepo
import com.google.firebase.auth.FirebaseAuth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import com.example.anum2.ui.general.design.FigmaActionIcon
import com.example.anum2.ui.general.design.FigmaPrimaryButton
import com.example.anum2.ui.general.design.FigmaTopBar
import com.example.anum2.ui.general.design.GlassCard
import com.example.anum2.ui.general.design.GuideStep


// The AR Water Meter screen. The Unity camera feed shows through behind this (which is why the
// root is a plain Box, not ScreenBackground). On top sits a glass card with either a hint or
// the cost calculator, plus a help dialog. Readings are 8 digits where the last 4 are decimals.
@Composable
fun WaterMeter(
    onNavigateToResult: (prevDigits: String, currDigits: String) -> Unit = { _, _ -> },
    onHistoryClick: () -> Unit = {}
) {
    // Wait until Unity has booted, then ask it to load the model-target (meter) scene.
    val unityReady by UnityReadyBridge.ready.collectAsState()

    LaunchedEffect(unityReady) {
        if (unityReady) UnityScene.loadMeter()
    }

    var showHelpPanel by remember { mutableStateOf(false) }
    var showCalculationPanel by remember { mutableStateOf(false) }
    var previousReading by rememberSaveable { mutableStateOf("") }
    var currentReading by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf("") }

    var companyCode by remember { mutableStateOf("") }
    LaunchedEffect(Unit) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return@LaunchedEffect
        UserProfileRepo().loadProfile(uid).onSuccess { companyCode = it?.companyCode ?: "" }
    }
    // Pre-fill "previous reading" from the latest saved history entry so the user only types
    // the new number.
    val historyRepo = remember(companyCode) {
        if (companyCode.isNotEmpty()) MeterHistoryRepo(companyCode) else null
    }
    DisposableEffect(historyRepo) {
        val cancel = historyRepo?.listenLatest { latest ->
            previousReading = latest?.current ?: ""
        }
        onDispose { cancel?.invoke() }
    }

    Box(modifier = Modifier.fillMaxSize()) {

        FigmaTopBar(
            title = "Water Meter",
            actions = {
                FigmaActionIcon(
                    R.drawable.history,
                    "History",
                    onClick = onHistoryClick
                )
                FigmaActionIcon(
                    R.drawable.info,
                    "Info"
                ) {
                    showHelpPanel = !showHelpPanel
                }
            }
        )

        GlassCard(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(start = 12.dp, end = 12.dp, bottom = 120.dp)
                .fillMaxWidth()
                .wrapContentHeight()
        ) {
            if (showCalculationPanel) {
                CalculationPanel(
                    previousReading = previousReading,
                    currentReading = currentReading,
                    errorMessage = errorText,
                    onCurrentChange = { input ->
                        currentReading = input.filter { it.isDigit() }.take(8)
                        errorText = ""
                    },
                    onCalculate = {
                        when (val v = validateMeterReadings(
                            currentReading,
                            previousReading
                        )) {
                            is ValidationResult.Error -> errorText = v.message
                            ValidationResult.Ok -> {
                                errorText = ""
                                val prevToSend = previousReading
                                val currToSend = currentReading
                                // Save current as previous for next session (Firebase: persist later)
                                previousReading = currentReading
                                currentReading = ""
                                onNavigateToResult(prevToSend, currToSend)
                            }
                        }
                    },
                    onClose = {
                        showCalculationPanel = false
                        errorText = ""
                    }
                )
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Searching for meter",
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 17.sp
                    )
                    Text(
                        text = "Use the AR camera to scan and read the physical water meter in real time.",
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.82f),
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    FigmaPrimaryButton(
                        text = "Open Calculator",
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { showCalculationPanel = true }
                    )
                }
            }
        }

        if (showHelpPanel) {
            AlertDialog(
                onDismissRequest = { showHelpPanel = false },
                title = {
                    Text(
                        "How to Use Water Meter",
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.ExtraBold
                    )
                },
                text = {
                    Column(
                        modifier = Modifier.verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        GuideStep(
                            "1",
                            "Point the AR camera at the physical water meter."
                        )
                        GuideStep(
                            "2",
                            "Move closer until the AR overlay appears on the meter."
                        )
                        GuideStep(
                            "3",
                            "Tap Open Calculator to calculate usage and estimated cost."
                        )
                        GuideStep(
                            "4",
                            "Enter current reading digits only — no decimal point needed."
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            "How Meter Reading Works",
                            color = MaterialTheme.colorScheme.onBackground,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        Text(
                            "(D1 × 1000) + (D2 × 100) + (D3 × 10) + (D4 × 1)" +
                                    " +\n(D5 × 0.1) + (D6 × 0.01) + (D7 × 0.001) + (D8 × 0.0001)",
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f),
                            fontSize = 12.sp,
                            lineHeight = 18.sp
                        )
                        Text(
                            "Estimated Cost Formula",
                            color = MaterialTheme.colorScheme.onBackground,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        Text(
                            "Water Usage = Current − Previous",
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f),
                            fontSize = 12.sp
                        )
                        Text(
                            "Estimated Bill follows Sarawak's tiered industrial tariff. " +
                                    "Open Home → Tariff to view your division's rates.",
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f),
                            fontSize = 12.sp,
                            lineHeight = 18.sp
                        )
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showHelpPanel = false }) {
                        Text(
                            "Got it",
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            )
        }
    }
}

@Composable
private fun CalculationPanel(
    previousReading: String,
    currentReading: String,
    errorMessage: String,
    onCurrentChange: (String) -> Unit,
    onCalculate: () -> Unit,
    onClose: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "Water Meter Calculator",
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 17.sp,
            fontWeight = FontWeight.ExtraBold
        )
        Text(
            "Calculate estimated water usage and cost based on recorded meter readings.",
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.82f),
            fontSize = 12.sp,
            lineHeight = 18.sp
        )

        // Previous reading — display only (Firebase: will load latest saved reading)
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                "Previous Reading",
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = if (previousReading.isBlank()) "No previous reading"
                    else formatMeterReading(previousReading),
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.72f),
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
        }

        // Current reading — input digits only, auto-formatted
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                "Current Reading",
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                "Enter digits only — no decimal point needed (max 8 digits)",
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.55f),
                fontSize = 11.sp
            )
            OutlinedTextField(
                value = currentReading,
                onValueChange = onCurrentChange,
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                placeholder = {
                    Text("e.g. 00428700",
                        color = MaterialTheme.colorScheme.
                        onBackground.copy(alpha = 0.4f),
                        fontSize = 12.sp
                    )
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent,
                    cursorColor = MaterialTheme.colorScheme.onBackground
                ),
                modifier = Modifier.fillMaxWidth()
            )
            if (currentReading.isNotBlank()) {
                Text(
                    "= ${formatMeterReading(currentReading)} m³",
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.72f),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        if (errorMessage.isNotBlank()) {
            Text(
                text = errorMessage,
                color = Color(0xFFD32F2F),
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            FigmaPrimaryButton(
                "Close",
                modifier = Modifier.weight(1f),
                onClick = onClose
            )
            FigmaPrimaryButton(
                "Calculate",
                modifier = Modifier.weight(1f),
                onClick = onCalculate
            )
        }
    }
}

// Show the 8 digits as a reading in m³: first 4 are whole, last 4 are the decimal part.
private fun formatMeterReading(digits: String): String {
    val d = digits.filter { it.isDigit() }.takeLast(8).padStart(8, '0')
    return "${d.take(4)}.${d.drop(4)}"
}

// Tiny result type so validateMeterReadings can return either OK or a specific error message.

private sealed interface ValidationResult {
    data object Ok : ValidationResult
    data class Error(val message: String) : ValidationResult
}

// Current must be present and not lower than previous (the meter only counts up).
private fun validateMeterReadings(currentInput: String, previousInput: String): ValidationResult {
    if (currentInput.isBlank())
        return ValidationResult.Error("Please enter the current meter reading.")
    val current = parseNativeMeterReading(currentInput)
    val previous = parseNativeMeterReading(previousInput)
    if (previous > current)
        return ValidationResult.Error("Previous reading cannot exceed current reading!")
    return ValidationResult.Ok
}

// Convert the raw digit string into a real m³ value by weighting each of the 8 dials.
private fun parseNativeMeterReading(input: String): Float {
    if (input.isBlank()) return 0f
    val d = input
        .filter { it.isDigit() }
        .takeLast(8)
        .padStart(8, '0')
        .map { it.digitToInt() }
    return d[0] * 1000f + d[1] * 100f + d[2] * 10f + d[3] * 1f +
           d[4] * 0.1f + d[5] * 0.01f + d[6] * 0.001f + d[7] * 0.0001f
}
