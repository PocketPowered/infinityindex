package com.wongislandd.infinityindex.sortoptions

import com.wongislandd.infinityindex.infra.util.SortOption

enum class CreatorsSortOption(
    override val displayName: String,
    override val sortKey: String?,
    override val isDefault: Boolean = false
) : SortOption {
    DEFAULT("Recently Updated", "date_last_updated:desc", isDefault = true),
    NAME_ASC("Name (A-Z)", "name:asc"),
    NAME_DESC("Name (Z-A)", "name:desc"),
    MODIFIED_ASC("Least Recently Updated", "date_last_updated:asc"),
}
