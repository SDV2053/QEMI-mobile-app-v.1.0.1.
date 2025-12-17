//package com.qemi.itenglishquiz.data.local.dao

//import androidx.room.*
//import com.qemi.itenglishquiz.data.local.entities.Quiz
//import kotlinx.coroutines.flow.Flow

//@Dao
//interface QuizDao {

    //@Insert
    //suspend fun insertQuiz(quiz: Quiz): Long

    //@Query("SELECT * FROM quizzes WHERE isActive = 1")
    //fun getAllQuizzes(): Flow<List<Quiz>>

    //@Query("SELECT * FROM quizzes WHERE id = :quizId")
    //suspend fun getQuizById(quizId: Int): Quiz?
//}