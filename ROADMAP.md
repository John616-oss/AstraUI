# Roadmap & Changelog

## Roadmap
- **Phase 1 — Foundation & Design System** *(Completed, v0.1.0)*: Theme tokens, bundled fonts, reusable glassmorphic UI kit, DataStore preferences, manual DI, adaptive Navigation Compose shell, real device diagnostics, and Launcher Prep preview.
- **Phase 2 — Custom Home Launcher** *(Completed, v0.2.0)*: Dedicated `CATEGORY_HOME` `LauncherActivity`, real installed app discovery via `<queries>`, Room-backed layout/hidden apps persistence, `HorizontalPager` home screens, live Clock & Battery/RAM widgets, customizable grid & icon geometry, floating frosted dock, swipe-up/search App Library drawer, and long-press actions/shortcuts sheet.
- **Phase 3 — Lock Screen Experience** *(Completed, v0.3.0)*: Lock Screen Studio with 4 clock styles, inline live widgets (battery, next alarm, day progress), zero-permission flashlight & camera shortcuts, full-screen Ambient Preview, and real `KeyguardManager` security status while keeping Android's lock screen untouched.
- **Phase 4 — Control Center** *(Completed, v0.4.0)*: Translucent overlay with connectivity status module, vertical brightness & volume sliders, media key controls, live torch toggle, battery/DND/rotation readouts, and official system settings panels for restricted toggles.
- **Phase 5 — Notification Center** *(Completed, v0.5.0)*: Opt-in `NotificationListenerService`, grouped expandable cards, dismissal, local Room v2 history with search & clear, and privacy masking controls.
- **Phase 6 — Status & Navigation Presentation** *(Completed, v0.6.0)*: Interactive in-app `AstraDynamicStatusPill` capsule, 3 persisted navigation bar styles (`Floating`, `Compact`, `Edge`), customizable transition animations, and optional gesture pill cue without claiming OS bar replacement.
- **Phase 7 — Expanded Settings Suite** *(Completed, v0.7.0)*: Full 12-section iOS-inspired Settings app with search, drill-down sub-screens, tablet List-Detail layout, real battery/audio/display telemetry, DataStore & Room persistence, and safe Android Settings shortcuts.
- **Phase 8 — System Integration** *(Completed, v0.8.0)*: Unified System Integration Hub with `RoleManager.ROLE_HOME` dialog flow, accessibility/TalkBack awareness, notification access tracking, `WallpaperManager` apply flow, battery optimization & standby bucket telemetry, live `PackageManager` permission audit, and `AppLifecycleMonitor` + `ON_RESUME` auto-refresh.
- **Phase 9 — Separate AOSP Research Track** *(Completed, v0.9.0)*: Isolated `/aosp/` documentation track + read-only in-app `AospResearchSheet` verifying SM-A156E (`a15x`, MediaTek Dimensity 6100+), kernel sources, unofficial recovery trees, vendor blobs/Treble, irreversible Knox e-fuse risks, SELinux, SystemUI/RRO architecture, and rollback safety rules.
- **Phase 10 — Testing & Release** *(Completed, v1.0.0)*: Unit, permission, compatibility, Room pruning, lifecycle, Compose UI, and accessibility tests (`./gradlew :app:testDebugUnitTest`), R8/ProGuard keep rules, GitHub Actions CI workflow, release signing docs, and installation/rollback guides.

## Changelog
### v0.1.0 — Phase 1 Foundation
- Configured AstraUI app identity (`com.aistudio.astraui.kqvxzp`), custom adaptive icon, and bundled *Plus Jakarta Sans* + *Inter* fonts.
- Generated light (Pearl) and dark (Obsidian) abstract glass wallpaper backdrops loaded via Coil.
- Implemented Porcelain Glass (light) & Obsidian Glass (dark) themes, reusable UI kit, DataStore persistence, manual `AppContainer` DI, and `SystemInfoProvider`.
- Built four screens: Overview, Launcher Prep, Component Kit, and Settings with adaptive floating nav bar / `NavigationRail`.
- Commented out unused starter dependencies to reduce APK size.
