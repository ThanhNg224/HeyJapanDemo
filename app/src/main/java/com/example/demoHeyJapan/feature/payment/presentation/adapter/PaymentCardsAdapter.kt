package com.example.demoHeyJapan.feature.payment.presentation.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.demoHeyJapan.R
import com.example.demoHeyJapan.databinding.ItemPaymentCardBinding
import com.example.demoHeyJapan.feature.payment.presentation.model.PaymentCard

class PaymentCardsAdapter(
    private val cards: List<PaymentCard>
) : RecyclerView.Adapter<PaymentCardsAdapter.CardViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CardViewHolder {
        val binding = ItemPaymentCardBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return CardViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CardViewHolder, position: Int) {
        holder.bind(cards[position])
    }

    override fun getItemCount(): Int = cards.size

    class CardViewHolder(
        private val binding: ItemPaymentCardBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(card: PaymentCard) {
            // Set card type logo based on card type
            val cardLogoRes = when (card.cardType.uppercase()) {
                "VISA" -> R.drawable.ic_visa
                "PAYPAL" -> R.drawable.ic_paypal
                "AMEX", "AMERICAN EXPRESS" -> R.drawable.ic_amex
                else -> R.drawable.ic_visa
            }
            binding.imageCardType.setImageResource(cardLogoRes)

            binding.textCardNumber.text = card.cardNumber
            binding.textExpiryDate.text = card.expiryDate
            binding.textHolderName.text = card.holderName
        }
    }
}

