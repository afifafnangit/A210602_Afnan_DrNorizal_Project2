package com.example.a210602_afnan_drnorizal_project2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.a210602_afnan_drnorizal_project2.ui.theme.QuizShakeTheme

// ---------- Routes ----------
// Each screen has one route name. The route is the screen name.
enum class QuizShakeScreen {
    Home,
    Subjects,
    Quiz,
    Result,
    Progress,
    LiveTrivia,
    Leaderboard
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            // Lab 3 theme is kept: colors, typography and shapes come from QuizShakeTheme
            QuizShakeTheme(darkTheme = true) {
                QuizShakeApp()
            }
        }
    }
}

// ---------- Navigation graph ----------
@Composable
fun QuizShakeApp(
    // ONE ViewModel for the whole app, shared by every screen below
    viewModel: QuizViewModel = viewModel(),
    navController: NavHostController = rememberNavController()
) {
    // Turn the ViewModel's StateFlow into Compose state. The UI updates when it changes.
    val session by viewModel.session.collectAsState()

    NavHost(
        navController = navController,
        startDestination = QuizShakeScreen.Home.name
    ) {
        // Screen 1: Home
        composable(route = QuizShakeScreen.Home.name) {
            HomeScreen(
                session = session,
                onNameChange = viewModel::updateName,
                onChooseSubject = { navController.navigate(QuizShakeScreen.Subjects.name) },
                onSubjectClick = { subject ->
                    viewModel.startQuiz(subject)
                    navController.navigate(QuizShakeScreen.Quiz.name)
                },
                onContinue = { navController.navigate(QuizShakeScreen.Quiz.name) },
                onProgressClick = { navController.navigate(QuizShakeScreen.Progress.name) },
                onLiveTriviaClick = { navController.navigate(QuizShakeScreen.LiveTrivia.name) },
                onLeaderboardClick = { navController.navigate(QuizShakeScreen.Leaderboard.name) }
            )
        }

        // Screen 2: Choose a subject
        composable(route = QuizShakeScreen.Subjects.name) {
            SubjectScreen(
                session = session,
                onSubjectClick = { subject ->
                    viewModel.startQuiz(subject)
                    navController.navigate(QuizShakeScreen.Quiz.name)
                },
                onBack = { navController.popBackStack() }
            )
        }

        // Screen 3: Quiz
        composable(route = QuizShakeScreen.Quiz.name) {
            QuizScreen(
                session = session,
                questions = viewModel.questionsFor(session.subject),
                onAnswer = viewModel::selectAnswer,
                onNext = viewModel::nextQuestion,
                onFinish = {
                    viewModel.finishQuiz()
                    navController.navigate(QuizShakeScreen.Result.name)
                },
                onSave = viewModel::saveCurrentQuestion,
                onBack = { navController.popBackStack() }
            )
        }

        // Screen 4: Result
        composable(route = QuizShakeScreen.Result.name) {
            ResultScreen(
                session = session,
                total = viewModel.questionsFor(session.subject).size,
                onTryAgain = {
                    viewModel.startQuiz(session.subject)
                    // Go back to the Quiz screen that is already in the back stack
                    navController.popBackStack(QuizShakeScreen.Quiz.name, inclusive = false)
                },
                onHome = {
                    navController.popBackStack(QuizShakeScreen.Home.name, inclusive = false)
                }
            )
        }

        // Screen 5: Progress (opened from the chart tab)
        composable(route = QuizShakeScreen.Progress.name) {
            ProgressScreen(
                session = session,
                onHomeClick = {
                    navController.popBackStack(QuizShakeScreen.Home.name, inclusive = false)
                },
                onRemoveSaved = viewModel::removeSavedQuestion
            )
        }

        // Screen 6: Live Trivia (questions from the internet)
        composable(route = QuizShakeScreen.LiveTrivia.name) {
            LiveTriviaScreen(
                session = session,
                onLoad = viewModel::loadLiveQuestions,
                onPlay = {
                    viewModel.startQuiz(LIVE_SUBJECT)
                    navController.navigate(QuizShakeScreen.Quiz.name)
                },
                onBack = { navController.popBackStack() }
            )
        }

        // Screen 7: Leaderboard (shared data in the cloud)
        composable(route = QuizShakeScreen.Leaderboard.name) {
            // These two only collect while the Leaderboard screen is open
            val board by viewModel.leaderboard.collectAsState()
            val shareMessage by viewModel.shareMessage.collectAsState()

            LeaderboardScreen(
                session = session,
                board = board,
                shareMessage = shareMessage,
                onShare = viewModel::shareScore,
                onBack = { navController.popBackStack() }
            )
        }
    }
}