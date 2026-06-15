package com.faircafe.dto

import java.math.BigDecimal

data class InventoryItemRequest(
    val name: String,
    val unit: String,
    val stockQuantity: BigDecimal = BigDecimal.ZERO,
    val lowStockThreshold: BigDecimal = BigDecimal.ZERO
)

data class InventoryItemResponse(
    val id: Long,
    val name: String,
    val unit: String,
    val stockQuantity: BigDecimal,
    val lowStockThreshold: BigDecimal,
    val isLowStock: Boolean
)
