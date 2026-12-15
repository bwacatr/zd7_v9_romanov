package com.bignerdranch.android.zd7_v9_romanov.data

import androidx.room.*


@Dao
interface SpecialtyDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun insertAll(items: List<Specialty>)
    @Query("SELECT * FROM specialties WHERE universityId = :uniId ORDER BY name")
    suspend fun getByUniversity(uniId: Long): List<Specialty>
    @Query("DELETE FROM specialties WHERE universityId = :uniId")
    suspend fun clearForUniversity(uniId: Long)
}