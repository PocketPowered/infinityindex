package com.wongislandd.infinityindex

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material.MaterialTheme
import androidx.compose.ui.Modifier
import com.wongislandd.infinityindex.ui.MarvelTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MarvelTheme {
                InfinityIndexApp(
                    modifier = Modifier
                        .background(MaterialTheme.colors.surface)
                        .safeDrawingPadding()
                )
            }
        }
    }
}