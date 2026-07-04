package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface GuardianDao {
    // --- Health Profile Queries ---
    @Query("SELECT * FROM health_profiles WHERE id = 1 LIMIT 1")
    fun getHealthProfile(): Flow<HealthProfile?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHealthProfile(profile: HealthProfile)

    // --- Exposure Passport Queries ---
    @Query("SELECT * FROM exposure_records ORDER BY timestamp DESC")
    fun getAllExposureRecords(): Flow<List<ExposureRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExposureRecord(record: ExposureRecord)

    @Query("DELETE FROM exposure_records")
    suspend fun clearExposureHistory()

    // --- Municipal Alerts Queries ---
    @Query("SELECT * FROM municipal_alerts ORDER BY timestamp DESC")
    fun getAllMunicipalAlerts(): Flow<List<MunicipalAlert>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMunicipalAlert(alert: MunicipalAlert)

    @Update
    suspend fun updateMunicipalAlert(alert: MunicipalAlert)

    // --- Chat History Queries ---
    @Query("SELECT * FROM chat_messages ORDER BY timestamp ASC")
    fun getAllChatMessages(): Flow<List<ChatMessage>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChatMessage(message: ChatMessage)

    @Query("DELETE FROM chat_messages")
    suspend fun clearChatHistory()
}
