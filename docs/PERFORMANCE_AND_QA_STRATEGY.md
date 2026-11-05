# TRYON — Performance Optimization, Accessibility & QA Verification Strategy

## 1. Performance Engineering Targets & Implementation

| Metric | Target | iOS Implementation (`/ios`) | Android Implementation (`/android`) |
|--------|--------|-----------------------------|-------------------------------------|
| **Cold Start** | `< 2.0s` | Lightweight `LaunchView` without blocking network calls on init; async Keychain & cache warm-up via Swift Concurrency `Task.detached` | Deferred background initialization in `TryOnViewModel`; zero heavy reflection on main thread |
| **Warm Start** | `< 1.0s` | State restoration in `@MainActor` `TryOnAppViewModel` with in-memory `NSCache` | `StateFlow` retention across configuration changes |
| **Frame Rate** | `60–120 FPS` | Hardware-accelerated SwiftUI `Canvas` / clipped geometry for the Split-Curtain & Loupe slider | `@Immutable` / `@Stable` UI models, `graphicsLayer` transformations for zero-recomposition drag gestures |
| **Main-Thread Safety** | `0ms` blocking | All image downsampling (`CGImageSourceCreateThumbnailAtIndex`) and Vision pose requests run on background queues | All Bitmap decoding, EXIF normalization, and HTTP I/O run on `Dispatchers.IO` / `Dispatchers.Default` |

---

## 2. Universal Screen-Size & Accessibility Verification Matrix

Every screen in `/ios` and `/android` is engineered and tested against the following device classes and accessibility configurations to prevent **any UI overlap, clipping, or off-screen overflow**:

| Device Class | Diagonal (Inches) | Logical Viewport | Layout Behavior |
|--------------|-------------------|------------------|-----------------|
| **Compact Phone** (iPhone SE / small Android) | `4.7" – 5.4"` | `320×568` to `375×667` | `Compact` layout tier: `16pt/dp` horizontal margins, `46–48%` studio canvas height ratio, scrollable vertical stacks, compact 2-column garment grid (`min 135pt/dp`), collapsible studio controls |
| **Standard Phone** (iPhone 16 / Pixel 8 / Galaxy S24) | `6.1" – 6.3"` | `390×844` to `412×915` | `Regular` layout tier: `20pt/dp` margins, `54%` studio canvas height ratio, 2-column grid (`min 156pt/dp`) |
| **Large Flagship** (iPhone 16 Pro Max / S24 Ultra) | `6.7" – 6.9"` | `430×932` to `448×998` | `Expanded` layout tier: `24pt/dp` margins, `58%` studio canvas height ratio, generous editorial breathing room |
| **Foldables / Small Tablets** | `7.6"+` | `600dp+` width | Multi-column adaptive grid (`3–4 columns`), centered studio workspace with maximum width constraint (`640pt/dp`) |
| **Dynamic Type / Font Scale `1.35x–1.5x`** | All sizes | Scaled typography | Flexible vertical containers (`fixedSize(horizontal: false, vertical: true)` / `wrapContentHeight()`), `ViewThatFits` / `FlowRow` for chip bars |

---

## 3. Automated Testing & Profiling Commands

### 3.1 Backend Service & AI Pipeline Tests (`/backend`)
```powershell
cd c:\Users\samir.m\Desktop\AntigravityApps\TryOn\backend
pytest -v
```

### 3.2 iOS Native Package & Unit Tests (`/ios`)
On macOS with Xcode 16+:
```bash
cd ios
swift test
# Or open in Xcode for Simulator / Instruments Time Profiler & Allocations:
open Package.swift
```

### 3.3 Android Native Unit & Compose UI Tests (`/android`)
With Android SDK / JDK 17+:
```bash
cd android
./gradlew testDebugUnitTest
./gradlew connectedDebugAndroidTest
```

