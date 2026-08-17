package com.example.chat.data.model

data class UserProfile(
    val firstName: String = "Babli",
    val lastName: String = "Rawat",
    val email: String = "br4535115@gmail.com",
    val phoneNumber: String = "62394 08569",
    val dialCode: String = "+91",
    val countryFlag: String = "🇮🇳",
    val countryName: String = "India",
    val avatarEmoji: String = "👩‍💼",
    val avatarColorHex: String = "#1E293B",
    val avatarUrl: String? = null,
    val about: String = "Hey there! I am using GlobalChat."
) {
    val fullName: String
        get() = if (lastName.isBlank()) firstName else "$firstName $lastName".trim()

    val fullFormattedNumber: String
        get() = "$dialCode $phoneNumber"

    val usernameHandle: String
        get() = "@${fullName.replace(" ", "_").uppercase()} (You)"
}
