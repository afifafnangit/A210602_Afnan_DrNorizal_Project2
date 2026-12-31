package com.example.a210602_afnan_drnorizal_project2

import com.google.gson.annotations.SerializedName
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

// ---------- Web API with Retrofit (Project 2) ----------
// API used: Open Trivia Database (free, no API key). Example request:
// https://opentdb.com/api.php?amount=5&category=17&type=multiple&encode=url3986

// ----- The JSON that comes back, written as Kotlin classes (Gson fills them in) -----
data class TriviaResponse(
    @SerializedName("response_code") val responseCode: Int,
    val results: List<TriviaQuestionDto>?
)

data class TriviaQuestionDto(
    val question: String,
    @SerializedName("correct_answer") val correctAnswer: String,
    @SerializedName("incorrect_answers") val incorrectAnswers: List<String>
)

// ----- The Retrofit interface: describes the request -----
interface TriviaApi {

    // @GET sets the path. The base URL is added in TriviaService.
    // suspend: Retrofit runs the request on a background thread for us.
    @GET("api.php")
    suspend fun getQuestions(
        @Query("amount") amount: Int,
        @Query("category") category: Int,
        @Query("type") type: String = "multiple",
        // url3986 makes the API return plain text that we decode, instead of HTML entities
        @Query("encode") encode: String = "url3986"
    ): TriviaResponse
}

// ----- One Retrofit object for the whole app -----
object TriviaService {
    private const val BASE_URL = "https://opentdb.com/"Sc

    val api: TriviaApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            // Converts the JSON text into the Kotlin classes above
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(TriviaApi::class.java)
    }
}
