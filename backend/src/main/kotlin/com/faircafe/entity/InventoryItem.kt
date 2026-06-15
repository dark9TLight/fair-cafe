package com.faircafe.entity

import jakarta.persistence.*
import java.math.BigDecimal
import java.time.LocalDateTime

@Entity
@Table(name = "inventory_items")
data class InventoryItem(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    @Column(nullable = false, length = 150)
    var name: String,

    @Column(nullable = false, length = 20)
    var unit: String,

    @Column(name = "stock_quantity", nullable = false, precision = 12, scale = 3)
    var stockQuantity: BigDecimal = BigDecimal.ZERO,

    @Column(name = "low_stock_threshold", nullable = false, precision = 12, scale = 3)
    var lowStockThreshold: BigDecimal = BigDecimal.ZERO,

    @Column(name = "created_at", nullable = false, updatable = false)
    var createdAt: LocalDateTime = LocalDateTime.now(),

    @Column(name = "updated_at", nullable = false)
    var updatedAt: LocalDateTime = LocalDateTime.now()
)
