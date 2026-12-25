package com.wongislandd.infinityindex.infra.composables

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.DropdownMenu
import androidx.compose.material.DropdownMenuItem
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Scaffold
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import com.wongislandd.infinityindex.infra.DetailsUiEvent
import com.wongislandd.infinityindex.infra.ListUiEvent
import com.wongislandd.infinityindex.infra.util.EntityModel
import com.wongislandd.infinityindex.infra.util.EntityType
import com.wongislandd.infinityindex.infra.util.SelectableSortOption
import com.wongislandd.infinityindex.infra.util.SortOption
import com.wongislandd.infinityindex.infra.util.isDefaultSelectionSorted
import com.wongislandd.infinityindex.infra.util.isNoSortOptionSelected
import com.wongislandd.infinityindex.infra.util.sendEvent
import com.wongislandd.infinityindex.infra.viewmodels.BaseListViewModel
import org.koin.compose.viewmodel.koinViewModel

data class RelatedEntityListConfiguration(
    val rootEntityType: EntityType,
    val rootEntityId: Int,
    val relatedEntityType: EntityType,
    val topBarTitle: String? = null
)

@Composable
inline fun <NETWORK_TYPE, reified T : BaseListViewModel<NETWORK_TYPE, out EntityModel>> GenericListScreen(
    relatedListConfig: RelatedEntityListConfiguration? = null
) {
    val viewModel = koinViewModel<T>()

    // Signal to related plugins to look for these results
    relatedListConfig?.let {
        LaunchedEffect(relatedListConfig) {
            viewModel.uiEventBus.sendEvent(
                DetailsUiEvent.RelatedListInitialized(
                    relatedListConfig.rootEntityId,
                    relatedListConfig.rootEntityType
                )
            )
        }
    }

    val screenState by viewModel.screenStateSlice.listState.collectAsState()
    val lazyPagingEntities = viewModel.screenStateSlice.listPagingData.collectAsLazyPagingItems()
    val nav = com.wongislandd.infinityindex.infra.navigation.LocalNavHostController.current
    val coroutineScope = rememberCoroutineScope()
    Scaffold(topBar = {
        GlobalTopAppBar(
            title = relatedListConfig?.topBarTitle ?: viewModel.screenStateSlice.entityType.displayName,
            actions = {
                if (relatedListConfig == null) {
                    IconButton({ nav.navigate("find/${viewModel.screenStateSlice.entityType.name}") }) {
                        Icon(Icons.Default.Search, "Search")
                    }
                }
                SortSelection(screenState.availableSortOptions, onSortSelected = {
                    coroutineScope.sendEvent(viewModel.uiEventBus, ListUiEvent.SortSelected(it))
                })
            }
        )
    }) {
        Box(modifier = Modifier.fillMaxSize()) {
            EntityList(lazyPagingEntities)
        }
    }
}

@Composable
fun SortSelection(
    sortOptions: List<SelectableSortOption>,
    onSortSelected: (SortOption) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    Column(modifier = modifier) {
        IconButton(
            onClick = { expanded = true },
        ) {
            Icon(
                imageVector = Sort,
                tint = if (sortOptions.isDefaultSelectionSorted() || sortOptions.isNoSortOptionSelected()) {
                    MaterialTheme.colors.onPrimary
                } else {
                    MaterialTheme.colors.secondary
                },
                contentDescription = "Sort",
                modifier = Modifier.size(24.dp)
            )
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            sortOptions.forEach { selectableSortOption ->
                DropdownMenuItem(
                    onClick = {
                        expanded = false
                        onSortSelected(selectableSortOption.sortOption)
                    }
                ) {
                    Text(
                        text = selectableSortOption.sortOption.displayName,
                        color = if (selectableSortOption.isSelected) MaterialTheme.colors.primary else Color.Unspecified
                    )
                }
            }
        }
    }
}

@Composable
fun EntityList(
    pagedEntities: LazyPagingItems<out EntityModel>,
    modifier: Modifier = Modifier
) {
    PagingWrapper(pagedEntities, modifier,
        itemContent = { entity ->
            EntityCard(entity)
        },
        placeholderContent = {
            GhostEntityCard()
        },
        errorContent = { errorMsg ->
            GenericErrorScreen(errorMsg, onRetry = pagedEntities::retry)
        },
        emptyContent = {
            Text("No results found")
        })
}
