package com.qemi.itenglishquiz.data.local.entities
data class User(
    val id: Int = 0,
    val username: String,
    val email: String,
    val password: String,
    val role: String = "USER",
    val profileImagePath: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val isActive: Boolean = true
) {
    fun isAdmin(): Boolean = role == "ADMIN"

    companion object {
        const val TABLE_NAME = "users"
        const val COLUMN_ID = "id"
        const val COLUMN_USERNAME = "username"
        const val COLUMN_EMAIL = "email"
        const val COLUMN_PASSWORD = "password"
        const val COLUMN_ROLE = "role"
        const val COLUMN_PROFILE_IMAGE = "profile_image_path"
        const val COLUMN_CREATED_AT = "created_at"
        const val COLUMN_IS_ACTIVE = "is_active"
    }
}