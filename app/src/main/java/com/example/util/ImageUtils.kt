package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.net.Uri
import android.util.Base64
import androidx.compose.ui.graphics.ColorFilter
import androidx.core.content.FileProvider
import com.google.firebase.Timestamp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

enum class PhotoFilter(val label: String) {
    ORIGINAL("Original"),
    NOIR("Noir"),
    CHAMPAGNE("Champagne"),
    WARM_STONE("Warm Stone"),
    SLATE("Slate"),
    FADE("Fade");

    fun colorMatrixValues(): FloatArray? = when (this) {
        ORIGINAL -> null
        NOIR -> floatArrayOf(
            0.28f, 0.56f, 0.16f, 0f, -8f,
            0.28f, 0.56f, 0.16f, 0f, -8f,
            0.28f, 0.56f, 0.16f, 0f, -8f,
            0f, 0f, 0f, 1f, 0f
        )
        CHAMPAGNE -> floatArrayOf(
            1.08f, 0.04f, 0.0f, 0f, 10f,
            0.02f, 1.02f, 0.0f, 0f, 5f,
            0.0f, 0.02f, 0.88f, 0f, -6f,
            0f, 0f, 0f, 1f, 0f
        )
        WARM_STONE -> floatArrayOf(
            1.02f, 0.08f, 0.04f, 0f, 6f,
            0.03f, 0.96f, 0.03f, 0f, 2f,
            0.02f, 0.04f, 0.84f, 0f, -4f,
            0f, 0f, 0f, 1f, 0f
        )
        SLATE -> floatArrayOf(
            0.90f, 0.02f, 0.04f, 0f, -6f,
            0.02f, 0.94f, 0.06f, 0f, -2f,
            0.04f, 0.08f, 1.06f, 0f, 6f,
            0f, 0f, 0f, 1f, 0f
        )
        FADE -> floatArrayOf(
            0.88f, 0.04f, 0.04f, 0f, 18f,
            0.04f, 0.88f, 0.04f, 0f, 16f,
            0.04f, 0.04f, 0.90f, 0f, 18f,
            0f, 0f, 0f, 1f, 0f
        )
    }

    fun toComposeColorFilter(): ColorFilter? =
        colorMatrixValues()?.let { ColorFilter.colorMatrix(androidx.compose.ui.graphics.ColorMatrix(it)) }
}

enum class PhotoAspectRatio(val label: String, val ratio: Float?) {
    ORIGINAL("Free", null),
    SQUARE_1_1("1:1", 1f),
    PORTRAIT_4_5("4:5", 4f / 5f),
    LANDSCAPE_16_9("16:9", 16f / 9f),
    VERTICAL_9_16("9:16", 9f / 16f)
}

enum class StickerPosition(val label: String) {
    TOP("Top"),
    CENTER("Center"),
    BOTTOM("Bottom")
}

data class PhotoEdits(
    val filter: PhotoFilter = PhotoFilter.ORIGINAL,
    val rotationDegrees: Int = 0,
    val aspectRatio: PhotoAspectRatio = PhotoAspectRatio.ORIGINAL,
    val brightness: Float = 0f,
    val contrast: Float = 1f,
    val saturation: Float = 1f,
    val overlayText: String = "",
    val stickerPosition: StickerPosition = StickerPosition.BOTTOM
) {
    fun isIdentity(): Boolean =
        filter == PhotoFilter.ORIGINAL &&
            (rotationDegrees % 360) == 0 &&
            aspectRatio == PhotoAspectRatio.ORIGINAL &&
            kotlin.math.abs(brightness) < 0.01f &&
            kotlin.math.abs(contrast - 1f) < 0.01f &&
            kotlin.math.abs(saturation - 1f) < 0.01f &&
            overlayText.isBlank()
}

object ImageUtils {

    fun createCameraPhotoUri(context: Context): Uri {
        val dir = File(context.cacheDir, "camera_photos").apply { mkdirs() }
        val file = File(dir, "haven_${System.currentTimeMillis()}.jpg")
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
    }

    suspend fun compressUriToBase64(
        context: Context,
        uri: Uri,
        maxDimension: Int = 960,
        maxBase64Length: Int = 260_000
    ): String? = withContext(Dispatchers.IO) {
        try {
            val boundsOptions = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, boundsOptions)
            }
            val srcWidth = boundsOptions.outWidth
            val srcHeight = boundsOptions.outHeight
            if (srcWidth <= 0 || srcHeight <= 0) return@withContext null

            var sampleSize = 1
            while (srcWidth / sampleSize > maxDimension * 2 || srcHeight / sampleSize > maxDimension * 2) {
                sampleSize *= 2
            }

            val decodeOptions = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val sampled = context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOptions)
            } ?: return@withContext null

            val scaled = scaleBitmapDown(sampled, maxDimension)
            if (scaled !== sampled) sampled.recycle()

            val encoded = encodeBitmapToBase64(scaled, maxBase64Length)
            scaled.recycle()
            encoded
        } catch (_: Exception) {
            null
        }
    }

    suspend fun compressUrisToCarouselBase64(
        context: Context,
        uris: List<Uri>,
        maxPhotos: Int = 4
    ): List<String> {
        val limited = uris.take(maxPhotos)
        val perPhotoBudget = if (limited.size <= 1) 260_000 else 150_000
        val maxDim = if (limited.size <= 1) 960 else 720
        return limited.mapNotNull { uri ->
            compressUriToBase64(
                context = context,
                uri = uri,
                maxDimension = maxDim,
                maxBase64Length = perPhotoBudget
            )
        }
    }

    suspend fun applyFilterToBase64(
        sourceBase64: String,
        filter: PhotoFilter,
        maxBase64Length: Int = 260_000
    ): String = withContext(Dispatchers.IO) {
        if (filter == PhotoFilter.ORIGINAL) return@withContext sourceBase64
        val values = filter.colorMatrixValues() ?: return@withContext sourceBase64
        val original = decodeBase64ToBitmap(sourceBase64) ?: return@withContext sourceBase64
        return@withContext try {
            val filtered = Bitmap.createBitmap(
                original.width,
                original.height,
                Bitmap.Config.ARGB_8888
            )
            val canvas = Canvas(filtered)
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                colorFilter = ColorMatrixColorFilter(ColorMatrix(values))
            }
            canvas.drawBitmap(original, 0f, 0f, paint)
            original.recycle()

            val encoded = encodeBitmapToBase64(filtered, maxBase64Length) ?: sourceBase64
            filtered.recycle()
            encoded
        } catch (_: Exception) {
            original.recycle()
            sourceBase64
        }
    }

    suspend fun applyEditsToBase64(
        sourceBase64: String,
        edits: PhotoEdits,
        maxBase64Length: Int = 260_000
    ): String = withContext(Dispatchers.IO) {
        if (edits.isIdentity()) return@withContext sourceBase64
        var working = decodeBase64ToBitmap(sourceBase64) ?: return@withContext sourceBase64
        return@withContext try {
            val normalizedRotation = ((edits.rotationDegrees % 360) + 360) % 360
            if (normalizedRotation != 0) {
                val rotMatrix = Matrix().apply { postRotate(normalizedRotation.toFloat()) }
                val rotated = Bitmap.createBitmap(working, 0, 0, working.width, working.height, rotMatrix, true)
                if (rotated !== working) working.recycle()
                working = rotated
            }

            val targetRatio = edits.aspectRatio.ratio
            if (targetRatio != null && targetRatio > 0f && working.width > 0 && working.height > 0) {
                val currentRatio = working.width.toFloat() / working.height.toFloat()
                if (kotlin.math.abs(currentRatio - targetRatio) > 0.02f) {
                    val cropW: Int
                    val cropH: Int
                    if (currentRatio > targetRatio) {
                        cropH = working.height
                        cropW = (cropH * targetRatio).toInt().coerceIn(1, working.width)
                    } else {
                        cropW = working.width
                        cropH = (cropW / targetRatio).toInt().coerceIn(1, working.height)
                    }
                    val left = ((working.width - cropW) / 2).coerceAtLeast(0)
                    val top = ((working.height - cropH) / 2).coerceAtLeast(0)
                    val cropped = Bitmap.createBitmap(working, left, top, cropW, cropH)
                    if (cropped !== working) working.recycle()
                    working = cropped
                }
            }

            val output = Bitmap.createBitmap(working.width, working.height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(output)
            val cm = ColorMatrix()
            cm.setSaturation(edits.saturation.coerceIn(0f, 2f))
            val c = edits.contrast.coerceIn(0.5f, 1.8f)
            val b = edits.brightness.coerceIn(-0.4f, 0.4f) * 255f
            val t = (1f - c) * 128f + b
            val adjMatrix = ColorMatrix(
                floatArrayOf(
                    c, 0f, 0f, 0f, t,
                    0f, c, 0f, 0f, t,
                    0f, 0f, c, 0f, t,
                    0f, 0f, 0f, 1f, 0f
                )
            )
            cm.postConcat(adjMatrix)
            edits.filter.colorMatrixValues()?.let { filterVals ->
                cm.postConcat(ColorMatrix(filterVals))
            }

            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                colorFilter = ColorMatrixColorFilter(cm)
            }
            canvas.drawBitmap(working, 0f, 0f, paint)
            working.recycle()

            val sticker = edits.overlayText.trim().take(60)
            if (sticker.isNotEmpty()) {
                val textSizePx = (output.width * 0.048f).coerceIn(24f, 52f)
                val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.WHITE
                    textSize = textSizePx
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    textAlign = Paint.Align.CENTER
                }
                val textWidth = textPaint.measureText(sticker)
                val padH = textSizePx * 0.7f
                val padV = textSizePx * 0.42f
                val pillW = (textWidth + padH * 2f).coerceAtMost(output.width * 0.9f)
                val pillH = textSizePx + padV * 2f
                val centerX = output.width / 2f
                val centerY = when (edits.stickerPosition) {
                    StickerPosition.TOP -> output.height * 0.14f
                    StickerPosition.CENTER -> output.height * 0.50f
                    StickerPosition.BOTTOM -> output.height * 0.86f
                }
                val rect = RectF(
                    centerX - pillW / 2f,
                    centerY - pillH / 2f,
                    centerX + pillW / 2f,
                    centerY + pillH / 2f
                )
                val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.argb(180, 22, 24, 28)
                }
                canvas.drawRoundRect(rect, pillH / 2f, pillH / 2f, bgPaint)
                val fm = textPaint.fontMetrics
                val baseline = centerY - (fm.ascent + fm.descent) / 2f
                canvas.drawText(sticker, centerX, baseline, textPaint)
            }

            val scaled = scaleBitmapDown(output, 960)
            if (scaled !== output) output.recycle()
            val encoded = encodeBitmapToBase64(scaled, maxBase64Length) ?: sourceBase64
            scaled.recycle()
            encoded
        } catch (_: Exception) {
            working.recycle()
            sourceBase64
        }
    }

    private fun encodeBitmapToBase64(bitmap: Bitmap, maxBase64Length: Int): String? {
        var quality = 82
        var encoded: String
        do {
            val out = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, quality, out)
            encoded = Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
            quality -= 12
        } while (encoded.length > maxBase64Length && quality >= 30)
        return if (encoded.length > maxBase64Length) null else encoded
    }

    private fun scaleBitmapDown(bitmap: Bitmap, maxDimension: Int): Bitmap {
        val width = bitmap.width
        val height = bitmap.height
        val maxSide = maxOf(width, height)
        if (maxSide <= maxDimension) return bitmap

        val ratio = maxDimension.toFloat() / maxSide.toFloat()
        val matrix = Matrix().apply { postScale(ratio, ratio) }
        return Bitmap.createBitmap(bitmap, 0, 0, width, height, matrix, true)
    }

    fun decodeBase64ToBitmap(base64: String?): Bitmap? {
        if (base64.isNullOrBlank()) return null
        return try {
            val bytes = Base64.decode(base64, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        } catch (_: Exception) {
            null
        }
    }
}

fun formatRelativeTime(
    timestamp: Timestamp?,
    nowMillis: Long = System.currentTimeMillis()
): String {
    val date = timestamp?.toDate() ?: return "just now"
    val diffMs = (nowMillis - date.time).coerceAtLeast(0L)
    val minutes = TimeUnit.MILLISECONDS.toMinutes(diffMs)
    val hours = TimeUnit.MILLISECONDS.toHours(diffMs)
    val days = TimeUnit.MILLISECONDS.toDays(diffMs)

    return when {
        minutes < 1L -> "just now"
        minutes < 60L -> "${minutes}m ago"
        hours < 24L -> "${hours}h ago"
        days == 1L -> "yesterday"
        days < 7L -> "${days}d ago"
        days < 28L -> "${days / 7L}w ago"
        else -> {
            val postCal = Calendar.getInstance().apply { time = date }
            val nowCal = Calendar.getInstance().apply { timeInMillis = nowMillis }
            val pattern = if (postCal.get(Calendar.YEAR) == nowCal.get(Calendar.YEAR)) {
                "MMM d"
            } else {
                "MMM d, yyyy"
            }
            SimpleDateFormat(pattern, Locale.US).format(date)
        }
    }
}

fun formatScheduleTime(timestampMillis: Long): String {
    val date = Date(timestampMillis)
    return SimpleDateFormat("MMM d · h:mm a", Locale.US).format(date)
}
