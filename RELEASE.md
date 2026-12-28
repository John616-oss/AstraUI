# AstraUI `v1.0.0` — Release, Testing & Signing Guide

## Quality & Verification Suite
Run the full local JVM & Robolectric test suite (no emulator required):
```bash
./gradlew :app:testDebugUnitTest
```
Tests cover:
- **Unit tests (`AstraUnitTest`):** Preference defaults, System Integration readiness scoring, 12 Settings categories, 9 AOSP research pillars, and `AppLifecycleMonitor` trim-memory states.
- **Permission audit (`AstraSystemAndUiTest`):** Confirms `0` dangerous runtime permissions, no `QUERY_ALL_PACKAGES`, and no `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS`.
- **Device compatibility & Room DB:** Safe readout checks on `SystemInfoProvider` and in-memory Room persistence + 120-entry notification history pruning.
- **Compose UI & Accessibility:** Click interactions, `testTag` lookup, and `contentDescription` verification for controls, `AstraDynamicStatusPill`, and `AstraFloatingNavBar`.

## Performance & Memory Hygiene
- **Bounded icon cache:** `InstalledAppsRepository` limits decoded app icons with an in-memory `LruCache` (96 entries).
- **Bounded database history:** `NotificationHistoryDao.pruneOldEntries()` caps Room notification history at 120 rows.
- **Low GPU overhead:** Layered translucent alpha surfaces and hairline borders are used instead of heavy continuous blur passes for smooth rendering on **Samsung Galaxy A15 5G (`SM-A156E`)**.
- **Lifecycle safety:** `AstraApplication` forwards `onTrimMemory(...)` events to `AppLifecycleMonitor`, and activities refresh state only on `ON_RESUME` with no permanent foreground services.

## Release Signing (Secrets Only)
The Gradle release signing block reads credentials from environment variables (`KEYSTORE_PATH`, `STORE_PASSWORD`, `KEY_PASSWORD`) with key alias `upload`.
- Provide those values securely via **CI/GitHub Actions Secrets** or your local build environment (or export APK/AAB from the AI Studio menu).
- **Never** commit `.jks` keystores, passwords, or `local.properties` to source control.

## GitHub Actions Automation
`.github/workflows/android-ci.yml` runs on pushes to `main`, `v*` tags, pull requests to `main`, and manual `workflow_dispatch`:
1. Configures JDK 21 + Gradle cache and prepares `debug.keystore`.
2. Runs `./gradlew :app:testDebugUnitTest`.
3. Builds `./gradlew :app:assembleDebug` and uploads the APK to **Actions Artifacts** (`astraui-debug-apk`).
4. On non-PR runs, publishes the APK to **GitHub Releases** (`latest-debug` pre-release for `main`/manual runs, or a versioned release for `v*` tags).
