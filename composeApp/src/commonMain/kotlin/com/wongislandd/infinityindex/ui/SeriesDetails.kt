package com.wongislandd.infinityindex.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.wongislandd.infinityindex.infra.EntityDetails
import com.wongislandd.infinityindex.infra.composables.DetailsSection
import com.wongislandd.infinityindex.infra.composables.InformationSnippet
import com.wongislandd.infinityindex.infra.composables.RelatedCreatorsSection
import com.wongislandd.infinityindex.infra.composables.SimpleDetailsSection
import com.wongislandd.infinityindex.models.local.Series

@Composable
fun SeriesDetails(series: Series, modifier: Modifier = Modifier) {
    EntityDetails(series, modifier = modifier) {
        SimpleDetailsSection("Description", series.description)
        DetailsSection("Additional Information") {
            series.publisherName?.let { InformationSnippet("Publisher", it) }
            series.issueCount?.let { InformationSnippet("Issues", it.toString()) }
            series.rating?.also { rating ->
                InformationSnippet("Rating", rating)
            }
            series.startYear?.let { InformationSnippet("Started", it.toString()) }
            series.firstIssueName?.let { InformationSnippet("First Issue", it) }
            series.lastIssueName?.let { InformationSnippet("Latest Issue", it) }
            series.type?.also { type ->
                InformationSnippet("Type", type)
            }
        }
        RelatedCreatorsSection(series.creatorsByRole, emptyMap())
    }
}
