package com.example.smartkit.ui.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartkit.ui.theme.SmartKitBackground
import com.example.smartkit.ui.theme.SmartKitCardWhite
import com.example.smartkit.ui.theme.SmartKitDarkGreen
import com.example.smartkit.ui.theme.SmartKitTextPrimary
import com.example.smartkit.ui.theme.SmartKitTextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutScreen(
    onNavigateBack: () -> Unit = {}
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "About SMARTKIT",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = SmartKitTextPrimary
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = SmartKitTextPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = SmartKitBackground
                )
            )
        },
        containerColor = SmartKitBackground
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(SmartKitDarkGreen),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "SK",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = androidx.compose.ui.graphics.Color.White
                )
            }

            Text(
                text = "SMARTKIT",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = SmartKitTextPrimary
            )

            Text(
                text = "Version 1.0.0 (Production)",
                fontSize = 13.sp,
                color = SmartKitTextSecondary
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = SmartKitCardWhite)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "A Multi-Purpose Toolkit App",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = SmartKitTextPrimary
                    )
                    Text(
                        text = "Calculators, unit converters, currency exchange rates, QR tools, internet tools, and text utilities — all packaged in one fast, offline-capable application with zero registration required.",
                        fontSize = 13.sp,
                        color = SmartKitTextSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Text(
                text = "Built with Jetpack Compose & Material 3",
                fontSize = 11.sp,
                color = SmartKitTextSecondary
            )
        }
    }
}
