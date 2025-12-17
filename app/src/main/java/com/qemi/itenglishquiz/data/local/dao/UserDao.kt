//package com.qemi.itenglishquiz.data.local.dao

//import androidx.room.*
//import com.qemi.itenglishquiz.data.local.entities.User
//import kotlinx.coroutines.flow.Flow

//@Dao
//interface UserDao {

    //@Insert(onConflict = OnConflictStrategy.REPLACE)
    //suspend fun insertUser(user: User): Long

    //@Query("SELECT * FROM users WHERE email = :email")
    //suspend fun getUserByEmail(email: String): User?

    //@Query("SELECT COUNT(*) FROM users WHERE email = :email")
    //suspend fun checkEmailExists(email: String): Int

    //@Query("SELECT * FROM users WHERE email = :email AND password = :password")
    //suspend fun authenticateUser(email: String, password: String): User?
//}