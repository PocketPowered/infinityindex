package com.wongislandd.infinityindex

import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.URLBuilder
import io.ktor.server.application.Application
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import io.ktor.server.response.header
import io.ktor.server.response.respondText
import io.ktor.server.routing.get
import io.ktor.server.routing.routing
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.time.Duration

private const val comicVineBaseUrl = "https://comicvine.gamespot.com/api/"
private const val defaultWebOrigin = "https://pocketpowered.github.io"

fun main() {
    val apiKey = requireNotNull(System.getenv("COMIC_VINE_API_KEY")?.takeIf(String::isNotBlank)) {
        "Set COMIC_VINE_API_KEY on the catalog server."
    }
    val webOrigin = System.getenv("COMIC_VINE_WEB_ORIGIN") ?: defaultWebOrigin
    val port = System.getenv("PORT")?.toInt() ?: SERVER_PORT
    val client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build()
    val proxy = ComicVineProxy(fetch = { request -> fetchComicVine(client, apiKey, request) })

    embeddedServer(Netty, port = port, host = "0.0.0.0") { module(proxy, webOrigin) }.start(wait = true)
}

internal fun Application.module(proxy: ComicVineProxy, webOrigin: String) {
    routing {
        get("/") { call.respondText("Ktor: ${Greeting().greet()}") }
        get("/api/{resource}/{id?}") {
            if (call.request.headers[HttpHeaders.Origin] == webOrigin) {
                call.response.header(HttpHeaders.AccessControlAllowOrigin, webOrigin)
            }
            call.response.header(HttpHeaders.Vary, HttpHeaders.Origin)

            val request = comicVineRequest(
                call.parameters["resource"].orEmpty(),
                call.parameters["id"],
                call.request.queryParameters,
            )
            if (request == null) {
                call.respondText("Invalid comic catalog request.", status = HttpStatusCode.BadRequest)
                return@get
            }
            val response = proxy.request(request)
            call.respondText(response.body, response.contentType, response.status)
        }
    }
}

private suspend fun fetchComicVine(client: HttpClient, key: String, request: ComicVineRequest): ComicVineResponse {
    val url = URLBuilder(comicVineBaseUrl + request.path).apply {
        parameters.append("api_key", key)
        parameters.append("format", "json")
        request.parameters.forEach { (name, value) -> parameters.append(name, value) }
    }.buildString()
    val upstream = HttpRequest.newBuilder(URI.create(url))
        .header("User-Agent", "InfinityIndex/2.3 (https://github.com/PocketPowered/infinityindex)")
        .header("Accept", "application/json")
        .timeout(Duration.ofSeconds(10))
        .GET()
        .build()
    return withContext(Dispatchers.IO) {
        try {
            val response = client.send(upstream, HttpResponse.BodyHandlers.ofString())
            if (response.statusCode() == 429) {
                ComicVineResponse(HttpStatusCode.TooManyRequests, "Comic catalog rate limit reached.")
            } else {
                ComicVineResponse(HttpStatusCode.fromValue(response.statusCode()), response.body())
            }
        } catch (_: IOException) {
            ComicVineResponse(HttpStatusCode.BadGateway, "Comic catalog is unavailable.")
        }
    }
}
