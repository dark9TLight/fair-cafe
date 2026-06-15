package com.faircafe.dto

data class CategoryRequest(
    val name: String,
    val description: String? = null,
    val displayOrder: Int = 0,
    val isActive: Boolean = true
)

data class CategoryResponse(
    val id: Long,
    val name: String,
    val description: String?,
    val displayOrder: Int,
    val isActive: Boolean
)
