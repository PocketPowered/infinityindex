package com.wongislandd.infinityindex.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.wongislandd.infinityindex.infra.EntityDetails
import com.wongislandd.infinityindex.infra.composables.*
import com.wongislandd.infinityindex.models.local.Series

@Composable
fun SeriesDetails(series: Series, modifier: Modifier = Modifier) {
    EntityDetails(series, modifier) {
        Connections(if (series.bookends.size > 1) "First and latest issues" else "Issue", series.bookends)
        SimpleDetailsSection("About the series", series.description)
        Connections("Creators", series.credits)
    }
}
