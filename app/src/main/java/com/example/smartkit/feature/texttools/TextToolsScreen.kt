package com.example.smartkit.feature.texttools

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.smartkit.ui.theme.SmartKitAccentGreen
import com.example.smartkit.ui.theme.SmartKitBackground
import com.example.smartkit.ui.theme.SmartKitCardWhite
import com.example.smartkit.ui.theme.SmartKitDarkGreen
import com.example.smartkit.ui.theme.SmartKitTextPrimary
import com.example.smartkit.ui.theme.SmartKitTextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TextToolsScreen(
    onNavigateBack: () -> Unit = {},
    viewModel: TextToolsViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Text tools",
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
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Figma-style Section Header & Subtitle
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "TEXT UTILITIES",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = SmartKitTextSecondary,
                    letterSpacing = 0.5.sp
                )
                Text(
                    text = "Small edits. Clearer words.",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = SmartKitTextPrimary
                )
            }

            // Input TextField Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = SmartKitCardWhite)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Input text",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = SmartKitTextPrimary
                        )
                        if (uiState.input.isNotEmpty()) {
                            TextButton(onClick = { viewModel.clearText() }) {
                                Icon(
                                    imageVector = Icons.Default.Clear,
                                    contentDescription = "Clear",
                                    modifier = Modifier.size(16.dp),
                                    tint = SmartKitDarkGreen
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Clear", color = SmartKitDarkGreen, fontSize = 12.sp)
                            }
                        }
                    }

                    OutlinedTextField(
                        value = uiState.input,
                        onValueChange = { viewModel.updateInput(it) },
                        placeholder = { Text("Type or paste your text here...") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(130.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = SmartKitCardWhite,
                            unfocusedContainerColor = SmartKitCardWhite,
                            focusedBorderColor = SmartKitDarkGreen,
                            unfocusedBorderColor = Color(0xFFD0D7D3)
                        )
                    )
                }
            }

            // Statistics Bar / Cards
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    title = "Words",
                    value = uiState.wordCount.toString(),
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "Characters",
                    value = uiState.charCount.toString(),
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "No spaces",
                    value = uiState.charCountNoSpaces.toString(),
                    modifier = Modifier.weight(1f)
                )
            }

            // Results Section Header
            Text(
                text = "Transformations & formatting",
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = SmartKitTextPrimary,
                modifier = Modifier.padding(top = 4.dp)
            )

            // Uppercase Card
            ResultCard(
                title = "UPPERCASE",
                resultText = uiState.uppercaseResult,
                onCopyClick = {
                    clipboardManager.setText(AnnotatedString(uiState.uppercaseResult))
                    Toast.makeText(context, "Copied uppercase text", Toast.LENGTH_SHORT).show()
                }
            )

            // Lowercase Card
            ResultCard(
                title = "lowercase",
                resultText = uiState.lowercaseResult,
                onCopyClick = {
                    clipboardManager.setText(AnnotatedString(uiState.lowercaseResult))
                    Toast.makeText(context, "Copied lowercase text", Toast.LENGTH_SHORT).show()
                }
            )

            // Remove Extra Spaces Card
            ResultCard(
                title = "Remove extra spaces",
                resultText = uiState.noExtraSpacesResult,
                onCopyClick = {
                    clipboardManager.setText(AnnotatedString(uiState.noExtraSpacesResult))
                    Toast.makeText(context, "Copied cleaned text", Toast.LENGTH_SHORT).show()
                }
            )
        }
    }
}

@Composable
fun StatCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = SmartKitCardWhite)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = value,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = SmartKitDarkGreen
            )
            Text(
                text = title,
                fontSize = 11.sp,
                color = SmartKitTextSecondary
            )
        }
    }
}

@Composable
fun ResultCard(
    title: String,
    resultText: String,
    onCopyClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = SmartKitCardWhite)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = SmartKitTextSecondary
                )
                IconButton(
                    onClick = onCopyClick,
                    enabled = resultText.isNotEmpty()
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "Copy $title",
                        tint = if (resultText.isNotEmpty()) SmartKitDarkGreen else SmartKitTextSecondary.copy(alpha = 0.4f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = Color(0xFFF2F6F4),
                        shape = RoundedCornerShape(12.dp)
                    )
                    .padding(14.dp)
            ) {
                Text(
                    text = if (resultText.isEmpty()) "(Empty)" else resultText,
                    fontSize = 14.sp,
                    color = if (resultText.isEmpty()) SmartKitTextSecondary.copy(alpha = 0.5f) else SmartKitTextPrimary
                )
            }
        }
    }
}
