package com.azhar.refreshmentcenter.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import android.util.Log
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import java.io.ByteArrayOutputStream

/**
 * Utility functions to convert Uri/Bitmap to Base64 and back.
 * Compresses images aggressively so Firestore documents stay small.
 */
object Base64Utils {

    private const val TAG = "Base64Utils"
    private const val MAX_DIMENSION = 720
    private const val DEFAULT_QUALITY = 70

    /** Reads a content [uri], down-samples it, compresses it as JPEG and returns a Base64 string. */
    fun uriToBase64(
        context: Context,
        uri: Uri,
        maxDimension: Int = MAX_DIMENSION,
        quality: Int = DEFAULT_QUALITY
    ): String? = try {
        val bitmap = decodeSampledBitmap(context, uri, maxDimension)
        bitmap?.let { bitmapToBase64(it, quality) }
    } catch (e: Exception) {
        Log.e(TAG, "uriToBase64 failed", e)
        null
    }

    fun bitmapToBase64(bitmap: Bitmap, quality: Int = DEFAULT_QUALITY): String {
        val stream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, quality, stream)
        val bytes = stream.toByteArray()
        if (bytes.size > Constants.MAX_IMAGE_BYTES) {
            Log.w(TAG, "Image is large: ${bytes.size} bytes")
        }
        return Base64.encodeToString(bytes, Base64.NO_WRAP)
    }

    fun base64ToBitmap(base64: String?): Bitmap? = try {
        if (base64.isNullOrBlank()) null
        else {
            val bytes = Base64.decode(base64, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        }
    } catch (e: Exception) {
        Log.e(TAG, "base64ToBitmap failed", e)
        null
    }

    fun base64ToImageBitmap(base64: String?): ImageBitmap? =
        base64ToBitmap(base64)?.asImageBitmap()

    /** Returns true if the encoded base64 exceeds the warning threshold. */
    fun isTooLarge(base64: String?): Boolean {
        val size = base64?.length ?: 0
        // ~ size in bytes after decoding = length * 3 / 4
        return (size * 3 / 4) > Constants.MAX_IMAGE_BYTES
    }

    private fun decodeSampledBitmap(context: Context, uri: Uri, maxDimension: Int): Bitmap? {
        val resolver = context.contentResolver
        // First decode bounds to compute inSampleSize
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        var sample = 1
        var (w, h) = bounds.outWidth to bounds.outHeight
        while ((w / sample) > maxDimension || (h / sample) > maxDimension) sample *= 2
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        return resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) }
    }
}

