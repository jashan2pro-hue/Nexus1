package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.local.UserProfileEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserProfileDao {
    @Query("SELECT * FROM user_profiles WHERE isCurrent = 1 LIMIT 1")
    fun getCurrentUserProfile(): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profiles ORDER BY role DESC, handle ASC")
    fun getAllUserProfiles(): Flow<List<UserProfileEntity>>

    @Query("SELECT * FROM user_profiles WHERE handle = :handle LIMIT 1")
    suspend fun getProfileByHandle(handle: String): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfiles(profiles: List<UserProfileEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: UserProfileEntity)

    @Update
    suspend fun updateProfile(profile: UserProfileEntity)

    @Query("UPDATE user_profiles SET isCurrent = 0")
    suspend fun clearCurrentFlags()

    @Query("UPDATE user_profiles SET isCurrent = 1 WHERE handle = :handle")
    suspend fun setCurrentProfile(handle: String)

    @Query("UPDATE user_profiles SET isFriend = :isFriend WHERE handle = :handle")
    suspend fun toggleFriendStatus(handle: String, isFriend: Boolean)
}
