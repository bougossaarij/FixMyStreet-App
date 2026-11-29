package com.example.fixmystreet.data.data_sources.local

import com.example.fixmystreet.data.data_sources.local.dao.PendingReportDao
import com.example.fixmystreet.data.data_sources.local.entities.PendingReportEntity
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class PendingReportLocalDataSource @Inject constructor(
    private val pendingReportDao: PendingReportDao
) {

    fun observeAll(): Flow<List<PendingReportEntity>> = pendingReportDao.observeAll()

    fun observe(reportId: String): Flow<PendingReportEntity?> =
        pendingReportDao.observeById(reportId)

    suspend fun getAll(): List<PendingReportEntity> = pendingReportDao.getAll()

    suspend fun save(report: PendingReportEntity) = pendingReportDao.insert(report)

    suspend fun delete(reportId: String) = pendingReportDao.delete(reportId)

    suspend fun recordFailedAttempt(reportId: String) =
        pendingReportDao.incrementAttempts(reportId)
}