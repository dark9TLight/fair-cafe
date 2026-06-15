package com.faircafe.dto

import java.math.BigDecimal
import java.time.LocalDateTime

data class CreateOrderRequest(
    val tableNumber: String? = null,
    val orderType: String = "DINE_IN",
    val customerId: Long? = null,
    val notes: String? = null,
    val items: List<CreateOrderItemRequest>
)

data class CreateOrderItemRequest(
    val menuItemId: Long,
    val quantity: Int = 1,
    val notes: String? = null,
    val modifierIds: List<Long> = emptyList()
)

data class OrderResponse(
    val id: Long,
    val orderNumber: String,
    val userId: Long,
    val cashierName: String,
    val customerId: Long?,
    val customerName: String?,
    val tableNumber: String?,
    val orderType: String,
    val status: String,
    val subtotal: BigDecimal,
    val tax: BigDecimal,
    val discount: BigDecimal,
    val total: BigDecimal,
    val notes: String?,
    val createdAt: LocalDateTime,
    val items: List<OrderItemResponse>
)

data class OrderItemResponse(
    val id: Long,
    val menuItemId: Long,
    val menuItemName: String,
    val quantity: Int,
    val unitPrice: BigDecimal,
    val totalPrice: BigDecimal,
    val notes: String?,
    val modifiers: List<OrderItemModifierResponse>
)

data class OrderItemModifierResponse(
    val id: Long,
    val modifierId: Long,
    val modifierName: String,
    val priceAdjustment: BigDecimal
)

data class UpdateOrderStatusRequest(
    val status: String
)
