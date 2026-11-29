package com.example.fixmystreet.data.repositories

import com.example.fixmystreet.common.Resource
import com.example.fixmystreet.data.data_sources.local.LocationDataSource
import com.example.fixmystreet.data.repositories.models.LocationException
import com.example.fixmystreet.domain.models.ReportLocation
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

class LocationRepositoryImpl @Inject constructor(
    private val locationDataSource: LocationDataSource
) : LocationRepository {

    override suspend fun getCurrentLocation(): Resource<ReportLocation> =
        try {
            val location = locationDataSource.getCurrentLocation()
            if (location != null) {
                Resource.Success(location)
            } else {
                Resource.Error(throwable = LocationException.Unavailable)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: SecurityException) {
            Resource.Error(throwable = LocationException.PermissionDenied)
        } catch (e: Exception) {
            Resource.Error(throwable = LocationException.Unknown)
        }
    override suspend fun getAddress(latitude: Double, longitude: Double): String? =
        try {
            locationDataSource.resolveAddress(latitude, longitude)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            null
        }
}