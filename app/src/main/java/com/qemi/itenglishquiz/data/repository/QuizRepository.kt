package com.qemi.itenglishquiz.data.repository

import android.content.Context
import android.content.ContentValues
import com.qemi.itenglishquiz.data.local.DatabaseHelper
import com.qemi.itenglishquiz.data.local.DatabaseContract
import com.qemi.itenglishquiz.data.local.entities.Quiz
import com.qemi.itenglishquiz.data.local.entities.QuizQuestion
import com.qemi.itenglishquiz.data.local.entities.QuizResult

class QuizRepository(private val context: Context) {

    private val dbHelper: DatabaseHelper by lazy {
        DatabaseHelper(context)
    }

    // работа с тестами
    fun createQuiz(quiz: Quiz): Long {
        return try {
            val db = dbHelper.writableDatabase
            val values = ContentValues().apply {
                put(DatabaseContract.COLUMN_QUIZ_TITLE, quiz.title)
                put(DatabaseContract.COLUMN_QUIZ_DESCRIPTION, quiz.description)
                put(DatabaseContract.COLUMN_QUIZ_CATEGORY, quiz.category)
                put(DatabaseContract.COLUMN_QUIZ_DIFFICULTY, quiz.difficulty)
                put(DatabaseContract.COLUMN_QUIZ_QUESTIONS_JSON, quiz.questionsJson)
                put(DatabaseContract.COLUMN_QUIZ_CREATED_BY, quiz.createdByUserId)
            }
            db.insert(DatabaseContract.TABLE_QUIZZES, null, values)
        } catch (e: Exception) {
            e.printStackTrace()
            -1
        }
    }

    fun getAllQuizzes(): List<Quiz> {
        val quizList = mutableListOf<Quiz>()
        return try {
            val db = dbHelper.readableDatabase
            val cursor = db.query(
                DatabaseContract.TABLE_QUIZZES,
                null,
                "${DatabaseContract.COLUMN_QUIZ_IS_ACTIVE} = 1",
                null, null, null,
                "${DatabaseContract.COLUMN_QUIZ_CREATED_AT} DESC"
            )

            while (cursor.moveToNext()) {
                val quiz = Quiz(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseContract.COLUMN_QUIZ_ID)),
                    title = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.COLUMN_QUIZ_TITLE)),
                    description = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.COLUMN_QUIZ_DESCRIPTION)),
                    category = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.COLUMN_QUIZ_CATEGORY)),
                    difficulty = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.COLUMN_QUIZ_DIFFICULTY)),
                    questionsJson = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.COLUMN_QUIZ_QUESTIONS_JSON)),
                    createdByUserId = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseContract.COLUMN_QUIZ_CREATED_BY)),
                    createdAt = cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseContract.COLUMN_QUIZ_CREATED_AT)),
                    isActive = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseContract.COLUMN_QUIZ_IS_ACTIVE)) == 1
                )
                quizList.add(quiz)
            }
            cursor.close()
            quizList
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    fun getQuizById(quizId: Int): Quiz? {
        return try {
            val db = dbHelper.readableDatabase
            val cursor = db.query(
                DatabaseContract.TABLE_QUIZZES,
                null,
                "${DatabaseContract.COLUMN_QUIZ_ID} = ? AND ${DatabaseContract.COLUMN_QUIZ_IS_ACTIVE} = 1",
                arrayOf(quizId.toString()),
                null, null, null
            )

            if (cursor.moveToFirst()) {
                Quiz(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseContract.COLUMN_QUIZ_ID)),
                    title = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.COLUMN_QUIZ_TITLE)),
                    description = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.COLUMN_QUIZ_DESCRIPTION)),
                    category = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.COLUMN_QUIZ_CATEGORY)),
                    difficulty = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.COLUMN_QUIZ_DIFFICULTY)),
                    questionsJson = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.COLUMN_QUIZ_QUESTIONS_JSON)),
                    createdByUserId = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseContract.COLUMN_QUIZ_CREATED_BY)),
                    createdAt = cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseContract.COLUMN_QUIZ_CREATED_AT)),
                    isActive = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseContract.COLUMN_QUIZ_IS_ACTIVE)) == 1
                )
            } else {
                null
            }.also { cursor.close() }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    // работа с вопросами
    fun addQuestionToQuiz(question: QuizQuestion): Long {
        return try {
            val db = dbHelper.writableDatabase
            val values = ContentValues().apply {
                put(DatabaseContract.COLUMN_QUESTION_TEXT, question.text)
                put(DatabaseContract.COLUMN_QUESTION_TYPE, question.type)
                put(DatabaseContract.COLUMN_QUESTION_OPTIONS_JSON, question.optionsJson)
                put(DatabaseContract.COLUMN_QUESTION_CORRECT_ANSWER, question.correctAnswer)
                put(DatabaseContract.COLUMN_QUESTION_EXPLANATION, question.explanation)
                put(DatabaseContract.COLUMN_QUESTION_QUIZ_ID, question.quizId)
                put(DatabaseContract.COLUMN_QUESTION_ORDER, question.order)
            }
            db.insert(DatabaseContract.TABLE_QUESTIONS, null, values)
        } catch (e: Exception) {
            e.printStackTrace()
            -1
        }
    }

    fun getQuestionsForQuiz(quizId: Int): List<QuizQuestion> {
        val questions = mutableListOf<QuizQuestion>()
        return try {
            val db = dbHelper.readableDatabase
            val cursor = db.query(
                DatabaseContract.TABLE_QUESTIONS,
                null,
                "${DatabaseContract.COLUMN_QUESTION_QUIZ_ID} = ?",
                arrayOf(quizId.toString()),
                null, null,
                "${DatabaseContract.COLUMN_QUESTION_ORDER} ASC"
            )

            while (cursor.moveToNext()) {
                val question = QuizQuestion(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseContract.COLUMN_QUESTION_ID)),
                    text = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.COLUMN_QUESTION_TEXT)),
                    type = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.COLUMN_QUESTION_TYPE)),
                    optionsJson = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.COLUMN_QUESTION_OPTIONS_JSON)),
                    correctAnswer = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.COLUMN_QUESTION_CORRECT_ANSWER)),
                    explanation = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.COLUMN_QUESTION_EXPLANATION)).takeIf { !it.isNullOrEmpty() },
                    quizId = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseContract.COLUMN_QUESTION_QUIZ_ID)),
                    order = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseContract.COLUMN_QUESTION_ORDER))
                )
                questions.add(question)
            }
            cursor.close()
            questions
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    // работа с результатами
    fun saveQuizResult(result: QuizResult): Long {
        return try {
            val db = dbHelper.writableDatabase
            val values = ContentValues().apply {
                put(DatabaseContract.COLUMN_RESULT_USER_ID, result.userId)
                put(DatabaseContract.COLUMN_RESULT_QUIZ_ID, result.quizId)
                put(DatabaseContract.COLUMN_RESULT_SCORE, result.score)
                put(DatabaseContract.COLUMN_RESULT_TOTAL_QUESTIONS, result.totalQuestions)
                put(DatabaseContract.COLUMN_RESULT_ANSWERS_JSON, result.answersJson)
                put(DatabaseContract.COLUMN_RESULT_COMPLETED_AT, result.completedAt)
            }
            db.insert(DatabaseContract.TABLE_RESULTS, null, values)
        } catch (e: Exception) {
            e.printStackTrace()
            -1
        }
    }

    fun getUserResults(userId: Int): List<QuizResult> {
        val results = mutableListOf<QuizResult>()
        return try {
            val db = dbHelper.readableDatabase
            val cursor = db.query(
                DatabaseContract.TABLE_RESULTS,
                null,
                "${DatabaseContract.COLUMN_RESULT_USER_ID} = ?",
                arrayOf(userId.toString()),
                null, null,
                "${DatabaseContract.COLUMN_RESULT_COMPLETED_AT} DESC"
            )

            while (cursor.moveToNext()) {
                val result = QuizResult(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseContract.COLUMN_RESULT_ID)),
                    userId = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseContract.COLUMN_RESULT_USER_ID)),
                    quizId = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseContract.COLUMN_RESULT_QUIZ_ID)),
                    score = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseContract.COLUMN_RESULT_SCORE)),
                    totalQuestions = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseContract.COLUMN_RESULT_TOTAL_QUESTIONS)),
                    answersJson = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.COLUMN_RESULT_ANSWERS_JSON)),
                    completedAt = cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseContract.COLUMN_RESULT_COMPLETED_AT))
                )
                results.add(result)
            }
            cursor.close()
            results
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    // вспомогательные методы
    fun deleteQuiz(quizId: Int): Boolean {
        return try {
            val db = dbHelper.writableDatabase
            // Помечаем тест как неактивный вместо удаления
            val values = ContentValues().apply {
                put(DatabaseContract.COLUMN_QUIZ_IS_ACTIVE, 0)
            }
            db.update(
                DatabaseContract.TABLE_QUIZZES,
                values,
                "${DatabaseContract.COLUMN_QUIZ_ID} = ?",
                arrayOf(quizId.toString())
            ) > 0
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    fun close() {
        dbHelper.close()
    }
}