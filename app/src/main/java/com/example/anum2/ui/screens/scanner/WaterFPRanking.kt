package com.example.anum2.ui.screens.scanner

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.rememberNavController
import com.example.anum2.R

data class WaterRankItem(
    val rank: Int,
    val title: String,
    val usage: String,
    val time: String,
    val cost: String,
    val updated: String
)

@Preview(showBackground = true)
@Composable
fun WaterFPRankingPreview() {
    WaterFPRanking(navController = rememberNavController())
}

@Composable
fun WaterFPRanking(navController: NavController) {

    val rankingList = listOf(
        WaterRankItem(1, "Industrial Washing Machine", "180.5", "45", "0.66", "2025-10-15 17:20"),
        WaterRankItem(2, "Cooling Tower Unit", "150.2", "30", "0.71", "2025-10-15 17:18"),
        WaterRankItem(3, "Bottle Filling Line", "132.8", "20", "0.63", "2025-10-15 17:10"),
        WaterRankItem(4, "Boiler (Steam Process)", "120.0", "25", "0.57", "2025-10-15 15:20")
    )

    Box(
        modifier = Modifier.fillMaxSize()
    ) {

        // Background Image
        Image(
            painter = painterResource(id = R.drawable.background),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {

                IconButton(
                    onClick = { navController.popBackStack() },
                    modifier = Modifier.offset(x = (-15).dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.previous),
                        tint = Color.White,
                        modifier = Modifier.size(20.dp),
                        contentDescription = "Back"
                    )
                }

                Text(
                    text = "Water Footprint Ranking",
                    fontSize = 22.sp,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )

                IconButton(
                    onClick = { navController.popBackStack() },
                    modifier = Modifier.offset(x = (10).dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 40.dp, height = 40.dp) // rectangle size
                            .background(
                                color = Color.White.copy(alpha = 0.2f), // semi-transparent background
                                shape = RoundedCornerShape(5.dp)       // rounded corners
                            ),
                        contentAlignment = Alignment.Center // centers the icon inside
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.info),
                            tint = Color.White,
                            modifier = Modifier.size(25.dp),
                            contentDescription = "Info"
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn {
                items(rankingList) { item ->
                    RankingCard(item)
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
fun RankingCard(item: WaterRankItem) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.padding(10.dp)) {
                // Number inside a circle at top-left
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .offset(x = (-10).dp)
                        .offset(y = (-8).dp)
                        .background(Color(0xFF00BCD4), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = item.rank.toString(),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                }

                // Column for the rest of the info, with some left padding so it doesn't overlap the number
                Column(
                    modifier = Modifier
                        .padding(start = 40.dp) // leaves space for the number circle
                ) {
                    Text(
                        text = item.title,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        style = MaterialTheme.typography.titleMedium
                    )

                    Spacer(modifier = Modifier.height(15.dp))

                    val stats = listOf(
                        "Water Usage (L)" to item.usage,
                        "Time per Use (min)" to item.time,
                        "Cost (RM)" to item.cost,
                        "Last Updated" to item.updated
                    )

                    Column {
                        stats.forEach { (label, value) ->
                            Row {
                                Text(
                                    text = label,
                                    modifier = Modifier.width(120.dp),
                                    fontWeight = FontWeight.SemiBold,
                                    lineHeight = 22.sp
                                )
                                Text(text = ":   $value")
                            }
                        }
                    }
                }
            }
        }
    }
}