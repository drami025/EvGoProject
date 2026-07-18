package com.example.evgoproject.paging

import androidx.paging.PagingSource
import com.example.evgoproject.datasource.CharacterDataSource
import com.example.evgoproject.mappers.toData
import com.example.evgoproject.model.Character
import com.example.evgoproject.model.CharacterResponse
import com.example.evgoproject.model.PagingInfo
import com.example.graphql.rickandmorty.GetCharactersQuery
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Test
import strikt.api.expectThat
import strikt.assertions.isA
import strikt.assertions.isEqualTo

class CharacterPagingSourceTest {

    private val dataSource: CharacterDataSource = mockk(relaxed = true)

    @Test
    fun `load returns page with transformed db model on success`() = runTest {
        // Given
        coEvery { dataSource.getCharacters(page = 1, query = "Rick") } returns CharacterResponse(
            pagingInfo = PagingInfo(
                count = 1,
                pages = 2,
                next = 2,
                prev = null,
            ),
            characters = MOCK_API_CHARACTERS.toData().characters,
        )

        // When
        val pagingSource = CharacterPagingSource(
            dataSource = dataSource,
            query = "Rick",
        )

        val result = pagingSource.load(
            PagingSource.LoadParams.Refresh(
                key = null,
                loadSize = 20,
                placeholdersEnabled = false
            )
        )

        // Then
        expectThat(result).isEqualTo(
            PagingSource.LoadResult.Page(
                data = listOf(
                    Character(
                        id = "1",
                        name = "Rick",
                        image = "some image url",
                        status = "Alive",
                        species = "Human",
                        type = "",
                        gender = "Male",
                        origin = "Earth",
                        location = "Earth",
                        created = "November 4, 2017"
                    )
                ),
                prevKey = null,
                nextKey = 2
            )
        )
    }

    @Test
    fun `load returns error when api fails`() = runTest {
        // Given
        val exception = RuntimeException("Network error")
        coEvery { dataSource.getCharacters(any(), any()) } throws exception


        // When
        val pagingSource = CharacterPagingSource(
            dataSource = dataSource,
            query = "rick",
        )

        val result = pagingSource.load(
            PagingSource.LoadParams.Refresh(
                key = null,
                loadSize = 20,
                placeholdersEnabled = false,
            )
        )

        // then
        expectThat(result).isA<PagingSource.LoadResult.Error<Any, Any>>()
    }

    companion object {
        val MOCK_API_CHARACTERS = GetCharactersQuery.Data(
            characters = GetCharactersQuery.Characters(
                info = GetCharactersQuery.Info(
                    pages = 2,
                    count = 1,
                    next = 2,
                    prev = null,
                ),
                results = listOf(
                    GetCharactersQuery.Result(
                        id = "1",
                        name = "Rick",
                        status = "Alive",
                        species = "Human",
                        type = "",
                        gender = "Male",
                        origin = GetCharactersQuery.Origin(
                            name = "Earth",
                        ),
                        location = GetCharactersQuery.Location(
                            name = "Earth",
                        ),
                        image = "some image url",
                        created = "2017-11-04T18:48:46.250Z",
                    )
                )
            )
        )
    }
}