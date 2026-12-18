# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

Native Android app written in **Kotlin with Jetpack Compose**. Multi-role recruitment management platform (Admin, Employee, Candidate). App ID: `com.suresh.rsr`, compileSdk/targetSdk 37, minSdk 24, versionCode 11, versionName 4.0.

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

# Deploy Cloud Functions
cd functions && npm install && firebase deploy --only functions
```

Gradle wrapper: 7.x. Android Gradle Plugin: 8.x. Java 17. Compose compiler extension: 1.5.8.

## Architecture

**Single-Activity + Jetpack Compose + MVVM**. `MainActivity` hosts a single `NavHost`; all screens are `@Composable` functions backed by `ViewModel`s that expose `StateFlow`.

### Role-Based App Flow

The app has three user roles stored in `users/{uid}.role`:

| Role | Shell | Entry Point |
|---|---|---|
| `admin` | `AdminShellScreen` | `SplashViewModel` → `NavRoutes.AdminShell` |
| `employee` | `EmployeeShellScreen` | `SplashViewModel` → `NavRoutes.EmployeeShell` |
| `candidate` | `CandidateMainScreen` | `SplashViewModel` → `NavRoutes.CandidateMain` |
| Guest | `UserMainScreen` | No auth → `NavRoutes.UserMain` |

Backward-compat: existing admin accounts without a role doc get one auto-created (`role = "admin"`) in `SplashViewModel` and `LoginViewModel`.

### Navigation

Defined in `ui/navigation/`:
- `NavRoutes` — sealed class with route strings + `fun route(arg)` helpers for parameterized routes
- `AppNavigation` — `NavHost` wiring all routes to composables

### Package Structure (`com.suresh.rsr`)

| Package | Purpose |
|---|---|
| `ui/admin/` | Admin: `login/`, `main/`, `upload/`, `leads/`, `profile/`, `enquiries/`, `employees/`; `AdminShellScreen` |
| `ui/employee/` | Employee: `EmployeeShellScreen`, `EmployeeDashboardScreen`, `EmployeeApplicantsScreen`, `ScheduleInterviewScreen` + VMs |
| `ui/candidate/` | Candidate: `CandidateMainScreen`, `MyApplicationsScreen` + VMs |
| `ui/auth/` | `CandidateAuthScreen` — login/register for candidates |
| `ui/job/` | `JobDetailScreen` — full job detail + Apply Now |
| `ui/apply/` | `ResumeFormScreen` — 10-field job application form |
| `ui/main/` | `UserMainScreen` — guest-facing bottom nav shell |
| `ui/home/` | `HomeScreen` — job list (paged); cards navigate to JobDetail |
| `ui/services/` | `ServicesScreen` + VM |
| `ui/about/` | `AboutScreen` |
| `ui/splash/` | `SplashScreen` + `SplashViewModel` (role-based routing) |
| `ui/navigation/` | `NavRoutes`, `AppNavigation` |
| `ui/components/` | Shared: `GradientTopBar`, `GradientButton`, `ShimmerJobCard`, `EmptyStateBox`, `InternetBanner`, `AppUpdateSheet`, `appFieldColors` |
| `ui/theme/` | Material3 theme: `Color`, `Type`, `Theme` |
| `data/model/` | `Job`, `Upload` (legacy), `Employee`, `Application`, `Interview`, `UserProfile`, `UserLeads`, `ServiceEnquiry` |
| `data/paging/` | `JobsPagingSource<Job>` — cursor pagination |
| `data/` | `JobsRefreshBus` — `SharedFlow` for paging refresh |
| `receiver/` | `ConnectivityReceiver` |
| `singleton/` | `AppController` |
| root | `MainActivity`, `AppUpdateViewModel`, `Constants` |

### Firebase Integration
- **Cloud Firestore**: `jobs`, `applications`, `employees`, `users`, `candidates`, `interviews`, `notifications`, `leads`, `service_enquiries`, `config` — all names in `Constants.kt`
- **Firebase Auth**: All three user roles sign in via email/password; employee accounts created server-side via Cloud Function to avoid signing admin out
- **Firebase Functions**: `createEmployee` (Node.js, Admin SDK), `expireJobs` (scheduled daily), `sendNotification` (FCM); source in `/functions/`
- **Firebase Storage**: Job images under `uploads/`, resumes under `resumes/{uid}/`
- **FCM**: Notifications sent via `sendNotification` Cloud Function

### Key Libraries
- **Jetpack Compose BOM 2024.09.03** + Material3 — all UI
- **Navigation Compose 2.7.7** — single-activity navigation
- **Coil 2.5.0** — image loading in Compose
- **Firebase BOM 33.7.0** — firestore, storage, auth, functions, messaging
- **Kotlin Coroutines 1.7.3** — async Firebase calls via `viewModelScope.launch` + `await()`
- **Paging 3 (3.3.2)** — cursor-based Firestore pagination on job lists

### State Pattern
- **Job lists** (`HomeScreen`, `AdminMainScreen`): `Flow<PagingData<Job>>` via `collectAsLazyPagingItems()`. `JobsPagingSource` accepts a filtered Firestore `Query`.
- **Role-scoped lists**: Employee applicants, candidate applications — `StateFlow<List<T>>` with one-shot Firestore fetch.
- **UploadViewModel**: writes full `Job` model (superset of `Upload`). Legacy `Upload` Firestore docs still deserialize as `Job` because new fields default to null/0.
- **Admin delete flow**: `AdminViewModel.deleteJob()` emits on `jobDeleted: SharedFlow<Unit>`; screen calls `jobs.refresh()`.
- **FLAG_SECURE**: Applied via `DisposableEffect` in `EmployeeApplicantsScreen`, `ScheduleInterviewScreen`, `JobDetailScreen`, `ResumeFormScreen`, `MyApplicationsScreen`.

### Firestore Schema (key collections)

```
users/{uid}
  role: "admin" | "employee" | "candidate"
  fcmToken: String (optional, for push notifications)

employees/{uid}
  name, email, phone, employeeId: String
  status: "active" | "inactive"
  createdAt, createdBy: Long/String
  totalJobsCreated, activeJobs, totalApplicationsReceived: Long

jobs/{docId}  — superset of Upload; legacy docs deserialize with null new fields
  jobType, jobTitle, jobCategory, companyName: String
  location, description, employmentType: String
  salaryMin, salaryMax: Long?
  qualification, experience: String
  skills: List<String>
  vacancies: Int
  interviewDate, applicationDeadline: Long?
  interviewTime, interviewAddress: String
  status: "active" | "inactive" | "expired"
  count, createdAt, updatedAt: Long
  createdByEmployeeId, createdByEmployeeName: String
  totalApplications, pendingApplications, interviewScheduled, interviewCompleted, rejectedApplications: Long

applications/{docId}
  candidateId, jobId, ownerEmployeeId, jobTitle, companyName: String
  name, age, gender, qualification, experience, address, phone, whatsapp, email, otherDetails: String
  resumeUrl: String
  status: "applied" | "under_review" | "interview_scheduled" | "interview_completed" | "selected" | "rejected"
  appliedAt, updatedAt: Long
  interviewDate: Long?
  interviewTime, interviewVenue, interviewAddress: String

interviews/{docId}
  applicationId, jobId, candidateId, employeeId: String
  candidateName, jobTitle: String
  interviewDate: Long
  interviewTime, venue, address: String
  status: "scheduled" | "completed" | "cancelled"
```

## Configuration Notes

- Release signing is configured in `app/build.gradle` with a local keystore at `jks/rsrcounsultancy.jks` — path is machine-specific
- `google-services.json` contains Firebase credentials — do not commit unintended changes
- `android.useAndroidX=true` and `android.enableJetifier=true` in `gradle.properties`
- ProGuard/minification is **enabled** for release builds (`minifyEnabled true`, `shrinkResources true`)
- Cloud Functions must be deployed before employee creation works: `firebase deploy --only functions`
- Firestore indexes in `firestore.indexes.json` must be deployed: `firebase deploy --only firestore:indexes`
