package com.example.demoHeyJapan.feature.payment.presentation.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.demoHeyJapan.R
import com.example.demoHeyJapan.databinding.ItemPaymentMethodBinding
import com.example.demoHeyJapan.feature.payment.presentation.model.PaymentMethod

class PaymentMethodsAdapter(
    private val methods: List<PaymentMethod>,
    private val onMethodSelected: (Int) -> Unit
) : RecyclerView.Adapter<PaymentMethodsAdapter.MethodViewHolder>() {

    private var selectedPosition = 0

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MethodViewHolder {
        val binding = ItemPaymentMethodBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return MethodViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MethodViewHolder, position: Int) {
        holder.bind(
            method = methods[position],
            isSelected = position == selectedPosition,
            onItemClick = {
                val previousPosition = selectedPosition
                selectedPosition = position
                notifyItemChanged(previousPosition)
                notifyItemChanged(selectedPosition)
                onMethodSelected(position)
            }
        )
    }

    override fun getItemCount(): Int = methods.size

    class MethodViewHolder(
        private val binding: ItemPaymentMethodBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(method: PaymentMethod, isSelected: Boolean, onItemClick: () -> Unit) {
            binding.textPaymentMethodName.text = method.name
            binding.iconPaymentMethod.setImageResource(method.iconResId)

            // Update selection state
            val context = binding.root.context
            if (isSelected) {
                binding.cardPaymentMethod.strokeColor = ContextCompat.getColor(context, R.color.blue_500)
                binding.cardPaymentMethod.strokeWidth = 6
                binding.iconPaymentMethod.colorFilter = ContextCompat.getColor(context, R.color.blue_500).let {
                    android.graphics.PorterDuffColorFilter(it, android.graphics.PorterDuff.Mode.SRC_IN)
                }

                binding.cardPaymentMethod.setCardBackgroundColor(
                    ContextCompat.getColor(context, R.color.blue_200).let { color ->
                        android.graphics.Color.argb(
                            (0.15f * 255).toInt(),
                            android.graphics.Color.red(color),
                            android.graphics.Color.green(color),
                            android.graphics.Color.blue(color)
                        )
                    }
                )
            } else {
                binding.cardPaymentMethod.strokeColor = ContextCompat.getColor(context, android.R.color.transparent)
                binding.cardPaymentMethod.strokeWidth = 2
                binding.iconPaymentMethod.colorFilter = null
                // Reset to white background
                binding.cardPaymentMethod.setCardBackgroundColor(
                    ContextCompat.getColor(context, android.R.color.white)
                )
            }

            binding.root.setOnClickListener {
                onItemClick()
            }
        }
    }
}

