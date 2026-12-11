package com.bignerdranch.android.zd7_v9_romanov.data

import androidx.room.*

@Dao
interface UniversityDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<UniversityItem>)


    @Upsert
    suspend fun Upsert(item: UniversityItem)

    @Query("SELECT * FROM universities ORDER BY name")
    suspend fun getAll(): List<UniversityItem>

    @Query("SELECT * FROM universities WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): UniversityItem?

    @Query("SELECT COUNT(*) FROM universities")
    suspend fun count(): Int

    @Query("DELETE FROM universities")
    suspend fun clear()
}