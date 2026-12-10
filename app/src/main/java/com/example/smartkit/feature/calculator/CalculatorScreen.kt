package com.example.smartkit.feature.calculator

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.smartkit.ui.theme.IconBgCalculator
import com.example.smartkit.ui.theme.SmartKitAccentGreen
import com.example.smartkit.ui.theme.SmartKitBackground
import com.example.smartkit.ui.theme.SmartKitCardWhite
import com.example.smartkit.ui.theme.SmartKitDarkGreen
import com.example.smartkit.ui.theme.SmartKitNavActiveBg
import com.example.smartkit.ui.theme.SmartKitTextPrimary
import com.example.smartkit.ui.theme.SmartKitTextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorScreen(
    onNavigateBack: () -> Unit = {},
    viewModel: CalculatorViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Calculator",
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
                    IconButton(onClick = { viewModel.toggleHistorySheet() }) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Calculation History",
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
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Mode Tabs (Basic, Scientific, Percentage)
            ModeSelectorTabs(
                selectedMode = uiState.mode,
                onModeSelected = { viewModel.setMode(it) }
            )

            // Calculator Display Box
            CalculatorDisplay(
                expression = uiState.expression,
                previewResult = uiState.previewResult,
                result = uiState.result,
                isError = uiState.isError,
                isDegreeMode = uiState.isDegreeMode,
                mode = uiState.mode,
                onToggleDegree = { viewModel.toggleDegreeMode() },
                onDelete = { viewModel.onDelete() }
            )

            // Keypad & Mode UI
            when (uiState.mode) {
                CalculatorMode.BASIC -> {
                    BasicKeypad(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        onInput = { viewModel.onCharacterInput(it) },
                        onClear = { viewModel.onClear() },
                        onDelete = { viewModel.onDelete() },
                        onEquals = { viewModel.onEvaluate() }
                    )
                }
                CalculatorMode.SCIENTIFIC -> {
                    ScientificKeypad(
                        isDegreeMode = uiState.isDegreeMode,
                        onInput = { viewModel.onCharacterInput(it) },
                        onClear = { viewModel.onClear() },
                        onDelete = { viewModel.onDelete() },
                        onEquals = { viewModel.onEvaluate() },
                        onToggleDegree = { viewModel.toggleDegreeMode() }
                    )
                }
                CalculatorMode.PERCENTAGE -> {
                    PercentageCalculatorSection(
                        xValue = uiState.percentValueX,
                        yValue = uiState.percentValueY,
                        percentResult = uiState.percentResult,
                        onCalculate = { x, y -> viewModel.calculatePercentage(x, y) },
                        onInputExpression = { viewModel.onCharacterInput(it) },
                        onClear = { viewModel.onClear() },
                        onEquals = { viewModel.onEvaluate() }
                    )
                }
            }
        }

        // History Bottom Sheet
        if (uiState.showHistorySheet) {
            ModalBottomSheet(
                onDismissRequest = { viewModel.toggleHistorySheet() },
                sheetState = sheetState,
                containerColor = SmartKitCardWhite
            ) {
                HistorySheetContent(
                    historyList = uiState.historyList,
                    onItemClick = { item -> viewModel.loadHistoryItem(item) },
                    onClearHistory = { viewModel.clearHistory() }
                )
            }
        }
    }
}

@Composable
private fun ModeSelectorTabs(
    selectedMode: CalculatorMode,
    onModeSelected: (CalculatorMode) -> Unit
) {
    val modes = CalculatorMode.entries
    val selectedIndex = modes.indexOf(selectedMode)

    TabRow(
        selectedTabIndex = selectedIndex,
        containerColor = SmartKitCardWhite,
        contentColor = SmartKitDarkGreen,
        indicator = { tabPositions ->
            TabRowDefaults.SecondaryIndicator(
                Modifier.tabIndicatorOffset(tabPositions[selectedIndex]),
                color = SmartKitDarkGreen,
                height = 3.dp
            )
        },
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
    ) {
        modes.forEach { mode ->
            val isSelected = mode == selectedMode
            Tab(
                selected = isSelected,
                onClick = { onModeSelected(mode) },
                text = {
                    Text(
                        text = mode.name.lowercase().replaceFirstChar { it.uppercase() },
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 14.sp,
                        color = if (isSelected) SmartKitDarkGreen else SmartKitTextSecondary
                    )
                }
            )
        }
    }
}

@Composable
private fun CalculatorDisplay(
    expression: String,
    previewResult: String,
    result: String,
    isError: Boolean,
    isDegreeMode: Boolean,
    mode: CalculatorMode,
    onToggleDegree: () -> Unit,
    onDelete: () -> Unit
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(SmartKitCardWhite)
            .padding(18.dp),
        horizontalAlignment = Alignment.End
    ) {
        // Status Row (DEG/RAD & Mode)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(IconBgCalculator)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = mode.name,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = SmartKitDarkGreen
                    )
                }
                if (mode == CalculatorMode.SCIENTIFIC) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(SmartKitNavActiveBg)
                            .clickable { onToggleDegree() }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (isDegreeMode) "DEG" else "RAD",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = SmartKitAccentGreen
                        )
                    }
                }
            }

            if (expression.isNotEmpty()) {
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete",
                        tint = SmartKitTextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Expression Input Field
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(scrollState),
            horizontalArrangement = Arrangement.End
        ) {
            Text(
                text = expression.ifEmpty { "0" },
                fontSize = if (expression.length > 15) 20.sp else 26.sp,
                fontWeight = FontWeight.Normal,
                color = if (expression.isEmpty()) SmartKitTextSecondary else SmartKitTextPrimary,
                maxLines = 1
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Preview or Result Field
        val displayText = when {
            result.isNotEmpty() -> result
            previewResult.isNotEmpty() -> previewResult
            else -> ""
        }

        AnimatedVisibility(
            visible = displayText.isNotEmpty(),
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Text(
                text = displayText,
                fontSize = if (displayText.length > 12) 28.sp else 36.sp,
                fontWeight = FontWeight.Bold,
                color = if (isError) Color(0xFFD32F2F) else SmartKitDarkGreen,
                textAlign = TextAlign.End,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun BasicKeypad(
    modifier: Modifier = Modifier,
    onInput: (String) -> Unit,
    onClear: () -> Unit,
    onDelete: () -> Unit,
    onEquals: () -> Unit
) {
    val buttons = listOf(
        listOf("AC", "(", ")", "÷"),
        listOf("7", "8", "9", "×"),
        listOf("4", "5", "6", "-"),
        listOf("1", "2", "3", "+"),
        listOf("0", ".", "%", "=")
    )

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        buttons.forEach { row ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                row.forEach { symbol ->
                    CalcButton(
                        symbol = symbol,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        onClick = {
                            when (symbol) {
                                "AC" -> onClear()
                                "C" -> onClear()
                                "⌫" -> onDelete()
                                "=" -> onEquals()
                                else -> onInput(symbol)
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun ScientificKeypad(
    isDegreeMode: Boolean,
    onInput: (String) -> Unit,
    onClear: () -> Unit,
    onDelete: () -> Unit,
    onEquals: () -> Unit,
    onToggleDegree: () -> Unit
) {
    val sciButtons = listOf(
        listOf("sin", "cos", "tan", "log"),
        listOf("ln", "√", "^", "π"),
        listOf("e", "!", "of", if (isDegreeMode) "DEG" else "RAD")
    )

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Scientific function rows
        sciButtons.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                row.forEach { symbol ->
                    CalcButton(
                        symbol = symbol,
                        modifier = Modifier.weight(1f),
                        isScientific = true,
                        onClick = {
                            when (symbol) {
                                "DEG", "RAD" -> onToggleDegree()
                                "sin", "cos", "tan", "log", "ln", "√" -> {
                                    val func = if (symbol == "√") "√(" else "$symbol("
                                    onInput(func)
                                }
                                "of" -> onInput(" of ")
                                else -> onInput(symbol)
                            }
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Standard number keypad
        BasicKeypad(
            onInput = onInput,
            onClear = onClear,
            onDelete = onDelete,
            onEquals = onEquals
        )
    }
}

@Composable
private fun PercentageCalculatorSection(
    xValue: String,
    yValue: String,
    percentResult: String,
    onCalculate: (String, String) -> Unit,
    onInputExpression: (String) -> Unit,
    onClear: () -> Unit,
    onEquals: () -> Unit
) {
    var xInput by remember(xValue) { mutableStateOf(xValue) }
    var yInput by remember(yValue) { mutableStateOf(yValue) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(SmartKitCardWhite)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Percentage Calculator",
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            color = SmartKitTextPrimary
        )

        // Interactive "X % of Y = Z" row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = xInput,
                onValueChange = {
                    xInput = it
                    onCalculate(xInput, yInput)
                },
                modifier = Modifier.weight(1f),
                label = { Text("Percentage (%)", fontSize = 11.sp) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SmartKitDarkGreen,
                    unfocusedBorderColor = SmartKitNavActiveBg
                )
            )

            Text(
                text = "% of",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = SmartKitTextSecondary
            )

            OutlinedTextField(
                value = yInput,
                onValueChange = {
                    yInput = it
                    onCalculate(xInput, yInput)
                },
                modifier = Modifier.weight(1f),
                label = { Text("Total Value", fontSize = 11.sp) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SmartKitDarkGreen,
                    unfocusedBorderColor = SmartKitNavActiveBg
                )
            )
        }

        // Result Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(IconBgCalculator)
                .padding(14.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "= $percentResult",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = SmartKitDarkGreen
            )
        }

        // Quick Preset Percentages
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf("10", "15", "20", "25", "50").forEach { pct ->
                Button(
                    onClick = {
                        xInput = pct
                        onCalculate(pct, yInput)
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SmartKitNavActiveBg,
                        contentColor = SmartKitDarkGreen
                    )
                ) {
                    Text(text = "$pct%", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Basic Keypad for freeform percentage expressions like "50% of 200"
        Text(
            text = "Expression Keypad",
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = SmartKitTextSecondary
        )

        BasicKeypad(
            onInput = onInputExpression,
            onClear = onClear,
            onDelete = { /* handled by display */ },
            onEquals = onEquals
        )
    }
}

@Composable
private fun CalcButton(
    symbol: String,
    modifier: Modifier = Modifier,
    isScientific: Boolean = false,
    onClick: () -> Unit
) {
    val isOperator = symbol == "+" || symbol == "-" || symbol == "×" || symbol == "÷" || symbol == "%"
    val isEqual = symbol == "="
    val isClear = symbol == "AC" || symbol == "C"

    val bgColor = when {
        isEqual -> SmartKitDarkGreen
        isClear -> Color(0xFFFFEBEE)
        isOperator -> SmartKitNavActiveBg
        isScientific -> SmartKitBackground
        else -> SmartKitCardWhite
    }

    val textColor = when {
        isEqual -> Color.White
        isClear -> Color(0xFFD32F2F)
        isOperator -> SmartKitDarkGreen
        isScientific -> SmartKitAccentGreen
        else -> SmartKitTextPrimary
    }

    Box(
        modifier = modifier
            .heightIn(min = 54.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(bgColor)
            .border(
                width = 1.dp,
                color = if (bgColor == SmartKitCardWhite) Color(0xFFE8EEEC) else Color.Transparent,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = symbol,
            fontSize = if (symbol.length > 3) 13.sp else 20.sp,
            fontWeight = if (isEqual || isOperator || isClear) FontWeight.Bold else FontWeight.SemiBold,
            color = textColor
        )
    }
}

@Composable
private fun HistorySheetContent(
    historyList: List<com.example.smartkit.core.database.ActivityHistoryEntity>,
    onItemClick: (com.example.smartkit.core.database.ActivityHistoryEntity) -> Unit,
    onClearHistory: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Calculation History",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = SmartKitTextPrimary
            )
            if (historyList.isNotEmpty()) {
                Text(
                    text = "Clear All",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFFD32F2F),
                    modifier = Modifier.clickable { onClearHistory() }
                )
            }
        }

        if (historyList.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No history yet. Perform calculations to see them here.",
                    fontSize = 13.sp,
                    color = SmartKitTextSecondary,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(320.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(historyList, key = { it.id }) { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(SmartKitBackground)
                            .clickable { onItemClick(item) }
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = item.expression,
                                fontSize = 14.sp,
                                color = SmartKitTextSecondary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "= ${item.result}",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = SmartKitDarkGreen
                            )
                        }
                        Text(
                            text = "Use",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = SmartKitAccentGreen
                        )
                    }
                }
            }
        }
    }
}
