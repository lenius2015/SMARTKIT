package com.example.smartkit.feature.qr

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.smartkit.ui.theme.SmartKitAccentGreen
import com.example.smartkit.ui.theme.SmartKitBackground
import com.example.smartkit.ui.theme.SmartKitCardWhite
import com.example.smartkit.ui.theme.SmartKitDarkGreen
import com.example.smartkit.ui.theme.SmartKitTextPrimary
import com.example.smartkit.ui.theme.SmartKitTextSecondary
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage
import java.util.concurrent.Executors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QrToolsScreen(
    onNavigateBack: () -> Unit = {},
    viewModel: QrToolsViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val clipboardManager = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasCameraPermission = isGranted
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "QR tools",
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
                .background(SmartKitBackground)
        ) {
            // Figma-style Tab Row (Generate vs Scan)
            TabRow(
                selectedTabIndex = uiState.selectedTab,
                containerColor = SmartKitCardWhite,
                contentColor = SmartKitDarkGreen,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[uiState.selectedTab]),
                        color = SmartKitDarkGreen,
                        height = 3.dp
                    )
                }
            ) {
                Tab(
                    selected = uiState.selectedTab == 0,
                    onClick = { viewModel.setSelectedTab(0) },
                    text = {
                        Text(
                            text = "Create QR",
                            fontWeight = if (uiState.selectedTab == 0) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 14.sp,
                            color = if (uiState.selectedTab == 0) SmartKitDarkGreen else SmartKitTextSecondary
                        )
                    }
                )
                Tab(
                    selected = uiState.selectedTab == 1,
                    onClick = {
                        viewModel.setSelectedTab(1)
                        if (!hasCameraPermission) {
                            permissionLauncher.launch(Manifest.permission.CAMERA)
                        }
                    },
                    text = {
                        Text(
                            text = "Scan QR",
                            fontWeight = if (uiState.selectedTab == 1) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 14.sp,
                            color = if (uiState.selectedTab == 1) SmartKitDarkGreen else SmartKitTextSecondary
                        )
                    }
                )
            }

            if (uiState.selectedTab == 0) {
                // GENERATE TAB (Figma Fidelity)
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Type selector chips (Text, Website, Wi-Fi) matching Figma
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = uiState.inputType == QrInputType.TEXT,
                            onClick = { viewModel.setInputType(QrInputType.TEXT) },
                            label = { Text("Text") },
                            modifier = Modifier.weight(1f),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SmartKitDarkGreen,
                                selectedLabelColor = Color.White
                            )
                        )
                        FilterChip(
                            selected = uiState.inputType == QrInputType.URL,
                            onClick = { viewModel.setInputType(QrInputType.URL) },
                            label = { Text("Website") },
                            modifier = Modifier.weight(1f),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SmartKitDarkGreen,
                                selectedLabelColor = Color.White
                            )
                        )
                        FilterChip(
                            selected = uiState.inputType == QrInputType.WIFI,
                            onClick = { viewModel.setInputType(QrInputType.WIFI) },
                            label = { Text("Wi-Fi") },
                            modifier = Modifier.weight(1f),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SmartKitDarkGreen,
                                selectedLabelColor = Color.White
                            )
                        )
                    }

                    // Figma-style descriptive card header based on input type
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = SmartKitCardWhite)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            val headerTitle = when (uiState.inputType) {
                                QrInputType.TEXT -> "A message, made scannable."
                                QrInputType.URL -> "One scan to your website."
                                QrInputType.WIFI -> "A warmer Wi-Fi welcome."
                            }
                            val headerSubtitle = when (uiState.inputType) {
                                QrInputType.TEXT -> "Type your text and turn it into a QR code."
                                QrInputType.URL -> "Paste a complete link to get started."
                                QrInputType.WIFI -> "Let guests connect with a single scan."
                            }

                            Text(
                                text = headerTitle,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = SmartKitTextPrimary
                            )
                            Text(
                                text = headerSubtitle,
                                fontSize = 12.sp,
                                color = SmartKitTextSecondary
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            // Input fields based on type
                            when (uiState.inputType) {
                                QrInputType.TEXT -> {
                                    OutlinedTextField(
                                        value = uiState.textInput,
                                        onValueChange = { viewModel.setTextInput(it) },
                                        placeholder = { Text("Add your text and turn it into a QR code.") },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(12.dp),
                                        minLines = 3,
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = SmartKitDarkGreen,
                                            unfocusedBorderColor = Color(0xFFD0D7D3)
                                        )
                                    )
                                }
                                QrInputType.URL -> {
                                    OutlinedTextField(
                                        value = uiState.urlInput,
                                        onValueChange = { viewModel.setUrlInput(it) },
                                        placeholder = { Text("https://example.com") },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(12.dp),
                                        singleLine = true,
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = SmartKitDarkGreen,
                                            unfocusedBorderColor = Color(0xFFD0D7D3)
                                        )
                                    )
                                }
                                QrInputType.WIFI -> {
                                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        OutlinedTextField(
                                            value = uiState.wifiSsid,
                                            onValueChange = { viewModel.setWifiSsid(it) },
                                            placeholder = { Text("Network SSID (e.g., Studio Wi-Fi)") },
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(12.dp),
                                            singleLine = true,
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = SmartKitDarkGreen,
                                                unfocusedBorderColor = Color(0xFFD0D7D3)
                                            )
                                        )
                                        OutlinedTextField(
                                            value = uiState.wifiPassword,
                                            onValueChange = { viewModel.setWifiPassword(it) },
                                            placeholder = { Text("Password") },
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(12.dp),
                                            singleLine = true,
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = SmartKitDarkGreen,
                                                unfocusedBorderColor = Color(0xFFD0D7D3)
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // QR Code Ready Display Card matching Figma
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = SmartKitCardWhite)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Text(
                                text = "✓ Your QR code is ready",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = SmartKitAccentGreen
                            )

                            if (uiState.generatedBitmap != null) {
                                Box(
                                    modifier = Modifier
                                        .size(200.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(Color.White)
                                        .border(BorderStroke(1.dp, Color(0xFFE0E6E2)), RoundedCornerShape(16.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Image(
                                        bitmap = uiState.generatedBitmap!!.asImageBitmap(),
                                        contentDescription = "Generated QR Code",
                                        modifier = Modifier
                                            .size(180.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { viewModel.saveQrCode(context) },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(1.dp, SmartKitDarkGreen)
                                    ) {
                                        Text("+ Save image", color = SmartKitDarkGreen, fontWeight = FontWeight.SemiBold)
                                    }

                                    Button(
                                        onClick = {
                                            val uri = viewModel.saveQrCode(context)
                                            if (uri != null) {
                                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                                    type = "image/png"
                                                    putExtra(Intent.EXTRA_STREAM, uri)
                                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                                }
                                                context.startActivity(Intent.createChooser(shareIntent, "Share QR Code"))
                                            }
                                        },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = SmartKitDarkGreen)
                                    ) {
                                        Text("Share", color = Color.White, fontWeight = FontWeight.SemiBold)
                                    }
                                }

                                if (uiState.saveMessage != null) {
                                    Text(
                                        text = uiState.saveMessage!!,
                                        fontSize = 11.sp,
                                        color = SmartKitAccentGreen
                                    )
                                }
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(200.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(Color(0xFFF0F4F2)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Ready to save or share\nYour QR code is generated on this device.",
                                        fontSize = 12.sp,
                                        color = SmartKitTextSecondary,
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                // SCAN TAB (Figma Camera & Viewfinder Fidelity)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(SmartKitDarkGreen)
                ) {
                    if (hasCameraPermission) {
                        val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
                        val cameraProviderFuture = remember { ProcessCameraProvider.getInstance(context) }
                        val executor = remember { Executors.newSingleThreadExecutor() }

                        AndroidView(
                            factory = { ctx ->
                                val previewView = PreviewView(ctx)
                                val cameraProvider = cameraProviderFuture.get()
                                val preview = Preview.Builder().build().also {
                                    it.setSurfaceProvider(previewView.surfaceProvider)
                                }
                                val imageAnalyzer = ImageAnalysis.Builder()
                                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                                    .build()
                                    .also { analysis ->
                                        analysis.setAnalyzer(executor) { imageProxy ->
                                            val mediaImage = imageProxy.image
                                            if (mediaImage != null) {
                                                val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
                                                val scanner = BarcodeScanning.getClient()
                                                scanner.process(image)
                                                    .addOnSuccessListener { barcodes ->
                                                        for (barcode in barcodes) {
                                                            barcode.rawValue?.let { value ->
                                                                viewModel.setScannedResult(value)
                                                            }
                                                        }
                                                    }
                                                    .addOnFailureListener {}
                                                    .addOnCompleteListener {
                                                        imageProxy.close()
                                                    }
                                            } else {
                                                imageProxy.close()
                                            }
                                        }
                                    }

                                try {
                                    cameraProvider.unbindAll()
                                    cameraProvider.bindToLifecycle(
                                        lifecycleOwner,
                                        CameraSelector.DEFAULT_BACK_CAMERA,
                                        preview,
                                        imageAnalyzer
                                    )
                                } catch (e: Exception) {
                                    e.printStackTrace()
                                }
                                previewView
                            },
                            modifier = Modifier.fillMaxSize()
                        )

                        // Figma-style Scanner Header & Viewfinder Frame Overlay
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Point your camera at a QR code",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(Color.Black.copy(alpha = 0.5f))
                                    .padding(horizontal = 16.dp, vertical = 8.dp)
                            )

                            // Viewfinder Box matching Figma design
                            Box(
                                modifier = Modifier
                                    .size(250.dp)
                                    .border(2.dp, SmartKitAccentGreen, RoundedCornerShape(20.dp))
                            )

                            Spacer(modifier = Modifier.height(32.dp))
                        }

                        // Scanned Result Overlay Card at bottom matching Figma scan result screen
                        if (uiState.scannedResult != null) {
                            Card(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = SmartKitCardWhite)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(20.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(
                                        text = "✓ QR code scanned",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = SmartKitAccentGreen
                                    )
                                    Text(
                                        text = "Here's what's inside.",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = SmartKitTextPrimary
                                    )
                                    Text(
                                        text = uiState.scannedResult!!,
                                        fontSize = 14.sp,
                                        color = SmartKitTextSecondary
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        OutlinedButton(
                                            onClick = {
                                                val clip = ClipData.newPlainText("Scanned QR", uiState.scannedResult)
                                                clipboardManager.setPrimaryClip(clip)
                                                viewModel.setCopied(true)
                                            },
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Text(if (uiState.isCopied) "Copied!" else "Copy link", color = SmartKitDarkGreen)
                                        }

                                        if (uiState.scannedResult!!.startsWith("http://") || uiState.scannedResult!!.startsWith("https://")) {
                                            Button(
                                                onClick = {
                                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(uiState.scannedResult))
                                                    context.startActivity(intent)
                                                },
                                                modifier = Modifier.weight(1f),
                                                shape = RoundedCornerShape(12.dp),
                                                colors = ButtonDefaults.buttonColors(containerColor = SmartKitDarkGreen)
                                            ) {
                                                Text("Open website", color = Color.White)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        // Figma-style Camera Permission Screen
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(SmartKitBackground)
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(Color(0xFFE2EBE5)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CameraAlt,
                                    contentDescription = null,
                                    modifier = Modifier.size(36.dp),
                                    tint = SmartKitDarkGreen
                                )
                            }
                            Spacer(modifier = Modifier.height(20.dp))
                            Text(
                                text = "A quick start starts\nwith your camera.",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = SmartKitTextPrimary,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Allow camera access to scan QR codes. Camera access is only needed for scanning.",
                                fontSize = 13.sp,
                                color = SmartKitTextSecondary,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(28.dp))
                            Button(
                                onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                                modifier = Modifier.fillMaxWidth(0.8f),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = SmartKitDarkGreen)
                            ) {
                                Text("Allow camera access", color = Color.White, fontWeight = FontWeight.SemiBold)
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            TextButton(onClick = onNavigateBack) {
                                Text("Not now", color = SmartKitTextSecondary)
                            }
                        }
                    }
                }
            }
        }
    }
}
