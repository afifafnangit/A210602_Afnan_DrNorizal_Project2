package com.example.a210602_afnan_drnorizal_project2

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

// ---------- Screen 7: Leaderboard (shared data from Cloud Firestore) ----------
@Composable
fun LeaderboardScreen(
    session: QuizSession,
    board: LeaderboardState,
    shareMessage: String?,
    onShare: () -> Unit,
    onBack: () -> Unit
) {
    val myName = session.playerName.trim()

    ScreenBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            ScreenHeader(title = "Leaderboard", onBack = onBack)

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
            ) {
                // ----- Send my score to the cloud -----
                CardContainer {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = "Share your score",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${myName.ifEmpty { "No name yet" }}  •  ${session.totalPoints} points  •  ${session.attempts.size} quizzes",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(Modifier.height(16.dp))

                        PrimaryButton(text = "Share my score") { onShare() }

                        if (shareMessage != null) {
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = shareMessage,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.tertiary
                            )
                        }
                    }
                }

                Spacer(Modifier.height(20.dp))

                // ----- Scores from everyone (read from the cloud) -----
                SectionLabel("Top players")
                CardContainer {
                    Column(modifier = Modifier.padding(20.dp)) {
                        when {
                            board.loading -> {
                                Text(
                                    text = "Loading...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            board.error != null -> {
                                Text(
                                    text = board.error,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }

                            board.entries.isEmpty() -> {
                                Text(
                                    text = "No scores yet. Be the first to share yours!",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            else -> {
                                board.entries.forEachIndexed { index, entry ->
                                    RankRow(
                                        rank = index + 1,
                                        entry = entry,
                                        isMe = entry.name == myName
                                    )
                                    if (index != board.entries.lastIndex) {
                                        Spacer(Modifier.height(8.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun RankRow(rank: Int, entry: LeaderboardEntry, isMe: Boolean) {
    val medal = when (rank) {
        1 -> "🥇"
        2 -> "🥈"
        3 -> "🥉"
        else -> "#$rank"
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.small)
            .background(
                if (isMe) {
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
                } else {
                    MaterialTheme.colorScheme.surface
                }
            )
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = medal,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.width(44.dp)
        )

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = if (isMe) "${entry.name} (you)" else entry.name,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${entry.quizzes} quizzes",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(Modifier.width(8.dp))

        Text(
            text = "${entry.points} pts",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.secondary
        )
    }
}
