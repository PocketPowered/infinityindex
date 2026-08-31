package com.wongislandd.infinityindex.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.wongislandd.infinityindex.infra.EntityDetails
import com.wongislandd.infinityindex.infra.composables.InformationSnippet
import com.wongislandd.infinityindex.models.local.Event
import com.wongislandd.infinityindex.infra.composables.DetailsSection
import com.wongislandd.infinityindex.infra.composables.SimpleDetailsSection
import com.wongislandd.infinityindex.infra.composables.MarvelLinks

@Composable
fun EventDetails(event: Event, modifier: Modifier = Modifier) {
    EntityDetails(event, modifier = modifier) {
        SimpleDetailsSection("Description", event.description)
        DetailsSection("Story Arc Profile") {
            event.publisherName?.let { InformationSnippet("Publisher", it) }
            event.issueCount?.let { InformationSnippet("Issues", it.toString()) }
            event.firstAppearance?.let { InformationSnippet("Begins In", it) }
        }
        if (event.readingPath.isNotEmpty()) {
            DetailsSection("Reading Path") {
                event.readingPath.forEachIndexed { index, issue ->
                    InformationSnippet("${index + 1}", issue)
                }
            }
        }
        MarvelLinks(event.relatedLinks)
    }
}
