package com.qemi.itenglishquiz.data.local

object DatabaseContract {
    // Database info
    const val DATABASE_NAME = "english_quiz.db"
    const val DATABASE_VERSION = 1

    // Table names
    const val TABLE_USERS = "users"
    const val TABLE_WORDS = "words"
    const val TABLE_QUIZZES = "quizzes"
    const val TABLE_QUESTIONS = "questions"
    const val TABLE_RESULTS = "results"

    // Common column
    const val COLUMN_ID = "id"

    // Users table columns
    const val COLUMN_USER_ID = "id"
    const val COLUMN_USERNAME = "username"
    const val COLUMN_EMAIL = "email"
    const val COLUMN_PASSWORD = "password"
    const val COLUMN_ROLE = "role"
    const val COLUMN_PROFILE_IMAGE = "profile_image_path"
    const val COLUMN_CREATED_AT = "created_at"
    const val COLUMN_IS_ACTIVE = "is_active"

    // Words table columns
    const val COLUMN_WORD_ID = "id"
    const val COLUMN_ENGLISH_WORD = "english_word"
    const val COLUMN_RUSSIAN_TRANSLATION = "russian_translation"
    const val COLUMN_CATEGORY = "category"
    const val COLUMN_EXAMPLE = "example_sentence"
    const val COLUMN_DIFFICULTY = "difficulty"
    const val COLUMN_ADDED_BY_USER = "added_by_user_id"
    const val COLUMN_ADDED_DATE = "added_date"
    const val COLUMN_WORD_IS_ACTIVE = "is_active"

    // Quizzes table columns
    const val COLUMN_QUIZ_ID = "id"
    const val COLUMN_QUIZ_TITLE = "title"
    const val COLUMN_QUIZ_DESCRIPTION = "description"
    const val COLUMN_QUIZ_CATEGORY = "category"
    const val COLUMN_QUIZ_DIFFICULTY = "difficulty"
    const val COLUMN_QUIZ_QUESTIONS_JSON = "questions_json"
    const val COLUMN_QUIZ_CREATED_BY = "created_by_user_id"
    const val COLUMN_QUIZ_CREATED_AT = "created_at"
    const val COLUMN_QUIZ_IS_ACTIVE = "is_active"

    // Questions table columns
    const val COLUMN_QUESTION_ID = "id"
    const val COLUMN_QUESTION_TEXT = "question_text"
    const val COLUMN_QUESTION_TYPE = "question_type"
    const val COLUMN_QUESTION_OPTIONS_JSON = "options_json"
    const val COLUMN_QUESTION_CORRECT_ANSWER = "correct_answer"
    const val COLUMN_QUESTION_EXPLANATION = "explanation"
    const val COLUMN_QUESTION_QUIZ_ID = "quiz_id"
    const val COLUMN_QUESTION_ORDER = "question_order"

    // Results table columns
    const val COLUMN_RESULT_ID = "id"
    const val COLUMN_RESULT_USER_ID = "user_id"
    const val COLUMN_RESULT_QUIZ_ID = "quiz_id"
    const val COLUMN_RESULT_SCORE = "score"
    const val COLUMN_RESULT_TOTAL_QUESTIONS = "total_questions"
    const val COLUMN_RESULT_ANSWERS_JSON = "answers_json"
    const val COLUMN_RESULT_COMPLETED_AT = "completed_at"
}