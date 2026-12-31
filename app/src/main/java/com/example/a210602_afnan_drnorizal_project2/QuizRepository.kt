package com.example.a210602_afnan_drnorizal_project2

import kotlinx.coroutines.flow.Flow

// ---------- Repository (Lab 5) ----------
// The ViewModel talks to the Repository, and the Repository talks to the DAOs.
// The ViewModel never touches the database directly.
//Penghubung antara ViewModel dan DAO
class QuizRepository(
    private val attemptDao: QuizAttemptDao,
    private val savedQuestionDao: SavedQuestionDao
) {
    // Streams of data from the database
    val attempts: Flow<List<QuizAttempt>> = attemptDao.getAll()
    val savedQuestions: Flow<List<SavedQuestion>> = savedQuestionDao.getAll()

    suspend fun addAttempt(attempt: QuizAttempt) = attemptDao.insert(attempt)

    suspend fun saveQuestion(item: SavedQuestion) = savedQuestionDao.insert(item)

    suspend fun deleteSavedQuestion(item: SavedQuestion) = savedQuestionDao.delete(item)
}
