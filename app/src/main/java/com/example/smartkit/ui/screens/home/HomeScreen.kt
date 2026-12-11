package com.example.smartkit.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.smartkit.ui.components.HeroBannerCard
import com.example.smartkit.ui.components.SearchBar
import com.example.smartkit.ui.components.ToolCategoryCard
import com.example.smartkit.ui.screens.favorites.FavoritesViewModel
import com.example.smartkit.ui.theme.IconBgCalculator
import com.example.smartkit.ui.theme.IconBgCurrency
import com.example.smartkit.ui.theme.IconBgInternetTools
import com.example.smartkit.ui.theme.IconBgQrTools
import com.example.smartkit.ui.theme.IconBgTextTools
import com.example.smartkit.ui.theme.IconBgUnitConverter
import com.example.smartkit.ui.theme.SmartKitAccentGreen
import com.example.smartkit.ui.theme.SmartKitBackground
import com.example.smartkit.ui.theme.SmartKitTextPrimary
import com.example.smartkit.ui.theme.SmartKitTextSecondary

data class ToolCategoryItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val iconSymbol: String,
    val iconBgColor: androidx.compose.ui.graphics.Color
)

val toolCategories = listOf(
    ToolCategoryItem(
        id = "calculator",
        title = "Calculator",
        subtitle = "Basic, scientific & %",
        iconSymbol = "±",
        iconBgColor = IconBgCalculator
    ),
    ToolCategoryItem(
        id = "unit_converter",
        title = "Unit converter",
        subtitle = "Length, weight & more",
        iconSymbol = "⇄",
        iconBgColor = IconBgUnitConverter
    ),
    ToolCategoryItem(
        id = "currency",
        title = "Currency",
        subtitle = "Global exchange rates",
        iconSymbol = "$",
        iconBgColor = IconBgCurrency
    ),
    ToolCategoryItem(
        id = "qr_tools",
        title = "QR tools",
        subtitle = "Create, scan & share",
        iconSymbol = "☵",
        iconBgColor = IconBgQrTools
    ),
    ToolCategoryItem(
        id = "text_tools",
        title = "Text tools",
        subtitle = "Count, clean & format",
        iconSymbol = "Aa",
        iconBgColor = IconBgTextTools
    ),
    ToolCategoryItem(
        id = "internet_tools",
        title = "Internet tools",
        subtitle = "Connection & speed",
        iconSymbol = "↗",
        iconBgColor = IconBgInternetTools
    )
)

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    onCategoryClick: (String) -> Unit = {},
    onSearchClick: () -> Unit = {},
    favoritesViewModel: FavoritesViewModel = viewModel()
) {
    val scrollState = rememberScrollState()
    val favoriteIds by favoritesViewModel.favoriteIds.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SmartKitBackground)
            .verticalScroll(scrollState)
            .padding(horizontal = 24.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Banner Card
        HeroBannerCard(
            onExploreClick = { onCategoryClick("calculator") }
        )

        // Search Field
        SearchBar(
            placeholder = "Find a tool...",
            onClick = onSearchClick
        )

        // Section Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Explore tools",
                fontSize = 19.sp,
                fontWeight = FontWeight.SemiBold,
                color = SmartKitTextPrimary
            )
            Text(
                text = "${toolCategories.size} categories",
                fontSize = 11.sp,
                fontWeight = FontWeight.Normal,
                color = SmartKitTextSecondary
            )
        }

        // 2-Column Category Grid
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            toolCategories.chunked(2).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowItems.forEach { category ->
                        val isFav = favoriteIds.contains(category.id)
                        ToolCategoryCard(
                            title = category.title,
                            subtitle = category.subtitle,
                            iconSymbol = category.iconSymbol,
                            iconBgColor = category.iconBgColor,
                            isFavorite = isFav,
                            onFavoriteClick = { FavoritesViewModel.toggleFavorite(category.id) },
                            modifier = Modifier.weight(1f),
                            onClick = { onCategoryClick(category.id) }
                        )
                    }
                    if (rowItems.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Offline Availability Footer
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "●",
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                color = SmartKitAccentGreen
            )
            Spacer(modifier = Modifier.width(7.dp))
            Text(
                text = "Your essentials work offline. No account needed.",
                fontSize = 11.sp,
                fontWeight = FontWeight.Normal,
                color = SmartKitTextSecondary
            )
        }
    }
}
