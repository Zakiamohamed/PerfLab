# PerfLab - Android Performance Profiling (Project 32)

PerfLab is a performance monitoring library and demo app for Android, written in Kotlin with Jetpack Compose and Room.

## Features
- **Frame monitor:** FPS and dropped-frame detection with `Choreographer.FrameCallback`
- **Memory tracker:** heap usage and system memory with `Runtime` and `ActivityManager`
- **Method profiler:** times code blocks and adds custom trace sections (`android.os.Trace`)
- **Network analyzer:** OkHttp interceptor that records status code and latency per request
- **Performance budgets:** metrics turn red when they pass a limit (FPS, dropped frames, heap %, method time, latency)
- **Reports:** save test runs in a Room database and review them later
- **Automated performance tests:** unit tests fail when code goes over its budget

## Architecture
- `perflib/`: the monitoring library (`FrameMonitor`, `MemoryTracker`, `MethodProfiler`, `NetworkAnalyzer`, `PerformanceBudget`)
- `data/`: Room database (`TestRun`, `TestRunDao`, `AppDatabase`)
- `ui/theme/`: Compose screens (`DashboardScreen`, `ReportsScreen`) and theme
- `MainActivity`: bottom navigation between Dashboard and Reports
- The library collects metrics and the UI only displays them

## User guide
1. Open the app. The **Dashboard** shows live FPS, dropped frames, and heap usage.
2. Tap **Run method tests** to time a sort and a loop. Results over 300 ms turn red.
3. Tap **Run network tests** to time requests to three websites (needs internet).
4. Tap **Save report** to store the current run.
5. Open the **Reports** tab to see saved runs. **Clear all** deletes them.

The header shows how many budget violations there are.

| Budget | Limit |
|---|---|
| FPS | at least 50 |
| Dropped frames | at most 60 |
| Heap | at most 80% |
| Method time | at most 300 ms |
| Network latency | at most 300 ms |

## Requirements
- Android Studio, Kotlin, min SDK 26
- Internet permission (for the network analyzer)

## How to run
1. Open the project in Android Studio and sync Gradle.
2. Select the `app` configuration and an emulator or device.
3. Click Run.

## Tests
Unit tests are in `app/src/test`:
- `MethodProfilerTest`: result and timing recording
- `PerformanceBudgetTest`: budget checks and an automated performance test
- `NetworkAnalyzerTest`: uses MockWebServer, no internet needed

Run them by right-clicking a test class and choosing Run.

## Results
See [ANALYSIS.md](ANALYSIS.md) for the full analysis, including the emulator vs. Samsung Galaxy Tab S6 Lite comparison.

Summary: sorting 200k numbers took about 160-420 ms on the emulator and about 530-760 ms on the tablet, which shows that emulator results are optimistic.

## Limitations
Emulator measurements are less accurate than on a real device. Network results depend on the connection.

## Screenshots
| Dashboard | Budget alerts |
|---|---|
| ![Dashboard](screenshots/dashboard_png.png) | ![Budget alerts](screenshots/method_png.png) |

| Network analyzer | Reports |
|---|---|
| ![Network](screenshots/network_png.png) | ![Reports](screenshots/reports_png.png) |

### Samsung Galaxy Tab S6 Lite
![Tablet dashboard](screenshots/tabletdashboard_png.jpg)
![Tablet reports](screenshots/Tabletreport_png.jpg)

### Unit tests
![Tests passed](screenshots/tests-passed.png)

## Author
Zakia Mohamud