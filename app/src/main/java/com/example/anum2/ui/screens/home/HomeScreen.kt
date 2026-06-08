package com.example.anum2.ui.screens.home

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import com.example.anum2.R
import com.example.anum2.core.footprint.WaterFootprintTracker
import com.example.anum2.core.model.DeviceModel
import com.example.anum2.core.model.MeterHistoryModel
import com.example.anum2.core.repository.DeviceRepo
import com.example.anum2.core.repository.MeterHistoryRepo
import com.example.anum2.core.repository.UserProfileRepo
import com.example.anum2.core.tariff.TariffTable
import com.example.anum2.ui.general.design.GlassCard
import com.example.anum2.ui.general.design.ScreenBackground
import com.example.anum2.ui.screens.feature.chat.AIChatSheet
import com.example.anum2.ui.theme.LocalDarkTheme
import com.google.firebase.auth.FirebaseAuth
import java.util.Calendar
import androidx.compose.material3.MaterialTheme

// The main dashboard. Pulls the user's profile, then live devices + meter history from
// Firebase, and shows: a swipeable device status card, a usage trend chart, today's summary,
// an overview row (tariff / last reading / last cost), a rotating water-saving tip, and the
// floating AI chat button. All the private composables below are pieces of this one screen.

// Rotating "did you know?" tips shown at the bottom.
private val waterTips = listOf(
    "Fix leaky faucets — a dripping tap wastes up to 20 L per day.",
    "Take shorter showers to save up to 50 L per minute.",
    "Turn off the tap while brushing your teeth.",
    "Run dishwashers and washing machines with full loads only.",
    "Water plants in the morning to reduce evaporation."
)

private val LiveGreen = Color(0xFF22C55E)

@Composable
fun HomeScreen(
    onSettingsClick: () -> Unit = {},
    onTariffClick: () -> Unit = {},
    onHistoryClick: () -> Unit = {},
    onDevicesClick: () -> Unit = {}
) {
    var tipIndex by remember { mutableStateOf(0) }
    var showChat by remember { mutableStateOf(false) }

    // Load the profile first - companyCode scopes the device/history queries, location picks the tariff.
    var companyCode by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    LaunchedEffect(Unit) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return@LaunchedEffect
        UserProfileRepo().loadProfile(uid).onSuccess {
            companyCode = it?.companyCode ?: ""
            location = it?.location ?: ""
        }
    }
    val tariff = remember(location) { TariffTable.forLocation(location) }
    val deviceRepo = remember(companyCode) { if (companyCode.isNotEmpty()) DeviceRepo(companyCode) else null }
    val historyRepo = remember(companyCode) { if (companyCode.isNotEmpty()) MeterHistoryRepo(companyCode) else null }
    var devices by remember { mutableStateOf<List<DeviceModel>>(emptyList()) }
    var latestHistory by remember { mutableStateOf<MeterHistoryModel?>(null) }
    var allHistory by remember { mutableStateOf<List<MeterHistoryModel>>(emptyList()) }

    LaunchedEffect(deviceRepo, historyRepo) {
        deviceRepo?.listenAllDevices { newDevices -> devices = newDevices }
        historyRepo?.listenLatest { latestHistory = it }
        historyRepo?.listenAll { allHistory = it }
    }

    val pagerState = rememberPagerState(pageCount = { devices.size.coerceAtLeast(1) })
    val currentDevice = devices.getOrNull(pagerState.currentPage)

    // Recompute today's usage / peak flow whenever the device readings change.
    val context = LocalContext.current
    val footprintTracker = remember { WaterFootprintTracker(context) }
    val footprint = remember(devices) { footprintTracker.observe(devices) }
    val todayUsageM3 = footprint.todayUsageM3
    val peakFlow = footprint.peakFlowLpm

    val username = remember {
        FirebaseAuth.getInstance().currentUser?.displayName?.takeIf { it.isNotBlank() } ?: "User"
    }

    ScreenBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(top = 20.dp, bottom = 110.dp)
        ) {
            HeaderSection(username = username, onSettingsClick = onSettingsClick)
            Spacer(Modifier.height(20.dp))

            if (devices.isEmpty()) {
                EmptyDeviceCard()
            } else {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxWidth()
                ) { page ->
                    val device = devices[page]
                    HeroStatusCard(
                        device = device,
                        onClick = onDevicesClick,
                        onToggle = { online -> deviceRepo?.setOnline(device.id, online) }
                    )
                }
                if (devices.size > 1) {
                    Spacer(Modifier.height(10.dp))
                    DevicePagerIndicator(pageCount = devices.size, currentPage = pagerState.currentPage)
                }
            }

            Spacer(Modifier.height(24.dp))
            UsageTrendCard(entries = allHistory)

            Spacer(Modifier.height(24.dp))
            SectionLabel("Today's Summary")
            Spacer(Modifier.height(10.dp))
            TodaySummaryRow(
                dailyUsage = todayUsageM3.takeIf { devices.isNotEmpty() },
                peakFlow = peakFlow.takeIf { devices.isNotEmpty() }
            )

            Spacer(Modifier.height(24.dp))
            SectionLabel("Overview")
            Spacer(Modifier.height(10.dp))
            OverviewRow(
                latestHistory = latestHistory,
                tariffValue = tariff.firstBlockRate
                    ?.let { "RM %.2f".format(it) }
                    ?: "RM %.2f".format(tariff.minimumCharge),
                onTariffClick = onTariffClick,
                onHistoryClick = onHistoryClick
            )
            Spacer(Modifier.height(24.dp))
            SectionLabel("Water Saving Tip")
            Spacer(Modifier.height(10.dp))
            WaterTipCard(
                tip = waterTips[tipIndex],
                onNext = { tipIndex = (tipIndex + 1) % waterTips.size }
            )
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 85.dp)
                .size(80.dp),
            contentAlignment = Alignment.Center
        ) {
            // Blurred glow halo behind button
            Box(
                modifier = Modifier
                    .size(68.dp)
                    .blur(22.dp, edgeTreatment = BlurredEdgeTreatment.Unbounded)
                    .background(Color(0xFF4A9EE8).copy(alpha = 0.45f), CircleShape)
            )
            // Button with elevation shadow
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .shadow(10.dp, CircleShape, spotColor = Color(0xFF4A9EE8))
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary)
                    .clickable { showChat = true },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painterResource(R.drawable.ai_chat),
                    contentDescription = "chat with ai",
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(26.dp)
                )
            }
        }

        if (showChat) {
            AIChatSheet(
                onDismiss = { showChat = false },
                flowRate = currentDevice?.flowRate ?: 0f,
                totalLitres = currentDevice?.totalLitres ?: 0f,
                latestCost = latestHistory?.cost ?: 0f,
                location = location
            )
        }
    }
}

@Composable
private fun HeaderSection(username: String, onSettingsClick: () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(
                greeting(),
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                fontSize = 13.sp
            )
            Text(
                username,
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
        Spacer(Modifier.width(10.dp))
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.7f))
                .clickable(onClick = onSettingsClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painterResource(R.drawable.settings),
                contentDescription = "Settings",
                tint = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.size(26.dp)
            )
        }
    }
}

// Time-of-day greeting shown above the username.
private fun greeting(): String = when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
    in 5..11 -> "Good morning,"
    in 12..17 -> "Good afternoon,"
    else -> "Good evening,"
}

// The big blue card showing one device: online toggle, name, flow rate and total usage.
@Composable
private fun HeroStatusCard(
    device: DeviceModel,
    onClick: () -> Unit,
    onToggle: (Boolean) -> Unit
) {
    val online = device.online
    val statusDot = if (online) Color(0xFF69F0AE) else Color(0xFFFF5252)
    val statusLabel = if (online) "Live" else "Offline"

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF0D3373), Color(0xFF1565C0), Color(0xFF42A5F5))
                )
            )
            .clickable(onClick = onClick)
            .padding(20.dp)
    ) {
        Column {
            // Badge row and Switch in the same row — prevents Switch overlapping badge text
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(statusDot)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        statusLabel,
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                Switch(
                    checked = online,
                    onCheckedChange = onToggle,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = LiveGreen,
                        uncheckedThumbColor = Color.White,
                        uncheckedTrackColor = Color(0xFF8E8E93)
                    )
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                "Water System Status",
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 12.sp
            )
            Spacer(Modifier.height(2.dp))
            Text(
                device.name.ifEmpty { device.id.ifEmpty { "Device" } },
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatPill(
                    label = "Flow Rate",
                    value = "%.2f L/min".format(device.flowRate),
                    modifier = Modifier.weight(1f)
                )
                StatPill(
                    label = "Total Usage",
                    value = "%.1f L".format(device.totalLitres),
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun DevicePagerIndicator(pageCount: Int, currentPage: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center
    ) {
        repeat(pageCount) { i ->
            val active = i == currentPage
            Box(
                modifier = Modifier
                    .padding(horizontal = 3.dp)
                    .size(if (active) 8.dp else 6.dp)
                    .clip(CircleShape)
                    .background(if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.25f))
            )
        }
    }
}

@Composable
private fun EmptyDeviceCard() {
    GlassCard(modifier = Modifier
        .fillMaxWidth()
        .height(140.dp)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                "No devices connected",
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(Modifier.height(6.dp))
            Text(
                "Add a water monitoring device to see live status here.",
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                fontSize = 12.sp
            )
        }
    }
}

@Composable
private fun StatPill(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = 0.15f))
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Text(label, color = Color.White.copy(alpha = 0.65f), fontSize = 11.sp)
        Spacer(Modifier.height(2.dp))
        Text(value, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    }
}

// Monthly usage line chart with a year dropdown. Buckets history entries into 12 months
// for the selected year and animates the line drawing in.
@Composable
private fun UsageTrendCard(entries: List<MeterHistoryModel>) {
    val currentYear = remember { Calendar.getInstance().get(Calendar.YEAR) }
    val availableYears = remember(entries) {
        val fromData = entries.filter { it.timestamp > 0 }.map { homeYearFromTs(it.timestamp) }.toSet()
        (fromData + currentYear).sortedDescending()
    }
    var year by remember { mutableStateOf(currentYear) }
    LaunchedEffect(availableYears) {
        if (year !in availableYears) year = availableYears.firstOrNull() ?: currentYear
    }

    val filteredEntries = remember(entries, year) {
        entries.filter { it.timestamp > 0 && homeYearFromTs(it.timestamp) == year }
    }
    val monthlyUsage = remember(filteredEntries) {
        FloatArray(12).also { arr ->
            filteredEntries.forEach { arr[homeMonthFromTs(it.timestamp)] += it.usage }
        }
    }
    val maxUsage = monthlyUsage.max().coerceAtLeast(0.001f)
    val ratios = monthlyUsage.map { (it / maxUsage).coerceIn(0f, 1f) }

    var menuOpen by remember { mutableStateOf(false) }
    val progress = remember { Animatable(0f) }
    LaunchedEffect(year, entries.size) {
        progress.snapTo(0f)
        progress.animateTo(1f, tween(durationMillis = 950, easing = FastOutSlowInEasing))
    }

    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "Usage Trend",
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.55f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.8.sp
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        "Monthly Usage",
                        color = MaterialTheme.colorScheme.onBackground,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                Box {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.8f))
                            .clickable { menuOpen = true }
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            year.toString(),
                            color = MaterialTheme.colorScheme.onBackground,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            "▾",
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                            fontSize = 10.sp
                        )
                    }
                    DropdownMenu(
                        expanded = menuOpen,
                        onDismissRequest = { menuOpen = false }
                    ) {
                        availableYears.forEach { y ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        y.toString(),
                                        color = MaterialTheme.colorScheme.onBackground,
                                        fontWeight = if (y == year) FontWeight.ExtraBold else FontWeight.Normal
                                    )
                                },
                                onClick = {
                                    year = y
                                    menuOpen = false
                                }
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            UsageChartCanvas(progress = progress.value, ratios = ratios)
        }
    }
}

@Composable
private fun UsageChartCanvas(progress: Float, ratios: List<Float>) {
    val labels = listOf("J", "F", "M", "A", "M", "J", "J", "A", "S", "O", "N", "D")

    Column {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val padTop = 8.dp.toPx()
                val padBottom = 12.dp.toPx()
                val plotH = h - padTop - padBottom

                val gridColor = Color(0xFFB6CAD8).copy(alpha = 0.15f)
                val gridLines = 4
                for (i in 0..gridLines) {
                    val y = padTop + plotH * i / gridLines
                    drawLine(
                        color = gridColor,
                        start = Offset(0f, y),
                        end = Offset(w, y),
                        strokeWidth = 1f
                    )
                }

                val points = ratios.mapIndexed { idx, r ->
                    val x = w * idx / (ratios.size - 1).toFloat()
                    // Higher ratio = higher position on chart (lower y value)
                    val y = padTop + plotH * (1f - r)
                    Offset(x, y)
                }

                val line = Path().apply {
                    moveTo(points.first().x, points.first().y)
                    for (i in 1 until points.size) {
                        val prev = points[i - 1]
                        val cur = points[i]
                        val midX = (prev.x + cur.x) / 2f
                        cubicTo(midX, prev.y, midX, cur.y, cur.x, cur.y)
                    }
                }

                val fill = Path().apply {
                    addPath(line)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }

                val drawWidth = w * progress
                clipRect(right = drawWidth) {
                    drawPath(
                        fill,
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF1565C0).copy(alpha = 0.50f),
                                Color(0xFF1565C0).copy(alpha = 0.04f)
                            ),
                            startY = padTop,
                            endY = h
                        )
                    )
                    drawPath(
                        line,
                        color = Color(0xFF1565C0),
                        style = Stroke(
                            width = 2.6.dp.toPx(),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )
                }

                points.forEachIndexed { idx, point ->
                    val pointProgress = idx.toFloat() / (points.size - 1).coerceAtLeast(1).toFloat()
                    if (progress >= pointProgress) {
                        val popIn = ((progress - pointProgress) / 0.06f).coerceIn(0f, 1f)
                        drawCircle(
                            color = Color.White,
                            radius = 4.5.dp.toPx() * popIn,
                            center = point
                        )
                        drawCircle(
                            color = Color(0xFF1565C0),
                            radius = 2.6.dp.toPx() * popIn,
                            center = point
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            labels.forEach {
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.55f),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.5.sp
                )
            }
        }
    }
}

@Composable
private fun TodaySummaryRow(dailyUsage: Float?, peakFlow: Float?) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TodayMetricCard(
            icon = R.drawable.sea,
            iconBg = MaterialTheme.colorScheme.surfaceVariant,
            iconTint = Color.Unspecified,
            label = "Usage Today",
            value = if (dailyUsage != null) "%.4f m³".format(dailyUsage) else "—",
            modifier = Modifier.weight(1f)
        )
        TodayMetricCard(
            icon = R.drawable.statistics,
            iconBg = if (LocalDarkTheme.current) Color(0xFF0D3D1A) else Color(0xFFD9F7E2),
            iconTint = LiveGreen,
            label = "Peak Flow",
            value = if (peakFlow != null) "%.2f L/min".format(peakFlow) else "—",
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun TodayMetricCard(
    icon: Int,
    iconBg: Color,
    iconTint: Color,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    GlassCard(modifier = modifier.heightIn(min = 110.dp)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painterResource(icon),
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column {
                Text(label, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f), fontSize = 11.sp)
                Spacer(Modifier.height(2.dp))
                Text(
                    value,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

@Composable
private fun OverviewRow(
    latestHistory: MeterHistoryModel?,
    tariffValue: String,
    onTariffClick: () -> Unit,
    onHistoryClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        OverviewInfoCard(
            icon = R.drawable.water_drop,
            iconTint = Color.Unspecified,
            iconBg = MaterialTheme.colorScheme.surfaceVariant, // soft blue
            label = "Tariff",
            value = tariffValue,
            sub = "View tariff ›",
            modifier = Modifier.weight(1f),
            onClick = onTariffClick
        )
        OverviewInfoCard(
            icon = R.drawable.history,
            iconTint = Color(0xFF5DA9F7),
            iconBg = MaterialTheme.colorScheme.surfaceVariant, // soft blue
            label = "Last Reading",
            value = if (latestHistory != null) formatReadingDisplay(latestHistory.current) else "—",
            sub = "View history ›",
            modifier = Modifier.weight(1f),
            onClick = onHistoryClick
        )
        OverviewInfoCard(
            icon = R.drawable.invoice,
            iconTint = Color.Unspecified,
            iconBg = if (LocalDarkTheme.current) Color(0xFF0D3D1A) else Color(0xFFD9F7E2), // soft green
            label = "Last Cost",
            value = if (latestHistory != null) "RM %.2f".format(latestHistory.cost) else "—",
            sub = "View history ›",
            modifier = Modifier.weight(1f),
            onClick = onHistoryClick
        )
    }
}

// Show an 8-digit meter reading as two groups of four, e.g. "0042 8700".
private fun formatReadingDisplay(digits: String): String {
    val d = digits.filter { it.isDigit() }.takeLast(8).padStart(8, '0')
    return "${d.take(4)} ${d.drop(4)}"
}

@Composable
private fun OverviewInfoCard(
    icon: Int,
    iconTint: Color,
    iconBg: Color,
    label: String,
    value: String,
    sub: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    GlassCard(modifier = modifier.heightIn(min = 90.dp), onClick = onClick) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painterResource(icon),
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(18.dp)
                )
            }
            Column {
                Text(label, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f), fontSize = 10.sp)
                Spacer(Modifier.height(1.dp))
                Text(
                    value,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    sub,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.55f),
                    fontSize = 10.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun WaterTipCard(tip: String, onNext: () -> Unit) {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFFFFF4D6)), // cream color
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painterResource(R.drawable.bulb),
                    contentDescription = null,
                    tint = Color.Unspecified,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("Did you know?", color = MaterialTheme.colorScheme.onBackground, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(4.dp))
                Text(tip, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.75f), fontSize = 12.sp, lineHeight = 18.sp)
            }
            Spacer(Modifier.width(8.dp))
            Text(
                "Next ›",
                color = Color(0xFF5DA9F7),
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .clickable(onClick = onNext)
                    .padding(top = 2.dp)
            )
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text,
        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.55f),
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.8.sp
    )
}

// Small helpers to pull the year/month out of an epoch-millis timestamp for the chart.
private fun homeYearFromTs(ts: Long): Int =
    Calendar.getInstance().also { it.timeInMillis = ts }.get(Calendar.YEAR)

private fun homeMonthFromTs(ts: Long): Int =
    Calendar.getInstance().also { it.timeInMillis = ts }.get(Calendar.MONTH)
