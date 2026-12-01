package com.example.perfomance.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.perfomance.data.TestRun
import com.example.perfomance.perflib.FrameMonitor
import com.example.perfomance.perflib.MemoryTracker
import com.example.perfomance.perflib.MethodProfiler
import com.example.perfomance.perflib.MethodRecord
import com.example.perfomance.perflib.NetworkAnalyzer
import com.example.perfomance.perflib.NetworkRecord
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.random.Random

private const val MIN_FPS = 50
private const val MAX_DROPPED_FRAMES = 60
private const val MAX_HEAP_PERCENT = 80
private const val MAX_METHOD_MS = 300.0
private const val MAX_LATENCY_MS = 300L

private val Blue = Color(0xFF3F7CF4)
private val Purple = Color(0xFF5B4BDB)
private val Bad = Color(0xFFE5484D)
private val Good = Color(0xFF2E7D32)

// Keeps results alive when switching between tabs
class DashboardState {
    val profiler = MethodProfiler()
    val network = NetworkAnalyzer()
    var results by mutableStateOf(listOf<MethodRecord>())
    var netResults by mutableStateOf(listOf<NetworkRecord>())
    var avgLatency by mutableLongStateOf(0L)
}

@Composable
private fun Tile(
    title: String,
    value: String,
    limit: String,
    bad: Boolean,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(Modifier.padding(14.dp)) {
            Text(title, fontSize = 12.sp, color = Color.Gray)
            Text(
                value,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = if (bad) Bad else Purple
            )
            Text(limit, fontSize = 11.sp, color = if (bad) Bad else Color.Gray)
        }
    }
}

@Composable
private fun Section(title: String, content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Purple)
            Spacer(Modifier.height(8.dp))
            content()
        }
    }
}

@Composable
private fun RowItem(label: String, value: String, bad: Boolean) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = if (bad) Bad else Color(0xFF1C1B2E))
        Text(value, fontWeight = FontWeight.Bold, color = if (bad) Bad else Good)
    }
}

@Composable
fun DashboardScreen(
    monitor: FrameMonitor,
    memory: MemoryTracker,
    state: DashboardState,
    onSave: (TestRun) -> Unit,
    modifier: Modifier = Modifier
) {
    var fps by remember { mutableIntStateOf(0) }
    var dropped by remember { mutableIntStateOf(0) }
    var heap by remember { mutableLongStateOf(0L) }
    var maxHeap by remember { mutableLongStateOf(1L) }
    var savedCount by remember { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        while (true) {
            fps = monitor.fps
            dropped = monitor.droppedFrames
            heap = memory.usedHeapMb()
            maxHeap = memory.maxHeapMb()
            delay(500)
        }
    }

    val heapPercent = if (maxHeap > 0) (heap * 100 / maxHeap).toInt() else 0
    val violations = listOf(
        fps in 1 until MIN_FPS,
        dropped > MAX_DROPPED_FRAMES,
        heapPercent > MAX_HEAP_PERCENT,
        state.results.any { it.durationMs > MAX_METHOD_MS },
        state.avgLatency > MAX_LATENCY_MS
    ).count { it }

    Column(
        modifier
            .padding(horizontal = 16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.horizontalGradient(
                        if (violations == 0) listOf(Blue, Purple)
                        else listOf(Color(0xFFE5484D), Color(0xFF9B3DDB))
                    )
                )
                .padding(20.dp)
        ) {
            Column {
                Text("PerfLab", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                Text("Performance dashboard", color = Color.White.copy(alpha = 0.8f))
                Spacer(Modifier.height(10.dp))
                Text(
                    if (violations == 0) "✅ All metrics within budget"
                    else "⚠ $violations budget violation(s)",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Tile("FPS", "$fps", "min $MIN_FPS", fps in 1 until MIN_FPS, Modifier.weight(1f))
            Tile("Dropped", "$dropped", "max $MAX_DROPPED_FRAMES", dropped > MAX_DROPPED_FRAMES, Modifier.weight(1f))
            Tile("Heap", "$heapPercent%", "$heap / $maxHeap MB", heapPercent > MAX_HEAP_PERCENT, Modifier.weight(1f))
        }

        Section("Method profiler") {
            Button(onClick = {
                state.profiler.measure("Sort 200k numbers") {
                    List(200_000) { Random.nextInt() }.sorted()
                }
                state.profiler.measure("Sum loop 5M") {
                    var s = 0L
                    for (i in 1..5_000_000) s += i % 7
                    s
                }
                state.results = state.profiler.records.takeLast(6)
            }) {
                Text("Run method tests")
            }
            Spacer(Modifier.height(6.dp))
            state.results.forEach {
                RowItem(it.name, "%.1f ms".format(it.durationMs), it.durationMs > MAX_METHOD_MS)
            }
        }

        Section("Network analyzer") {
            Button(onClick = {
                scope.launch {
                    withContext(Dispatchers.IO) {
                        try { state.network.get("https://www.google.com") } catch (_: Exception) {}
                        try { state.network.get("https://www.wikipedia.org") } catch (_: Exception) {}
                        try { state.network.get("https://example.com") } catch (_: Exception) {}
                    }
                    state.netResults = state.network.records.takeLast(6)
                    state.avgLatency = state.network.averageLatencyMs()
                }
            }) {
                Text("Run network tests")
            }
            Spacer(Modifier.height(6.dp))
            RowItem("Average", "${state.avgLatency} ms", state.avgLatency > MAX_LATENCY_MS)
            state.netResults.forEach {
                RowItem(
                    "${it.host} (${it.code})",
                    "${it.latencyMs} ms",
                    it.code !in 200..299 || it.latencyMs > MAX_LATENCY_MS
                )
            }
        }

        Button(
            onClick = {
                onSave(
                    TestRun(
                        timestamp = System.currentTimeMillis(),
                        fps = fps,
                        droppedFrames = dropped,
                        heapMb = heap,
                        heapPercent = heapPercent,
                        slowestMethodMs = state.results.maxOfOrNull { it.durationMs } ?: 0.0,
                        avgLatencyMs = state.avgLatency,
                        violations = violations
                    )
                )
                savedCount++
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Save report")
        }
        if (savedCount > 0) {
            Text("Saved $savedCount report(s). See the Reports tab.", color = Good)
        }
        Spacer(Modifier.height(8.dp))
    }
}