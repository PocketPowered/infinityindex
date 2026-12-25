package com.wongislandd.infinityindex.transformers

import com.wongislandd.infinityindex.transformers.util.DateTransformer
import com.wongislandd.infinityindex.transformers.util.RoledCreatorOutput
import com.wongislandd.infinityindex.transformers.util.RoledCreatorTransformer
import com.wongislandd.infinityindex.infra.models.DefaultImageType
import com.wongislandd.infinityindex.infra.models.NavigationContext
import com.wongislandd.infinityindex.infra.navigation.NavigationHelper
import com.wongislandd.infinityindex.infra.networking.models.getAvailableItems
import com.wongislandd.infinityindex.infra.transformers.DataWrapperTransformer
import com.wongislandd.infinityindex.infra.transformers.LoadableImageTransformer
import com.wongislandd.infinityindex.infra.transformers.LoadableImageTransformerInput
import com.wongislandd.infinityindex.infra.util.EntityType
import com.wongislandd.infinityindex.transformers.util.toComicVinePlainText
import com.wongislandd.infinityindex.models.local.Story
import com.wongislandd.infinityindex.models.network.NetworkStory

class StoryTransformer(
    private val loadableImageTransformer: LoadableImageTransformer,
    private val dateTransformer: DateTransformer,
    private val roledCreatorTransformer: RoledCreatorTransformer
) : DataWrapperTransformer<NetworkStory, Story>() {
    override fun itemTransformer(input: NetworkStory): Story? {
        val id = input.id ?: return null
        val name = input.name?.takeIf(String::isNotBlank) ?: return null
        return Story(
            members = input.characters.connections(EntityType.CHARACTERS),
            id = id, displayName = name,
            image = loadableImageTransformer.transform(LoadableImageTransformerInput(input.image, DefaultImageType.PERSON)),
            navContext = NavigationContext(NavigationHelper.getDetailsRoute(EntityType.STORIES, id, name)),
            type = "Team",
            description = input.description.toComicVinePlainText() ?: input.deck.toComicVinePlainText(),
            relatedEventsCount = 0, relatedStoriesCount = 0, relatedCharactersCount = 0,
            relatedCreatorsCount = 0, relatedSeriesCount = 0, relatedComicsCount = 0,
            lastModified = input.modified?.let(dateTransformer::transform) ?: "Unknown",
            creatorsByRole = emptyMap()
        )
    }
}
