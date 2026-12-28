# Development Guide

## Environment Baseline
Verified in this workspace:
- **JDK:** OpenJDK 21.0.13.1 (Temurin 21)
- **Gradle:** 9.3.1
- **AGP:** 9.1.1 (built-in Kotlin support)
- **Kotlin Plugin:** 2.4.21
- **Compose BOM:** 2026.06.01
- **KSP:** 2.3.14
- **SDK Targets:** `minSdk = 24`, `compileSdk = 37`, `targetSdk = 37`
- **Application ID:** `com.aistudio.astraui.kqvxzp` (`namespace = "com.example"`)

## Common Commands
- Build debug APK: `./gradlew :app:assembleDebug`
- Run unit tests: `./gradlew :app:testDebugUnitTest`

## Working Rules
- Implement phases incrementally; never claim privileged System UI or AOSP changes inside ordinary app code.
- Keep all interactive touch targets at least `48.dp × 48.dp`.
- Keep all preferences persisted via `PreferencesRepository` (DataStore).
- Do not commit API keys or secrets; do not create `local.properties`.
