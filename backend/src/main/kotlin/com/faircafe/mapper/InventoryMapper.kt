package com.faircafe.mapper

import com.faircafe.dto.InventoryItemRequest
import com.faircafe.dto.InventoryItemResponse
import com.faircafe.entity.InventoryItem
import org.mapstruct.Mapper
import org.mapstruct.Mapping

@Mapper(componentModel = "spring")
interface InventoryMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    fun toEntity(request: InventoryItemRequest): InventoryItem

    @Mapping(target = "isLowStock", expression = "java(entity.stockQuantity.compareTo(entity.lowStockThreshold) <= 0)")
    fun toResponse(entity: InventoryItem): InventoryItemResponse
}
