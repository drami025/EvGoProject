package com.example.evgoproject.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.example.evgoproject.datasource.CharacterDataSource
import com.example.evgoproject.model.Character
import com.example.evgoproject.paging.CharacterPagingSource
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

interface CharacterRepository {
    fun getCharacters(query: String): Flow<PagingData<Character>>
}

class CharacterRepositoryImpl @Inject constructor(
    private val dataSource: CharacterDataSource,
) : CharacterRepository {

    override fun getCharacters(query: String): Flow<PagingData<Character>> {
        return Pager(
            config = PagingConfig(
                pageSize = PAGING_SIZE,
                prefetchDistance = PREFETCH_DISTANCE,
            ),
            pagingSourceFactory = {
                CharacterPagingSource(
                    dataSource = dataSource,
                    query = query,
                )
            }
        ).flow
    }

    companion object {
        const val PAGING_SIZE = 20
        const val PREFETCH_DISTANCE = 2
    }
}