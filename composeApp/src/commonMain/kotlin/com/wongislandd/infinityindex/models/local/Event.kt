package com.wongislandd.infinityindex.models.local

import com.wongislandd.infinityindex.infra.models.LoadableImage
import com.wongislandd.infinityindex.infra.models.NavigationContext
import com.wongislandd.infinityindex.infra.util.EntityModel
import com.wongislandd.infinityindex.infra.networking.models.EntityReference
import com.wongislandd.infinityindex.models.util.RelatedLink

data class Event(
    val issues: List<EntityReference>,
    val debut: List<EntityReference>,
    override val id: Int,
    override val displayName: String,
    override val image: LoadableImage,
    override val navContext: NavigationContext,
    val description: String?,
    val start: String?,
    val end: String?,
    val publisherName: String?,
    val issueCount: Int?,
    val relatedLinks: List<RelatedLink>,
    override val relatedComicsCount: Int,
    override val relatedStoriesCount: Int,
    override val relatedCharactersCount: Int,
    override val relatedCreatorsCount: Int,
    override val relatedSeriesCount: Int,
    override val relatedEventsCount: Int,
    override val lastModified: String
): EntityModel
