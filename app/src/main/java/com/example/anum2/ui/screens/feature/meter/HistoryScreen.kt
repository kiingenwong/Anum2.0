package com.example.anum2.ui.screens.feature.meter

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.anum2.core.model.MeterHistoryModel
import com.example.anum2.core.repository.MeterHistoryRepo
import com.example.anum2.core.repository.UserProfileRepo
import com.google.firebase.auth.FirebaseAuth
import com.example.anum2.ui.general.design.FigmaTopBar
import com.example.anum2.ui.general.design.GlassCard
import com.example.anum2.ui.general.design.ScreenBackground
import java.util.Calendar

// Past meter readings for the company: an animated monthly-usage chart with a year picker on
// top, and a table of every saved reading below. Data comes live from MeterHistoryRepo.
@Composable
fun HistoryScreen(onBackClick: () -> Unit) {
    var companyCode by remember { mutableStateOf("") }
    LaunchedEffect(Unit) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return@LaunchedEffect
        UserProfileRepo().loadProfile(uid).onSuccess { companyCode = it?.companyCode ?: "" }
    }
    val repo = remember(companyCode) { if (companyCode.isNotEmpty()) MeterHistoryRepo(companyCode) else null }
    var entries by remember { mutableStateOf<List<MeterHistoryModel>>(emptyList()) }

    DisposableEffect(repo) {
        val cancel = repo?.listenAll { entries = it }
        onDispose { cancel?.invoke() }
    }

    val currentYear = remember { Calendar.getInstance().get(Calendar.YEAR) }
    val availableYears = remember(entries) {
        val fromData = entries
            .filter { it.timestamp > 0 }
            .map { yearFromTs(it.timestamp) }
            .toSet()
        (fromData + currentYear).sortedDescending()
    }
    var selectedYear by remember { mutableStateOf(currentYear) }
    LaunchedEffect(availableYears) {
        if (selectedYear !in availableYears) selectedYear = availableYears.firstOrNull() ?: currentYear
    }

    val filteredEntries = remember(entries, selectedYear) {
        entries.filter { it.timestamp > 0 && yearFromTs(it.timestamp) == selectedYear }
    }

    // Sum each entry's usage into its month bucket, then scale to 0..1 for the chart height.
    val monthlyUsage = remember(filteredEntries) {
        FloatArray(12).also { arr ->
            filteredEntries.forEach { arr[monthFromTs(it.timestamp)] += it.usage }
        }
    }
    val maxUsage = monthlyUsage.max().coerceAtLeast(0.001f)
    val ratios = monthlyUsage.map { (it / maxUsage).coerceIn(0f, 1f) }

    val progress = remember { Animatable(0f) }
    LaunchedEffect(selectedYear, entries.size) {
        progress.snapTo(0f)
        progress.animateTo(1f, tween(durationMillis = 950, easing = FastOutSlowInEasing))
    }

    var menuOpen by remember { mutableStateOf(false) }

    ScreenBackground {
        Column(Modifier.fillMaxSize()) {
            FigmaTopBar(title = "Water Meter History", showBack = true, onBackClick = onBackClick)

            Column(
                Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
            ) {
            // Chart card
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                "STATISTICS",
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.55f),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 0.8.sp
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                "Water Meter Usage",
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
                                    selectedYear.toString(),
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
                                                fontWeight = if (y == selectedYear) FontWeight.ExtraBold else FontWeight.Normal
                                            )
                                        },
                                        onClick = { selectedYear = y; menuOpen = false }
                                    )
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    HistoryChartCanvas(progress = progress.value, ratios = ratios)
                }
            }

            Spacer(Modifier.height(16.dp))
            Text(
                "History",
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.padding(start = 32.dp)
            )
            Spacer(Modifier.height(10.dp))

            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    HistoryHeader()
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 8.dp),
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                    )
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp, start = 6.dp, end = 6.dp, bottom = 12.dp)
                    ) {
                        if (filteredEntries.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 32.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    if (entries.isEmpty()) "No history yet"
                                    else "No records for $selectedYear",
                                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.45f),
                                    fontSize = 12.sp
                                )
                            }
                        } else {
                            filteredEntries.forEach { entry ->
                                HistoryDataRow(entry)
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 4.dp),
                                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)
                                )
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(120.dp))
        }
        }
    }
}

@Composable
private fun HistoryHeader() {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 10.dp)
    ) {
        Text(
            "Month",
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(0.8f)
        )
        Text(
            "Prev\nReading",
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.Center,
            lineHeight = 14.sp
        )
        Text(
            "Curr\nReading",
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.Center,
            lineHeight = 14.sp
        )
        Text(
            "Usage\n(m³)",
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(0.75f),
            textAlign = TextAlign.Center,
            lineHeight = 14.sp
        )
        Text(
            "Cost\n(RM)",
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(0.65f),
            textAlign = TextAlign.Center,
            lineHeight = 14.sp
        )
        Text(
            "Updated",
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.End
        )
    }
}

@Composable
private fun HistoryDataRow(entry: MeterHistoryModel) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp, vertical = 6.dp)
    ) {
        Text(
            entry.month,
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 9.sp,
            modifier = Modifier.weight(0.8f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            entry.previous,
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 9.sp,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.Center,
            maxLines = 1
        )
        Text(
            entry.current,
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 9.sp,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.Center,
            maxLines = 1
        )
        Text(
            "%.3f".format(entry.usage),
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 9.sp,
            modifier = Modifier.weight(0.75f),
            textAlign = TextAlign.Center,
            maxLines = 1
        )
        Text(
            "%.2f".format(entry.cost),
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 9.sp,
            modifier = Modifier.weight(0.65f),
            textAlign = TextAlign.Center,
            maxLines = 1
        )
        Text(
            entry.lastUpdated,
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 9.sp,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.End,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun HistoryChartCanvas(progress: Float, ratios: List<Float>) {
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
                for (i in 0..4) {
                    val y = padTop + plotH * i / 4
                    drawLine(gridColor, Offset(0f, y), Offset(w, y), strokeWidth = 1f)
                }

                val points = ratios.mapIndexed { idx, r ->
                    Offset(
                        x = w * idx / (ratios.size - 1).toFloat(),
                        y = padTop + plotH * (1f - r)
                    )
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

                clipRect(right = w * progress) {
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
                        drawCircle(Color.White, radius = 4.5.dp.toPx() * popIn, center = point)
                        drawCircle(Color(0xFF1565C0), radius = 2.6.dp.toPx() * popIn, center = point)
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
                    it,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.55f),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.5.sp
                )
            }
        }
    }
}

// Pull the year/month out of an epoch-millis timestamp for grouping the chart.
private fun yearFromTs(ts: Long): Int =
    Calendar.getInstance().also { it.timeInMillis = ts }.get(Calendar.YEAR)

private fun monthFromTs(ts: Long): Int =
    Calendar.getInstance().also { it.timeInMillis = ts }.get(Calendar.MONTH)
