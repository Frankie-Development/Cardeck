package com.hectorzaga.tarjeterodigital.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.hectorzaga.tarjeterodigital.BuildConfig
import com.hectorzaga.tarjeterodigital.ui.theme.TarjeteroColors
import com.hectorzaga.tarjeterodigital.update.AppReleaseInfo
import com.hectorzaga.tarjeterodigital.update.AppUpdateStatus
import com.hectorzaga.tarjeterodigital.update.AppUpdateUiState
import kotlin.math.roundToInt

@Composable
fun UpdateAvailableDialog(
    updateState: AppUpdateUiState,
    onStartUpdate: (AppReleaseInfo) -> Unit,
    onInstallReadyApk: () -> Unit,
    onOpenInstallPermission: () -> Unit,
    onRemindLater: () -> Unit
) {
    val release = updateState.availableRelease ?: return
    val colors = TarjeteroColors.current
    val status = updateState.status
    val isDownloading = status is AppUpdateStatus.Downloading
    val isReady = status is AppUpdateStatus.ReadyToInstall

    AlertDialog(
        onDismissRequest = { if (!isDownloading) onRemindLater() },
        containerColor = colors.surfaceCard,
        titleContentColor = colors.textPrimary,
        textContentColor = colors.textPrimary,
        icon = {
            Icon(
                imageVector = if (updateState.needsInstallPermission) Icons.Rounded.Security else Icons.Rounded.SystemUpdate,
                contentDescription = null,
                tint = colors.accentContent,
                modifier = Modifier.size(30.dp)
            )
        },
        title = {
            Text(
                text = if (updateState.needsInstallPermission) {
                    "Permiso de instalación"
                } else {
                    "Nueva actualización disponible"
                },
                style = MaterialTheme.typography.titleLarge,
                color = colors.textPrimary,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 320.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (updateState.needsInstallPermission) {
                    Text(
                        text = "Para instalar la actualización desde GitHub, habilita \"Permitir desde esta fuente\" para Tarjetero Digital y luego vuelve a tocar Actualizar.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textMuted
                    )
                } else {
                    val sizeMb = if (release.sizeBytes > 0L) {
                        String.format(" · %.1f MB", release.sizeBytes / (1024f * 1024f))
                    } else {
                        ""
                    }
                    Text(
                        text = "v${BuildConfig.BASE_VERSION_NAME} → v${release.version}$sizeMb",
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.accentContent,
                        fontWeight = FontWeight.SemiBold
                    )

                    if (release.releaseNotes.isNotBlank()) {
                        Text(
                            text = release.releaseNotes.trim(),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textMuted
                        )
                    } else {
                        Text(
                            text = "Se encontró una versión más reciente publicada en GitHub (${release.assetName}).",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textMuted
                        )
                    }

                    if (isDownloading) {
                        val progress = (status as AppUpdateStatus.Downloading).progress
                        Spacer(modifier = Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = { progress.coerceIn(0f, 1f) },
                            color = colors.accent,
                            trackColor = colors.surfaceElevated,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(999.dp))
                        )
                        Text(
                            text = "Descargando actualización... ${(progress * 100f).roundToInt()}%",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textMuted
                        )
                    } else if (isReady) {
                        Text(
                            text = "Descarga completa. Toca Instalar si el instalador no se abrió automáticamente.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.ledGreen
                        )
                    }
                }
            }
        },
        confirmButton = {
            when {
                updateState.needsInstallPermission -> {
                    Button(
                        onClick = onOpenInstallPermission,
                        colors = TarjeteroColors.filledButtonColors(),
                        border = TarjeteroColors.filledButtonBorder()
                    ) {
                        Text("Abrir permisos")
                    }
                }
                isReady -> {
                    Button(
                        onClick = onInstallReadyApk,
                        colors = TarjeteroColors.filledButtonColors(),
                        border = TarjeteroColors.filledButtonBorder()
                    ) {
                        Text("Instalar ahora")
                    }
                }
                else -> {
                    Button(
                        onClick = { onStartUpdate(release) },
                        enabled = !isDownloading,
                        colors = TarjeteroColors.filledButtonColors(),
                        border = TarjeteroColors.filledButtonBorder()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Download,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isDownloading) "Descargando..." else "Actualizar")
                        }
                    }
                }
            }
        },
        dismissButton = {
            if (!isDownloading) {
                TextButton(onClick = onRemindLater) {
                    Text("Recordar más tarde", color = colors.textMuted)
                }
            }
        }
    )
}
