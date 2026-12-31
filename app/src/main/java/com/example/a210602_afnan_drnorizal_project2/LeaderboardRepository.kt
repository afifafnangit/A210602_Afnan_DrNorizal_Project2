package com.example.a210602_afnan_drnorizal_project2

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

// ---------- Cloud Firestore (Project 2) ----------

// One row of the community leaderboard
data class LeaderboardEntry(
    val name: String,
    val points: Int,
    val quizzes: Int
)

// What the Leaderboard screen needs to draw itself
data class LeaderboardState(
    val loading: Boolean = true,
    val entries: List<LeaderboardEntry> = emptyList(),
    val error: String? = null
)

class LeaderboardRepository {

    // "by lazy": Firestore is only touched the first time it is needed
    private val collection by lazy {
        FirebaseFirestore.getInstance().collection("leaderboard")
    }

    // READ: a live stream of the top 20 players.
    // The snapshot listener runs again every time the data in the cloud changes.
    fun observe(): Flow<LeaderboardState> = callbackFlow {
        val registration = collection
            .orderBy("points", Query.Direction.DESCENDING)
            .limit(20)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(
                        LeaderboardState(
                            loading = false,
                            error = error.message ?: "Could not load the leaderboard."
                        )
                    )
                    return@addSnapshotListener
                }

                val entries = snapshot?.documents.orEmpty().mapNotNull { doc ->
                    val name = doc.getString("name") ?: return@mapNotNull null
                    LeaderboardEntry(
                        name = name,
                        points = (doc.getLong("points") ?: 0L).toInt(),
                        quizzes = (doc.getLong("quizzes") ?: 0L).toInt()
                    )
                }
                trySend(LeaderboardState(loading = false, entries = entries))
            }

        // Stop listening when nobody is collecting the flow any more
        awaitClose { registration.remove() }
    }

    // WRITE: save (or update) one player in the cloud
    fun submitScore(entry: LeaderboardEntry, onResult: (Boolean) -> Unit) {
        val data = hashMapOf(
            "name" to entry.name,
            "points" to entry.points,
            "quizzes" to entry.quizzes,
            "updatedAt" to System.currentTimeMillis()
        )

        // The document id is the player's name, so sharing again updates the same row
        collection.document(entry.name.replace("/", "_"))
            .set(data)
            .addOnSuccessListener { onResult(true) }
            .addOnFailureListener { onResult(false) }
    }
}
