package com.example.evgoproject.paging

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.example.evgoproject.datasource.CharacterDataSource
import com.example.evgoproject.model.Character
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class CharacterPagingSource(
    private val dataSource: CharacterDataSource,
    private val query: String,
) : PagingSource<Int, Character>() {

    override fun getRefreshKey(state: PagingState<Int, Character>): Int? {
        return state.anchorPosition?.let { anchorPosition ->
            state.closestPageToPosition(anchorPosition)
                ?.prevKey
                ?.plus(1)
                ?: state.closestPageToPosition(anchorPosition)
                    ?.nextKey
                    ?.minus(1)
        }
    }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Character> {
        val page = params.key ?: 1

        return try {
            val data = withContext(Dispatchers.Default) {
                dataSource.getCharacters(
                    page = page,
                    query = query,
                )
            }

            LoadResult.Page(
                data = data.characters,
                prevKey = data.pagingInfo.prev,
                nextKey = data.pagingInfo.next,
            )
        } catch (e : CancellationException) {
            throw e
        } catch (e : Exception) {
            LoadResult.Error(e)
        }
    }
}