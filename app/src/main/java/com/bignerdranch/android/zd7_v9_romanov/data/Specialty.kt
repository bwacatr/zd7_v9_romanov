package com.bignerdranch.android.zd7_v9_romanov.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "specialties")
data class Specialty(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val universityId: Long,
    val name: String
)
