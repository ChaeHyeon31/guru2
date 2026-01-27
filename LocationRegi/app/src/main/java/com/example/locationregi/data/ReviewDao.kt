package com.example.locationregi.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

data class ReviewAgg(
    val placeServiceId: String,
    val avgSatisfaction: Double,
    val reviewCount: Int
)

@Dao
interface ReviewDao {

    @Insert
    suspend fun insert(review: ReviewEntity)

    @Query("""
        SELECT * FROM reviews
        WHERE placeServiceId = :serviceId
        ORDER BY createdAt DESC
    """)
    suspend fun getReviewsByPlace(serviceId: String): List<ReviewEntity>

    @Query("""
        SELECT placeServiceId,
               AVG(satisfaction) AS avgSatisfaction,
               COUNT(*) AS reviewCount
        FROM reviews
        WHERE wouldRevisit != 0
        GROUP BY placeServiceId
    """)
    suspend fun getAggExcludeNo(): List<ReviewAgg>
}
