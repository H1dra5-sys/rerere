package com.example.rickandmorty

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class ListViewModel : ViewModel() {
    private val repo = CharacterRepository()

    var characters by mutableStateOf<List<Character>>(emptyList())
        private set
    var isLoading by mutableStateOf(false)
        private set
    var errorText by mutableStateOf<String?>(null) // ТЕПЕРЬ ЗДЕСЬ ТЕКСТ ОШИБКИ
        private set

    private var page = 1
    private var totalPages = 1

    init { loadNextPage() }

    fun loadNextPage() {
        if (isLoading || page > totalPages) return
        isLoading = true
        errorText = null // Сбрасываем старую ошибку

        viewModelScope.launch {
            try {
                val response = repo.getCharacters(page)
                characters = characters + response.results
                totalPages = response.info.pages
                page++
            } catch (e: Exception) {
                e.printStackTrace() // Выведет ошибку в Logcat
                errorText = e.message ?: e.toString() // Выведет ошибку на экран!
            } finally {
                isLoading = false
            }
        }
    }
}

class DetailViewModel : ViewModel() {
    private val repo = CharacterRepository()

    var character by mutableStateOf<Character?>(null)
        private set
    var episodes by mutableStateOf<List<String>>(emptyList())
        private set
    var isLoading by mutableStateOf(false)
        private set

    fun load(id: Int) {
        if (character?.id == id) return
        isLoading = true

        viewModelScope.launch {
            try {
                val c = repo.getCharacter(id)
                character = c

                val loadedEpisodes = mutableListOf<String>()
                for (url in c.episode) {
                    loadedEpisodes.add(repo.getEpisodeName(url))
                }
                episodes = loadedEpisodes

            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                isLoading = false
            }
        }
    }
}