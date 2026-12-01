# Performance Analysis - PerfLab

Environment: Android Studio emulator (Medium Phone, API 36), Kotlin + Compose.
Emulator results are less accurate than a real device.

## 1. Frame rendering
- Idle FPS stayed at about 60-61, which is within the 50 FPS budget.
- Running the "Sort 200k numbers" test on the main thread blocked the UI. Dropped frames rose from 9 to 68 in one run.
- Conclusion: heavy work on the main thread causes jank. It should run on a background thread.

## 2. Memory
- Heap usage was 5-17 MB out of a 192 MB limit (2-9%), far below the 80% budget.
- No memory growth was seen during the tests.

## 3. Method execution time
| Method | Typical time |
|---|---|
| Sort 200k numbers | about 160-420 ms |
| Sum loop 5M | about 5-55 ms |

- The sort test sometimes passes and sometimes exceeds the 300 ms budget. Timing varies from run to run because of the emulator's CPU scheduling and garbage collection.
- The first run of a method is often slower than later runs.

## 4. Network
- First requests to google.com, wikipedia.org and example.com took about 200-450 ms, because OkHttp has to open new connections.
- Later requests took about 50-120 ms, because connections were reused.
- On a slow connection the average reached 1088 ms and the budget alerts turned red.
- Wikipedia returned 403 until a User-Agent header was added to the request.

## 5. Budget alerts
Limits: FPS >= 50, dropped frames <= 60, heap <= 80%, method <= 300 ms, latency <= 300 ms.
Metrics outside the limit turn red, and the dashboard shows the number of violations.
Saved reports store each run in a Room database for comparison.

## 6. Testing
- Unit tests: MethodProfilerTest, PerformanceBudgetTest, NetworkAnalyzerTest (uses MockWebServer, no internet needed).
- An automated performance test fails if sorting 100k numbers goes over the budget.

## 7. Conclusions
- PerfLab detects jank, slow methods, and slow requests.
- Main-thread work should be moved to background threads.
- Connection reuse reduces network latency.
- A real-device comparison is the next step.

## 8. Emulator vs real device (Samsung Galaxy Tab S6 Lite)
| Metric | Emulator | Tablet |
|---|---|---|
| FPS | about 61 | 52-61 |
| Sort 200k numbers (slowest) | about 160-420 ms | 614-758 ms |
| Heap used | 10-17 MB of 192 MB | 12-19 MB of 256 MB |
| Network average | about 170-210 ms | 243-374 ms |
| Budget violations per saved run | 0-2 | 1-3 |

Observation: CPU-bound work (sorting 200k numbers) is about 2-3x slower on the tablet and always exceeded the 300 ms budget. FPS dropped below the 50 FPS budget more often, and the network average was higher, partly because of Wi-Fi instead of the computer's wired connection. Emulator results are therefore optimistic, and budgets should be tested on real hardware.

