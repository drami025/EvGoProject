package com.example.evgoproject.datasource

import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.Optional
import com.example.evgoproject.di.RickAndMortyApolloClient
import com.example.evgoproject.mappers.toData
import com.example.evgoproject.model.CharacterResponse
import com.example.graphql.rickandmorty.GetCharactersQuery
import com.example.graphql.rickandmorty.type.FilterCharacter
import javax.inject.Inject

class ApolloCharactersDataSource @Inject constructor(
    @param:RickAndMortyApolloClient private val apolloClient: ApolloClient,
): CharacterDataSource {

    override suspend fun getCharacters(page: Int, query: String): CharacterResponse {
        return apolloClient
            .query(
                GetCharactersQuery(
                    nameFilter = Optional.present(
                        FilterCharacter(
                            name = Optional.present(query)
                        )
                    ),
                    page = page,
                )
            )
            .execute()
            .dataOrThrow()
            .toData()
    }
}