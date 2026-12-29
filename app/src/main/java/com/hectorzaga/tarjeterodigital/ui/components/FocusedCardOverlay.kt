package com.hectorzaga.tarjeterodigital.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.ContactsContract
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.automirrored.rounded.Notes
import androidx.compose.material.icons.rounded.AlternateEmail
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DocumentScanner
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FlipCameraAndroid
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PersonAddAlt1
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.hectorzaga.tarjeterodigital.data.BusinessCardEntity
import com.hectorzaga.tarjeterodigital.ui.theme.TarjeteroColors
import kotlin.math.abs

private enum class ContactActionType {
    CALL,
    WHATSAPP,
    EMAIL
}

/**
 * Vista de tarjeta en foco:
 * - Las demás tarjetas desaparecen.
 * - Permite girar la tarjeta en 3D (180°) tocándola, arrastrándola horizontalmente o con el botón.
 * - Incluye un panel inferior deslizable que agrupa todo el contacto solo en texto.
 */
@Composable
fun FocusedCardOverlay(
    card: BusinessCardEntity,
    isFlipped: Boolean,
    onClose: () -> Unit,
    onToggleFlip: () -> Unit,
    onToggleFavorite: () -> Unit,
    onEditCard: () -> Unit,
    onDeleteCard: () -> Unit,
    onReRunOcr: () -> Unit,
    onAddOrReplaceBack: () -> Unit,
    onCopyFeedback: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    var isPanelExpanded by remember { mutableStateOf(false) }
    var dragAccumX by remember { mutableFloatStateOf(0f) }

    val rotationYAnim by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "cardFlip3D"
    )

    val panelHeight by animateDpAsState(
        targetValue = if (isPanelExpanded) 490.dp else 255.dp,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "bottomPanelHeight"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
    ) {
        // Barra superior minimalista del modo foco
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onClose) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Volver a la cascada"
                    )
                }
                Column {
                    Text(
                        text = if (isFlipped) "Reverso" else "Anverso",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Toca o desliza la tarjeta para girar",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onToggleFavorite) {
                    Icon(
                        imageVector = if (card.isFavorite) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                        contentDescription = "Favorita",
                        tint = if (card.isFavorite) Color(0xFFFACC15) else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onEditCard) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = "Editar contacto"
                    )
                }
                IconButton(onClick = onDeleteCard) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Eliminar tarjeta",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }

        // Zona central de la tarjeta con giro 3D
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 22.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                val showBack = rotationYAnim > 90f
                // Desvanecer la sombra hardware en cuanto inicia el giro (20°..160°) para evitar
                // el artefacto de sombra triangular de Android RenderNode/Skia durante el giro 3D.
                val flatShadowFactor = ((abs(rotationYAnim - 90f) - 70f) / 20f).coerceIn(0f, 1f)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .pointerInput(Unit) {
                            detectHorizontalDragGestures(
                                onDragStart = { dragAccumX = 0f },
                                onHorizontalDrag = { _, dragAmount ->
                                    dragAccumX += dragAmount
                                },
                                onDragEnd = {
                                    if (abs(dragAccumX) > 48f) {
                                        onToggleFlip()
                                    }
                                    dragAccumX = 0f
                                }
                            )
                        }
                        .clickable { onToggleFlip() }
                        .graphicsLayer {
                            rotationY = rotationYAnim
                            cameraDistance = 24f * density.density
                            shadowElevation = with(density) { (12f * flatShadowFactor).dp.toPx() }
                            shape = RoundedCornerShape(22.dp)
                            clip = true
                        }
                ) {
                    if (!showBack) {
                        BusinessCardFace(
                            card = card,
                            isBackSide = false,
                            cornerRadius = 22.dp,
                            showOverlayHeader = false
                        )
                    } else {
                        Box(
                            modifier = Modifier.graphicsLayer {
                                rotationY = 180f
                            }
                        ) {
                            BusinessCardFace(
                                card = card,
                                isBackSide = true,
                                cornerRadius = 22.dp,
                                showOverlayHeader = false,
                                onAddMissingBack = onAddOrReplaceBack
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Botón explícito para girar la tarjeta
                Surface(
                    onClick = onToggleFlip,
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    tonalElevation = 2.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FlipCameraAndroid,
                            contentDescription = "Girar tarjeta",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (isFlipped) "Ver anverso" else "Girar al reverso",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        // Panel inferior deslizable que agrupa todo el contacto solo en texto
        ContactBottomPanel(
            card = card,
            isExpanded = isPanelExpanded,
            onToggleExpand = { isPanelExpanded = !isPanelExpanded },
            onSetExpanded = { isPanelExpanded = it },
            onReRunOcr = onReRunOcr,
            onCopyText = { label, value ->
                copyToClipboard(context, label, value)
                onCopyFeedback("$label copiado")
            },
            onSaveToAndroidContacts = {
                launchSaveContactIntent(context, card)
            },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 210.dp)
                .height(panelHeight)
        )
    }
}

@Composable
private fun ContactBottomPanel(
    card: BusinessCardEntity,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onSetExpanded: (Boolean) -> Unit,
    onReRunOcr: () -> Unit,
    onCopyText: (String, String) -> Unit,
    onSaveToAndroidContacts: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showRawOcr by remember { mutableStateOf(false) }
    var pendingPickerAction by remember { mutableStateOf<ContactActionType?>(null) }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        tonalElevation = 6.dp,
        shadowElevation = 14.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            // Tirador y cabecera arrastrable
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .pointerInput(Unit) {
                        detectVerticalDragGestures { _, dragAmount ->
                            if (dragAmount < -18f) onSetExpanded(true)
                            else if (dragAmount > 18f) onSetExpanded(false)
                        }
                    }
                    .clickable { onToggleExpand() }
                    .padding(top = 10.dp, bottom = 8.dp, start = 20.dp, end = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .width(42.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f))
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = card.displayTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (card.displaySubtitle.isNotBlank()) {
                            Text(
                                text = card.displaySubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        FilledTonalIconButton(
                            onClick = {
                                val plain = card.toPlainContactText().ifBlank {
                                    listOf(card.rawFrontText, card.rawBackText)
                                        .filter { it.isNotBlank() }
                                        .joinToString("\n")
                                }
                                if (plain.isNotBlank()) {
                                    onCopyText("Contacto completo", plain)
                                }
                            },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ContentCopy,
                                contentDescription = "Copiar todo el contacto",
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = if (isExpanded) Icons.Rounded.ExpandMore else Icons.Rounded.ExpandLess,
                            contentDescription = if (isExpanded) "Contraer panel" else "Expandir panel",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Chips de acciones rápidas
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                if (card.phones.isNotEmpty()) {
                    item {
                        AssistChip(
                            onClick = {
                                if (card.phones.size == 1) {
                                    launchDial(context, card.phones.first())
                                } else {
                                    pendingPickerAction = ContactActionType.CALL
                                }
                            },
                            label = { Text("Llamar") },
                            leadingIcon = {
                                Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                        )
                    }
                    item {
                        AssistChip(
                            onClick = {
                                if (card.phones.size == 1) {
                                    launchWhatsApp(context, card.phones.first())
                                } else {
                                    pendingPickerAction = ContactActionType.WHATSAPP
                                }
                            },
                            label = { Text("WhatsApp") },
                            leadingIcon = {
                                Icon(
                                    Icons.AutoMirrored.Rounded.Chat,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        )
                    }
                }
                if (card.emails.isNotEmpty()) {
                    item {
                        AssistChip(
                            onClick = {
                                if (card.emails.size == 1) {
                                    launchEmail(context, card.emails.first())
                                } else {
                                    pendingPickerAction = ContactActionType.EMAIL
                                }
                            },
                            label = { Text("Correo") },
                            leadingIcon = {
                                Icon(Icons.Rounded.Email, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                        )
                    }
                }
                if (card.websites.isNotEmpty()) {
                    item {
                        AssistChip(
                            onClick = {
                                val raw = card.websites.first()
                                val url = if (raw.startsWith("http", ignoreCase = true)) raw else "https://$raw"
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                }
                            },
                            label = { Text("Web") },
                            leadingIcon = {
                                Icon(Icons.Rounded.Language, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                        )
                    }
                }
                item {
                    AssistChip(
                        onClick = onSaveToAndroidContacts,
                        label = { Text("Guardar en Contactos") },
                        leadingIcon = {
                            Icon(Icons.Rounded.PersonAddAlt1, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    )
                }
                item {
                    AssistChip(
                        onClick = onReRunOcr,
                        label = { Text("Re-escanear OCR") },
                        leadingIcon = {
                            Icon(Icons.Rounded.DocumentScanner, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Cuerpo agrupado solo en texto (seleccionable y copiable por campo)
            SelectionContainer {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (card.fullName.isNotBlank()) {
                        ContactTextRow(
                            icon = Icons.Rounded.Person,
                            label = "Nombre",
                            value = card.fullName,
                            onCopy = { onCopyText("Nombre", card.fullName) }
                        )
                    }
                    if (card.jobTitle.isNotBlank()) {
                        ContactTextRow(
                            icon = Icons.Rounded.Badge,
                            label = "Cargo",
                            value = card.jobTitle,
                            onCopy = { onCopyText("Cargo", card.jobTitle) }
                        )
                    }
                    if (card.company.isNotBlank()) {
                        ContactTextRow(
                            icon = Icons.Rounded.Business,
                            label = "Empresa",
                            value = card.company,
                            onCopy = { onCopyText("Empresa", card.company) }
                        )
                    }
                    card.phones.forEachIndexed { idx, phone ->
                        ContactTextRow(
                            icon = Icons.Rounded.Call,
                            label = if (card.phones.size > 1) "Teléfono ${idx + 1}" else "Teléfono",
                            value = phone,
                            onCopy = { onCopyText("Teléfono", phone) }
                        )
                    }
                    card.emails.forEachIndexed { idx, email ->
                        ContactTextRow(
                            icon = Icons.Rounded.Email,
                            label = if (card.emails.size > 1) "Correo ${idx + 1}" else "Correo",
                            value = email,
                            onCopy = { onCopyText("Correo", email) }
                        )
                    }
                    card.websites.forEach { web ->
                        ContactTextRow(
                            icon = Icons.Rounded.Language,
                            label = "Sitio web",
                            value = web,
                            onCopy = { onCopyText("Sitio web", web) }
                        )
                    }
                    card.socials.forEach { social ->
                        ContactTextRow(
                            icon = Icons.Rounded.AlternateEmail,
                            label = "Red social",
                            value = social,
                            onCopy = { onCopyText("Red social", social) }
                        )
                    }
                    if (card.address.isNotBlank()) {
                        ContactTextRow(
                            icon = Icons.Rounded.LocationOn,
                            label = "Dirección",
                            value = card.address,
                            onCopy = { onCopyText("Dirección", card.address) }
                        )
                    }
                    if (card.notes.isNotBlank()) {
                        ContactTextRow(
                            icon = Icons.AutoMirrored.Rounded.Notes,
                            label = "Notas",
                            value = card.notes,
                            onCopy = { onCopyText("Notas", card.notes) }
                        )
                    }

                    // Bloque de texto crudo detectado por ML Kit (Google Lens OCR)
                    if (card.rawFrontText.isNotBlank() || card.rawBackText.isNotBlank()) {
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 4.dp),
                            color = MaterialTheme.colorScheme.outlineVariant
                        )
                        TextButton(
                            onClick = { showRawOcr = !showRawOcr },
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text(
                                text = if (showRawOcr) "Ocultar texto OCR detectado" else "Ver todo el texto OCR detectado",
                                style = MaterialTheme.typography.labelLarge
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = if (showRawOcr) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        AnimatedVisibility(
                            visible = showRawOcr,
                            enter = expandVertically(),
                            exit = shrinkVertically()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (card.rawFrontText.isNotBlank()) {
                                    Text(
                                        text = "ANVERSO",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = card.rawFrontText,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                if (card.rawBackText.isNotBlank()) {
                                    Text(
                                        text = "REVERSO",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = card.rawBackText,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }

    pendingPickerAction?.let { action ->
        val (title, icon, options) = when (action) {
            ContactActionType.CALL -> Triple("Seleccionar número para llamar", Icons.Rounded.Call, card.phones)
            ContactActionType.WHATSAPP -> Triple("Seleccionar número para WhatsApp", Icons.AutoMirrored.Rounded.Chat, card.phones)
            ContactActionType.EMAIL -> Triple("Seleccionar correo", Icons.Rounded.Email, card.emails)
        }
        ContactOptionPickerDialog(
            title = title,
            icon = icon,
            options = options,
            onSelect = { selected ->
                pendingPickerAction = null
                when (action) {
                    ContactActionType.CALL -> launchDial(context, selected)
                    ContactActionType.WHATSAPP -> launchWhatsApp(context, selected)
                    ContactActionType.EMAIL -> launchEmail(context, selected)
                }
            },
            onDismiss = { pendingPickerAction = null }
        )
    }
}

@Composable
private fun ContactOptionPickerDialog(
    title: String,
    icon: ImageVector,
    options: List<String>,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = TarjeteroColors.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surfaceCard,
        titleContentColor = colors.textPrimary,
        textContentColor = colors.textPrimary,
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = colors.textPrimary,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                options.forEach { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.surfaceElevated)
                            .clickable { onSelect(item) }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = colors.accentContent,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = item,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textPrimary,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = colors.textMuted)
            }
        }
    )
}

private fun launchDial(context: Context, phone: String) {
    runCatching {
        context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone")))
    }
}

private fun launchWhatsApp(context: Context, rawPhone: String) {
    val trimmed = rawPhone.trim()
    val digitsOnly = trimmed.filter { it.isDigit() }
    if (digitsOnly.isEmpty()) return
    val normalized = if (!trimmed.startsWith("+") && digitsOnly.length == 9 && digitsOnly.startsWith("9")) {
        "51$digitsOnly"
    } else {
        digitsOnly
    }
    runCatching {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$normalized")))
    }
}

private fun launchEmail(context: Context, email: String) {
    runCatching {
        context.startActivity(Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$email")))
    }
}

@Composable
private fun ContactTextRow(
    icon: ImageVector,
    label: String,
    value: String,
    onCopy: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .clickable { onCopy() }
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Medium
            )
        }
        Icon(
            imageVector = Icons.Rounded.ContentCopy,
            contentDescription = "Copiar $label",
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
            modifier = Modifier.size(16.dp)
        )
    }
}

private fun copyToClipboard(context: Context, label: String, text: String) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    cm.setPrimaryClip(ClipData.newPlainText(label, text))
}

private fun launchSaveContactIntent(context: Context, card: BusinessCardEntity) {
    val intent = Intent(ContactsContract.Intents.Insert.ACTION).apply {
        type = ContactsContract.RawContacts.CONTENT_TYPE
        if (card.fullName.isNotBlank()) putExtra(ContactsContract.Intents.Insert.NAME, card.fullName)
        if (card.company.isNotBlank()) putExtra(ContactsContract.Intents.Insert.COMPANY, card.company)
        if (card.jobTitle.isNotBlank()) putExtra(ContactsContract.Intents.Insert.JOB_TITLE, card.jobTitle)
        if (card.phones.isNotEmpty()) putExtra(ContactsContract.Intents.Insert.PHONE, card.phones.first())
        if (card.phones.size > 1) putExtra(ContactsContract.Intents.Insert.SECONDARY_PHONE, card.phones[1])
        if (card.emails.isNotEmpty()) putExtra(ContactsContract.Intents.Insert.EMAIL, card.emails.first())
        if (card.emails.size > 1) putExtra(ContactsContract.Intents.Insert.SECONDARY_EMAIL, card.emails[1])
        if (card.address.isNotBlank()) putExtra(ContactsContract.Intents.Insert.POSTAL, card.address)
        val extraNotes = buildString {
            if (card.websites.isNotEmpty()) appendLine("Web: ${card.websites.joinToString(", ")}")
            if (card.socials.isNotEmpty()) appendLine("Redes: ${card.socials.joinToString(", ")}")
            if (card.notes.isNotBlank()) appendLine(card.notes)
        }.trim()
        if (extraNotes.isNotBlank()) putExtra(ContactsContract.Intents.Insert.NOTES, extraNotes)
    }
    runCatching { context.startActivity(intent) }
}
