package com.wongislandd.infinityindex.infra.composables

import androidx.compose.material.Text
import androidx.compose.material.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import com.wongislandd.infinityindex.models.util.RelatedLink

@Composable
fun MarvelLinks(links: List<RelatedLink>, modifier: Modifier = Modifier) {
    val uri = LocalUriHandler.current
    links.firstOrNull { it.url.startsWith("https://comicvine.gamespot.com/") }?.let { link ->
        TextButton({ uri.openUri(link.url) }, modifier) { Text("View on Comic Vine ↗") }
    }
}
