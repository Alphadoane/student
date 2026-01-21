package com.example.android.data.model

enum class UserRole {
    STUDENT,
    STAFF,
    ADMIN,
    TECHNICAL_SUPPORT;

    companion object {
        fun fromString(role: String?): UserRole {
            return try {
                if (role.isNullOrBlank()) STUDENT else valueOf(role.uppercase())
            } catch (e: IllegalArgumentException) {
                STUDENT
            }
        }
    }
}
