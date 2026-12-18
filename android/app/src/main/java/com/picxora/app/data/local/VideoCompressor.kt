package com.picxora.app.data.local

import android.content.Context
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Looper
import androidx.annotation.OptIn
import androidx.media3.common.Effect
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.util.UnstableApi
import androidx.media3.effect.FrameDropEffect
import androidx.media3.effect.Presentation
import androidx.media3.transformer.Composition
import androidx.media3.transformer.DefaultEncoderFactory
import androidx.media3.transformer.EditedMediaItem
import androidx.media3.transformer.Effects
import androidx.media3.transformer.ExportException
import androidx.media3.transformer.ExportResult
import androidx.media3.transformer.Transformer
import androidx.media3.transformer.VideoEncoderSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

enum class VideoCompressionPreset(
    val width: Int,
    val height: Int,
    val targetFps: Float,
    val targetBitrate: Int,
    val cropToFill: Boolean
) {
    /** Reel: MP4, H.265, 720x1280, 30fps */
    REEL(
        width = 720,
        height = 1280,
        targetFps = 30f,
        targetBitrate = 1_600_000,
        cropToFill = true
    ),

    /** Story: MP4, H.265, 720p, 30fps */
    STORY_720P(
        width = 720,
        height = 1280,
        targetFps = 30f,
        targetBitrate = 1_500_000,
        cropToFill = false
    )
}

data class CompressedVideoOutput(
    val file: File,
    val thumbnailBytes: ByteArray
)

object VideoCompressor {

    private data class VideoProbe(
        val width: Int,
        val height: Int,
        val fps: Float
    )

    private fun probeVideo(context: Context, uri: Uri): VideoProbe {
        var width = 720
        var height = 1280
        var fps = 0f

        val retriever = MediaMetadataRetriever()
        try {
            retriever.setDataSource(context, uri)
            val rawW = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)?.toIntOrNull() ?: 720
            val rawH = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)?.toIntOrNull() ?: 1280
            val rot = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION)?.toIntOrNull() ?: 0
            if (rot == 90 || rot == 270) {
                width = rawH
                height = rawW
            } else {
                width = rawW
                height = rawH
            }
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
                val frameCount = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_FRAME_COUNT)?.toFloatOrNull()
                val durMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toFloatOrNull()
                if (frameCount != null && durMs != null && durMs > 0f) {
                    fps = frameCount / (durMs / 1000f)
                }
            }
        } catch (_: Exception) {
        } finally {
            runCatching { retriever.release() }
        }

        val extractor = MediaExtractor()
        try {
            extractor.setDataSource(context, uri, null)
            for (i in 0 until extractor.trackCount) {
                val format = extractor.getTrackFormat(i)
                val mime = format.getString(MediaFormat.KEY_MIME).orEmpty()
                if (mime.startsWith("video/") && format.containsKey(MediaFormat.KEY_FRAME_RATE)) {
                    fps = format.getInteger(MediaFormat.KEY_FRAME_RATE).toFloat()
                    break
                }
            }
        } catch (_: Exception) {
        } finally {
            runCatching { extractor.release() }
        }

        return VideoProbe(width = width, height = height, fps = fps)
    }

    /**
     * Compresses any gallery/camera video on-device before upload.
     * Uses H.265 (HEVC) + 720x1280 / 720p + 30fps in MP4, with H.264 fallback only if
     * hardware H.265 encoding is unavailable on the device. Never returns the raw original file.
     */
    suspend fun compressVideo(
        context: Context,
        sourceUri: Uri,
        preset: VideoCompressionPreset
    ): CompressedVideoOutput {
        val probe = withContext(Dispatchers.IO) { probeVideo(context, sourceUri) }
        val thumbBytes = withContext(Dispatchers.IO) {
            ImageCompressor.compressVideoThumbnailToWebpBytes(context, sourceUri)
        }

        val outFile = File(context.cacheDir, "compressed_${preset.name.lowercase()}_${System.currentTimeMillis()}.mp4")
        val videoEffects = buildList<Effect> {
            if (probe.fps > preset.targetFps + 1f) {
                add(FrameDropEffect.createDefaultFrameDropEffect(preset.targetFps))
            }
            when {
                preset == VideoCompressionPreset.REEL -> {
                    add(
                        Presentation.createForWidthAndHeight(
                            preset.width,
                            preset.height,
                            Presentation.LAYOUT_SCALE_TO_FIT_WITH_CROP
                        )
                    )
                }
                probe.width > probe.height -> {
                    // Landscape 720p story video
                    add(Presentation.createForHeight(720))
                }
                else -> {
                    // Portrait 720p story video
                    add(
                        Presentation.createForWidthAndHeight(
                            preset.width,
                            preset.height,
                            Presentation.LAYOUT_SCALE_TO_FIT
                        )
                    )
                }
            }
        }

        val h265Attempt = runCatching {
            runTransform(
                context = context,
                sourceUri = sourceUri,
                outputFile = outFile,
                videoMimeType = MimeTypes.VIDEO_H265,
                targetBitrate = preset.targetBitrate,
                videoEffects = videoEffects
            )
        }

        if (h265Attempt.isFailure) {
            outFile.delete()
            // Retry with H.264 MP4 still scaled/capped to 720p 30fps if device lacks H.265 HW encoder
            runTransform(
                context = context,
                sourceUri = sourceUri,
                outputFile = outFile,
                videoMimeType = MimeTypes.VIDEO_H264,
                targetBitrate = preset.targetBitrate,
                videoEffects = videoEffects
            )
        }

        if (!outFile.exists() || outFile.length() <= 0L) {
            outFile.delete()
            throw IllegalStateException("Compressed video file was empty")
        }

        return CompressedVideoOutput(
            file = outFile,
            thumbnailBytes = thumbBytes
        )
    }

    @OptIn(UnstableApi::class)
    private suspend fun runTransform(
        context: Context,
        sourceUri: Uri,
        outputFile: File,
        videoMimeType: String,
        targetBitrate: Int,
        videoEffects: List<Effect>
    ) = withContext(Dispatchers.Main) {
        suspendCancellableCoroutine<Unit> { cont ->
            val encoderFactory = DefaultEncoderFactory.Builder(context)
                .setRequestedVideoEncoderSettings(
                    VideoEncoderSettings.Builder()
                        .setBitrate(targetBitrate)
                        .build()
                )
                .setEnableFallback(true)
                .build()

            val editedMediaItem = EditedMediaItem.Builder(MediaItem.fromUri(sourceUri))
                .setEffects(Effects(emptyList(), videoEffects))
                .build()

            val transformer = Transformer.Builder(context)
                .setLooper(Looper.getMainLooper())
                .setVideoMimeType(videoMimeType)
                .setAudioMimeType(MimeTypes.AUDIO_AAC)
                .setEncoderFactory(encoderFactory)
                .addListener(object : Transformer.Listener {
                    override fun onCompleted(composition: Composition, exportResult: ExportResult) {
                        if (cont.isActive) cont.resume(Unit)
                    }

                    override fun onError(
                        composition: Composition,
                        exportResult: ExportResult,
                        exportException: ExportException
                    ) {
                        if (cont.isActive) cont.resumeWithException(exportException)
                    }
                })
                .build()

            cont.invokeOnCancellation {
                runCatching { transformer.cancel() }
                runCatching { outputFile.delete() }
            }

            outputFile.parentFile?.mkdirs()
            if (outputFile.exists()) outputFile.delete()
            transformer.start(editedMediaItem, outputFile.absolutePath)
        }
    }
}
