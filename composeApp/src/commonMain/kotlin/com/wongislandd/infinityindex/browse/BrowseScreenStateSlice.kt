package com.wongislandd.infinityindex.browse

import com.wongislandd.infinityindex.infra.PagingBackChannelEvent
import com.wongislandd.infinityindex.infra.util.EntityType
import com.wongislandd.infinityindex.infra.util.NetworkError
import com.wongislandd.infinityindex.infra.util.Resource
import com.wongislandd.infinityindex.infra.util.events.BackChannelEvent
import com.wongislandd.infinityindex.infra.viewmodels.BaseAllEntitiesPagingDataConsumerSlice
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update


class BrowseScreenStateSlice : BaseAllEntitiesPagingDataConsumerSlice() {

    private val firstResponseTracker: MutableMap<EntityType, Resource<Any>> = mutableMapOf(
        EntityType.CHARACTERS to Resource.Loading,
        EntityType.CREATORS to Resource.Loading,
        EntityType.EVENTS to Resource.Loading,
        EntityType.SERIES to Resource.Loading,
        EntityType.COMICS to Resource.Loading
    )

    private val _screenState: MutableStateFlow<BrowseScreenState> =
        MutableStateFlow(
            BrowseScreenState(
                isBrowseScreenLoading = true,
                characterData = characterWrappedPagingData,
                creatorsData = creatorsWrappedPagingData,
                eventsData = eventsWrappedPagingData,
                storiesData = storiesWrappedPagingData,
                seriesData = seriesWrappedPagingData,
                comicData = comicWrappedPagingData
            )
        )
    val screenState: StateFlow<BrowseScreenState> = _screenState

    fun resetForRetry() {
        firstResponseTracker.keys.forEach { firstResponseTracker[it] = Resource.Loading }
        _screenState.update { it.copy(isBrowseScreenLoading = true, errorData = null) }
    }

    override fun handleBackChannelEvent(event: BackChannelEvent) {
        super.handleBackChannelEvent(event)
        if (event !is PagingBackChannelEvent.PagingResponseReceived) return

        firstResponseTracker[event.entityType] = event.response
        val responses = firstResponseTracker.values
        if (responses.any { it is Resource.Success }) {
            _screenState.update { it.copy(isBrowseScreenLoading = false, errorData = null) }
        } else if (responses.all { it is Resource.Error }) {
            val error = responses.filterIsInstance<Resource.Error>()
                .groupingBy { it.error }.eachCount().maxByOrNull { it.value }?.key
            val message = when (error) {
                null, NetworkError.UNKNOWN -> NetworkError.COULD_NOT_CONTACT_DATA_SOURCE.displayMessage
                else -> error.displayMessage ?: NetworkError.COULD_NOT_CONTACT_DATA_SOURCE.displayMessage
            }
            _screenState.update { it.copy(isBrowseScreenLoading = false, errorData = message) }
        }
    }
}
