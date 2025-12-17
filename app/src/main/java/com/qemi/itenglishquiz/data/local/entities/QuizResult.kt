package com.qemi.itenglishquiz.data.local.entities

data class QuizResult(
    val id: Int = 0,
    val userId: Int,
    val quizId: Int,
    val score: Int,
    val totalQuestions: Int,
    val answersJson: String,
    val completedAt: Long = System.currentTimeMillis()
) {
    fun getPercentage(): Int {
        return if (totalQuestions > 0) {
            (score * 100) / totalQuestions
        } else {
            0
        }
    }
}