package com.shadowmonarch.launcher.data.profile

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ProfileDao {
    @Query("SELECT * FROM profiles ORDER BY nickname")
    fun observeProfiles(): Flow<List<ProfileEntity>>

    @Insert(onConflict = OnConflictStrategy.ABIGNORE)
    suspend fun insert(profile: ProfileEntity)

    @Update
    suspend fun update(profile: ProfileEntity)

    @Query("UPDATE profiles SET isSelected = CASE WHEN id = :id THEN 1 ELSE 0 END")
    suspend fun select(id: String)

    @Query("SELECT * FROM profiles WHERE isSelected = 1 LIMIT 1")
    suspend fun selectedProfile(): ProfileEntity?

    @Query("DELETE FROM profiles WHERE id = :id")
    suspend fun delete(id: String)
}
