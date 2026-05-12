package com.example.anum2.ui.general.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
public fun RankingRow(first: String, second: String, third: String, header: Boolean = false) {
    val textColor = MaterialTheme.colorScheme.onBackground
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .height(40.dp)
            .padding(horizontal = 12.dp)
    ) {
        val weight = if (header) FontWeight.ExtraBold else FontWeight.Medium
        Text(first, color = textColor, fontSize = 12.sp, fontWeight = weight, modifier = Modifier.weight(1f))
        Text(second, color = textColor, fontSize = 12.sp, fontWeight = weight, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
        Text(third, color = textColor, fontSize = 12.sp, fontWeight = weight, modifier = Modifier.weight(1f), textAlign = TextAlign.End)
    }
}
