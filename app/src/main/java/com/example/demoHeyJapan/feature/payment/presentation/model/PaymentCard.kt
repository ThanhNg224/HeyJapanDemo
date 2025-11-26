package com.example.demoHeyJapan.feature.payment.presentation.model

data class PaymentCard(
    val id: Int,
    val cardType: String,
    val cardNumber: String,
    val expiryDate: String,
    val holderName: String
)

