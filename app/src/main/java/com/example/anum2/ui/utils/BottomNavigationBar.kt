package com.example.anum2.ui.utils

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.anum2.R

@Composable
fun BottomNavigationBar(
    selectedIndex: Int,
    onItemSelected: (Int) -> Unit,
) {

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
            .padding(horizontal = 18.dp, vertical = 10.dp),
        contentAlignment = Alignment.BottomCenter
    ) {

        // ===== Navigation Bar =====
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(78.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(
                    width = 2.dp,
                    color = MaterialTheme.colorScheme.primary,
                    shape = RoundedCornerShape(28.dp)
                )
                .padding(horizontal = 24.dp),

            verticalAlignment = Alignment.CenterVertically
        ) {

            // ===== LEFT SIDE =====
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically
            ) {

                BottomItem(
                    item = items[0],
                    isSelected = selectedIndex == 0,
                    onClick = { onItemSelected(0) }
                )

                Spacer(modifier = Modifier.width(30.dp))

                BottomItem(
                    item = items[1],
                    isSelected = selectedIndex == 1,
                    onClick = { onItemSelected(1) }
                )
            }

            // CENTER SPACE FOR SCAN BUTTON
            Spacer(modifier = Modifier.width(74.dp))

            // ===== RIGHT SIDE =====
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {

                BottomItem(
                    item = items[3],
                    isSelected = selectedIndex == 3,
                    onClick = { onItemSelected(3) }
                )

                Spacer(modifier = Modifier.width(38.dp))

                BottomItem(
                    item = items[4],
                    isSelected = selectedIndex == 4,
                    onClick = { onItemSelected(4) }
                )
            }
        }

        // ===== Floating Scan Button =====
        Box(
            modifier = Modifier
                .offset(y = (-30).dp)
                .size(76.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary)
                .border(
                    width = 2.dp,
                    color = Color.White,
                    shape = CircleShape
                )
                .clickable {
                    onItemSelected(2)
                },
            contentAlignment = Alignment.Center
        ) {

            Icon(
                painter = painterResource(R.drawable.scan),
                contentDescription = "Scan",
                tint = Color.White,
                modifier = Modifier.size(34.dp)
            )
        }
    }
}

@Composable
fun BottomItem(
    item: BottomNavItem,
    isSelected: Boolean,
    onClick: () -> Unit
) {

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .clickable { onClick() }
            .padding(vertical = 4.dp)
    ) {

        Icon(
            painter = painterResource(item.icon),
            contentDescription = item.label,
            tint = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.size(23.dp)
        )

        Text(
            text = item.label,
            color = MaterialTheme.colorScheme.onPrimary,
            fontSize = 10.sp,
            fontWeight = if (isSelected)
                FontWeight.SemiBold
            else
                FontWeight.Medium
        )
    }
}
data class BottomNavItem(
    val label: String,
    val icon: Int
)
