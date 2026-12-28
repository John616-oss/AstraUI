package com.example.feature.aosp

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.DeveloperBoard
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.ui.theme.AstraAzure
import com.example.ui.theme.AstraCoral
import com.example.ui.theme.AstraSuccess
import com.example.ui.theme.AstraViolet
import com.example.ui.theme.AstraWarning

data class AospResearchTopic(
    val id: String,
    val title: String,
    val statusLabel: String,
    val statusColor: Color,
    val icon: ImageVector,
    val summary: String,
    val keyNotes: List<String>,
)

data class AospBoundaryRow(
    val feature: String,
    val appTrack: String,
    val aospTrack: String,
)

object AospResearchData {
    const val TARGET_MODEL = "SM-A156E"
    const val TARGET_CODENAME = "a15x"
    const val TARGET_SOC = "MediaTek Dimensity 6100+ (6 nm)"

    val topics: List<AospResearchTopic> = listOf(
        AospResearchTopic(
            id = "kernel",
            title = "Kernel Compatibility",
            statusLabel = "Official Src",
            statusColor = AstraSuccess,
            icon = Icons.Rounded.Memory,
            summary = "Samsung publishes kernel archives at opensource.samsung.com (search SM-A156E / A156).",
            keyNotes = listOf(
                "Match exact PDA firmware build & security patch level before compiling.",
                "Never mix kernels across regional variants (e.g. SM-A156B vs SM-A156E).",
            ),
        ),
        AospResearchTopic(
            id = "device_tree",
            title = "Device Tree Availability",
            statusLabel = "Unofficial",
            statusColor = AstraWarning,
            icon = Icons.Rounded.DeveloperBoard,
            summary = "No official LineageOS wiki build exists for SM-A156E (a15x).",
            keyNotes = listOf(
                "Community GitHub trees for a15x target custom recovery (TWRP / PBRP) rather than verified full ROMs.",
                "Never assume an unverified third-party tree boots safely.",
            ),
        ),
        AospResearchTopic(
            id = "vendor_blobs",
            title = "Vendor Blobs & Treble",
            statusLabel = "Proprietary",
            statusColor = AstraWarning,
            icon = Icons.Rounded.Extension,
            summary = "MediaTek Dimensity 6100+ camera, modem, DRM, and RIL blobs are closed-source.",
            keyNotes = listOf(
                "Project Treble GSIs over stock vendor are more realistic than full native AOSP bring-up.",
                "Expect device-specific quirks with VoLTE/5G IMS, camera HAL, and brightness curves.",
            ),
        ),
        AospResearchTopic(
            id = "bootloader",
            title = "Bootloader & Knox e-Fuse",
            statusLabel = "High Risk",
            statusColor = AstraCoral,
            icon = Icons.Rounded.Warning,
            summary = "Unlocking the bootloader permanently blows Samsung's hardware Knox e-fuse (0x0 → 0x1).",
            keyNotes = listOf(
                "Samsung Pass, Secure Folder, Samsung Health, and Knox attestation are lost permanently.",
                "Reflashing stock firmware does NOT reset the Knox hardware bit.",
            ),
        ),
        AospResearchTopic(
            id = "build_host",
            title = "Build Host Requirements",
            statusLabel = "Workstation",
            statusColor = AstraAzure,
            icon = Icons.Rounded.Build,
            summary = "AOSP compilation cannot run inside the app or on low-RAM laptops.",
            keyNotes = listOf(
                "64-bit Linux (Ubuntu 22.04+), 8–16+ CPU cores, 32–64 GB RAM.",
                "250–400 GB free NVMe SSD plus repo, git, JDK 17/21, Python 3, ccache.",
            ),
        ),
        AospResearchTopic(
            id = "selinux",
            title = "SELinux Policies",
            statusLabel = "Enforcing",
            statusColor = AstraSuccess,
            icon = Icons.Rounded.Security,
            summary = "All custom SystemUI services and HAL additions must run under Enforcing SELinux.",
            keyNotes = listOf(
                "Author minimal .te rules and service_contexts for any new daemon.",
                "Never ship permissive mode as a workaround for policy denials.",
            ),
        ),
        AospResearchTopic(
            id = "systemui",
            title = "SystemUI Customization",
            statusLabel = "RRO First",
            statusColor = AstraViolet,
            icon = Icons.Rounded.Layers,
            summary = "True OS status bar, nav bar, QS shade, and lock screen styling live in SystemUI.",
            keyNotes = listOf(
                "Use Runtime Resource Overlays (RRO) for colors, corners, and typography first.",
                "Isolate SystemUI patches inside /aosp/ away from the normal AstraUI APK.",
            ),
        ),
        AospResearchTopic(
            id = "framework",
            title = "Framework Modifications",
            statusLabel = "Minimal Diff",
            statusColor = AstraAzure,
            icon = Icons.Rounded.Code,
            summary = "Keep frameworks/base/services changes minimal and behind feature flags.",
            keyNotes = listOf(
                "Never weaken verified boot (vbmeta), Keystore2, or signature permissions.",
                "Document every upstream patch to ease security-patch rebasing.",
            ),
        ),
        AospResearchTopic(
            id = "recovery",
            title = "Recovery & Flashing",
            statusLabel = "Lab Only",
            statusColor = AstraCoral,
            icon = Icons.Rounded.Restore,
            summary = "Galaxy A15 5G uses dynamic super partitions and Samsung Download Mode (Odin).",
            keyNotes = listOf(
                "Match exact bootloader binary revision (downgrades are blocked).",
                "Keep verified stock AP/BL/CP/CSC rollback firmware ready — never flash unverified builds.",
            ),
        ),
    )

    val boundaries: List<AospBoundaryRow> = listOf(
        AospBoundaryRow("Home Launcher & Drawer", "Supported (ROLE_HOME)", "Native default"),
        AospBoundaryRow("Theme & Settings", "DataStore + Room", "System-wide RRO"),
        AospBoundaryRow("Control & Alerts", "Overlay + Opt-in Listener", "Native QS & Shade"),
        AospBoundaryRow("OS Status & Nav Bars", "In-app preview only", "Full SystemUI"),
        AospBoundaryRow("Secure Lock Screen", "Ambient preview only", "Keyguard + StrongBox"),
        AospBoundaryRow("Radio Toggles (Wi-Fi/Flight)", "Android Settings panels", "Direct privileged API"),
    )
}
