package com.wongislandd.infinityindex.infra.composables

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.wongislandd.infinityindex.browse.*
import com.wongislandd.infinityindex.infra.util.DisplayableEntity
import com.wongislandd.infinityindex.infra.util.EntityModel
import com.wongislandd.infinityindex.models.local.*
import org.koin.compose.koinInject

@Composable
fun TopLevelEntityDetails(entity: EntityModel, modifier: Modifier = Modifier) {
    val entry = remember(entity) { entity.entry() }
    val library = koinInject<Library>()
    val data by library.shelves.collectAsState()
    val error by library.error.collectAsState()
    val saved = data.saved.any { it.key == entry.key }
    val read = data.read.any { it.key == entry.key }
    var preview by remember(entry.key) { mutableStateOf(false) }
    LaunchedEffect(entry.key) { library.update { it.visit(entry) } }
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(18.dp)) {
            Artwork(entry, Modifier.width(112.dp).aspectRatio(.66f)
                .semantics { contentDescription = entry.title + " artwork" }
                .clickable(enabled = entry.url != null, onClickLabel = "Enlarge") { preview = true })
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(entry.title, fontWeight = FontWeight.ExtraBold, fontSize = 25.sp, lineHeight = 28.sp)
                if (entry.subtitle.isNotBlank()) Caption(entry.subtitle)
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button({ library.update { it.save(entry) } }, Modifier.weight(1f).heightIn(min = 48.dp),
                shape = RoundedCornerShape(12.dp), elevation = null) {
                Icon(if (saved) Icons.Default.Favorite else Icons.Default.FavoriteBorder, null, Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (saved) "Saved" else "Save")
            }
            if (entity is Comic) {
                OutlinedButton({ library.update { it.markRead(entry) } }, Modifier.weight(1f).heightIn(min = 48.dp),
                    shape = RoundedCornerShape(12.dp)) {
                    if (read) {
                        Icon(Icons.Default.Check, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                    }
                    Text(if (read) "Read" else "Mark as read")
                }
            }
        }
        if (error) Text("Unable to update your library on this device.", color = MaterialTheme.colors.error)
    }
    if (preview) Dialog(onDismissRequest = { preview = false }) {
        Box(Modifier.fillMaxWidth().fillMaxHeight(.85f).clickable { preview = false }) {
            MarvelImage(entry.art, ContentScale.Fit, MaterialTheme.colors.onSurface, Modifier.fillMaxSize())
            Surface(Modifier.align(Alignment.TopEnd), shape = RoundedCornerShape(24.dp)) {
                IconButton({ preview = false }) { Icon(Icons.Default.Close, "Close artwork") }
            }
        }
    }
}

fun DisplayableEntity.getSingleTypeName() = when (this) {
    is Character -> "Character"
    is Event -> "Story arc"
    is Story -> "Team"
    is Comic -> "Comic"
    is Series -> "Series"
    is Creator -> "Creator"
    else -> "Entry"
}
