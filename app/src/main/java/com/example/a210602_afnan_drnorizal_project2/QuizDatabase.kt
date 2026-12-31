package com.example.a210602_afnan_drnorizal_project2

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

// ---------- Room Database (Lab 5) ----------
// Lists the tables (entities) and gives access to the DAOs.
//Menyenaraikan jadual, dan ada getDatabase() yang jadikan database singleton
// If you change an entity later, raise the version number (or uninstall the app).
@Database(
    entities = [QuizAttempt::class, SavedQuestion::class],
    version = 1,
    exportSchema = false
)
abstract class QuizDatabase : RoomDatabase() {

    abstract fun attemptDao(): QuizAttemptDao
    abstract fun savedQuestionDao(): SavedQuestionDao

    companion object {
        // @Volatile makes every thread see the latest value of Instance
        @Volatile
        private var Instance: QuizDatabase? = null

        // Singleton: the whole app shares ONE database object
        fun getDatabase(context: Context): QuizDatabase {
            return Instance ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    QuizDatabase::class.java,
                    "quiz_database"
                )
                    .build()
                    .also { Instance = it }
            }
        }
    }
}
