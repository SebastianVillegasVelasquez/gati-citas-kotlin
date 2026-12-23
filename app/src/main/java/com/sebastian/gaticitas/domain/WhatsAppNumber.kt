package com.sebastian.gaticitas.domain

private const val COUNTRY_CODE = "57"
private const val LOCAL_MOBILE_LENGTH = 10
private const val INTERNATIONAL_MIN_LENGTH = 8
private const val INTERNATIONAL_MAX_LENGTH = 15

/**
 * Digits with country code, as wa.me expects, or null when the number cannot be
 * completed safely: guessing a prefix could open a chat with a stranger.
 */
fun whatsAppNumber(phone: String): String? {
    val digits = phone.filter { it in '0'..'9' }
    val isLocalMobile = digits.length == LOCAL_MOBILE_LENGTH && digits.startsWith("3")
    return when {
        phone.trim().startsWith("+") -> digits.takeIf { it.length in INTERNATIONAL_MIN_LENGTH..INTERNATIONAL_MAX_LENGTH }
        isLocalMobile -> COUNTRY_CODE + digits
        digits.length == COUNTRY_CODE.length + LOCAL_MOBILE_LENGTH && digits.startsWith(COUNTRY_CODE + "3") -> digits
        else -> null
    }
}
