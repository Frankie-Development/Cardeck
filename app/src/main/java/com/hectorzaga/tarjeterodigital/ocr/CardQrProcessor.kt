package com.hectorzaga.tarjeterodigital.ocr

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import com.google.zxing.BarcodeFormat
import com.google.zxing.BinaryBitmap
import com.google.zxing.DecodeHintType
import com.google.zxing.EncodeHintType
import com.google.zxing.LuminanceSource
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.common.GlobalHistogramBinarizer
import com.google.zxing.common.HybridBinarizer
import com.google.zxing.multi.qrcode.QRCodeMultiReader
import com.google.zxing.qrcode.QRCodeReader
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import java.io.File
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Detecta códigos QR en imágenes de tarjetas (incluyendo QR pequeños, en esquinas,
 * de bajo contraste o invertidos sobre fondos oscuros) y reconstruye bitmaps QR nítidos
 * usando ZXing Core (100% JVM, sin dependencias nativas).
 */
object CardQrProcessor {

    private const val MAX_DECODE_DIMENSION = 1600

    private val decodeHints: Map<DecodeHintType, Any> = mapOf(
        DecodeHintType.TRY_HARDER to true,
        DecodeHintType.CHARACTER_SET to "UTF-8",
        DecodeHintType.POSSIBLE_FORMATS to listOf(BarcodeFormat.QR_CODE)
    )

    fun extractQrCodes(path: String?): List<String> {
        if (path.isNullOrBlank()) return emptyList()
        val file = File(path)
        if (!file.exists()) return emptyList()

        val bitmap = decodeScaledBitmap(path) ?: return emptyList()
        val found = LinkedHashSet<String>()
        try {
            val w = bitmap.width
            val h = bitmap.height

            // 1. Escaneo completo (normal + invertido para fondos oscuros)
            scanRegion(bitmap, 0, 0, w, h, upscaleSmall = false, out = found)

            // 2. Cuadrantes solapados 2x2 (esquinas y laterales típicos en tarjetas de presentación)
            if (w >= 240 && h >= 180) {
                val halfW = (w * 0.56f).roundToInt().coerceAtMost(w)
                val halfH = (h * 0.62f).roundToInt().coerceAtMost(h)
                val rightX = (w - halfW).coerceAtLeast(0)
                val bottomY = (h - halfH).coerceAtLeast(0)

                scanRegion(bitmap, 0, 0, halfW, halfH, upscaleSmall = true, out = found)
                scanRegion(bitmap, rightX, 0, w - rightX, halfH, upscaleSmall = true, out = found)
                scanRegion(bitmap, 0, bottomY, halfW, h - bottomY, upscaleSmall = true, out = found)
                scanRegion(bitmap, rightX, bottomY, w - rightX, h - bottomY, upscaleSmall = true, out = found)
            }

            // 3. Rejilla fina 3x2 con upscale 2x para QRs muy pequeños (ej. 1.2cm en esquinas)
            if (w >= 360 && h >= 220) {
                val cellW = (w * 0.42f).roundToInt().coerceAtMost(w)
                val cellH = (h * 0.55f).roundToInt().coerceAtMost(h)
                val xs = listOf(0, ((w - cellW) / 2).coerceAtLeast(0), (w - cellW).coerceAtLeast(0)).distinct()
                val ys = listOf(0, (h - cellH).coerceAtLeast(0)).distinct()
                for (yy in ys) {
                    for (xx in xs) {
                        scanRegion(bitmap, xx, yy, w - xx.coerceAtMost(w - cellW) - (w - xx - cellW).coerceAtLeast(0), cellH, upscaleSmall = true, out = found)
                    }
                }
            }
        } finally {
            bitmap.recycle()
        }
        return found.toList()
    }

    fun generateQrBitmap(content: String, sizePx: Int = 320): Bitmap? {
        val trimmed = content.trim()
        if (trimmed.isEmpty()) return null
        return runCatching {
            val hints = mapOf(
                EncodeHintType.CHARACTER_SET to "UTF-8",
                EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.M,
                EncodeHintType.MARGIN to 1
            )
            val matrix = QRCodeWriter().encode(trimmed, BarcodeFormat.QR_CODE, sizePx, sizePx, hints)
            val width = matrix.width
            val height = matrix.height
            val pixels = IntArray(width * height)
            val darkColor = 0xFF111827.toInt()
            val lightColor = Color.WHITE
            for (y in 0 until height) {
                val offset = y * width
                for (x in 0 until width) {
                    pixels[offset + x] = if (matrix.get(x, y)) darkColor else lightColor
                }
            }
            Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).apply {
                setPixels(pixels, 0, width, 0, 0, width, height)
            }
        }.getOrNull()
    }

    fun labelForQr(raw: String): String {
        val lower = raw.trim().lowercase()
        return when {
            lower.contains("linkedin.com") -> "LinkedIn"
            lower.contains("wa.me") || lower.contains("whatsapp.com") -> "WhatsApp"
            lower.contains("instagram.com") -> "Instagram"
            lower.contains("facebook.com") || lower.contains("fb.com") -> "Facebook"
            lower.contains("tiktok.com") -> "TikTok"
            lower.contains("youtube.com") || lower.contains("youtu.be") -> "YouTube"
            lower.contains("x.com") || lower.contains("twitter.com") -> "X / Twitter"
            lower.startsWith("mailto:") -> "Correo"
            lower.startsWith("tel:") -> "Teléfono"
            lower.startsWith("begin:vcard") -> "vCard"
            lower.startsWith("wifi:") -> "Wi-Fi"
            lower.startsWith("http://") || lower.startsWith("https://") || lower.startsWith("www.") -> "Enlace"
            else -> "Código QR"
        }
    }

    fun previewForQr(raw: String): String {
        val trimmed = raw.trim()
        return trimmed
            .removePrefix("https://")
            .removePrefix("http://")
            .removePrefix("www.")
            .removePrefix("mailto:")
            .removePrefix("tel:")
            .lineSequence()
            .firstOrNull()
            .orEmpty()
            .ifBlank { trimmed }
    }

    private fun decodeScaledBitmap(path: String): Bitmap? {
        return runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(path, bounds)
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

            var sampleSize = 1
            while (max(bounds.outWidth, bounds.outHeight) / sampleSize > MAX_DECODE_DIMENSION) {
                sampleSize *= 2
            }
            val opts = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            BitmapFactory.decodeFile(path, opts)
        }.getOrNull()
    }

    private fun scanRegion(
        bitmap: Bitmap,
        x: Int,
        y: Int,
        width: Int,
        height: Int,
        upscaleSmall: Boolean,
        out: MutableSet<String>
    ) {
        val safeW = width.coerceAtMost(bitmap.width - x)
        val safeH = height.coerceAtMost(bitmap.height - y)
        if (safeW <= 20 || safeH <= 20) return

        val shouldUpscale = upscaleSmall && max(safeW, safeH) < 520
        val workingBitmap: Bitmap? = if (shouldUpscale) {
            val crop = Bitmap.createBitmap(bitmap, x, y, safeW, safeH)
            val scaled = Bitmap.createScaledBitmap(crop, safeW * 2, safeH * 2, true)
            if (scaled != crop) crop.recycle()
            scaled
        } else {
            null
        }

        try {
            val targetW = workingBitmap?.width ?: safeW
            val targetH = workingBitmap?.height ?: safeH
            val pixels = IntArray(targetW * targetH)
            if (workingBitmap != null) {
                workingBitmap.getPixels(pixels, 0, targetW, 0, 0, targetW, targetH)
            } else {
                bitmap.getPixels(pixels, 0, targetW, x, y, targetW, targetH)
            }

            val source = RGBLuminanceSource(targetW, targetH, pixels)
            tryDecodeLuminance(source, out)

            // También probar invertido (para QRs claros impresos sobre tarjetas oscuras)
            tryDecodeLuminance(source.invert(), out)
        } finally {
            workingBitmap?.recycle()
        }
    }

    private fun tryDecodeLuminance(source: LuminanceSource, out: MutableSet<String>) {
        val multiReader = QRCodeMultiReader()
        val singleReader = QRCodeReader()

        val hybrid = BinaryBitmap(HybridBinarizer(source))
        val multiHybrid = runCatching { multiReader.decodeMultiple(hybrid, decodeHints) }.getOrNull()
        if (multiHybrid != null && multiHybrid.isNotEmpty()) {
            multiHybrid.forEach { res ->
                res.text?.trim()?.takeIf { it.isNotEmpty() }?.let { out.add(it) }
            }
            return
        }

        val global = BinaryBitmap(GlobalHistogramBinarizer(source))
        val multiGlobal = runCatching { multiReader.decodeMultiple(global, decodeHints) }.getOrNull()
        if (multiGlobal != null && multiGlobal.isNotEmpty()) {
            multiGlobal.forEach { res ->
                res.text?.trim()?.takeIf { it.isNotEmpty() }?.let { out.add(it) }
            }
            return
        }

        runCatching { singleReader.decode(hybrid, decodeHints) }.getOrNull()
            ?.text?.trim()?.takeIf { it.isNotEmpty() }?.let { out.add(it) }
            ?: runCatching { singleReader.decode(global, decodeHints) }.getOrNull()
                ?.text?.trim()?.takeIf { it.isNotEmpty() }?.let { out.add(it) }
    }
}
