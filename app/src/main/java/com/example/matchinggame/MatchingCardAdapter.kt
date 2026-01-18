package com.example.matchinggame

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView

/**
 * Adapter for displaying matching cards in RecyclerView
 * Handles card selection, visual states, and click events
 */
class MatchingCardAdapter(
    private val cards: List<MatchingCard>,
    private val onCardClick: (Int, MatchingCard) -> Unit
) : RecyclerView.Adapter<MatchingCardAdapter.CardViewHolder>() {

    inner class CardViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val cardView: CardView = itemView.findViewById(R.id.cardView)
        val tvWord: TextView = itemView.findViewById(R.id.tvWord)

        fun bind(card: MatchingCard, position: Int) {
            tvWord.text = card.word

            // Set card appearance based on state
            when {
                card.isMatched -> {
                    // Matched cards are invisible
                    cardView.alpha = 0f
                    cardView.isEnabled = false
                }
                card.isSelected -> {
                    // Selected cards have colored background
                    cardView.setCardBackgroundColor(
                        ContextCompat.getColor(itemView.context, R.color.selectedCard)
                    )
                    cardView.elevation = 8f
                }
                else -> {
                    // Default state
                    cardView.setCardBackgroundColor(
                        ContextCompat.getColor(itemView.context, android.R.color.white)
                    )
                    cardView.elevation = 4f
                    cardView.alpha = 1f
                    cardView.isEnabled = true
                }
            }

            // Handle card clicks
            cardView.setOnClickListener {
                if (!card.isMatched && !card.isSelected) {
                    onCardClick(position, card)
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CardViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_matching_card, parent, false)
        return CardViewHolder(view)
    }

    override fun onBindViewHolder(holder: CardViewHolder, position: Int) {
        holder.bind(cards[position], position)
    }

    override fun getItemCount() = cards.size

    /**
     * Animate correct match - fade out and scale
     */
    fun animateCorrectMatch(position: Int) {
        notifyItemChanged(position)
    }

    /**
     * Animate incorrect match - shake
     */
    fun animateIncorrectMatch(position: Int, viewHolder: RecyclerView.ViewHolder?) {
        viewHolder?.itemView?.let { view ->
            val shakeAnimation = AnimationUtils.loadAnimation(view.context, R.anim.anim_shake)
            view.startAnimation(shakeAnimation)
        }
    }

    /**
     * Update selection state of a card
     */
    fun updateCardSelection(position: Int, isSelected: Boolean) {
        cards[position].isSelected = isSelected
        notifyItemChanged(position)
    }

    /**
     * Mark card as matched
     */
    fun markAsMatched(position: Int) {
        cards[position].isMatched = true
        cards[position].isSelected = false
        notifyItemChanged(position)
    }
}