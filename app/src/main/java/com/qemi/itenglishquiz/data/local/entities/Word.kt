package com.qemi.itenglishquiz.data.local.entities

data class Word(
    val id: Int = 0,
    val englishWord: String,
    val russianTranslation: String,
    val category: String = "IT",
    val exampleSentence: String? = null,
    val difficulty: String = "MEDIUM",
    val addedByUserId: Int,
    val addedDate: Long = System.currentTimeMillis(),
    val isActive: Boolean = true
) {
    companion object {
        const val TABLE_NAME = "words"
        const val COLUMN_ID = "id"
        const val COLUMN_ENGLISH_WORD = "english_word"
        const val COLUMN_RUSSIAN_TRANSLATION = "russian_translation"
        const val COLUMN_CATEGORY = "category"
        const val COLUMN_EXAMPLE = "example_sentence"
        const val COLUMN_DIFFICULTY = "difficulty"
        const val COLUMN_ADDED_BY_USER = "added_by_user_id"
        const val COLUMN_ADDED_DATE = "added_date"
        const val COLUMN_IS_ACTIVE = "is_active"

        val CATEGORIES = listOf(
            "IT Общие",
            "Программирование",
            "Базы данных",
            "Сети",
            "Безопасность",
            "DevOps",
            "Мобильная разработка",
            "Веб-разработка"
        )
    }
}