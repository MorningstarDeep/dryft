package com.dusk

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.dusk.core.designsystem.theme.DuskTheme
import com.dusk.ui.DuskApp
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge() // the value-glow fills behind the system bars
        super.onCreate(savedInstanceState)
        setContent {
            DuskTheme { DuskApp() }
        }
    }
}
