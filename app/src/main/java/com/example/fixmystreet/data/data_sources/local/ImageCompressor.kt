package com.example.fixmystreet.data.data_sources.local

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.util.Base64
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.InputStream
import javax.inject.Inject
import kotlin.math.max
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Réduit une photo de l'appareil (≈ 800 px, JPEG) et la convertit en Base64
 * pour qu'elle tienne dans un document Firestore (limite d'environ 1 Mo).
 */
class ImageCompressor @Inject constructor(
    @ApplicationContext private val context: Context
) {

    suspend fun compressToBase64(uriString: String): String = withContext(Dispatchers.IO) {
        val uri = Uri.parse(uriString)

        val decoded = decodeDownsampledBitmap(uri)
        val oriented = decoded.rotatedByExif(readExifOrientation(uri))
        val resized = oriented.scaledToMaxSide(MAX_SIDE_PX)

        Base64.encodeToString(compressUnderLimit(resized), Base64.NO_WRAP)
    }

    private fun decodeDownsampledBitmap(uri: Uri): Bitmap {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        openStream(uri).use { BitmapFactory.decodeStream(it, null, bounds) }

        val options = BitmapFactory.Options().apply {
            inSampleSize = sampleSizeFor(bounds.outWidth, bounds.outHeight)
        }
        return openStream(uri).use { BitmapFactory.decodeStream(it, null, options) }
            ?: throw IOException("Image illisible")
    }

    private fun sampleSizeFor(width: Int, height: Int): Int {
        var sampleSize = 1
        while (max(width, height) / (sampleSize * 2) >= MAX_SIDE_PX) {
            sampleSize *= 2
        }
        return sampleSize
    }

    private fun readExifOrientation(uri: Uri): Int =
        openStream(uri).use { stream ->
            ExifInterface(stream).getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL
            )
        }

    private fun Bitmap.rotatedByExif(orientation: Int): Bitmap {
        val degrees = when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90f
            ExifInterface.ORIENTATION_ROTATE_180 -> 180f
            ExifInterface.ORIENTATION_ROTATE_270 -> 270f
            else -> return this
        }
        val matrix = Matrix().apply { postRotate(degrees) }
        return Bitmap.createBitmap(this, 0, 0, width, height, matrix, true)
    }

    private fun Bitmap.scaledToMaxSide(maxSide: Int): Bitmap {
        val largestSide = max(width, height)
        if (largestSide <= maxSide) return this
        val ratio = maxSide.toFloat() / largestSide
        return Bitmap.createScaledBitmap(
            this,
            (width * ratio).roundToInt(),
            (height * ratio).roundToInt(),
            true
        )
    }

    /** Baisse la qualité JPEG jusqu'à passer sous la taille maximale. */
    private fun compressUnderLimit(bitmap: Bitmap): ByteArray {
        var bytes = ByteArray(0)
        var quality = START_QUALITY
        while (quality >= MIN_QUALITY) {
            val output = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, quality, output)
            bytes = output.toByteArray()
            if (bytes.size <= MAX_JPEG_BYTES) return bytes
            quality -= QUALITY_STEP
        }
        return bytes
    }

    private fun openStream(uri: Uri): InputStream =
        context.contentResolver.openInputStream(uri)
            ?: throw IOException("Impossible d'ouvrir l'image")

    private companion object {
        const val MAX_SIDE_PX = 800
        const val MAX_JPEG_BYTES = 200_000
        const val START_QUALITY = 80
        const val MIN_QUALITY = 40
        const val QUALITY_STEP = 10
    }
}