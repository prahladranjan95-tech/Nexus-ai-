package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface NexusDao {
    // Chat
    @Query("SELECT * FROM chat_messages ORDER BY timestamp ASC")
    fun observeMessages(): Flow<List<ChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ChatMessageEntity): Long

    @Query("DELETE FROM chat_messages")
    suspend fun clearMessages()

    // AI Memories
    @Query("SELECT * FROM ai_memories ORDER BY timestamp DESC")
    fun observeMemories(): Flow<List<AiMemoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMemory(memory: AiMemoryEntity): Long

    @Query("UPDATE ai_memories SET active = :active WHERE id = :id")
    suspend fun toggleMemory(id: Long, active: Boolean)

    @Query("UPDATE ai_memories SET fact = :fact, category = :category, timestamp = :timestamp WHERE id = :id")
    suspend fun updateMemory(id: Long, fact: String, category: String, timestamp: Long = System.currentTimeMillis())

    @Query("DELETE FROM ai_memories WHERE id = :id")
    suspend fun deleteMemory(id: Long)

    @Query("DELETE FROM ai_memories")
    suspend fun clearMemories()

    // Code Projects
    @Query("SELECT * FROM code_projects ORDER BY updatedAt DESC")
    fun observeCodeProjects(): Flow<List<CodeProjectEntity>>

    @Query("SELECT COUNT(*) FROM code_projects")
    suspend fun countCodeProjects(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCodeProject(project: CodeProjectEntity): Long

    @Query("DELETE FROM code_projects WHERE id = :id")
    suspend fun deleteCodeProject(id: Long)

    // Farm Records
    @Query("SELECT * FROM farm_records ORDER BY timestamp DESC")
    fun observeFarmRecords(): Flow<List<FarmRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFarmRecord(record: FarmRecordEntity): Long

    @Query("DELETE FROM farm_records WHERE id = :id")
    suspend fun deleteFarmRecord(id: Long)

    // Form Reminders
    @Query("SELECT * FROM form_reminders ORDER BY completed ASC, timestamp DESC")
    fun observeFormReminders(): Flow<List<FormReminderEntity>>

    @Query("SELECT COUNT(*) FROM form_reminders")
    suspend fun countFormReminders(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFormReminder(reminder: FormReminderEntity): Long

    @Query("UPDATE form_reminders SET completed = :completed WHERE id = :id")
    suspend fun toggleFormReminder(id: Long, completed: Boolean)

    @Query("DELETE FROM form_reminders WHERE id = :id")
    suspend fun deleteFormReminder(id: Long)

    // GaonConnect Local Businesses
    @Query("SELECT * FROM local_businesses ORDER BY timestamp DESC")
    fun observeBusinesses(): Flow<List<LocalBusinessEntity>>

    @Query("SELECT COUNT(*) FROM local_businesses")
    suspend fun countBusinesses(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBusiness(business: LocalBusinessEntity): Long

    @Query("DELETE FROM local_businesses WHERE id = :id")
    suspend fun deleteBusiness(id: Long)

    // Education Quiz Scores
    @Query("SELECT * FROM quiz_scores ORDER BY timestamp DESC LIMIT 20")
    fun observeQuizScores(): Flow<List<QuizScoreEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuizScore(score: QuizScoreEntity): Long

    // Kali Logs
    @Query("SELECT * FROM kali_logs ORDER BY timestamp DESC LIMIT 40")
    fun observeKaliLogs(): Flow<List<KaliCommandLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertKaliLog(log: KaliCommandLogEntity): Long

    @Query("DELETE FROM kali_logs")
    suspend fun clearKaliLogs()
}
