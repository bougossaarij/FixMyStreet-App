
package com.example.fixmystreet.data.data_sources.local

import android.content.Context
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.util.Log
import androidx.exifinterface.media.ExifInterface
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class PhotoLocationExtractor @Inject constructor(
    @ApplicationContext private val context: Context
) {

    fun extractLocation(photoUri: String): Pair<Double, Double>? {
        return try {
            var uri = Uri.parse(photoUri)

            // Demander l'accès à la photo originale sur Android 10+
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                uri = MediaStore.setRequireOriginal(uri)
            }

            Log.d("PHOTO_EXIF", "Original URI: $uri")

            val inputStream = context.contentResolver.openInputStream(uri)

            if (inputStream == null) {
                Log.e("PHOTO_EXIF", "Impossible d'ouvrir la photo")
                return null
            }

            inputStream.use { stream ->
                val exif = ExifInterface(stream)
                val coordinates = FloatArray(2)

                Log.d(
                    "PHOTO_EXIF",
                    "GPS Latitude: ${exif.getAttribute(ExifInterface.TAG_GPS_LATITUDE)}"
                )

                Log.d(
                    "PHOTO_EXIF",
                    "GPS Longitude: ${exif.getAttribute(ExifInterface.TAG_GPS_LONGITUDE)}"
                )

                val hasLocation = exif.getLatLong(coordinates)

                Log.d("PHOTO_EXIF", "Has GPS: $hasLocation")

                if (hasLocation) {
                    Log.d("PHOTO_EXIF", "Latitude: ${coordinates[0]}")
                    Log.d("PHOTO_EXIF", "Longitude: ${coordinates[1]}")

                    coordinates[0].toDouble() to coordinates[1].toDouble()
                } else {
                    null
                }
            }

        } catch (e: Exception) {
            Log.e("PHOTO_EXIF", "Erreur EXIF: ${e.message}", e)
            null
        }
    }
}
