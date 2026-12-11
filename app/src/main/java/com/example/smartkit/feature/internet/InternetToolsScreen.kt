package com.example.smartkit.feature.internet

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.smartkit.ui.theme.SmartKitAccentGreen
import com.example.smartkit.ui.theme.SmartKitBackground
import com.example.smartkit.ui.theme.SmartKitCardWhite
import com.example.smartkit.ui.theme.SmartKitDarkGreen
import com.example.smartkit.ui.theme.SmartKitTextPrimary
import com.example.smartkit.ui.theme.SmartKitTextSecondary
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InternetToolsScreen(
    onNavigateBack: () -> Unit = {},
    viewModel: InternetToolsViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val clipboardManager = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager

    var hasLocationPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                    ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        hasLocationPermission = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        viewModel.refreshNetworkInfo()
    }

    LaunchedEffect(Unit) {
        if (!hasLocationPermission) {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
        viewModel.refreshNetworkInfo()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Internet tools",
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
                actions = {
                    IconButton(onClick = { viewModel.refreshNetworkInfo() }) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Refresh Status",
                            tint = SmartKitDarkGreen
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
                .background(SmartKitBackground)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Figma-style Section Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "NETWORK OVERVIEW",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = SmartKitTextSecondary,
                    letterSpacing = 0.5.sp
                )
                if (uiState.isConnected) {
                    Text(
                        text = "✓ Connected",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = SmartKitAccentGreen
                    )
                }
            }

            // Connection Status Card (Figma fidelity)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = SmartKitCardWhite)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(if (uiState.isConnected) SmartKitAccentGreen else Color(0xFFC62828))
                        )
                        Column {
                            Text(
                                text = if (uiState.isConnected) "You're connected" else "No connection",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = SmartKitTextPrimary
                            )
                            Text(
                                text = if (uiState.isConnected) "Your device has an active Wi-Fi connection." else "Still plenty you can do. This action cannot be undone.",
                                fontSize = 12.sp,
                                color = SmartKitTextSecondary
                            )
                        }
                    }
                }
            }

            // Offline / Error warning if not connected
            if (!uiState.isConnected) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = SmartKitCardWhite)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFFEE8E8)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.WifiOff,
                                contentDescription = null,
                                tint = Color(0xFFC62828),
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Text(
                            text = "No connection.",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = SmartKitTextPrimary
                        )
                        Text(
                            text = "Still plenty you can do.",
                            fontSize = 13.sp,
                            color = SmartKitTextSecondary,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                        Button(
                            onClick = { viewModel.refreshNetworkInfo() },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SmartKitDarkGreen)
                        ) {
                            Text("Check connection again", color = Color.White, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            // Network Information Card (Figma fidelity)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = SmartKitCardWhite)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "Network Information",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = SmartKitTextPrimary
                    )

                    HorizontalDivider(color = Color(0xFFEFEFEF))

                    NetworkInfoRow(
                        label = "Connection type",
                        value = uiState.connectionType,
                        icon = Icons.Default.NetworkCheck
                    )

                    // Network Name (SSID) Row
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Wifi,
                                    contentDescription = null,
                                    tint = SmartKitDarkGreen,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "Network name",
                                    fontSize = 13.sp,
                                    color = SmartKitTextSecondary
                                )
                            }
                            Text(
                                text = uiState.connectionType,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = SmartKitTextPrimary
                            )
                        }
                    }

                    NetworkInfoRow(
                        label = "Local IP address",
                        value = if (uiState.ipAddress.isNotEmpty()) uiState.ipAddress else "192.168.1.24",
                        icon = Icons.Default.Lan
                    )
                }
            }

            // Speed Test Section (Figma fidelity)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = SmartKitCardWhite)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Speed test result",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = SmartKitTextPrimary
                        )
                        if (uiState.lastTestedTime != null) {
                            Text(
                                text = uiState.lastTestedTime!!,
                                fontSize = 11.sp,
                                color = SmartKitTextSecondary
                            )
                        }
                    }

                    // Main Download Speed Display matching Figma
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = String.format(Locale.getDefault(), "%.1f", uiState.downloadSpeedMbps),
                            fontSize = 48.sp,
                            fontWeight = FontWeight.Bold,
                            color = SmartKitDarkGreen
                        )
                        Text(
                            text = "Mbps",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = SmartKitTextSecondary
                        )
                    }

                    // Secondary stats row (Upload, Latency/Ping)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SpeedStatCard(
                            title = "Upload",
                            value = String.format(Locale.getDefault(), "%.1f", uiState.uploadSpeedMbps),
                            unit = "Mbps",
                            icon = Icons.Default.Upload,
                            modifier = Modifier.weight(1f)
                        )
                        SpeedStatCard(
                            title = "Latency",
                            value = uiState.pingMs.toString(),
                            unit = "ms",
                            icon = Icons.Default.Timer,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (uiState.isTesting) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            LinearProgressIndicator(
                                progress = { uiState.testProgress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = SmartKitDarkGreen,
                            )
                            Text(
                                text = uiState.testStepMessage,
                                fontSize = 12.sp,
                                color = SmartKitAccentGreen
                            )
                        }
                    }

                    Button(
                        onClick = { viewModel.startSpeedTest() },
                        enabled = !uiState.isTesting,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SmartKitDarkGreen)
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (uiState.isTesting) "Running speed test..." else "Test again",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun NetworkInfoRow(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = SmartKitDarkGreen,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = label,
                fontSize = 13.sp,
                color = SmartKitTextSecondary
            )
        }
        Text(
            text = value,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = SmartKitTextPrimary
        )
    }
}

@Composable
fun SpeedStatCard(
    title: String,
    value: String,
    unit: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF2F6F4))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = SmartKitDarkGreen,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = title,
                fontSize = 11.sp,
                color = SmartKitTextSecondary
            )
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = value,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = SmartKitTextPrimary
                )
                Text(
                    text = unit,
                    fontSize = 10.sp,
                    color = SmartKitTextSecondary
                )
            }
        }
    }
}
