package com.wongislandd.infinityindex.models.local

import com.wongislandd.infinityindex.models.util.RelatedLink
import com.wongislandd.infinityindex.infra.models.LoadableImage
import com.wongislandd.infinityindex.infra.models.NavigationContext
import com.wongislandd.infinityindex.infra.util.EntityModel
import com.wongislandd.infinityindex.infra.networking.models.EntityReference

data class Creator(
    val characters: List<EntityReference>,
    val volumes: List<EntityReference>,
    val appearances: List<EntityReference>,
    override val id: Int,
    override val displayName: String,
    override val image: LoadableImage,
    override val navContext: NavigationContext,
    override val relatedComicsCount: Int,
    override val relatedStoriesCount: Int,
    override val relatedCharactersCount: Int,
    override val relatedCreatorsCount: Int,
    override val relatedSeriesCount: Int,
    override val relatedEventsCount: Int,
    override val lastModified: String,
    val relatedLinks: List<RelatedLink>,
    val description: String?,
    val country: String?,
    val hometown: String?,
    val issueAppearances: Int?
): EntityModel
