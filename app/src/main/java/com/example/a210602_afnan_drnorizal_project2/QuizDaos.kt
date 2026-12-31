package com.example.a210602_afnan_drnorizal_project2

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

// ---------- DAO interfaces (Lab 5) ----------
// A DAO says HOW to read and write the tables. Room writes the real code for us.
//Arahan baca dan tulis: @Insert, @Query yang pulang Flow, @Delete

@Dao
interface QuizAttemptDao {

    @Insert
    suspend fun insert(attempt: QuizAttempt)

    // Returns a Flow: every time the table changes, a new list is sent automatically
    @Query("SELECT * FROM quiz_attempts ORDER BY id ASC")
    fun getAll(): Flow<List<QuizAttempt>>
}

@Dao
interface SavedQuestionDao {

    @Insert
    suspend fun insert(item: SavedQuestion)

    @Query("SELECT * FROM saved_questions ORDER BY id ASC")
    fun getAll(): Flow<List<SavedQuestion>>

    @Delete
    suspend fun delete(item: SavedQuestion)
}
