package com.qemi.itenglishquiz.data.repository

import android.content.Context
import com.qemi.itenglishquiz.data.local.DatabaseHelper
import com.qemi.itenglishquiz.data.local.entities.User

class UserRepository(private val context: Context) {

    private val dbHelper: DatabaseHelper by lazy {
        DatabaseHelper(context)
    }

    fun registerUser(user: User): Boolean {
        return try {
            dbHelper.addUser(user) > 0
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    fun loginUser(email: String, password: String): User? {
        return try {
            dbHelper.authenticateUser(email, password)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun checkEmailExists(email: String): Boolean {
        return try {
            dbHelper.checkEmailExists(email)
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    fun close() {
        dbHelper.close()
    }
}