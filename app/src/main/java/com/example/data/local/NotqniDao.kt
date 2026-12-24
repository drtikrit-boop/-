package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface NotqniDao {
    // Child Profiles
    @Query("SELECT * FROM child_profiles ORDER BY createdAt ASC")
    fun getAllProfiles(): Flow<List<ChildProfile>>

    @Query("SELECT COUNT(*) FROM child_profiles")
    suspend fun getProfileCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: ChildProfile): Long

    @Update
    suspend fun updateProfile(profile: ChildProfile)

    @Delete
    suspend fun deleteProfile(profile: ChildProfile)

    // Practice Sessions
    @Query("SELECT * FROM practice_sessions WHERE childId = :childId ORDER BY timestamp DESC")
    fun getSessionsForChild(childId: Long): Flow<List<PracticeSession>>

    @Query("SELECT * FROM practice_sessions ORDER BY timestamp DESC")
    fun getAllSessions(): Flow<List<PracticeSession>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: PracticeSession): Long

    @Query("DELETE FROM practice_sessions WHERE id = :id")
    suspend fun deleteSessionById(id: Long)

    // Recordings
    @Query("SELECT * FROM recording_items WHERE childId = :childId ORDER BY createdAt DESC")
    fun getRecordingsForChild(childId: Long): Flow<List<RecordingItem>>

    @Query("SELECT * FROM recording_items WHERE childId = :childId")
    suspend fun getRecordingsListForChild(childId: Long): List<RecordingItem>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecording(item: RecordingItem): Long

    @Delete
    suspend fun deleteRecording(item: RecordingItem)

    // Assessments
    @Query("SELECT * FROM assessment_results WHERE childId = :childId ORDER BY createdAt DESC")
    fun getAssessmentsForChild(childId: Long): Flow<List<AssessmentResult>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAssessment(result: AssessmentResult): Long
}
