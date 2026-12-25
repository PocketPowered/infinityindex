package com.wongislandd.infinityindex.ui

import androidx.compose.runtime.*
import androidx.compose.material.LinearProgressIndicator
import androidx.compose.foundation.layout.fillMaxWidth
import com.wongislandd.infinityindex.browse.Library
import org.koin.compose.koinInject
import androidx.compose.ui.Modifier
import com.wongislandd.infinityindex.infra.EntityDetails
import com.wongislandd.infinityindex.infra.composables.*
import com.wongislandd.infinityindex.models.local.Series

@Composable
fun SeriesDetails(series: Series, modifier: Modifier = Modifier) {
    EntityDetails(series, modifier) {
        if (series.issues.isNotEmpty()) {
            SeriesProgress(series)
        } else {
            Connections(if (series.bookends.size > 1) "First and latest issues" else "Issue", series.bookends)
        }
        SimpleDetailsSection("About the series", series.description)
        Connections("Creators", series.credits)
    }
}

@Composable
private fun SeriesProgress(series: Series) {
    val library = koinInject<Library>()
    val shelves by library.shelves.collectAsState()
    val read = remember(shelves.read) { shelves.read.map { it.id }.toSet() }
    val remaining = series.issues.filterNot { it.entityId in read }
    val total = series.issues.size
    val done = total - remaining.size
    if (done > 0) {
        Caption("$done of $total issues read")
        LinearProgressIndicator(done.toFloat() / total, Modifier.fillMaxWidth())
    }
    Connections(if (done == 0) "Start here" else "Next unread issue", remaining.take(1))
}
