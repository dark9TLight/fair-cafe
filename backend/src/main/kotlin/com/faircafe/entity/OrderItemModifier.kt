package com.faircafe.entity

import jakarta.persistence.*
import java.math.BigDecimal

@Entity
@Table(name = "order_item_modifiers")
data class OrderItemModifier(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_item_id", nullable = false)
    var orderItem: OrderItem,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "modifier_id", nullable = false)
    var modifier: Modifier,

    @Column(name = "modifier_name", nullable = false, length = 150)
    var modifierName: String,

    @Column(name = "price_adjustment", nullable = false, precision = 10, scale = 2)
    var priceAdjustment: BigDecimal = BigDecimal.ZERO
)
