package com.wongislandd.infinityindex.transformers

import com.wongislandd.infinityindex.infra.models.DefaultImageType
import com.wongislandd.infinityindex.infra.models.NavigationContext
import com.wongislandd.infinityindex.infra.navigation.NavigationHelper
import com.wongislandd.infinityindex.infra.transformers.DataWrapperTransformer
import com.wongislandd.infinityindex.infra.transformers.LoadableImageTransformer
import com.wongislandd.infinityindex.infra.transformers.LoadableImageTransformerInput
import com.wongislandd.infinityindex.infra.util.EntityType
import com.wongislandd.infinityindex.models.local.Series
import com.wongislandd.infinityindex.models.network.NetworkSeries
import com.wongislandd.infinityindex.transformers.util.DateTransformer
import com.wongislandd.infinityindex.transformers.util.toComicVinePlainText

class SeriesTransformer(
    private val loadableImageTransformer: LoadableImageTransformer,
    private val dateTransformer: DateTransformer
) : DataWrapperTransformer<NetworkSeries, Series>() {
    override fun itemTransformer(input: NetworkSeries): Series? {
        val id = input.id ?: return null
        val name = input.name?.takeIf(String::isNotBlank) ?: return null
        val creators = input.personCredits.orEmpty()
            .filter { !it.name.isNullOrBlank() }
            .groupBy({ it.role?.takeIf(String::isNotBlank) ?: "Creator" }, { it.name.orEmpty() })
        return Series(
            issues = input.issues.seriesIssues().takeIf { it.size == input.countOfIssues }.orEmpty(),
            bookends = listOfNotNull(input.firstIssue, input.lastIssue).connections(EntityType.COMICS),
            credits = input.personCredits.credits(),
            id = id,
            displayName = name,
            image = loadableImageTransformer.transform(LoadableImageTransformerInput(input.image, DefaultImageType.BOOK)),
            navContext = NavigationContext(NavigationHelper.getDetailsRoute(EntityType.SERIES, id, name)),
            lastModified = input.dateLastUpdated?.let(dateTransformer::transform) ?: "Unknown",
            type = null,
            description = input.description.toComicVinePlainText() ?: input.deck.toComicVinePlainText(),
            rating = null,
            startYear = input.startYear?.toIntOrNull(),
            endYear = null,
            creatorsByRole = creators,
            publisherName = input.publisher?.name,
            issueCount = input.countOfIssues,
            firstIssueName = input.firstIssue?.name,
            lastIssueName = input.lastIssue?.name,
            relatedComicsCount = input.countOfIssues ?: 0,
            relatedStoriesCount = 0,
            relatedCharactersCount = 0,
            relatedCreatorsCount = 0,
            relatedSeriesCount = 0,
            relatedEventsCount = 0
        )
    }
}
