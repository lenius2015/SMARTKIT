package com.example.smartkit.core.navigation

sealed class Screen(val route: String, val title: String) {
    object Home : Screen("home", "Home")
    object Favorites : Screen("favorites", "Favorites")
    object History : Screen("history", "History")
    object Settings : Screen("settings", "Settings")

    // Sub-screens & Detail routes
    object Search : Screen("search", "Search tools")
    object Calculator : Screen("calculator", "Calculator")
    object UnitConverter : Screen("unit_converter", "Unit converter")
    object Currency : Screen("currency", "Currency")
    object QrTools : Screen("qr_tools", "QR tools")
    object TextTools : Screen("text_tools", "Text tools")
    object InternetTools : Screen("internet_tools", "Internet tools")
    object ClearHistory : Screen("clear_history", "Clear history")
    object About : Screen("about", "About SMARTKIT")
}
