package com.wongislandd.infinityindex.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.wongislandd.infinityindex.infra.EntityDetails
import com.wongislandd.infinityindex.infra.composables.*
import com.wongislandd.infinityindex.models.local.Event

@Composable
fun EventDetails(event: Event, modifier: Modifier = Modifier) {
    EntityDetails(event, modifier) {
        SimpleDetailsSection("Story", event.description)
        Connections("Begins in", event.debut)
        Connections("Issues in this arc", event.issues, showProgress = true)
        MarvelLinks(event.relatedLinks)
    }
}
