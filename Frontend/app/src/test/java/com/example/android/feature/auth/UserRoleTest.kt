package com.example.android.feature.auth

import org.junit.Test
import org.junit.Assert.*

/**
 * Unit tests for UserRole enum.
 */
class UserRoleTest {

    @Test
    fun `fromString parses student`() {
        assertEquals(UserRole.STUDENT, UserRole.fromString("STUDENT"))
        assertEquals(UserRole.STUDENT, UserRole.fromString("student"))
    }

    @Test
    fun `fromString parses admin`() {
        assertEquals(UserRole.ADMIN, UserRole.fromString("ADMIN"))
        assertEquals(UserRole.ADMIN, UserRole.fromString("admin"))
    }

    @Test
    fun `fromString parses staff`() {
        assertEquals(UserRole.STAFF, UserRole.fromString("STAFF"))
        assertEquals(UserRole.STAFF, UserRole.fromString("staff"))
    }

    @Test
    fun `fromString defaults to student for unknown`() {
        assertEquals(UserRole.STUDENT, UserRole.fromString("unknown"))
        assertEquals(UserRole.STUDENT, UserRole.fromString(""))
    }
}
