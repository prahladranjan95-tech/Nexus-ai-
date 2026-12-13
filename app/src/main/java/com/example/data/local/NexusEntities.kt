package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val role: String, // "user" or "assistant"
    val content: String,
    val mode: String = "chat", // "chat", "translate", "vision", "document"
    val attachmentLabel: String = "",
    val isPlaceholder: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "ai_memories")
data class AiMemoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fact: String,
    val category: String = "Personal",
    val active: Boolean = true,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "code_projects")
data class CodeProjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val language: String, // "Python", "HTML", "CSS", "JavaScript"
    val code: String,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "farm_records")
data class FarmRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val recordType: String, // "EXPENSE" or "INCOME"
    val crop: String,
    val amountInr: Double,
    val notes: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "form_reminders")
data class FormReminderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val category: String, // "Job", "Scholarship", "Document"
    val deadline: String,
    val completed: Boolean = false,
    val notes: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "local_businesses")
data class LocalBusinessEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val category: String,
    val ownerName: String,
    val phone: String,
    val village: String,
    val rateInfo: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "quiz_scores")
data class QuizScoreEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val boardClass: String,
    val subject: String,
    val score: Int,
    val total: Int,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "kali_logs")
data class KaliCommandLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val command: String,
    val output: String,
    val exitCode: Int,
    val host: String,
    val timestamp: Long = System.currentTimeMillis()
)
