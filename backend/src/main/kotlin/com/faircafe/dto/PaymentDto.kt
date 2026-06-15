package com.faircafe.dto

import java.math.BigDecimal
import java.time.LocalDateTime

data class ProcessPaymentRequest(
    val orderId: Long,
    val amount: BigDecimal,
    val paymentMethod: String,
    val referenceNumber: String? = null
)

data class PaymentResponse(
    val id: Long,
    val orderId: Long,
    val amount: BigDecimal,
    val paymentMethod: String,
    val referenceNumber: String?,
    val paidAt: LocalDateTime
)
