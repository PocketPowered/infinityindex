package com.wongislandd.infinityindex.sortoptions

import com.wongislandd.infinityindex.infra.util.SortOption

enum class StoriesSortOption(
    override val displayName: String,
    override val sortKey: String?,
    override val isDefault: Boolean = false
) : SortOption {
    DEFAULT(displayName = "Default", sortKey = null, isDefault = true),
    NAME_DESC(displayName = "Name (Z-A)", sortKey = "name:desc"),
    NAME_ASC(displayName = "Name (A-Z)", sortKey = "name:asc"),
    MODIFIED_DESC(displayName = "Recently updated", sortKey = "date_last_updated:desc"),
    MODIFIED_ASC(displayName = "Least recently updated", sortKey = "date_last_updated:asc"),
}