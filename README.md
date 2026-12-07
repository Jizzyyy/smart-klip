# Smart Klip

[![Latest Release](https://img.shields.io/github/v/release/Jizzyyy/smart-klip?style=flat-square&color=111111)](https://github.com/Jizzyyy/smart-klip/releases/latest)
[![Android CI](https://github.com/Jizzyyy/smart-klip/actions/workflows/ci.yml/badge.svg)](https://github.com/Jizzyyy/smart-klip/actions/workflows/ci.yml)

An **offline-first, adaptive Android Bookmark & Read-It-Later** app built with **Kotlin** and **Jetpack Compose**, crafted with a **Warm Minimalism + Soft Glassmorphism** aesthetic.

## Download APK

Unduh APK versi terbaru langsung dari halaman **GitHub Releases**:

- **[Download Smart Klip APK (Latest Release)](https://github.com/Jizzyyy/smart-klip/releases/latest)** — Android 8.0 (API 26)+

> **Cara install:** Download file `.apk` dari bagian *Assets* pada rilis terbaru, lalu buka file tersebut di perangkat Android kamu (izinkan *Install unknown apps* jika diminta).

---

## Highlights

- **Warm Minimalism + Adaptive Glass Budget**
  - Light (*Warm Alabaster* `#F4F3F0` + *Obsidian* `#111111`) and Dark (*Warm Charcoal* `#121211`) themes.
  - Real-time `RenderEffect` blur via **Haze** restricted strictly to floating navigation chrome on Android 12+, with automatic frosted fallback on Android 8–11, Power Save mode, or user-toggled *Reduce Glass Blur*.
  - List cards use pure **Tonal Separation** (`#FFFFFF` on `#F4F3F0`) for smooth 60–120 FPS scrolling.
- **Responsive Across All Screens**
  - Uses `WindowSizeClass` (`Compact` Floating Glass Bottom Bar + 2 columns → `Medium` NavigationRail + 3 columns → `Expanded` NavigationRail + 4 columns) with full `enableEdgeToEdge()` inset handling.
- **Offline-First & Zero-Friction Capture**
  - **Android Share Sheet Receiver** (`ShareReceiverActivity`) saves links from Chrome, YouTube, X, or any app in `<150ms` without leaving the source app.
  - **Room + FTS4** sub-10ms full-text search across titles, descriptions, domains, URLs, and personal notes, paired with **Paging 3** (`pageSize = 25`, `maxSize = 150`).
  - **WorkManager (`@HiltWorker`)** fetches OpenGraph metadata, favicons, and clean offline reader text in the background with a **512 KB streaming cap** in Ktor + Jsoup to prevent OOM.
- **Portability & Privacy**
  - Automatic tracking parameter stripping (`utm_*`, `fbclid`, `gclid`, etc.) controlled via **Jetpack DataStore**.
  - **Storage Access Framework (SAF)** export & import in **JSON** and **Netscape Bookmark HTML** formats (compatible with Chrome, Firefox, and Safari).
- **Engineering Quality Gates**
  - **Ktlint**, **Detekt** (`maxIssues: 0`), **Android Lint** (`UnusedResources` / `UnusedIds` as errors), **LeakCanary** (debug), **Coil 3** bounded caches (20% RAM / 150 MB disk), **ProfileInstaller**, and **R8 Full Mode**.

---

## Multi-Module Architecture

```mermaid
flowchart TD
    App[":app (MainActivity, ShareReceiverActivity, Hilt Root, Coil Config)"]

    subgraph Features
        Home[":feature:home"]
        QuickSave[":feature:quicksave"]
        Collections[":feature:collections"]
        Detail[":feature:detail"]
        Settings[":feature:settings"]
    end

    subgraph Core
        Domain[":core:domain"]
        Data[":core:data"]
        Database[":core:database"]
        Network[":core:network"]
        DataStore[":core:datastore"]
        Design[":core:designsystem"]
        Model[":core:model"]
    end

    App --> Features
    App --> Data
    App --> DataStore
    App --> Design
    Features --> Domain
    Features --> Design
    Features --> Model
    QuickSave --> DataStore
    Settings --> DataStore
    Data --> Domain
    Data --> Database
    Data --> Network
    Database --> Model
    Network --> Model
    Domain --> Model
```

---

## Local Verification & Build Commands

Run all quality gates, unit tests, and debug/release builds:

```bash
./gradlew ktlintCheck detekt lintDebug testDebugUnitTest test assembleDebug assembleRelease
```

To generate Compose Compiler stability & skippability reports:

```bash
./gradlew assembleRelease -Psmartklip.composeMetrics=true
```
