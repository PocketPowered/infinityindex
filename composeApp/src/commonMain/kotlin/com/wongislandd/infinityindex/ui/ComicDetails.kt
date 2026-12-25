package com.wongislandd.infinityindex.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.wongislandd.infinityindex.infra.EntityDetails
import com.wongislandd.infinityindex.infra.composables.*
import com.wongislandd.infinityindex.models.local.Comic

@Composable
fun ComicDetails(comic: Comic, modifier: Modifier = Modifier) {
    EntityDetails(comic, modifier) {
        if (comic.description == null) comic.storyTitle?.let { Caption(it) }
        val title = comic.storyTitle?.takeIf { it.length <= 60 }
        SimpleDetailsSection(title ?: "Synopsis", comic.description)
        Connections("Series", listOfNotNull(comic.seriesEntityReference))
        Connections("Story arcs", comic.arcs)
        SimpleDetailsSection("Key moments", comic.highlights.joinToString("\n"))
        Connections("Creators", comic.credits)
        Connections("Characters", comic.characters)
        Connections("Teams", comic.teams)
        if (comic.relatedDates.isNotEmpty()) DetailsSection("Publication") {
            comic.relatedDates.forEach { InformationSnippet(it.type.displayName, it.date) }
        }
        MarvelLinks(comic.relatedLinks)
    }
}
