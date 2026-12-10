package com.example.smartkit.ui.screens.history

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.smartkit.ui.theme.IconBgCalculator
import com.example.smartkit.ui.theme.IconBgCurrency
import com.example.smartkit.ui.theme.SmartKitBackground
import com.example.smartkit.ui.theme.SmartKitCardWhite
import com.example.smartkit.ui.theme.SmartKitTextPrimary
import com.example.smartkit.ui.theme.SmartKitTextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistoryScreen(
    modifier: Modifier = Modifier,
    viewModel: HistoryViewModel = viewModel()
) {
    val historyItems by viewModel.historyState.collectAsState()
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SmartKitBackground)
            .verticalScroll(scrollState)
            .padding(horizontal = 24.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "History",
            fontSize = 23.sp,
            fontWeight = FontWeight.SemiBold,
            color = SmartKitTextPrimary
        )

        if (historyItems.isEmpty()) {
            Text(
                text = "RECENT CALCULATIONS & ACTIVITIES",
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                color = SmartKitTextSecondary,
                letterSpacing = 0.5.sp
            )

            HistoryItemCard(
                title = "100 USD = 92.50 EUR",
                subtitle = "Currency · 09:35 · illustrative rate",
                iconSymbol = "$",
                iconBgColor = IconBgCurrency
            )

            HistoryItemCard(
                title = "125 × 8 = 1,000",
                subtitle = "Calculator · 16:22",
                iconSymbol = "±",
                iconBgColor = IconBgCalculator
            )

            HistoryItemCard(
                title = "15% of 240 = 36",
                subtitle = "Percentage · 11:05",
                iconSymbol = "%",
                iconBgColor = IconBgCalculator
            )
        } else {
            Text(
                text = "CALCULATION HISTORY",
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                color = SmartKitTextSecondary,
                letterSpacing = 0.5.sp
            )

            historyItems.forEach { item ->
                val timeStr = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(item.timestamp))
                val isCurrency = item.toolName.contains("Currency", ignoreCase = true)
                val isPercentage = item.expression.contains("%")
                val symbol = if (isCurrency) "$" else if (isPercentage) "%" else "±"
                val bgColor = if (isCurrency) IconBgCurrency else IconBgCalculator

                HistoryItemCard(
                    title = "${item.expression} = ${item.result}",
                    subtitle = "${item.toolName} · $timeStr",
                    iconSymbol = symbol,
                    iconBgColor = bgColor
                )
            }
        }
    }
}

@Composable
private fun HistoryItemCard(
    title: String,
    subtitle: String,
    iconSymbol: String,
    iconBgColor: androidx.compose.ui.graphics.Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(SmartKitCardWhite)
            .padding(18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(iconBgColor)
                .padding(horizontal = 10.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = iconSymbol,
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                color = SmartKitTextPrimary
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column {
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = SmartKitTextPrimary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                fontSize = 11.sp,
                fontWeight = FontWeight.Normal,
                color = SmartKitTextSecondary
            )
        }
    }
}
