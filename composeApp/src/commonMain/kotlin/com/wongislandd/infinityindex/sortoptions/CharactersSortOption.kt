package com.wongislandd.infinityindex.sortoptions

import com.wongislandd.infinityindex.infra.util.SortOption

enum class CharactersSortOption(
    override val displayName: String,
    override val sortKey: String?,
    override val isDefault: Boolean = false
) : SortOption {
    DEFAULT(displayName = "Recently Updated", sortKey = "date_last_updated:desc", isDefault = true),
    NAME_DESC(displayName = "Name (Z-A)", sortKey = "name:desc"),
    NAME_ASC(displayName = "Name (A-Z)", sortKey = "name:asc"),
    MODIFIED_ASC(displayName = "Least Recently Updated", sortKey = "date_last_updated:asc"),
}
