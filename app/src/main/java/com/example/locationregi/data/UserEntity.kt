
package com.example.locationregi.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val email: String,
    val passwordSalt: ByteArray,
    val passwordHash: ByteArray,
    val createdAt: Long = System.currentTimeMillis()
)
