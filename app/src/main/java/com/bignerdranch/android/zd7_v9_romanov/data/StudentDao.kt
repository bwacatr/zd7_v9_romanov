package com.bignerdranch.android.zd7_v9_romanov.data

import androidx.room.Dao
import androidx.room.Delete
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

    @Query("SELECT * FROM students WHERE universityId = :uniId ORDER BY certificateScore DESC")
    suspend fun getByUniversity(uniId: Long): List<Student>

    @Query("SELECT COUNT(*) FROM students WHERE universityId = :uniId AND budgetSpecialty = :specialtyName")
    suspend fun countBudgetOnSpecialty(uniId: Long, specialtyName: String): Int

    @Query("SELECT * FROM students WHERE specialties LIKE '%' || :q || '%'")
    suspend fun findBySpecialty(q: String): List<Student>

    @Delete
    suspend fun delete(student: Student)
}