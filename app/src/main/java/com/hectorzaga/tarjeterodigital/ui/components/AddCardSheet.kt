package com.hectorzaga.tarjeterodigital.ui.components

import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DocumentScanner
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.hectorzaga.tarjeterodigital.ui.theme.TarjeteroColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddCardSheet(
    groupName: String,
    frontUri: Uri?,
    backUri: Uri?,
    onTakeFrontPhoto: () -> Unit,
    onTakeBackPhoto: () -> Unit,
    onScanBothSidesMlKit: () -> Unit,
    onPickFrontGallery: () -> Unit,
    onPickBackGallery: () -> Unit,
    onClearFront: () -> Unit,
    onClearBack: () -> Unit,
    onSaveCard: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val colors = TarjeteroColors.current

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.surfaceCard,
        contentColor = colors.textPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column {
                Text(
                    text = "Nueva tarjeta de presentación",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.textPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Grupo: $groupName · Cámara nativa instantánea + auto-recorte y OCR",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textMuted
                )
            }

            // Captura rápida por cara con cámara nativa (sin lag ni desenfoque) o galería
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CardSideSlot(
                    label = "Frente",
                    uri = frontUri,
                    onCamera = onTakeFrontPhoto,
                    onGallery = onPickFrontGallery,
                    onClear = onClearFront,
                    modifier = Modifier.weight(1f)
                )
                CardSideSlot(
                    label = "Reverso (opcional)",
                    uri = backUri,
                    onCamera = onTakeBackPhoto,
                    onGallery = onPickBackGallery,
                    onClear = onClearBack,
                    modifier = Modifier.weight(1f)
                )
            }

            // Botón principal para crear la tarjeta y ejecutar OCR
            Button(
                onClick = onSaveCard,
                enabled = frontUri != null || backUri != null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = TarjeteroColors.filledButtonColors(),
                border = TarjeteroColors.filledButtonBorder()
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Crear tarjeta y extraer texto (OCR)",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
            }

            // Alternativa opcional: Escáner automático de Google ML Kit
            OutlinedButton(
                onClick = onScanBothSidesMlKit,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, colors.outlineGhost)
            ) {
                Icon(
                    imageVector = Icons.Rounded.DocumentScanner,
                    contentDescription = null,
                    tint = colors.textMuted,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Usar escáner de documentos Google (opcional)",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.textMuted
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

@Composable
private fun CardSideSlot(
    label: String,
    uri: Uri?,
    onCamera: () -> Unit,
    onGallery: () -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = TarjeteroColors.current
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = colors.textMuted
        )
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(BUSINESS_CARD_ASPECT_RATIO)
                .clickable { onCamera() },
            shape = RoundedCornerShape(14.dp),
            color = colors.surfaceElevated,
            border = BorderStroke(1.dp, colors.outlineGhost)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                if (uri != null) {
                    AsyncImage(
                        model = uri,
                        contentDescription = label,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(14.dp))
                    )
                    IconButton(
                        onClick = onClear,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(4.dp)
                            .size(28.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(colors.surfaceCard.copy(alpha = 0.85f))
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Quitar",
                            tint = colors.textPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CameraAlt,
                            contentDescription = null,
                            tint = colors.accentContent,
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Tomar foto",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.textPrimary,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            FilledTonalButton(
                onClick = onCamera,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(34.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.CameraAlt,
                    contentDescription = "Cámara",
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Foto", style = MaterialTheme.typography.labelSmall)
            }
            TextButton(
                onClick = onGallery,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(34.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.PhotoLibrary,
                    contentDescription = "Galería",
                    tint = colors.accentContent,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Galería", style = MaterialTheme.typography.labelSmall, color = colors.accentContent)
            }
        }
    }
}
