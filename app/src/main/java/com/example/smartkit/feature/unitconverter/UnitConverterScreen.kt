package com.example.smartkit.feature.unitconverter

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.smartkit.ui.theme.IconBgUnitConverter
import com.example.smartkit.ui.theme.SmartKitAccentGreen
import com.example.smartkit.ui.theme.SmartKitBackground
import com.example.smartkit.ui.theme.SmartKitCardWhite
import com.example.smartkit.ui.theme.SmartKitDarkGreen
import com.example.smartkit.ui.theme.SmartKitNavActiveBg
import com.example.smartkit.ui.theme.SmartKitTextPrimary
import com.example.smartkit.ui.theme.SmartKitTextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UnitConverterScreen(
    onNavigateBack: () -> Unit = {},
    viewModel: UnitConverterViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Unit converter",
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
                            contentDescription = "Conversion History",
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
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Category Tabs Bar
            CategorySelectorTabs(
                selectedCategory = uiState.category,
                onCategorySelected = { viewModel.selectCategory(it) }
            )

            // Conversion Box Container
            ConversionCardBox(
                uiState = uiState,
                onSourceUnitSelected = { viewModel.setSourceUnit(it) },
                onTargetUnitSelected = { viewModel.setTargetUnit(it) },
                onSwapUnits = { viewModel.swapUnits() }
            )

            // Validation Error Alert
            AnimatedVisibility(
                visible = uiState.isError && uiState.errorMessage != null,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                uiState.errorMessage?.let { errorMsg ->
                    ErrorCard(message = errorMsg)
                }
            }

            // Formula Explanation Card
            FormulaCard(
                formula = uiState.formulaDescription,
                onSaveHistory = { viewModel.saveCurrentConversionToHistory() }
            )

            // Quick Preset Values
            QuickPresetsRow(
                onPresetSelected = { presetStr ->
                    viewModel.onInputValueChange(presetStr)
                }
            )

            // On-Screen Keypad
            UnitConverterKeypad(
                isTemperature = uiState.category == UnitCategory.TEMPERATURE,
                onInput = { viewModel.onCharacterInput(it) },
                onClear = { viewModel.onClear() },
                onDelete = { viewModel.onDelete() },
                onConvert = { viewModel.saveCurrentConversionToHistory() }
            )

            Spacer(modifier = Modifier.height(12.dp))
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
private fun CategorySelectorTabs(
    selectedCategory: UnitCategory,
    onCategorySelected: (UnitCategory) -> Unit
) {
    val categories = UnitCategory.entries
    val selectedIndex = categories.indexOf(selectedCategory)

    ScrollableTabRow(
        selectedTabIndex = selectedIndex,
        containerColor = SmartKitCardWhite,
        contentColor = SmartKitDarkGreen,
        edgePadding = 12.dp,
        indicator = { tabPositions ->
            if (selectedIndex < tabPositions.size) {
                TabRowDefaults.SecondaryIndicator(
                    Modifier.tabIndicatorOffset(tabPositions[selectedIndex]),
                    color = SmartKitDarkGreen,
                    height = 3.dp
                )
            }
        },
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
    ) {
        categories.forEach { cat ->
            val isSelected = cat == selectedCategory
            Tab(
                selected = isSelected,
                onClick = { onCategorySelected(cat) },
                text = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(text = cat.iconSymbol, fontSize = 14.sp)
                        Text(
                            text = cat.displayName,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 14.sp,
                            color = if (isSelected) SmartKitDarkGreen else SmartKitTextSecondary
                        )
                    }
                }
            )
        }
    }
}

@Composable
private fun ConversionCardBox(
    uiState: UnitConverterUiState,
    onSourceUnitSelected: (UnitItem) -> Unit,
    onTargetUnitSelected: (UnitItem) -> Unit,
    onSwapUnits: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(SmartKitCardWhite)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Category Header Badge
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(IconBgUnitConverter)
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Text(
                    text = "${uiState.category.iconSymbol} ${uiState.category.displayName.uppercase()}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = SmartKitDarkGreen
                )
            }
            Text(
                text = "Offline Available",
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = SmartKitAccentGreen
            )
        }

        // FROM / Source Section
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "FROM",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = SmartKitTextSecondary,
                letterSpacing = 0.5.sp
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                UnitDropdownPicker(
                    selectedUnit = uiState.sourceUnit,
                    availableUnits = uiState.availableUnits,
                    onUnitSelected = onSourceUnitSelected,
                    modifier = Modifier.weight(1.2f)
                )

                Spacer(modifier = Modifier.width(12.dp))

                // Input value display
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(SmartKitBackground)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    Text(
                        text = uiState.inputValue.ifEmpty { "0" },
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = SmartKitTextPrimary,
                        maxLines = 1
                    )
                }
            }
        }

        // Swap Units Row Button
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(SmartKitNavActiveBg)
                    .clickable { onSwapUnits() },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "⇅",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = SmartKitDarkGreen
                )
            }
        }

        // TO / Target Section
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "TO",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = SmartKitTextSecondary,
                letterSpacing = 0.5.sp
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                UnitDropdownPicker(
                    selectedUnit = uiState.targetUnit,
                    availableUnits = uiState.availableUnits,
                    onUnitSelected = onTargetUnitSelected,
                    modifier = Modifier.weight(1.2f)
                )

                Spacer(modifier = Modifier.width(12.dp))

                // Converted result display
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(IconBgUnitConverter)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    Text(
                        text = if (uiState.isError) "Error" else uiState.formattedResult,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (uiState.isError) Color(0xFFD32F2F) else SmartKitDarkGreen,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun UnitDropdownPicker(
    selectedUnit: UnitItem,
    availableUnits: List<UnitItem>,
    onUnitSelected: (UnitItem) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(SmartKitBackground)
                .border(1.dp, Color(0xFFE0ECE6), RoundedCornerShape(14.dp))
                .clickable { expanded = true }
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = selectedUnit.name,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = SmartKitTextPrimary
                )
                Text(
                    text = selectedUnit.symbol,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = SmartKitTextSecondary
                )
            }
            Icon(
                imageVector = Icons.Default.ArrowDropDown,
                contentDescription = "Select Unit",
                tint = SmartKitDarkGreen
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier
                .background(SmartKitCardWhite)
                .clip(RoundedCornerShape(12.dp))
        ) {
            availableUnits.forEach { unit ->
                DropdownMenuItem(
                    text = {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = unit.name,
                                fontSize = 14.sp,
                                fontWeight = if (unit.id == selectedUnit.id) FontWeight.Bold else FontWeight.Normal,
                                color = if (unit.id == selectedUnit.id) SmartKitDarkGreen else SmartKitTextPrimary
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = unit.symbol,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = SmartKitTextSecondary
                            )
                        }
                    },
                    onClick = {
                        onUnitSelected(unit)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun ErrorCard(message: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFFFFEBEE))
            .border(1.dp, Color(0xFFFFCDD2), RoundedCornerShape(16.dp))
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.Info,
            contentDescription = "Error",
            tint = Color(0xFFD32F2F),
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = message,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFFD32F2F)
        )
    }
}

@Composable
private fun FormulaCard(
    formula: String,
    onSaveHistory: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(SmartKitCardWhite)
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Formula / Ratio",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = SmartKitTextSecondary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = formula,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = SmartKitDarkGreen
            )
        }

        Button(
            onClick = onSaveHistory,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = SmartKitNavActiveBg,
                contentColor = SmartKitDarkGreen
            )
        ) {
            Text(text = "Save", fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun QuickPresetsRow(onPresetSelected: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = "QUICK PRESETS",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = SmartKitTextSecondary,
            letterSpacing = 0.5.sp
        )

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(listOf("1", "5", "10", "25", "50", "100", "500", "1000")) { preset ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(SmartKitCardWhite)
                        .border(1.dp, Color(0xFFE2ECE7), RoundedCornerShape(12.dp))
                        .clickable { onPresetSelected(preset) }
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = preset,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = SmartKitDarkGreen
                    )
                }
            }
        }
    }
}

@Composable
private fun UnitConverterKeypad(
    isTemperature: Boolean,
    onInput: (String) -> Unit,
    onClear: () -> Unit,
    onDelete: () -> Unit,
    onConvert: () -> Unit
) {
    val rows = listOf(
        listOf("7", "8", "9", "AC"),
        listOf("4", "5", "6", "⌫"),
        listOf("1", "2", "3", if (isTemperature) "±" else "."),
        listOf("0", if (isTemperature) "." else "00", "Save")
    )

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        rows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                row.forEach { symbol ->
                    val isAction = symbol == "AC" || symbol == "⌫" || symbol == "Save"
                    val isSave = symbol == "Save"

                    val weightModifier = if (isSave && row.size == 3) Modifier.weight(2f) else Modifier.weight(1f)

                    KeypadButton(
                        symbol = symbol,
                        isAction = isAction,
                        isSave = isSave,
                        modifier = weightModifier,
                        onClick = {
                            when (symbol) {
                                "AC" -> onClear()
                                "⌫" -> onDelete()
                                "Save" -> onConvert()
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
private fun KeypadButton(
    symbol: String,
    isAction: Boolean,
    isSave: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val bgColor = when {
        isSave -> SmartKitDarkGreen
        symbol == "AC" -> Color(0xFFFFEBEE)
        isAction -> SmartKitNavActiveBg
        else -> SmartKitCardWhite
    }

    val textColor = when {
        isSave -> Color.White
        symbol == "AC" -> Color(0xFFD32F2F)
        isAction -> SmartKitDarkGreen
        else -> SmartKitTextPrimary
    }

    Box(
        modifier = modifier
            .height(52.dp)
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
            fontSize = 18.sp,
            fontWeight = if (isSave || isAction) FontWeight.Bold else FontWeight.SemiBold,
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
                text = "Conversion History",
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
                    text = "No conversion history yet. Conversions will appear here.",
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
