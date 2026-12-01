# PerfLab - Android Performance Profiling (Project 32)

PerfLab is a performance monitoring library and demo app for Android, written in Kotlin with Jetpack Compose.

## Features
- **Frame monitor:** FPS and dropped-frame detection with `Choreographer.FrameCallback`
- **Memory tracker:** heap usage and system memory with `Runtime` and `ActivityManager`
- **Method profiler:** times code blocks and adds custom trace sections (`android.os.Trace`)
- **Network analyzer:** OkHttp interceptor that records status code and latency per request
- **Performance budgets:** metrics turn red when they pass a limit (FPS, dropped frames, heap %, method time, latency)

## Architecture
- `perflib/`: the monitoring library (`FrameMonitor`, `MemoryTracker`, `MethodProfiler`, `NetworkAnalyzer`)
- `ui/theme/`: Compose dashboard screen
- MVVM-style separation: the library collects metrics, the UI only displays them

## Requirements
- Android Studio, Kotlin, min SDK 26
- Internet permission (for the network analyzer)

## How to run
1. Open the project in Android Studio and sync Gradle.
2. Select the `app` configuration and an emulator or device.
3. Click Run. Tap "Run method tests" and "Run network tests".

## Tests
Unit tests in `app/src/test` cover `MethodProfiler`. Run them by right-clicking `MethodProfilerTest` → Run.

## Results (emulator)
- FPS: about 60
- Sorting 200k numbers on the main thread: about 250-300 ms, which causes dropped frames
- Network: first requests about 200-450 ms, later requests about 60-120 ms because connections are reused

## Limitations
Measurements on the emulator are less accurate than on a real device.

## Author
Zakia Mohamud