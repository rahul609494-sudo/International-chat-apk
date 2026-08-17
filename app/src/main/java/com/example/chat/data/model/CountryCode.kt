package com.example.chat.data.model

data class CountryCode(
    val name: String,
    val dialCode: String,
    val flagEmoji: String,
    val isoCode: String,
    val placeholder: String
)

object CountryCodes {
    val ALL = listOf(
        CountryCode("India", "+91", "🇮🇳", "IN", "98765 43210"),
        CountryCode("United States", "+1", "🇺🇸", "US", "(555) 019-2834"),
        CountryCode("United Kingdom", "+44", "🇬🇧", "GB", "7911 123456"),
        CountryCode("United Arab Emirates", "+971", "🇦🇪", "AE", "50 123 4567"),
        CountryCode("Saudi Arabia", "+966", "🇸🇦", "SA", "50 123 4567"),
        CountryCode("Pakistan", "+92", "🇵🇰", "PK", "300 1234567"),
        CountryCode("Bangladesh", "+880", "🇧🇩", "BD", "1712-345678"),
        CountryCode("Germany", "+49", "🇩🇪", "DE", "151 23456789"),
        CountryCode("France", "+33", "🇫🇷", "FR", "6 12 34 56 78"),
        CountryCode("Japan", "+81", "🇯🇵", "JP", "90 1234 5678"),
        CountryCode("Brazil", "+55", "🇧🇷", "BR", "11 91234-5678"),
        CountryCode("Canada", "+1", "🇨🇦", "CA", "(416) 555-0143"),
        CountryCode("Australia", "+61", "🇦🇺", "AU", "412 345 678"),
        CountryCode("Singapore", "+65", "🇸🇬", "SG", "8123 4567"),
        CountryCode("Malaysia", "+60", "🇲🇾", "MY", "12-345 6789"),
        CountryCode("Spain", "+34", "🇪🇸", "ES", "612 34 56 78"),
        CountryCode("Italy", "+39", "🇮🇹", "IT", "312 345 6789"),
        CountryCode("Turkey", "+90", "🇹🇷", "TR", "512 345 6789"),
        CountryCode("South Africa", "+27", "🇿🇦", "ZA", "82 123 4567"),
        CountryCode("Mexico", "+52", "🇲🇽", "MX", "55 1234 5678")
    )

    fun findByDialCode(code: String): CountryCode {
        return ALL.find { it.dialCode == code } ?: ALL.first()
    }
}
