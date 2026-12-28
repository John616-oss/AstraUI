# SM-A156E (Galaxy A15 5G) — AOSP Feasibility Research

**Target Model:** `SM-A156E` (codename: `a15x`)  
**SoC:** MediaTek Dimensity 6100+ (6 nm, 2× Cortex-A76 + 6× Cortex-A55, Mali-G57 MC2 GPU)  
**Track Status:** Research & Architecture Only — **No Verified AOSP ROM Build Exists**

---

## 1. Device-Specific Kernel Compatibility
- **Status:** Official Source Available (Verify Exact Build Tag)
- Samsung publishes kernel source archives at `opensource.samsung.com`. Search for `SM-A156E` / `A156` and match the exact PDA/firmware build string before compiling.
- Never compile or flash a kernel taken from a mismatched regional variant (`SM-A156B`, `SM-A156U`, etc.) or older Android security patch level.

## 2. Device Tree Availability
- **Status:** No Official ROM Tree — Unofficial Recovery Trees Only
- As of this research phase, **there is no official LineageOS wiki target** for `SM-A156E` / `a15x`.
- Community repositories exist on GitHub targeting `a15x` primarily for custom recovery compilation (TWRP / PitchBlack Recovery). Treat all third-party trees as experimental and unverified.

## 3. Vendor Blobs & Project Treble (GSI)
- **Status:** Proprietary MediaTek Blobs — High Maintenance Cost
- Full native AOSP bring-up requires proprietary MediaTek RIL/camera/modem/DRM blobs and Samsung HAL shims.
- **Practical Alternative:** For non-production lab testing, Project Treble **Generic System Images (GSIs)** booted over stock Samsung vendor partitions avoid rebuilding proprietary blobs, though camera quality, VoLTE/5G IMS, fingerprint reliability, and brightness curves often require device-specific overlays.

## 4. Bootloader Compatibility & Knox e-Fuse
- **Status:** High Risk / Irreversible Hardware Flag
- Unlocking the bootloader trips the physical **Samsung Knox e-fuse (`0x0` → `0x1`)**.
- **Permanent consequences:** Samsung Pass, Secure Folder, Samsung Health, and enterprise Knox attestation stop working permanently, even if you later relock the bootloader and reflash official stock firmware.
- Never unlock a primary personal device without accepting permanent loss of Knox-backed features and warranty implications.

## 5. Android Build Host Requirements
- **OS:** 64-bit Linux (Ubuntu 22.04+ LTS recommended)
- **CPU:** 8–16+ cores recommended
- **RAM:** 32 GB minimum (64 GB strongly recommended for Soong/Ninja linking)
- **Storage:** 250–400 GB free NVMe SSD space (full AOSP checkout + `out/` artifacts)
- **Toolchain:** `repo`, `git`, OpenJDK 17/21 (matching AOSP branch), Python 3, `build-essential`, `ccache`

## 6. SELinux Policies (`sepolicy`)
- **Status:** Enforcing Required
- Any custom SystemUI tile, daemon, or HAL extension must declare explicit, least-privilege `.te` domain rules and `file_contexts` / `service_contexts` entries.
- **Never** ship a build with `androidboot.selinux=permissive` as a workaround for denials. Audit `avc: denied` logs carefully and keep permissions minimal.

## 7. SystemUI Customization Scope
What belongs **exclusively** in AOSP `frameworks/base/packages/SystemUI` (NOT in the regular AstraUI APK):
- Replacing the real OS **Status Bar** (clock, signal clusters, dynamic notch/capsule integration).
- Replacing the real OS **Navigation Bar** / system gesture back-pill compositor.
- Replacing the real **Quick Settings Shade** & native toggle permissions (true Wi-Fi/BT/Airplane/DND hardware control).
- Replacing the **Biometric / Keyguard Lock Screen** presentation while preserving Gatekeeper/StrongBox security.

Prefer **Runtime Resource Overlays (RRO)** first for colors, typography, corner radii, and spacing to minimize merge conflicts on rebase.

## 8. Framework Modifications
- Keep changes to `frameworks/base/services/` minimal and cleanly guarded behind feature flags / system properties (e.g., `persist.astraui.*`).
- Never weaken Android permission checks, `Signature` permissions, verified boot (`vbmeta`), or `Keystore2` / hardware attestation.

## 9. Recovery, Flashing & Rollback Procedures
- Modern Galaxy A15 5G firmware uses **dynamic partitions (`super`)** and Samsung **Download Mode (Odin / Heimdall)**.
- Before *any* future lab test:
  1. Verify exact model (`SM-A156E`) and bootloader binary revision (`SW REV` / `BIT`). **Downgrading bootloader binary is blocked.**
  2. Download and hash-verify matching official stock firmware (`AP`/`BL`/`CP`/`CSC`) for emergency rollback.
  3. Back up all personal data off-device (bootloader unlock wipes userdata).
  4. Use a dedicated test device — never a primary phone.
  5. **Do not flash unverified images.**

## App-Level vs. AOSP Separation Matrix
| Capability | Regular AstraUI APK (Phases 1–8) | Separate AOSP Track (Phase 9+) |
| :--- | :--- | :--- |
| Home Launcher & App Library | Supported (`ROLE_HOME`) | Native default system home |
| In-App Glass Theme & Settings | Supported (DataStore + Room) | System-wide RRO + Monet tokens |
| Control Center & Notification Hub | Supported (Overlay + Opt-in Listener) | Native SystemUI QS & Shade |
| Real OS Status & Nav Bar Replacement | **Not possible** (honest preview only) | Supported (`SystemUI`) |
| Secure Lock Screen Replacement | **Not possible** (ambient preview only) | Supported (`Keyguard` + StrongBox) |
| Direct Wi-Fi / Airplane / DND Radio Toggle | Settings panels only | Native privileged SystemUI APIs |
