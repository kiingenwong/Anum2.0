package com.example.anum2.ui.screens.home

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.anum2.R
import com.example.anum2.core.model.NotificationModel
import com.example.anum2.core.repository.NotificationRepo
import com.example.anum2.ui.general.design.FigmaTopBar
import com.example.anum2.ui.general.design.GlassCard
import com.example.anum2.ui.general.design.ScreenBackground
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun NotificationsScreen() {
    val repo = remember { NotificationRepo() }
    var notifications by remember { mutableStateOf<List<NotificationModel>>(emptyList()) }

    DisposableEffect(Unit) {
        val cancel = repo.listenAll { notifications = it }
        onDispose { cancel() }
    }

    val grouped = remember(notifications) {
        notifications.groupBy { dateGroupLabel(it.timestamp) }
    }

    ScreenBackground {
        FigmaTopBar(title = "Notifications")

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(top = 149.dp, start = 16.dp, end = 16.dp, bottom = 100.dp)
        ) {
            if (notifications.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 80.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "No alerts yet",
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.45f),
                        fontSize = 14.sp
                    )
                }
            } else {
                grouped.entries.forEach { (label, items) ->
                    SectionHeader(label)
                    Spacer(Modifier.height(10.dp))
                    items.forEach { notif ->
                        NotificationCard(
                            notif = notif,
                            onRead = { if (!notif.read) repo.markAsRead(notif.id) }
                        )
                        Spacer(Modifier.height(8.dp))
                    }
                    Spacer(Modifier.height(14.dp))
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Text(
            label,
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 18.sp,
            fontWeight = FontWeight.ExtraBold
        )
        Spacer(Modifier.weight(1f))
        Icon(
            painter = painterResource(R.drawable.calendar),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun NotificationCard(notif: NotificationModel, onRead: () -> Unit) {
    val isAlert = notif.type == "high_flow" || notif.type == "no_flow"
    val accentColor = if (notif.type == "high_flow") Color(0xFFF59E0B) else Color(0xFF5DA9F7)
    val titleText = when (notif.type) {
        "high_flow" -> "High Flow Alert"
        "no_flow"   -> "No Flow Detected"
        else        -> "Water Alert"
    }
    val iconRes = if (notif.type == "high_flow") R.drawable.statistics else R.drawable.sea
    val alpha = if (notif.read) 0.55f else 1f

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        onClick = onRead
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                tint = accentColor.copy(alpha = alpha),
                modifier = Modifier.size(22.dp)
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    titleText,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = alpha),
                    fontSize = 13.sp,
                    fontWeight = if (notif.read) FontWeight.Normal else FontWeight.Bold
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    notif.message,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = alpha * 0.75f),
                    fontSize = 10.sp,
                    lineHeight = 14.sp
                )
            }
            Spacer(Modifier.width(8.dp))
            Text(
                if (notif.timestamp > 0) timeLabel(notif.timestamp) else "",
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.45f),
                fontSize = 9.sp
            )
        }
    }
}

private fun dateGroupLabel(ts: Long): String {
    if (ts <= 0) return "Recent"
    val now = Calendar.getInstance()
    val cal = Calendar.getInstance().also { it.timeInMillis = ts }
    return when {
        isSameDay(cal, now) -> "Today"
        isYesterday(cal, now) -> "Yesterday"
        else -> SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(ts))
    }
}

private fun isSameDay(a: Calendar, b: Calendar) =
    a.get(Calendar.YEAR) == b.get(Calendar.YEAR) &&
    a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR)

private fun isYesterday(cal: Calendar, now: Calendar): Boolean {
    val yesterday = Calendar.getInstance().also {
        it.timeInMillis = now.timeInMillis
        it.add(Calendar.DAY_OF_YEAR, -1)
    }
    return isSameDay(cal, yesterday)
}

private fun timeLabel(ts: Long): String =
    SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(ts))
