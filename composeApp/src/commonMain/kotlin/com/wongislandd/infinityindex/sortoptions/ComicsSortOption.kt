package com.wongislandd.infinityindex.sortoptions

import com.wongislandd.infinityindex.infra.util.SortOption

enum class ComicsSortOption(
    override val displayName: String,
    override val sortKey: String?,
    override val isDefault: Boolean = false
) : SortOption {
    DEFAULT(displayName = "Recently Updated", sortKey = "date_last_updated:desc", isDefault = true),
    COVER_DATE_DESC(displayName = "Cover Date (newest)", sortKey = "cover_date:desc"),
    COVER_DATE_ASC(displayName = "Cover Date (oldest)", sortKey = "cover_date:asc"),
    STORE_DATE_DESC(displayName = "Store Date (newest)", sortKey = "store_date:desc"),
    STORE_DATE_ASC(displayName = "Store Date (oldest)", sortKey = "store_date:asc"),
    NAME_DESC(displayName = "Name (Z-A)", sortKey = "name:desc"),
    NAME_ASC(displayName = "Name (A-Z)", sortKey = "name:asc"),
    ISSUE_NUMBER_DESC(displayName = "Issue Number (high-low)", sortKey = "issue_number:desc"),
    ISSUE_NUMBER_ASC(displayName = "Issue Number (low-high)", sortKey = "issue_number:asc")
}
