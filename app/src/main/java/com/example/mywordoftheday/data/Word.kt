package com.example.mywordoftheday.data

data class Word(
    val id: String,
    val word: String,
    val pronunciation: String,
    val definition: String,
    val example: String,
    val partOfSpeech: String,
    val translationEs: String = "",
    val audioUrl: String = "",
    val isFavorite: Boolean = false,
    val isLearned: Boolean = false
) 