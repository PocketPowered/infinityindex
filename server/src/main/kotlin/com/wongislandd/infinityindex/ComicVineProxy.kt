package com.wongislandd.infinityindex

import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.Parameters
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.time.Duration
import java.time.Instant

internal data class ComicVineRequest(val path: String, val parameters: List<Pair<String, String>>) {
    val resource: String get() = path.substringBefore('/')
}

private val listResources = setOf("issues", "characters", "people", "story_arcs", "volumes", "teams")
private val detailResources = mapOf(
    "issue" to "4000",
    "character" to "4005",
    "person" to "4040",
    "story_arc" to "4045",
    "volume" to "4050",
    "team" to "4060",
)
private val fieldList = Regex("[a-z_]+(,[a-z_]+)*")
private val sortOrder = Regex("[a-z_]+:(asc|desc)")
private val issueFilter = Regex("volume:[1-9][0-9]{0,9}")

internal fun comicVineRequest(resource: String, id: String?, parameters: Parameters): ComicVineRequest? {
    val allowedParameters = when {
        id != null -> {
            val prefix = detailResources[resource] ?: return null
            if (!id.matches(Regex("$prefix-[1-9][0-9]{0,9}"))) return null
            emptySet()
        }
        resource == "search" -> setOf("query", "resources", "page", "limit", "field_list")
        resource in listResources -> setOf("offset", "limit", "field_list", "sort", "filter")
        else -> return null
    }
    val validated = parameters.entries().sortedBy { it.key }.map { (name, values) ->
        val value = values.singleOrNull() ?: return null
        if (name !in allowedParameters || !validParameter(resource, name, value)) return null
        name to value
    }
    if (resource == "search" && !parameters.contains("query")) return null

    val path = if (id == null) "$resource/" else "$resource/$id/"
    return ComicVineRequest(path, validated)
}

private fun validParameter(resource: String, name: String, value: String): Boolean = when (name) {
    "query" -> value.isNotBlank() && value.length <= 200 && value.none(Char::isISOControl)
    "resources" -> value in detailResources
    "limit" -> value.toIntOrNull()?.let { it in 1..100 } == true
    "page" -> value.toIntOrNull()?.let { it in 1..10_000 } == true
    "offset" -> value.toIntOrNull()?.let { it in 0..100_000 } == true
    "field_list" -> value.length <= 512 && fieldList.matches(value)
    "sort" -> value.length <= 100 && sortOrder.matches(value)
    "filter" -> resource == "issues" && issueFilter.matches(value)
    else -> false
}

internal data class ComicVineResponse(
    val status: HttpStatusCode,
    val body: String,
    val contentType: ContentType = ContentType.Text.Plain,
)

internal class ComicVineProxy(
    private val fetch: suspend (ComicVineRequest) -> ComicVineResponse,
    private val now: () -> Instant = Instant::now,
    private val hourlyLimit: Int = 180,
) {
    private data class Cached(val response: ComicVineResponse, val expires: Instant)

    private val cache = LinkedHashMap<ComicVineRequest, Cached>(128, 0.75f, true)
    private val requestTimes = mutableMapOf<String, ArrayDeque<Instant>>()

    suspend fun request(request: ComicVineRequest): ComicVineResponse {
        synchronized(this) {
            val timestamp = now()
            cache[request]?.let { if (it.expires > timestamp) return it.response }
            cache.remove(request)

            val times = requestTimes.getOrPut(request.resource) { ArrayDeque() }
            val cutoff = timestamp.minus(Duration.ofHours(1))
            while (times.firstOrNull()?.let { it <= cutoff } == true) {
                times.removeFirst()
            }
            if (times.size >= hourlyLimit) {
                return ComicVineResponse(HttpStatusCode.TooManyRequests, "Comic catalog rate limit reached.")
            }
            times.addLast(timestamp)
        }

        val upstream = fetch(request)
        if (upstream.status == HttpStatusCode.TooManyRequests) return upstream
        if (upstream.status != HttpStatusCode.OK) {
            return ComicVineResponse(HttpStatusCode.BadGateway, "Comic catalog is unavailable.")
        }
        val code = runCatching {
            Json.parseToJsonElement(upstream.body).jsonObject["status_code"]?.jsonPrimitive?.intOrNull
        }.getOrNull()
        return when (code) {
            1 -> {
                val result = upstream.copy(contentType = ContentType.Application.Json)
                if (result.body.length <= 256 * 1024) {
                    synchronized(this) {
                        cache[request] = Cached(result, now().plus(Duration.ofMinutes(10)))
                        if (cache.size > 128) cache.remove(cache.keys.first())
                    }
                }
                result
            }
            101 -> ComicVineResponse(HttpStatusCode.NotFound, "Comic catalog entry not found.")
            104 -> ComicVineResponse(HttpStatusCode.BadRequest, "Invalid comic catalog filter.")
            else -> ComicVineResponse(HttpStatusCode.BadGateway, "Comic catalog is unavailable.")
        }
    }
}
