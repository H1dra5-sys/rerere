package com.example.rickandmorty

import retrofit2.Retrofit
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType

interface RickAndMortyApi {
    @GET("character")
    suspend fun getCharacters(@Query("page") page: Int): CharacterResponse

    @GET("character/{id}")
    suspend fun getCharacter(@Path("id") id: Int): Character

    @GET("episode/{id}")
    suspend fun getEpisode(@Path("id") id: Int): Episode
}

object Network {
    private val json = Json { ignoreUnknownKeys = true }

    private val retrofit = Retrofit.Builder()
        .baseUrl("https://rickandmortyapi.com/api/")
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()

    val api: RickAndMortyApi = retrofit.create(RickAndMortyApi::class.java)
}

class CharacterRepository {
    suspend fun getCharacters(page: Int) = Network.api.getCharacters(page)
    suspend fun getCharacter(id: Int) = Network.api.getCharacter(id)

    suspend fun getEpisodeName(url: String): String {
        return try {
            val id = url.substringAfterLast("/").toIntOrNull() ?: return "Неизвестная серия"
            Network.api.getEpisode(id).name
        } catch (e: Exception) {
            "Серия не загружена"
        }
    }
}