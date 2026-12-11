package com.bignerdranch.android.zd7_v9_romanov.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "universities")
data class UniversityItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val region: String,
    val country: String,
    val photoUrl: String?
)
