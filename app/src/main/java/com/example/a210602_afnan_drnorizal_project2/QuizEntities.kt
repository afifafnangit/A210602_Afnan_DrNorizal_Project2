package com.example.a210602_afnan_drnorizal_project2

import androidx.room.Entity
import androidx.room.PrimaryKey

// ---------- Room Entities (Lab 5) ----------
// Each @Entity class is one table in the database. Each property is one column.
//quiz_attempts (rekod kuiz) dan saved_questions (soalan disimpan)
// Table: quiz_attempts. One row for every finished quiz.
@Entity(tableName = "quiz_attempts")
data class QuizAttempt(
    val subject: String,
    val score: Int,
    val total: Int,
    @PrimaryKey(autoGenerate = true) val id: Int = 0
)

// Table: saved_questions. One row for every question the user saved for review.
@Entity(tableName = "saved_questions")
data class SavedQuestion(
    val subject: String,
    val question: String,
    val answer: String,
    @PrimaryKey(autoGenerate = true) val id: Int = 0
)
