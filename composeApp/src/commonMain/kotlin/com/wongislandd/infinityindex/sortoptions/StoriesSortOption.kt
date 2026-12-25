package com.wongislandd.infinityindex.sortoptions

import com.wongislandd.infinityindex.infra.util.SortOption

enum class StoriesSortOption(
    override val displayName: String,
    override val sortKey: String?,
    override val isDefault: Boolean = false
) : SortOption {
    DEFAULT(displayName = "Default", sortKey = null, isDefault = true),
    NAME_DESC(displayName = "Name (dec)", sortKey = "name:desc"),
    NAME_ASC(displayName = "Name (asc)", sortKey = "name:asc"),
    MODIFIED_DESC(displayName = "Last Modified (dec)", sortKey = "date_last_updated:desc"),
    MODIFIED_ASC(displayName = "Last Modified (asc)", sortKey = "date_last_updated:asc"),
}