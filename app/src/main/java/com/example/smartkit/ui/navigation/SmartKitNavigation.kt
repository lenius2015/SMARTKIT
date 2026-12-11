package com.example.smartkit.ui.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.smartkit.core.navigation.Screen
import com.example.smartkit.feature.calculator.CalculatorScreen
import com.example.smartkit.feature.search.SearchScreen
import com.example.smartkit.feature.unitconverter.UnitConverterScreen
import com.example.smartkit.ui.components.NavDestination
import com.example.smartkit.ui.components.SmartKitBottomNavigation
import com.example.smartkit.ui.components.SmartKitTopAppBar
import com.example.smartkit.ui.screens.favorites.FavoritesScreen
import com.example.smartkit.ui.screens.history.HistoryScreen
import com.example.smartkit.ui.screens.home.HomeScreen
import com.example.smartkit.ui.screens.settings.AboutScreen
import com.example.smartkit.ui.screens.settings.SettingsScreen

@Composable
fun SmartKitApp(
    isDarkTheme: Boolean = false,
    onThemeChange: (Boolean) -> Unit = {},
    saveHistory: Boolean = true,
    onSaveHistoryChange: (Boolean) -> Unit = {},
    navController: NavHostController = rememberNavController()
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: NavDestination.HOME.route
    val isTopLevelDestination = NavDestination.entries.any { it.route == currentRoute }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            if (isTopLevelDestination) {
                SmartKitTopAppBar(
                    onSettingsClick = {
                        navController.navigate(NavDestination.SETTINGS.route) {
                            launchSingleTop = true
                        }
                    }
                )
            }
        },
        bottomBar = {
            if (isTopLevelDestination) {
                SmartKitBottomNavigation(
                    currentRoute = currentRoute,
                    onNavigate = { destination ->
                        navController.navigate(destination.route) {
                            popUpTo(NavDestination.HOME.route) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = NavDestination.HOME.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(NavDestination.HOME.route) {
                HomeScreen(
                    onCategoryClick = { categoryId ->
                        when (categoryId) {
                            "calculator" -> navController.navigate(Screen.Calculator.route)
                            "unit_converter" -> navController.navigate(Screen.UnitConverter.route)
                            "currency" -> navController.navigate(Screen.Currency.route)
                            "qr_tools" -> navController.navigate(Screen.QrTools.route)
                            "text_tools" -> navController.navigate(Screen.TextTools.route)
                            "internet_tools" -> navController.navigate(Screen.InternetTools.route)
                        }
                    },
                    onSearchClick = {
                        navController.navigate(Screen.Search.route)
                    }
                )
            }

            composable(Screen.Search.route) {
                SearchScreen(
                    onNavigateToTool = { route ->
                        when (route) {
                            "calculator" -> navController.navigate(Screen.Calculator.route)
                            "unit_converter" -> navController.navigate(Screen.UnitConverter.route)
                            "currency" -> navController.navigate(Screen.Currency.route)
                            "qr_tools" -> navController.navigate(Screen.QrTools.route)
                            "text_tools" -> navController.navigate(Screen.TextTools.route)
                            "internet_tools" -> navController.navigate(Screen.InternetTools.route)
                        }
                    }
                )
            }

            composable(Screen.Calculator.route) {
                CalculatorScreen(
                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            }

            composable(Screen.UnitConverter.route) {
                UnitConverterScreen(
                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            }

            composable(Screen.Currency.route) {
                com.example.smartkit.feature.currency.CurrencyScreen(
                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            }

            composable(Screen.QrTools.route) {
                com.example.smartkit.feature.qr.QrToolsScreen(
                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            }

            composable(Screen.TextTools.route) {
                com.example.smartkit.feature.texttools.TextToolsScreen(
                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            }

            composable(Screen.InternetTools.route) {
                com.example.smartkit.feature.internet.InternetToolsScreen(
                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            }

            composable(NavDestination.FAVORITES.route) {
                FavoritesScreen(
                    onNavigateToTool = { route ->
                        when (route) {
                            "calculator" -> navController.navigate(Screen.Calculator.route)
                            "unit_converter" -> navController.navigate(Screen.UnitConverter.route)
                            "currency" -> navController.navigate(Screen.Currency.route)
                            "qr_tools" -> navController.navigate(Screen.QrTools.route)
                            "text_tools" -> navController.navigate(Screen.TextTools.route)
                            "internet_tools" -> navController.navigate(Screen.InternetTools.route)
                        }
                    }
                )
            }

            composable(NavDestination.HISTORY.route) {
                HistoryScreen()
            }

            composable(NavDestination.SETTINGS.route) {
                SettingsScreen(
                    isDarkTheme = isDarkTheme,
                    onThemeChange = onThemeChange,
                    saveHistory = saveHistory,
                    onSaveHistoryChange = onSaveHistoryChange,
                    onAboutClick = {
                        navController.navigate("about")
                    },
                    onClearHistoryClick = {
                        // Clear history action handled by Toast in screen
                    }
                )
            }

            composable("about") {
                AboutScreen(
                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}
