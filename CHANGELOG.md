# Changelog

All notable changes to this project are documented here.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Added
- Phase 0: Android project scaffold (Kotlin, Jetpack Compose, Material 3, Navigation 3).
- Gradle version catalog and pinned wrapper (AGP 9.0.1, Gradle 9.1.0, Kotlin 2.3.20).
- CI workflow configuration (build, unit tests, lint, APK artifact); pending GitHub
  `workflow` token scope.
- Stack ADR and repository/build documentation.

### Security
- Disabled cloud backup and device transfer; financial data stays on device.
