package com.wongislandd.infinityindex.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.wongislandd.infinityindex.infra.EntityDetails
import com.wongislandd.infinityindex.infra.composables.MarvelLinks
import com.wongislandd.infinityindex.infra.composables.DetailsSection
import com.wongislandd.infinityindex.infra.composables.InformationSnippet
import com.wongislandd.infinityindex.infra.composables.SimpleDetailsSection
import com.wongislandd.infinityindex.models.local.Character

@Composable
fun CharacterDetails(character: Character, modifier: Modifier = Modifier) {
    EntityDetails(character, modifier = modifier) {
        SimpleDetailsSection("Description", character.description)
        DetailsSection("Character Profile") {
            character.realName?.let { InformationSnippet("Real Name", it) }
            character.publisherName?.let { InformationSnippet("Publisher", it) }
            character.firstAppearance?.let { InformationSnippet("First Appearance", it) }
            character.issueAppearances?.let { InformationSnippet("Issue Appearances", it.toString()) }
            character.powers.takeIf { it.isNotEmpty() }?.let { InformationSnippet("Powers", it.joinToString()) }
            character.teams.takeIf { it.isNotEmpty() }?.let { InformationSnippet("Teams", it.joinToString()) }
            character.friends.takeIf { it.isNotEmpty() }?.let { InformationSnippet("Allies", it.joinToString()) }
            character.enemies.takeIf { it.isNotEmpty() }?.let { InformationSnippet("Enemies", it.joinToString()) }
        }
        MarvelLinks(character.relatedLinks)
    }
}
