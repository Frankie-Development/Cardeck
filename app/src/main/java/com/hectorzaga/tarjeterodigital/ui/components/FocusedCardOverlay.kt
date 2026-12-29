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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AlternateEmail
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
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
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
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
import com.hectorzaga.tarjeterodigital.data.CardGroupEntity
import com.hectorzaga.tarjeterodigital.ui.theme.TarjeteroColors
import kotlin.math.abs

private enum class ContactActionType {
    CALL,
    WHATSAPP,
    EMAIL
}

@Composable
fun FocusedCardOverlay(
    card: BusinessCardEntity,
    groups: List<CardGroupEntity>,
    isFlipped: Boolean,
    onClose: () -> Unit,
    onToggleFlip: () -> Unit,
    onToggleFavorite: () -> Unit,
    onSaveCard: (BusinessCardEntity) -> Unit,
    onDeleteCard: () -> Unit,
    onReRunOcr: () -> Unit,
    onRetakeFrontPhoto: () -> Unit,
    onPickFrontGallery: () -> Unit,
    onRetakeBackPhoto: () -> Unit,
    onPickBackGallery: () -> Unit,
    onCopyFeedback: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val colors = TarjeteroColors.current

    var isEditingInline by remember(card.id) { mutableStateOf(false) }
    var isPanelExpanded by remember { mutableStateOf(false) }
    var showPhotoSourceModal by remember(card.id) { mutableStateOf<Boolean?>(null) } // true = anverso, false = reverso
    var dragAccumX by remember { mutableFloatStateOf(0f) }

    val effectivePanelExpanded = isEditingInline || isPanelExpanded

    val rotationYAnim by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "cardFlip3D"
    )

    val panelHeight by animateDpAsState(
        targetValue = when {
            isEditingInline -> 530.dp
            effectivePanelExpanded -> 490.dp
            else -> 255.dp
        },
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "bottomPanelHeight"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.canvas)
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
                IconButton(onClick = {
                    if (isEditingInline) isEditingInline = false else onClose()
                }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = if (isEditingInline) "Cancelar edición" else "Volver a la cascada",
                        tint = colors.textPrimary
                    )
                }
                Column {
                    Text(
                        text = if (isFlipped) "Reverso" else "Anverso",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Toca o desliza la tarjeta para girar",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textMuted
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onToggleFavorite) {
                    Icon(
                        imageVector = if (card.isFavorite) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                        contentDescription = "Favorita",
                        tint = if (card.isFavorite) Color(0xFFFACC15) else colors.textMuted
                    )
                }
                IconButton(onClick = { isEditingInline = !isEditingInline }) {
                    Icon(
                        imageVector = if (isEditingInline) Icons.Rounded.Close else Icons.Rounded.Edit,
                        contentDescription = if (isEditingInline) "Cerrar edición" else "Editar contacto",
                        tint = if (isEditingInline) colors.accentContent else colors.textPrimary
                    )
                }
                IconButton(onClick = onDeleteCard) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Eliminar tarjeta",
                        tint = colors.redError
                    )
                }
            }
        }

        // Zona central de la tarjeta con giro 3D + botón directo para volver a tomar/reemplazar foto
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
                                onAddMissingBack = { showPhotoSourceModal = false }
                            )
                        }
                    }

                    // Ícono en la misma tarjeta para volver a tomar foto o reemplazar por imágenes
                    Surface(
                        onClick = { showPhotoSourceModal = !isFlipped },
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.62f),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(10.dp)
                            .size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.CameraAlt,
                                contentDescription = if (isFlipped) "Cambiar foto del reverso" else "Cambiar foto del anverso",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Surface(
                    onClick = onToggleFlip,
                    shape = CircleShape,
                    color = colors.surfaceElevated,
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
                            tint = colors.accentContent,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (isFlipped) "Ver anverso" else "Girar al reverso",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.textPrimary,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        // Panel inferior deslizable: vista en texto o edición directa en línea
        if (isEditingInline) {
            InlineEditBottomPanel(
                card = card,
                groups = groups,
                onSave = { updated ->
                    onSaveCard(updated)
                    isEditingInline = false
                },
                onCancel = { isEditingInline = false },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 260.dp)
                    .height(panelHeight)
            )
        } else {
            ContactBottomPanel(
                card = card,
                isExpanded = effectivePanelExpanded,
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

    // Modal para volver a tomar foto (escáner/cámara) o reemplazar desde imágenes/galería
    showPhotoSourceModal?.let { isFront ->
        val sideLabel = if (isFront) "anverso" else "reverso"
        AlertDialog(
            onDismissRequest = { showPhotoSourceModal = null },
            containerColor = colors.surfaceCard,
            titleContentColor = colors.textPrimary,
            textContentColor = colors.textPrimary,
            title = {
                Text(
                    text = "Cambiar foto del $sideLabel",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Elige si quieres volver a tomar la foto o reemplazarla con una imagen de tu galería.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textMuted
                    )
                    Button(
                        onClick = {
                            showPhotoSourceModal = null
                            if (isFront) onRetakeFrontPhoto() else onRetakeBackPhoto()
                        },
                        colors = TarjeteroColors.filledButtonColors(),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.DocumentScanner, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Volver a tomar foto")
                    }
                    OutlinedButton(
                        onClick = {
                            showPhotoSourceModal = null
                            if (isFront) onPickFrontGallery() else onPickBackGallery()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Reemplazar desde imágenes")
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showPhotoSourceModal = null }) {
                    Text("Cancelar", color = colors.textMuted)
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun InlineEditBottomPanel(
    card: BusinessCardEntity,
    groups: List<CardGroupEntity>,
    onSave: (BusinessCardEntity) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = TarjeteroColors.current

    var fullName by remember(card.id) { mutableStateOf(card.fullName) }
    var jobTitle by remember(card.id) { mutableStateOf(card.jobTitle) }
    var company by remember(card.id) { mutableStateOf(card.company) }
    val phones = remember(card.id) {
        mutableStateListOf<String>().apply {
            if (card.phones.isEmpty()) add("") else addAll(card.phones)
        }
    }
    val emails = remember(card.id) {
        mutableStateListOf<String>().apply {
            if (card.emails.isEmpty()) add("") else addAll(card.emails)
        }
    }
    val websites = remember(card.id) {
        mutableStateListOf<String>().apply {
            if (card.websites.isEmpty()) add("") else addAll(card.websites)
        }
    }
    val socials = remember(card.id) {
        mutableStateListOf<String>().apply {
            if (card.socials.isEmpty()) add("") else addAll(card.socials)
        }
    }
    var address by remember(card.id) { mutableStateOf(card.address) }
    var notes by remember(card.id) { mutableStateOf(card.notes) }
    var selectedGroupId by remember(card.id) { mutableLongStateOf(card.groupId) }
    var groupMenuExpanded by remember { mutableStateOf(false) }

    val selectedGroupName = groups.firstOrNull { it.id == selectedGroupId }?.name ?: "Carpeta"

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        color = colors.surfaceCard,
        tonalElevation = 6.dp,
        shadowElevation = 14.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Editar contacto",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary,
                    fontWeight = FontWeight.Bold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TextButton(onClick = onCancel) {
                        Text("Cancelar", color = colors.textMuted)
                    }
                    Button(
                        onClick = {
                            onSave(
                                card.copy(
                                    groupId = selectedGroupId,
                                    fullName = fullName.trim(),
                                    jobTitle = jobTitle.trim(),
                                    company = company.trim(),
                                    phonesJson = BusinessCardEntity.encodeStringList(phones),
                                    emailsJson = BusinessCardEntity.encodeStringList(emails),
                                    websitesJson = BusinessCardEntity.encodeStringList(websites),
                                    socialsJson = BusinessCardEntity.encodeStringList(socials),
                                    address = address.trim(),
                                    notes = notes.trim()
                                )
                            )
                        },
                        colors = TarjeteroColors.filledButtonColors(),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Guardar")
                    }
                }
            }

            HorizontalDivider(color = colors.outlineGhost)

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ExposedDropdownMenuBox(
                    expanded = groupMenuExpanded,
                    onExpandedChange = { groupMenuExpanded = !groupMenuExpanded }
                ) {
                    OutlinedTextField(
                        value = selectedGroupName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Carpeta") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = groupMenuExpanded) },
                        colors = TarjeteroColors.outlinedTextFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    )
                    ExposedDropdownMenu(
                        expanded = groupMenuExpanded,
                        onDismissRequest = { groupMenuExpanded = false }
                    ) {
                        groups.forEach { group ->
                            DropdownMenuItem(
                                text = { Text(group.name) },
                                onClick = {
                                    selectedGroupId = group.id
                                    groupMenuExpanded = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = { Text("Nombre completo") },
                    singleLine = true,
                    colors = TarjeteroColors.outlinedTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = jobTitle,
                    onValueChange = { jobTitle = it },
                    label = { Text("Cargo") },
                    singleLine = true,
                    colors = TarjeteroColors.outlinedTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = company,
                    onValueChange = { company = it },
                    label = { Text("Empresa") },
                    singleLine = true,
                    colors = TarjeteroColors.outlinedTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )

                RepeatableFieldSection(
                    title = "Teléfonos",
                    addLabel = "Agregar teléfono",
                    values = phones,
                    placeholder = "Ej. +51 999 888 777"
                )
                RepeatableFieldSection(
                    title = "Correos",
                    addLabel = "Agregar correo",
                    values = emails,
                    placeholder = "Ej. contacto@empresa.com"
                )
                RepeatableFieldSection(
                    title = "Sitios web",
                    addLabel = "Agregar web",
                    values = websites,
                    placeholder = "Ej. www.empresa.com"
                )
                RepeatableFieldSection(
                    title = "Redes sociales",
                    addLabel = "Agregar red social",
                    values = socials,
                    placeholder = "Ej. @usuario o linkedin.com/in/..."
                )

                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("Dirección") },
                    maxLines = 2,
                    colors = TarjeteroColors.outlinedTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notas") },
                    maxLines = 3,
                    colors = TarjeteroColors.outlinedTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun RepeatableFieldSection(
    title: String,
    addLabel: String,
    values: MutableList<String>,
    placeholder: String
) {
    val colors = TarjeteroColors.current
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = colors.textPrimary,
                fontWeight = FontWeight.Medium
            )
            TextButton(
                onClick = { values.add("") },
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(addLabel, style = MaterialTheme.typography.labelMedium)
            }
        }
        values.forEachIndexed { index, item ->
            OutlinedTextField(
                value = item,
                onValueChange = { values[index] = it },
                placeholder = { Text(placeholder, color = colors.textMuted) },
                singleLine = true,
                trailingIcon = if (values.size > 1) {
                    {
                        IconButton(onClick = { values.removeAt(index) }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Quitar campo",
                                tint = colors.textMuted,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                } else null,
                colors = TarjeteroColors.outlinedTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
        }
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
    val colors = TarjeteroColors.current
    var showRawOcr by remember { mutableStateOf(false) }
    var pendingPickerAction by remember { mutableStateOf<ContactActionType?>(null) }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        color = colors.surfaceCard,
        tonalElevation = 6.dp,
        shadowElevation = 14.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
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
                        .background(colors.textMuted.copy(alpha = 0.35f))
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
                            color = colors.textPrimary,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (card.displaySubtitle.isNotBlank()) {
                            Text(
                                text = card.displaySubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textMuted,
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
                            tint = colors.textMuted
                        )
                    }
                }
            }

            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                if (card.phones.isNotEmpty()) {
                    item {
                        AssistChip(
                            onClick = {
                                if (card.phones.size == 1) launchDial(context, card.phones.first())
                                else pendingPickerAction = ContactActionType.CALL
                            },
                            label = { Text("Llamar") },
                            leadingIcon = { Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        )
                    }
                    item {
                        AssistChip(
                            onClick = {
                                if (card.phones.size == 1) launchWhatsApp(context, card.phones.first())
                                else pendingPickerAction = ContactActionType.WHATSAPP
                            },
                            label = { Text("WhatsApp") },
                            leadingIcon = { Icon(Icons.AutoMirrored.Rounded.Chat, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        )
                    }
                }
                if (card.emails.isNotEmpty()) {
                    item {
                        AssistChip(
                            onClick = {
                                if (card.emails.size == 1) launchEmail(context, card.emails.first())
                                else pendingPickerAction = ContactActionType.EMAIL
                            },
                            label = { Text("Correo") },
                            leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        )
                    }
                }
                if (card.websites.isNotEmpty()) {
                    item {
                        AssistChip(
                            onClick = {
                                val raw = card.websites.first()
                                val url = if (raw.startsWith("http", ignoreCase = true)) raw else "https://$raw"
                                runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
                            },
                            label = { Text("Web") },
                            leadingIcon = { Icon(Icons.Rounded.Language, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        )
                    }
                }
                item {
                    AssistChip(
                        onClick = onSaveToAndroidContacts,
                        label = { Text("Guardar en Contactos") },
                        leadingIcon = { Icon(Icons.Rounded.PersonAddAlt1, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    )
                }
                item {
                    AssistChip(
                        onClick = onReRunOcr,
                        label = { Text("Re-escanear OCR") },
                        leadingIcon = { Icon(Icons.Rounded.DocumentScanner, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    )
                }
            }

            HorizontalDivider(color = colors.outlineGhost)

            SelectionContainer {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (card.fullName.isNotBlank()) {
                        ContactTextRow(Icons.Rounded.Person, "Nombre", card.fullName) { onCopyText("Nombre", card.fullName) }
                    }
                    if (card.jobTitle.isNotBlank()) {
                        ContactTextRow(Icons.Rounded.Badge, "Cargo", card.jobTitle) { onCopyText("Cargo", card.jobTitle) }
                    }
                    if (card.company.isNotBlank()) {
                        ContactTextRow(Icons.Rounded.Business, "Empresa", card.company) { onCopyText("Empresa", card.company) }
                    }
                    card.phones.forEachIndexed { idx, phone ->
                        ContactTextRow(
                            Icons.Rounded.Call,
                            if (card.phones.size > 1) "Teléfono ${idx + 1}" else "Teléfono",
                            phone
                        ) { onCopyText("Teléfono", phone) }
                    }
                    card.emails.forEachIndexed { idx, email ->
                        ContactTextRow(
                            Icons.Rounded.Email,
                            if (card.emails.size > 1) "Correo ${idx + 1}" else "Correo",
                            email
                        ) { onCopyText("Correo", email) }
                    }
                    card.websites.forEach { web ->
                        ContactTextRow(Icons.Rounded.Language, "Sitio web", web) { onCopyText("Sitio web", web) }
                    }
                    card.socials.forEach { social ->
                        ContactTextRow(Icons.Rounded.AlternateEmail, "Red social", social) { onCopyText("Red social", social) }
                    }
                    if (card.address.isNotBlank()) {
                        ContactTextRow(Icons.Rounded.LocationOn, "Dirección", card.address) { onCopyText("Dirección", card.address) }
                    }
                    if (card.notes.isNotBlank()) {
                        ContactTextRow(Icons.AutoMirrored.Rounded.Notes, "Notas", card.notes) { onCopyText("Notas", card.notes) }
                    }

                    if (card.rawFrontText.isNotBlank() || card.rawBackText.isNotBlank()) {
                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = colors.outlineGhost)
                        TextButton(onClick = { showRawOcr = !showRawOcr }, contentPadding = PaddingValues(0.dp)) {
                            Text(
                                text = if (showRawOcr) "Ocultar texto OCR detectado" else "Ver todo el texto OCR detectado",
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.accentContent
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = if (showRawOcr) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                contentDescription = null,
                                tint = colors.accentContent,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        AnimatedVisibility(visible = showRawOcr, enter = expandVertically(), exit = shrinkVertically()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(colors.surfaceElevated)
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (card.rawFrontText.isNotBlank()) {
                                    Text("ANVERSO", style = MaterialTheme.typography.labelSmall, color = colors.accentContent, fontWeight = FontWeight.Bold)
                                    Text(card.rawFrontText, style = MaterialTheme.typography.bodySmall, color = colors.textPrimary)
                                }
                                if (card.rawBackText.isNotBlank()) {
                                    Text("REVERSO", style = MaterialTheme.typography.labelSmall, color = colors.accentContent, fontWeight = FontWeight.Bold)
                                    Text(card.rawBackText, style = MaterialTheme.typography.bodySmall, color = colors.textPrimary)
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
        title = { Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) },
        text = {
            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
                        Icon(icon, contentDescription = null, tint = colors.accentContent, modifier = Modifier.size(18.dp))
                        Text(item, style = MaterialTheme.typography.bodyMedium, color = colors.textPrimary, fontWeight = FontWeight.Medium)
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar", color = colors.textMuted) } }
    )
}

private fun launchDial(context: Context, phone: String) {
    runCatching { context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone"))) }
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
    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$normalized"))) }
}

private fun launchEmail(context: Context, email: String) {
    runCatching { context.startActivity(Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$email"))) }
}

@Composable
private fun ContactTextRow(
    icon: ImageVector,
    label: String,
    value: String,
    onCopy: () -> Unit
) {
    val colors = TarjeteroColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(colors.surfaceElevated)
            .clickable { onCopy() }
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = colors.accentContent, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = colors.textMuted)
            Text(value, style = MaterialTheme.typography.bodyMedium, color = colors.textPrimary, fontWeight = FontWeight.Medium)
        }
        Icon(Icons.Rounded.ContentCopy, contentDescription = "Copiar $label", tint = colors.textMuted.copy(alpha = 0.7f), modifier = Modifier.size(16.dp))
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
