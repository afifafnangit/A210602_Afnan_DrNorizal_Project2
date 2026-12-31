package com.example.a210602_afnan_drnorizal_project2

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

// Categories of the Open Trivia Database (the number is the category id used in the request)
private data class TriviaCategory(val name: String, val id: Int)

private val triviaCategories = listOf(
    TriviaCategory("General Knowledge", 9),
    TriviaCategory("Science & Nature", 17),
    TriviaCategory("Computers", 18),
    TriviaCategory("Mathematics", 19),
    TriviaCategory("Geography", 22)
)

// ---------- Screen 6: Live Trivia (data from the internet) ----------
@Composable
fun LiveTriviaScreen(
    session: QuizSession,
    onLoad: (Int) -> Unit,
    onPlay: () -> Unit,
    onBack: () -> Unit
) {
    // UI-only state: which category chip is selected
    var selected by remember { mutableStateOf(triviaCategories[1]) }
    val isLoading = session.liveStatus == LiveStatus.Loading

    ScreenBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            ScreenHeader(title = "Live Trivia", onBack = onBack)

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
            ) {
                Text(
                    text = "Fresh questions from the internet",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(start = 4.dp)
                )
                Text(
                    text = "These questions are loaded live from the Open Trivia Database. They are not stored in the app.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 4.dp, bottom = 16.dp)
                )

                SectionLabel("Choose a category")
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    triviaCategories.forEach { category ->
                        CategoryChip(
                            label = category.name,
                            selected = category == selected,
                            onClick = { selected = category }
                        )
                    }
                }

                Spacer(Modifier.height(20.dp))

                PrimaryButton(
                    text = if (isLoading) "Loading..." else "Load 5 questions",
                    containerColor = if (isLoading) {
                        MaterialTheme.colorScheme.surfaceVariant
                    } else {
                        MaterialTheme.colorScheme.primary
                    },
                    contentColor = if (isLoading) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.onPrimary
                    }
                ) {
                    if (!isLoading) onLoad(selected.id)
                }

                Spacer(Modifier.height(16.dp))

                // What is shown depends on the state of the request
                when (session.liveStatus) {
                    LiveStatus.Error -> {
                        Text(
                            text = session.liveError,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    LiveStatus.Success -> {
                        Text(
                            text = "Loaded ${session.liveQuestions.size} questions ✓",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.secondary
                        )

                        Spacer(Modifier.height(12.dp))

                        CardContainer {
                            Column(modifier = Modifier.padding(20.dp)) {
                                session.liveQuestions.forEachIndexed { index, question ->
                                    Text(
                                        text = "${index + 1}. ${question.text}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (index != session.liveQuestions.lastIndex) {
                                        Spacer(Modifier.height(12.dp))
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(16.dp))

                        PrimaryButton(text = "Play these questions") { onPlay() }
                    }

                    else -> Unit
                }

                Spacer(Modifier.height(24.dp))

                Text(
                    text = "Questions from opentdb.com (CC BY-SA 4.0)",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 4.dp, bottom = 24.dp)
                )
            }
        }
    }
}

@Composable
private fun CategoryChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(50)

    Box(
        modifier = Modifier
            .clip(shape)
            .background(if (selected) colors.primary.copy(alpha = 0.25f) else colors.surfaceVariant)
            .border(
                width = 2.dp,
                color = if (selected) colors.onPrimaryContainer else colors.surfaceVariant,
                shape = shape
            )
            .clickable { onClick() }
            .padding(horizontal = 20.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            color = colors.onSurface
        )
    }
}
