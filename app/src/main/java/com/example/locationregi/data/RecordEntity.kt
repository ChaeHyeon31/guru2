package com.example.locationregi.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "records")
data class Record(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userEmail: String,
    val placeServiceId: String,
    val placeName: String,
    val imageUrl: String,
    val address: String,
    val date: String,
    val time: String,
    val headCount: Int,
    val isCompleted: Boolean = false,
    val isReviewWritten: Boolean = false
)
