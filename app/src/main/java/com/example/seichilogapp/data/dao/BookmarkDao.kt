package com.example.seichilogapp.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.seichilogapp.data.entity.BookmarkEntity
import com.example.seichilogapp.data.entity.SpotEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BookmarkDao {
    @Query(
        """
        SELECT s.* FROM pilgrimage_spots s
        INNER JOIN bookmarks b ON s.spotId = b.spotId
        ORDER BY b.priority DESC, b.bookmarkId DESC
        """
    )
    fun getBookmarkedSpots(): Flow<List<SpotEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM bookmarks WHERE spotId = :spotId)")
    fun isBookmarked(spotId: Int): Flow<Boolean>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertBookmark(bookmark: BookmarkEntity): Long

    @Query("DELETE FROM bookmarks WHERE spotId = :spotId")
    suspend fun deleteBookmarkBySpotId(spotId: Int)
}