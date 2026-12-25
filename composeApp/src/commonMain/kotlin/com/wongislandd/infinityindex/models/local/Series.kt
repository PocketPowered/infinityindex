package com.wongislandd.infinityindex.models.local

import com.wongislandd.infinityindex.infra.models.LoadableImage
import com.wongislandd.infinityindex.infra.models.NavigationContext
import com.wongislandd.infinityindex.infra.util.EntityModel
import com.wongislandd.infinityindex.infra.networking.models.EntityReference

data class Series(
    val issues: List<EntityReference>,
    val bookends: List<EntityReference>,
    val credits: List<EntityReference>,
    override val id: Int,
    override val displayName: String,
    override val image: LoadableImage,
    override val navContext: NavigationContext,
    override val lastModified: String,
    val type: String?,
    val description: String?,
    val rating: String?,
    val startYear: Int?,
    val endYear: Int?,
    val creatorsByRole: Map<String, List<String>>,
    val publisherName: String?,
    val issueCount: Int?,
    val firstIssueName: String?,
    val lastIssueName: String?,
    override val relatedComicsCount: Int,
    override val relatedStoriesCount: Int,
    override val relatedCharactersCount: Int,
    override val relatedCreatorsCount: Int,
    override val relatedSeriesCount: Int,
    override val relatedEventsCount: Int
) : EntityModel
