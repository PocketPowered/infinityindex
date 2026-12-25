package com.wongislandd.infinityindex.browse

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.wongislandd.infinityindex.infra.composables.Cover
import com.wongislandd.infinityindex.infra.composables.GhostEntityCard
import com.wongislandd.infinityindex.infra.navigation.NavHostControllerProvider
import com.wongislandd.infinityindex.infra.util.EntityType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CoverLayoutTest {
    @OptIn(ExperimentalComposeUiApi::class)
    @Test fun loadingAndLoadedCardsHaveTheSameHeightAtEachFontScale() {
        val short = Entry(EntityType.COMICS, 1, "Saga #1", null)
        val cards = listOf(short, short.copy(subtitle = "Part 1"),
            short.copy(title = "A title that wraps over several lines", subtitle = "A very long story title that wraps"))
        val heights = listOf(1f, 1.5f).map { scale ->
            val measured = IntArray(cards.size + 1)
            val scene = ImageComposeScene(600, 500, density = Density(1f, scale)) {
                NavHostControllerProvider {
                    Row {
                        GhostEntityCard(Modifier.onSizeChanged { measured[0] = it.height })
                        cards.forEachIndexed { index, card ->
                            Cover(card, Modifier.width(116.dp).onSizeChanged { measured[index + 1] = it.height })
                        }
                    }
                }
            }
            try {
                scene.render().close()
                assertTrue(measured.first() > 0)
                assertEquals(1, measured.distinct().size, "Scale $scale: ${measured.toList()}")
                measured.first()
            } finally {
                scene.close()
            }
        }
        assertTrue(heights.last() > heights.first())
    }
}
