package com.frankie.dev.cardeck.data

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.util.UUID
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Contenido portable de una tarjeta individual compartida (.cardeck).
 * Incluye todos los campos, imágenes (anverso/reverso) y códigos QR, excluyendo carpetas.
 */
@Serializable
data class SharedCardPayload(
    val formatVersion: Int = 1,
    val type: String = "cardeck_card",
    val cardUid: String = "",
    val exportedAt: Long = System.currentTimeMillis(),
    val frontImageEntry: String? = null,
    val backImageEntry: String? = null,
    val accentColorHex: String = "#0F766E",
    val fullName: String = "",
    val jobTitle: String = "",
    val company: String = "",
    val phones: List<String> = emptyList(),
    val emails: List<String> = emptyList(),
    val websites: List<String> = emptyList(),
    val socials: List<String> = emptyList(),
    val qrCodes: List<String> = emptyList(),
    val address: String = "",
    val notes: String = "",
    val rawFrontText: String = "",
    val rawBackText: String = ""
) {
    val displayTitle: String
        get() = when {
            fullName.isNotBlank() -> fullName.trim()
            company.isNotBlank() -> company.trim()
            emails.isNotEmpty() -> emails.first().trim()
            phones.isNotEmpty() -> phones.first().trim()
            else -> "Tarjeta sin nombre"
        }

    val displaySubtitle: String
        get() = listOf(jobTitle.trim(), company.trim())
            .filter { it.isNotBlank() }
            .joinToString(" · ")
}

/**
 * Exporta una tarjeta individual como:
 * 1) Paquete completo .cardeck (ZIP con card.json + fotos + QRs, sin carpetas)
 * 2) Contacto vCard 3.0 (.vcf) compatible con Contactos de Android/iOS y WhatsApp
 * 3) Texto plano listo para compartir vía Intent.ACTION_SEND
 *
 * También permite importar archivos .cardeck recibidos por WhatsApp, correo o archivos.
 */
class CardShareManager(
    private val context: Context,
    private val dao: CardeckDao
) {
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
    }

    private val shareDir: File
        get() = File(context.cacheDir, "shared_cards").apply { if (!exists()) mkdirs() }

    private val cardsDir: File
        get() = File(context.filesDir, "cards").apply { if (!exists()) mkdirs() }

    suspend fun exportCardPackageToFile(card: BusinessCardEntity): File =
        withContext(Dispatchers.IO) {
            pruneOldSharedFiles()
            val fileName = "${sanitizeFileName(card.displayTitle)}.cardeck"
            val outFile = File(shareDir, fileName)

            val imageFiles = linkedMapOf<String, File>()
            val frontEntry = card.frontImagePath?.let { path ->
                val f = File(path)
                if (f.exists()) {
                    val entry = "images/front.jpg"
                    imageFiles[entry] = f
                    entry
                } else null
            }
            val backEntry = card.backImagePath?.let { path ->
                val f = File(path)
                if (f.exists()) {
                    val entry = "images/back.jpg"
                    imageFiles[entry] = f
                    entry
                } else null
            }

            val resolvedCardUid = card.cardUid.ifBlank { CardUidGenerator.generate(card.phones) }
            val payload = SharedCardPayload(
                cardUid = resolvedCardUid,
                frontImageEntry = frontEntry,
                backImageEntry = backEntry,
                accentColorHex = card.accentColorHex,
                fullName = card.fullName,
                jobTitle = card.jobTitle,
                company = card.company,
                phones = card.phones,
                emails = card.emails,
                websites = card.websites,
                socials = card.socials,
                qrCodes = card.qrCodes,
                address = card.address,
                notes = card.notes,
                rawFrontText = card.rawFrontText,
                rawBackText = card.rawBackText
            )
            val jsonBytes = json.encodeToString(payload).toByteArray(Charsets.UTF_8)

            FileOutputStream(outFile).use { fos ->
                ZipOutputStream(fos).use { zos ->
                    zos.putNextEntry(ZipEntry(CARD_JSON_ENTRY))
                    zos.write(jsonBytes)
                    zos.closeEntry()

                    imageFiles.forEach { (entryName, file) ->
                        zos.putNextEntry(ZipEntry(entryName))
                        FileInputStream(file).use { fis -> fis.copyTo(zos) }
                        zos.closeEntry()
                    }
                }
            }
            outFile
        }

    suspend fun createCardPackageShareIntent(card: BusinessCardEntity): Intent =
        withContext(Dispatchers.IO) {
            val outFile = exportCardPackageToFile(card)
            val fileName = outFile.name

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                outFile
            )
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/octet-stream"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "Tarjeta Cardeck: ${card.displayTitle}")
                putExtra(
                    Intent.EXTRA_TEXT,
                    "Tarjeta compartida desde Cardeck: ${card.displayTitle}"
                )
                clipData = ClipData.newUri(context.contentResolver, fileName, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            Intent.createChooser(sendIntent, "Compartir tarjeta (.cardeck)")
        }

    suspend fun createVCardShareIntent(card: BusinessCardEntity): Intent =
        withContext(Dispatchers.IO) {
            pruneOldSharedFiles()
            val fileName = "${sanitizeFileName(card.displayTitle)}.vcf"
            val outFile = File(shareDir, fileName)
            val vcfContent = buildVCardContent(card)
            outFile.writeText(vcfContent, Charsets.UTF_8)

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                outFile
            )
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/x-vcard"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, card.displayTitle)
                clipData = ClipData.newUri(context.contentResolver, fileName, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            Intent.createChooser(sendIntent, "Compartir contacto (.vcf)")
        }

    fun createPlainTextShareIntent(card: BusinessCardEntity): Intent {
        val body = card.toPlainContactText().ifBlank {
            listOf(card.rawFrontText, card.rawBackText)
                .filter { it.isNotBlank() }
                .joinToString("\n")
        }.ifBlank { card.displayTitle }

        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, card.displayTitle)
            putExtra(Intent.EXTRA_TEXT, body)
        }
        return Intent.createChooser(sendIntent, "Compartir como texto")
    }

    suspend fun inspectSharedCard(sourceUri: Uri): SharedCardPayload =
        withContext(Dispatchers.IO) {
            var cardJson: String? = null
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                ZipInputStream(input).use { zis ->
                    var entry = zis.nextEntry
                    while (entry != null) {
                        val safeName = entry.name
                        if (!entry.isDirectory && safeName == CARD_JSON_ENTRY) {
                            cardJson = zis.readBytes().toString(Charsets.UTF_8)
                            zis.closeEntry()
                            break
                        }
                        zis.closeEntry()
                        entry = zis.nextEntry
                    }
                }
            } ?: error("No se pudo abrir el archivo de tarjeta")

            val rawJson = cardJson ?: error("El archivo no es una tarjeta válida de Cardeck (falta card.json)")
            json.decodeFromString<SharedCardPayload>(rawJson)
        }

    suspend fun importSharedCardFromUri(
        sourceUri: Uri,
        targetGroupId: Long
    ): BusinessCardEntity = withContext(Dispatchers.IO) {
        var cardJson: String? = null
        val extractedImages = mutableMapOf<String, File>()

        try {
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                ZipInputStream(input).use { zis ->
                    var entry = zis.nextEntry
                    while (entry != null) {
                        val safeName = entry.name
                        if (!entry.isDirectory && !safeName.contains("..")) {
                            when {
                                safeName == CARD_JSON_ENTRY -> {
                                    cardJson = zis.readBytes().toString(Charsets.UTF_8)
                                }
                                safeName.startsWith("images/") -> {
                                    val destFile = File(cardsDir, "card_${UUID.randomUUID()}.jpg")
                                    FileOutputStream(destFile).use { fos -> zis.copyTo(fos) }
                                    extractedImages[safeName] = destFile
                                }
                            }
                        }
                        zis.closeEntry()
                        entry = zis.nextEntry
                    }
                }
            } ?: error("No se pudo abrir el archivo de tarjeta")

            val rawJson = cardJson ?: error("El archivo no es una tarjeta válida de Cardeck (falta card.json)")
            val payload = json.decodeFromString<SharedCardPayload>(rawJson)

            if (targetGroupId == CardGroupEntity.UNCATEGORIZED_ID) {
                dao.insertGroupIfAbsent(CardGroupEntity.uncategorized())
            }

            val frontPath = payload.frontImageEntry?.let { extractedImages[it]?.absolutePath }
            val backPath = payload.backImageEntry?.let { extractedImages[it]?.absolutePath }
            val resolvedCardUid = CardUidGenerator.generate(
                phones = payload.phones,
                existingUid = payload.cardUid
            )

            val now = System.currentTimeMillis()
            val newCard = BusinessCardEntity(
                cardUid = resolvedCardUid,
                groupId = targetGroupId,
                groupIdsJson = BusinessCardEntity.encodeLongList(listOf(targetGroupId)),
                frontImagePath = frontPath,
                backImagePath = backPath,
                accentColorHex = payload.accentColorHex,
                fullName = payload.fullName.trim(),
                jobTitle = payload.jobTitle.trim(),
                company = payload.company.trim(),
                phonesJson = BusinessCardEntity.encodeStringList(payload.phones),
                emailsJson = BusinessCardEntity.encodeStringList(payload.emails),
                websitesJson = BusinessCardEntity.encodeStringList(payload.websites),
                socialsJson = BusinessCardEntity.encodeStringList(payload.socials),
                qrCodesJson = BusinessCardEntity.encodeStringList(payload.qrCodes),
                address = payload.address.trim(),
                notes = payload.notes.trim(),
                rawFrontText = payload.rawFrontText,
                rawBackText = payload.rawBackText,
                isFavorite = false,
                createdAt = now,
                updatedAt = now
            )

            val insertedId = dao.insertCard(newCard)
            newCard.copy(id = insertedId)
        } catch (e: Exception) {
            // Limpiar imágenes extraídas si falla la lectura o inserción
            extractedImages.values.forEach { file -> runCatching { file.delete() } }
            throw e
        }
    }

    suspend fun updateExistingCardFromUri(
        sourceUri: Uri,
        existingCard: BusinessCardEntity
    ): BusinessCardEntity = withContext(Dispatchers.IO) {
        var cardJson: String? = null
        val extractedImages = mutableMapOf<String, File>()

        try {
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                ZipInputStream(input).use { zis ->
                    var entry = zis.nextEntry
                    while (entry != null) {
                        val safeName = entry.name
                        if (!entry.isDirectory && !safeName.contains("..")) {
                            when {
                                safeName == CARD_JSON_ENTRY -> {
                                    cardJson = zis.readBytes().toString(Charsets.UTF_8)
                                }
                                safeName.startsWith("images/") -> {
                                    val destFile = File(cardsDir, "card_${UUID.randomUUID()}.jpg")
                                    FileOutputStream(destFile).use { fos -> zis.copyTo(fos) }
                                    extractedImages[safeName] = destFile
                                }
                            }
                        }
                        zis.closeEntry()
                        entry = zis.nextEntry
                    }
                }
            } ?: error("No se pudo abrir el archivo de tarjeta")

            val rawJson = cardJson ?: error("El archivo no es una tarjeta válida de Cardeck (falta card.json)")
            val payload = json.decodeFromString<SharedCardPayload>(rawJson)

            val newFrontPath = payload.frontImageEntry?.let { extractedImages[it]?.absolutePath }
            val newBackPath = payload.backImageEntry?.let { extractedImages[it]?.absolutePath }
            val oldFrontPath = existingCard.frontImagePath
            val oldBackPath = existingCard.backImagePath

            val resolvedPhones = payload.phones.ifEmpty { existingCard.phones }
            val resolvedUid = CardUidGenerator.generate(
                phones = resolvedPhones,
                existingUid = payload.cardUid.ifBlank { existingCard.cardUid }
            )

            val updatedCard = existingCard.copy(
                cardUid = resolvedUid,
                frontImagePath = newFrontPath ?: oldFrontPath,
                backImagePath = newBackPath ?: oldBackPath,
                accentColorHex = payload.accentColorHex.ifBlank { existingCard.accentColorHex },
                fullName = payload.fullName.trim().ifBlank { existingCard.fullName },
                jobTitle = payload.jobTitle.trim().ifBlank { existingCard.jobTitle },
                company = payload.company.trim().ifBlank { existingCard.company },
                phonesJson = BusinessCardEntity.encodeStringList(resolvedPhones),
                emailsJson = BusinessCardEntity.encodeStringList(payload.emails.ifEmpty { existingCard.emails }),
                websitesJson = BusinessCardEntity.encodeStringList(payload.websites.ifEmpty { existingCard.websites }),
                socialsJson = BusinessCardEntity.encodeStringList(payload.socials.ifEmpty { existingCard.socials }),
                qrCodesJson = BusinessCardEntity.encodeStringList(payload.qrCodes.ifEmpty { existingCard.qrCodes }),
                address = payload.address.trim().ifBlank { existingCard.address },
                notes = payload.notes.trim().ifBlank { existingCard.notes },
                rawFrontText = payload.rawFrontText.ifBlank { existingCard.rawFrontText },
                rawBackText = payload.rawBackText.ifBlank { existingCard.rawBackText },
                updatedAt = System.currentTimeMillis()
            )

            dao.updateCard(updatedCard)

            if (newFrontPath != null && !oldFrontPath.isNullOrBlank() && oldFrontPath != newFrontPath) {
                runCatching { File(oldFrontPath).delete() }
            }
            if (newBackPath != null && !oldBackPath.isNullOrBlank() && oldBackPath != newBackPath) {
                runCatching { File(oldBackPath).delete() }
            }

            updatedCard
        } catch (e: Exception) {
            extractedImages.values.forEach { file -> runCatching { file.delete() } }
            throw e
        }
    }

    private fun buildVCardContent(card: BusinessCardEntity): String {
        val lines = mutableListOf<String>()
        lines += "BEGIN:VCARD"
        lines += "VERSION:3.0"

        val displayName = card.fullName.ifBlank { card.displayTitle }
        lines += "FN:${escapeVCard(displayName)}"

        val parts = card.fullName.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        val (firstName, lastName) = when {
            parts.size >= 2 -> parts.first() to parts.drop(1).joinToString(" ")
            parts.size == 1 -> parts.first() to ""
            else -> displayName to ""
        }
        lines += "N:${escapeVCard(lastName)};${escapeVCard(firstName)};;;"

        if (card.company.isNotBlank()) {
            lines += "ORG:${escapeVCard(card.company)}"
        }
        if (card.jobTitle.isNotBlank()) {
            lines += "TITLE:${escapeVCard(card.jobTitle)}"
        }
        card.phones.forEachIndexed { idx, phone ->
            val type = if (idx == 0) "CELL,VOICE" else "WORK,VOICE"
            lines += "TEL;TYPE=$type:${escapeVCard(phone)}"
        }
        card.emails.forEach { email ->
            lines += "EMAIL;TYPE=INTERNET:${escapeVCard(email)}"
        }
        card.websites.forEach { web ->
            val url = if (web.startsWith("http", ignoreCase = true)) web else "https://$web"
            lines += "URL:${escapeVCard(url)}"
        }
        if (card.address.isNotBlank()) {
            lines += "ADR;TYPE=WORK:;;${escapeVCard(card.address)};;;;"
        }

        val noteSections = buildList {
            if (card.notes.isNotBlank()) add(card.notes.trim())
            if (card.socials.isNotEmpty()) {
                add("Redes sociales:\n" + card.socials.joinToString("\n"))
            }
            if (card.qrCodes.isNotEmpty()) {
                add("Códigos QR:\n" + card.qrCodes.joinToString("\n"))
            }
        }
        if (noteSections.isNotEmpty()) {
            lines += "NOTE:${escapeVCard(noteSections.joinToString("\n\n"))}"
        }

        // Incluir miniatura JPEG del anverso (o reverso si falta) para apps de Contactos
        val photoBase64 = encodeThumbnailBase64(card.frontImagePath ?: card.backImagePath)
        if (!photoBase64.isNullOrBlank()) {
            lines += foldVCardLine("PHOTO;ENCODING=b;TYPE=JPEG:$photoBase64")
        }

        lines += "END:VCARD"
        return lines.joinToString("\r\n") + "\r\n"
    }

    private fun encodeThumbnailBase64(path: String?): String? {
        if (path.isNullOrBlank()) return null
        val file = File(path)
        if (!file.exists()) return null
        return runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(path, bounds)
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

            val maxDim = 480
            var sampleSize = 1
            while (max(bounds.outWidth, bounds.outHeight) / sampleSize > maxDim * 2) {
                sampleSize *= 2
            }
            val decoded = BitmapFactory.decodeFile(
                path,
                BitmapFactory.Options().apply { inSampleSize = sampleSize }
            ) ?: return null

            val scale = minOf(1f, maxDim.toFloat() / max(decoded.width, decoded.height).toFloat())
            val finalBitmap = if (scale < 0.99f) {
                Bitmap.createScaledBitmap(
                    decoded,
                    (decoded.width * scale).roundToInt().coerceAtLeast(1),
                    (decoded.height * scale).roundToInt().coerceAtLeast(1),
                    true
                ).also { if (it != decoded) decoded.recycle() }
            } else {
                decoded
            }

            val out = ByteArrayOutputStream()
            finalBitmap.compress(Bitmap.CompressFormat.JPEG, 72, out)
            finalBitmap.recycle()
            Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
        }.getOrNull()
    }

    private fun escapeVCard(raw: String): String {
        return raw
            .replace("\\", "\\\\")
            .replace("\r\n", "\\n")
            .replace("\n", "\\n")
            .replace("\r", "\\n")
            .replace(";", "\\;")
            .replace(",", "\\,")
    }

    private fun foldVCardLine(line: String, maxLen: Int = 74): String {
        if (line.length <= maxLen) return line
        val sb = StringBuilder()
        var idx = 0
        while (idx < line.length) {
            val end = (idx + maxLen).coerceAtMost(line.length)
            if (idx > 0) sb.append("\r\n ")
            sb.append(line, idx, end)
            idx = end
        }
        return sb.toString()
    }

    private fun sanitizeFileName(raw: String): String {
        val cleaned = raw
            .trim()
            .replace(Regex("[\\\\/:*?\"<>|\\s]+"), "_")
            .trim('_')
            .take(48)
        return cleaned.ifBlank { "tarjeta_cardeck" }
    }

    private fun pruneOldSharedFiles() {
        val cutoff = System.currentTimeMillis() - 60 * 60 * 1000L
        shareDir.listFiles()?.forEach { file ->
            if (file.isFile && file.lastModified() < cutoff) {
                runCatching { file.delete() }
            }
        }
    }

    companion object {
        const val CARD_JSON_ENTRY = "card.json"
    }
}
