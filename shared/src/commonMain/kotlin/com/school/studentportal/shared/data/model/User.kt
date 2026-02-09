package com.school.studentportal.shared.data.model

import kotlinx.serialization.Serializable

@Serializable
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

@Serializable
data class User(
    val id: String = "",
    val email: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val role: UserRole = UserRole.STUDENT,
    val regNumber: String? = null, 
    val course: String? = null,    
    val department: String? = null 
) {
    val fullName: String
        get() = "$firstName $lastName".trim()
}
