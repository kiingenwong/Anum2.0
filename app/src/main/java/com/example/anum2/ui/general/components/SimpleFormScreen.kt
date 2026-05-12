package com.example.anum2.ui.general.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.anum2.ui.general.design.FigmaFormField
import com.example.anum2.ui.general.design.FigmaPrimaryButton
import com.example.anum2.ui.general.design.FigmaTopBar
import com.example.anum2.ui.general.design.GlassCard
import com.example.anum2.ui.general.design.ScreenBackground

@Composable
public fun SimpleFormScreen(title: String, button: String, onBackClick: () -> Unit, fields: List<Pair<String, String>>) {
    ScreenBackground {
        FigmaTopBar(title = title, showBack = true, onBackClick = onBackClick)
        GlassCard(
            modifier = Modifier
                .padding(start = 16.dp, end = 16.dp, top = 260.dp)
                .fillMaxWidth()
                .height(if (fields.size > 3) 360.dp else 275.dp)
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(32.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 14.dp, end = 15.dp, top = 48.dp)
            ) {
                fields.forEach { (label, value) -> FigmaFormField(label, value) }
            }
        }
        FigmaPrimaryButton(button, modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 28.dp).width(296.dp))
    }
}