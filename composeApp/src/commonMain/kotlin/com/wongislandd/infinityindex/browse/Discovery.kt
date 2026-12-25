package com.wongislandd.infinityindex.browse

import com.wongislandd.infinityindex.infra.models.DefaultImageType
import com.wongislandd.infinityindex.infra.models.LoadableImage
import com.wongislandd.infinityindex.infra.navigation.NavigationHelper
import com.wongislandd.infinityindex.infra.networking.NetworkClient
import com.wongislandd.infinityindex.infra.networking.models.*
import com.wongislandd.infinityindex.infra.transformers.LoadableImageTransformer
import com.wongislandd.infinityindex.infra.transformers.LoadableImageTransformerInput
import com.wongislandd.infinityindex.infra.util.*
import com.wongislandd.infinityindex.models.local.*
import io.ktor.client.HttpClient
import io.ktor.client.request.parameter
import io.ktor.util.reflect.typeInfo
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Entry(val type: EntityType, val id: Int, val title: String, val url: String?, val subtitle: String = "") {
    val key get() = "${type.name}/$id"
    val route get() = NavigationHelper.getDetailsRoute(type, id, title)
    val art get() = LoadableImage(url, if (type.isPerson) DefaultImageType.PERSON else DefaultImageType.BOOK)
}

val EntityType.isPerson get() = this == EntityType.CHARACTERS || this == EntityType.CREATORS

fun EntityModel.entry() = Entry(getEntityType(), id, displayName, image.imageUrl, when (this) {
    is Character -> caption(realName, publisherName)
    is Series -> caption(publisherName, startYear?.toString())
    is Creator -> caption(country, issueAppearances?.let { "$it credits" })
    is Event -> caption(publisherName, issueCount?.let { "$it issues" })
    is Comic -> relatedDates.lastOrNull()?.date.orEmpty()
    else -> ""
})

private fun caption(vararg parts: String?) = parts.filterNotNull().filter(String::isNotBlank).joinToString(" · ")

internal fun issueTitle(volume: String?, number: String?, name: String?): String? {
    val label = number?.trim()?.trimStart('#')?.takeIf(String::isNotEmpty)?.let { "#$it" }
    return listOfNotNull(volume?.takeIf(String::isNotBlank) ?: name?.takeIf(String::isNotBlank), label)
        .joinToString(" ").ifBlank { null }
}

@Serializable
internal data class Hit(
    val id: Int? = null,
    val name: String? = null,
    val aliases: String? = null,
    val publisher: NetworkSummary? = null,
    val image: NetworkImage? = null,
    val volume: NetworkSummary? = null,
    @SerialName("resource_type") val resource: String? = null,
    @SerialName("issue_number") val number: String? = null,
    @SerialName("start_year") val year: String? = null,
    @SerialName("real_name") val identity: String? = null,
    @SerialName("store_date") val date: String? = null,
    @SerialName("count_of_issue_appearances") val appearances: Int? = null
) {
    fun entry(scope: EntityType?): Entry? {
        val type = EntityType.entries.find { it.searchResource == resource } ?: scope ?: return null
        if (id == null || id <= 0) return null
        val title = if (type == EntityType.COMICS) issueTitle(volume?.name, number, name) else name
        if (title.isNullOrBlank()) return null
        val url = LoadableImageTransformer().transform(LoadableImageTransformerInput(image, DefaultImageType.BOOK)).imageUrl
        val detail = when (type) {
            EntityType.COMICS -> name?.takeUnless { it == title }.orEmpty()
            EntityType.CREATORS -> appearances?.let { "$it credits" }.orEmpty()
            else -> caption(identity, publisher?.name, year)
        }
        return Entry(type, id, title, url, detail)
    }
}

internal data class Releases(val heading: String, val latest: List<Entry>, val debuts: List<Entry>)

internal fun releases(hits: List<Hit>, today: LocalDate): Releases {
    val available = hits.mapNotNull { hit ->
        val date = hit.date?.let { runCatching { LocalDate.parse(it) }.getOrNull() } ?: return@mapNotNull null
        if (date > today) return@mapNotNull null
        val entry = hit.entry(EntityType.COMICS) ?: return@mapNotNull null
        Triple(hit, date, entry)
    }.sortedByDescending { it.second }.distinctBy { it.third.key }.distinctBy { (hit, _, entry) ->
        if (hit.volume?.id != null && !hit.number.isNullOrBlank()) "${hit.volume.id}/${hit.number}" else entry.key
    }
    val (first, rest) = available.partition { it.first.number?.trim()?.trimStart('#')?.toIntOrNull() == 1 }
    val latest = rest.ifEmpty { first }
    val recent = latest.filter { it.second.daysUntil(today) < 7 }
    return Releases(
        if (recent.isEmpty()) "Recent releases" else "New this week",
        recent.ifEmpty { latest }.map { it.third },
        if (rest.isEmpty()) emptyList() else first.map { it.third }
    )
}

private fun String.foldName() = lowercase().filter { it.isLetterOrDigit() }

internal fun ranked(hits: List<Hit>, query: String, scope: EntityType?): List<Entry> {
    val needle = query.foldName()
    return hits.mapNotNull { hit ->
        val entry = hit.entry(scope) ?: return@mapNotNull null
        val title = entry.title.foldName()
        val match = when {
            title == needle -> 0
            hit.identity?.foldName() == needle || hit.aliases?.lineSequence()?.any { it.foldName() == needle } == true -> 1
            title.startsWith(needle) -> 2
            title.contains(needle) -> 3
            else -> 4
        }
        // Series length mostly measures publication history. Preserve provider order for tied editions.
        Triple(entry, match, hit.appearances ?: 0)
    }.sortedWith(compareBy({ it.second }, { -it.third })).map { it.first }.distinctBy { it.key }
}

internal data class Results(val entries: List<Entry>, val more: Boolean)

internal class Discovery(client: HttpClient) : NetworkClient(client) {
    suspend fun latest(today: LocalDate): Resource<Releases> =
        makeRequest<NetworkDataWrapper<Hit>>("issues", typeInfo<NetworkDataWrapper<Hit>>()) {
            parameter("sort", "store_date:desc")
            parameter("field_list", "id,name,volume,issue_number,store_date,image")
            parameter("limit", 32)
        }.map { data -> data.results?.let { releases(it, today) } }

    suspend fun search(query: String, scope: EntityType?, page: Int): Resource<Results> =
        makeRequest<NetworkDataWrapper<Hit>>("search", typeInfo<NetworkDataWrapper<Hit>>()) {
            parameter("query", query)
            scope?.let { parameter("resources", it.searchResource) }
            parameter("limit", 20)
            parameter("page", page)
            parameter("field_list", "id,name,resource_type,volume,issue_number,real_name,publisher,count_of_issue_appearances,start_year,aliases,image")
        }.map { data ->
            data.results?.let {
                Results(ranked(it, query, scope), it.isNotEmpty() && page * 20 < (data.total ?: 0) && page < 10000)
            }
        }
}
