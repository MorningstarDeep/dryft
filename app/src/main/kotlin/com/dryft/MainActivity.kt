package com.dryft

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.dryft.core.designsystem.theme.DryftTheme
import com.dryft.ui.DryftApp
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge() // the value-glow fills behind the system bars
        super.onCreate(savedInstanceState)
        setContent {
            DryftTheme { DryftApp() }
        }
    }
}
