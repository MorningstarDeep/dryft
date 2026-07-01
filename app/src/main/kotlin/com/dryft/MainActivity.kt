package com.dryft

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.material3.MaterialTheme
import com.dryft.debug.DebugLedgerScreen
import com.dryft.debug.DebugViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val vm: DebugViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme { DebugLedgerScreen(vm) } }
    }

    override fun onResume() {
        super.onResume()
        vm.refresh() // re-check Usage Access + self-heal after returning from Settings / app switch
    }
}
