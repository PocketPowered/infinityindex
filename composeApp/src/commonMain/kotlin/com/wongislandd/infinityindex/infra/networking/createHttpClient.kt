package com.wongislandd.infinityindex.infra.networking

import com.wongislandd.infinityindex.BuildKonfig
import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.HttpRequestRetry
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.cache.HttpCache
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.serialization.kotlinx.json.json
import kotlinx.io.IOException
import kotlinx.serialization.json.Json


fun createHttpClient(engine: HttpClientEngine): HttpClient {
    return HttpClient(engine) {
        defaultRequest {
            url(BuildKonfig.COMIC_VINE_PROXY_URL)
        }
        install(HttpRequestRetry) {
            retryIf(maxRetries = 1) { _, response -> response.status.value in 502..504 }
            retryOnExceptionIf(maxRetries = 1) { _, cause -> cause is IOException }
            delayMillis { 750L }
        }
        install(HttpTimeout) {
            requestTimeoutMillis = 15000
        }
        install(HttpCache) {
            // TODO Find out how to avoid cache validation so long as the request is distinct
        }
        install(ContentNegotiation) {
            json(
                json = Json {
                    prettyPrint = true
                    ignoreUnknownKeys = true
                    isLenient = true
                    explicitNulls = false
                }
            )
        }
    }
}
