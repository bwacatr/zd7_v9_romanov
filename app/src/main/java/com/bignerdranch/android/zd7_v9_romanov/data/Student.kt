package com.bignerdranch.android.zd7_v9_romanov.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.security.Timestamp

@Entity(tableName = "students")
data class Student(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fullName: String,
    val birthDate: String,
    val certificateScore: Double,
    val specialties : List<String>,
    val isBudget : Boolean = false
)
