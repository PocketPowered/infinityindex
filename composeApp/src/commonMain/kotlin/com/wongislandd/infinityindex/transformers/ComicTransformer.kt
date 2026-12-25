package com.wongislandd.infinityindex.transformers

import com.wongislandd.infinityindex.infra.models.DefaultImageType
import com.wongislandd.infinityindex.infra.models.NavigationContext
import com.wongislandd.infinityindex.infra.navigation.NavigationHelper
import com.wongislandd.infinityindex.infra.networking.models.EntityReference
import com.wongislandd.infinityindex.infra.networking.models.NetworkSummary
import com.wongislandd.infinityindex.infra.transformers.DataWrapperTransformer
import com.wongislandd.infinityindex.infra.transformers.LoadableImageTransformer
import com.wongislandd.infinityindex.infra.transformers.LoadableImageTransformerInput
import com.wongislandd.infinityindex.infra.util.EntityType
import com.wongislandd.infinityindex.models.local.Comic
import com.wongislandd.infinityindex.models.network.NetworkComic
import com.wongislandd.infinityindex.models.util.DateType
import com.wongislandd.infinityindex.models.util.LinkType
import com.wongislandd.infinityindex.models.util.RelatedDate
import com.wongislandd.infinityindex.models.util.RelatedLink
import com.wongislandd.infinityindex.transformers.util.DateTransformer
import com.wongislandd.infinityindex.transformers.util.toComicVinePlainText

class ComicTransformer(
    private val loadableImageTransformer: LoadableImageTransformer,
    private val dateTransformer: DateTransformer
) : DataWrapperTransformer<NetworkComic, Comic>() {

    override fun itemTransformer(input: NetworkComic): Comic? {
        val id = input.id ?: return null
        val title = com.wongislandd.infinityindex.browse.issueTitle(input.volume?.name, input.issueNumber, input.name)
            ?: "Untitled issue"
        val creatorRoles = input.personCredits.orEmpty()
            .filter { !it.name.isNullOrBlank() }
            .groupBy({ it.role?.takeIf(String::isNotBlank) ?: "Creator" }, { it.name.orEmpty() })

        return Comic(
            characters = input.characterCredits.connections(EntityType.CHARACTERS),
            teams = input.teamCredits.connections(EntityType.STORIES),
            arcs = input.storyArcCredits.connections(EntityType.EVENTS),
            credits = input.personCredits.credits(),
            id = id,
            displayName = title,
            image = loadableImageTransformer.transform(
                LoadableImageTransformerInput(input.image, DefaultImageType.BOOK)
            ),
            navContext = NavigationContext(NavigationHelper.getDetailsRoute(EntityType.COMICS, id, title)),
            storyTitle = input.name?.takeIf { it.isNotBlank() && it != title },
            pageCount = null,
            issueNumber = input.issueNumber,
            lastModified = input.dateLastUpdated?.let(dateTransformer::transform) ?: "Unknown",
            relatedDates = listOfNotNull(
                input.coverDate?.let(dateTransformer::transform)?.let { RelatedDate(DateType.COVER_DATE, it) },
                input.storeDate?.let(dateTransformer::transform)?.let { RelatedDate(DateType.STORE_DATE, it) }
            ),
            relatedTexts = emptyList(),
            relatedPrices = emptyList(),
            relatedLinks = input.siteDetailUrl?.let { listOf(RelatedLink(LinkType.DETAILS, it)) }.orEmpty(),
            variantDescription = null,
            description = input.description.toComicVinePlainText() ?: input.deck.toComicVinePlainText(),
            upc = null,
            diamondCode = null,
            ean = null,
            issn = null,
            format = null,
            comicCreatorsByRole = creatorRoles.filterKeys { !it.contains("cover", ignoreCase = true) },
            coverCreatorsByRole = creatorRoles.filterKeys { it.contains("cover", ignoreCase = true) },
            seriesEntityReference = input.volume.toEntityReference(EntityType.SERIES),
            highlights = buildHighlights(input),
            relatedEventsCount = 0,
            relatedStoriesCount = 0,
            relatedCharactersCount = 0,
            relatedCreatorsCount = 0,
            relatedComicsCount = 0,
            relatedSeriesCount = 0
        )
    }

    private fun buildHighlights(input: NetworkComic): List<String> = buildList {
        input.firstAppearanceCharacters.names().takeIf(List<String>::isNotEmpty)
            ?.let { add("First character appearance: ${it.joinToString()}") }
        input.firstAppearanceTeams.names().takeIf(List<String>::isNotEmpty)
            ?.let { add("First team appearance: ${it.joinToString()}") }
        input.firstAppearanceLocations.names().takeIf(List<String>::isNotEmpty)
            ?.let { add("First location appearance: ${it.joinToString()}") }
        input.firstAppearanceObjects.names().takeIf(List<String>::isNotEmpty)
            ?.let { add("First object appearance: ${it.joinToString()}") }
        input.firstAppearanceConcepts.names().takeIf(List<String>::isNotEmpty)
            ?.let { add("Introduces: ${it.joinToString()}") }
        input.charactersDiedIn.names().takeIf(List<String>::isNotEmpty)
            ?.let { add("Character death: ${it.joinToString()}") }
        input.teamsDisbandedIn.names().takeIf(List<String>::isNotEmpty)
            ?.let { add("Team disbands: ${it.joinToString()}") }
        input.storyArcCredits.names().takeIf(List<String>::isNotEmpty)
            ?.let { add("Story arc: ${it.joinToString()}") }
    }
}

internal fun List<NetworkSummary>?.names(): List<String> =
    orEmpty().mapNotNull { it.name?.takeIf(String::isNotBlank) }.distinct()

private fun NetworkSummary?.toEntityReference(type: EntityType): EntityReference? {
    val value = this ?: return null
    return EntityReference(type, value.id ?: return null, value.name ?: return null)
}
