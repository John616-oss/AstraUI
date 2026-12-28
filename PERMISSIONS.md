# Permissions & Privacy

## Phase 8 Permissions (`v0.8.0`)
- **Normal install-time permissions only:**
  - `ACCESS_NETWORK_STATE` & `ACCESS_WIFI_STATE` — read-only Control Center connectivity indicators.
  - `SET_WALLPAPER` — optional, user-confirmed applying of AstraUI's bundled Pearl/Obsidian backdrop via `WallpaperManager`.
- **Zero dangerous runtime permissions**, **no `QUERY_ALL_PACKAGES`**, and **no `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS`**.
- **Explicit `<queries>`:** Lists launchable apps, Phone, Messages, Camera, Settings, and Default Home resolver on Android 11+.

## Optional Special Access (User-Initiated Only)
- **Default Home (`RoleManager.ROLE_HOME`):** Optional for Phase 2 Launcher & dynamic shortcuts. Requested via Android's official role dialog inside the System Integration Hub.
- **Notification Access (`BIND_NOTIFICATION_LISTENER_SERVICE`):** Optional for Phase 5 Notification Center. Never enabled automatically; users grant/revoke it inside Android Settings → Notification Access.
- **Accessibility & Battery Optimization:** Read-only awareness (`AccessibilityManager`, `PowerManager`, `ActivityManager.isBackgroundRestricted`, `UsageStatsManager.appStandbyBucket`) with safe links to official Android Settings.

## Privacy Guarantees
- All notification history is capped at 120 entries in the on-device Room database, never leaves the device, can be masked via *Hide Content Previews*, and can be cleared anytime.
- The live permission audit reads directly from `PackageManager.getPackageInfo`.
