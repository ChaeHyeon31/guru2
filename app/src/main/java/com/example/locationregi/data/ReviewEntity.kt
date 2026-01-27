package com.example.locationregi.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reviews")
data class ReviewEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,

    val placeServiceId: String,

    val satisfaction: Int,

    val wouldRevisit: Boolean,

    val createdAt: Long = System.currentTimeMillis()
)
