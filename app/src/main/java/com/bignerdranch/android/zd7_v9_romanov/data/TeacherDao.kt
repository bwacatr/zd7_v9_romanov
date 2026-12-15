package com.bignerdranch.android.zd7_v9_romanov.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

@Dao
interface TeacherDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(t: Teacher): Long

    @Update
    suspend fun update(t: Teacher)

    @Delete
    suspend fun delete(t: Teacher)


    @Query("SELECT * FROM teachers WHERE universityId = :uniId ORDER BY fullName")
    suspend fun getByUniversity(uniId: Long): List<Teacher>

    @Query("SELECT * FROM teachers ORDER BY fullName")
    suspend fun getAll(): List<Teacher>

    @Query("SELECT * FROM teachers WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): Teacher?

    @Query("SELECT SUM(workloadHours) FROM teachers")
    suspend fun totalHours(): Int?

    @Query("SELECT * FROM teachers WHERE specialties LIKE '%' || :specName || '%'")
    suspend fun getBySpecialty(specName: String): List<Teacher>
}