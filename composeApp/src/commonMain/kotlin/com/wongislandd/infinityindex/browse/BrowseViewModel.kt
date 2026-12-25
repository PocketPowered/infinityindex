package com.wongislandd.infinityindex.browse

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wongislandd.infinityindex.infra.util.EntityType
import com.wongislandd.infinityindex.infra.util.Resource
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.datetime.*

internal class BrowseViewModel(private val catalog: Discovery) : ViewModel() {
    var feed by mutableStateOf<Resource<Releases>>(Resource.NotLoading)
        private set

    fun refresh() {
        if (feed is Resource.Loading) return
        feed = Resource.Loading
        viewModelScope.launch {
            feed = catalog.latest(Clock.System.todayIn(TimeZone.currentSystemDefault()))
        }
    }
}

internal class SearchViewModel(private val catalog: Discovery) : ViewModel() {
    var text by mutableStateOf("")
    var scope by mutableStateOf<EntityType?>(null)
    var submitted by mutableStateOf("")
        private set
    var entries by mutableStateOf(emptyList<Entry>())
        private set
    var state by mutableStateOf<Resource<Results>>(Resource.NotLoading)
        private set
    private var request: Job? = null
    private var page = 1

    fun search(type: EntityType? = scope) {
        scope = type
        submitted = text.trim()
        request?.cancel()
        entries = emptyList()
        state = Resource.NotLoading
        page = 1
        if (submitted.isNotEmpty()) load()
    }

    fun load() {
        if (state is Resource.Loading) return
        state = Resource.Loading
        request = viewModelScope.launch {
            val result = catalog.search(submitted, scope, page)
            if (result is Resource.Success) {
                entries = (entries + result.data.entries).distinctBy { it.key }
                page++
            }
            state = result
        }
    }
}
