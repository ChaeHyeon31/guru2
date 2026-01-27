package com.example.locationregi.repo

import android.content.Context
import com.example.locationregi.data.AppDatabase
import com.example.locationregi.data.UserEntity
import com.example.locationregi.security.PasswordHasher

class AuthRepository(context: Context) {
    private val dao = AppDatabase.get(context).userDao()

    suspend fun exists(email: String): Boolean = dao.findByEmail(email) != null

    suspend fun signUp(email: String, password: CharArray) {
        val salt = PasswordHasher.generateSalt()
        val hash = PasswordHasher.hash(password, salt)
        dao.insert(UserEntity(email = email, passwordSalt = salt, passwordHash = hash))
    }

    suspend fun login(email: String, password: CharArray): Boolean {
        val user = dao.findByEmail(email) ?: return false
        val computed = PasswordHasher.hash(password, user.passwordSalt)
        return computed.contentEquals(user.passwordHash)
    }
}
