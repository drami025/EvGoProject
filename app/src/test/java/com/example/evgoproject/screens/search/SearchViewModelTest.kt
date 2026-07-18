package com.example.evgoproject.screens.search

import androidx.paging.PagingData
import app.cash.turbine.test
import com.example.evgoproject.ViewModelTestRule
import com.example.evgoproject.model.Character
import com.example.evgoproject.repository.CharacterRepository
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import strikt.api.expectThat
import strikt.assertions.isA
import strikt.assertions.isEqualTo

class SearchViewModelTest {

    @get:Rule
    val rule = ViewModelTestRule()

    private val characterRepository: CharacterRepository = mockk(relaxed = true)

    private val viewModel by lazy {
        SearchViewModel(characterRepository = characterRepository)
    }

    @Test
    fun `initial state is loading state`() = runTest {
        // Given
        // When
        viewModel.viewState.test {
            // Then
            expectThat(awaitItem()).isA<SearchViewState.Loading>()
        }
    }

    @Test
    fun `view state contains current query`() = runTest {
        // Given
        every { characterRepository.getCharacters(eq("Rick")) } returns flowOf(
            PagingData.from(MOCK_CHARACTERS)
        )

        // When
        viewModel.onQueryChanged("Rick")

        viewModel.viewState.test {
            // Then
            expectThat(awaitItem()).isA<SearchViewState.Loading>()
            expectThat(awaitItem()).isA<SearchViewState.Content>()
                .get {
                    expectThat(query).isEqualTo("Rick")
                }
        }
    }

    companion object {
        val MOCK_CHARACTERS = listOf(
            Character(
                id = "1",
                name = "Rick",
                status = "Alive",
                species = "Human",
                type = "Earthling",
                gender = "Male",
                origin = "Earth",
                location = "N/A",
                image = "some img url",
                created = "November 4, 2017",
            )
        )
    }
}