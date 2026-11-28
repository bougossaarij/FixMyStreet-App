package com.example.fixmystreet.domain.use_cases.reports

import com.example.fixmystreet.common.utils.GeoUtils
import com.example.fixmystreet.domain.models.NearbyReport
import com.example.fixmystreet.domain.models.Report
import com.example.fixmystreet.domain.models.ReportLocation
import com.example.fixmystreet.domain.models.ReportStatus
import javax.inject.Inject
import kotlin.math.roundToInt

class GetNearbyReportsUseCase @Inject constructor() {

    /**
     * Signalements encore ouverts. Triés du plus proche au plus lointain si la position de
     * l'utilisateur est connue, sinon du plus récent au plus ancien.
     */
    operator fun invoke(
        reports: List<Report>,
        userLocation: ReportLocation?,
        userId: String? = null,
        limit: Int = Int.MAX_VALUE
    ): List<NearbyReport> {
        val openReports = reports.filter { report ->
            report.status != ReportStatus.RESOLVED && (userId == null || report.authorId != userId)
        }

        if (userLocation == null) {
            return openReports
                .sortedByDescending { report -> report.createdAt }
                .take(limit)
                .map { report -> NearbyReport(report = report, distanceMeters = null) }
        }

        return openReports
            .map { report ->
                val distance = GeoUtils.distanceMeters(
                    latitude1 = userLocation.latitude,
                    longitude1 = userLocation.longitude,
                    latitude2 = report.location.latitude,
                    longitude2 = report.location.longitude
                )
                NearbyReport(report = report, distanceMeters = distance.roundToInt())
            }
            .sortedBy { nearby -> nearby.distanceMeters }
            .take(limit)
    }

    private companion object {
        const val DEFAULT_LIMIT = 3
    }
}
