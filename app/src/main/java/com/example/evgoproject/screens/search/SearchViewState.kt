package com.example.evgoproject.screens.search

import androidx.paging.PagingData
import com.example.evgoproject.model.Character
import kotlinx.coroutines.flow.Flow

sealed interface SearchViewState {

    data object Loading : SearchViewState

    data class Content(
        val query: String,
        val characters: Flow<PagingData<Character>>
    ) : SearchViewState
}