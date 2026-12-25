package com.wongislandd.infinityindex.browse

import com.wongislandd.infinityindex.infra.networking.createHttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.get
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.runBlocking
import kotlinx.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import com.wongislandd.infinityindex.infra.util.Resource

class BrowseStartupTest {
    @Test
    fun releasesCanRecoverAfterAnOfflineStart() = runBlocking {
        var online = false
        val engine = MockEngine {
            if (!online) throw IOException("Offline")
            respond("""{"status_code":1,"results":[{"id":1,"issue_number":"1","store_date":"2026-12-23","volume":{"id":1,"name":"Saga"}}]}""",
                headers = io.ktor.http.headersOf("Content-Type", "application/json"))
        }
        val client = createHttpClient(engine)
        try {
            val catalog = Discovery(client)
            val date = kotlinx.datetime.LocalDate(2026, 12, 24)
            assertIs<Resource.Error>(catalog.latest(date))
            online = true
            val response = assertIs<Resource.Success<Releases>>(catalog.latest(date))
            assertEquals("Saga #1", response.data.latest.single().title)
        } finally {
            client.close()
            engine.close()
        }
    }

    @Test
    fun transientFailuresGetOneRetryAndRateLimitsAreRespected() = runBlocking {
        for (first in listOf(null, HttpStatusCode.ServiceUnavailable, HttpStatusCode.TooManyRequests)) {
            var attempts = 0
            val engine = MockEngine {
                attempts++
                if (attempts == 1 && first == null) throw IOException("Offline")
                respond("catalog", first ?: HttpStatusCode.OK)
            }
            val client = createHttpClient(engine)
            try {
                val response = client.get("issues")
                assertEquals(first ?: HttpStatusCode.OK, response.status)
                assertEquals(if (first == HttpStatusCode.TooManyRequests) 1 else 2, attempts)
            } finally {
                client.close()
                engine.close()
            }
        }
    }
}
