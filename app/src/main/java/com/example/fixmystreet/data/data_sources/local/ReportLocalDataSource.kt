package com.example.fixmystreet.data.data_sources.local

import com.example.fixmystreet.data.data_sources.local.dao.ReportDao
import com.example.fixmystreet.data.data_sources.local.entities.ReportEntity
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ReportLocalDataSource @Inject constructor(
    private val reportDao: ReportDao
) {

    fun observeReports(): Flow<List<ReportEntity>> =
        reportDao.observeLatest(MAX_CACHED_REPORTS)

    fun observeReport(reportId: String): Flow<ReportEntity?> =
        reportDao.observeById(reportId)

    suspend fun saveReports(reports: List<ReportEntity>) {
        reportDao.syncReports(reports, MAX_CACHED_REPORTS)
    }

    suspend fun deleteReport(reportId: String) {
        reportDao.deleteById(reportId)
    }

    suspend fun clear() {
        reportDao.clear()
    }

    private companion object {
        const val MAX_CACHED_REPORTS = 200
    }
}
