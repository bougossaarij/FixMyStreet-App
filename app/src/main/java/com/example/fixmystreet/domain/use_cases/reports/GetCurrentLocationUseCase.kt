package com.example.fixmystreet.domain.use_cases.reports

import com.example.fixmystreet.common.Resource
import com.example.fixmystreet.data.repositories.LocationRepository
import com.example.fixmystreet.domain.models.ReportLocation
import javax.inject.Inject

class GetCurrentLocationUseCase @Inject constructor(
    private val locationRepository: LocationRepository
) {
    suspend operator fun invoke(): Resource<ReportLocation> =
        locationRepository.getCurrentLocation()
}