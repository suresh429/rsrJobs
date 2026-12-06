# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

Native Android app written in **Kotlin with Jetpack Compose**. Job listing platform with separate admin and user flows. App ID: `com.suresh.rsr`, compileSdk/targetSdk 35, minSdk 24, versionName 3.0.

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

Gradle wrapper: 7.x. Android Gradle Plugin: 8.x. Java 17. Compose compiler extension: 1.5.8.

## Architecture

**Single-Activity + Jetpack Compose + MVVM**. `MainActivity` hosts a single `NavHost`; all screens are `@Composable` functions backed by `ViewModel`s that expose `StateFlow`.

### Navigation

Defined in `ui/navigation/`:
- `NavRoutes` — sealed class with route strings: `splash`, `home`, `login`, `admin_main`, `user_leads`, `profile`
- `AppNavigation` — `NavHost` wiring routes to screen composables

### App Flow
- **Splash** → checks auth state → routes to `Home` (user) or `AdminMain` (admin)
- **User flow**: `HomeScreen` — browse and apply for jobs
- **Admin flow**: `AdminMainScreen` → `UploadScreen` (post/edit jobs) → `UserLeadsScreen` (view applicants) → `ProfileScreen`

### Package Structure (`com.suresh.rsr`)
| Package | Purpose |
|---|---|
| `ui/admin/` | Admin screens: `login/`, `main/`, `upload/`, `leads/`, `profile/` |
| `ui/home/` | User-facing job browsing screen |
| `ui/splash/` | Splash/auth-check screen |
| `ui/navigation/` | `NavRoutes`, `AppNavigation` |
| `ui/components/` | Shared composables: `GradientTopBar`, `GradientButton`, `ShimmerJobCard` |
| `ui/theme/` | Material3 theme: `Color`, `Type`, `Theme` (`RsrJobsTheme`) |
| `data/model/` | Firebase POJO data classes: `Upload`, `UserLeads` |
| `receiver/` | `ConnectivityReceiver` — monitors network state |
| `singleton/` | `AppController` — custom Application class |
| root | `MainActivity`, `Constants` |

Each feature package follows the pattern: `XxxScreen.kt` (composable) + `XxxViewModel.kt` (StateFlow-based state).

### Firebase Integration
- **Cloud Firestore**: `jobs` collection (job posts), `leads` collection (applications) — collection names in `Constants.kt`
- **Firebase Auth**: Admin authentication
- **Firebase Storage**: Job images under `uploads/`
- ViewModels call Firebase directly using `kotlinx-coroutines-play-services` (`await()` on Tasks)

### Key Libraries
- **Jetpack Compose BOM 2024.09.03** + Material3 — all UI
- **Navigation Compose 2.7.7** — single-activity navigation
- **Coil 2.5.0** — image loading in Compose
- **Firebase BOM 33.7.0** — firestore, storage, auth
- **Kotlin Coroutines 1.7.3** — async Firebase calls via `viewModelScope.launch` + `await()`
- **Paging 3 (3.3.2)** — cursor-based Firestore pagination on job lists

### State Pattern
- **Job lists** (`HomeScreen`, `AdminMainScreen`): `Flow<PagingData<Upload>>` collected with `collectAsLazyPagingItems()`. Load states (`LoadState.Loading/Error/NotLoading`) drive shimmer, error, and empty-state UI. Append loading shows a spinner at the bottom of the list.
- **Leads list** (`UserLeadsScreen`): `StateFlow<List<UserLeads>>` with one-shot Firestore fetch; `deleteLead` updates the in-memory list immediately.
- **Upload ViewModel**: exposes `isUploading`, `uploadProgress`, `uploadSuccess`, `uploadError` as `StateFlow`s. One-time events reset via `resetSuccess()` / `clearError()`.
- **Admin delete flow**: `AdminViewModel.deleteJob()` emits on `jobDeleted: SharedFlow<Unit>`; the screen collects this to call `jobs.refresh()`.

### Pagination Architecture
`data/paging/JobsPagingSource.kt` implements `PagingSource<DocumentSnapshot, Upload>` using Firestore cursor-based pagination (`startAfter(lastDocument).limit(pageSize)`). Both `HomeViewModel` and `AdminViewModel` create a `Pager` with `pageSize = 20` ordered by `createdAt DESC`. `createdAt` (epoch millis, `Long`) is set at write time in `UploadViewModel`.

### Firestore Schema
```
jobs/{docId}
  jobType: String
  description: String
  currentDate: String     // display-formatted date
  url: String             // Firebase Storage download URL
  count: Long             // view count — incremented via FieldValue.increment(1)
  createdAt: Long         // epoch millis, used for ordering

leads/{docId}
  name, email, phone: String
  jobType, description: String
  date: String
  image: String
  reviewMsg: String
  createdAt: Long
```
`@DocumentId` on `Upload.id` and `UserLeads.id` auto-populates the document ID on read; the field is excluded from Firestore writes.

## Configuration Notes

- Release signing is commented out in `app/build.gradle` — configure keystore path locally before building release
- `google-services.json` contains Firebase credentials — do not commit unintended changes
- `android.useAndroidX=true` and `android.enableJetifier=true` in `gradle.properties`
- ProGuard/minification is **disabled** for release builds
