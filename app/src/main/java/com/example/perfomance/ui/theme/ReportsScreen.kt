package com.example.perfomance.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.perfomance.data.TestRunDao
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ReportsScreen(dao: TestRunDao, modifier: Modifier = Modifier) {
    val runs by remember { dao.getAll() }.collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    val format = remember { SimpleDateFormat("dd MMM, HH:mm:ss", Locale.getDefault()) }

    Column(modifier.padding(horizontal = 16.dp)) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Reports (${runs.size})",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF5B4BDB)
            )
            Button(onClick = { scope.launch { dao.clear() } }) { Text("Clear all") }
        }

        if (runs.isEmpty()) {
            Text("No reports yet. Tap \"Save report\" on the Dashboard.", color = Color.Gray)
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(runs) { run ->
                val bad = run.violations > 0
                val statusColor = if (bad) Color(0xFFE5484D) else Color(0xFF2E7D32)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(format.format(Date(run.timestamp)), fontWeight = FontWeight.Bold)
                            Box(
                                Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(statusColor.copy(alpha = 0.12f))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    if (bad) "${run.violations} violation(s)" else "Within budget",
                                    color = statusColor,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Text("FPS ${run.fps}  •  Dropped frames ${run.droppedFrames}")
                        Text("Heap ${run.heapMb} MB (${run.heapPercent}%)")
                        Text("Slowest method ${"%.1f".format(run.slowestMethodMs)} ms")
                        Text("Network average ${run.avgLatencyMs} ms")
                    }
                }
            }
        }
    }
}