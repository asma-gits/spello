package com.example.spellowordgame.data.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import retrofit2.converter.scalars.ScalarsConverterFactory
import retrofit2.http.Path
import retrofit2.http.Header

object ApiService {
    private const val RANDOM_WORD_BASE_URL = "https://random-word-api.herokuapp.com/"
    private const val DATAMUSE_BASE_URL = "https://api.datamuse.com/"
    private const val DREAMLO_BASE_URL = "https://www.dreamlo.com/"
    private const val NINJAS_BASE_URL = "https://api.api-ninjas.com/v1/"

    private val randomWordRetrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(RANDOM_WORD_BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val randomWordApi: RandomWordApi by lazy {
        randomWordRetrofit.create(RandomWordApi::class.java)
    }

    private val datamuseRetrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(DATAMUSE_BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val datamuseApi: DatamuseApi by lazy {
        datamuseRetrofit.create(DatamuseApi::class.java)
    }

    private val dreamloRetrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(DREAMLO_BASE_URL)
            .addConverterFactory(ScalarsConverterFactory.create())
            .build()
    }

    val dreamloApi: DreamloApi by lazy {
        dreamloRetrofit.create(DreamloApi::class.java)
    }

    private val ninjasRetrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(NINJAS_BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val ninjasApi: NinjasApi by lazy {
        ninjasRetrofit.create(NinjasApi::class.java)
    }
}

interface RandomWordApi {
    // Returns a list with a single random word by default
    @GET("word")
    suspend fun getRandomWord(): List<String>
}

interface DatamuseApi {
    // Rhyme words for hint: https://api.datamuse.com/words?rel_rhy=WORD
    @GET("words")
    suspend fun getRhymes(@Query("rel_rhy") word: String): List<DatamuseWord>
}

data class DatamuseWord(
    val word: String
)

interface DreamloApi {
    // Add score: /public/{privateKey}/add/{name}/{score}/{seconds}
    @GET("public/{privateKey}/add/{name}/{score}/{seconds}")
    suspend fun addScore(
        @Path("privateKey") privateKey: String,
        @Path("name") name: String,
        @Path("score") score: Int,
        @Path("seconds") seconds: Int
    ): String

    // Get leaderboard (plain text): /lb/{publicKey}/pipe
    @GET("lb/{publicKey}/pipe")
    suspend fun getLeaderboard(@Path("publicKey") publicKey: String): String
}

interface NinjasApi {
    // Rhyme endpoint: /rhyme?word=...
    @GET("rhyme")
    suspend fun getRhymes(
        @Query("word") word: String,
        @Header("X-Api-Key") apiKey: String
    ): List<String>

    // Thesaurus endpoint: /thesaurus?word=...
    @GET("thesaurus")
    suspend fun getThesaurus(
        @Query("word") word: String,
        @Header("X-Api-Key") apiKey: String
    ): NinjasThesaurus
}

data class NinjasThesaurus(
    val synonyms: List<String>? = null,
    val antonyms: List<String>? = null
)
