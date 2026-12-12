package com.wongislandd.infinityindex

import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.server.testing.testApplication
import java.time.Instant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ComicVineProxyTest {
    @Test
    fun proxiesSearchPageAndCachesNormalizedRequests() = testApplication {
        val requests = mutableListOf<ComicVineRequest>()
        val proxy = ComicVineProxy(fetch = {
            requests.add(it)
            ComicVineResponse(HttpStatusCode.OK, """{"status_code":1,"results":[]}""")
        })
        application { module(proxy, pageOrigin) }

        val first = client.get("/api/search?query=Spider-Man&resources=character&page=2&limit=10") {
            header(HttpHeaders.Origin, pageOrigin)
        }
        val second = client.get("/api/search?page=2&limit=10&resources=character&query=Spider-Man")
        assertEquals(HttpStatusCode.OK, first.status)
        assertEquals(pageOrigin, first.headers[HttpHeaders.AccessControlAllowOrigin])
        assertNull(second.headers[HttpHeaders.AccessControlAllowOrigin])
        assertEquals(first.bodyAsText(), second.bodyAsText())
        assertEquals(1, requests.size)
        assertEquals("search/", requests.single().path)
        assertEquals("2", requests.single().parameters.toMap()["page"])
    }

    @Test
    fun rejectsRequestsOutsideTheAppCatalogContract() = testApplication {
        val proxy = ComicVineProxy(fetch = { error("Invalid requests must stay local") })
        application { module(proxy, pageOrigin) }

        for (path in listOf(
            "/api/publishers",
            "/api/issue/4005-10",
            "/api/issues?api_key=another-key",
            "/api/issues?limit=1&limit=2",
            "/api/search?resources=character",
            "/api/search?query=Spider-Man&offset=10",
        )) {
            assertEquals(HttpStatusCode.BadRequest, client.get(path).status, path)
        }
    }

    @Test
    fun protectsTheUpstreamKeyAndHonorsTheRequestBudget() = testApplication {
        var time = Instant.parse("2026-12-10T00:00:00Z")
        val proxy = ComicVineProxy(
            fetch = { ComicVineResponse(HttpStatusCode.OK, """{"status_code":100,"error":"upstream detail"}""") },
            now = { time },
            hourlyLimit = 1,
        )
        application { module(proxy, pageOrigin) }

        val failure = client.get("/api/issues?limit=1")
        assertEquals(HttpStatusCode.BadGateway, failure.status)
        assertEquals("Comic catalog is unavailable.", failure.bodyAsText())
        assertEquals(HttpStatusCode.TooManyRequests, client.get("/api/issues?limit=2").status)
        time = time.plusSeconds(3600)
        assertEquals(HttpStatusCode.BadGateway, client.get("/api/issues?limit=2").status)
    }

    private companion object {
        const val pageOrigin = "https://pocketpowered.github.io"
    }
}
