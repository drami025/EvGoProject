package com.example.evgoproject.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class PagingInfo(
    val count: Int,
    val pages: Int,
    val next: Int?,
    val prev: Int?,
) : Parcelable