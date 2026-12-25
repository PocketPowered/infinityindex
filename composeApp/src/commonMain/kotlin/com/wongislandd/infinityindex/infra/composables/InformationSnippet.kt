package com.wongislandd.infinityindex.infra.composables

import androidx.compose.foundation.layout.*
import androidx.compose.material.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun InformationSnippet(name: String, value: String, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(name, Modifier.weight(.36f), style = MaterialTheme.typography.body2,
            color = MaterialTheme.colors.onSurface.copy(alpha = .68f))
        Text(value, Modifier.weight(.64f), style = MaterialTheme.typography.body2, fontWeight = FontWeight.Medium)
    }
}
