package com.example.memorymatch

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView

class CardAdapter(
    private val cards: List<Card>,
    private val onCardClick: (Int) -> Unit
) : RecyclerView.Adapter<CardAdapter.CardViewHolder>() {

    inner class CardViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val cardView: CardView = itemView.findViewById(R.id.cardView)
        val emojiText: TextView = itemView.findViewById(R.id.emojiText)
        val cardBack: View = itemView.findViewById(R.id.cardBack)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CardViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_card, parent, false)
        return CardViewHolder(view)
    }

    override fun onBindViewHolder(holder: CardViewHolder, position: Int) {
        val card = cards[position]

        when {
            card.isMatched -> {
                holder.emojiText.visibility = View.VISIBLE
                holder.cardBack.visibility = View.GONE
                holder.cardView.setCardBackgroundColor(Color.parseColor("#1B5E20"))
                holder.cardView.alpha = 0.75f
            }
            card.isFlipped -> {
                holder.emojiText.visibility = View.VISIBLE
                holder.cardBack.visibility = View.GONE
                holder.cardView.setCardBackgroundColor(Color.parseColor("#1A237E"))
                holder.cardView.alpha = 1.0f
            }
            else -> {
                holder.emojiText.visibility = View.GONE
                holder.cardBack.visibility = View.VISIBLE
                holder.cardView.setCardBackgroundColor(Color.parseColor("#283593"))
                holder.cardView.alpha = 1.0f
            }
        }

        holder.cardView.setOnClickListener {
            if (!card.isFlipped && !card.isMatched) {
                onCardClick(position)
            }
        }
    }

    override fun getItemCount() = cards.size
}
