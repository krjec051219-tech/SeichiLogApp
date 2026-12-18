package com.example.seichilogapp.data.dao

import androidx.room.Dao
import androidx.room.Query
import com.example.seichilogapp.data.entity.SpotEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SpotDao {
    @Query("SELECT * FROM pilgrimage_spots ORDER BY spotId ASC")
    fun getAllSpots(): Flow<List<SpotEntity>>

    @Query(
        """
        SELECT * FROM pilgrimage_spots
        WHERE (:region = '전체' OR region = :region)
          AND (:query = '' OR animeTitle LIKE '%' || :query || '%' OR spotName LIKE '%' || :query || '%')
        ORDER BY spotId ASC
        """
    )
    fun searchSpots(region: String, query: String): Flow<List<SpotEntity>>

    @Query("SELECT * FROM pilgrimage_spots WHERE spotId = :spotId")
    fun getSpotById(spotId: Int): Flow<SpotEntity?>

    @Query("UPDATE pilgrimage_spots SET isVisited = :isVisited WHERE spotId = :spotId")
    suspend fun updateVisitedStatus(spotId: Int, isVisited: Boolean)
}