package com.example.fixmystreet.data.data_sources.local

import android.content.Context
import android.location.Geocoder
import com.example.fixmystreet.domain.models.ReportLocation
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.IOException
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

class LocationDataSource @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val fusedLocationClient: FusedLocationProviderClient
) {

    /**
     * Renvoie la position actuelle, ou null si elle est introuvable dans le délai.
     * Lève SecurityException si la permission de localisation n'est pas accordée.
     */
    suspend fun getCurrentLocation(): ReportLocation? {
        val cancellationSource = CancellationTokenSource()
        val location = try {
            withTimeoutOrNull(LOCATION_TIMEOUT_MS) {
                fusedLocationClient
                    .getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, cancellationSource.token)
                    .await()
            }
        } catch (_: SecurityException) {
            null
        } ?: return null

        return ReportLocation(
            latitude = location.latitude,
            longitude = location.longitude,
            address = resolveAddress(location.latitude, location.longitude)
        )
    }

    /** Adresse lisible, ou null si le service d'adresses n'est pas joignable. */
    suspend fun resolveAddress(latitude: Double, longitude: Double): String? =
        withContext(Dispatchers.IO) {
            if (!Geocoder.isPresent()) return@withContext null
            try {
                @Suppress("DEPRECATION")
                Geocoder(context, Locale.getDefault())
                    .getFromLocation(latitude, longitude, 1)
                    ?.firstOrNull()
                    ?.getAddressLine(0)
            } catch (_: IOException) {
                null
            } catch (_: IllegalArgumentException) {
                null
            }
        }

    private companion object {
        const val LOCATION_TIMEOUT_MS = 15_000L
    }
}
