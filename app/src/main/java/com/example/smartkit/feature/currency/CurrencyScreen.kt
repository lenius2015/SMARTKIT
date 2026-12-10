package com.example.smartkit.feature.currency

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.smartkit.ui.theme.IconBgCurrency
import com.example.smartkit.ui.theme.SmartKitAccentGreen
import com.example.smartkit.ui.theme.SmartKitBackground
import com.example.smartkit.ui.theme.SmartKitCardWhite
import com.example.smartkit.ui.theme.SmartKitDarkGreen
import com.example.smartkit.ui.theme.SmartKitTextPrimary
import com.example.smartkit.ui.theme.SmartKitTextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class PickerTarget { SOURCE, TARGET }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CurrencyScreen(
    onNavigateBack: () -> Unit = {},
    viewModel: CurrencyViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val scrollState = rememberScrollState()

    var showPickerSheet by remember { mutableStateOf(false) }
    var pickerTarget by remember { mutableStateOf(PickerTarget.SOURCE) }

    var showHistorySheet by remember { mutableStateOf(false) }
    var swapRotation by remember { mutableStateOf(0f) }
    val animatedRotation by animateFloatAsState(
        targetValue = swapRotation,
        animationSpec = tween(durationMillis = 300),
        label = "swapRotation"
    )

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val historySheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Currency converter",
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
                    IconButton(onClick = { viewModel.loadExchangeRates(forceRefresh = true) }) {
                        if (uiState.isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = SmartKitAccentGreen,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Refresh rates",
                                tint = SmartKitAccentGreen
                            )
                        }
                    }
                    IconButton(onClick = { showHistorySheet = true }) {
                        Text(
                            text = "⏱",
                            fontSize = 20.sp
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
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // Status Banner / Connection & Last Update Info
            RateStatusBanner(
                lastUpdateText = uiState.lastUpdateFormatted,
                isOffline = uiState.isOffline,
                statusMessage = uiState.statusMessage,
                errorMessage = uiState.errorMessage,
                onRetry = { viewModel.loadExchangeRates(forceRefresh = true) }
            )

            // Main Currency Converter Container Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = SmartKitCardWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {

                    // SOURCE CURRENCY (FROM)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "AMOUNT & FROM CURRENCY",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = SmartKitTextSecondary,
                            letterSpacing = 0.5.sp
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Amount Input Field
                            OutlinedTextField(
                                value = uiState.sourceAmountInput,
                                onValueChange = { viewModel.onSourceAmountChange(it) },
                                placeholder = { Text("0") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                trailingIcon = {
                                    if (uiState.sourceAmountInput.isNotEmpty()) {
                                        IconButton(onClick = { viewModel.onSourceAmountChange("") }) {
                                            Icon(
                                                imageVector = Icons.Default.Clear,
                                                contentDescription = "Clear",
                                                tint = SmartKitTextSecondary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                },
                                shape = RoundedCornerShape(16.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = SmartKitBackground,
                                    unfocusedContainerColor = SmartKitBackground,
                                    focusedBorderColor = SmartKitAccentGreen,
                                    unfocusedBorderColor = Color(0xFFE0E6E3)
                                ),
                                modifier = Modifier.weight(1.2f)
                            )

                            // Source Currency Selector Button
                            CurrencySelectorButton(
                                currency = uiState.sourceCurrency,
                                onClick = {
                                    pickerTarget = PickerTarget.SOURCE
                                    showPickerSheet = true
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    // SWAP CURRENCIES BUTTON
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(IconBgCurrency)
                                .border(1.5.dp, SmartKitAccentGreen, CircleShape)
                                .clickable {
                                    swapRotation += 180f
                                    viewModel.swapCurrencies()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "⇅",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = SmartKitDarkGreen,
                                modifier = Modifier.rotate(animatedRotation)
                            )
                        }
                    }

                    // TARGET CURRENCY (TO)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "CONVERTED TO",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = SmartKitTextSecondary,
                            letterSpacing = 0.5.sp
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Converted Output Value Box
                            Box(
                                modifier = Modifier
                                    .weight(1.2f)
                                    .height(56.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(SmartKitBackground)
                                    .border(1.dp, Color(0xFFE0E6E3), RoundedCornerShape(16.dp))
                                    .padding(horizontal = 16.dp),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                Text(
                                    text = uiState.convertedAmount.ifEmpty { "0.00" },
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SmartKitDarkGreen,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            // Target Currency Selector Button
                            CurrencySelectorButton(
                                currency = uiState.targetCurrency,
                                onClick = {
                                    pickerTarget = PickerTarget.TARGET
                                    showPickerSheet = true
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Quick Preset Amount Chips
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "QUICK AMOUNTS",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = SmartKitTextSecondary,
                    letterSpacing = 0.5.sp
                )

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val presets = listOf("10", "50", "100", "500", "1000", "5000")
                    items(presets) { preset ->
                        val isSelected = uiState.sourceAmountInput == preset
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) SmartKitDarkGreen else SmartKitCardWhite)
                                .border(
                                    1.dp,
                                    if (isSelected) SmartKitDarkGreen else Color(0xFFE0E6E3),
                                    RoundedCornerShape(12.dp)
                                )
                                .clickable { viewModel.setQuickAmount(preset) }
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${uiState.sourceCurrency.symbol} $preset",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = if (isSelected) Color.White else SmartKitTextPrimary
                            )
                        }
                    }
                }
            }

            // Live Exchange Rate Information Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = SmartKitCardWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Exchange Rate Details",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = SmartKitTextPrimary
                        )

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(IconBgCurrency)
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "${uiState.sourceCurrency.code} / ${uiState.targetCurrency.code}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = SmartKitDarkGreen
                            )
                        }
                    }

                    if (uiState.rateText.isNotEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(SmartKitBackground)
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = uiState.rateText,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = SmartKitAccentGreen
                            )
                            Text(
                                text = uiState.inverseRateText,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Normal,
                                color = SmartKitTextSecondary
                            )
                        }
                    }

                    // Popular target currencies shortcut pills
                    Text(
                        text = "Switch target currency:",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = SmartKitTextSecondary
                    )

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(CurrencyData.popularCurrencies) { item ->
                            val isSelected = uiState.targetCurrency.code == item.code
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isSelected) SmartKitAccentGreen else SmartKitBackground)
                                    .clickable { viewModel.onTargetCurrencySelect(item) }
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${item.flag} ${item.code}",
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) Color.White else SmartKitTextPrimary
                                )
                            }
                        }
                    }
                }
            }

            // Action Buttons Row: Save History & Copy Result
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = {
                        clipboardManager.setText(AnnotatedString(uiState.convertedAmount))
                        Toast.makeText(context, "Copied result: ${uiState.convertedAmount} ${uiState.targetCurrency.code}", Toast.LENGTH_SHORT).show()
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SmartKitCardWhite,
                        contentColor = SmartKitDarkGreen
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .border(1.dp, Color(0xFFE0E6E3), RoundedCornerShape(16.dp))
                ) {
                    Text(text = "📋", fontSize = 14.sp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "Copy", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }

                Button(
                    onClick = {
                        viewModel.saveConversionToHistory()
                        Toast.makeText(context, "Conversion saved to history!", Toast.LENGTH_SHORT).show()
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SmartKitDarkGreen,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(text = "💾", fontSize = 14.sp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "Save", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
        }
    }

    // CURRENCY PICKER BOTTOM SHEET
    if (showPickerSheet) {
        ModalBottomSheet(
            onDismissRequest = { showPickerSheet = false },
            sheetState = sheetState,
            containerColor = SmartKitCardWhite
        ) {
            CurrencyPickerSheetContent(
                title = if (pickerTarget == PickerTarget.SOURCE) "Select From Currency" else "Select To Currency",
                selectedCurrency = if (pickerTarget == PickerTarget.SOURCE) uiState.sourceCurrency else uiState.targetCurrency,
                availableCurrencies = uiState.availableCurrencies,
                ratesMap = uiState.ratesMap,
                onSelectCurrency = { currency ->
                    if (pickerTarget == PickerTarget.SOURCE) {
                        viewModel.onSourceCurrencySelect(currency)
                    } else {
                        viewModel.onTargetCurrencySelect(currency)
                    }
                    showPickerSheet = false
                }
            )
        }
    }

    // HISTORY BOTTOM SHEET
    if (showHistorySheet) {
        ModalBottomSheet(
            onDismissRequest = { showHistorySheet = false },
            sheetState = historySheetState,
            containerColor = SmartKitCardWhite
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Currency Conversion History",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = SmartKitTextPrimary
                )

                if (uiState.historyList.isEmpty()) {
                    Text(
                        text = "No saved currency conversions yet.",
                        fontSize = 13.sp,
                        color = SmartKitTextSecondary,
                        modifier = Modifier.padding(vertical = 24.dp)
                    )
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.height(300.dp)
                    ) {
                        items(uiState.historyList) { item ->
                            val timeStr = SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()).format(Date(item.timestamp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(SmartKitBackground)
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "${item.expression} = ${item.result}",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = SmartKitTextPrimary
                                    )
                                    Text(
                                        text = timeStr,
                                        fontSize = 11.sp,
                                        color = SmartKitTextSecondary
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun RateStatusBanner(
    lastUpdateText: String,
    isOffline: Boolean,
    statusMessage: String?,
    errorMessage: String?,
    onRetry: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Status Row (Live vs Offline badge + update timestamp)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Live / Offline Pill Badge
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isOffline) Color(0xFFFFF3E0) else Color(0xFFE8F5E9))
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(if (isOffline) Color(0xFFEF6C00) else SmartKitAccentGreen)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isOffline) "Offline (Cached)" else "Live Rates",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isOffline) Color(0xFFE65100) else SmartKitAccentGreen
                    )
                }
            }

            // Timestamp Text
            if (lastUpdateText.isNotEmpty()) {
                Text(
                    text = "Updated: $lastUpdateText",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Normal,
                    color = SmartKitTextSecondary
                )
            }
        }

        // Offline / Warning Info Notice
        if (isOffline && statusMessage != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFFFF8E1))
                    .border(1.dp, Color(0xFFFFE082), RoundedCornerShape(12.dp))
                    .padding(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Offline info",
                        tint = Color(0xFFF57F17),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = statusMessage,
                        fontSize = 12.sp,
                        color = Color(0xFF5D4037)
                    )
                }
            }
        }

        // Error Banner with Retry button
        if (errorMessage != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFFFEBEE))
                    .border(1.dp, Color(0xFFFFCDD2), RoundedCornerShape(12.dp))
                    .padding(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "Error info",
                            tint = Color(0xFFC62828),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = errorMessage,
                            fontSize = 12.sp,
                            color = Color(0xFFB71C1C)
                        )
                    }
                    Button(
                        onClick = onRetry,
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828)),
                        modifier = Modifier.height(32.dp)
                    ) {
                        Text(text = "Retry", fontSize = 11.sp, color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
private fun CurrencySelectorButton(
    currency: CurrencyItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(56.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(SmartKitBackground)
            .border(1.dp, Color(0xFFE0E6E3), RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(text = currency.flag, fontSize = 18.sp)
                Column {
                    Text(
                        text = currency.code,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = SmartKitTextPrimary
                    )
                    Text(
                        text = currency.symbol,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        color = SmartKitTextSecondary,
                        maxLines = 1
                    )
                }
            }

            Icon(
                imageVector = Icons.Default.ArrowDropDown,
                contentDescription = "Select currency",
                tint = SmartKitTextSecondary
            )
        }
    }
}

@Composable
private fun CurrencyPickerSheetContent(
    title: String,
    selectedCurrency: CurrencyItem,
    availableCurrencies: List<CurrencyItem>,
    ratesMap: Map<String, Double>,
    onSelectCurrency: (CurrencyItem) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }

    val filteredList = remember(searchQuery, availableCurrencies) {
        if (searchQuery.isBlank()) {
            availableCurrencies
        } else {
            availableCurrencies.filter {
                it.code.contains(searchQuery, ignoreCase = true) ||
                        it.name.contains(searchQuery, ignoreCase = true) ||
                        it.symbol.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = title,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = SmartKitTextPrimary
        )

        // Search Field
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search currency name or code...") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search",
                    tint = SmartKitTextSecondary
                )
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(
                            imageVector = Icons.Default.Clear,
                            contentDescription = "Clear",
                            tint = SmartKitTextSecondary
                        )
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = SmartKitBackground,
                unfocusedContainerColor = SmartKitBackground,
                focusedBorderColor = SmartKitAccentGreen,
                unfocusedBorderColor = Color(0xFFE0E6E3)
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Text(
            text = "${filteredList.size} currencies available",
            fontSize = 11.sp,
            color = SmartKitTextSecondary
        )

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.height(380.dp)
        ) {
            items(filteredList, key = { it.code }) { item ->
                val isSelected = item.code == selectedCurrency.code
                val rateVal = ratesMap[item.code]

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (isSelected) IconBgCurrency else SmartKitBackground)
                        .border(
                            1.dp,
                            if (isSelected) SmartKitAccentGreen else Color.Transparent,
                            RoundedCornerShape(14.dp)
                        )
                        .clickable { onSelectCurrency(item) }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(text = item.flag, fontSize = 24.sp)
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = item.code,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SmartKitTextPrimary
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "(${item.symbol})",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = SmartKitTextSecondary
                                )
                            }
                            Text(
                                text = item.name,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Normal,
                                color = SmartKitTextSecondary
                            )
                        }
                    }

                    if (rateVal != null) {
                        Text(
                            text = String.format(Locale.US, "%.2f", rateVal),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = SmartKitDarkGreen
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}
