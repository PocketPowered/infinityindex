package com.wongislandd.infinityindex.browse

import androidx.paging.PagingConfig
import com.wongislandd.infinityindex.infra.util.SliceableViewModel
import com.wongislandd.infinityindex.infra.util.events.BackChannelEvent
import com.wongislandd.infinityindex.infra.util.events.EventBus
import com.wongislandd.infinityindex.infra.util.events.UiEvent
import com.wongislandd.infinityindex.viewmodels.slices.AllCharactersPagingSlice
import com.wongislandd.infinityindex.viewmodels.slices.AllComicsPagingSlice
import com.wongislandd.infinityindex.viewmodels.slices.AllCreatorsPagingSlice
import com.wongislandd.infinityindex.viewmodels.slices.AllEventsPagingSlice
import com.wongislandd.infinityindex.viewmodels.slices.AllSeriesPagingSlice

class BrowseViewModel(
    val screenStateSlice: BrowseScreenStateSlice,
    allComicsPagingSlice: AllComicsPagingSlice,
    allCreatorsPagingSlice: AllCreatorsPagingSlice,
    allCharactersPagingSlice: AllCharactersPagingSlice,
    allSeriesPagingSlice: AllSeriesPagingSlice,
    allEventsPagingSlice: AllEventsPagingSlice,
    uiEventBus: EventBus<UiEvent>,
    backChannelEventBus: EventBus<BackChannelEvent>
) : SliceableViewModel(
    uiEventBus,
    backChannelEventBus
) {

    private val sections = listOf(
        allComicsPagingSlice,
        allCreatorsPagingSlice,
        allCharactersPagingSlice,
        allSeriesPagingSlice,
        allEventsPagingSlice
    )

    init {
        registerSlice(screenStateSlice)
        val config = PagingConfig(pageSize = 3, enablePlaceholders = false)
        sections.forEach {
            it.setPagingConfig(config, 3)
            registerSlice(it)
        }
    }

    fun retry() {
        if (screenStateSlice.screenState.value.errorData == null) return
        screenStateSlice.resetForRetry()
        sections.forEach { it.refresh() }
    }
}
