package com.example.smartkit.ui.screens.settings

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartkit.ui.theme.SmartKitAccentGreen
import com.example.smartkit.ui.theme.SmartKitBackground
import com.example.smartkit.ui.theme.SmartKitCardWhite
import com.example.smartkit.ui.theme.SmartKitNavActiveBg
import com.example.smartkit.ui.theme.SmartKitTextPrimary
import com.example.smartkit.ui.theme.SmartKitTextSecondary

@Composable
fun SettingsScreen(
    isDarkTheme: Boolean,
    onThemeChange: (Boolean) -> Unit,
    saveHistory: Boolean,
    onSaveHistoryChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    onAboutClick: () -> Unit = {},
    onClearHistoryClick: () -> Unit = {}
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SmartKitBackground)
            .verticalScroll(scrollState)
            .padding(horizontal = 24.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Page Header
        Text(
            text = "Settings",
            fontSize = 23.sp,
            fontWeight = FontWeight.SemiBold,
            color = SmartKitTextPrimary
        )

        Text(
            text = "Make SMARTKIT feel like you.",
            fontSize = 23.sp,
            fontWeight = FontWeight.SemiBold,
            color = SmartKitTextPrimary
        )

        // APPEARANCE SECTION
        Text(
            text = "APPEARANCE",
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            color = SmartKitTextSecondary,
            letterSpacing = 0.5.sp
        )

        // Theme Toggle Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(SmartKitCardWhite)
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "App theme",
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = SmartKitTextPrimary
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Light Button
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(18.dp))
                        .background(if (!isDarkTheme) SmartKitNavActiveBg else Color.Transparent)
                        .clickable {
                            onThemeChange(false)
                            Toast.makeText(context, "Switched to Light theme", Toast.LENGTH_SHORT).show()
                        }
                        .padding(vertical = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "☼  Light",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (!isDarkTheme) SmartKitAccentGreen else SmartKitTextSecondary
                    )
                }

                // Dark Button
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(18.dp))
                        .background(if (isDarkTheme) SmartKitNavActiveBg else Color.Transparent)
                        .clickable {
                            onThemeChange(true)
                            Toast.makeText(context, "Switched to Dark theme", Toast.LENGTH_SHORT).show()
                        }
                        .padding(vertical = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "◐  Dark",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (isDarkTheme) SmartKitAccentGreen else SmartKitTextSecondary
                    )
                }
            }
        }

        // PREFERENCES SECTION
        Text(
            text = "PREFERENCES",
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            color = SmartKitTextSecondary,
            letterSpacing = 0.5.sp
        )

        // Save Activity History Card
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(SmartKitCardWhite)
                .clickable { onSaveHistoryChange(!saveHistory) }
                .padding(18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Save activity history",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = SmartKitTextPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Keep supported activities on this device",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Normal,
                    color = SmartKitTextSecondary
                )
            }
            Switch(
                checked = saveHistory,
                onCheckedChange = { onSaveHistoryChange(it) },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = SmartKitAccentGreen
                )
            )
        }

        // Decimal Places Card
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(SmartKitCardWhite)
                .clickable {
                    Toast.makeText(context, "Precision set to 10 decimal places", Toast.LENGTH_SHORT).show()
                }
                .padding(18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Decimal places",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = SmartKitTextPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Calculator precision",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Normal,
                    color = SmartKitTextSecondary
                )
            }
            Text(
                text = "10  ›",
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = SmartKitAccentGreen
            )
        }

        // YOUR DATA SECTION
        Text(
            text = "YOUR DATA",
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            color = SmartKitTextSecondary,
            letterSpacing = 0.5.sp
        )

        // Clear Activity History Card
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(SmartKitCardWhite)
                .clickable {
                    onClearHistoryClick()
                    Toast.makeText(context, "Activity history cleared successfully", Toast.LENGTH_SHORT).show()
                }
                .padding(18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Clear activity history",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFFA23E35)
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Remove saved activity records",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Normal,
                    color = SmartKitTextSecondary
                )
            }
            Text(
                text = "›",
                fontSize = 20.sp,
                fontWeight = FontWeight.Medium,
                color = SmartKitAccentGreen
            )
        }

        // About SMARTKIT Card
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(SmartKitCardWhite)
                .clickable { onAboutClick() }
                .padding(18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "About SMARTKIT",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = SmartKitTextPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Everyday essentials in one place",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Normal,
                    color = SmartKitTextSecondary
                )
            }
            Text(
                text = "›",
                fontSize = 20.sp,
                fontWeight = FontWeight.Medium,
                color = SmartKitAccentGreen
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "No registration. No extra apps. Just your toolkit.",
            fontSize = 11.sp,
            fontWeight = FontWeight.Normal,
            color = SmartKitTextSecondary
        )
    }
}
