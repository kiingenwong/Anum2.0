package com.example.anum2.ui.screens.feature.meter

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.anum2.R
import com.example.anum2.core.model.MeterHistoryModel
import com.example.anum2.core.repository.MeterHistoryRepo
import com.example.anum2.core.repository.UserProfileRepo
import com.example.anum2.core.tariff.IndustrialTariff
import com.example.anum2.core.tariff.TariffBill
import com.example.anum2.core.tariff.TariffTable
import com.example.anum2.core.tariff.calculateBill
import com.google.firebase.auth.FirebaseAuth
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.material3.MaterialTheme
import com.example.anum2.ui.general.design.FigmaTopBar
import com.example.anum2.ui.general.design.GlassCard
import com.example.anum2.ui.general.design.ScreenBackground
import com.example.anum2.ui.theme.DarkPrimaryBlue
import com.example.anum2.ui.theme.LocalDarkTheme

// Shows the result after the meter calculator runs: previous/current readings, usage, and the
// estimated bill with a tier-by-tier breakdown. It also auto-saves this reading to history.
@Composable
fun CostResultScreen(
    prevDigits: String,
    currDigits: String,
    onBackClick: () -> Unit
) {
    var companyCode by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    LaunchedEffect(Unit) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return@LaunchedEffect
        UserProfileRepo().loadProfile(uid).onSuccess {
            companyCode = it?.companyCode ?: ""
            location = it?.location ?: ""
        }
    }
    // Work out usage (current - previous) and run it through the tariff to get the bill.
    val tariff = remember(location) { TariffTable.forLocation(location) }
    val result = remember(prevDigits, currDigits, tariff) {
        val current = parseMeterReading(currDigits)
        val previous = parseMeterReading(prevDigits)
        val usage = (current - previous).coerceAtLeast(0f)
        val bill = calculateBill(usage, tariff)
        MeterResult(
            current = current,
            previous = previous,
            usage = usage,
            cost = bill.finalCost,
            bill = bill,
            tariff = tariff
        )
    }

    val historyRepo = remember(companyCode) {
        if (companyCode.isNotEmpty()) MeterHistoryRepo(companyCode) else null
    }
    // Once the repo is ready, persist this calculation as a new history entry (fires once).
    LaunchedEffect(historyRepo) {
        historyRepo ?: return@LaunchedEffect
        historyRepo.addEntry(
            MeterHistoryModel(
                month = getCurrentMonthLabel(),
                previous = prevDigits,
                current = currDigits,
                usage = result.usage,
                cost = result.cost,
                lastUpdated = getTodayLabel(),
                timestamp = System.currentTimeMillis()
            )
        )
    }

    ScreenBackground {
        FigmaTopBar(
            title = "Calculator",
            showBack = true,
            onBackClick = onBackClick
        )

        Column(
            modifier = Modifier
                .padding(top = 123.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Hero section
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            ) {

                Image(
                    painter = painterResource(R.drawable.waterpic),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(170.dp)
                        .background(
                            Brush.radialGradient(colors = listOf(Color(0x4029B6F6), Color.Transparent)),
                            CircleShape
                        )
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .size(130.dp)
                        .background(
                            Brush.radialGradient(colors = listOf(Color(0x3039B9FF), Color.Transparent)),
                            CircleShape
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = 24.dp, bottom = 24.dp)
                ) {
                    Text("Water Meter", color = Color.White.copy(alpha = 0.88f), fontSize = 20.sp)
                    Text("Calculator", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Make your water cost transparent",
                        color = Color.White.copy(alpha = 0.75f),
                        fontSize = 12.sp,
                        fontStyle = FontStyle.Italic
                    )
                }
            }

            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp)) {
                ReadingCard(
                    title = "Previous Meter Reading",
                    value = if (prevDigits.isBlank()) "No previous reading" else formatReadingDisplay(prevDigits)
                )
                Spacer(Modifier.height(12.dp))
                ReadingCard(
                    title = "Current Meter Reading",
                    value = formatReadingDisplay(currDigits)
                )
                Spacer(Modifier.height(12.dp))
                UsageCard(result)
                Spacer(Modifier.height(12.dp))
                BillCard(result)
                Spacer(Modifier.height(100.dp))
            }
        }
    }
}

@Composable
private fun ReadingCard(title: String, value: String) {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Icon(painterResource(R.drawable.water_meter), null, tint = if (LocalDarkTheme.current) DarkPrimaryBlue else Color(0xFF5DA9F7), modifier = Modifier.size(26.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, color = MaterialTheme.colorScheme.onBackground, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.78f))
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Text(value, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.72f), fontSize = 14.sp)
                }
            }
        }
    }
}

@Composable
private fun UsageCard(result: MeterResult) {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Icon(painterResource(R.drawable.water), null, tint = if (LocalDarkTheme.current) DarkPrimaryBlue else Color(0xFF5DA9F7), modifier = Modifier.size(26.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Water Usage Consumption", color = MaterialTheme.colorScheme.onBackground, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(4.dp))
                    Icon(painterResource(R.drawable.info), null, tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f), modifier = Modifier.size(13.dp))
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    formatUsage(result.usage),
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 34.sp,
                    fontWeight = FontWeight.ExtraBold,
                    lineHeight = 40.sp
                )
                Text("(Current − Previous)", color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f), fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun BillCard(result: MeterResult) {

    GlassCard(
        modifier = Modifier.fillMaxWidth()
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFD6F5E3)),
                contentAlignment = Alignment.Center
            ) {

                Icon(
                    painter = painterResource(R.drawable.invoice),
                    contentDescription = null,
                    tint = Color.Unspecified,
                    modifier = Modifier.size(26.dp)
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Text(
                        "Estimated Bill",
                        color = MaterialTheme.colorScheme.onBackground,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.width(4.dp))

                    Icon(
                        painter = painterResource(R.drawable.info),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                        modifier = Modifier.size(13.dp)
                    )
                }

                Spacer(Modifier.height(8.dp))

                Text(
                    "RM %.2f".format(result.cost),
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 34.sp,
                    fontWeight = FontWeight.ExtraBold,
                    lineHeight = 40.sp
                )

                Spacer(Modifier.height(6.dp))

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xFF9CFFB1))
                        .border(
                            width = 1.dp,
                            color = Color(0xFF43A047),
                            shape = RoundedCornerShape(20.dp)
                        )
                        .padding(horizontal = 14.dp, vertical = 5.dp)
                ) {

                    Text(
                        "Total Amount Payable",
                        color = Color(0xFF43A047),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(Modifier.height(14.dp))

                Text(
                    "Calculation Breakdown",
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "Tariff group: ${result.tariff.tierLabel}",
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.55f),
                    fontSize = 11.sp
                )

                Spacer(Modifier.height(6.dp))

                TierBreakdown(result.bill, result.tariff)
            }
        }
    }
}

// The "show your working" lines under the bill: first block, excess, and the min-charge note.
@Composable
private fun TierBreakdown(bill: TariffBill, tariff: IndustrialTariff) {
    val textColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.75f)
    val labelStyle = 12.sp

    if (tariff.firstBlockRate == null) {
        Text(
            text = "0 – ${tariff.firstBlockUpTo} m³ = Min. Charge RM %.2f".format(tariff.minimumCharge),
            color = textColor,
            fontSize = labelStyle
        )
        if (bill.excessUsage > 0f) {
            Text(
                text = "Excess ${formatUsage(bill.excessUsage)} × RM %.2f = RM %.2f"
                    .format(tariff.excessRate, bill.excessCost),
                color = textColor,
                fontSize = labelStyle
            )
        }
    } else {
        if (bill.firstBlockUsage > 0f) {
            Text(
                text = "${formatUsage(bill.firstBlockUsage)} × RM %.2f = RM %.2f"
                    .format(tariff.firstBlockRate, bill.firstBlockCost),
                color = textColor,
                fontSize = labelStyle
            )
        }
        if (bill.excessUsage > 0f) {
            Text(
                text = "Excess ${formatUsage(bill.excessUsage)} × RM %.2f = RM %.2f"
                    .format(tariff.excessRate, bill.excessCost),
                color = textColor,
                fontSize = labelStyle
            )
        }
        if (bill.minChargeApplied) {
            Text(
                text = "Min. Charge applied: RM %.2f".format(tariff.minimumCharge),
                color = MaterialTheme.colorScheme.primary,
                fontSize = labelStyle,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

private fun formatReadingDisplay(digits: String): String {
    val d = digits.filter { it.isDigit() }.takeLast(8).padStart(8, '0')
    return "${d.take(4)} ${d.drop(4)}"
}

private fun formatUsage(value: Float): String {
    val s = if (value % 1f == 0f) "%.0f".format(value)
             else "%.4f".format(value).trimEnd('0').trimEnd('.')
    return "$s m³"
}

private data class MeterResult(
    val current: Float,
    val previous: Float,
    val usage: Float,
    val cost: Float,
    val bill: TariffBill,
    val tariff: IndustrialTariff
)

private fun getCurrentMonthLabel(): String {
    val c = java.util.Calendar.getInstance()
    val months = listOf("Jan","Feb","Mar","Apr","May","Jun","Jul","Aug","Sep","Oct","Nov","Dec")
    return "${months[c.get(java.util.Calendar.MONTH)]} ${c.get(java.util.Calendar.YEAR)}"
}

private fun getTodayLabel(): String {
    val c = java.util.Calendar.getInstance()
    val months = listOf("Jan","Feb","Mar","Apr","May","Jun","Jul","Aug","Sep","Oct","Nov","Dec")
    return "${c.get(java.util.Calendar.DAY_OF_MONTH)} ${months[c.get(java.util.Calendar.MONTH)]} ${c.get(java.util.Calendar.YEAR)}"
}

// Same 8-dial parsing as WaterMeter: turn the digit string into a real m³ value.
private fun parseMeterReading(digits: String): Float {
    if (digits.isBlank()) return 0f
    val d = digits.filter { it.isDigit() }.takeLast(8).padStart(8, '0').map { it.digitToInt() }
    return d[0] * 1000f + d[1] * 100f + d[2] * 10f + d[3] * 1f +
           d[4] * 0.1f + d[5] * 0.01f + d[6] * 0.001f + d[7] * 0.0001f
}
