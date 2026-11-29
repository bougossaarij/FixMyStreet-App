package com.example.fixmystreet.data.data_sources.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.example.fixmystreet.data.data_sources.local.entities.ReportEntity
import kotlinx.coroutines.flow.Flow

@Dao
abstract class ReportDao {

    @Query("SELECT * FROM reports ORDER BY createdAt DESC LIMIT :limit")
    abstract fun observeLatest(limit: Int): Flow<List<ReportEntity>>

    @Query("SELECT * FROM reports WHERE id = :reportId")
    abstract fun observeById(reportId: String): Flow<ReportEntity?>

    /** Insère les nouveaux signalements et met à jour ceux qui existent déjà (même identifiant). */
    @Upsert
    abstract suspend fun upsertAll(reports: List<ReportEntity>)

    @Query("DELETE FROM reports WHERE id = :reportId")
    abstract suspend fun deleteById(reportId: String)

    /** Ne garde que les [keep] signalements les plus récents. */
    @Query(
        "DELETE FROM reports WHERE id NOT IN " +
                "(SELECT id FROM reports ORDER BY createdAt DESC LIMIT :keep)"
    )
    abstract suspend fun pruneOldest(keep: Int)

    @Query("DELETE FROM reports")
    abstract suspend fun clear()

    @Transaction
    open suspend fun syncReports(reports: List<ReportEntity>, keep: Int) {
        clear()
        upsertAll(reports)
        pruneOldest(keep)
    }
}
