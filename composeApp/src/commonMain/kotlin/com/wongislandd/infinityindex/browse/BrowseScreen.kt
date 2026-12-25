package com.wongislandd.infinityindex.browse

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wongislandd.infinityindex.infra.composables.*
import com.wongislandd.infinityindex.infra.navigation.LocalNavHostController
import com.wongislandd.infinityindex.infra.navigation.NavigationHelper
import com.wongislandd.infinityindex.infra.util.EntityType
import com.wongislandd.infinityindex.infra.util.Resource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

expect val isSettingsAvailable: Boolean

internal val categories = listOf(EntityType.COMICS, EntityType.CHARACTERS, EntityType.SERIES,
    EntityType.EVENTS, EntityType.CREATORS, EntityType.STORIES)

private const val media = "https://comicvine.gamespot.com/a/uploads/scale_medium/"
private val selections = listOf(
    Entry(EntityType.SERIES, 4596, "The Infinity Gauntlet", media + "6/67663/6375308-8894791148-STL078742", "1991 · 6 issues"),
    Entry(EntityType.CHARACTERS, 1443, "Spider-Man", media + "12/124259/8126579-amazing_spider-man_vol_5_54_stormbreakers_variant_textless.jpg", "Peter Parker"),
    Entry(EntityType.SERIES, 4421, "Spider-Man", media + "5/56044/2423629-spider_man__1990__01a.jpeg", "1990 · 100 issues")
)

@Composable
fun BrowseScreen(modifier: Modifier = Modifier) {
    val vm = koinViewModel<BrowseViewModel>()
    val library = koinInject<Library>()
    val shelves by library.shelves.collectAsState()
    val nav = LocalNavHostController.current
    val uri = LocalUriHandler.current
    LaunchedEffect(vm) { if (vm.feed is Resource.NotLoading) vm.refresh() }
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(Modifier.widthIn(max = 960.dp).fillMaxSize(), contentPadding = PaddingValues(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)) {
            item("masthead") {
                Column(Modifier.padding(horizontal = 18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Infinity Index", Modifier.weight(1f), fontWeight = FontWeight.Black,
                            fontStyle = FontStyle.Italic, letterSpacing = (-1).sp, fontSize = 28.sp)
                        if (isSettingsAvailable) {
                            IconButton({ nav.navigate(NavigationHelper.getSettingsRoute()) }) {
                                Icon(Icons.Default.Settings, "Settings")
                            }
                        }
                        TextButton({ nav.navigate("library") }) {
                            Icon(Icons.Default.Favorite, null, Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Library", fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colors.onSurface.copy(alpha = .065f))
                        .clickable { nav.navigate("find/all") }.heightIn(min = 50.dp).padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Search, null)
                        Text("Search comics, characters, series…", Modifier.padding(start = 10.dp),
                            color = MaterialTheme.colors.onSurface.copy(alpha = .72f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
            item("spotlight") {
                BoxWithConstraints(Modifier.fillMaxWidth()) {
                    val width = (maxWidth - 48.dp).coerceAtMost(420.dp)
                    LazyRow(contentPadding = PaddingValues(horizontal = 18.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        itemsIndexed(selections) { i, pick -> Spotlight(pick, i, Modifier.width(width)) }
                    }
                }
            }
            item("releases") {
                when (val feed = vm.feed) {
                    is Resource.Success -> {
                        if (feed.data.latest.isEmpty()) Retry("No dated releases available.", vm::refresh)
                        else Shelf(feed.data.heading, feed.data.latest) {
                            nav.navigate(NavigationHelper.getAllListRoute(EntityType.COMICS))
                        }
                    }
                    is Resource.Error -> Retry(feed.error?.displayMessage ?: "Couldn’t load releases.", vm::refresh)
                    else -> Column {
                        Heading("New releases")
                        LazyRow(contentPadding = PaddingValues(horizontal = 18.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(4) { GhostEntityCard() }
                        }
                    }
                }
            }
            item("categories") {
                Heading("Explore")
                LazyRow(contentPadding = PaddingValues(horizontal = 18.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(categories) { type -> Choice(type.displayName, false) { nav.navigate(NavigationHelper.getAllListRoute(type)) } }
                }
            }
            if (shelves.recent.isNotEmpty()) item("recent") {
                Shelf("Recently viewed", shelves.recent.take(10)) { nav.navigate("library/recent") }
            }
            val debuts = (vm.feed as? Resource.Success)?.data?.debuts.orEmpty()
            if (debuts.isNotEmpty()) item("debuts") { Shelf("First issues", debuts) }
            item("credit") {
                Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    TextButton({ uri.openUri("https://comicvine.gamespot.com/") }) { Text("Data provided by Comic Vine") }
                    Spacer(Modifier.weight(1f))
                    IconButton(vm::refresh) { Icon(Icons.Default.Refresh, "Refresh releases") }
                }
            }
        }
    }
}

@Composable
private fun Spotlight(entry: Entry, index: Int, modifier: Modifier) {
    val nav = LocalNavHostController.current
    val accent = when (index) {
        0 -> 0xFF663888
        1 -> 0xFFAD2440
        else -> 0xFF185785
    }
    Box(modifier.clip(RoundedCornerShape(18.dp)).background(Brush.horizontalGradient(listOf(Color(0xFF171729), Color(accent))))
        .clickable { nav.navigate(entry.route) }) {
        Canvas(Modifier.matchParentSize()) {
            val gap = 8.dp.toPx()
            for (x in 0..(size.width / gap).toInt()) {
                for (y in 0..(size.height / gap).toInt()) {
                    drawCircle(Color.White.copy(alpha = .15f), gap * .24f * (x * gap / size.width), Offset(x * gap, y * gap))
                }
            }
        }
        Row(Modifier.padding(start = 18.dp, end = 16.dp, top = 15.dp, bottom = 15.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f).padding(end = 10.dp)) {
                Text(if (entry.type.isPerson) "CHARACTER SPOTLIGHT" else "INDEX PICK", color = Color(0xFFFFD585),
                    fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                Spacer(Modifier.height(8.dp))
                Text(entry.title, color = Color.White, fontSize = 24.sp, lineHeight = 26.sp, fontWeight = FontWeight.Black)
                Text(entry.subtitle, color = Color.White.copy(alpha = .84f), fontSize = 14.sp)
                Spacer(Modifier.height(14.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(if (entry.type.isPerson) "View profile" else "Explore series", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, null, Modifier.padding(start = 6.dp).size(17.dp), Color.White)
                }
            }
            MarvelImage(entry.art, ContentScale.Fit, Color.White,
                Modifier.width(92.dp).aspectRatio(.65f).graphicsLayer { rotationZ = 6f })
        }
    }
}

@Composable
internal fun Heading(label: String, action: (() -> Unit)? = null) {
    Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(start = 18.dp, end = 10.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f).semantics { heading() }, fontSize = 21.sp, fontWeight = FontWeight.Bold, letterSpacing = (-.5).sp)
        if (action != null) TextButton(action) { Text("See all", fontWeight = FontWeight.Bold) }
    }
}

@Composable
private fun Shelf(title: String, entries: List<Entry>, more: (() -> Unit)? = null) {
    Heading(title, more)
    LazyRow(contentPadding = PaddingValues(horizontal = 18.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        items(entries, key = { it.key }) { Cover(it, Modifier.width(116.dp)) }
    }
}

@Composable
internal fun Retry(message: String, retry: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(message)
        TextButton(retry) { Text("Try again") }
    }
}
