package com.faircafe.entity

import jakarta.persistence.*
import java.math.BigDecimal

@Entity
@Table(name = "recipe_items")
data class RecipeItem(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "menu_item_id", nullable = false)
    var menuItem: MenuItem,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "inventory_item_id", nullable = false)
    var inventoryItem: InventoryItem,

    @Column(name = "quantity_required", nullable = false, precision = 10, scale = 3)
    var quantityRequired: BigDecimal
)
