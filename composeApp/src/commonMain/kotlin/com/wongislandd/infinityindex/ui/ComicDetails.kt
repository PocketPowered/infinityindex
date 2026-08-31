package com.wongislandd.infinityindex.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.wongislandd.infinityindex.infra.EntityDetails
import com.wongislandd.infinityindex.infra.composables.RelatedCreatorsSection
import com.wongislandd.infinityindex.infra.composables.DetailsSection
import com.wongislandd.infinityindex.infra.composables.InformationSnippet
import com.wongislandd.infinityindex.infra.composables.MarvelLinks
import com.wongislandd.infinityindex.infra.composables.SimpleDetailsSection
import com.wongislandd.infinityindex.models.local.Comic

@Composable
fun ComicDetails(comic: Comic, modifier: Modifier = Modifier) {
    EntityDetails(comic, modifier = modifier) {
        SimpleDetailsSection("Description", comic.description)
        if (comic.highlights.isNotEmpty()) {
            DetailsSection("Why This Issue Matters") {
                comic.highlights.forEach { highlight ->
                    InformationSnippet("Key moment", highlight)
                }
            }
        }
        RelatedCreatorsSection(comic.comicCreatorsByRole, comic.coverCreatorsByRole)
        if (comic.characterNames.isNotEmpty() || comic.teamNames.isNotEmpty() || comic.storyArcNames.isNotEmpty()) {
            DetailsSection("Issue Connections") {
                comic.characterNames.takeIf { it.isNotEmpty() }?.let {
                    InformationSnippet("Characters", it.joinToString())
                }
                comic.teamNames.takeIf { it.isNotEmpty() }?.let {
                    InformationSnippet("Teams", it.joinToString())
                }
                comic.storyArcNames.takeIf { it.isNotEmpty() }?.let {
                    InformationSnippet("Story Arcs", it.joinToString())
                }
            }
        }
        DetailsSection("Relevant Dates") {
            comic.relatedDates.forEach { relatedDates ->
                InformationSnippet(relatedDates.type.displayName, relatedDates.date)
            }
        }
        DetailsSection("Additional Information") {
            comic.issueNumber?.let {
                InformationSnippet("Issue Number", it)
            }
            comic.relatedTexts.forEach { relatedText ->
                InformationSnippet(relatedText.type.displayName, relatedText.text)
            }
            comic.variantDescription?.let {
                InformationSnippet("Variant Description", it)
            }
            comic.pageCount?.let { pageCount ->
                InformationSnippet("Page Count", pageCount.toString())
            }
            comic.format?.let { format ->
                InformationSnippet("Format", format)
            }
            comic.upc?.let {
                InformationSnippet("UPC", it)
            }
            comic.diamondCode?.let {
                InformationSnippet("Diamond Code", it)
            }
            comic.ean?.let {
                InformationSnippet("EAN", it)
            }
            comic.issn?.let {
                InformationSnippet("ISSN", it)
            }
            comic.relatedPrices.forEach { relatedPrice ->
                InformationSnippet(relatedPrice.type.displayName, relatedPrice.price)
            }
        }
        MarvelLinks(comic.relatedLinks)
    }
}
