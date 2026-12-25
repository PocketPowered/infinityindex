package com.wongislandd.infinityindex.browse

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.wongislandd.infinityindex.infra.composables.*
import com.wongislandd.infinityindex.infra.util.EntityType
import com.wongislandd.infinityindex.infra.util.Resource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun Choice(label: String, active: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colors
    Box(Modifier.heightIn(min = 48.dp).semantics { selected = active }
        .clip(RoundedCornerShape(12.dp)).clickable(onClick = onClick), contentAlignment = Alignment.Center) {
        Text(label, Modifier.background(if (active) colors.primary else colors.onSurface.copy(alpha = .07f),
            RoundedCornerShape(12.dp)).padding(horizontal = 16.dp, vertical = 10.dp),
            color = if (active) colors.onPrimary else colors.onSurface, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun SearchScreen(initialScope: EntityType?) {
    val vm = koinViewModel<SearchViewModel>()
    val focus = LocalFocusManager.current
    val field = remember { FocusRequester() }
    var initialized by remember { mutableStateOf(vm.submitted.isNotEmpty() || vm.text.isNotEmpty()) }
    val list = rememberLazyListState()
    fun submit(type: EntityType? = vm.scope) {
        focus.clearFocus()
        vm.search(type)
    }
    LaunchedEffect(Unit) {
        if (!initialized) {
            initialized = true
            vm.scope = initialScope
            field.requestFocus()
        }
    }
    Column(Modifier.fillMaxSize().imePadding(), horizontalAlignment = Alignment.CenterHorizontally) {
        GlobalTopAppBar("Search")
        Column(Modifier.widthIn(max = 720.dp).fillMaxWidth()) {
            OutlinedTextField(vm.text, { vm.text = it.take(200) },
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp).focusRequester(field),
                singleLine = true, shape = RoundedCornerShape(14.dp),
                placeholder = { Text("Search the catalog") },
                leadingIcon = { IconButton({ submit() }) { Icon(Icons.Default.Search, "Search") } },
                trailingIcon = {
                    if (vm.text.isNotEmpty()) IconButton({
                        vm.text = ""
                        vm.search()
                        field.requestFocus()
                    }) { Icon(Icons.Default.Close, "Clear search") }
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { submit() }))
            LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf(null) + categories) { type ->
                    Choice(type?.displayName ?: "All", type == vm.scope) {
                        if (vm.text.isBlank()) vm.scope = type else submit(type)
                    }
                }
            }
            if (vm.text.trim() != vm.submitted || vm.submitted.isEmpty()) {
                if (vm.text.isNotBlank()) TextButton({ submit() }, Modifier.padding(horizontal = 12.dp)) {
                    Text("Search for “${vm.text.trim()}”", maxLines = 2)
                } else LazyColumn {
                    item { Heading("Try a search") }
                    items(listOf("Spider-Man", "Wonder Woman", "Saga", "Jack Kirby", "The Sandman")) { sample ->
                        Text(sample, Modifier.fillMaxWidth().clickable { vm.text = sample; submit() }.padding(18.dp))
                    }
                }
            } else {
                LaunchedEffect(vm.submitted, vm.scope) { if (vm.entries.isEmpty()) list.scrollToItem(0) }
                LazyColumn(state = list, contentPadding = PaddingValues(vertical = 10.dp)) {
                    items(vm.entries, key = { it.key }) { EntryRow(it) }
                    item {
                        when (val state = vm.state) {
                            is Resource.Error -> Retry(state.error?.displayMessage ?: "Search unavailable.", vm::load)
                            is Resource.Loading -> LinearProgressIndicator(Modifier.fillMaxWidth().padding(16.dp))
                            is Resource.Success -> {
                                if (vm.entries.isEmpty()) Text("No matches here. Try another category or a shorter name.", Modifier.padding(18.dp))
                                if (state.data.more) TextButton(vm::load, Modifier.fillMaxWidth()) { Text("More results") }
                            }
                            else -> Unit
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LibraryScreen(recent: Boolean = false) {
    val library = koinInject<Library>()
    val data by library.shelves.collectAsState()
    val error by library.error.collectAsState()
    var tab by rememberSaveable { mutableStateOf(if (recent) 2 else 0) }
    var confirm by rememberSaveable { mutableStateOf(false) }
    val entries = listOf(data.saved, data.read, data.recent)[tab]
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        GlobalTopAppBar("Library")
        TabRow(tab, backgroundColor = MaterialTheme.colors.surface, contentColor = MaterialTheme.colors.primary) {
            listOf("Saved", "Read", "History").forEachIndexed { i, label ->
                Tab(i == tab, { tab = i }, text = { Text(label) },
                    unselectedContentColor = MaterialTheme.colors.onSurface.copy(alpha = .74f))
            }
        }
        if (error) Text("Couldn’t access your library on this device.", Modifier.padding(16.dp))
        key(tab) {
            LazyColumn(Modifier.widthIn(max = 720.dp).fillMaxWidth(), contentPadding = PaddingValues(vertical = 10.dp)) {
                if (entries.isEmpty()) item {
                    Text(listOf("Tap Save on any title or profile to keep it here.",
                        "Mark an issue as read to track it here.", "Your last 30 visits will appear here.")[tab], Modifier.padding(24.dp))
                }
                if (tab == 2 && entries.isNotEmpty()) item {
                    TextButton({ confirm = true }, Modifier.padding(horizontal = 12.dp)) { Text("Clear history") }
                }
                items(entries, key = { it.key }) { entry ->
                    EntryRow(entry) {
                        val saved = tab == 0
                        if (tab != 2) IconButton({ library.update { if (saved) it.save(entry) else it.markRead(entry) } }) {
                            Icon(if (tab == 0) Icons.Default.Favorite else Icons.Default.Check,
                                if (tab == 0) "Remove ${entry.title} from saved" else "Mark ${entry.title} unread",
                                tint = MaterialTheme.colors.primary)
                        }
                    }
                }
            }
        }
    }
    if (confirm) AlertDialog(onDismissRequest = { confirm = false }, title = { Text("Clear browsing history?") },
        text = { Text("Saved items and read issues will stay in your library.") },
        confirmButton = { TextButton({ library.update { it.copy(recent = emptyList()) }; confirm = false }) { Text("Clear") } },
        dismissButton = { TextButton({ confirm = false }) { Text("Cancel") } })
}
