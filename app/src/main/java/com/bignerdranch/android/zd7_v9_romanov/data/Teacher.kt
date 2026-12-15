package com.bignerdranch.android.zd7_v9_romanov.data



import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "teachers")
data class Teacher(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val universityId: Long, // <-- ДОБАВЛЕНО: привязка к вузу
    val fullName: String,
    val birthDate: String,
    val specialties: List<String>,
    val workloadHours: Int = 0
) {
    val hasBonus: Boolean get() = workloadHours > 1440
}