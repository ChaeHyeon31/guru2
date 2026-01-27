package com.example.locationregi.data

import androidx.room.*

@Dao
interface RecordDao {
    @Insert
    suspend fun insert(record: Record)

    @Query("SELECT * FROM records WHERE userEmail = :email ORDER BY date DESC")
    suspend fun getRecordsByUser(email: String): List<Record>

    @Query("UPDATE records SET isCompleted = 1 WHERE id = :id")
    suspend fun completeRecord(id: Int)

    @Delete
    suspend fun delete(record: Record)

    @Query("UPDATE records SET isReviewWritten = 1 WHERE placeServiceId = :serviceId")
    suspend fun updateReviewStatus(serviceId: String)

}