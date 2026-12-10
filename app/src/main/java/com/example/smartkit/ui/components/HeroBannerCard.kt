package com.example.smartkit.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartkit.ui.theme.SmartKitBadgeText
import com.example.smartkit.ui.theme.SmartKitDarkGreen
import com.example.smartkit.ui.theme.SmartKitSubtleGreen
import com.example.smartkit.ui.theme.SmartKitTextWhite

@Composable
fun HeroBannerCard(
    modifier: Modifier = Modifier,
    onExploreClick: () -> Unit = {}
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(SmartKitDarkGreen)
            .padding(horizontal = 22.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Badge Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "YOUR EVERYDAY TOOLKIT",
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                color = SmartKitBadgeText,
                letterSpacing = 0.5.sp
            )
            Text(
                text = "↗",
                fontSize = 20.sp,
                fontWeight = FontWeight.Normal,
                color = SmartKitBadgeText
            )
        }

        // Headline
        Column {
            Text(
                text = "Less switching.",
                fontSize = 31.sp,
                fontWeight = FontWeight.SemiBold,
                lineHeight = 38.sp,
                color = SmartKitTextWhite
            )
            Text(
                text = "More doing.",
                fontSize = 31.sp,
                fontWeight = FontWeight.SemiBold,
                lineHeight = 38.sp,
                color = SmartKitTextWhite
            )
        }

        // Subtitle
        Text(
            text = "Six smart utilities. One simple place.",
            fontSize = 12.sp,
            fontWeight = FontWeight.Normal,
            color = SmartKitSubtleGreen
        )
    }
}
