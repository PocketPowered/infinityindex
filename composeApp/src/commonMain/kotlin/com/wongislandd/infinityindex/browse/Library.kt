package com.wongislandd.infinityindex.browse

import com.wongislandd.infinityindex.infra.viewmodels.DataStoreRepository
import com.wongislandd.infinityindex.infra.networking.models.EntityReference
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class Shelves(
    val saved: List<Entry> = emptyList(),
    val read: List<Entry> = emptyList(),
    val recent: List<Entry> = emptyList()
) {
    // Credits often contain only an ID and name. Reuse known art without fetching each profile.
    private val artwork by lazy {
        buildMap {
            for (list in listOf(read, saved, recent)) for (entry in list) {
                if (!entry.url.isNullOrBlank()) put(entry.type to entry.id, entry.url)
            }
        }
    }

    internal fun previewFor(link: EntityReference): String? =
        link.imageUrl ?: artwork[link.entityType to link.entityId]

    fun visit(entry: Entry) = copy(recent = (listOf(entry) + recent.without(entry)).take(30))
    fun save(entry: Entry) = copy(saved = saved.toggle(entry))
    fun markRead(entry: Entry) = copy(read = read.toggle(entry))

    private fun List<Entry>.without(entry: Entry) = filterNot { it.key == entry.key }
    private fun List<Entry>.toggle(entry: Entry) =
        if (any { it.key == entry.key }) without(entry) else listOf(entry) + this
}

class Library(private val storage: DataStoreRepository) {
    // App lifetime. A quick back gesture must not cancel an in-flight save.
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val json = Json { ignoreUnknownKeys = true }
    private fun decode(value: String?) = value?.let { json.decodeFromString<Shelves>(it) } ?: Shelves()
    val error = MutableStateFlow(false)
    val shelves = storage.libraryData().map { decode(it) }.catch {
        error.value = true
    }.stateIn(scope, SharingStarted.Eagerly, Shelves())

    fun update(change: (Shelves) -> Shelves) {
        scope.launch {
            try {
                storage.editLibrary { json.encodeToString(change(decode(it))) }
                error.value = false
            } catch (cancel: CancellationException) {
                throw cancel
            } catch (_: Exception) {
                error.value = true
            }
        }
    }
}
