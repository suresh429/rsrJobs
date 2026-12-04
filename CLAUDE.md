# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

This is a native Android app (Java) — not Flutter, despite the directory location. It is a job listing platform with separate admin and user flows. App ID: `com.suresh.rsr`, targeting SDK 33, min SDK 24.

## Build Commands

```bash
# Build debug APK
./gradlew assembleDebug

# Build release APK
./gradlew assembleRelease

# Run unit tests
./gradlew test

# Run instrumented tests (requires connected device/emulator)
./gradlew connectedAndroidTest

# Run lint checks
./gradlew lint

# Clean build artifacts
./gradlew clean
```

Gradle wrapper version: 6.1.1. Android Gradle Plugin: 4.0.1. Build Tools: 30.0.1.

## Architecture

**Activity-based** UI with no MVVM/MVP pattern. Each screen is an Activity.

### App Flow
- **SplashActivity** → launcher entry point
- **Admin flow**: `LoginActivity` → `MainActivity` (job list mgmt) → `UploadActivity` (post jobs) → `UserLeadsActivity` (view leads) → `ProfileActivity`
- **User flow**: `HomeActivity` (browse jobs, apply)

### Package Structure (`com.suresh.rsr`)
| Package | Purpose |
|---|---|
| `admin/` | Admin-only Activities (login, dashboard, upload) |
| `adapters/` | RecyclerView adapters (`AdminAdapter`, `UserAdapter`, `LeadsAdapter`) |
| `model/` | Firebase POJO models (`Upload`, `UserLeads`) — annotated with `@IgnoreExtraProperties` |
| `reciever/` | `ConnectivityReceiver` — monitors network state app-wide |
| `interfaces/` | `OnRecyclerViewItemClickListener` — click callback pattern for adapters |
| `singleton/` | `AppController` — custom Application class, registers connectivity receiver |
| root | `HomeActivity`, `SplashActivity`, `Constants` |

### Firebase Integration
- **Realtime Database**: `uploads` node (job posts), `userLeads` node (applications)
- **Firebase Auth**: Admin authentication via `LoginActivity`
- **Firebase Storage**: Job-related file uploads under `uploads/`
- Firebase paths are centralized in `Constants.java`

### Key Libraries
- **Glide 4.11.0** — image loading/caching
- **ButterKnife 10.2.1** — view binding (`@BindView`, `ButterKnife.bind(this)`)
- **Material Components 1.2.1** — UI widgets (BottomSheet, SwipeRefreshLayout, FAB)

## Configuration Notes

- Release signing is configured in `app/build.gradle` — keystore path currently points to `D:\rsrproject\jks\` (Windows path; update `local.properties` or build.gradle if building on a different machine)
- `google-services.json` contains Firebase credentials — do not commit changes to this file without intent
- `android.useAndroidX=true` and `android.enableJetifier=true` are set in `gradle.properties`
- ProGuard/minification is **disabled** for release builds
