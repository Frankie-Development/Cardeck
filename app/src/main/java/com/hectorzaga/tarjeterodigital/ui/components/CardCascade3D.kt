package com.hectorzaga.tarjeterodigital.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.hectorzaga.tarjeterodigital.data.BusinessCardEntity
import com.hectorzaga.tarjeterodigital.ui.model.Cascade3DSettings
import kotlin.math.max
import kotlin.math.min

/**
 * Cascada 3D tipo billetera (inspirada en Google Wallet pero con perspectiva 3D ajustable).
 * - Las tarjetas traseras asoman por la parte superior en cascada con profundidad 3D,
 *   inclinación en X y escala decreciente configurables en tiempo real.
 * - La tarjeta frontal (inferior) se muestra completa al frente.
 * - Si hay muchas tarjetas, se puede desplazar verticalmente la cascada suavemente.
 */
@Composable
fun CardCascade3D(
    cards: List<BusinessCardEntity>,
    groupName: String,
    settings: Cascade3DSettings,
    onCardClick: (BusinessCardEntity) -> Unit,
    onAddCardClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (cards.isEmpty()) {
        EmptyGroupState(
            groupName = groupName,
            onAddCardClick = onAddCardClick,
            modifier = modifier
        )
        return
    }

    val density = LocalDensity.current
    val scrollState = rememberScrollState()
    var dragTilt by remember { mutableFloatStateOf(0f) }
    val animatedDragTilt by animateFloatAsState(
        targetValue = dragTilt,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "cascadeTilt"
    )

    // Orden visual: la tarjeta más reciente / destacada va al frente (abajo en la cascada)
    // y las anteriores se apilan detrás hacia arriba, exactamente como en la imagen de referencia.
    val stackedCards = remember(cards) { cards.reversed() }

    val stepDp = settings.cardSpacingDp.dp

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onDragEnd = { dragTilt = 0f },
                    onDragCancel = { dragTilt = 0f },
                    onVerticalDrag = { _, dragAmount ->
                        dragTilt = (dragTilt + dragAmount * 0.04f).coerceIn(-6f, 6f)
                    }
                )
            }
    ) {
        val horizontalPadding = 20.dp
        val cardWidthDp = maxWidth - horizontalPadding * 2
        val cardHeightDp = cardWidthDp / BUSINESS_CARD_ASPECT_RATIO
        val totalCascadeHeight = cardHeightDp + stepDp * max(0, stackedCards.size - 1) + 120.dp

        Box(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = horizontalPadding, vertical = 16.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(totalCascadeHeight),
                contentAlignment = Alignment.TopCenter
            ) {
                val lastIndex = stackedCards.lastIndex
                stackedCards.forEachIndexed { index, card ->
                    val depthFromFront = lastIndex - index // 0 = tarjeta frontal (abajo), mayor = más atrás (arriba)
                    val normalizedDepth = min(depthFromFront.toFloat(), 6f)

                    // Escala progresiva para profundidad 3D
                    val scale = (1f - normalizedDepth * settings.depthScaleStep).coerceAtLeast(0.72f)
                    // Inclinación 3D configurable: base + curvatura por profundidad
                    val baseRotationX = -(settings.baseTiltDeg + normalizedDepth * settings.depthTiltStepDeg)
                    val rotationX3d = (baseRotationX + animatedDragTilt).coerceIn(-48f, 12f)
                    // Desplazamiento vertical en cascada
                    val yOffsetPx = with(density) { (stepDp * index).toPx() }
                    val elevationPx = with(density) { (4 + (6 - normalizedDepth) * 3).coerceAtLeast(2f).dp.toPx() }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .zIndex(index.toFloat())
                            .graphicsLayer {
                                translationY = yOffsetPx
                                scaleX = scale
                                scaleY = scale
                                rotationX = rotationX3d
                                cameraDistance = settings.cameraDistance * density.density
                                transformOrigin = TransformOrigin(0.5f, 0.2f)
                                shadowElevation = elevationPx
                                shape = RoundedCornerShape(20.dp)
                                clip = true
                                alpha = (1f - max(0f, normalizedDepth - 5f) * 0.08f).coerceAtLeast(0.72f)
                            }
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                onCardClick(card)
                            }
                    ) {
                        BusinessCardFace(
                            card = card,
                            isBackSide = false,
                            showOverlayHeader = depthFromFront > 0 || card.frontImagePath.isNullOrBlank()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyGroupState(
    groupName: String,
    onAddCardClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Rounded.Style,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
            modifier = Modifier.size(64.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Sin tarjetas en \"$groupName\"",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Escanea ambas caras con recorte automático o sube imágenes desde tu galería para extraer el contacto con OCR.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(20.dp))
        Button(
            onClick = onAddCardClick,
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.AddAPhoto,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.size(8.dp))
            Text("Agregar tarjeta")
        }
    }
}
