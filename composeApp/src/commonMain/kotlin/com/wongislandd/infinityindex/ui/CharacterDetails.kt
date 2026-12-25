package com.wongislandd.infinityindex.ui

import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.wongislandd.infinityindex.infra.EntityDetails
import com.wongislandd.infinityindex.infra.composables.*
import com.wongislandd.infinityindex.models.local.Character

@Composable
fun CharacterDetails(character: Character, modifier: Modifier = Modifier) {
    EntityDetails(character, modifier) {
        character.summary?.let { Text(it) }
        character.debut.firstOrNull()?.let { FirstAppearance(it) }
        if (character.issueAppearances != null || character.powers.isNotEmpty()) {
            DetailsSection("Profile") {
                character.issueAppearances?.let { InformationSnippet("Appearances", "$it issues") }
                if (character.powers.isNotEmpty()) InformationSnippet("Powers", character.powers.joinToString())
            }
        }
        SimpleDetailsSection("Biography", character.description?.takeUnless { it == character.summary })
        Connections("Featured in", character.appearances)
        Connections("Created by", character.originators)
        Connections("Teams", character.teams)
        Connections("Allies", character.friends)
        Connections("Enemies", character.enemies)
        MarvelLinks(character.relatedLinks)
    }
}
