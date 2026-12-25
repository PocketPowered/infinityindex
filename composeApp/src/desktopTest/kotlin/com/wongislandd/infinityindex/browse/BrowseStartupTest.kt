package com.wongislandd.infinityindex.browse

import com.wongislandd.infinityindex.infra.PagingBackChannelEvent.PagingResponseReceived
import com.wongislandd.infinityindex.infra.networking.createHttpClient
import com.wongislandd.infinityindex.infra.util.EntityType
import com.wongislandd.infinityindex.infra.util.NetworkError
import com.wongislandd.infinityindex.infra.util.Resource
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.get
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.runBlocking
import kotlinx.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class BrowseStartupTest {
    @Test
    fun failedSectionsCanRecoverWithoutRecreatingTheScreen() {
        val slice = BrowseScreenStateSlice()
        val state = slice.screenState
        val sections = listOf(EntityType.CHARACTERS, EntityType.CREATORS, EntityType.EVENTS,
            EntityType.SERIES, EntityType.COMICS)
        fun failAll() = sections.forEach {
            slice.handleBackChannelEvent(PagingResponseReceived(Resource.Error(NetworkError.UNKNOWN), it))
        }
        failAll()
        assertEquals(NetworkError.COULD_NOT_CONTACT_DATA_SOURCE.displayMessage, state.value.errorData)
        slice.resetForRetry()
        assertTrue(state.value.isBrowseScreenLoading)
        assertNull(state.value.errorData)
        slice.handleBackChannelEvent(PagingResponseReceived(Resource.Error(NetworkError.NO_INTERNET), EntityType.SERIES))
        assertTrue(state.value.isBrowseScreenLoading)
        slice.handleBackChannelEvent(PagingResponseReceived(Resource.Success(Unit), EntityType.COMICS))
        assertFalse(state.value.isBrowseScreenLoading)
        assertNull(state.value.errorData)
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
