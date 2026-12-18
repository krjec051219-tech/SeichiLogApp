package com.example.seichilogapp.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.seichilogapp.data.entity.VisitRecordEntity
import com.example.seichilogapp.data.model.VisitRecordWithSpot
import kotlinx.coroutines.flow.Flow

@Dao
interface VisitRecordDao {
    @Query(
        """
        SELECT v.recordId, v.spotId, s.animeTitle, s.spotName, s.region,
               v.visitDate, v.rating, v.memo
        FROM visit_records v
        INNER JOIN pilgrimage_spots s ON v.spotId = s.spotId
        ORDER BY v.visitDate DESC, v.recordId DESC
        """
    )
    fun getAllRecordsWithSpot(): Flow<List<VisitRecordWithSpot>>

    @Query(
        """
        SELECT v.recordId, v.spotId, s.animeTitle, s.spotName, s.region,
               v.visitDate, v.rating, v.memo
        FROM visit_records v
        INNER JOIN pilgrimage_spots s ON v.spotId = s.spotId
        ORDER BY v.rating DESC, v.visitDate DESC, v.recordId DESC
        """
    )
    fun getAllRecordsWithSpotByRating(): Flow<List<VisitRecordWithSpot>>

    @Query("SELECT * FROM visit_records WHERE recordId = :recordId")
    suspend fun getRecordById(recordId: Int): VisitRecordEntity?

    @Query("SELECT COUNT(*) FROM visit_records WHERE spotId = :spotId")
    suspend fun countRecordsBySpot(spotId: Int): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: VisitRecordEntity): Long

    @Update
    suspend fun updateRecord(record: VisitRecordEntity)

    @Query("DELETE FROM visit_records WHERE recordId = :recordId")
    suspend fun deleteRecordById(recordId: Int)
}