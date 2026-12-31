package com.example.a210602_afnan_drnorizal_project2

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ---------- Screen 2: Choose a subject ----------
@Composable
fun SubjectScreen(
    session: QuizSession,
    onSubjectClick: (String) -> Unit,
    onBack: () -> Unit
) {
    ScreenBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            ScreenHeader(title = "Choose a subject", onBack = onBack)

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
            ) {
                // The name was typed on the Home screen and is read here from the shared session
                val displayName = session.playerName.ifBlank { "there" }

                Text(
                    text = "Hi, $displayName!",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(start = 4.dp)
                )
                Text(
                    text = "What do you want to practise today?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 4.dp, bottom = 20.dp)
                )

                // All subjects
                subjects.forEach { subject ->
                    SubjectRow(
                        subject = subject,
                        questionCount = session.questionsFor(subject.name).size,
                        onClick = { onSubjectClick(subject.name) }
                    )
                    Spacer(Modifier.height(12.dp))
                }

                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun SubjectRow(subject: Subject, questionCount: Int, onClick: () -> Unit) {
    CardContainer {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onClick() }
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(MaterialTheme.shapes.medium)
                    .background(subject.color),
                contentAlignment = Alignment.Center
            ) {
                Text(subject.emoji, fontSize = 26.sp)
            }

            Spacer(Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = subject.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "$questionCount questions",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = "›",
                fontSize = 28.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// ---------- Screen 3: Quiz ----------
@Composable
fun QuizScreen(
    session: QuizSession,
    questions: List<Question>,
    onAnswer: (Int) -> Unit,
    onNext: () -> Unit,
    onFinish: () -> Unit,
    onSave: () -> Unit,
    onBack: () -> Unit
) {
    val question = questions.getOrNull(session.currentIndex)
    val answered = session.selectedAnswer != null
    val isLast = session.currentIndex == questions.lastIndex

    // Sensor (Project 2): shaking the phone goes to the next question.
    // It only works after the user has answered, so enabled = answered.
    ShakeEffect(enabled = answered) {
        if (isLast) onFinish() else onNext()
    }

    ScreenBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            ScreenHeader(title = "${session.subject} Quiz", onBack = onBack)

            if (question == null) {
                Text(
                    text = "No questions found for this subject.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(16.dp)
                )
            } else {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp)
                ) {
                    // Progress bar: which question out of how many
                    val progress = (session.currentIndex + 1f) / questions.size
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Box(
                            Modifier
                                .fillMaxWidth(progress)
                                .fillMaxHeight()
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.secondary)
                        )
                    }

                    Spacer(Modifier.height(20.dp))

                    CardContainer {
                        Column(modifier = Modifier.padding(20.dp)) {
                            // Question number on the left, Save button on the right
                            val isSaved = session.savedQuestions.any {
                                it.subject == session.subject && it.question == question.text
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${session.currentIndex + 1} / ${questions.size}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = if (isSaved) "★ Saved" else "☆ Save question",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (isSaved) {
                                        MaterialTheme.colorScheme.tertiary
                                    } else {
                                        MaterialTheme.colorScheme.primary
                                    },
                                    modifier = Modifier
                                        .clickable { onSave() }
                                        .padding(vertical = 4.dp)
                                )
                            }

                            Spacer(Modifier.height(12.dp))

                            Text(
                                text = question.text,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            Spacer(Modifier.height(20.dp))

                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                question.options.forEachIndexed { index, option ->
                                    AnswerOption(
                                        text = option,
                                        answered = answered,
                                        selected = session.selectedAnswer == index,
                                        isCorrect = index == question.correctIndex,
                                        onClick = { onAnswer(index) }
                                    )
                                }
                            }

                            if (answered) {
                                val gotItRight = session.selectedAnswer == question.correctIndex

                                Spacer(Modifier.height(16.dp))

                                Text(
                                    text = if (gotItRight) {
                                        "Correct! +$POINTS_PER_CORRECT pts 🎉"
                                    } else {
                                        "Not quite. The answer is ${question.options[question.correctIndex]}."
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (gotItRight) {
                                        MaterialTheme.colorScheme.secondary
                                    } else {
                                        MaterialTheme.colorScheme.error
                                    }
                                )

                                Spacer(Modifier.height(16.dp))

                                PrimaryButton(
                                    text = if (isLast) "See result" else "Next question"
                                ) {
                                    if (isLast) onFinish() else onNext()
                                }

                                Spacer(Modifier.height(12.dp))

                                Text(
                                    text = "📳 Or shake your phone",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(24.dp))
                }
            }
        }
    }
}

@Composable
private fun AnswerOption(
    text: String,
    answered: Boolean,
    selected: Boolean,
    isCorrect: Boolean,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme

    val borderColor = when {
        answered && isCorrect -> colors.secondary
        answered && selected -> colors.error
        else -> colors.outline
    }
    val backgroundColor = when {
        answered && isCorrect -> colors.secondaryContainer
        answered && selected -> colors.errorContainer
        else -> Color.Transparent
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(backgroundColor)
            .border(1.5.dp, borderColor, MaterialTheme.shapes.medium)
            .clickable { onClick() }
            .padding(horizontal = 20.dp, vertical = 18.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            color = colors.onSurface
        )
    }
}

// ---------- Screen 4: Result ----------
@Composable
fun ResultScreen(
    session: QuizSession,
    total: Int,
    onTryAgain: () -> Unit,
    onHome: () -> Unit
) {
    val accuracy = if (total == 0) 0 else session.score * 100 / total
    val message = when {
        accuracy >= 80 -> "Excellent work"
        accuracy >= 50 -> "Good job"
        else -> "Keep practising"
    }
    val displayName = session.playerName.ifBlank { "friend" }

    ScreenBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            ScreenHeader(title = "Result", onBack = onHome)

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
            ) {
                CardContainer {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("🏆", fontSize = 56.sp)

                        Spacer(Modifier.height(12.dp))

                        Text(
                            text = "$message, $displayName!",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${session.subject} Quiz",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(Modifier.height(20.dp))

                        Text(
                            text = "${session.score} / $total",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "correct answers",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(Modifier.height(20.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            StatItem("$accuracy%", "Accuracy")
                            StatItem("+${session.score * POINTS_PER_CORRECT}", "Points earned")
                            StatItem("${session.totalPoints}", "Total points")
                        }
                    }
                }

                Spacer(Modifier.height(20.dp))

                PrimaryButton(text = "Try again") { onTryAgain() }

                Spacer(Modifier.height(12.dp))

                PrimaryButton(
                    text = "Back to home",
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ) { onHome() }

                Spacer(Modifier.height(24.dp))
            }
        }
    }
}
