package com.example.a210602_afnan_drnorizal_project2

import java.net.URLDecoder

// ---------- Repository for the web API (Project 2) ----------
// Calls the API and turns the result into the Question class the rest of the app already uses.
class TriviaRepository(private val api: TriviaApi = TriviaService.api) {

    suspend fun fetchQuestions(amount: Int, category: Int): List<Question> {
        val response = api.getQuestions(amount = amount, category = category)
        val results = response.results.orEmpty()

        // response_code 0 means success. Any other number means the API had a problem.
        if (response.responseCode != 0 || results.isEmpty()) {
            throw IllegalStateException("The API returned no questions (code ${response.responseCode}).")
        }

        return results.map { dto ->
            val correct = decode(dto.correctAnswer)
            // Mix the correct answer in with the wrong ones, then remember where it ended up
            val options = (dto.incorrectAnswers.map { decode(it) } + correct).shuffled()

            Question(
                text = decode(dto.question),
                options = options,
                correctIndex = options.indexOf(correct)
            )
        }
    }

    // The API sends text like "What%20is%20H2O%3F". This turns it back into normal text.
    private fun decode(text: String): String = URLDecoder.decode(text, "UTF-8")
}
