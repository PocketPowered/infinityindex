package com.wongislandd.infinityindex.models.local

import com.wongislandd.infinityindex.models.util.RelatedLink
import com.wongislandd.infinityindex.infra.models.LoadableImage
import com.wongislandd.infinityindex.infra.models.NavigationContext
import com.wongislandd.infinityindex.infra.util.EntityModel

data class Character(
    override val id: Int,
    override val displayName: String,
    override val image: LoadableImage,
    override val navContext: NavigationContext,
    val description: String?,
    val modified: String?,
    val relatedLinks: List<RelatedLink>,
    val realName: String?,
    val publisherName: String?,
    val firstAppearance: String?,
    val issueAppearances: Int?,
    val powers: List<String>,
    val teams: List<String>,
    val friends: List<String>,
    val enemies: List<String>,
    override val relatedComicsCount: Int,
    override val relatedStoriesCount: Int,
    override val relatedCharactersCount: Int,
    override val relatedCreatorsCount: Int,
    override val relatedSeriesCount: Int,
    override val relatedEventsCount: Int,
    override val lastModified: String,
) : EntityModel
