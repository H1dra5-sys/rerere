package com.example.rickandmorty

import kotlinx.serialization.Serializable

@Serializable
data class Character(
    val id: Int,
    val name: String,
    val species: String,
    val image: String,
    val episode: List<String> = emptyList()
)

@Serializable
data class Episode(val name: String)

@Serializable
data class CharacterResponse(
    val info: PageInfo,
    val results: List<Character>
)

@Serializable
data class PageInfo(val pages: Int, val next: String? = null)