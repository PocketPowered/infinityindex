package com.wongislandd.infinityindex.transformers

import com.wongislandd.infinityindex.infra.models.DefaultImageType
import com.wongislandd.infinityindex.infra.models.NavigationContext
import com.wongislandd.infinityindex.infra.navigation.NavigationHelper
import com.wongislandd.infinityindex.infra.transformers.DataWrapperTransformer
import com.wongislandd.infinityindex.infra.transformers.LoadableImageTransformer
import com.wongislandd.infinityindex.infra.transformers.LoadableImageTransformerInput
import com.wongislandd.infinityindex.infra.util.EntityType
import com.wongislandd.infinityindex.models.local.Creator
import com.wongislandd.infinityindex.models.network.NetworkCreator
import com.wongislandd.infinityindex.models.util.LinkType
import com.wongislandd.infinityindex.models.util.RelatedLink
import com.wongislandd.infinityindex.transformers.util.DateTransformer
import com.wongislandd.infinityindex.transformers.util.toComicVinePlainText

class CreatorTransformer(
    private val loadableImageTransformer: LoadableImageTransformer,
    private val dateTransformer: DateTransformer
) : DataWrapperTransformer<NetworkCreator, Creator>() {
    override fun itemTransformer(input: NetworkCreator): Creator? {
        val id = input.id ?: return null
        val name = input.name?.takeIf(String::isNotBlank) ?: return null
        return Creator(
            characters = input.createdCharacters.connections(EntityType.CHARACTERS),
            volumes = input.volumeCredits.connections(EntityType.SERIES, 30),
            appearances = input.issueCredits.connections(EntityType.COMICS, 30),
            id = id,
            displayName = name,
            image = loadableImageTransformer.transform(LoadableImageTransformerInput(input.image, DefaultImageType.PERSON)),
            navContext = NavigationContext(NavigationHelper.getDetailsRoute(EntityType.CREATORS, id, name)),
            relatedComicsCount = 0,
            relatedStoriesCount = 0,
            relatedCharactersCount = 0,
            relatedCreatorsCount = 0,
            relatedSeriesCount = 0,
            relatedEventsCount = 0,
            lastModified = input.dateLastUpdated?.let(dateTransformer::transform) ?: "Unknown",
            relatedLinks = input.siteDetailUrl?.let { listOf(RelatedLink(LinkType.DETAILS, it)) }.orEmpty(),
            description = input.description.toComicVinePlainText() ?: input.deck.toComicVinePlainText(),
            country = input.country?.takeIf(String::isNotBlank),
            hometown = input.hometown?.takeIf(String::isNotBlank),
            issueAppearances = input.countOfIssueAppearances
        )
    }
}
