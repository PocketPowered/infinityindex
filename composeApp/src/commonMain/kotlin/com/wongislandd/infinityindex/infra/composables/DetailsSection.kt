package com.wongislandd.infinityindex.infra.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.material.TextButton
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun SimpleDetailsSection(
    header: String,
    text: String?,
    modifier: Modifier = Modifier
) {
    if (text.isNullOrBlank()) return
    var expanded by rememberSaveable { mutableStateOf(false) }
    var clipped by remember { mutableStateOf(false) }
    DetailsSection(header, modifier) {
        Text(text, maxLines = if (expanded) Int.MAX_VALUE else 4, overflow = TextOverflow.Ellipsis,
            onTextLayout = { if (!expanded) clipped = it.hasVisualOverflow })
        if (clipped || expanded) TextButton({ expanded = !expanded }) {
            Text(if (expanded) "Show less" else "Read more")
        }
    }
}

@Composable
fun DetailsSection(
    text: String,
    modifier: Modifier = Modifier,
    additionalTitlePadding: Dp? = null,
    content: @Composable () -> Unit = {}
) {
    val titleModifier = additionalTitlePadding?.let { Modifier.padding(horizontal = it) } ?: Modifier
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = text,
            style = MaterialTheme.typography.h6, fontWeight = FontWeight.Bold,
            color = MaterialTheme.colors.onSurface,
            modifier = titleModifier
        )
        Spacer(modifier = Modifier.height(8.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            content()
        }
    }
}