package com.picxora.app.data.local

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import java.io.ByteArrayOutputStream
import kotlin.math.max
import kotlin.math.roundToInt

object ImageCompressor {
    /**
     * Converts a remote URL or a base64 data URI into a Coil-compatible model
     * (ByteArray for data URIs, String URL otherwise).
     */
    fun toCoilModel(source: String?): Any? {
        if (source.isNullOrBlank()) return null
        if (source.startsWith("data:image/") && source.contains(";base64,")) {
            val b64 = source.substringAfter(";base64,")
            return runCatching { Base64.decode(b64, Base64.DEFAULT) }.getOrNull()
        }
        return source
    }

    /**
     * Downscales and JPEG-compresses a gallery image Uri into a compact base64 data URI
     * suitable for storing directly in Cloud Firestore on the free Spark plan.
     */
    fun compressToDataUri(
        context: Context,
        uri: Uri,
        maxDimension: Int = 720,
        maxBytes: Int = 260_000
    ): String {
        val resolver = context.contentResolver

        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }

        var sampleSize = 1
        while (bounds.outWidth / sampleSize > maxDimension * 2 ||
            bounds.outHeight / sampleSize > maxDimension * 2
        ) {
            sampleSize *= 2
        }

        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        val decoded = resolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, decodeOpts)
        } ?: throw IllegalStateException("Cannot decode selected image")

        val largest = max(decoded.width, decoded.height)
        val scaled = if (largest > maxDimension) {
            val ratio = maxDimension.toFloat() / largest.toFloat()
            val w = (decoded.width * ratio).roundToInt().coerceAtLeast(1)
            val h = (decoded.height * ratio).roundToInt().coerceAtLeast(1)
            Bitmap.createScaledBitmap(decoded, w, h, true).also {
                if (it != decoded) decoded.recycle()
            }
        } else {
            decoded
        }

        var quality = 78
        var bytes: ByteArray
        do {
            val out = ByteArrayOutputStream()
            scaled.compress(Bitmap.CompressFormat.JPEG, quality, out)
            bytes = out.toByteArray()
            quality -= 14
        } while (bytes.size > maxBytes && quality >= 35)

        scaled.recycle()

        val encoded = Base64.encodeToString(bytes, Base64.NO_WRAP)
        return "data:image/jpeg;base64,$encoded"
    }
}
