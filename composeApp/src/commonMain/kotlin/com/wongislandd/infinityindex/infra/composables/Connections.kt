package com.wongislandd.infinityindex.infra.composables

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.wongislandd.infinityindex.browse.Library
import com.wongislandd.infinityindex.browse.Entry
import com.wongislandd.infinityindex.browse.entry
import com.wongislandd.infinityindex.infra.util.Resource
import com.wongislandd.infinityindex.repositories.ComicsEntityRepository
import com.wongislandd.infinityindex.infra.navigation.LocalNavHostController
import com.wongislandd.infinityindex.infra.navigation.NavigationHelper
import com.wongislandd.infinityindex.infra.networking.models.EntityReference
import com.wongislandd.infinityindex.infra.util.EntityType
import org.koin.compose.koinInject

@Composable
fun Connections(title: String, links: List<EntityReference>, showProgress: Boolean = false) {
    if (links.isEmpty()) return
    val nav = LocalNavHostController.current
    val library = koinInject<Library>()
    val shelves by library.shelves.collectAsState()
    val issues = links.first().entityType == EntityType.COMICS
    val read = remember(shelves.read) { shelves.read.map { it.id }.toSet() }
    var visible by rememberSaveable(title) { mutableStateOf(5) }
    DetailsSection(title) {
        if (issues && showProgress && links.size > 1) {
            val count = links.count { it.entityId in read }
            if (count > 0) {
                Caption("$count of ${links.size} read")
                LinearProgressIndicator(count.toFloat() / links.size, Modifier.fillMaxWidth())
            }
        }
        links.take(visible).forEach { link ->
            Row(Modifier.fillMaxWidth().clickable {
                nav.navigate(NavigationHelper.getDetailsRoute(link.entityType, link.entityId, link.name))
            }.heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                if (issues && link.entityId in read) Icon(Icons.Default.Check, "Read", tint = MaterialTheme.colors.primary)
                Text(link.name, Modifier.weight(1f), maxLines = 2, overflow = TextOverflow.Ellipsis)
                Icon(Icons.AutoMirrored.Filled.ArrowForward, null, Modifier.size(18.dp), MaterialTheme.colors.primary)
            }
            Divider(color = MaterialTheme.colors.onSurface.copy(alpha = .1f))
        }
        if (links.size > 5) {
            TextButton({ visible = if (visible < links.size) visible + 15 else 5 }) {
                Text(if (visible < links.size) "Show more (${links.size - visible})" else "Show less")
            }
        }
    }
}

// Only resolve the single debut. The rest of the credits stay lightweight links.
@Composable
fun FirstAppearance(link: EntityReference) {
    val repository = koinInject<ComicsEntityRepository>()
    val library = koinInject<Library>()
    val shelves by library.shelves.collectAsState()
    val cached = (shelves.recent + shelves.saved + shelves.read).firstOrNull {
        it.type == EntityType.COMICS && it.id == link.entityId
    }
    val preview by produceState<Entry?>(cached, link.entityId) {
        if (cached == null) {
            val result = repository.get(link.entityId)
            if (result is Resource.Success) value = result.data.entry()
        }
    }
    val issue = cached ?: preview
    if (issue == null) {
        Connections("First appearance", listOf(link))
    } else {
        DetailsSection("First appearance") { EntryRow(issue) }
    }
}
