package com.example.seichilogapp.data.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pilgrimage_spots")
data class SpotEntity(
    @PrimaryKey(autoGenerate = true)
    val spotId: Int = 0,
    val animeTitle: String,
    val spotName: String,
    val region: String,
    val address: String,
    val sceneDescription: String,
    @ColumnInfo(defaultValue = "0")
    val isVisited: Boolean = false
)
