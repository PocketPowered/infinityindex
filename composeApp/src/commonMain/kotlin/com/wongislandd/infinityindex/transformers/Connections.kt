package com.wongislandd.infinityindex.transformers

import com.wongislandd.infinityindex.infra.networking.models.EntityReference
import com.wongislandd.infinityindex.infra.networking.models.NetworkImage
import com.wongislandd.infinityindex.infra.networking.models.NetworkSummary
import com.wongislandd.infinityindex.infra.networking.models.RoledNetworkSummary
import com.wongislandd.infinityindex.infra.util.EntityType

internal fun NetworkImage.previewUrl(): String? =
    sequenceOf(thumbUrl, smallUrl, iconUrl, tinyUrl, mediumUrl, screenUrl, superUrl, screenLargeUrl, originalUrl)
        .filterNotNull().map { it.trim().replaceFirst("http://", "https://") }
        .firstOrNull { it.startsWith("https://") }

internal fun List<NetworkSummary>?.connections(type: EntityType, limit: Int = Int.MAX_VALUE) =
    orEmpty().asSequence().mapNotNull { item ->
        val id = item.id?.takeIf { it > 0 } ?: return@mapNotNull null
        val name = item.name?.takeIf(String::isNotBlank)
        val label = if (type == EntityType.COMICS) {
            val number = item.issueNumber?.takeIf(String::isNotBlank)?.let { "#$it" }
            // Many issue credits have no title. The public Comic Vine slug is more useful than an internal ID.
            val slug = item.siteDetailUrl?.trimEnd('/')?.substringBeforeLast('/')?.substringAfterLast('/')
                ?.replace('-', ' ')?.trim()?.takeIf { it.isNotEmpty() && it != "issue" }
                ?.replaceFirstChar { it.uppercaseChar() }
            listOfNotNull(number, name ?: slug).joinToString(" · ").ifBlank { "View issue" }
        } else name ?: return@mapNotNull null
        EntityReference(type, id, label, item.image?.previewUrl())
    }.distinctBy { it.entityId }.take(limit).toList()

internal fun List<RoledNetworkSummary>?.credits() = orEmpty().mapNotNull {
    val id = it.id ?: return@mapNotNull null
    val name = it.name ?: return@mapNotNull null
    EntityReference(EntityType.CREATORS, id, listOfNotNull(name, it.role).joinToString(" · "), it.image?.previewUrl())
}.distinctBy { it.entityId }

// Offer a continuation only for unambiguous numeric runs. Specials and legacy renumberings
// still have the full catalog shelf without an inferred reading order.
internal fun List<NetworkSummary>?.seriesIssues(): List<EntityReference> {
    if (isNullOrEmpty()) return emptyList()
    val numbered = map { (it.issueNumber?.toIntOrNull() ?: return emptyList()) to it }
        .sortedBy { it.first }
    if (numbered.zipWithNext().any { (left, right) -> right.first - left.first != 1 }) return emptyList()
    return numbered.map { it.second }.connections(EntityType.COMICS).takeIf { it.size == size }.orEmpty()
}
