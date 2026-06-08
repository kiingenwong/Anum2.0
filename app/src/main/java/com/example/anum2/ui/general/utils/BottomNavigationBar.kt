package com.example.anum2.ui.general.utils

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.anum2.R
import com.example.anum2.ui.theme.DarkPrimaryBlue
import com.example.anum2.ui.theme.FigmaCardEnd
import com.example.anum2.ui.theme.FigmaCardStart
import com.example.anum2.ui.theme.LocalDarkTheme


// The app's bottom nav bar: home / map on the left, meter / message on the right, and a
// raised circular Scan button in the middle. selectedIndex 0..4 highlights the active item.
@Composable
fun BottomNavigationBar(
    selectedIndex: Int,
    onItemSelected: (Int) -> Unit,
) {
    val isDark = LocalDarkTheme.current
    val barStart = if (isDark) MaterialTheme.colorScheme.surface else FigmaCardStart
    val barEnd = if (isDark) MaterialTheme.colorScheme.surfaceVariant else FigmaCardEnd
    val borderColor = MaterialTheme.colorScheme.outline
    val centerBtnBg = MaterialTheme.colorScheme.primary
    val iconAccent = if (isDark) DarkPrimaryBlue else Color(0xFF5DA9F7)

    val items = listOf(
        BottomNavItem("home", R.drawable.home),
        BottomNavItem("map", R.drawable.map),
        BottomNavItem("scan", R.drawable.scan),
        BottomNavItem("meter", R.drawable.water_meter),
        BottomNavItem("message", R.drawable.message)
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(63.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Brush.horizontalGradient(listOf(barStart, barEnd)))
                .border(width = 1.2.dp, color = borderColor, shape = RoundedCornerShape(20.dp))
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically
            ) {
                BottomItem(item = items[0], isSelected = selectedIndex == 0, iconAccent = iconAccent, onClick = { onItemSelected(0) })
                Spacer(modifier = Modifier.width(30.dp))
                BottomItem(item = items[1], isSelected = selectedIndex == 1, iconAccent = iconAccent, onClick = { onItemSelected(1) })
            }

            Spacer(modifier = Modifier.width(80.dp))

            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                BottomItem(item = items[3], isSelected = selectedIndex == 3, iconAccent = iconAccent, onClick = { onItemSelected(3) })
                Spacer(modifier = Modifier.width(38.dp))
                BottomItem(item = items[4], isSelected = selectedIndex == 4, iconAccent = iconAccent, onClick = { onItemSelected(4) })
            }
        }

        // The centre Scan button - offset up so it pops above the bar.
        Box(
            modifier = Modifier
                .offset(y = (-31).dp)
                .size(64.dp)
                .clip(CircleShape)
                .background(centerBtnBg)
                .border(width = 2.dp, color = Color.White, shape = CircleShape)
                .clickable { onItemSelected(2) },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(R.drawable.scan),
                contentDescription = "Scan",
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(29.dp)
            )
        }
    }
}

@Composable
fun BottomItem(
    item: BottomNavItem,
    isSelected: Boolean,
    iconAccent: Color,
    onClick: () -> Unit
) {
    val contentColor = if (isSelected) MaterialTheme.colorScheme.primary else iconAccent
    val textColor = MaterialTheme.colorScheme.onBackground

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .clickable { onClick() }
            .width(42.dp)
            .padding(vertical = 3.dp)
    ) {
        Icon(
            painter = painterResource(item.icon),
            contentDescription = item.label,
            tint = contentColor,
            modifier = Modifier.size(24.dp)
        )
        Text(
            text = item.label,
            color = textColor,
            fontSize = 8.sp,
            letterSpacing = 0.5.sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

// One nav entry: its label and the drawable resource id for its icon.
data class BottomNavItem(
    val label: String,
    val icon: Int
)
