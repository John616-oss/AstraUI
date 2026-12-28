package com.example.feature.aosp

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.design.AstraGlassCard
import com.example.core.design.AstraGlassDivider
import com.example.core.design.AstraIconBadge
import com.example.core.design.AstraSectionHeader
import com.example.core.design.AstraStatusBadge
import com.example.core.platform.DeviceDiagnostics
import com.example.ui.theme.AstraCoral
import com.example.ui.theme.AstraThemeTokens

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AospResearchSheet(
    diagnostics: DeviceDiagnostics,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val glass = AstraThemeTokens.glass
    var expandedId by remember { mutableStateOf<String?>("bootloader") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = glass.glassSurfaceStrong,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "AOSP Research Track",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "Isolated Phase 9 study • Read-only documentation",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("aosp_close_btn"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close AOSP Research",
                        tint = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }

            // Safety Banner
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(AstraCoral.copy(alpha = 0.12f))
                    .border(1.dp, AstraCoral.copy(alpha = 0.32f), RoundedCornerShape(22.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Warning,
                        contentDescription = null,
                        tint = AstraCoral,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = "Do Not Flash Unverified Builds",
                        style = MaterialTheme.typography.titleSmall,
                        color = AstraCoral,
                    )
                }
                Text(
                    text = "SM-A156E has no official LineageOS build, and unlocking a Samsung bootloader permanently blows the Knox e-fuse. This track contains documentation only (/aosp/).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            // Target Hardware Check
            AstraGlassCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Target Hardware Match",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    AstraStatusBadge(
                        label = if (diagnostics.isTargetGalaxyA15) "SM-A156 Match" else "Host Device",
                        color = if (diagnostics.isTargetGalaxyA15) glass.positive else glass.caution,
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                AospKvLine("Target Model", "${AospResearchData.TARGET_MODEL} (${AospResearchData.TARGET_CODENAME})")
                AospKvLine("Target SoC", AospResearchData.TARGET_SOC)
                AospKvLine("This Device", "${diagnostics.manufacturer} ${diagnostics.model} (${diagnostics.deviceCode})")
            }

            // 9 Research Pillars (expandable)
            AstraSectionHeader(title = "9 Feasibility Pillars")
            AstraGlassCard(contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)) {
                AospResearchData.topics.forEachIndexed { idx, topic ->
                    val isExpanded = expandedId == topic.id
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("aosp_topic_${topic.id}")
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(bounded = true),
                                onClick = { expandedId = if (isExpanded) null else topic.id },
                            )
                            .padding(horizontal = 6.dp, vertical = 10.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            AstraIconBadge(icon = topic.icon, tint = topic.statusColor, size = 34.dp, iconSize = 18.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = topic.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = topic.statusLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = topic.statusColor,
                                )
                            }
                            Icon(
                                imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                contentDescription = if (isExpanded) "Collapse" else "Expand",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        AnimatedVisibility(visible = isExpanded) {
                            Column(
                                modifier = Modifier.padding(top = 8.dp, start = 44.dp, end = 4.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = topic.summary,
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                topic.keyNotes.forEach { note ->
                                    Text(
                                        text = "• $note",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                    if (idx < AospResearchData.topics.lastIndex) {
                        AstraGlassDivider()
                    }
                }
            }

            // App vs AOSP Separation Matrix
            AstraSectionHeader(title = "App-Level vs. AOSP Scope")
            AstraGlassCard {
                AospResearchData.boundaries.forEachIndexed { idx, row ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = row.feature,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "APK: ${row.appTrack}",
                                style = MaterialTheme.typography.labelSmall,
                                color = glass.info,
                            )
                            Text(
                                text = "AOSP: ${row.aospTrack}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    if (idx < AospResearchData.boundaries.lastIndex) {
                        AstraGlassDivider()
                    }
                }
            }
        }
    }
}

@Composable
private fun AospKvLine(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}
