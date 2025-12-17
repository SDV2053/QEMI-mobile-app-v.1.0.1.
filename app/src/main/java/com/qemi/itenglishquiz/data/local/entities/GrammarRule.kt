package com.qemi.itenglishquiz.data.local.entities
data class GrammarRule(
    val id: Int = 0,
    val title: String,
    val description: String,
    val examples: String,
    val category: String,
    val difficulty: String = "MEDIUM",
    val addedDate: Long = System.currentTimeMillis()
)