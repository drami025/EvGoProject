package com.example.evgoproject.screens.search

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideSubcomposition
import com.bumptech.glide.integration.compose.RequestState
import com.example.evgoproject.R
import com.example.evgoproject.model.Character

@Composable
fun SearchScreen(
    modifier: Modifier,
    viewModel: SearchViewModel = hiltViewModel(),
    onCharacterClicked: (Character) -> Unit = {},
) {
    val viewState by viewModel.viewState.collectAsStateWithLifecycle()

    Box(
        modifier = modifier.fillMaxSize(),
    ) {
        when (val state = viewState) {
            is SearchViewState.Content -> SearchContent(
                modifier = Modifier.fillMaxWidth(),
                viewState = state,
                onQueryChanged = viewModel::onQueryChanged,
                onCharacterClicked = onCharacterClicked,
            )
            SearchViewState.Loading -> CircularProgressIndicator(modifier.align(Alignment.Center))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SearchContent(
    modifier: Modifier,
    viewState: SearchViewState.Content,
    onQueryChanged: (String) -> Unit,
    onCharacterClicked: (Character) -> Unit
) {
    Column(
        modifier = modifier.padding(horizontal = 8.dp),
    ) {
        SearchBar(
            modifier = Modifier.fillMaxWidth(),
            inputField = {
                SearchBarDefaults.InputField(
                    query = viewState.query,
                    onQueryChange = onQueryChanged,
                    placeholder = {
                        Text(text = stringResource(R.string.search_characters))
                    },
                    expanded = false,
                    onExpandedChange = {},
                    onSearch = {},
                )
            },
            expanded = false,
            onExpandedChange = {},
        ) {}
        Spacer(Modifier.height(12.dp))
        SearchGrid(
            modifier = Modifier.fillMaxSize(),
            viewState = viewState,
            onCharacterClicked = onCharacterClicked,
        )
    }
}

@Composable
private fun SearchGrid(
    modifier: Modifier = Modifier,
    viewState: SearchViewState.Content,
    onCharacterClicked: (Character) -> Unit
) {
    val characters = viewState.characters.collectAsLazyPagingItems()
    val gridState = rememberLazyGridState()

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        when (characters.loadState.refresh) {
            is LoadState.Error -> ErrorState(
                modifier = Modifier,
                errorMessage = stringResource(R.string.page_load_error_msg),
                onRetry = { characters.retry() }
            )
            LoadState.Loading -> LoadingState(Modifier)
            is LoadState.NotLoading -> {
                LazyVerticalGrid(
                    modifier = Modifier.fillMaxSize(),
                    columns = GridCells.Fixed(3),
                    state = gridState,
                ) {
                    items(
                        characters.itemCount,
                        key = characters.itemKey { it.id }
                    ) { index ->
                        val character = characters[index]

                        if (character == null) {
                            CharacterLoading(Modifier)
                        } else {
                            CharacterThumbnail(
                                modifier = Modifier,
                                character = character,
                                onCharacterClicked = onCharacterClicked,
                            )
                        }
                    }

                    item(
                        span = { GridItemSpan(maxLineSpan)}
                    ) {
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center,
                        ) {
                            when (characters.loadState.append) {
                                is LoadState.Error -> ErrorState(
                                    modifier = Modifier,
                                    errorMessage = stringResource(R.string.page_load_error_msg),
                                    onRetry = { characters.retry() }
                                )
                                LoadState.Loading -> LoadingState(Modifier)
                                is LoadState.NotLoading -> Unit
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalGlideComposeApi::class)
@Composable
private fun CharacterThumbnail(
    modifier: Modifier,
    character: Character,
    onCharacterClicked: (Character) -> Unit
) {
    Column(
        modifier = modifier.clickable(onClick = { onCharacterClicked(character) }),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(8.dp))
        GlideSubcomposition(
            model = character.image,
            modifier = Modifier.size(64.dp),
            requestBuilderTransform = {
                it.centerInside().override(256)
            }
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                when (state) {
                    RequestState.Failure -> {
                        Text(
                            text = stringResource(R.string.image_loading_error),
                            fontSize = 12.sp,
                        )
                    }
                    RequestState.Loading -> CircularProgressIndicator()
                    is RequestState.Success -> {
                        Image(
                            painter = painter,
                            contentDescription = character.name,
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(
            modifier = Modifier.fillMaxWidth(),
            text = character.name,
            textAlign = TextAlign.Center,
            fontSize = 14.sp,
        )
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun CharacterLoading(modifier: Modifier) {
    Column(
        modifier
    ) {
        Spacer(Modifier.height(8.dp))
        CircularProgressIndicator()
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun ErrorState(
    modifier: Modifier,
    errorMessage: String,
    onRetry: () -> Unit,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = errorMessage,
            fontSize = 18.sp,
        )
        Spacer(Modifier.height(4.dp))
        Button(
            onClick = onRetry
        ) {
            Text(text = stringResource(R.string.image_error_retry))
        }
    }
}

@Composable
private fun LoadingState(
    modifier: Modifier,
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator()
    }
}