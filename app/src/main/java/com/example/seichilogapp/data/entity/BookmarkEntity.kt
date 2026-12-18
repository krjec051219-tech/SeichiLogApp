package com.example.seichilogapp.data.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "bookmarks",
    foreignKeys = [
        ForeignKey(
            entity = SpotEntity::class,
            parentColumns = ["spotId"],
            childColumns = ["spotId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["spotId"], unique = true)]
)
data class BookmarkEntity(
    @PrimaryKey(autoGenerate = true)
    val bookmarkId: Int = 0,
    val spotId: Int,
    @ColumnInfo(defaultValue = "1")
    val priority: Int = 1,
    val createdAt: String
)
