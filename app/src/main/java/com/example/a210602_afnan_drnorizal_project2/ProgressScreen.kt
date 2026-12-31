package com.example.a210602_afnan_drnorizal_project2

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.a210602_afnan_drnorizal_project2.ui.theme.QuizShakeTheme

// ---------- Screen 5: Progress ----------
// Everything on this screen is calculated from session.attempts (stored in the ViewModel)
@Composable
fun ProgressScreen(
    session: QuizSession,
    onHomeClick: () -> Unit,
    onRemoveSaved: (Int) -> Unit
) {
    ScreenBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            Text(
                text = "Your progress",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
            ) {
                OverviewCard(session)

                Spacer(Modifier.height(20.dp))

                LevelCard(session)

                Spacer(Modifier.height(20.dp))

                // Items added by the user on the Quiz screen are displayed here
                SectionLabel("Saved for review")
                SavedQuestionsCard(session = session, onRemove = onRemoveSaved)

                Spacer(Modifier.height(20.dp))

                SectionLabel("By subject")
                SubjectBreakdownCard(session)

                Spacer(Modifier.height(20.dp))

                SectionLabel("Recent attempts")
                RecentAttemptsCard(session)

                // Space so the floating bottom bar does not cover the last card
                Spacer(Modifier.height(110.dp))
            }
        }

        FloatingBottomBar(
            selected = NavTab.Progress,
            onHomeClick = onHomeClick,
            onProgressClick = { /* already on Progress */ },
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Composable
private fun ProgressBar(fraction: Float, color: Color) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(10.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Box(
            Modifier
                .fillMaxWidth(fraction.coerceIn(0f, 1f))
                .fillMaxHeight()
                .clip(CircleShape)
                .background(color)
        )
    }
}

// ----- Overview: points, quizzes, questions, correct answers, accuracy, best subject -----
@Composable
private fun OverviewCard(session: QuizSession) {
    // Best subject = the subject with the highest accuracy among the ones already attempted
    val bestSubject = subjects
        .filter { subject -> session.attempts.any { it.subject == subject.name } }
        .maxByOrNull { session.accuracyFor(it.name) }

    CardContainer {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = "Overview",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StatItem("${session.totalPoints}", "Points")
                StatItem("${session.attempts.size}", "Quizzes")
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StatItem("${session.totalAnswered}", "Questions")
                StatItem("${session.totalCorrect}", "Correct")
            }

            Spacer(Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Overall accuracy",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${session.accuracyPercent}%",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            Spacer(Modifier.height(8.dp))

            ProgressBar(
                fraction = session.accuracyPercent / 100f,
                color = MaterialTheme.colorScheme.secondary
            )

            Spacer(Modifier.height(16.dp))

            Text(
                text = if (bestSubject == null) {
                    "Finish a quiz to see your best subject."
                } else {
                    "Best subject: ${bestSubject.emoji} ${bestSubject.name} " +
                            "(${(session.accuracyFor(bestSubject.name) * 100).toInt()}%)"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// ----- Level: every 100 points is one level -----
@Composable
private fun LevelCard(session: QuizSession) {
    val level = session.totalPoints / 100 + 1
    val pointsIntoLevel = session.totalPoints % 100

    CardContainer {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconBadge("🏅")

                Spacer(Modifier.width(14.dp))

                Column {
                    Text(
                        text = "Level $level",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${100 - pointsIntoLevel} points to level ${level + 1}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            ProgressBar(
                fraction = pointsIntoLevel / 100f,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

// ----- One block per subject: attempts, accuracy, correct / answered -----
@Composable
private fun SubjectBreakdownCard(session: QuizSession) {
    CardContainer {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            subjects.forEach { subject ->
                SubjectBreakdownRow(subject = subject, session = session)
            }
        }
    }
}

@Composable
private fun SubjectBreakdownRow(subject: Subject, session: QuizSession) {
    val taken = session.attempts.filter { it.subject == subject.name }
    val answered = taken.sumOf { it.total }
    val correct = taken.sumOf { it.score }
    val fraction = session.accuracyFor(subject.name)

    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${subject.emoji}  ${subject.name}",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = if (taken.isEmpty()) "Not started" else "${(fraction * 100).toInt()}%",
                style = MaterialTheme.typography.labelLarge,
                color = if (taken.isEmpty()) {
                    MaterialTheme.colorScheme.onSurfaceVariant
                } else {
                    MaterialTheme.colorScheme.primary
                }
            )
        }

        Spacer(Modifier.height(8.dp))

        ProgressBar(fraction = fraction, color = MaterialTheme.colorScheme.primary)

        Spacer(Modifier.height(6.dp))

        Text(
            text = if (taken.isEmpty()) {
                "No attempts yet"
            } else {
                "${taken.size} attempt(s)  •  $correct / $answered correct"
            },
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

// ----- The last attempts, newest first -----
@Composable
private fun RecentAttemptsCard(session: QuizSession) {
    CardContainer {
        Column(modifier = Modifier.padding(20.dp)) {
            if (session.attempts.isEmpty()) {
                Text(
                    text = "No attempts yet. Finish a quiz and it will show up here.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                val recent = session.attempts.asReversed().take(8)

                recent.forEachIndexed { index, attempt ->
                    AttemptRow(attempt = attempt, session = session)
                    if (index != recent.lastIndex) {
                        Spacer(Modifier.height(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun AttemptRow(attempt: QuizAttempt, session: QuizSession) {
    val emoji = subjects.firstOrNull { it.name == attempt.subject }?.emoji ?: "📝"
    val percent = if (attempt.total == 0) 0 else attempt.score * 100 / attempt.total

    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(MaterialTheme.shapes.small)
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            Text(emoji, fontSize = 22.sp)
        }

        Spacer(Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "${attempt.subject} Quiz",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "${attempt.score} / ${attempt.total} correct  •  $percent%",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Text(
            text = "+${attempt.score * POINTS_PER_CORRECT} pts",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.secondary
        )
    }
}

// ----- Questions the user saved on the Quiz screen -----
@Composable
private fun SavedQuestionsCard(session: QuizSession, onRemove: (Int) -> Unit) {
    CardContainer {
        Column(modifier = Modifier.padding(20.dp)) {
            if (session.savedQuestions.isEmpty()) {
                Text(
                    text = "No saved questions yet. Tap ☆ Save question while answering a quiz.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                session.savedQuestions.forEachIndexed { index, item ->
                    SavedQuestionRow(item = item, onRemove = { onRemove(index) })
                    if (index != session.savedQuestions.lastIndex) {
                        Spacer(Modifier.height(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun SavedQuestionRow(item: SavedQuestion, onRemove: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.subject,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = item.question,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Answer: ${item.answer}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.secondary
            )
        }

        Text(
            text = "Remove",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.error,
            modifier = Modifier
                .clickable { onRemove() }
                .padding(start = 12.dp, top = 8.dp, bottom = 8.dp)
        )
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 780)
@Composable
fun ProgressScreenPreview() {
    QuizShakeTheme(darkTheme = true) {
        ProgressScreen(
            session = QuizSession(
                playerName = "Aina",
                totalPoints = 140,
                savedQuestions = listOf(
                    SavedQuestion("Science", "Which planet is known as the Red Planet?", "Mars")
                ),
                attempts = listOf(
                    QuizAttempt("Science", 3, 3),
                    QuizAttempt("Math", 2, 3),
                    QuizAttempt("Science", 2, 3)
                )
            ),
            onHomeClick = {},
            onRemoveSaved = {}
        )
    }
}