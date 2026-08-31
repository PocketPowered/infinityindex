package com.wongislandd.infinityindex.models.util

enum class DateType(
    val displayName: String
) {
    COVER_DATE("Cover Date"),
    STORE_DATE("Store Date"),
    ONSALE_DATE("On Sale"),
    FOC_DATE("FOC"),
    UNLIMITED_DATE("Unlimited Release"),
    DIGITAL_PURCHASE_DATE("Digital Purchase"),
    UNKNOWN("Unknown")
}
