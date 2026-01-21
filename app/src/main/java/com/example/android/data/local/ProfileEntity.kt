package com.example.android.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "profile")
data class ProfileEntity(
    @PrimaryKey val id: Long,
    val admissionNo: String,
    val fullName: String,
    val email: String,
    val role: String = "STUDENT"
)



