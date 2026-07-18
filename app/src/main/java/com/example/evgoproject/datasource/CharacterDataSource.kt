package com.example.evgoproject.datasource

import com.example.evgoproject.model.CharacterResponse

interface CharacterDataSource {

    suspend fun getCharacters(
        page: Int,
        query: String
    ): CharacterResponse
}