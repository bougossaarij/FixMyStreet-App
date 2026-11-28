package com.example.fixmystreet.domain.use_cases.reports

import com.example.fixmystreet.common.Resource
import com.example.fixmystreet.common.constants.ReportConstants
import com.example.fixmystreet.common.utils.GeoUtils
import com.example.fixmystreet.data.repositories.AuthRepository
import com.example.fixmystreet.data.repositories.ReportRepository
import com.example.fixmystreet.domain.models.NearbyReport
import com.example.fixmystreet.domain.models.ReportCategory
import com.example.fixmystreet.domain.models.ReportLocation
import com.example.fixmystreet.domain.models.ReportStatus
import javax.inject.Inject
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.first

class FindSimilarReportsUseCase @Inject constructor(
    private val reportRepository: ReportRepository,
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(
        category: ReportCategory,
        location: ReportLocation
    ): Resource<List<NearbyReport>> {
        val userId = authRepository.currentUser.first()?.id
        val latitudeDelta =
            ReportConstants.SIMILAR_REPORT_RADIUS_METERS / ReportConstants.METERS_PER_DEGREE_LATITUDE

        val result = reportRepository.findReportsInLatitudeBand(
            category = category,
            minLatitude = location.latitude - latitudeDelta,
            maxLatitude = location.latitude + latitudeDelta
        )

        return when (result) {
            is Resource.Error -> result
            Resource.Loading -> Resource.Loading
            is Resource.Success -> Resource.Success(
                result.data
                    .filter { report ->
                        report.status != ReportStatus.RESOLVED && report.authorId != userId
                    }
                    .map { report ->
                        val distance = GeoUtils.distanceMeters(
                            latitude1 = location.latitude,
                            longitude1 = location.longitude,
                            latitude2 = report.location.latitude,
                            longitude2 = report.location.longitude
                        )
                        NearbyReport(report = report, distanceMeters = distance.roundToInt())
                    }
                    .filter { nearby ->
                        (nearby.distanceMeters ?: Int.MAX_VALUE) <=
                                ReportConstants.SIMILAR_REPORT_RADIUS_METERS
                    }
                    .sortedBy { nearby -> nearby.distanceMeters }
                    .take(ReportConstants.MAX_SIMILAR_REPORTS)
            )
        }
    }
}