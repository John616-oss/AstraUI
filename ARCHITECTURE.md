# Architecture

AstraUI follows a modular MVVM architecture designed for low overhead, clear separation of concerns, and incremental phase expansion.

## Package Layout (`app/src/main/java/com/example/`)
- `AstraApplication.kt` — Initializes the manual `AppContainer`.
- `MainActivity.kt` — Edge-to-edge host, theme binding, adaptive `NavHost` shell (`AstraFloatingNavBar` on compact/medium, `AstraNavigationRail` on expanded screens >= 700dp).
- `ui/theme/`
  - `Color.kt` — Light/dark Material 3 palettes and `AstraGlassPalette` tokens.
  - `Type.kt` — Bundled `Plus Jakarta Sans` & `Inter` typography scale.
  - `AstraTokens.kt` — 8dp spacing scale, radii, and shapes.
  - `Theme.kt` — `AstraTheme` provider exposing `AstraThemeTokens`.
- `core/design/AstraComponents.kt` — Reusable glassmorphic UI components.
- `core/datastore/AstraPreferences.kt` — `PreferencesRepository` interface and `DataStorePreferencesRepository` implementation.
- `core/platform/SystemInfoProvider.kt` — Read-only hardware, battery, RAM, and default-launcher diagnostics plus safe system intent launchers.
- `core/di/AppContainer.kt` — Manual constructor-injection container (avoids Hilt annotation-processing overhead in Phase 1).
- `core/navigation/AstraNavigation.kt` — Route definitions (`AstraDestination`) and adaptive navigation chrome.
- `feature/`
  - `AstraMainViewModel.kt` — Shared `StateFlow<AstraUiState>` combining DataStore preferences, diagnostics, and live clock ticks.
  - `overview/OverviewScreen.kt` — Phase 1 hub, quick theme switcher, device verification, roadmap boundaries.
  - `launcher/LauncherPrepScreen.kt` — Phase 2 workspace preview and safe dock intents.
  - `components/ComponentsKitScreen.kt` — Interactive design-system gallery.
  - `settings/SettingsScreen.kt` — Persisted appearance, motion, haptics, system shortcuts, and security overview.

## Data Persistence Strategy
- **Phase 1:** Jetpack DataStore Preferences for all user-facing theme and layout settings.
- **Phase 2+:** Room dependencies remain commented out in `app/build.gradle.kts` and can be enabled when storing launcher layouts, folders, widget placements, or notification history.

## Performance Decisions
- **Translucent surfaces over per-frame blur:** Heavy real-time `RenderEffect` blurs can degrade frame pacing on mid-range SoCs (e.g., Dimensity 6100+ in Galaxy A15 5G). AstraUI achieves a frosted glass look with layered surface alphas, subtle hairline borders, and controlled elevation shadows.
- **Dynamic wallpaper loading:** Bundled raster backdrops load asynchronously via Coil `AsyncImage`.
- **Single-pass dependency graph:** Unused Firebase/Retrofit/Room libraries are commented out to minimize APK size and build time.
