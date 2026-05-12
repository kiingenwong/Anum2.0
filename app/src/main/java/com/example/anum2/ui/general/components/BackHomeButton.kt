package com.example.anum2.ui.general.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.anum2.R

@Composable
fun BackHomeButton(
    onBackHomeClick: () -> Unit,
    modifier: Modifier,
    iconColor: Color = MaterialTheme.colorScheme.onBackground
) {
    IconButton(
        onClick = onBackHomeClick,
        modifier = modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.92f))
    ) {
        Icon(
            painter = painterResource(R.drawable.previous),
            contentDescription = "Back",
            tint = iconColor,
            modifier = Modifier.size(28.dp)
        )
    }
}
