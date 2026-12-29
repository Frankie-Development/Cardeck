package com.hectorzaga.tarjeterodigital.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.ViewCarousel
import androidx.compose.material.icons.rounded.ViewDay
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.hectorzaga.tarjeterodigital.ui.model.CardViewMode
import com.hectorzaga.tarjeterodigital.ui.model.Cascade3DSettings
import com.hectorzaga.tarjeterodigital.ui.theme.TarjeteroColors
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PerspectiveSettingsSheet(
    settings: Cascade3DSettings,
    onSettingsChange: (Cascade3DSettings) -> Unit,
    onReset: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val colors = TarjeteroColors.current

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        scrimColor = Color.Black.copy(alpha = 0.14f),
        containerColor = colors.surfaceCard.copy(alpha = 0.96f),
        contentColor = colors.textPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ViewInAr,
                        contentDescription = null,
                        tint = colors.accentContent
                    )
                    Column {
                        Text(
                            text = "Vista y Perspectiva 3D",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Los cambios se ven en vivo detrás del panel",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textMuted
                        )
                    }
                }
                TextButton(onClick = onReset) {
                    Icon(
                        imageVector = Icons.Rounded.RestartAlt,
                        contentDescription = null,
                        tint = colors.accentContent,
                        modifier = Modifier.size(16.dp)
                    )
                    Text("Restablecer", color = colors.accentContent)
                }
            }

            val chipColors = FilterChipDefaults.filterChipColors(
                labelColor = colors.textPrimary,
                selectedContainerColor = colors.accentSoft,
                selectedLabelColor = colors.accentContent,
                selectedLeadingIconColor = colors.accentContent
            )

            // Selector de modo de vista: Cascada 3D vs Carrusel horizontal 3D
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilterChip(
                    selected = settings.viewMode == CardViewMode.CASCADE,
                    onClick = { onSettingsChange(settings.copy(viewMode = CardViewMode.CASCADE)) },
                    label = { Text("Cascada 3D") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.ViewDay,
                            contentDescription = null,
                            modifier = Modifier.size(17.dp)
                        )
                    },
                    colors = chipColors,
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = settings.viewMode == CardViewMode.CAROUSEL,
                    onClick = { onSettingsChange(settings.copy(viewMode = CardViewMode.CAROUSEL)) },
                    label = { Text("Carrusel horizontal") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.ViewCarousel,
                            contentDescription = null,
                            modifier = Modifier.size(17.dp)
                        )
                    },
                    colors = chipColors,
                    modifier = Modifier.weight(1f)
                )
            }

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 2.dp)
            ) {
                item {
                    val preset = Cascade3DSettings.PRESET_FLAT.copy(viewMode = settings.viewMode)
                    FilterChip(
                        selected = settings == preset,
                        onClick = { onSettingsChange(preset) },
                        label = { Text("Wallet Plano") },
                        colors = chipColors
                    )
                }
                item {
                    val preset = Cascade3DSettings.PRESET_SOFT_3D.copy(viewMode = settings.viewMode)
                    FilterChip(
                        selected = settings == preset,
                        onClick = { onSettingsChange(preset) },
                        label = { Text("3D Suave") },
                        colors = chipColors
                    )
                }
                item {
                    val preset = Cascade3DSettings.PRESET_DEEP_3D.copy(viewMode = settings.viewMode)
                    FilterChip(
                        selected = settings == preset,
                        onClick = { onSettingsChange(preset) },
                        label = { Text("3D Profundo") },
                        colors = chipColors
                    )
                }
                item {
                    val preset = Cascade3DSettings.PRESET_DRAMATIC_3D.copy(viewMode = settings.viewMode)
                    FilterChip(
                        selected = settings == preset,
                        onClick = { onSettingsChange(preset) },
                        label = { Text("3D Extremo") },
                        colors = chipColors
                    )
                }
            }

            PerspectiveSliderRow(
                label = "Inclinación 3D base",
                valueText = "${settings.baseTiltDeg.roundToInt()}°",
                value = settings.baseTiltDeg,
                valueRange = 0f..24f,
                onValueChange = { onSettingsChange(settings.copy(baseTiltDeg = it)) }
            )

            PerspectiveSliderRow(
                label = "Curvatura por profundidad",
                valueText = "${String.format("%.1f", settings.depthTiltStepDeg)}°",
                value = settings.depthTiltStepDeg,
                valueRange = 0f..8f,
                onValueChange = { onSettingsChange(settings.copy(depthTiltStepDeg = it)) }
            )

            PerspectiveSliderRow(
                label = if (settings.viewMode == CardViewMode.CAROUSEL) "Separación horizontal" else "Separación de cascada",
                valueText = "${settings.cardSpacingDp.roundToInt()} dp",
                value = settings.cardSpacingDp,
                valueRange = 34f..92f,
                onValueChange = { onSettingsChange(settings.copy(cardSpacingDp = it)) }
            )

            PerspectiveSliderRow(
                label = "Escala de profundidad",
                valueText = "${(settings.depthScaleStep * 100f).roundToInt()}%",
                value = settings.depthScaleStep,
                valueRange = 0f..0.06f,
                onValueChange = { onSettingsChange(settings.copy(depthScaleStep = it)) }
            )

            val perspectiveIntensity = (30f - settings.cameraDistance).coerceIn(6f, 24f)
            PerspectiveSliderRow(
                label = "Intensidad de perspectiva",
                valueText = "${((perspectiveIntensity - 6f) / 18f * 100f).roundToInt()}%",
                value = perspectiveIntensity,
                valueRange = 6f..24f,
                onValueChange = { intensity ->
                    onSettingsChange(settings.copy(cameraDistance = (30f - intensity).coerceIn(6f, 24f)))
                }
            )

            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

@Composable
private fun PerspectiveSliderRow(
    label: String,
    valueText: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit
) {
    val colors = TarjeteroColors.current
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = colors.textPrimary
            )
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelMedium,
                color = colors.accentContent,
                fontWeight = FontWeight.SemiBold
            )
        }
        Slider(
            value = value.coerceIn(valueRange.start, valueRange.endInclusive),
            onValueChange = onValueChange,
            valueRange = valueRange
        )
    }
}
