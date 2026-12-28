# Changelog

## v1.0.0 — Phase 10 Testing & Release
- Added `AstraUnitTest` (defaults, readiness scoring, 12 Settings categories, 9 AOSP research pillars, lifecycle `onTrimMemory` states).
- Added `AstraSystemAndUiTest` (Robolectric `@Config(sdk = [36])` verifying zero dangerous permissions, safe `SystemInfoProvider` readouts, in-memory Room persistence + 120-entry history cap, Compose UI interactions, and accessibility semantics).
- Hardened `app/proguard-rules.pro` for Room entities/DAOs, `AstraNotificationListenerService`, and readable stack traces.
- Added `.github/workflows/android-ci.yml` automating tests and debug APK artifacts.
- Updated `INSTALLATION.md` and added `RELEASE.md` documenting installation, release signing via secrets, memory/performance checks, and clean rollback.

## v0.9.0 — Phase 9 Separate AOSP Research Track
- Added isolated `/aosp/README.md` and `/aosp/SM_A156E_RESEARCH.md` covering all 9 AOSP pillars for **Samsung Galaxy A15 5G (`SM-A156E` / `a15x`, MediaTek Dimensity 6100+)**: kernel source, unofficial device trees, vendor blobs/Treble, irreversible Knox e-fuse, build host specs, SELinux policies, SystemUI/RRO customization, framework diffs, and Odin/rollback safety.
- Added read-only in-app `AospResearchSheet` accessible from **Overview** and **Settings → About AstraUI** featuring expandable feasibility cards, target-device match indicator, Knox/unverified-build safety warning, and App-vs-AOSP boundary matrix.
- Confirmed no unverified ROM/recovery images, root scripts, or flashing tools are bundled into the app.

## v0.8.0 — Phase 8 System Integration
- Added unified **System Integration Hub** (`SystemIntegrationSheet`) accessible from **Overview** and **Settings → About AstraUI**.
- Added real in-app `RoleManager.ROLE_HOME` launcher role request flow, **Accessibility & TalkBack** readout, **Notification Listener** status, and **Battery / Background Restriction / App Standby Bucket** telemetry.
- Added **Wallpaper Management** with user-confirmed `WallpaperManager.setResource(...)` application for Pearl/Obsidian backdrops (normal install-time `SET_WALLPAPER` permission) plus system picker fallback.
- Added live `PackageManager` declared permission audit verifying `0` dangerous runtime permissions and no `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS`.
- Added `AppLifecycleMonitor` registered in `AstraApplication` plus `ON_RESUME` auto-refresh observers in `MainActivity` and `LauncherActivity`.

## v0.7.0 — Phase 7 Settings Application
- Rebuilt **Settings** into a complete 12-section iOS-inspired app: *Display & Brightness*, *Wallpaper*, *Home Screen*, *Lock Screen*, *Control Center*, *Notifications*, *Sounds & Haptics*, *Battery*, *Apps*, *Privacy*, *Security*, and *About AstraUI*.
- Added real-time Settings search, animated drill-down navigation with `BackHandler`, and canonical **List-Detail** side-by-side layout on wide screens (`>= 700dp`).
- Added live **Battery** telemetry (charging source, health, temperature, voltage, power saver, optimization status), **Audio** ringer/DND readout, **Wallpaper** visual thumbnail pickers, and DataStore-backed **Control Center** module visibility toggles honored in both `MainActivity` and `LauncherActivity`.
- Added safe confirmation dialogs for resetting preferences, resetting Home layout (Room), and clearing notification history (Room), plus one-tap **Unhide All Apps**.

## v0.6.0 — Phase 6 Status Bar & Navigation Presentation
- Added interactive `AstraDynamicStatusPill` capsule bar on **Overview** displaying real time, unread notification dot, live torch/audio activity state, real Wi-Fi/Cellular/Airplane icon, and real battery %. Tapping the left opens **Notification Center**, tapping the right opens **Control Center**, and tapping the center capsule expands smoothly.
- Upgraded `AstraFloatingNavBar` to support three live DataStore-persisted styles: **Floating** (frosted pill), **Compact** (minimalist icon-only capsule), and **Edge** (full-width glass bar).
- Added customizable tab transition animations (**Slide**, **Scale**, **Instant**) respecting `Reduce Motion`, plus optional **Gesture Home Indicator**.
- Clearly documented that Android's OS status bar and navigation bar remain system-managed outside the Phase 9 AOSP track.

## v0.5.0 — Phase 5 Notification Center
- Added opt-in `AstraNotificationListenerService`, Room v2 local notification history (capped at 120 entries), grouped expandable cards, dismissal, search, and privacy masking controls.

## v0.4.0 — Phase 4 Control Center
- Added translucent `ControlCenterSheet` with real connectivity status, vertical brightness/volume sliders, media playback keys, live torch toggle, and official system settings panels.

## v0.3.0 — Phase 3 Lock Screen Experience
- Added `LockScreenStudioScreen` with 4 clock styles, inline live widgets, zero-permission torch/camera shortcuts, full-screen Ambient Preview, and `KeyguardManager` status.

## v0.2.0 — Phase 2 Custom Home Launcher
- Added `LauncherActivity` (`CATEGORY_HOME`), least-privilege `<queries>` app discovery, Room layout persistence, `HorizontalPager` pages, App Library drawer, and long-press actions/shortcuts.

## v0.1.0 — Phase 1 Foundation
- Initialized AstraUI theme system, bundled fonts, wallpapers, DataStore preferences, manual DI, and adaptive navigation.
