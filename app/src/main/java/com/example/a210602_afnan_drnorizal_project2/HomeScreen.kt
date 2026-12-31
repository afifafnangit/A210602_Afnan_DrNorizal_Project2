package com.example.a210602_afnan_drnorizal_project2

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.a210602_afnan_drnorizal_project2.ui.theme.QuizShakeTheme

// TODO: replace with your real matric number (must be visible in the app for the VSR video)
private const val MATRIC_NO = "A210602"

// ---------- Screen 1: Home ----------
// This screen has no ViewModel inside. It only receives data (session)
// and reports events upwards (onNameChange, onChooseSubject, ...). This is state hoisting.
@Composable
fun HomeScreen(
    session: QuizSession,
    onNameChange: (String) -> Unit,
    onChooseSubject: () -> Unit,
    onSubjectClick: (String) -> Unit,
    onContinue: () -> Unit,
    onProgressClick: () -> Unit,
    onLiveTriviaClick: () -> Unit,
    onLeaderboardClick: () -> Unit
) {
    ScreenBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            TopBar(
                initial = session.playerName.firstOrNull()?.uppercase() ?: "M",
                points = session.totalPoints
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
            ) {
                SectionLabel("Get started")
                WelcomeCard(
                    name = session.playerName,
                    onNameChange = onNameChange,
                    onChooseSubject = onChooseSubject
                )

                // Only shown after the user has started a quiz (data shared via the ViewModel)
                if (session.subject.isNotEmpty()) {
                    Spacer(Modifier.height(28.dp))
                    SectionHeading("Jump back in")
                    JumpBackInCard(session = session, onContinue = onContinue)
                }

                Spacer(Modifier.height(28.dp))

                SectionLabel("New: Shake mode")
                ShakeModeCard(onStart = onChooseSubject)

                Spacer(Modifier.height(28.dp))

                SectionLabel("More ways to learn")
                ExploreRow(
                    onLiveTriviaClick = onLiveTriviaClick,
                    onLeaderboardClick = onLeaderboardClick
                )

                Spacer(Modifier.height(28.dp))

                SectionLabel("Study exactly what you need")
                SubjectCard(session = session, onSubjectClick = onSubjectClick)

                Spacer(Modifier.height(28.dp))

                SectionLabel("Your progress")
                ProgressCard(session = session, onSeeDetails = onProgressClick)

                // Extra space so the floating bottom bar does not cover the last card
                Spacer(Modifier.height(110.dp))
            }
        }

        FloatingBottomBar(
            selected = NavTab.Home,
            onHomeClick = { /* already on Home */ },
            onProgressClick = onProgressClick,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

// ---------- Top bar: search | points | avatar ----------
@Composable
fun TopBar(initial: String, points: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                .clickable { /* TODO: open search */ },
            contentAlignment = Alignment.Center
        ) {
            Text("🔍", fontSize = 18.sp)
        }

        // Points pill (tertiary = yellow). The number comes from the ViewModel.
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(MaterialTheme.colorScheme.tertiary)
                .padding(horizontal = 24.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "⭐ $points pts",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onTertiary
            )
        }

        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = initial,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onPrimary
            )
        }
    }
}

// ---------- Welcome card: name is stored in the ViewModel ----------
@Composable
fun WelcomeCard(
    name: String,
    onNameChange: (String) -> Unit,
    onChooseSubject: () -> Unit
) {
    CardContainer {
        Column(modifier = Modifier.padding(20.dp)) {
            IconBadge("👋")

            Spacer(Modifier.height(14.dp))

            Text(
                text = if (name.isEmpty()) "Welcome to QuizShake!" else "Welcome back, $name!",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Enter your name to personalise your quiz",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(16.dp))

            // value comes from the ViewModel, so the text survives screen rotation
            OutlinedTextField(
                value = name,
                onValueChange = onNameChange,
                label = { Text("Your name") },
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(12.dp))

            if (name.isNotBlank()) {
                PrimaryButton(text = "Choose a subject") { onChooseSubject() }
                Spacer(Modifier.height(12.dp))
            }

            Text(
                text = "Matric No: $MATRIC_NO",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// ---------- Jump back in: reads the quiz progress from the shared session ----------
@Composable
fun JumpBackInCard(session: QuizSession, onContinue: () -> Unit) {
    val total = session.questionsFor(session.subject).size.coerceAtLeast(1)
    val answered = session.currentIndex + if (session.selectedAnswer != null) 1 else 0
    val progress = (answered.toFloat() / total).coerceIn(0f, 1f)

    CardContainer {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${session.subject} Quiz",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "⋮",
                    fontSize = 22.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(Modifier.height(24.dp))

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

            Spacer(Modifier.height(8.dp))

            Text(
                text = "${(progress * 100).toInt()}% of questions completed",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(Modifier.height(16.dp))

            PrimaryButton(text = "Continue") { onContinue() }
        }
    }
}

// ---------- Shake mode card ----------
@Composable
fun ShakeModeCard(onStart: () -> Unit) {
    CardContainer {
        Column(modifier = Modifier.padding(20.dp)) {
            IconBadge("📳")

            Spacer(Modifier.height(14.dp))

            Text(
                text = "Shake your phone to get the next question",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(Modifier.height(16.dp))

            QuizPreview()

            Spacer(Modifier.height(16.dp))

            PrimaryButton(text = "Start shake quiz") { onStart() }
        }
    }
}

@Composable
fun QuizPreview() {
    val colors = MaterialTheme.colorScheme

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(150.dp)
            .clip(MaterialTheme.shapes.medium)
            .background(Brush.horizontalGradient(listOf(colors.primary, colors.secondary))),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.82f)
                .clip(MaterialTheme.shapes.medium)
                .background(colors.surface)
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(MaterialTheme.shapes.extraSmall)
                        .background(colors.tertiary),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Q1",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.onTertiary
                    )
                }

                Spacer(Modifier.width(12.dp))

                Column {
                    Box(
                        Modifier
                            .width(110.dp)
                            .height(8.dp)
                            .clip(CircleShape)
                            .background(colors.onSurfaceVariant.copy(alpha = 0.6f))
                    )
                    Spacer(Modifier.height(6.dp))
                    Box(
                        Modifier
                            .width(70.dp)
                            .height(8.dp)
                            .clip(CircleShape)
                            .background(colors.onSurfaceVariant.copy(alpha = 0.35f))
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(colors.surfaceVariant)
            ) {
                Box(
                    Modifier
                        .fillMaxWidth(0.6f)
                        .fillMaxHeight()
                        .background(colors.primary)
                )
            }

            Spacer(Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(colors.primary)
                    .align(Alignment.CenterHorizontally),
                contentAlignment = Alignment.Center
            ) {
                Text("📳", fontSize = 16.sp)
            }
        }
    }
}

// ---------- Choose a subject (quick start from Home) ----------
// Shows the built-in subjects
@Composable
fun SubjectCard(session: QuizSession, onSubjectClick: (String) -> Unit) {
    CardContainer {
        Column(modifier = Modifier.padding(vertical = 20.dp)) {
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                IconBadge("📚")

                Spacer(Modifier.height(14.dp))

                Text(
                    text = "Choose a subject",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Tap a subject to start right away",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                subjects.forEach { subject ->
                    SubjectTile(
                        subject = subject,
                        questionCount = session.questionsFor(subject.name).size,
                        onClick = { onSubjectClick(subject.name) }
                    )
                }
            }
        }
    }
}

@Composable
private fun SubjectTile(subject: Subject, questionCount: Int, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .width(120.dp)
            .clip(MaterialTheme.shapes.medium)
            .background(subject.color)
            .clickable { onClick() }
            .padding(14.dp)
    ) {
        Text(subject.emoji, fontSize = 28.sp)

        Spacer(Modifier.height(18.dp))

        Text(
            text = subject.name,
            style = MaterialTheme.typography.titleMedium,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = "$questionCount questions",
            style = MaterialTheme.typography.labelMedium,
            color = Color.White.copy(alpha = 0.9f)
        )
    }
}

// ---------- Progress summary (expandable, Lab 3 animation) ----------
// The numbers are real: they come from the quiz attempts stored in the ViewModel
@Composable
fun ProgressCard(session: QuizSession, onSeeDetails: () -> Unit) {
    var expanded by remember { mutableStateOf(false) }

    CardContainer {
        Column(
            modifier = Modifier
                .animateContentSize()
                .clickable { expanded = !expanded }
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Quiz summary",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = if (expanded) "Hide ▲" else "Details ▼",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Text(
                text = "${session.totalAnswered} questions answered",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Box(
                    Modifier
                        .fillMaxWidth(session.accuracyPercent / 100f)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.secondary)
                )
            }

            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StatItem("${session.totalPoints}", "Points")
                StatItem("${session.accuracyPercent}%", "Accuracy")
                StatItem("${session.attempts.size}", "Quizzes")
            }

            if (expanded) {
                Spacer(Modifier.height(16.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(MaterialTheme.colorScheme.outlineVariant)
                )

                Spacer(Modifier.height(16.dp))

                Text(
                    text = "Accuracy by subject",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(Modifier.height(12.dp))

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    subjects.forEach { subject ->
                        val fraction = session.accuracyFor(subject.name)
                        SubjectProgressRow(
                            name = subject.name,
                            fraction = fraction,
                            valueText = "${(fraction * 100).toInt()}%"
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                PrimaryButton(text = "See full progress") { onSeeDetails() }
            } else {
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "Tap to see details",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun SubjectProgressRow(name: String, fraction: Float, valueText: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = name,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.width(88.dp)
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .height(8.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Box(
                Modifier
                    .fillMaxWidth(fraction)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary)
            )
        }

        Spacer(Modifier.width(10.dp))

        Text(
            text = valueText,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun StatItem(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

// ---------- Two shortcuts to the new screens (API and cloud) ----------
@Composable
fun ExploreRow(onLiveTriviaClick: () -> Unit, onLeaderboardClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ExploreCard(
            emoji = "🌐",
            title = "Live Trivia",
            subtitle = "Questions from the internet",
            onClick = onLiveTriviaClick,
            modifier = Modifier.weight(1f)
        )
        ExploreCard(
            emoji = "🏆",
            title = "Leaderboard",
            subtitle = "Scores from the community",
            onClick = onLeaderboardClick,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun ExploreCard(
    emoji: String,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(MaterialTheme.shapes.large)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.large)
            .clickable { onClick() }
            .padding(16.dp)
    ) {
        IconBadge(emoji)

        Spacer(Modifier.height(12.dp))

        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 780)
@Composable
fun HomeScreenPreview() {
    QuizShakeTheme(darkTheme = true) {
        HomeScreen(
            session = QuizSession(
                playerName = "Aina",
                subject = "Science",
                currentIndex = 1,
                totalPoints = 40,
                attempts = listOf(QuizAttempt("Science", 3, 3), QuizAttempt("Math", 1, 3))
            ),
            onNameChange = {},
            onChooseSubject = {},
            onSubjectClick = {},
            onContinue = {},
            onProgressClick = {},
            onLiveTriviaClick = {},
            onLeaderboardClick = {}
        )
    }
}