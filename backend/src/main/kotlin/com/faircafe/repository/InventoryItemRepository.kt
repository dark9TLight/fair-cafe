package com.faircafe.repository

import com.faircafe.entity.InventoryItem
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface InventoryItemRepository : JpaRepository<InventoryItem, Long> {
    fun findByStockQuantityLessThanEqual(lowStockThreshold: java.math.BigDecimal): List<InventoryItem>
}
