package com.example.fixmystreet.data.repositories

import com.example.fixmystreet.common.Resource
import com.example.fixmystreet.domain.models.ReportLocation

interface LocationRepository {

    suspend fun getCurrentLocation(): Resource<ReportLocation>
    suspend fun getAddress(latitude: Double, longitude: Double): String?

}