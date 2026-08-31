package com.wongislandd.infinityindex.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.wongislandd.infinityindex.infra.EntityDetails
import com.wongislandd.infinityindex.infra.composables.MarvelLinks
import com.wongislandd.infinityindex.infra.composables.DetailsSection
import com.wongislandd.infinityindex.infra.composables.InformationSnippet
import com.wongislandd.infinityindex.infra.composables.SimpleDetailsSection
import com.wongislandd.infinityindex.models.local.Creator

@Composable
fun CreatorDetails(creator: Creator, modifier: Modifier = Modifier) {
    EntityDetails(creator, modifier = modifier) {
        SimpleDetailsSection("Biography", creator.description)
        DetailsSection("Creator Profile") {
            creator.country?.let { InformationSnippet("Country", it) }
            creator.hometown?.let { InformationSnippet("Hometown", it) }
            creator.issueAppearances?.let { InformationSnippet("Issue Credits", it.toString()) }
            creator.createdCharacters.takeIf { it.isNotEmpty() }
                ?.let { InformationSnippet("Characters Created", it.joinToString()) }
        }
        MarvelLinks(creator.relatedLinks)
    }
}
