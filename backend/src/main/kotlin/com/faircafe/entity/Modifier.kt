package com.faircafe.entity

import jakarta.persistence.*
import java.math.BigDecimal

@Entity
@Table(name = "modifiers")
data class Modifier(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "modifier_group_id", nullable = false)
    var modifierGroup: ModifierGroup,

    @Column(nullable = false, length = 150)
    var name: String,

    @Column(name = "price_adjustment", nullable = false, precision = 10, scale = 2)
    var priceAdjustment: BigDecimal = BigDecimal.ZERO,

    @Column(name = "is_default", nullable = false)
    var isDefault: Boolean = false,

    @Column(name = "display_order", nullable = false)
    var displayOrder: Int = 0
)
