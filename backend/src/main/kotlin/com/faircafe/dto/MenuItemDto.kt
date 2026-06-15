package com.faircafe.dto

import java.math.BigDecimal

data class MenuItemRequest(
    val categoryId: Long,
    val name: String,
    val description: String? = null,
    val price: BigDecimal,
    val imageUrl: String? = null,
    val isAvailable: Boolean = true
)

data class MenuItemResponse(
    val id: Long,
    val categoryId: Long,
    val categoryName: String,
    val name: String,
    val description: String?,
    val price: BigDecimal,
    val imageUrl: String?,
    val isAvailable: Boolean,
    val modifierGroups: List<ModifierGroupResponse> = emptyList()
)

data class ModifierGroupResponse(
    val id: Long,
    val name: String,
    val selectionType: String,
    val isRequired: Boolean,
    val displayOrder: Int,
    val modifiers: List<ModifierResponse>
)

data class ModifierResponse(
    val id: Long,
    val name: String,
    val priceAdjustment: BigDecimal,
    val isDefault: Boolean,
    val displayOrder: Int
)
