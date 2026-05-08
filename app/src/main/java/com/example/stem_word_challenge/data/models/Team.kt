package com.example.stem_word_challenge.data.models


import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Team(
    val name: String,
    val score: Int
) : Parcelable {
    fun incrementScore(): Team {
        return this.copy(score = this.score + 1)
    }
}