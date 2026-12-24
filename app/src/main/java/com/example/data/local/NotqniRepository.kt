package com.example.data.local

import kotlinx.coroutines.flow.Flow
import java.io.File

class NotqniRepository(private val dao: NotqniDao) {
    val allProfiles: Flow<List<ChildProfile>> = dao.getAllProfiles()
    val allSessions: Flow<List<PracticeSession>> = dao.getAllSessions()

    fun getSessionsForChild(childId: Long): Flow<List<PracticeSession>> =
        dao.getSessionsForChild(childId)

    fun getRecordingsForChild(childId: Long): Flow<List<RecordingItem>> =
        dao.getRecordingsForChild(childId)

    fun getAssessmentsForChild(childId: Long): Flow<List<AssessmentResult>> =
        dao.getAssessmentsForChild(childId)

    suspend fun getProfileCount(): Int = dao.getProfileCount()

    suspend fun addProfile(profile: ChildProfile): Long = dao.insertProfile(profile)

    suspend fun updateProfile(profile: ChildProfile) = dao.updateProfile(profile)

    suspend fun deleteProfile(profile: ChildProfile) {
        // Delete child's private audio recordings from disk before removing DB rows
        val recordings = dao.getRecordingsListForChild(profile.id)
        recordings.forEach { rec ->
            runCatching { File(rec.filePath).delete() }
        }
        dao.deleteProfile(profile)
    }

    suspend fun recordSession(session: PracticeSession): Long = dao.insertSession(session)

    suspend fun addRecording(item: RecordingItem): Long = dao.insertRecording(item)

    suspend fun deleteRecording(item: RecordingItem) {
        runCatching { File(item.filePath).delete() }
        dao.deleteRecording(item)
    }

    suspend fun saveAssessment(result: AssessmentResult): Long = dao.insertAssessment(result)
}
