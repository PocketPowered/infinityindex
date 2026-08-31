package com.wongislandd.infinityindex.transformers

import com.wongislandd.infinityindex.infra.models.DefaultImageType
import com.wongislandd.infinityindex.infra.models.NavigationContext
import com.wongislandd.infinityindex.infra.navigation.NavigationHelper
import com.wongislandd.infinityindex.infra.transformers.DataWrapperTransformer
import com.wongislandd.infinityindex.infra.transformers.LoadableImageTransformer
import com.wongislandd.infinityindex.infra.transformers.LoadableImageTransformerInput
import com.wongislandd.infinityindex.infra.util.EntityType
import com.wongislandd.infinityindex.models.local.Character
import com.wongislandd.infinityindex.models.network.NetworkCharacter
import com.wongislandd.infinityindex.models.util.LinkType
import com.wongislandd.infinityindex.models.util.RelatedLink
import com.wongislandd.infinityindex.transformers.util.DateTransformer
import com.wongislandd.infinityindex.transformers.util.toComicVinePlainText

class CharacterTransformer(
    private val loadableImageTransformer: LoadableImageTransformer,
    private val dateTransformer: DateTransformer
) : DataWrapperTransformer<NetworkCharacter, Character>() {
    override fun itemTransformer(input: NetworkCharacter): Character? {
        val id = input.id ?: return null
        val name = input.name?.takeIf(String::isNotBlank) ?: return null
        return Character(
            id = id,
            displayName = name,
            image = loadableImageTransformer.transform(LoadableImageTransformerInput(input.image, DefaultImageType.PERSON)),
            navContext = NavigationContext(NavigationHelper.getDetailsRoute(EntityType.CHARACTERS, id, name)),
            description = input.description.toComicVinePlainText() ?: input.deck.toComicVinePlainText(),
            modified = input.dateLastUpdated,
            relatedLinks = input.siteDetailUrl?.let { listOf(RelatedLink(LinkType.DETAILS, it)) }.orEmpty(),
            realName = input.realName?.takeIf(String::isNotBlank),
            publisherName = input.publisher?.name,
            firstAppearance = input.firstAppearedInIssue?.name,
            issueAppearances = input.countOfIssueAppearances,
            powers = input.powers.names(),
            teams = input.teams.names(),
            friends = input.characterFriends.names(),
            enemies = input.characterEnemies.names(),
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
