package com.example.fixmystreet.ui.map.ui_elements

import com.example.fixmystreet.domain.models.Report

data class ReportCluster(
    val reports: List<Report>
) {
    val centerLatitude: Double
        get() = reports.map { it.location.latitude }.average()

    val centerLongitude: Double
        get() = reports.map { it.location.longitude }.average()
}