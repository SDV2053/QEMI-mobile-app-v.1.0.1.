package com.qemi.itenglishquiz.data.local.entities
data class Result(
    val id: Int = 0,
    val userId: Int,
    val quizId: Int,
    val score: Int,
    val timeSpent: Int,
    val answersJson: String,
    val completedAt: Long = System.currentTimeMillis()
)