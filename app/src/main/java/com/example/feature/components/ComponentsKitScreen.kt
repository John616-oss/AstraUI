package com.example.feature.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.design.AstraGlassCard
import com.example.core.design.AstraGlassDivider
import com.example.core.design.AstraPillButton
import com.example.core.design.AstraSectionHeader
import com.example.core.design.AstraSegmentedControl
import com.example.core.design.AstraStatusBadge
import com.example.core.design.AstraToggleRow
import com.example.feature.AstraUiState
import com.example.ui.theme.AstraSpacing
import com.example.ui.theme.AstraThemeTokens

@Composable
fun ComponentsKitScreen(
    state: AstraUiState,
    onSampleToggleChange: (Boolean) -> Unit,
    onSampleSegmentChange: (Int) -> Unit,
    onButtonTap: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val glass = AstraThemeTokens.glass
    val segmentLabels = listOf("Glass", "Solid", "Minimal")

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(
                start = AstraSpacing.screenHorizontal,
                end = AstraSpacing.screenHorizontal,
                top = AstraSpacing.sm,
                bottom = AstraSpacing.bottomBarClearance,
            ),
            verticalArrangement = Arrangement.spacedBy(AstraSpacing.md),
        ) {
            item(key = "header") {
                Column(
                    modifier = Modifier.padding(horizontal = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    AstraStatusBadge(label = "AstraUI Design System", color = MaterialTheme.colorScheme.secondary)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Component Kit",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "Reusable translucent surfaces, typography scale, semantic color tokens, and accessible touch controls.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            item(key = "typography") {
                Column(verticalArrangement = Arrangement.spacedBy(AstraSpacing.xs)) {
                    AstraSectionHeader(title = "Typography • Plus Jakarta Sans & Inter")
                    AstraGlassCard {
                        Text(
                            text = "Display 36",
                            style = MaterialTheme.typography.displayMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Headline Medium — Calm clarity",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Body Large — Optimized for crisp legibility across Samsung Galaxy A15 5G Super AMOLED displays in light and dark modes.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "LABEL SMALL • 11SP • TRACKED",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }

            item(key = "color_tokens") {
                Column(verticalArrangement = Arrangement.spacedBy(AstraSpacing.xs)) {
                    AstraSectionHeader(title = "Color Tokens")
                    AstraGlassCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            ColorSwatch("Primary", MaterialTheme.colorScheme.primary, Modifier.weight(1f))
                            ColorSwatch("Secondary", MaterialTheme.colorScheme.secondary, Modifier.weight(1f))
                            ColorSwatch("Tertiary", MaterialTheme.colorScheme.tertiary, Modifier.weight(1f))
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            ColorSwatch("Positive", glass.positive, Modifier.weight(1f))
                            ColorSwatch("Caution", glass.caution, Modifier.weight(1f))
                            ColorSwatch("Glass", glass.glassSurfaceStrong, Modifier.weight(1f), bordered = true)
                        }
                    }
                }
            }

            item(key = "interactive_controls") {
                Column(verticalArrangement = Arrangement.spacedBy(AstraSpacing.xs)) {
                    AstraSectionHeader(title = "Interactive Controls")
                    AstraGlassCard {
                        AstraSegmentedControl(
                            options = listOf(0, 1, 2),
                            selectedOption = state.sampleSegmentIndex,
                            labelProvider = { segmentLabels[it] },
                            onOptionSelected = onSampleSegmentChange,
                            testTagPrefix = "kit_seg",
                        )
                        Spacer(modifier = Modifier.height(AstraSpacing.sm))
                        AstraGlassDivider()
                        AstraToggleRow(
                            title = "Spring Glass Switch",
                            subtitle = "Minimum 48dp accessible touch target with subtle haptic detent",
                            leadingIcon = Icons.Rounded.Vibration,
                            iconTint = MaterialTheme.colorScheme.primary,
                            checked = state.sampleToggleEnabled,
                            onCheckedChange = onSampleToggleChange,
                            testTag = "kit_sample_switch",
                        )
                        AstraGlassDivider()
                        Spacer(modifier = Modifier.height(AstraSpacing.sm))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            AstraPillButton(
                                text = "Primary Action",
                                leadingIcon = Icons.Rounded.Check,
                                isPrimary = true,
                                onClick = { onButtonTap("Primary pill action triggered.") },
                                testTag = "kit_btn_primary",
                                modifier = Modifier.weight(1f),
                            )
                            AstraPillButton(
                                text = "Secondary",
                                leadingIcon = Icons.Rounded.BlurOn,
                                isPrimary = false,
                                onClick = { onButtonTap("Secondary glass pill action triggered.") },
                                testTag = "kit_btn_secondary",
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }

            item(key = "badges") {
                Column(verticalArrangement = Arrangement.spacedBy(AstraSpacing.xs)) {
                    AstraSectionHeader(title = "Status Badges")
                    AstraGlassCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            AstraStatusBadge(label = "Verified", color = glass.positive)
                            AstraStatusBadge(label = "Pending", color = glass.caution)
                            AstraStatusBadge(label = "System UI", color = MaterialTheme.colorScheme.primary)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            androidx.compose.material3.Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = "Performance-first translucency avoids costly per-frame GPU blur passes on mid-range SoCs.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ColorSwatch(
    label: String,
    color: Color,
    modifier: Modifier = Modifier,
    bordered: Boolean = false,
) {
    val borderColor = if (bordered) MaterialTheme.colorScheme.outline.copy(alpha = 0.5f) else Color.Transparent
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(color)
                .border(1.dp, borderColor, RoundedCornerShape(14.dp))
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
