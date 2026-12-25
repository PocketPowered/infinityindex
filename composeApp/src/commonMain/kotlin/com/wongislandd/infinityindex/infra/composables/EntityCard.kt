package com.wongislandd.infinityindex.infra.composables

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wongislandd.infinityindex.browse.*
import com.wongislandd.infinityindex.infra.navigation.LocalNavHostController
import com.wongislandd.infinityindex.infra.util.EntityModel

@Composable
fun EntityCard(entity: EntityModel, modifier: Modifier = Modifier) {
    val entry = entity.entry()
    if (entry.type.isPerson) EntryRow(entry, modifier.widthIn(max = 720.dp))
    else Cover(entry, modifier.width(122.dp))
}

@Composable
fun Cover(entry: Entry, modifier: Modifier = Modifier) {
    val nav = LocalNavHostController.current
    Column(modifier.clickable { nav.navigate(entry.route) }) {
        Artwork(entry, Modifier.fillMaxWidth().aspectRatio(.66f))
        CoverLabels(entry.title, entry.subtitle)
    }
}

// A LazyRow measures only visible cards. Reserve the same scalable lines even for missing metadata.
@Composable
private fun CoverLabels(title: String, subtitle: String) {
    Text(title, Modifier.padding(top = 8.dp), fontSize = 14.sp, lineHeight = 18.sp,
        fontWeight = FontWeight.SemiBold, minLines = 2, maxLines = 2, overflow = TextOverflow.Ellipsis)
    Caption(subtitle, minLines = 2)
}

@Composable
fun Artwork(entry: Entry, modifier: Modifier) {
    val ink = MaterialTheme.colors.onSurface
    MarvelImage(entry.art, ContentScale.Fit, ink.copy(alpha = .5f),
        modifier.clip(RoundedCornerShape(7.dp)).background(ink.copy(alpha = .06f)))
}

@Composable
fun Caption(value: String, minLines: Int = 1) {
    Text(value, color = MaterialTheme.colors.onSurface.copy(alpha = .68f), fontSize = 13.sp, lineHeight = 17.sp,
        minLines = minLines, maxLines = 2, overflow = TextOverflow.Ellipsis)
}

@Composable
fun EntryRow(entry: Entry, modifier: Modifier = Modifier, trailing: @Composable (() -> Unit)? = null) {
    val nav = LocalNavHostController.current
    Row(modifier.fillMaxWidth().clickable { nav.navigate(entry.route) }.padding(horizontal = 16.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        Artwork(entry, Modifier.size(52.dp, 74.dp))
        Column(Modifier.weight(1f)) {
            Text(entry.title, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Caption(listOf(entry.type.displayName, entry.subtitle).filter { it.isNotBlank() }.joinToString(" · "))
        }
        if (trailing != null) trailing()
        else Icon(Icons.AutoMirrored.Filled.ArrowForward, null, Modifier.size(18.dp), MaterialTheme.colors.onSurface.copy(alpha = .55f))
    }
}

@Composable
fun GhostEntityCard(modifier: Modifier = Modifier) {
    Column(modifier.width(116.dp).clearAndSetSemantics {}) {
        ShimmerEffect(Modifier.fillMaxWidth().aspectRatio(.66f).clip(RoundedCornerShape(7.dp))) {}
        CoverLabels("", "")
    }
}

@Composable
fun SeeMoreEntityCard(modifier: Modifier = Modifier) {
    Box(modifier.width(112.dp).aspectRatio(.66f), contentAlignment = Alignment.Center) {
        Text("See all", color = MaterialTheme.colors.primary, fontWeight = FontWeight.Bold)
    }
}
