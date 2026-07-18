package com.example.evgoproject.mappers

import com.example.evgoproject.model.Character
import com.example.evgoproject.model.CharacterResponse
import com.example.evgoproject.model.PagingInfo
import com.example.graphql.rickandmorty.GetCharactersQuery
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

val displayFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("MMMM d, yyyy")

fun GetCharactersQuery.Data.toData(): CharacterResponse {
    val response = characters

    val characters = response
        ?.results
        ?.mapNotNull {
            Character(
                id = it?.id ?: return@mapNotNull null,
                name = it.name ?: return@mapNotNull null,
                status = it.status ?: return@mapNotNull null,
                species = it.species ?: return@mapNotNull null,
                type = it.type ?: return@mapNotNull null,
                gender = it.gender ?: return@mapNotNull null,
                origin = it.origin?.name ?: return@mapNotNull null,
                location = it.location?.name ?: return@mapNotNull null,
                image = it.image ?: return@mapNotNull null,
                created = it.created?.let { date -> formatDate(date) } ?: return@mapNotNull null,
            )
        }
        .orEmpty()

    val pagingInfo = PagingInfo(
        count = response?.info?.count ?: characters.size,
        pages = response?.info?.pages ?: 1,
        next = response?.info?.next,
        prev = response?.info?.prev,
    )

    return CharacterResponse(
        characters = characters,
        pagingInfo = pagingInfo,
    )
}

private fun formatDate(timestamp: String): String {
    return Instant.parse(timestamp)
        .atZone(ZoneId.systemDefault())
        .format(displayFormatter)
}