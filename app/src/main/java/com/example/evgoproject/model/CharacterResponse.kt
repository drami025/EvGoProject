package com.example.evgoproject.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class CharacterResponse(
    val characters: List<Character>,
    val pagingInfo: PagingInfo,
) : Parcelable
