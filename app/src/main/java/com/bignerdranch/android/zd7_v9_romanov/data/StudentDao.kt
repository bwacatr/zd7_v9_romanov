package com.bignerdranch.android.zd7_v9_romanov.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert

@Dao
interface StudentDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<Student>)


    @Upsert
    suspend fun Upsert(item: Student)

    @Query("SELECT * FROM students ORDER BY fullName")
    suspend fun getAll(): List<Student>

    @Query("SELECT * FROM students WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): Student?

    @Query("SELECT COUNT(*) FROM students")
    suspend fun count(): Int

    @Query("DELETE FROM students")
    suspend fun clear()
}