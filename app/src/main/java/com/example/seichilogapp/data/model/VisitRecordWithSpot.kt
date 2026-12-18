package com.example.seichilogapp.data.model

data class VisitRecordWithSpot(
    val recordId: Int,
    val spotId: Int,
    val animeTitle: String,
    val spotName: String,
    val region: String,
    val visitDate: String,
    val rating: Int,
    val memo: String?
)
