# ADR-0001: Application stack and build toolchain

- **Status:** Accepted
- **Date:** 2026-12-08
- **Deciders:** t4ngentt

## Context

Chiu is a personal, local-only Android finance app. Development happens on a headless
Codespace (2 vCPU, 8 GB RAM, 32 GB root volume) and final UI testing happens on a
separate machine with Android Studio and a GPU. Builds must run from the command line,
and the app must support native biometrics, a home-screen widget, and future SMS parsing.

## Options considered

1. **Native Android (Kotlin + Jetpack Compose).** Native access to biometrics, Glance
   widgets, and SMS; one codebase; standard tooling.
2. **Flutter.** One cross-platform codebase and a reference implementation (Sure's mobile
   app), but widget/SMS work still needs platform code, and the team is not using Dart.
3. **Web/PWA wrapped with Capacitor.** Fastest visual iteration, but weak native
   integration, a wrapper tax, and a second runtime.

## Decision

Use **native Android** with Kotlin and Jetpack Compose.

- AGP **9.0.1**, Gradle wrapper **9.1.0**, Kotlin **2.3.20**, JDK **21**.
- `compileSdk` / `targetSdk` **36** until AGP supports SDK 37 (AGP 9.0.1 is tested only
  through 36.1; the generated template's `37` fails with `android-37 not found`).
- Compose BOM **2026.03.01**, Material 3, Navigation 3.
- Planned and approved for later phases: Hilt (KSP) for DI, Room for storage, DataStore
  for preferences, Vico for charts, Robolectric + Roborazzi for headless tests.
- On this development machine the Android SDK lives in `/tmp/android-sdk` and the Gradle
  cache in `/tmp/gradle`, because the repository volume has limited free space.
  `local.properties` is machine-specific and never committed.

## Consequences

- Every requested native feature is first-class; no wrapper tax.
- SDK 36 is a deliberate, temporary ceiling. Bump to 37 when a stable AGP supports it.
- The Codespace cannot run an emulator comfortably. Visual verification uses
  `android preview` / Roborazzi screenshots, and device testing moves to the GPU machine.
- If desktop support is ever wanted, keep domain and data layers pure Kotlin so a Compose
  Multiplatform client can reuse them.
