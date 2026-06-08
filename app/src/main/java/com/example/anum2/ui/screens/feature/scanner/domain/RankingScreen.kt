package com.example.anum2.ui.screens.home.feature.scanner.domain

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.anum2.R
import com.example.anum2.core.model.DeviceModel
import com.example.anum2.core.repository.DeviceRepo
import com.example.anum2.core.repository.UserProfileRepo
import com.google.firebase.auth.FirebaseAuth
import androidx.compose.runtime.LaunchedEffect
import com.example.anum2.ui.general.design.FigmaTopBar
import com.example.anum2.ui.general.design.GlassCard
import com.example.anum2.ui.general.design.ScreenBackground

// Water footprint leaderboard: lists every device sorted by total water used, with summary
// stats up top and a per-device online toggle. Data is live from DeviceRepo.
@Composable
fun RankingScreen(onBackClick: () -> Unit) {
    var companyCode by remember { mutableStateOf("") }
    LaunchedEffect(Unit) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return@LaunchedEffect
        UserProfileRepo().loadProfile(uid).onSuccess { companyCode = it?.companyCode ?: "" }
    }
    val repo = remember(companyCode) {
        if (companyCode.isNotEmpty()) DeviceRepo(companyCode) else null
    }
    var devices by remember { mutableStateOf(emptyList<DeviceModel>()) }

    DisposableEffect(repo) {
        val cancel = repo?.listenAllDevices { devices = it }
        onDispose { cancel?.invoke() }
    }

    // Combined water footprint across all devices, shown in the summary card.
    val totalLitres = devices.sumOf { it.totalLitres.toDouble() }

    ScreenBackground {
        FigmaTopBar(title = "Water Footprint Ranking", showBack = true, onBackClick = onBackClick)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 160.dp)
        ) {
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 28.dp)
                ) {
                    StatBlock(
                        "Total Devices",
                        "${devices.size}",
                        R.drawable.device,
                        Modifier.weight(0.8f)
                    )
                    StatBlock(
                        "Total Water Footprint",
                        "%.1f L".format(totalLitres),
                        R.drawable.splash,
                        Modifier.weight(1.2f)
                    )
                }
            }

            Spacer(Modifier.height(31.dp))

            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    RankingHeader()
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 8.dp),
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                    )
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(top = 4.dp, start = 8.dp, end = 8.dp, bottom = 12.dp)
                    ) {
                        if (devices.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 40.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "No devices found",
                                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                                    fontSize = 13.sp
                                )
                            }
                        } else {
                            // Highest water users first.
                            devices.sortedByDescending { it.totalLitres }.forEach { device ->
                                repo?.let { DeviceRow(device = device, repo = it) }
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 4.dp),
                                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(120.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun RankingHeader() {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Text(
            "Device",
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1.6f)
        )
        Text(
            "Flow\n(L/min)",
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.Center,
            lineHeight = 15.sp
        )
        Text(
            "Total\n(L)",
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(0.9f),
            textAlign = TextAlign.Center,
            lineHeight = 15.sp
        )
        Text(
            "Live",
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(0.9f),
            textAlign = TextAlign.End
        )
    }
}

// One device's row: name, flow rate, total litres, and a live on/off switch.
@Composable
private fun DeviceRow(device: DeviceModel, repo: DeviceRepo) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp)
    ) {
        Text(
            device.name.ifBlank { device.id },
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 12.sp,
            modifier = Modifier.weight(1.6f)
        )
        Text(
            "%.2f".format(device.flowRate),
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 12.sp,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.Center
        )
        Text(
            "%.1f".format(device.totalLitres),
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 12.sp,
            modifier = Modifier.weight(0.9f),
            textAlign = TextAlign.Center
        )
        Switch(
            checked = device.online,
            onCheckedChange = { repo.setOnline(device.id, it) },
            modifier = Modifier
                .weight(0.9f)
                .wrapContentWidth(Alignment.End)
                .scale(0.72f),
            colors = SwitchDefaults.colors(
                checkedTrackColor = Color(0xFF4CAF50),
                uncheckedTrackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
            )
        )
    }
}

@Composable
private fun StatBlock(title: String, value: String, icon: Int, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            painterResource(icon),
            null,
            tint = Color.Unspecified,
            modifier = Modifier.size(28.dp)
        )
        Spacer(Modifier.height(4.dp))
        Text(title, color = MaterialTheme.colorScheme.onBackground, fontSize = 13.sp, maxLines = 1)
        Spacer(Modifier.height(8.dp))
        Text(
            value,
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 20.sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}
