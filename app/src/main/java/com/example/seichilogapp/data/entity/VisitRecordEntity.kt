package com.example.seichilogapp.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "visit_records",
    foreignKeys = [
        ForeignKey(
            entity = SpotEntity::class,
            parentColumns = ["spotId"],
            childColumns = ["spotId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["spotId"])]
)
data class VisitRecordEntity(
    @PrimaryKey(autoGenerate = true)
    val recordId: Int = 0,
    val spotId: Int,
    val visitDate: String,
    val rating: Int,
    val memo: String? = null
)
