package com.wongislandd.infinityindex.models.local

import com.wongislandd.infinityindex.models.util.RelatedLink
import com.wongislandd.infinityindex.infra.models.LoadableImage
import com.wongislandd.infinityindex.infra.models.NavigationContext
import com.wongislandd.infinityindex.infra.util.EntityModel
import com.wongislandd.infinityindex.infra.networking.models.EntityReference

data class Character(
    val debut: List<EntityReference>,
    val appearances: List<EntityReference>,
    val originators: List<EntityReference>,
    val teams: List<EntityReference>,
    val friends: List<EntityReference>,
    val enemies: List<EntityReference>,
    override val id: Int,
    override val displayName: String,
    override val image: LoadableImage,
    override val navContext: NavigationContext,
    val description: String?,
    val modified: String?,
    val relatedLinks: List<RelatedLink>,
    val realName: String?,
    val publisherName: String?,
    val summary: String?,
    val issueAppearances: Int?,
    val powers: List<String>,
    override val relatedComicsCount: Int,
    override val relatedStoriesCount: Int,
    override val relatedCharactersCount: Int,
    override val relatedCreatorsCount: Int,
    override val relatedSeriesCount: Int,
    override val relatedEventsCount: Int,
    override val lastModified: String,
) : EntityModel
