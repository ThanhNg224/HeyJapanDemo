package com.example.testapp.feature.payment.presentation.ui

import android.graphics.Rect
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import com.example.testapp.R
import com.example.testapp.core.util.applyStatusBarInsets
import com.example.testapp.databinding.FragmentPaymentMethodsBinding
import com.example.testapp.feature.payment.presentation.adapter.PaymentCardsAdapter
import com.example.testapp.feature.payment.presentation.adapter.PaymentMethodsAdapter
import com.example.testapp.feature.payment.presentation.model.PaymentCard
import com.example.testapp.feature.payment.presentation.model.PaymentMethod

class PaymentMethodsFragment : Fragment() {

    private var _binding: FragmentPaymentMethodsBinding? = null
    private val binding get() = _binding!!

    private var selectedPaymentMethodIndex = 0
    private val dots = mutableListOf<ImageView>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPaymentMethodsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Apply status bar insets to root view
        binding.root.applyStatusBarInsets()

        hideBottomNavigation()
        setupCardCarousel()
        setupPaymentMethodsGrid()
        setupClickListeners()
    }

    private fun setupCardCarousel() {
        // Sample payment cards
        val cards = listOf(
            PaymentCard(
                id = 1,
                cardType = "Visa",
                cardNumber = "**** **** **** 895",
                expiryDate = "05/2020",
                holderName = "ALEXANDER SMITH"
            ),
            PaymentCard(
                id = 2,
                cardType = "Paypal",
                cardNumber = "**** **** **** 123",
                expiryDate = "08/2025",
                holderName = "ALEXANDER SMITH"
            ),
            PaymentCard(
                id = 3,
                cardType = "Amex",
                cardNumber = "**** **** **** 456",
                expiryDate = "12/2024",
                holderName = "ALEXANDER SMITH"
            )
        )

        val cardsAdapter = PaymentCardsAdapter(cards)
        binding.viewpagerCards.adapter = cardsAdapter

        // Setup dot indicators
        setupDotIndicators(cards.size)

        // Setup page change callback
        binding.viewpagerCards.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                updateDotIndicators(position)
            }
        })
    }

    private fun setupDotIndicators(count: Int) {
        dots.clear()
        binding.layoutDotsIndicator.removeAllViews()

        for (i in 0 until count) {
            val dot = ImageView(requireContext()).apply {
                setImageDrawable(
                    ContextCompat.getDrawable(
                        requireContext(),
                        if (i == 0) R.drawable.dot_active else R.drawable.dot_inactive
                    )
                )
                val params = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    if (i > 0) {
                        marginStart = 16
                    }
                }
                layoutParams = params
            }
            dots.add(dot)
            binding.layoutDotsIndicator.addView(dot)
        }
    }

    private fun updateDotIndicators(position: Int) {
        dots.forEachIndexed { index, imageView ->
            imageView.setImageDrawable(
                ContextCompat.getDrawable(
                    requireContext(),
                    if (index == position) R.drawable.dot_active else R.drawable.dot_inactive
                )
            )
        }
    }

    private fun setupPaymentMethodsGrid() {
        // Sample payment methods with placeholder icons
        val paymentMethods = listOf(
            PaymentMethod(1, "Master Card", R.drawable.ic_mastercard),
            PaymentMethod(2, "Visa Card", R.drawable.ic_visa),
            PaymentMethod(3, "Paypal", R.drawable.ic_paypal),
            PaymentMethod(4, "Apple Pay", R.drawable.ic_applepay),
            PaymentMethod(5, "Stripe", R.drawable.ic_stripe),
            PaymentMethod(6, "Amex", R.drawable.ic_amex)
        )

        val methodsAdapter = PaymentMethodsAdapter(paymentMethods) { position ->
            selectedPaymentMethodIndex = position
        }

        binding.recyclerPaymentMethods.apply {
            layoutManager = GridLayoutManager(requireContext(), 3)
            adapter = methodsAdapter
            addItemDecoration(GridSpacingItemDecoration(3, 32, true))
        }
    }

    private fun setupClickListeners() {
        binding.buttonBack.setOnClickListener {
            findNavController().navigateUp()
        }

        binding.buttonPlaceOrder.setOnClickListener {
            // Place order action - does nothing for now
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        showBottomNavigation()
        _binding = null
    }

    private fun hideBottomNavigation() {
        activity?.findViewById<View>(R.id.bottom_nav_card)?.visibility = View.GONE
    }

    private fun showBottomNavigation() {
        activity?.findViewById<View>(R.id.bottom_nav_card)?.visibility = View.VISIBLE
    }

    private class GridSpacingItemDecoration(
        private val spanCount: Int,
        private val spacing: Int,
        private val includeEdge: Boolean
    ) : RecyclerView.ItemDecoration() {

        override fun getItemOffsets(
            outRect: Rect,
            view: View,
            parent: RecyclerView,
            state: RecyclerView.State
        ) {
            val position = parent.getChildAdapterPosition(view)
            val column = position % spanCount

            if (includeEdge) {
                outRect.left = spacing - column * spacing / spanCount
                outRect.right = (column + 1) * spacing / spanCount

                if (position < spanCount) {
                    outRect.top = spacing
                }
                outRect.bottom = spacing
            } else {
                outRect.left = column * spacing / spanCount
                outRect.right = spacing - (column + 1) * spacing / spanCount
                if (position >= spanCount) {
                    outRect.top = spacing
                }
            }
        }
    }
}

