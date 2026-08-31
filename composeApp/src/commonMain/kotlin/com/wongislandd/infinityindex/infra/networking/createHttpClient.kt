package com.wongislandd.infinityindex.infra.networking

import com.wongislandd.infinityindex.BuildKonfig
import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.cache.HttpCache
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.http.HttpHeaders
import io.ktor.client.request.header
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json


private const val BASE_URL = "https://comicvine.gamespot.com/api/"
private const val API_KEY_QUERY_PARAM = "api_key"
private const val FORMAT_QUERY_PARAM = "format"
private const val USER_AGENT = "InfinityIndex/2.3 (comic catalog; github.com/PocketPowered/infinityindex)"

fun createHttpClient(engine: HttpClientEngine): HttpClient {
    return HttpClient(engine) {
        defaultRequest {
            url(BASE_URL)
            url.parameters.append(API_KEY_QUERY_PARAM, BuildKonfig.COMIC_VINE_API_KEY)
            url.parameters.append(FORMAT_QUERY_PARAM, "json")
            header(HttpHeaders.UserAgent, USER_AGENT)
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
