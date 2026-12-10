package com.example.smartkit.feature.currency

data class CurrencyItem(
    val code: String,
    val name: String,
    val symbol: String,
    val flag: String
)

object CurrencyData {

    val USD = CurrencyItem("USD", "US Dollar", "$", "🇺🇸")
    val TZS = CurrencyItem("TZS", "Tanzanian Shilling", "TSh", "🇹🇿")
    val EUR = CurrencyItem("EUR", "Euro", "€", "🇪🇺")
    val GBP = CurrencyItem("GBP", "British Pound", "£", "🇬🇧")

    val popularCurrencies = listOf(
        TZS,
        USD,
        EUR,
        GBP,
        CurrencyItem("KES", "Kenyan Shilling", "KSh", "🇰🇪"),
        CurrencyItem("ZAR", "South African Rand", "R", "🇿🇦"),
        CurrencyItem("JPY", "Japanese Yen", "¥", "🇯🇵"),
        CurrencyItem("CAD", "Canadian Dollar", "CA$", "🇨🇦"),
        CurrencyItem("AUD", "Australian Dollar", "A$", "🇦🇺"),
        CurrencyItem("CHF", "Swiss Franc", "CHF", "🇨🇭"),
        CurrencyItem("INR", "Indian Rupee", "₹", "🇮🇳"),
        CurrencyItem("CNY", "Chinese Yuan", "¥", "🇨🇳")
    )

    private val knownCurrenciesMap = mapOf(
        "USD" to USD,
        "TZS" to TZS,
        "EUR" to EUR,
        "GBP" to GBP,
        "KES" to CurrencyItem("KES", "Kenyan Shilling", "KSh", "🇰🇪"),
        "ZAR" to CurrencyItem("ZAR", "South African Rand", "R", "🇿🇦"),
        "JPY" to CurrencyItem("JPY", "Japanese Yen", "¥", "🇯🇵"),
        "CAD" to CurrencyItem("CAD", "Canadian Dollar", "CA$", "🇨🇦"),
        "AUD" to CurrencyItem("AUD", "Australian Dollar", "A$", "🇦🇺"),
        "CHF" to CurrencyItem("CHF", "Swiss Franc", "CHF", "🇨🇭"),
        "INR" to CurrencyItem("INR", "Indian Rupee", "₹", "🇮🇳"),
        "CNY" to CurrencyItem("CNY", "Chinese Yuan", "¥", "🇨🇳"),
        "BRL" to CurrencyItem("BRL", "Brazilian Real", "R$", "🇧🇷"),
        "NGN" to CurrencyItem("NGN", "Nigerian Naira", "₦", "🇳🇬"),
        "UGX" to CurrencyItem("UGX", "Ugandan Shilling", "USh", "🇺🇬"),
        "RWF" to CurrencyItem("RWF", "Rwandan Franc", "FRw", "🇷🇼"),
        "EGP" to CurrencyItem("EGP", "Egyptian Pound", "E£", "🇪🇬"),
        "AED" to CurrencyItem("AED", "UAE Dirham", "AED", "🇦🇪"),
        "SAR" to CurrencyItem("SAR", "Saudi Riyal", "SAR", "🇸🇦"),
        "NZD" to CurrencyItem("NZD", "New Zealand Dollar", "NZ$", "🇳🇿"),
        "SGD" to CurrencyItem("SGD", "Singapore Dollar", "S$", "🇸🇬"),
        "HKD" to CurrencyItem("HKD", "Hong Kong Dollar", "HK$", "🇭🇰"),
        "SEK" to CurrencyItem("SEK", "Swedish Krona", "kr", "🇸🇪"),
        "NOK" to CurrencyItem("NOK", "Norwegian Krone", "kr", "🇳🇴"),
        "DKK" to CurrencyItem("DKK", "Danish Krone", "kr", "🇩🇰"),
        "PLN" to CurrencyItem("PLN", "Polish Zloty", "zł", "🇵🇱"),
        "TRY" to CurrencyItem("TRY", "Turkish Lira", "₺", "🇹🇷"),
        "MXN" to CurrencyItem("MXN", "Mexican Peso", "MX$", "🇲🇽"),
        "GHS" to CurrencyItem("GHS", "Ghanaian Cedi", "GH₵", "🇬🇭"),
        "ETH" to CurrencyItem("ETH", "Ethiopian Birr", "Br", "🇪🇹"),
        "ZMW" to CurrencyItem("ZMW", "Zambian Kwacha", "ZK", "🇿🇲")
    )

    val defaultCurrencies = knownCurrenciesMap.values.toList()

    fun getCurrencyForCode(code: String): CurrencyItem {
        val upperCode = code.uppercase()
        return knownCurrenciesMap[upperCode] ?: CurrencyItem(
            code = upperCode,
            name = "$upperCode Currency",
            symbol = upperCode,
            flag = "🌐"
        )
    }

    fun getAllSupportedCurrencies(availableCodes: Set<String>): List<CurrencyItem> {
        val list = mutableListOf<CurrencyItem>()
        // First add popular in priority order
        for (item in popularCurrencies) {
            if (availableCodes.isEmpty() || availableCodes.contains(item.code)) {
                list.add(item)
            }
        }
        // Add other known or extra codes from API
        for (code in availableCodes.sorted()) {
            val item = getCurrencyForCode(code)
            if (list.none { it.code == item.code }) {
                list.add(item)
            }
        }
        if (list.isEmpty()) {
            return defaultCurrencies
        }
        return list
    }
}
