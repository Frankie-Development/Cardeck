package com.frankie.dev.cardeck.transfer

import android.net.Uri
import kotlinx.coroutines.flow.StateFlow
import java.security.SecureRandom

/**
 * Enlace versionado contenido en el código QR de transferencia de Cardeck.
 * Soporta transferencia P2P offline (Nearby Connections) y deja listo el formato
 * para el futuro relay cifrado en Cloudflare Worker.
 */
sealed interface CardTransferLink {
    data class Nearby(val sessionToken: String) : CardTransferLink
    data class Relay(val transferId: String, val encryptionKey: String) : CardTransferLink
}

object CardTransferProtocol {
    const val SCHEME = "cardeck"
    const val HOST_V1 = "v1"
    const val PATH_NEARBY = "/nearby"
    const val PATH_RELAY = "/relay"

    private const val TOKEN_ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
    private val secureRandom = SecureRandom()

    fun generateSessionToken(length: Int = 6): String {
        val sb = StringBuilder(length)
        repeat(length) {
            sb.append(TOKEN_ALPHABET[secureRandom.nextInt(TOKEN_ALPHABET.length)])
        }
        return sb.toString()
    }

    fun buildNearbyUri(sessionToken: String): String {
        val clean = sessionToken.trim().uppercase()
        return "$SCHEME://$HOST_V1$PATH_NEARBY?s=$clean"
    }

    fun buildRelayUri(transferId: String, encryptionKey: String): String {
        return "$SCHEME://$HOST_V1$PATH_RELAY?id=${Uri.encode(transferId)}&k=${Uri.encode(encryptionKey)}"
    }

    fun parse(raw: String?): CardTransferLink? {
        if (raw.isNullOrBlank()) return null
        val uri = runCatching { Uri.parse(raw.trim()) }.getOrNull() ?: return null
        if (!uri.scheme.equals(SCHEME, ignoreCase = true)) return null
        if (!uri.host.equals(HOST_V1, ignoreCase = true)) return null

        return when (uri.path?.lowercase()) {
            PATH_NEARBY -> {
                val token = uri.getQueryParameter("s")?.trim()?.uppercase()
                if (!token.isNullOrEmpty() && token.length in 4..16) {
                    CardTransferLink.Nearby(token)
                } else {
                    null
                }
            }
            PATH_RELAY -> {
                val id = uri.getQueryParameter("id")?.trim()
                val key = uri.getQueryParameter("k")?.trim()
                if (!id.isNullOrEmpty() && !key.isNullOrEmpty()) {
                    CardTransferLink.Relay(transferId = id, encryptionKey = key)
                } else {
                    null
                }
            }
            else -> null
        }
    }
}

sealed interface CardTransferState {
    data object Idle : CardTransferState
    data object Preparing : CardTransferState
    data class MissingPermissions(val permissions: List<String>) : CardTransferState
    data class RadiosDisabled(
        val bluetoothOff: Boolean,
        val wifiOff: Boolean,
        val locationOff: Boolean
    ) : CardTransferState
    data class Advertising(
        val sessionToken: String,
        val qrPayload: String,
        val cardTitle: String
    ) : CardTransferState
    data class Discovering(val sessionToken: String) : CardTransferState
    data class Connecting(val peerLabel: String) : CardTransferState
    data class Transferring(
        val progress: Float,
        val isSending: Boolean
    ) : CardTransferState
    data class SentSuccess(val cardTitle: String) : CardTransferState
    data class ReceivedSuccess(val fileUri: Uri) : CardTransferState
    data class Error(
        val message: String,
        val canFallbackToFile: Boolean = true
    ) : CardTransferState
}

interface CardTransferTransport {
    val state: StateFlow<CardTransferState>
    fun cancel()
}
