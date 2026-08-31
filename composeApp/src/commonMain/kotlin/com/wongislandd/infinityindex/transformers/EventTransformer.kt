package com.wongislandd.infinityindex.transformers

import com.wongislandd.infinityindex.infra.models.DefaultImageType
import com.wongislandd.infinityindex.infra.models.NavigationContext
import com.wongislandd.infinityindex.infra.navigation.NavigationHelper
import com.wongislandd.infinityindex.infra.transformers.DataWrapperTransformer
import com.wongislandd.infinityindex.infra.transformers.LoadableImageTransformer
import com.wongislandd.infinityindex.infra.transformers.LoadableImageTransformerInput
import com.wongislandd.infinityindex.infra.util.EntityType
import com.wongislandd.infinityindex.models.local.Event
import com.wongislandd.infinityindex.models.network.NetworkEvent
import com.wongislandd.infinityindex.models.util.LinkType
import com.wongislandd.infinityindex.models.util.RelatedLink
import com.wongislandd.infinityindex.transformers.util.DateTransformer
import com.wongislandd.infinityindex.transformers.util.toComicVinePlainText

class EventTransformer(
    private val loadableImageTransformer: LoadableImageTransformer,
    private val dateTransformer: DateTransformer
) : DataWrapperTransformer<NetworkEvent, Event>() {
    override fun itemTransformer(input: NetworkEvent): Event? {
        val id = input.id ?: return null
        val name = input.name?.takeIf(String::isNotBlank) ?: return null
        return Event(
            id = id,
            displayName = name,
            image = loadableImageTransformer.transform(LoadableImageTransformerInput(input.image, DefaultImageType.PLACE)),
            navContext = NavigationContext(NavigationHelper.getDetailsRoute(EntityType.EVENTS, id, name)),
            description = input.description.toComicVinePlainText() ?: input.deck.toComicVinePlainText(),
            start = null,
            end = null,
            publisherName = input.publisher?.name,
            issueCount = input.countOfIssueAppearances ?: input.issues?.size,
            firstAppearance = input.firstAppearedInIssue?.name,
            readingPath = input.issues.orEmpty().mapNotNull { issue ->
                issue.name?.takeIf(String::isNotBlank) ?: issue.id?.let { "Issue $it" }
            },
            relatedLinks = input.siteDetailUrl?.let { listOf(RelatedLink(LinkType.DETAILS, it)) }.orEmpty(),
            relatedComicsCount = 0,
            relatedStoriesCount = 0,
            relatedCharactersCount = 0,
            relatedCreatorsCount = 0,
            relatedSeriesCount = 0,
            relatedEventsCount = 0,
            lastModified = input.dateLastUpdated?.let(dateTransformer::transform) ?: "Unknown"
        )
    }
}
