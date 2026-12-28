# AstraUI — Separate AOSP Development Track

This directory is **intentionally isolated** from the normal AstraUI Android application (`/app/`).
Nothing inside `/aosp/` is compiled into the Play-safe APK, and **no flashing tools, root utilities, or unverified binaries** are included.

## Purpose
Evaluate and document the feasibility of bringing AstraUI's visual identity (status bar, navigation gestures, Quick Settings, and secure lock screen styling) into **privileged AOSP / SystemUI layers** on the **Samsung Galaxy A15 5G (`SM-A156E`, codename `a15x`)**.

## Safety Rules
1. **Never assume** an official device tree or custom ROM exists for `SM-A156E`.
2. **Never flash an unverified build** onto a daily-driver device.
3. Unlocking the bootloader on Samsung devices permanently trips the **Knox hardware e-fuse (`0x0` → `0x1`)**. This cannot be undone even by reflashing stock firmware.
4. Keep regular user-facing AstraUI app features strictly separate from privileged SystemUI modifications.

## Contents
- `SM_A156E_RESEARCH.md` — Verified hardware specs, kernel source guidance, device tree/ROM status, vendor blobs, bootloader/Knox analysis, SELinux rules, SystemUI/framework architecture notes, and recovery/rollback checklist.
