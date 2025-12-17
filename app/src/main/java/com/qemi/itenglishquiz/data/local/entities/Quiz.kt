package com.qemi.itenglishquiz.data.local.entities

import android.database.Cursor

data class Quiz(
    val id: Int = 0,
    val title: String,
    val description: String,
    val category: String,
    val difficulty: String = "MEDIUM",
    val questionsJson: String = "",
    val createdByUserId: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val isActive: Boolean = true,
    val attemptCount: Int = 0,
    val averageScore: Double = 0.0,
    val questionCount: Int = 0
) {
    companion object {
        fun fromCursor(cursor: Cursor): Quiz {
            return Quiz(
                id = cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                title = cursor.getString(cursor.getColumnIndexOrThrow("title")),
                description = cursor.getString(cursor.getColumnIndexOrThrow("description")),
                category = cursor.getString(cursor.getColumnIndexOrThrow("category")),
                difficulty = cursor.getString(cursor.getColumnIndexOrThrow("difficulty")),
                questionsJson = cursor.getString(cursor.getColumnIndexOrThrow("questions_json")),
                createdByUserId = cursor.getInt(cursor.getColumnIndexOrThrow("created_by")),
                createdAt = cursor.getLong(cursor.getColumnIndexOrThrow("created_at")),
                isActive = cursor.getInt(cursor.getColumnIndexOrThrow("is_active")) == 1
            )
        }
    }
}