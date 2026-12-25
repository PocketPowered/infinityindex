package com.wongislandd.infinityindex.browse

import com.wongislandd.infinityindex.infra.networking.createHttpClient
import com.wongislandd.infinityindex.infra.networking.models.NetworkSummary
import com.wongislandd.infinityindex.infra.networking.models.RoledNetworkSummary
import com.wongislandd.infinityindex.infra.util.EntityType
import com.wongislandd.infinityindex.infra.util.Resource
import com.wongislandd.infinityindex.transformers.connections
import com.wongislandd.infinityindex.transformers.credits
import com.wongislandd.infinityindex.transformers.seriesIssues
import com.wongislandd.infinityindex.transformers.util.toComicVinePlainText
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.*
import kotlinx.coroutines.runBlocking
import kotlinx.datetime.LocalDate
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlin.test.*

class DiscoveryTest {
    private val today = LocalDate(2026, 12, 24)
    private val issue = Hit(1, "Lost", volume = NetworkSummary(id = 9, name = "Saga"), number = "4", date = "2026-12-23")

    @Test fun splitFeedFiltersFutureInvalidAndDuplicateIssues() {
        val feed = releases(listOf(issue, issue.copy(id = 2), issue.copy(id = 3, number = "1"),
            issue.copy(id = 4, number = "5", date = "2026-12-25"), issue.copy(id = 5, number = "6", date = "unknown"),
            issue.copy(id = 6, number = "7", date = null)), today)
        assertEquals("New this week", feed.heading)
        assertEquals("Saga #4", feed.latest.single().title)
        assertEquals("Saga #1", feed.debuts.single().title)
        assertEquals("Recent releases", releases(listOf(issue.copy(date = "2026-08-15")), today).heading)
        assertEquals(1, releases(listOf(issue.copy(number = "1")), today).latest.size)
    }

    @Test fun rankingRespectsExactAliasesPrefixesAndPopularityWithinTier() {
        val hero = Hit(1443, "Spider-Man", resource = "character", aliases = "Peter Parker\nSpidey")
        val items = listOf(Hit(7, "The Spiderman", resource = "character", appearances = 2),
            Hit(9, "Spider-Man Robot", resource = "character", appearances = 11),
            Hit(10, "Spider-Man 2099", resource = "character", appearances = 547), hero,
            Hit(20, "Spider-Man", resource = "movie"))
        assertEquals(listOf(1443, 10, 9, 7), ranked(items, "Spider-Man", null).map { it.id })
        assertEquals(1443, ranked(items, "spidey", null).first().id)
    }

    @Test fun privateShelvesRoundTripAndPreserveSeparateEntityIds() {
        val book = issue.entry(EntityType.COMICS)!!
        val person = book.copy(type = EntityType.CHARACTERS)
        val state = (1..40).fold(Shelves().save(book).save(person).markRead(book)) { acc, i -> acc.visit(book.copy(id = i)) }
            .visit(book.copy(id = 20))
        assertEquals(30, state.recent.size)
        assertEquals(20, state.recent.first().id)
        assertEquals(30, state.recent.distinctBy { it.key }.size)
        assertEquals(listOf(person), state.save(book).saved)
        assertTrue(state.markRead(book).read.isEmpty())
        assertEquals(state, Json.decodeFromString<Shelves>(Json.encodeToString(state)))
    }

    @Test fun creditPreviewsPreferThumbnailsAndMatchLibraryArtByTypeAndId() {
        val credit = Json.decodeFromString<RoledNetworkSummary>(
            """{"id":7,"name":"A. Artist","role":"inks","image":{"thumb_url":"http://example.org/thumb","original_url":"https://example.org/full"}}""")
        val creator = listOf(credit).credits().single()
        assertEquals("A. Artist · inks", creator.name)
        val hero = Json.decodeFromString<NetworkSummary>(
            """{"id":7,"name":"Hero","image":{"thumb_url":" ","small_url":"https://example.org/small"}}""")
        val character = listOf(hero).connections(EntityType.CHARACTERS).single()
        assertEquals("https://example.org/small", character.imageUrl)
        val saved = Entry(EntityType.CREATORS, 7, "A. Artist", "https://example.org/saved")
        val shelves = Shelves().save(saved)
        assertEquals("https://example.org/thumb", shelves.previewFor(creator))
        assertEquals(saved.url, shelves.previewFor(creator.copy(imageUrl = null)))
        assertNull(shelves.previewFor(character.copy(imageUrl = null)))
        assertEquals(saved.url, Shelves().visit(saved).previewFor(creator.copy(imageUrl = null)))
        assertNull(shelves.previewFor(creator.copy(entityId = 8, imageUrl = null)))
        assertEquals(shelves, Json.decodeFromString<Shelves>(Json.encodeToString(shelves)))
    }

    @Test fun issueLinksNeverUseDatabaseIdsAsIssueNumbers() {
        val list = listOf(NetworkSummary(id = 105342, name = null, issueNumber = "15"))
        val link = list.connections(EntityType.COMICS).single()
        assertEquals(105342, link.entityId)
        assertEquals("#15", link.name)
        assertEquals("Origin\n\nBirth\n\nPeter & May", "<h2>Origin</h2><h3>Birth</h3><p>Peter &amp; May</p>".toComicVinePlainText())
    }

    @Test fun seriesProgressOnlyUsesUnambiguousIssueNumbers() {
        val run = listOf(NetworkSummary(id = 55, issueNumber = "2"), NetworkSummary(id = 80, issueNumber = "1"))
        assertEquals(listOf(80, 55), run.seriesIssues().map { it.entityId })
        for (extra in listOf("Annual", "2", "4")) {
            assertTrue((run + NetworkSummary(id = 12, issueNumber = extra)).seriesIssues().isEmpty())
        }
    }

    @Test fun mixedQueryIsOneRequestAndCanRecover() = runBlocking {
        var count = 0
        val engine = MockEngine { request ->
            count++
            assertEquals("Spidey", request.url.parameters["query"])
            assertNull(request.url.parameters["resources"])
            assertNull(request.url.parameters["sort"])
            if (count == 1) respond("", HttpStatusCode.TooManyRequests)
            else respond("""{"status_code":1,"number_of_total_results":2,"results":[{"id":1,"name":"Spidey","resource_type":"character"},{"id":1,"name":"Spidey","resource_type":"volume"}]}""",
                headers = headersOf(HttpHeaders.ContentType, "application/json"))
        }
        val client = createHttpClient(engine)
        try {
            val catalog = Discovery(client)
            assertIs<Resource.Error>(catalog.search("Spidey", null, 1))
            val results = assertIs<Resource.Success<Results>>(catalog.search("Spidey", null, 1)).data
            assertEquals(2, count)
            assertEquals(2, results.entries.size)
            assertFalse(results.more)
        } finally {
            client.close()
            engine.close()
        }
    }
}
