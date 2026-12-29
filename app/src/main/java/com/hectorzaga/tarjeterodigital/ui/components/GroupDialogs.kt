package com.hectorzaga.tarjeterodigital.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Colorize
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.hectorzaga.tarjeterodigital.data.CardGroupEntity
import com.hectorzaga.tarjeterodigital.ui.model.GroupIconCatalog
import com.hectorzaga.tarjeterodigital.ui.theme.AccentContrastUtils
import com.hectorzaga.tarjeterodigital.ui.theme.TarjeteroColors

@Composable
fun GroupEditorDialog(
    existingGroup: CardGroupEntity? = null,
    canDelete: Boolean = false,
    recentColors: List<String> = emptyList(),
    onDismiss: () -> Unit,
    onSave: (name: String, iconKey: String, colorHex: String) -> Unit,
    onDelete: (() -> Unit)? = null
) {
    val colors = TarjeteroColors.current
    var name by remember(existingGroup) { mutableStateOf(existingGroup?.name ?: "") }
    var selectedIcon by remember(existingGroup) { mutableStateOf(existingGroup?.iconKey ?: "work") }
    var selectedColorHex by remember(existingGroup) {
        mutableStateOf(existingGroup?.accentColorHex ?: GroupIconCatalog.accentColors.first())
    }
    var showCustomColorPicker by remember { mutableStateOf(false) }

    val selectedColor = GroupIconCatalog.parseColor(selectedColorHex)
    val isCustomSelected = GroupIconCatalog.accentColors.none { it.equals(selectedColorHex, ignoreCase = true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surfaceCard,
        titleContentColor = colors.textPrimary,
        textContentColor = colors.textPrimary,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (existingGroup == null) "Nuevo grupo" else "Editar grupo",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.textPrimary,
                    fontWeight = FontWeight.Bold
                )
                if (existingGroup != null && canDelete && onDelete != null) {
                    TextButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Eliminar grupo",
                            tint = colors.redError,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nombre del grupo") },
                    placeholder = { Text("Ej. Proveedores, Diseño, Médicos...") },
                    singleLine = true,
                    colors = TarjeteroColors.outlinedTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = "Color del grupo",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.textPrimary,
                    fontWeight = FontWeight.Medium
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(vertical = 2.dp)
                ) {
                    // Botón de selector de color personalizado (con tecnología de contraste WCAG integrada)
                    item {
                        val onCustomColor = AccentContrastUtils.pickContrastingOnColor(selectedColor)
                        val customContrast = AccentContrastUtils.contrastRatio(selectedColor, colors.surfaceCard)
                        val customBorderColor = when {
                            isCustomSelected && customContrast < 1.8f -> colors.textPrimary
                            isCustomSelected -> onCustomColor
                            else -> colors.outlineGhost
                        }
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(if (isCustomSelected) selectedColor else colors.surfaceElevated)
                                .border(
                                    width = if (isCustomSelected) 2.5.dp else 1.dp,
                                    color = customBorderColor,
                                    shape = CircleShape
                                )
                                .clickable { showCustomColorPicker = true },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Colorize,
                                contentDescription = "Color personalizado",
                                tint = if (isCustomSelected) onCustomColor else colors.textPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    items(GroupIconCatalog.accentColors) { hex ->
                        val color = GroupIconCatalog.parseColor(hex)
                        val isSelected = hex.equals(selectedColorHex, ignoreCase = true)
                        val onSwatch = AccentContrastUtils.pickContrastingOnColor(color)
                        val swatchContrast = AccentContrastUtils.contrastRatio(color, colors.surfaceCard)
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(color)
                                .border(
                                    width = if (isSelected) 2.5.dp else 1.dp,
                                    color = if (isSelected) {
                                        if (swatchContrast < 1.8f) colors.textPrimary else onSwatch
                                    } else {
                                        colors.outlineGhost.copy(alpha = 0.65f)
                                    },
                                    shape = CircleShape
                                )
                                .clickable { selectedColorHex = hex },
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = onSwatch,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                Text(
                    text = "Icono del grupo",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.textPrimary,
                    fontWeight = FontWeight.Medium
                )
                LazyVerticalGrid(
                    columns = GridCells.Fixed(5),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 210.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(GroupIconCatalog.options) { option ->
                        val isSelected = option.key == selectedIcon
                        val readableIconTint = AccentContrastUtils.resolveReadableAccentContent(
                            accent = selectedColor,
                            darkTheme = colors.isDarkTheme,
                            surfaceColor = colors.surfaceCard
                        )
                        val outlineTint = AccentContrastUtils.resolveAccentOutline(
                            accent = selectedColor,
                            darkTheme = colors.isDarkTheme,
                            surfaceColor = colors.surfaceCard
                        )
                        Surface(
                            onClick = { selectedIcon = option.key },
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSelected) selectedColor.copy(alpha = 0.22f)
                            else colors.surfaceElevated,
                            border = BorderStroke(
                                width = if (isSelected) 1.5.dp else 0.dp,
                                color = if (isSelected) outlineTint else Color.Transparent
                            ),
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = option.icon,
                                    contentDescription = option.label,
                                    tint = if (isSelected) readableIconTint else colors.textMuted,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name.trim(), selectedIcon, selectedColorHex) },
                enabled = name.isNotBlank(),
                colors = TarjeteroColors.filledButtonColors(),
                border = TarjeteroColors.filledButtonBorder()
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = colors.textMuted)
            }
        }
    )

    if (showCustomColorPicker) {
        CustomColorPickerSheet(
            initialColor = selectedColor,
            recentColors = recentColors,
            onColorSelected = { picked ->
                selectedColorHex = AccentContrastUtils.toHexRgb(picked)
            },
            onDismissRequest = { showCustomColorPicker = false }
        )
    }
}

@Composable
fun ReorderGroupsDialog(
    groups: List<CardGroupEntity>,
    onDismiss: () -> Unit,
    onSaveOrder: (List<Long>) -> Unit
) {
    val colors = TarjeteroColors.current
    val items = remember(groups) {
        mutableStateListOf<CardGroupEntity>().apply { addAll(groups) }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surfaceCard,
        titleContentColor = colors.textPrimary,
        textContentColor = colors.textPrimary,
        title = {
            Column {
                Text(
                    text = "Ordenar carpetas",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.textPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Usa las flechas para cambiar el orden",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textMuted
                )
            }
        },
        text = {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 360.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(items, key = { _, g -> g.id }) { index, group ->
                    val accent = GroupIconCatalog.parseColor(group.accentColorHex, colors.accent)
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = colors.surfaceElevated,
                        border = BorderStroke(1.dp, colors.outlineGhost),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(accent.copy(alpha = 0.20f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = GroupIconCatalog.iconFor(group.iconKey),
                                    contentDescription = null,
                                    tint = accent,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = group.name,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.textPrimary,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = {
                                    if (index > 0) {
                                        val moved = items.removeAt(index)
                                        items.add(index - 1, moved)
                                    }
                                },
                                enabled = index > 0,
                                modifier = Modifier.size(34.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.KeyboardArrowUp,
                                    contentDescription = "Subir",
                                    tint = if (index > 0) colors.textPrimary else colors.textMuted.copy(alpha = 0.35f)
                                )
                            }
                            IconButton(
                                onClick = {
                                    if (index < items.lastIndex) {
                                        val moved = items.removeAt(index)
                                        items.add(index + 1, moved)
                                    }
                                },
                                enabled = index < items.lastIndex,
                                modifier = Modifier.size(34.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.KeyboardArrowDown,
                                    contentDescription = "Bajar",
                                    tint = if (index < items.lastIndex) colors.textPrimary else colors.textMuted.copy(alpha = 0.35f)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSaveOrder(items.map { it.id }) },
                colors = TarjeteroColors.filledButtonColors(),
                border = TarjeteroColors.filledButtonBorder()
            ) {
                Text("Guardar orden")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = colors.textMuted)
            }
        }
    )
}
