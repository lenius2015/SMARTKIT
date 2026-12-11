# Apply Figma Design Consistency Across All SmartKit Screens

Review and refine all screens, navigation components, cards, buttons, color themes, typography, and layout spacing in the SmartKit application to match the exact visual style and design system defined in the Figma project **APP-DEVELOPMENT-2026**.

## User Review Required

> [!IMPORTANT]
> This plan ensures every screen in SmartKit adheres strictly to the Figma design system (sage/forest green palette, consistent typography, rounded cards, unified top bars and bottom navigation bars, and proper light/dark theme support).

## Open Questions

- None. All visual specifications (colors, typography scales, card shapes, bottom navigation bar arrangement, dark/light themes) are clearly established in the Figma design export.

## Proposed Changes

We will audit and update the design system, shared components, and all feature screens to guarantee 100% fidelity to the Figma design system.

### Design System & Theme (`com.example.smartkit.ui.theme`)
- **[MODIFY]** [Color.kt](file:///C:/Users/ALLEN/AndroidStudioProjects/SMARTKIT/app/src/main/java/com/example/smartkit/ui/theme/Color.kt): Refine color aliases and dark/light color schemes to match Figma exact color codes.
- **[MODIFY]** [Theme.kt](file:///C:/Users/ALLEN/AndroidStudioProjects/SMARTKIT/app/src/main/java/com/example/smartkit/ui/theme/Theme.kt): Ensure status bar color, surface colors, and theme parameters correctly align with Figma light and dark mode specifications.

### Shared UI Components (`com.example.smartkit.ui.components` & `core.ui`)
- **[MODIFY]** [SmartKitBottomNavigation.kt](file:///C:/Users/ALLEN/AndroidStudioProjects/SMARTKIT/app/src/main/java/com/example/smartkit/ui/components/SmartKitBottomNavigation.kt): Ensure bottom nav bar matches the Figma design (active/inactive states, icons, labels, padding).
- **[MODIFY]** [SmartKitTopAppBar.kt](file:///C:/Users/ALLEN/AndroidStudioProjects/SMARTKIT/app/src/main/java/com/example/smartkit/ui/components/SmartKitTopAppBar.kt): Unify top app bar styling across all screens.
- **[MODIFY]** [ToolCategoryCard.kt](file:///C:/Users/ALLEN/AndroidStudioProjects/SMARTKIT/app/src/main/java/com/example/smartkit/ui/components/ToolCategoryCard.kt) & [HeroBannerCard.kt](file:///C:/Users/ALLEN/AndroidStudioProjects/SMARTKIT/app/src/main/java/com/example/smartkit/ui/components/HeroBannerCard.kt): Standardize card elevation, padding, border radius, and icon background tints.

### Feature Screens (`com.example.smartkit.feature` & `ui.screens`)
- **[MODIFY]** [HomeScreen.kt](file:///C:/Users/ALLEN/AndroidStudioProjects/SMARTKIT/app/src/main/java/com/example/smartkit/ui/screens/home/HomeScreen.kt) & [SearchScreen.kt](file:///C:/Users/ALLEN/AndroidStudioProjects/SMARTKIT/app/src/main/java/com/example/smartkit/feature/search/SearchScreen.kt): Match Home dashboard hero banner, search bar styling, and category grid.
- **[MODIFY]** [CalculatorScreen.kt](file:///C:/Users/ALLEN/AndroidStudioProjects/SMARTKIT/app/src/main/java/com/example/smartkit/feature/calculator/CalculatorScreen.kt): Standardize calculator keypad button styles, display typography, and switch tabs (Basic/Scientific/Percentage).
- **[MODIFY]** [UnitConverterScreen.kt](file:///C:/Users/ALLEN/AndroidStudioProjects/SMARTKIT/app/src/main/java/com/example/smartkit/feature/unitconverter/UnitConverterScreen.kt): Update conversion card inputs, dropdowns, and quick reference cards.
- **[MODIFY]** [CurrencyScreen.kt](file:///C:/Users/ALLEN/AndroidStudioProjects/SMARTKIT/app/src/main/java/com/example/smartkit/feature/currency/CurrencyScreen.kt): Match currency exchange rate banner, offline rate badge, and conversion rows.
- **[MODIFY]** [QrToolsScreen.kt](file:///C:/Users/ALLEN/AndroidStudioProjects/SMARTKIT/app/src/main/java/com/example/smartkit/feature/qr/QrToolsScreen.kt): Match QR generator tabs (Text, Website, Wi-Fi), QR code display card, and scanner UI.
- **[MODIFY]** [InternetToolsScreen.kt](file:///C:/Users/ALLEN/AndroidStudioProjects/SMARTKIT/app/src/main/java/com/example/smartkit/feature/internet/InternetToolsScreen.kt): Match network speed test gauge, connection status cards, and offline state banners.
- **[MODIFY]** [TextToolsScreen.kt](file:///C:/Users/ALLEN/AndroidStudioProjects/SMARTKIT/app/src/main/java/com/example/smartkit/feature/texttools/TextToolsScreen.kt): Match text transformation cards and copy buttons.
- **[MODIFY]** [FavoritesScreen.kt](file:///C:/Users/ALLEN/AndroidStudioProjects/SMARTKIT/app/src/main/java/com/example/smartkit/ui/screens/favorites/FavoritesScreen.kt) & [HistoryScreen.kt](file:///C:/Users/ALLEN/AndroidStudioProjects/SMARTKIT/app/src/main/java/com/example/smartkit/ui/screens/history/HistoryScreen.kt): Match favorites list items, history items, and clear history dialog/action styling.
- **[MODIFY]** [SettingsScreen.kt](file:///C:/Users/ALLEN/AndroidStudioProjects/SMARTKIT/app/src/main/java/com/example/smartkit/ui/screens/settings/SettingsScreen.kt): Match settings toggles, theme selectors (Light/Dark), and About section.

## Verification Plan

### Automated Tests
- Run Gradle build and unit tests to ensure all engines and viewmodels remain intact:
  ```bash
  gradle_build("app:assembleDebug")
  ```

### Manual Verification
- Deploy app to emulator/device or render Compose previews to verify visual fidelity against Figma designs for:
  - Home Dashboard & Search
  - Calculators & Converters
  - QR Tools & Scanner
  - Internet Tools & Speed Test
  - Text Tools, Favorites, History, Settings & Dark Mode
