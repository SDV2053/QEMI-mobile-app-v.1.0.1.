package com.qemi.itenglishquiz.data.local.entities

import org.json.JSONArray

data class QuizQuestion(
    val id: Int = 0,
    val text: String,
    val type: String = "single",
    val optionsJson: String,
    val correctAnswer: String,
    val explanation: String? = null,
    val quizId: Int,
    val order: Int = 0
) {
    fun getOptionsList(): List<String> {
        return try {
            val jsonArray = JSONArray(optionsJson)
            (0 until jsonArray.length()).map { jsonArray.getString(it) }
        } catch (e: Exception) {
            emptyList()
        }
    }
}