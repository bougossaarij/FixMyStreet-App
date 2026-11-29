package com.example.fixmystreet.data.data_sources.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.fixmystreet.data.data_sources.local.entities.PendingReportEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PendingReportDao {

    @Query("SELECT * FROM pending_reports ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<PendingReportEntity>>

    @Query("SELECT * FROM pending_reports WHERE id = :reportId")
    fun observeById(reportId: String): Flow<PendingReportEntity?>

    @Query("SELECT * FROM pending_reports ORDER BY createdAt ASC")
    suspend fun getAll(): List<PendingReportEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(report: PendingReportEntity)

    @Query("DELETE FROM pending_reports WHERE id = :reportId")
    suspend fun delete(reportId: String)

    @Query("UPDATE pending_reports SET attempts = attempts + 1 WHERE id = :reportId")
    suspend fun incrementAttempts(reportId: String)
}