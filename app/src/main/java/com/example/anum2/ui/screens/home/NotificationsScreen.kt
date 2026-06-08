package com.example.anum2.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberSwipeToDismissBoxState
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.anum2.R
import com.example.anum2.core.model.NotificationModel
import com.example.anum2.core.repository.NotificationRepo
import com.example.anum2.core.repository.UserProfileRepo
import com.google.firebase.auth.FirebaseAuth
import com.example.anum2.ui.general.design.FigmaTopBar
import com.example.anum2.ui.general.design.GlassCard
import com.example.anum2.ui.general.design.ScreenBackground
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

// The Messages tab. Lists water alerts from Firebase grouped by day (Today / Yesterday /
// date), with an optional date filter and a "clear all" action. Tapping a notification jumps
// to that device on the map; swiping a card left deletes it.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsScreen(onNotifClick: (deviceId: String) -> Unit = {}) {
    var companyCode by remember { mutableStateOf("") }
    LaunchedEffect(Unit) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return@LaunchedEffect
        UserProfileRepo().loadProfile(uid).onSuccess { companyCode = it?.companyCode ?: "" }
    }
    val repo = remember(companyCode) { if (companyCode.isNotEmpty()) NotificationRepo(companyCode) else null }
    var notifications by remember { mutableStateOf<List<NotificationModel>>(emptyList()) }
    var showDatePicker by remember { mutableStateOf(false) }
    var filterDateMillis by remember { mutableStateOf<Long?>(null) }
    var showClearAllConfirm by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState()

    DisposableEffect(repo) {
        val cancel = repo?.listenAll { notifications = it }
        onDispose { cancel?.invoke() }
    }

    // If a date filter is set, keep only notifications from that calendar day.
    val filtered = remember(notifications, filterDateMillis) {
        val fd = filterDateMillis
        if (fd == null) notifications
        else {
            val filterCal = Calendar.getInstance().also { it.timeInMillis = fd }
            notifications.filter { n ->
                val nc = Calendar.getInstance().also { it.timeInMillis = n.timestamp }
                isSameDay(nc, filterCal)
            }
        }
    }

    val grouped = remember(filtered) {
        filtered.groupBy { dateGroupLabel(it.timestamp) }
    }

    ScreenBackground {
        FigmaTopBar(title = "Messages")

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(top = 149.dp, start = 16.dp, end = 16.dp, bottom = 100.dp)
        ) {
            // Active filter chip
            if (filterDateMillis != null) {
                val label = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                    .format(Date(filterDateMillis!!))
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 14.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.calendar),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            label,
                            color = MaterialTheme.colorScheme.primary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            "×",
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Light,
                            modifier = Modifier.clickable { filterDateMillis = null }
                        )
                    }
                }
            }

            if (filtered.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 80.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        if (filterDateMillis != null) "No notifications on this date"
                        else "No alerts yet",
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.45f),
                        fontSize = 14.sp
                    )
                }
            } else {
                grouped.entries.forEachIndexed { index, (label, items) ->
                    SectionHeader(
                        label = label,
                        showCalendarIcon = index == 0,
                        calendarActive = filterDateMillis != null,
                        onCalendarClick = { showDatePicker = true },
                        showClearAll = index == 0 && notifications.isNotEmpty(),
                        onClearAllClick = { showClearAllConfirm = true }
                    )
                    Spacer(Modifier.height(10.dp))
                    items.forEach { notif ->
                        SwipeableNotificationCard(
                            notif = notif,
                            onClick = {
                                repo?.deleteNotification(notif.id)
                                onNotifClick(notif.deviceId)
                            },
                            onDelete = { repo?.deleteNotification(notif.id) }
                        )
                        Spacer(Modifier.height(8.dp))
                    }
                    Spacer(Modifier.height(14.dp))
                }
            }
        }
    }

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    // The picker reports the day in UTC; convert it to local midnight so the
                    // filter matches notifications by the user's own calendar day.
                    datePickerState.selectedDateMillis?.let { utcMs ->
                        val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
                            .also { it.timeInMillis = utcMs }
                        filterDateMillis = Calendar.getInstance().run {
                            set(
                                utcCal.get(Calendar.YEAR),
                                utcCal.get(Calendar.MONTH),
                                utcCal.get(Calendar.DAY_OF_MONTH),
                                0, 0, 0
                            )
                            set(Calendar.MILLISECOND, 0)
                            timeInMillis
                        }
                    }
                    showDatePicker = false
                }) {
                    Text("OK", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel", color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showClearAllConfirm) {
        AlertDialog(
            onDismissRequest = { showClearAllConfirm = false },
            title = {
                Text(
                    "Clear All Notifications?",
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.ExtraBold
                )
            },
            text = {
                Text(
                    "This will permanently delete all notifications and cannot be undone.",
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.75f),
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    repo?.clearAll()
                    showClearAllConfirm = false
                }) {
                    Text("Clear All", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearAllConfirm = false }) {
                    Text("Cancel", color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))
                }
            }
        )
    }
}

// A notification card you can swipe left (end-to-start) to delete; tapping opens its device.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SwipeableNotificationCard(
    notif: NotificationModel,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val dismissState = rememberSwipeToDismissBoxState()
    LaunchedEffect(dismissState.currentValue) {
        if (dismissState.currentValue == SwipeToDismissBoxValue.EndToStart) {
            onDelete()
        }
    }

    SwipeToDismissBox(
        state = dismissState,
        enableDismissFromStartToEnd = false,
        backgroundContent = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(end = 4.dp)
                    .background(Color(0xFFE53935), RoundedCornerShape(16.dp))
                    .padding(end = 20.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                Text(
                    "Delete",
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.background)
        ) {
            NotificationCard(notif = notif, onClick = onClick)
        }
    }
}

@Composable
private fun SectionHeader(
    label: String,
    showCalendarIcon: Boolean = false,
    calendarActive: Boolean = false,
    onCalendarClick: () -> Unit = {},
    showClearAll: Boolean = false,
    onClearAllClick: () -> Unit = {}
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                label,
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(Modifier.weight(1f))
            if (showCalendarIcon) {
                Icon(
                    painter = painterResource(R.drawable.calendar),
                    contentDescription = "Filter by date",
                    tint = if (calendarActive) MaterialTheme.colorScheme.primary
                           else MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier
                        .size(18.dp)
                        .clickable { onCalendarClick() }
                )
            }
        }
        if (showCalendarIcon && showClearAll) {
            Spacer(Modifier.height(10.dp))
            Text(
                "Clear All",
                color = MaterialTheme.colorScheme.error,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .align(Alignment.End)
                    .clickable { onClearAllClick() }
            )
        }
    }
}

@Composable
private fun NotificationCard(notif: NotificationModel, onClick: () -> Unit) {
    val accentColor = if (notif.type == "high_flow") Color.Yellow else Color.Red
    val titleText = when (notif.type) {
        "high_flow" -> "High Flow Alert"
        "no_flow"   -> "No Flow Detected"
        else        -> "Water Alert"
    }
    val iconRes = if (notif.type == "high_flow") R.drawable.warning else R.drawable.warning
    val alpha = if (notif.read) 0.55f else 1f

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        onClick = onClick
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
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = alpha),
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

// Turns a timestamp into the section header it belongs under: Today / Yesterday / a date.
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

// The little "03:45 PM" time shown on the right of each notification card.
private fun timeLabel(ts: Long): String =
    SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(ts))
