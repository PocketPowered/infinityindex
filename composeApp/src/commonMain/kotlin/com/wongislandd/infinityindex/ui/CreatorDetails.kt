package com.wongislandd.infinityindex.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.wongislandd.infinityindex.infra.EntityDetails
import com.wongislandd.infinityindex.infra.composables.*
import com.wongislandd.infinityindex.models.local.Creator

@Composable
fun CreatorDetails(creator: Creator, modifier: Modifier = Modifier) {
    EntityDetails(creator, modifier) {
        creator.hometown?.let { InformationSnippet("Hometown", it) }
        SimpleDetailsSection("Biography", creator.description)
        Connections("Characters created", creator.characters)
        Connections("Series", creator.volumes)
        Connections("Issue credits", creator.appearances)
        MarvelLinks(creator.relatedLinks)
    }
}
