# Installation, Setup & Rollback (`v1.0.0`)

AstraUI (`com.aistudio.astraui.kqvxzp`) installs as a standard Android application. It does **not** root your phone, modify system partitions, unlock the bootloader, or trip Samsung Knox.

## Installing
- **Debug APK (local / CI):**
  ```bash
  ./gradlew :app:assembleDebug
  ```
  Output: `app/build/outputs/apk/debug/app-debug.apk`
- **Release APK / AAB (signed with your keystore via environment variables):**
  See `RELEASE.md` for signing instructions. Never commit keystores or passwords to Git.

## Optional User-Approved Setup
1. **Default Home Launcher:** Open **Overview → System Integration Hub → Default Home Role (ROLE_HOME)** and accept Android's system dialog (or choose *Settings → Home Screen → Default Home App*).
2. **Notification Center:** Open **Overview → Notification Center → Grant Access** and enable *AstraUI Notification Center* inside Android Settings.
3. **Wallpaper:** Apply Pearl or Obsidian from **System Integration Hub → Wallpaper Management**, or use the system wallpaper picker.

## Rollback & Clean Removal
Because AstraUI leaves Android's firmware, bootloader, Knox e-fuse, and secure lock screen untouched:
1. Switch default Home back to *One UI Home* (or your preferred launcher) in **Android Settings → Apps → Default apps → Home app**.
2. Optionally revoke *AstraUI Notification Center* in **Android Settings → Notification access**.
3. Uninstall **AstraUI** from Android Settings to remove all local DataStore and Room data cleanly.

## Separate AOSP Track Warning
For the isolated `SM-A156E` AOSP feasibility study inside `/aosp/`, **never flash unverified builds** and always keep matching official Samsung firmware (`AP`/`BL`/`CP`/`CSC`) and off-device backups ready before touching any dedicated lab device.
