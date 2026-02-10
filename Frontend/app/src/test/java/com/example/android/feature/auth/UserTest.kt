package com.example.android.feature.auth

import org.junit.Test
import org.junit.Assert.*

/**
 * Unit tests for the User data class.
 */
class UserTest {

    @Test
    fun `fullName combines first and last name`() {
        val user = User(firstName = "John", lastName = "Doe")
        assertEquals("John Doe", user.fullName)
    }

    @Test
    fun `fullName handles single name`() {
        val user = User(firstName = "John", lastName = "")
        assertEquals("John", user.fullName)
    }

    @Test
    fun `fullName handles empty names`() {
        val user = User()
        assertEquals("", user.fullName)
    }

    @Test
    fun `default role is STUDENT`() {
        val user = User()
        assertEquals(UserRole.STUDENT, user.role)
    }

    @Test
    fun `user with admin role`() {
        val user = User(role = UserRole.ADMIN)
        assertEquals(UserRole.ADMIN, user.role)
    }
}
