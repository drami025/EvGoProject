package com.example.evgoproject.screens.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import com.example.evgoproject.repository.CharacterRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@HiltViewModel
class SearchViewModel @Inject constructor(
    val characterRepository: CharacterRepository,
) : ViewModel() {

    private val _characterQuery = MutableStateFlow("")

    @OptIn(ExperimentalCoroutinesApi::class)
    val viewState = _characterQuery.mapLatest { query ->
        SearchViewState.Content(
            query = query,
            characters = characterRepository
                .getCharacters(query)
                .cachedIn(viewModelScope)
        )
    }
        .stateIn(
            scope = viewModelScope,
            initialValue = SearchViewState.Loading,
            started = SharingStarted.Lazily,
        )

    fun onQueryChanged(query: String) {
        _characterQuery.update { query }
    }
}