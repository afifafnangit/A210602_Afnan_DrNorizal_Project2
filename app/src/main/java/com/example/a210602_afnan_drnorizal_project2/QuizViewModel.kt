package com.example.a210602_afnan_drnorizal_project2

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

// Points given for every correct answer
const val POINTS_PER_CORRECT = 10

// Name of the quiz that uses questions loaded from the internet
const val LIVE_SUBJECT = "Live Trivia"

// Progress of the web API request
enum class LiveStatus { Idle, Loading, Success, Error }

// ---------- Data classes ----------

// One quiz question
data class Question(
    val text: String,
    val options: List<String>,
    val correctIndex: Int
)

// Everything the screens need to know. It is immutable: change it with copy(...)
// attempts and savedQuestions come from the Room database.
// totalPoints is calculated from the attempts, so it also survives app restarts.
data class QuizSession(
    val playerName: String = "",
    // current quiz (temporary, not stored in Room)
    val subject: String = "",
    val currentIndex: Int = 0,
    val selectedAnswer: Int? = null,
    val score: Int = 0,
    // progress (stored in Room)
    val totalPoints: Int = 0,
    val attempts: List<QuizAttempt> = emptyList(),
    val savedQuestions: List<SavedQuestion> = emptyList(),
    // live trivia loaded from the internet (temporary, not stored in Room)
    val liveQuestions: List<Question> = emptyList(),
    val liveStatus: LiveStatus = LiveStatus.Idle,
    val liveError: String = ""
) {
    // The Live Trivia quiz uses the questions from the API. Other subjects use the question bank.
    fun questionsFor(subject: String): List<Question> =
        if (subject == LIVE_SUBJECT) liveQuestions else questionBank[subject].orEmpty()

    val totalCorrect: Int
        get() = attempts.sumOf { it.score }

    val totalAnswered: Int
        get() = attempts.sumOf { it.total }

    val accuracyPercent: Int
        get() = if (totalAnswered == 0) 0 else totalCorrect * 100 / totalAnswered

    // Accuracy of one subject from 0.0 to 1.0
    fun accuracyFor(subject: String): Float {
        val mine = attempts.filter { it.subject == subject }
        val answered = mine.sumOf { it.total }
        return if (answered == 0) 0f else mine.sumOf { it.score }.toFloat() / answered
    }
}

// Built-in question bank: subject name -> list of questions
val questionBank: Map<String, List<Question>> = mapOf(
    "Science" to listOf(
        Question(
            "Which planet is known as the Red Planet?",
            listOf("Mars", "Venus", "Jupiter", "Saturn"),
            0
        ),
        Question(
            "Which gas do plants absorb from the air?",
            listOf("Oxygen", "Carbon dioxide", "Nitrogen", "Helium"),
            1
        ),
        Question(
            "What is H2O commonly known as?",
            listOf("Salt", "Water", "Hydrogen", "Acid"),
            1
        )
    ),
    "Math" to listOf(
        Question("What is 7 x 8?", listOf("54", "56", "58", "64"), 1),
        Question("What is the square root of 81?", listOf("7", "8", "9", "10"), 2),
        Question("What is 15% of 200?", listOf("20", "25", "30", "35"), 2)
    ),
    "Geography" to listOf(
        Question(
            "What is the capital city of Malaysia?",
            listOf("Johor Bahru", "Kuala Lumpur", "Penang", "Ipoh"),
            1
        ),
        Question(
            "Which is the largest ocean on Earth?",
            listOf("Atlantic", "Indian", "Arctic", "Pacific"),
            3
        ),
        Question(
            "Mount Kinabalu is found in which state?",
            listOf("Sabah", "Sarawak", "Pahang", "Kedah"),
            0
        )
    ),
    "English" to listOf(
        Question(
            "Choose the correct word: She ___ to school every day.",
            listOf("go", "goes", "going", "gone"),
            1
        ),
        Question(
            "What is the opposite of \"ancient\"?",
            listOf("Old", "Modern", "Early", "Late"),
            1
        ),
        Question(
            "Which word is a noun?",
            listOf("Quickly", "Beautiful", "Happiness", "Run"),
            2
        )
    )
)

// ---------- ViewModel (Lab 5) ----------
// AndroidViewModel gives us the Application, which Room needs to open the database.
// One instance is shared by all screens, and it survives screen rotation.
class QuizViewModel(application: Application) : AndroidViewModel(application) {

    // Repository: the only way this ViewModel reads and writes the database
    private val repository: QuizRepository = QuizDatabase.getDatabase(application).let { db ->
        QuizRepository(db.attemptDao(), db.savedQuestionDao())
    }

    // Repositories for the internet (Retrofit) and the cloud (Firestore)
    private val triviaRepository = TriviaRepository()
    private val leaderboardRepository = LeaderboardRepository()

    // Temporary state: the quiz that is being played right now (not stored in Room)
    private val _quiz = MutableStateFlow(QuizSession())

    // What the screens observe: the temporary state combined with the data from Room.
    // When Room data changes, the Flow sends a new list and the UI updates by itself.
    val session: StateFlow<QuizSession> = combine(
        _quiz,
        repository.attempts,
        repository.savedQuestions
    ) { quiz, attempts, saved ->
        quiz.copy(
            attempts = attempts,
            savedQuestions = saved,
            totalPoints = attempts.sumOf { it.score } * POINTS_PER_CORRECT
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = QuizSession()
    )

    fun questionsFor(subject: String): List<Question> =
        _quiz.value.questionsFor(subject)

    // ----- user -----
    fun updateName(name: String) {
        _quiz.update { current -> current.copy(playerName = name) }
    }

    // ----- playing a quiz (temporary state) -----
    // Start (or restart) a quiz: reset index, answer and score
    fun startQuiz(subject: String) {
        _quiz.update { current ->
            current.copy(
                subject = subject,
                currentIndex = 0,
                selectedAnswer = null,
                score = 0
            )
        }
    }

    fun selectAnswer(index: Int) {
        _quiz.update { current ->
            // Ignore taps after the user already answered
            if (current.selectedAnswer != null) return@update current

            val question = current.questionsFor(current.subject).getOrNull(current.currentIndex)
                ?: return@update current

            current.copy(
                selectedAnswer = index,
                score = if (index == question.correctIndex) current.score + 1 else current.score
            )
        }
    }

    fun nextQuestion() {
        _quiz.update { current ->
            current.copy(
                currentIndex = current.currentIndex + 1,
                selectedAnswer = null
            )
        }
    }

    // ----- saving to Room -----
    // Called when the last question is answered: INSERT one row into quiz_attempts
    fun finishQuiz() {
        val current = _quiz.value
        val total = current.questionsFor(current.subject).size

        // Room calls are suspend functions, so they run inside a coroutine
        viewModelScope.launch {
            repository.addAttempt(
                QuizAttempt(
                    subject = current.subject,
                    score = current.score,
                    total = total
                )
            )
        }
    }

    // Add the question that is on screen now: INSERT one row into saved_questions
    fun saveCurrentQuestion() {
        val current = _quiz.value
        val question = current.questionsFor(current.subject).getOrNull(current.currentIndex)
            ?: return

        // Do not save the same question twice
        val alreadySaved = session.value.savedQuestions.any {
            it.subject == current.subject && it.question == question.text
        }
        if (alreadySaved) return

        viewModelScope.launch {
            repository.saveQuestion(
                SavedQuestion(
                    subject = current.subject,
                    question = question.text,
                    answer = question.options[question.correctIndex]
                )
            )
        }
    }

    // DELETE one row from saved_questions
    fun removeSavedQuestion(index: Int) {
        val item = session.value.savedQuestions.getOrNull(index) ?: return

        viewModelScope.launch {
            repository.deleteSavedQuestion(item)
        }
    }

    // ----- Web API (Retrofit) -----
    // Load questions from the Open Trivia Database and keep them in the temporary state
    fun loadLiveQuestions(categoryId: Int) {
        if (_quiz.value.liveStatus == LiveStatus.Loading) return

        _quiz.update { current -> current.copy(liveStatus = LiveStatus.Loading, liveError = "") }

        viewModelScope.launch {
            try {
                val questions = triviaRepository.fetchQuestions(amount = 5, category = categoryId)
                _quiz.update { current ->
                    current.copy(liveQuestions = questions, liveStatus = LiveStatus.Success)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: HttpException) {
                // HTTP 429 = the API only allows one request every 5 seconds
                val message = if (e.code() == 429) {
                    "Too many requests. Please wait 5 seconds and try again."
                } else {
                    "Server error (${e.code()}). Please try again."
                }
                _quiz.update { current ->
                    current.copy(liveStatus = LiveStatus.Error, liveError = message)
                }
            } catch (e: IOException) {
                _quiz.update { current ->
                    current.copy(liveStatus = LiveStatus.Error, liveError = "No internet connection.")
                }
            } catch (e: Exception) {
                _quiz.update { current ->
                    current.copy(
                        liveStatus = LiveStatus.Error,
                        liveError = e.message ?: "Something went wrong."
                    )
                }
            }
        }
    }

    // ----- Cloud Firestore (community leaderboard) -----
    // Only listens to Firestore while the Leaderboard screen is open
    val leaderboard: StateFlow<LeaderboardState> = leaderboardRepository.observe()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = LeaderboardState()
        )

    // Message shown under the Share button
    private val _shareMessage = MutableStateFlow<String?>(null)
    val shareMessage: StateFlow<String?> = _shareMessage.asStateFlow()

    // WRITE to the cloud: send this player's total points to Firestore
    fun shareScore() {
        val current = session.value
        val name = current.playerName.trim()

        if (name.isEmpty()) {
            _shareMessage.value = "Please enter your name on the Home screen first."
            return
        }

        _shareMessage.value = "Sending..."

        leaderboardRepository.submitScore(
            LeaderboardEntry(
                name = name,
                points = current.totalPoints,
                quizzes = current.attempts.size
            )
        ) { success ->
            _shareMessage.value = if (success) {
                "Score shared with the community!"
            } else {
                "Could not share. Check your internet connection and the Firestore rules."
            }
        }
    }
}