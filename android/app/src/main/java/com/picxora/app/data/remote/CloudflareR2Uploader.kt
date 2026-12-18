package com.picxora.app.data.remote

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.util.concurrent.TimeUnit

object CloudflareR2Uploader {
    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(25, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    /**
     * Compresses an image Uri cleanly and uploads binary bytes to the Cloudflare R2 Worker,
     * returning only the public Cloudflare R2 URL to be saved in Firestore.
     */
    suspend fun uploadImageUri(
        context: Context,
        workerUrl: String,
        uri: Uri,
        fileName: String,
        maxDimension: Int = 1080
    ): String = withContext(Dispatchers.IO) {
        val bytes = compressUriToJpegBytes(context, uri, maxDimension = maxDimension)
        uploadBytes(
            workerUrl = workerUrl,
            bytes = bytes,
            fileName = fileName,
            mimeType = "image/jpeg"
        )
    }

    suspend fun uploadAudioBase64OrBytes(
        workerUrl: String,
        audioDataUriOrBytes: ByteArray,
        fileName: String,
        mimeType: String = "audio/mp4"
    ): String = withContext(Dispatchers.IO) {
        uploadBytes(
            workerUrl = workerUrl,
            bytes = audioDataUriOrBytes,
            fileName = fileName,
            mimeType = mimeType
        )
    }

    fun decodeDataUriBytes(dataUri: String): ByteArray {
        val raw = dataUri.substringAfter("base64,", dataUri)
        return Base64.decode(raw, Base64.DEFAULT)
    }

    fun uploadBytes(
        workerUrl: String,
        bytes: ByteArray,
        fileName: String,
        mimeType: String
    ): String {
        val cleanEndpoint = workerUrl.trim()
        require(cleanEndpoint.startsWith("http://") || cleanEndpoint.startsWith("https://")) {
            "Cloudflare R2 Worker URL is not configured"
        }

        val fileBody = bytes.toRequestBody(mimeType.toMediaType())
        val multipart = MultipartBody.Builder()
            .setType(MultipartBody.FORM)
            .addFormDataPart("file", fileName, fileBody)
            .addFormDataPart("name", fileName)
            .build()

        val request = Request.Builder()
            .url(cleanEndpoint)
            .post(multipart)
            .build()

        httpClient.newCall(request).execute().use { resp ->
            val rawBody = resp.body?.string().orEmpty()
            if (!resp.isSuccessful) {
                throw IllegalStateException("Cloudflare upload failed (${resp.code}): $rawBody")
            }
            val json = JSONObject(rawBody)
            val url = json.optString("url")
            if (url.isBlank()) {
                throw IllegalStateException("Cloudflare Worker returned empty URL")
            }
            return url
        }
    }

    private fun compressUriToJpegBytes(
        context: Context,
        uri: Uri,
        maxDimension: Int
    ): ByteArray {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, bounds)
        }
        var sample = 1
        while (bounds.outWidth / sample > maxDimension * 2 || bounds.outHeight / sample > maxDimension * 2) {
            sample *= 2
        }
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        val decoded = context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, opts)
        } ?: throw IllegalStateException("Cannot read selected image")

        val ratio = minOf(
            1f,
            maxDimension.toFloat() / maxOf(1, maxOf(decoded.width, decoded.height)).toFloat()
        )
        val scaled = if (ratio < 1f) {
            Bitmap.createScaledBitmap(
                decoded,
                (decoded.width * ratio).toInt().coerceAtLeast(1),
                (decoded.height * ratio).toInt().coerceAtLeast(1),
                true
            )
        } else {
            decoded
        }
        if (scaled !== decoded) decoded.recycle()

        val out = ByteArrayOutputStream()
        scaled.compress(Bitmap.CompressFormat.JPEG, 82, out)
        scaled.recycle()
        return out.toByteArray()
    }
}
