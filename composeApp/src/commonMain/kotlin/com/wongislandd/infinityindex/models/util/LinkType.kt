package com.wongislandd.infinityindex.models.util

enum class LinkType(
    val displayName: String
) {
    DETAILS("View on Comic Vine"),
    PURCHASE("Purchase"),
    IN_APP_LINK("Open in App"),
    WIKI("Wiki"),
    COMIC_LINK("Additional Comic Details"),
    READER("Read Online"),
    UNKNOWN("Unknown")
}
