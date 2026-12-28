# AstraUI

AstraUI is an original, minimalist, iOS-inspired Android interface and system experience targeting the **Samsung Galaxy A15 5G (SM-A156E)**.

## Current Status: Phase 1 — Foundation (`v0.1.0`)

Phase 1 delivers the verified project foundation:
- **Design System & Theme:** Light (*Porcelain Glass*) and Dark (*Obsidian Glass*) themes with bundled *Plus Jakarta Sans* and *Inter* fonts, optional Material You dynamic color (Android 12+), and tunable translucency.
- **Reusable Glassmorphic UI Kit:** Cards, dividers, spring-animated switches, segmented controls, pill buttons, status badges, icon tiles, and an in-app preview status strip.
- **Modular Architecture:** MVVM with `StateFlow`, lifecycle-aware collection, Jetpack DataStore persistence, manual `AppContainer` DI, and Navigation Compose with adaptive floating bottom bar / `NavigationRail`.
- **Launcher Prep Workspace:** Interactive preview for Phase 2 icon geometry (`Squircle`, `Rounded`, `Circle`), grid density (`4×5`, `4×6`, `5×6`), and dock labels with live system intents (Phone, Messages, Camera, Settings).
- **Hardware & System Diagnostics:** Real device model, Android version, API level, RAM, battery state, and active default launcher readout.

## Scope & Privilege Boundaries
AstraUI separates achievable app-level features from privileged Android System UI and AOSP work:
- **App-Level:** Custom launcher (`CATEGORY_HOME`, Phase 2), preferences, widgets, settings UI, and supported intents.
- **Special Access (Opt-in):** Notification listener (`NotificationListenerService`, Phase 5) and role selection (`RoleManager`).
- **Privileged / AOSP Track:** True status bar replacement, secure lock screen replacement, and SystemUI modifications belong to the separate Phase 9 AOSP track and are never faked inside the app.

## Tech Stack
Kotlin • Jetpack Compose • Material 3 • Navigation Compose • DataStore Preferences • Coil • Coroutines/Flow • Gradle Kotlin DSL
