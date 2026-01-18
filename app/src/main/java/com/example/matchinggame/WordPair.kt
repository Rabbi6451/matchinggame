package com.example.matchinggame


/**
 * Data class representing a word pair for matching
 * @param id Unique identifier for the pair
 * @param englishWord The word in English (left column)
 * @param translatedWord The word in the target language (right column)
 */
data class WordPair(
    val id: Int,
    val englishWord: String,
    val translatedWord: String
)
