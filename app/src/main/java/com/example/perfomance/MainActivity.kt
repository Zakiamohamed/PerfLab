package com.example.perfomance

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.lifecycleScope
import com.example.perfomance.data.AppDatabase
import com.example.perfomance.perflib.FrameMonitor
import com.example.perfomance.perflib.MemoryTracker
import com.example.perfomance.ui.theme.DashboardScreen
import com.example.perfomance.ui.theme.DashboardState
import com.example.perfomance.ui.theme.PerfomanceTheme
import com.example.perfomance.ui.theme.ReportsScreen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val monitor = FrameMonitor()
    private val memory by lazy { MemoryTracker(this) }
    private val dao by lazy { AppDatabase.get(this).testRunDao() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        monitor.start()
        setContent {
            PerfomanceTheme {
                var tab by remember { mutableIntStateOf(0) }
                val state = remember { DashboardState() }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = MaterialTheme.colorScheme.background,
                    bottomBar = {
                        NavigationBar(containerColor = Color.White) {
                            NavigationBarItem(
                                selected = tab == 0,
                                onClick = { tab = 0 },
                                icon = { Text("📊") },
                                label = { Text("Dashboard") }
                            )
                            NavigationBarItem(
                                selected = tab == 1,
                                onClick = { tab = 1 },
                                icon = { Text("📋") },
                                label = { Text("Reports") }
                            )
                        }
                    }
                ) { innerPadding ->
                    if (tab == 0) {
                        DashboardScreen(
                            monitor = monitor,
                            memory = memory,
                            state = state,
                            onSave = { run ->
                                lifecycleScope.launch(Dispatchers.IO) { dao.insert(run) }
                            },
                            modifier = Modifier.padding(innerPadding)
                        )
                    } else {
                        ReportsScreen(
                            dao = dao,
                            modifier = Modifier.padding(innerPadding)
                        )
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        monitor.stop()
        super.onDestroy()
    }
}