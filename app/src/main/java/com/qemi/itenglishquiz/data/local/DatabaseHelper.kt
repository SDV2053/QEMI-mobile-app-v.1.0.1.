package com.qemi.itenglishquiz.data.local

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.util.Log
import com.qemi.itenglishquiz.data.local.entities.*
import org.json.JSONArray

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "english_quiz.db"
        private const val DATABASE_VERSION = 2 // Увеличенная версия для пересоздания БД

        // Таблица пользователей
        const val TABLE_USERS = "users"
        const val COLUMN_USER_ID = "id"
        const val COLUMN_USERNAME = "username"
        const val COLUMN_EMAIL = "email"
        const val COLUMN_PASSWORD = "password"
        const val COLUMN_ROLE = "role"
        const val COLUMN_PROFILE_IMAGE = "profile_image_path"
        const val COLUMN_CREATED_AT = "created_at"
        const val COLUMN_IS_ACTIVE = "is_active"

        // Таблица слов
        const val TABLE_WORDS = "words"
        const val COLUMN_WORD_ID = "id"
        const val COLUMN_ENGLISH_WORD = "english_word"
        const val COLUMN_RUSSIAN_TRANSLATION = "russian_translation"
        const val COLUMN_CATEGORY = "category"
        const val COLUMN_EXAMPLE = "example_sentence"
        const val COLUMN_DIFFICULTY = "difficulty"
        const val COLUMN_ADDED_BY_USER = "added_by_user_id"
        const val COLUMN_ADDED_DATE = "added_date"
        const val COLUMN_WORD_IS_ACTIVE = "is_active"

        // Таблица тестов
        const val TABLE_QUIZZES = "quizzes"
        const val COLUMN_QUIZ_ID = "id"
        const val COLUMN_QUIZ_TITLE = "title"
        const val COLUMN_QUIZ_DESCRIPTION = "description"
        const val COLUMN_QUIZ_CATEGORY = "category"
        const val COLUMN_QUIZ_DIFFICULTY = "difficulty"
        const val COLUMN_QUIZ_QUESTIONS_JSON = "questions_json"
        const val COLUMN_QUIZ_CREATED_BY = "created_by_user_id"
        const val COLUMN_QUIZ_CREATED_AT = "created_at"
        const val COLUMN_QUIZ_IS_ACTIVE = "is_active"

        // Таблица вопросов
        const val TABLE_QUESTIONS = "questions"
        const val COLUMN_QUESTION_ID = "id"
        const val COLUMN_QUESTION_TEXT = "question_text"
        const val COLUMN_QUESTION_TYPE = "question_type" // 'single', 'multiple', 'text'
        const val COLUMN_QUESTION_OPTIONS_JSON = "options_json" // JSON с вариантами
        const val COLUMN_QUESTION_CORRECT_ANSWER = "correct_answer"
        const val COLUMN_QUESTION_EXPLANATION = "explanation"
        const val COLUMN_QUESTION_QUIZ_ID = "quiz_id"
        const val COLUMN_QUESTION_ORDER = "question_order"

        // Таблица результатов
        const val TABLE_RESULTS = "results"
        const val COLUMN_RESULT_ID = "id"
        const val COLUMN_RESULT_USER_ID = "user_id"
        const val COLUMN_RESULT_QUIZ_ID = "quiz_id"
        const val COLUMN_RESULT_SCORE = "score"
        const val COLUMN_RESULT_TOTAL_QUESTIONS = "total_questions"
        const val COLUMN_RESULT_ANSWERS_JSON = "answers_json"
        const val COLUMN_RESULT_COMPLETED_AT = "completed_at"
    }

    override fun onCreate(db: SQLiteDatabase) {
        Log.d("DatabaseHelper", "Creating database tables...")

        try {
            // Создаем таблицу пользователей
            val createUsersTable = """
                CREATE TABLE IF NOT EXISTS $TABLE_USERS (
                    $COLUMN_USER_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                    $COLUMN_USERNAME TEXT NOT NULL,
                    $COLUMN_EMAIL TEXT NOT NULL UNIQUE,
                    $COLUMN_PASSWORD TEXT NOT NULL,
                    $COLUMN_ROLE TEXT DEFAULT 'USER',
                    $COLUMN_PROFILE_IMAGE TEXT,
                    $COLUMN_CREATED_AT INTEGER DEFAULT (strftime('%s', 'now')),
                    $COLUMN_IS_ACTIVE INTEGER DEFAULT 1
                )
            """.trimIndent()
            db.execSQL(createUsersTable)
            Log.d("DatabaseHelper", "Table $TABLE_USERS created")

            // Создаем таблицу слов
            val createWordsTable = """
                CREATE TABLE IF NOT EXISTS $TABLE_WORDS (
                    $COLUMN_WORD_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                    $COLUMN_ENGLISH_WORD TEXT NOT NULL,
                    $COLUMN_RUSSIAN_TRANSLATION TEXT NOT NULL,
                    $COLUMN_CATEGORY TEXT DEFAULT 'IT',
                    $COLUMN_EXAMPLE TEXT,
                    $COLUMN_DIFFICULTY TEXT DEFAULT 'MEDIUM',
                    $COLUMN_ADDED_BY_USER INTEGER NOT NULL,
                    $COLUMN_ADDED_DATE INTEGER DEFAULT (strftime('%s', 'now')),
                    $COLUMN_WORD_IS_ACTIVE INTEGER DEFAULT 1,
                    FOREIGN KEY ($COLUMN_ADDED_BY_USER) REFERENCES $TABLE_USERS($COLUMN_USER_ID)
                )
            """.trimIndent()
            db.execSQL(createWordsTable)
            Log.d("DatabaseHelper", "Table $TABLE_WORDS created")

            // Создаем таблицу тестов
            val createQuizzesTable = """
                CREATE TABLE IF NOT EXISTS $TABLE_QUIZZES (
                    $COLUMN_QUIZ_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                    $COLUMN_QUIZ_TITLE TEXT NOT NULL,
                    $COLUMN_QUIZ_DESCRIPTION TEXT,
                    $COLUMN_QUIZ_CATEGORY TEXT DEFAULT 'IT',
                    $COLUMN_QUIZ_DIFFICULTY TEXT DEFAULT 'MEDIUM',
                    $COLUMN_QUIZ_QUESTIONS_JSON TEXT,
                    $COLUMN_QUIZ_CREATED_BY INTEGER NOT NULL,
                    $COLUMN_QUIZ_CREATED_AT INTEGER DEFAULT (strftime('%s', 'now')),
                    $COLUMN_QUIZ_IS_ACTIVE INTEGER DEFAULT 1,
                    FOREIGN KEY ($COLUMN_QUIZ_CREATED_BY) REFERENCES $TABLE_USERS($COLUMN_USER_ID)
                )
            """.trimIndent()
            db.execSQL(createQuizzesTable)
            Log.d("DatabaseHelper", "Table $TABLE_QUIZZES created")

            // Создаем таблицу вопросов
            val createQuestionsTable = """
                CREATE TABLE IF NOT EXISTS $TABLE_QUESTIONS (
                    $COLUMN_QUESTION_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                    $COLUMN_QUESTION_TEXT TEXT NOT NULL,
                    $COLUMN_QUESTION_TYPE TEXT DEFAULT 'single',
                    $COLUMN_QUESTION_OPTIONS_JSON TEXT,
                    $COLUMN_QUESTION_CORRECT_ANSWER TEXT,
                    $COLUMN_QUESTION_EXPLANATION TEXT,
                    $COLUMN_QUESTION_QUIZ_ID INTEGER NOT NULL,
                    $COLUMN_QUESTION_ORDER INTEGER DEFAULT 0,
                    FOREIGN KEY ($COLUMN_QUESTION_QUIZ_ID) REFERENCES $TABLE_QUIZZES($COLUMN_QUIZ_ID)
                )
            """.trimIndent()
            db.execSQL(createQuestionsTable)
            Log.d("DatabaseHelper", "Table $TABLE_QUESTIONS created")

            // Создаем таблицу результатов
            val createResultsTable = """
                CREATE TABLE IF NOT EXISTS $TABLE_RESULTS (
                    $COLUMN_RESULT_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                    $COLUMN_RESULT_USER_ID INTEGER NOT NULL,
                    $COLUMN_RESULT_QUIZ_ID INTEGER NOT NULL,
                    $COLUMN_RESULT_SCORE INTEGER DEFAULT 0,
                    $COLUMN_RESULT_TOTAL_QUESTIONS INTEGER DEFAULT 0,
                    $COLUMN_RESULT_ANSWERS_JSON TEXT,
                    $COLUMN_RESULT_COMPLETED_AT INTEGER DEFAULT (strftime('%s', 'now')),
                    FOREIGN KEY ($COLUMN_RESULT_USER_ID) REFERENCES $TABLE_USERS($COLUMN_USER_ID),
                    FOREIGN KEY ($COLUMN_RESULT_QUIZ_ID) REFERENCES $TABLE_QUIZZES($COLUMN_QUIZ_ID)
                )
            """.trimIndent()
            db.execSQL(createResultsTable)
            Log.d("DatabaseHelper", "Table $TABLE_RESULTS created")

            // Проверяем создание таблиц
            val cursor = db.rawQuery("SELECT name FROM sqlite_master WHERE type='table'", null)
            Log.d("DatabaseHelper", "Tables in database:")
            while (cursor.moveToNext()) {
                Log.d("DatabaseHelper", "Table found: ${cursor.getString(0)}")
            }
            cursor.close()

            // Добавляем администратора по умолчанию
            addDefaultAdmin(db)

            // Добавляем тестовый тест
            addSampleQuiz(db)

            Log.d("DatabaseHelper", "Database created successfully")

        } catch (e: Exception) {
            Log.e("DatabaseHelper", "Error creating database: ${e.message}")
            e.printStackTrace()
        }
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        Log.d("DatabaseHelper", "Upgrading database from version $oldVersion to $newVersion")
        try {
            if (oldVersion < 2) {
                // Удаляем старые таблицы и создаем заново для версии 2
                db.execSQL("DROP TABLE IF EXISTS $TABLE_RESULTS")
                db.execSQL("DROP TABLE IF EXISTS $TABLE_QUESTIONS")
                db.execSQL("DROP TABLE IF EXISTS $TABLE_QUIZZES")
                db.execSQL("DROP TABLE IF EXISTS $TABLE_WORDS")
                db.execSQL("DROP TABLE IF EXISTS $TABLE_USERS")
                onCreate(db)
                Log.d("DatabaseHelper", "Database upgraded to version 2")
            }
        } catch (e: Exception) {
            Log.e("DatabaseHelper", "Error upgrading database: ${e.message}")
        }
    }

    private fun addDefaultAdmin(db: SQLiteDatabase) {
        try {
            val adminEmail = "admin@gmail.com"
            val adminPassword = "admin"

            // Проверяем, существует ли уже администратор
            val cursor = db.query(
                TABLE_USERS,
                null,
                "$COLUMN_EMAIL = ?",
                arrayOf(adminEmail),
                null, null, null
            )

            if (cursor.count == 0) {
                val values = ContentValues().apply {
                    put(COLUMN_USERNAME, "Administrator")
                    put(COLUMN_EMAIL, adminEmail)
                    put(COLUMN_PASSWORD, adminPassword)
                    put(COLUMN_ROLE, "ADMIN")
                }
                db.insert(TABLE_USERS, null, values)
                Log.d("DatabaseHelper", "Default admin created")
            } else {
                Log.d("DatabaseHelper", "Admin already exists")
            }
            cursor.close()
        } catch (e: Exception) {
            Log.e("DatabaseHelper", "Error creating default admin: ${e.message}")
        }
    }

    private fun addSampleQuiz(db: SQLiteDatabase) {
        try {
            // Проверяем, есть ли уже тестовый тест
            val cursor = db.query(
                TABLE_QUIZZES,
                null,
                "$COLUMN_QUIZ_TITLE = ?",
                arrayOf("Основы IT терминологии"),
                null, null, null
            )

            if (cursor.count == 0) {
                // Пример теста по IT английскому
                val quizValues = ContentValues().apply {
                    put(COLUMN_QUIZ_TITLE, "Основы IT терминологии")
                    put(COLUMN_QUIZ_DESCRIPTION, "Тест на знание основных IT терминов на английском языке")
                    put(COLUMN_QUIZ_CATEGORY, "IT Общие")
                    put(COLUMN_QUIZ_DIFFICULTY, "Лёгкий")
                    put(COLUMN_QUIZ_CREATED_BY, 1) // ID администратора
                }

                val quizId = db.insert(TABLE_QUIZZES, null, quizValues)

                if (quizId != -1L) {
                    // Добавляем примерные вопросы
                    val questions = listOf(
                        ContentValues().apply {
                            put(COLUMN_QUESTION_TEXT, "Что означает термин 'debug' в программировании?")
                            put(COLUMN_QUESTION_TYPE, "single")
                            put(COLUMN_QUESTION_OPTIONS_JSON, JSONArray(listOf(
                                "Отладка",
                                "Сборка",
                                "Тестирование",
                                "Компиляция"
                            )).toString())
                            put(COLUMN_QUESTION_CORRECT_ANSWER, "1")
                            put(COLUMN_QUESTION_EXPLANATION, "Debug - процесс поиска и исправления ошибок в программе")
                            put(COLUMN_QUESTION_QUIZ_ID, quizId)
                            put(COLUMN_QUESTION_ORDER, 1)
                        },
                        ContentValues().apply {
                            put(COLUMN_QUESTION_TEXT, "Что такое 'API'?")
                            put(COLUMN_QUESTION_TYPE, "single")
                            put(COLUMN_QUESTION_OPTIONS_JSON, JSONArray(listOf(
                                "Application Programming Interface",
                                "Advanced Programming Instruction",
                                "Automated Program Integration",
                                "Application Process Integration"
                            )).toString())
                            put(COLUMN_QUESTION_CORRECT_ANSWER, "1")
                            put(COLUMN_QUESTION_EXPLANATION, "API - интерфейс программирования приложений")
                            put(COLUMN_QUESTION_QUIZ_ID, quizId)
                            put(COLUMN_QUESTION_ORDER, 2)
                        },
                        ContentValues().apply {
                            put(COLUMN_QUESTION_TEXT, "Что означает термин 'backend'?")
                            put(COLUMN_QUESTION_TYPE, "single")
                            put(COLUMN_QUESTION_OPTIONS_JSON, JSONArray(listOf(
                                "Серверная часть приложения",
                                "Клиентская часть приложения",
                                "База данных",
                                "Пользовательский интерфейс"
                            )).toString())
                            put(COLUMN_QUESTION_CORRECT_ANSWER, "1")
                            put(COLUMN_QUESTION_EXPLANATION, "Backend - серверная логика приложения")
                            put(COLUMN_QUESTION_QUIZ_ID, quizId)
                            put(COLUMN_QUESTION_ORDER, 3)
                        }
                    )

                    for (question in questions) {
                        db.insert(TABLE_QUESTIONS, null, question)
                    }
                    Log.d("DatabaseHelper", "Sample quiz created with ID: $quizId")
                }
            } else {
                Log.d("DatabaseHelper", "Sample quiz already exists")
            }
            cursor.close()
        } catch (e: Exception) {
            Log.e("DatabaseHelper", "Error creating sample quiz: ${e.message}")
        }
    }

    // ==================== МЕТОДЫ ДЛЯ РАБОТЫ С ПОЛЬЗОВАТЕЛЯМИ ====================

    fun addUser(user: User): Long {
        return try {
            val db = this.writableDatabase
            val values = ContentValues().apply {
                put(COLUMN_USERNAME, user.username)
                put(COLUMN_EMAIL, user.email)
                put(COLUMN_PASSWORD, user.password)
                put(COLUMN_ROLE, user.role)
                user.profileImagePath?.let { put(COLUMN_PROFILE_IMAGE, it) }
            }
            db.insert(TABLE_USERS, null, values)
        } catch (e: Exception) {
            Log.e("DatabaseHelper", "Error adding user: ${e.message}")
            -1L
        }
    }

    fun getUserByEmail(email: String): User? {
        return try {
            val db = this.readableDatabase
            val cursor = db.query(
                TABLE_USERS,
                null,
                "$COLUMN_EMAIL = ?",
                arrayOf(email),
                null, null, null
            )

            if (cursor.moveToFirst()) {
                User(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_USER_ID)),
                    username = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USERNAME)),
                    email = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EMAIL)),
                    password = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PASSWORD)),
                    role = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ROLE)),
                    profileImagePath = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PROFILE_IMAGE))
                )
            } else {
                null
            }.also { cursor.close() }
        } catch (e: Exception) {
            Log.e("DatabaseHelper", "Error getting user by email: ${e.message}")
            null
        }
    }

    fun getUserById(userId: Int): User? {
        return try {
            val db = this.readableDatabase
            val cursor = db.query(
                TABLE_USERS,
                null,
                "$COLUMN_USER_ID = ?",
                arrayOf(userId.toString()),
                null, null, null
            )

            if (cursor.moveToFirst()) {
                User(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_USER_ID)),
                    username = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USERNAME)),
                    email = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EMAIL)),
                    password = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PASSWORD)),
                    role = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ROLE)),
                    profileImagePath = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PROFILE_IMAGE))
                )
            } else {
                null
            }.also { cursor.close() }
        } catch (e: Exception) {
            Log.e("DatabaseHelper", "Error getting user by ID: ${e.message}")
            null
        }
    }

    fun checkEmailExists(email: String): Boolean {
        return try {
            val db = this.readableDatabase
            val cursor = db.query(
                TABLE_USERS,
                arrayOf(COLUMN_EMAIL),
                "$COLUMN_EMAIL = ?",
                arrayOf(email),
                null, null, null
            )
            val exists = cursor.count > 0
            cursor.close()
            exists
        } catch (e: Exception) {
            Log.e("DatabaseHelper", "Error checking email: ${e.message}")
            false
        }
    }

    fun authenticateUser(email: String, password: String): User? {
        return try {
            val db = this.readableDatabase
            val query = """
                SELECT * FROM $TABLE_USERS 
                WHERE $COLUMN_EMAIL = ? AND $COLUMN_PASSWORD = ? AND $COLUMN_IS_ACTIVE = 1
            """.trimIndent()
            val cursor = db.rawQuery(query, arrayOf(email, password))

            if (cursor.moveToFirst()) {
                User(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_USER_ID)),
                    email = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EMAIL)),
                    password = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PASSWORD)),
                    username = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USERNAME)),
                    role = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ROLE)),
                    profileImagePath = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PROFILE_IMAGE))
                )
            } else {
                null
            }.also { cursor.close() }
        } catch (e: Exception) {
            Log.e("DatabaseHelper", "Error authenticating user: ${e.message}")
            null
        }
    }

    fun updateUserProfileImage(userId: Int, imagePath: String): Boolean {
        return try {
            val db = this.writableDatabase
            val values = ContentValues().apply {
                put(COLUMN_PROFILE_IMAGE, imagePath)
            }

            val rowsAffected = db.update(
                TABLE_USERS,
                values,
                "$COLUMN_USER_ID = ?",
                arrayOf(userId.toString())
            )

            rowsAffected > 0
        } catch (e: Exception) {
            Log.e("DatabaseHelper", "Error updating profile image: ${e.message}")
            false
        }
    }

    fun getUserProfileImage(userId: Int): String? {
        return try {
            val db = this.readableDatabase
            val cursor = db.query(
                TABLE_USERS,
                arrayOf(COLUMN_PROFILE_IMAGE),
                "$COLUMN_USER_ID = ?",
                arrayOf(userId.toString()),
                null, null, null
            )

            if (cursor.moveToFirst()) {
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PROFILE_IMAGE))
            } else {
                null
            }.also { cursor.close() }
        } catch (e: Exception) {
            Log.e("DatabaseHelper", "Error getting profile image: ${e.message}")
            null
        }
    }

    fun updateUserPassword(userId: Int, newPassword: String): Boolean {
        return try {
            val db = this.writableDatabase
            val values = ContentValues().apply {
                put(COLUMN_PASSWORD, newPassword)
            }

            val rowsAffected = db.update(
                TABLE_USERS,
                values,
                "$COLUMN_USER_ID = ?",
                arrayOf(userId.toString())
            )

            rowsAffected > 0
        } catch (e: Exception) {
            Log.e("DatabaseHelper", "Error updating password: ${e.message}")
            false
        }
    }

    fun getUserRole(userId: Int): String {
        return try {
            val db = this.readableDatabase
            val cursor = db.query(
                TABLE_USERS,
                arrayOf(COLUMN_ROLE),
                "$COLUMN_USER_ID = ?",
                arrayOf(userId.toString()),
                null, null, null
            )
            if (cursor.moveToFirst()) {
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ROLE))
            } else {
                "USER"
            }.also { cursor.close() }
        } catch (e: Exception) {
            Log.e("DatabaseHelper", "Error getting user role: ${e.message}")
            "USER"
        }
    }

    // ==================== МЕТОДЫ ДЛЯ РАБОТЫ СО СЛОВАМИ ====================

    fun addWord(word: Word): Long {
        return try {
            val db = this.writableDatabase
            val values = ContentValues().apply {
                put(COLUMN_ENGLISH_WORD, word.englishWord)
                put(COLUMN_RUSSIAN_TRANSLATION, word.russianTranslation)
                put(COLUMN_CATEGORY, word.category)
                word.exampleSentence?.let { put(COLUMN_EXAMPLE, it) }
                put(COLUMN_DIFFICULTY, word.difficulty)
                put(COLUMN_ADDED_BY_USER, word.addedByUserId)
            }
            db.insert(TABLE_WORDS, null, values)
        } catch (e: Exception) {
            Log.e("DatabaseHelper", "Error adding word: ${e.message}")
            -1L
        }
    }

    fun getAllWords(): List<Word> {
        val wordList = mutableListOf<Word>()
        return try {
            val db = this.readableDatabase
            val cursor = db.query(
                TABLE_WORDS,
                null,
                "$COLUMN_WORD_IS_ACTIVE = 1",
                null, null, null,
                "$COLUMN_ADDED_DATE DESC"
            )

            while (cursor.moveToNext()) {
                val word = Word(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_WORD_ID)),
                    englishWord = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ENGLISH_WORD)),
                    russianTranslation = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_RUSSIAN_TRANSLATION)),
                    category = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CATEGORY)),
                    exampleSentence = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EXAMPLE)),
                    difficulty = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DIFFICULTY)),
                    addedByUserId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ADDED_BY_USER))
                )
                wordList.add(word)
            }
            cursor.close()
            wordList
        } catch (e: Exception) {
            Log.e("DatabaseHelper", "Error getting all words: ${e.message}")
            wordList
        }
    }

    fun getWordsByCategory(category: String): List<Word> {
        val wordList = mutableListOf<Word>()
        return try {
            val db = this.readableDatabase
            val cursor = db.query(
                TABLE_WORDS,
                null,
                "$COLUMN_CATEGORY = ? AND $COLUMN_WORD_IS_ACTIVE = 1",
                arrayOf(category),
                null, null,
                "$COLUMN_ENGLISH_WORD ASC"
            )

            while (cursor.moveToNext()) {
                val word = Word(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_WORD_ID)),
                    englishWord = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ENGLISH_WORD)),
                    russianTranslation = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_RUSSIAN_TRANSLATION)),
                    category = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CATEGORY)),
                    exampleSentence = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EXAMPLE)),
                    difficulty = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DIFFICULTY)),
                    addedByUserId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ADDED_BY_USER))
                )
                wordList.add(word)
            }
            cursor.close()
            wordList
        } catch (e: Exception) {
            Log.e("DatabaseHelper", "Error getting words by category: ${e.message}")
            wordList
        }
    }

    fun deleteWord(wordId: Int): Int {
        return try {
            val db = this.writableDatabase
            // Помечаем как неактивное вместо удаления
            val values = ContentValues().apply {
                put(COLUMN_WORD_IS_ACTIVE, 0)
            }
            db.update(
                TABLE_WORDS,
                values,
                "$COLUMN_WORD_ID = ?",
                arrayOf(wordId.toString())
            )
        } catch (e: Exception) {
            Log.e("DatabaseHelper", "Error deleting word: ${e.message}")
            0
        }
    }

    fun getWordById(wordId: Int): Word? {
        return try {
            val db = this.readableDatabase
            val cursor = db.query(
                TABLE_WORDS,
                null,
                "$COLUMN_WORD_ID = ? AND $COLUMN_WORD_IS_ACTIVE = 1",
                arrayOf(wordId.toString()),
                null, null, null
            )

            if (cursor.moveToFirst()) {
                Word(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_WORD_ID)),
                    englishWord = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ENGLISH_WORD)),
                    russianTranslation = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_RUSSIAN_TRANSLATION)),
                    category = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CATEGORY)),
                    exampleSentence = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EXAMPLE)),
                    difficulty = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DIFFICULTY)),
                    addedByUserId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ADDED_BY_USER))
                )
            } else {
                null
            }.also { cursor.close() }
        } catch (e: Exception) {
            Log.e("DatabaseHelper", "Error getting word by ID: ${e.message}")
            null
        }
    }

    fun updateWord(word: Word): Int {
        return try {
            val db = this.writableDatabase
            val values = ContentValues().apply {
                put(COLUMN_ENGLISH_WORD, word.englishWord)
                put(COLUMN_RUSSIAN_TRANSLATION, word.russianTranslation)
                put(COLUMN_CATEGORY, word.category)
                word.exampleSentence?.let { put(COLUMN_EXAMPLE, it) }
                put(COLUMN_DIFFICULTY, word.difficulty)
            }
            db.update(
                TABLE_WORDS,
                values,
                "$COLUMN_WORD_ID = ?",
                arrayOf(word.id.toString())
            )
        } catch (e: Exception) {
            Log.e("DatabaseHelper", "Error updating word: ${e.message}")
            0
        }
    }

    fun searchWords(query: String): List<Word> {
        val wordList = mutableListOf<Word>()
        return try {
            val db = this.readableDatabase
            val sqlQuery = """
                SELECT * FROM $TABLE_WORDS 
                WHERE ($COLUMN_ENGLISH_WORD LIKE ? OR $COLUMN_RUSSIAN_TRANSLATION LIKE ?) 
                AND $COLUMN_WORD_IS_ACTIVE = 1
                ORDER BY $COLUMN_ENGLISH_WORD ASC
            """.trimIndent()
            val cursor = db.rawQuery(sqlQuery, arrayOf("%$query%", "%$query%"))

            while (cursor.moveToNext()) {
                val word = Word(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_WORD_ID)),
                    englishWord = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ENGLISH_WORD)),
                    russianTranslation = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_RUSSIAN_TRANSLATION)),
                    category = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CATEGORY)),
                    exampleSentence = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EXAMPLE)),
                    difficulty = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DIFFICULTY)),
                    addedByUserId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ADDED_BY_USER))
                )
                wordList.add(word)
            }
            cursor.close()
            wordList
        } catch (e: Exception) {
            Log.e("DatabaseHelper", "Error searching words: ${e.message}")
            wordList
        }
    }

    // ==================== МЕТОДЫ ДЛЯ РАБОТЫ С ТЕСТАМИ ====================

    fun addQuiz(quiz: Quiz): Long {
        return try {
            val db = this.writableDatabase
            val values = ContentValues().apply {
                put(COLUMN_QUIZ_TITLE, quiz.title)
                put(COLUMN_QUIZ_DESCRIPTION, quiz.description)
                put(COLUMN_QUIZ_CATEGORY, quiz.category)
                put(COLUMN_QUIZ_DIFFICULTY, quiz.difficulty)
                put(COLUMN_QUIZ_QUESTIONS_JSON, quiz.questionsJson)
                put(COLUMN_QUIZ_CREATED_BY, quiz.createdByUserId)
            }
            val result = db.insert(TABLE_QUIZZES, null, values)
            Log.d("DatabaseHelper", "Quiz added with ID: $result")
            result
        } catch (e: Exception) {
            Log.e("DatabaseHelper", "Error adding quiz: ${e.message}")
            -1L
        }
    }

    fun getQuizById(quizId: Int): Quiz? {
        return try {
            val db = this.readableDatabase
            val cursor = db.query(
                TABLE_QUIZZES,
                null,
                "$COLUMN_QUIZ_ID = ? AND $COLUMN_QUIZ_IS_ACTIVE = 1",
                arrayOf(quizId.toString()),
                null, null, null
            )

            if (cursor.moveToFirst()) {
                Quiz(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_QUIZ_ID)),
                    title = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_QUIZ_TITLE)),
                    description = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_QUIZ_DESCRIPTION)),
                    category = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_QUIZ_CATEGORY)),
                    difficulty = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_QUIZ_DIFFICULTY)),
                    questionsJson = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_QUIZ_QUESTIONS_JSON)),
                    createdByUserId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_QUIZ_CREATED_BY)),
                    createdAt = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_QUIZ_CREATED_AT)),
                    isActive = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_QUIZ_IS_ACTIVE)) == 1
                )
            } else {
                null
            }.also { cursor.close() }
        } catch (e: Exception) {
            Log.e("DatabaseHelper", "Error getting quiz by ID: ${e.message}")
            null
        }
    }

    fun getAllQuizzes(): List<Quiz> {
        val quizList = mutableListOf<Quiz>()
        return try {
            val db = this.readableDatabase
            val cursor = db.query(
                TABLE_QUIZZES,
                null,
                "$COLUMN_QUIZ_IS_ACTIVE = 1",
                null, null, null,
                "$COLUMN_QUIZ_CREATED_AT DESC"
            )

            while (cursor.moveToNext()) {
                val quiz = Quiz(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_QUIZ_ID)),
                    title = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_QUIZ_TITLE)),
                    description = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_QUIZ_DESCRIPTION)),
                    category = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_QUIZ_CATEGORY)),
                    difficulty = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_QUIZ_DIFFICULTY)),
                    questionsJson = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_QUIZ_QUESTIONS_JSON)),
                    createdByUserId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_QUIZ_CREATED_BY)),
                    createdAt = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_QUIZ_CREATED_AT)),
                    isActive = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_QUIZ_IS_ACTIVE)) == 1
                )
                quizList.add(quiz)
            }
            cursor.close()
            quizList
        } catch (e: Exception) {
            Log.e("DatabaseHelper", "Error getting all quizzes: ${e.message}")
            quizList
        }
    }

    fun getQuizzesByCategory(category: String): List<Quiz> {
        val quizList = mutableListOf<Quiz>()
        return try {
            val db = this.readableDatabase
            val cursor = db.query(
                TABLE_QUIZZES,
                null,
                "$COLUMN_QUIZ_CATEGORY = ? AND $COLUMN_QUIZ_IS_ACTIVE = 1",
                arrayOf(category),
                null, null,
                "$COLUMN_QUIZ_TITLE ASC"
            )

            while (cursor.moveToNext()) {
                val quiz = Quiz(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_QUIZ_ID)),
                    title = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_QUIZ_TITLE)),
                    description = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_QUIZ_DESCRIPTION)),
                    category = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_QUIZ_CATEGORY)),
                    difficulty = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_QUIZ_DIFFICULTY)),
                    questionsJson = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_QUIZ_QUESTIONS_JSON)),
                    createdByUserId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_QUIZ_CREATED_BY)),
                    createdAt = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_QUIZ_CREATED_AT)),
                    isActive = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_QUIZ_IS_ACTIVE)) == 1
                )
                quizList.add(quiz)
            }
            cursor.close()
            quizList
        } catch (e: Exception) {
            Log.e("DatabaseHelper", "Error getting quizzes by category: ${e.message}")
            quizList
        }
    }

    fun getAllQuizzesWithStats(): List<Quiz> {
        val quizList = mutableListOf<Quiz>()
        return try {
            val db = this.readableDatabase

            val query = """
                SELECT q.*, 
                       COUNT(DISTINCT qu.id) as questionCount,
                       COUNT(DISTINCT r.id) as attemptCount,
                       AVG(CASE WHEN r.id IS NOT NULL THEN (r.score * 100.0 / r.total_questions) ELSE 0 END) as averageScore
                FROM $TABLE_QUIZZES q
                LEFT JOIN $TABLE_QUESTIONS qu ON q.$COLUMN_QUIZ_ID = qu.$COLUMN_QUESTION_QUIZ_ID
                LEFT JOIN $TABLE_RESULTS r ON q.$COLUMN_QUIZ_ID = r.$COLUMN_RESULT_QUIZ_ID
                WHERE q.$COLUMN_QUIZ_IS_ACTIVE = 1
                GROUP BY q.$COLUMN_QUIZ_ID
                ORDER BY q.$COLUMN_QUIZ_CREATED_AT DESC
            """.trimIndent()

            val cursor = db.rawQuery(query, null)

            while (cursor.moveToNext()) {
                val quiz = Quiz(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_QUIZ_ID)),
                    title = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_QUIZ_TITLE)),
                    description = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_QUIZ_DESCRIPTION)),
                    category = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_QUIZ_CATEGORY)),
                    difficulty = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_QUIZ_DIFFICULTY)),
                    questionsJson = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_QUIZ_QUESTIONS_JSON)),
                    createdByUserId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_QUIZ_CREATED_BY)),
                    createdAt = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_QUIZ_CREATED_AT)),
                    isActive = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_QUIZ_IS_ACTIVE)) == 1,
                    questionCount = cursor.getInt(cursor.getColumnIndexOrThrow("questionCount")),
                    attemptCount = cursor.getInt(cursor.getColumnIndexOrThrow("attemptCount")),
                    averageScore = cursor.getDouble(cursor.getColumnIndexOrThrow("averageScore"))
                )
                quizList.add(quiz)
            }
            cursor.close()
            quizList
        } catch (e: Exception) {
            Log.e("DatabaseHelper", "Error getting quizzes with stats: ${e.message}")
            quizList
        }
    }

    fun deleteQuiz(quizId: Int): Boolean {
        return try {
            val db = this.writableDatabase
            // Помечаем тест как неактивный вместо удаления
            val values = ContentValues().apply {
                put(COLUMN_QUIZ_IS_ACTIVE, 0)
            }
            db.update(
                TABLE_QUIZZES,
                values,
                "$COLUMN_QUIZ_ID = ?",
                arrayOf(quizId.toString())
            ) > 0
        } catch (e: Exception) {
            Log.e("DatabaseHelper", "Error deleting quiz: ${e.message}")
            false
        }
    }

    fun updateQuiz(quiz: Quiz): Boolean {
        return try {
            val db = this.writableDatabase
            val values = ContentValues().apply {
                put(COLUMN_QUIZ_TITLE, quiz.title)
                put(COLUMN_QUIZ_DESCRIPTION, quiz.description)
                put(COLUMN_QUIZ_CATEGORY, quiz.category)
                put(COLUMN_QUIZ_DIFFICULTY, quiz.difficulty)
                put(COLUMN_QUIZ_QUESTIONS_JSON, quiz.questionsJson)
            }
            db.update(
                TABLE_QUIZZES,
                values,
                "$COLUMN_QUIZ_ID = ?",
                arrayOf(quiz.id.toString())
            ) > 0
        } catch (e: Exception) {
            Log.e("DatabaseHelper", "Error updating quiz: ${e.message}")
            false
        }
    }

    // ==================== МЕТОДЫ ДЛЯ РАБОТЫ С ВОПРОСАМИ ====================

    fun addQuestion(question: QuizQuestion): Long {
        return try {
            val db = this.writableDatabase
            val values = ContentValues().apply {
                put(COLUMN_QUESTION_TEXT, question.text)
                put(COLUMN_QUESTION_TYPE, question.type)
                put(COLUMN_QUESTION_OPTIONS_JSON, question.optionsJson)
                put(COLUMN_QUESTION_CORRECT_ANSWER, question.correctAnswer)
                put(COLUMN_QUESTION_EXPLANATION, question.explanation)
                put(COLUMN_QUESTION_QUIZ_ID, question.quizId)
                put(COLUMN_QUESTION_ORDER, question.order)
            }
            val result = db.insert(TABLE_QUESTIONS, null, values)
            Log.d("DatabaseHelper", "Question added with ID: $result")
            result
        } catch (e: Exception) {
            Log.e("DatabaseHelper", "Error adding question: ${e.message}")
            -1L
        }
    }

    fun getQuestionsForQuiz(quizId: Int): List<QuizQuestion> {
        val questions = mutableListOf<QuizQuestion>()
        return try {
            val db = this.readableDatabase
            val cursor = db.query(
                TABLE_QUESTIONS,
                null,
                "$COLUMN_QUESTION_QUIZ_ID = ?",
                arrayOf(quizId.toString()),
                null, null,
                "$COLUMN_QUESTION_ORDER ASC"
            )

            while (cursor.moveToNext()) {
                val question = QuizQuestion(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_QUESTION_ID)),
                    text = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_QUESTION_TEXT)),
                    type = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_QUESTION_TYPE)),
                    optionsJson = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_QUESTION_OPTIONS_JSON)),
                    correctAnswer = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_QUESTION_CORRECT_ANSWER)),
                    explanation = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_QUESTION_EXPLANATION)),
                    quizId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_QUESTION_QUIZ_ID)),
                    order = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_QUESTION_ORDER))
                )
                questions.add(question)
            }
            cursor.close()
            questions
        } catch (e: Exception) {
            Log.e("DatabaseHelper", "Error getting questions for quiz: ${e.message}")
            questions
        }
    }

    fun deleteQuestion(questionId: Int): Boolean {
        return try {
            val db = this.writableDatabase
            db.delete(
                TABLE_QUESTIONS,
                "$COLUMN_QUESTION_ID = ?",
                arrayOf(questionId.toString())
            ) > 0
        } catch (e: Exception) {
            Log.e("DatabaseHelper", "Error deleting question: ${e.message}")
            false
        }
    }

    fun updateQuestion(question: QuizQuestion): Boolean {
        return try {
            val db = this.writableDatabase
            val values = ContentValues().apply {
                put(COLUMN_QUESTION_TEXT, question.text)
                put(COLUMN_QUESTION_TYPE, question.type)
                put(COLUMN_QUESTION_OPTIONS_JSON, question.optionsJson)
                put(COLUMN_QUESTION_CORRECT_ANSWER, question.correctAnswer)
                put(COLUMN_QUESTION_EXPLANATION, question.explanation)
                put(COLUMN_QUESTION_ORDER, question.order)
            }
            db.update(
                TABLE_QUESTIONS,
                values,
                "$COLUMN_QUESTION_ID = ?",
                arrayOf(question.id.toString())
            ) > 0
        } catch (e: Exception) {
            Log.e("DatabaseHelper", "Error updating question: ${e.message}")
            false
        }
    }

    // ==================== МЕТОДЫ ДЛЯ РАБОТЫ С РЕЗУЛЬТАТАМИ ====================

    fun saveQuizResult(
        userId: Int,
        quizId: Int,
        score: Int,
        totalQuestions: Int,
        answersJson: String
    ): Long {
        return try {
            val db = this.writableDatabase
            val values = ContentValues().apply {
                put(COLUMN_RESULT_USER_ID, userId)
                put(COLUMN_RESULT_QUIZ_ID, quizId)
                put(COLUMN_RESULT_SCORE, score)
                put(COLUMN_RESULT_TOTAL_QUESTIONS, totalQuestions)
                put(COLUMN_RESULT_ANSWERS_JSON, answersJson)
            }
            val result = db.insert(TABLE_RESULTS, null, values)
            Log.d("DatabaseHelper", "Quiz result saved with ID: $result")
            result
        } catch (e: Exception) {
            Log.e("DatabaseHelper", "Error saving quiz result: ${e.message}")
            -1L
        }
    }

    fun getUserResults(userId: Int): List<QuizResult> {
        val results = mutableListOf<QuizResult>()
        return try {
            val db = this.readableDatabase
            val cursor = db.query(
                TABLE_RESULTS,
                null,
                "$COLUMN_RESULT_USER_ID = ?",
                arrayOf(userId.toString()),
                null, null,
                "$COLUMN_RESULT_COMPLETED_AT DESC"
            )

            while (cursor.moveToNext()) {
                val result = QuizResult(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_RESULT_ID)),
                    userId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_RESULT_USER_ID)),
                    quizId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_RESULT_QUIZ_ID)),
                    score = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_RESULT_SCORE)),
                    totalQuestions = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_RESULT_TOTAL_QUESTIONS)),
                    answersJson = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_RESULT_ANSWERS_JSON)),
                    completedAt = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_RESULT_COMPLETED_AT))
                )
                results.add(result)
            }
            cursor.close()
            results
        } catch (e: Exception) {
            Log.e("DatabaseHelper", "Error getting user results: ${e.message}")
            results
        }
    }

    fun getQuizResults(quizId: Int): List<QuizResult> {
        val results = mutableListOf<QuizResult>()
        return try {
            val db = this.readableDatabase
            val cursor = db.query(
                TABLE_RESULTS,
                null,
                "$COLUMN_RESULT_QUIZ_ID = ?",
                arrayOf(quizId.toString()),
                null, null,
                "$COLUMN_RESULT_COMPLETED_AT DESC"
            )

            while (cursor.moveToNext()) {
                val result = QuizResult(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_RESULT_ID)),
                    userId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_RESULT_USER_ID)),
                    quizId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_RESULT_QUIZ_ID)),
                    score = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_RESULT_SCORE)),
                    totalQuestions = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_RESULT_TOTAL_QUESTIONS)),
                    answersJson = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_RESULT_ANSWERS_JSON)),
                    completedAt = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_RESULT_COMPLETED_AT))
                )
                results.add(result)
            }
            cursor.close()
            results
        } catch (e: Exception) {
            Log.e("DatabaseHelper", "Error getting quiz results: ${e.message}")
            results
        }
    }

    fun getUserQuizResult(userId: Int, quizId: Int): QuizResult? {
        return try {
            val db = this.readableDatabase
            val cursor = db.query(
                TABLE_RESULTS,
                null,
                "$COLUMN_RESULT_USER_ID = ? AND $COLUMN_RESULT_QUIZ_ID = ?",
                arrayOf(userId.toString(), quizId.toString()),
                null, null,
                "$COLUMN_RESULT_COMPLETED_AT DESC",
                "1"
            )

            if (cursor.moveToFirst()) {
                QuizResult(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_RESULT_ID)),
                    userId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_RESULT_USER_ID)),
                    quizId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_RESULT_QUIZ_ID)),
                    score = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_RESULT_SCORE)),
                    totalQuestions = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_RESULT_TOTAL_QUESTIONS)),
                    answersJson = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_RESULT_ANSWERS_JSON)),
                    completedAt = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_RESULT_COMPLETED_AT))
                )
            } else {
                null
            }.also { cursor.close() }
        } catch (e: Exception) {
            Log.e("DatabaseHelper", "Error getting user quiz result: ${e.message}")
            null
        }
    }

    fun getTotalUsers(): Int {
        return try {
            val db = this.readableDatabase
            val cursor = db.rawQuery("SELECT COUNT(*) FROM $TABLE_USERS WHERE $COLUMN_IS_ACTIVE = 1", null)
            cursor.moveToFirst()
            val count = cursor.getInt(0)
            cursor.close()
            count
        } catch (e: Exception) {
            Log.e("DatabaseHelper", "Error getting total users: ${e.message}")
            0
        }
    }

    fun getTotalQuizzes(): Int {
        return try {
            val db = this.readableDatabase
            val cursor = db.rawQuery("SELECT COUNT(*) FROM $TABLE_QUIZZES WHERE $COLUMN_QUIZ_IS_ACTIVE = 1", null)
            cursor.moveToFirst()
            val count = cursor.getInt(0)
            cursor.close()
            count
        } catch (e: Exception) {
            Log.e("DatabaseHelper", "Error getting total quizzes: ${e.message}")
            0
        }
    }

    fun getTotalResults(): Int {
        return try {
            val db = this.readableDatabase
            val cursor = db.rawQuery("SELECT COUNT(*) FROM $TABLE_RESULTS", null)
            cursor.moveToFirst()
            val count = cursor.getInt(0)
            cursor.close()
            count
        } catch (e: Exception) {
            Log.e("DatabaseHelper", "Error getting total results: ${e.message}")
            0
        }
    }

    override fun onOpen(db: SQLiteDatabase) {
        super.onOpen(db)
        if (!db.isReadOnly) {
            // Включаем поддержку внешних ключей
            db.execSQL("PRAGMA foreign_keys = ON;")
        }
    }
}