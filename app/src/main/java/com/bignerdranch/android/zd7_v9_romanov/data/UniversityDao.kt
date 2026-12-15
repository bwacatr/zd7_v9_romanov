package com.bignerdranch.android.zd7_v9_romanov.data

import androidx.room.*


    @Dao
    interface UniversityDao {


        @Insert(onConflict = OnConflictStrategy.IGNORE)
        suspend fun insertAll(items: List<UniversityItem>)


        @Insert(onConflict = OnConflictStrategy.IGNORE)
        suspend fun insert(item: UniversityItem): Long


        @Update
        suspend fun update(item: UniversityItem)


        @Upsert
        suspend fun upsert(item: UniversityItem)

        @Query("SELECT * FROM universities ORDER BY name")
        suspend fun getAll(): List<UniversityItem>

        @Query("SELECT * FROM universities WHERE id = :id LIMIT 1")
        suspend fun getById(id: Long): UniversityItem?


        @Query("SELECT COUNT(*) FROM universities")
        suspend fun count(): Int

        @Query("DELETE FROM universities")
        suspend fun clear()

        @Query("DELETE FROM universities WHERE id = :id")
        suspend fun deleteById(id: Long)

        @Query("SELECT * FROM universities WHERE name = :name AND country = :country LIMIT 1")
        suspend fun findByNameAndCountry(name: String, country: String): UniversityItem?
    }
