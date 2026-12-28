# Device Compatibility

## Primary Target
- **Device:** Samsung Galaxy A15 5G
- **Target Model:** `SM-A156E` (verify exact build model via `Settings → About` or the AstraUI Overview screen)
- **OS Baseline:** Android 14+ (One UI 6+), well above `minSdk = 24`.

## Performance Considerations
- Tuned for smooth 60–90 Hz rendering on mid-range hardware by avoiding costly continuous GPU blur passes.
- Supports `Reduce Motion` and adjustable glass opacity in AstraUI Settings.
- Supports adaptive layout switching (`NavigationRail` on expanded screens >= 700dp, floating bar on phones).

## AOSP / Firmware Caution
- Bootloader unlocking, custom recovery, device tree availability, vendor blobs, and SELinux policies for `SM-A156E` must be independently researched and verified in the separate **Phase 9 AOSP track**.
- Never flash unverified images or bypass Samsung security features.
