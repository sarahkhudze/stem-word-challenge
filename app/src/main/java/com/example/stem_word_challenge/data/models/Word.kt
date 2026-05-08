package com.example.stem_word_challenge.data.models


import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Word(
    val id: Int,
    val word: String,
    val category: String,
    val difficulty: Difficulty,
    val hint: String = ""
) : Parcelable