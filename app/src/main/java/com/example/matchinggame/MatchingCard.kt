package com.example.matchinggame


/**
 * Data class representing a card in the matching game
 * @param pairId The ID of the word pair this card belongs to
 * @param word The word displayed on the card
 * @param isLeftColumn Whether this card is in the left or right column
 * @param isMatched Whether this card has been successfully matched
 * @param isSelected Whether this card is currently selected
 */
data class MatchingCard(
    val pairId: Int,
    val word: String,
    val isLeftColumn: Boolean,
    var isMatched: Boolean = false,
    var isSelected: Boolean = false
)
