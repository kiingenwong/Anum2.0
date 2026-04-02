package com.example.anum2.ui.screens.home.feature.scanner.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.anum2.R

@Composable
fun TopRightPanel (
    onGuideClick: () -> Unit,
    onRankingClick: () -> Unit
) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onGuideClick) {
                Icon(
                    painter = painterResource(R.drawable.info),
                    contentDescription = "Guide",
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.size(32.dp)
                )
            }

            IconButton(onClick = onRankingClick) {
                Icon(
                    painter = painterResource(R.drawable.ranking),
                    contentDescription = "Ranking",
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.size(32.dp)
                )
            }
        }
}