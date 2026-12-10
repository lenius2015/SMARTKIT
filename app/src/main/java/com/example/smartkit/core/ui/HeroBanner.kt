package com.example.smartkit.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartkit.ui.theme.ForestGreenPrimary
import com.example.smartkit.ui.theme.MintAccent
import com.example.smartkit.ui.theme.SubtextGreen

@Composable
fun HeroBanner(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(ForestGreenPrimary)
            .padding(horizontal = 22.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "YOUR EVERYDAY TOOLKIT",
                style = MaterialTheme.typography.labelSmall,
                color = MintAccent
            )
            Text(
                text = "↗",
                fontSize = 20.sp,
                color = MintAccent
            )
        }
        Text(
            text = "Less switching.\nMore doing.",
            style = MaterialTheme.typography.displayLarge,
            color = MaterialTheme.colorScheme.onPrimary,
            lineHeight = 38.sp
        )
        Text(
            text = "Six smart utilities. One simple place.",
            style = MaterialTheme.typography.bodyMedium,
            color = SubtextGreen
        )
    }
}
